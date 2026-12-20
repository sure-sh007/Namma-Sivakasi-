package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CivicRepository
import com.example.data.PasswordHasher
import com.example.data.SessionStore
import com.example.data.local.CivicDatabase
import com.example.data.local.UserEntity
import com.example.domain.ComplaintCategory
import com.example.domain.ComplaintPriority
import com.example.domain.ComplaintStatus
import com.example.domain.UserRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CivicWorkflowTest {
  private lateinit var db: CivicDatabase
  private lateinit var repo: CivicRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, CivicDatabase::class.java).allowMainThreadQueries().build()
    repo = CivicRepository(db.civicDao(), SessionStore(context))
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `end to end complaint lifecycle preserves audit history and enforces roles`() = runTest {
    val dao = db.civicDao()
    val admin =
      UserEntity(
        uid = "adm_1",
        fullName = "Admin User",
        email = "admin@sivakasi.in",
        phone = "9876500001",
        passwordHash = PasswordHasher.hash("civic@123"),
        role = UserRole.ADMIN,
      )
    val roadStaff =
      UserEntity(
        uid = "stf_1",
        fullName = "Karthik Raja",
        email = "road@sivakasi.in",
        phone = "9876500101",
        passwordHash = PasswordHasher.hash("civic@123"),
        role = UserRole.STAFF,
        departmentId = "road_department",
      )
    dao.insertUsers(listOf(admin, roadStaff))

    val regResult =
      repo.registerCitizen("Suresh Kumar", "suresh@test.in", "9876543210", "secret123")
    assertTrue(regResult.isSuccess)
    val citizen = regResult.getOrThrow()
    assertEquals(UserRole.CITIZEN, citizen.role)

    // Submit complaint
    val submitResult =
      repo.submitComplaint(
        citizen = citizen,
        category = ComplaintCategory.ROAD_DAMAGE,
        title = "Broken asphalt near Anna Nagar",
        description = "Large pothole affecting morning school buses.",
        locationAddress = "Anna Nagar, Sivakasi",
        latitude = 9.4533,
        longitude = 77.7988,
        photoUri = null,
      )
    assertTrue(submitResult.isSuccess)
    val created = submitResult.getOrThrow()
    assertEquals(ComplaintStatus.SUBMITTED, created.status)
    assertEquals("road_department", created.suggestedDepartmentId)
    assertEquals("admin_review", created.departmentId)
    assertTrue(created.referenceCode.startsWith("CCS-"))

    // Citizen cannot assign complaints
    val illegalAssign =
      repo.adminAssignComplaint(
        admin = citizen,
        complaintId = created.complaintId,
        correctedCategory = ComplaintCategory.ROAD_DAMAGE,
        priority = ComplaintPriority.HIGH,
        departmentId = "road_department",
        staffUid = roadStaff.uid,
        remarks = "Illegal self-assign",
      )
    assertTrue(illegalAssign.isFailure)

    // Admin assigns to Road Department staff
    val assignRes =
      repo.adminAssignComplaint(
        admin = admin,
        complaintId = created.complaintId,
        correctedCategory = ComplaintCategory.ROAD_DAMAGE,
        priority = ComplaintPriority.HIGH,
        departmentId = "road_department",
        staffUid = roadStaff.uid,
        remarks = "Approved for road maintenance",
      )
    assertTrue(assignRes.isSuccess)

    // Staff updates progress -> In Progress -> Awaiting Verification
    assertTrue(
      repo.staffUpdateProgress(
        staff = roadStaff,
        complaintId = created.complaintId,
        targetStatus = ComplaintStatus.IN_PROGRESS,
        remarks = "Crew on site",
        evidenceUri = null,
      ).isSuccess
    )
    assertTrue(
      repo.staffUpdateProgress(
        staff = roadStaff,
        complaintId = created.complaintId,
        targetStatus = ComplaintStatus.AWAITING_VERIFICATION,
        remarks = "Pothole filled and compacted",
        evidenceUri = null,
      ).isSuccess
    )

    // Staff cannot self-verify
    assertTrue(
      repo.adminVerifyCompletion(roadStaff, created.complaintId, true, "Self approve").isFailure
    )

    // Admin verifies and resolves
    assertTrue(
      repo.adminVerifyCompletion(admin, created.complaintId, true, "Verified photo").isSuccess
    )

    val resolved = dao.getComplaintById(created.complaintId)!!
    assertEquals(ComplaintStatus.RESOLVED, resolved.status)

    // Citizen submits feedback
    assertTrue(repo.submitFeedback(citizen, created.complaintId, 5, "Fast repair!").isSuccess)
    val updates = dao.observeUpdates(created.complaintId).first()
    assertEquals(5, updates.size)
    assertEquals(
      listOf(
        ComplaintStatus.SUBMITTED,
        ComplaintStatus.ASSIGNED,
        ComplaintStatus.IN_PROGRESS,
        ComplaintStatus.AWAITING_VERIFICATION,
        ComplaintStatus.RESOLVED,
      ),
      updates.map { it.newStatus },
    )
  }
}
