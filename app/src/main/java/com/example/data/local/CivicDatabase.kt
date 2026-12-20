package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.PasswordHasher
import com.example.domain.ComplaintCategory
import com.example.domain.ComplaintPriority
import com.example.domain.ComplaintStatus
import com.example.domain.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
  entities =
    [
      UserEntity::class,
      DepartmentEntity::class,
      ComplaintEntity::class,
      ComplaintUpdateEntity::class,
      NotificationEntity::class,
      FeedbackEntity::class,
      ReferenceCounterEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(CivicConverters::class)
abstract class CivicDatabase : RoomDatabase() {
  abstract fun civicDao(): CivicDao

  companion object {
    @Volatile private var INSTANCE: CivicDatabase? = null

    fun getInstance(context: Context): CivicDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                CivicDatabase::class.java,
                "namma_sivakasi.db",
              )
              .addCallback(
                object : Callback() {
                  override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(Dispatchers.IO).launch {
                      INSTANCE?.let { database -> SeedData.populate(database.civicDao()) }
                    }
                  }
                }
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}

private object SeedData {
  suspend fun populate(dao: CivicDao) {
    val now = System.currentTimeMillis()
    val hour = 3_600_000L
    val day = 24 * hour
    val demoHash = PasswordHasher.hash("civic@123")

    val departments =
      listOf(
        DepartmentEntity(
          departmentId = "road_department",
          name = "Road Department",
          categoryKeys = "ROAD_DAMAGE",
          description = "Road maintenance, pothole repair, and street surfacing",
        ),
        DepartmentEntity(
          departmentId = "water_department",
          name = "Water Department",
          categoryKeys = "WATER_SUPPLY",
          description = "Municipal drinking water supply and pipeline repairs",
        ),
        DepartmentEntity(
          departmentId = "sanitation_department",
          name = "Sanitation Department",
          categoryKeys = "GARBAGE",
          description = "Solid waste collection, bins, and street cleanliness",
        ),
        DepartmentEntity(
          departmentId = "drainage_department",
          name = "Drainage Department",
          categoryKeys = "DRAINAGE",
          description = "Stormwater drains, blockages, and public health engineering",
        ),
        DepartmentEntity(
          departmentId = "electrical_department",
          name = "Electrical Department",
          categoryKeys = "STREETLIGHT",
          description = "Streetlight maintenance and public electrical safety",
        ),
        DepartmentEntity(
          departmentId = "parks_department",
          name = "Parks Department",
          categoryKeys = "PUBLIC_PARK",
          description = "Municipal parks, playgrounds, and public green spaces",
        ),
        DepartmentEntity(
          departmentId = "admin_review",
          name = "Admin Review Queue",
          categoryKeys = "OTHER",
          description = "Central civic review for uncategorised or multi-dept issues",
        ),
      )
    dao.insertDepartments(departments)

    val users =
      listOf(
        UserEntity(
          uid = "cit_suresh",
          fullName = "Suresh Kumar",
          email = "sureshkumar@sivakasi.in",
          phone = "9876543210",
          passwordHash = demoHash,
          role = UserRole.CITIZEN,
          createdAt = now - 30 * day,
        ),
        UserEntity(
          uid = "adm_main",
          fullName = "Sivakasi Admin",
          email = "admin@sivakasi.in",
          phone = "9876500001",
          passwordHash = demoHash,
          role = UserRole.ADMIN,
          createdAt = now - 60 * day,
        ),
        UserEntity(
          uid = "stf_road",
          fullName = "Karthik Raja",
          email = "road.staff@sivakasi.in",
          phone = "9876500101",
          passwordHash = demoHash,
          role = UserRole.STAFF,
          departmentId = "road_department",
          createdAt = now - 45 * day,
        ),
        UserEntity(
          uid = "stf_water",
          fullName = "Meena Devi",
          email = "water.staff@sivakasi.in",
          phone = "9876500102",
          passwordHash = demoHash,
          role = UserRole.STAFF,
          departmentId = "water_department",
          createdAt = now - 45 * day,
        ),
        UserEntity(
          uid = "stf_sanitation",
          fullName = "Arjun Vel",
          email = "sanitation.staff@sivakasi.in",
          phone = "9876500103",
          passwordHash = demoHash,
          role = UserRole.STAFF,
          departmentId = "sanitation_department",
          createdAt = now - 45 * day,
        ),
        UserEntity(
          uid = "stf_drainage",
          fullName = "Prabhu S",
          email = "drainage.staff@sivakasi.in",
          phone = "9876500104",
          passwordHash = demoHash,
          role = UserRole.STAFF,
          departmentId = "drainage_department",
          createdAt = now - 45 * day,
        ),
        UserEntity(
          uid = "stf_electrical",
          fullName = "Selvam K",
          email = "electrical.staff@sivakasi.in",
          phone = "9876500105",
          passwordHash = demoHash,
          role = UserRole.STAFF,
          departmentId = "electrical_department",
          createdAt = now - 45 * day,
        ),
        UserEntity(
          uid = "stf_parks",
          fullName = "Lakshmi N",
          email = "parks.staff@sivakasi.in",
          phone = "9876500106",
          passwordHash = demoHash,
          role = UserRole.STAFF,
          departmentId = "parks_department",
          createdAt = now - 45 * day,
        ),
      )
    dao.insertUsers(users)

    val complaints =
      listOf(
        ComplaintEntity(
          complaintId = "cmp_0001",
          referenceCode = "CCS-2026-0001",
          citizenId = "cit_suresh",
          citizenName = "Suresh Kumar",
          title = "Road Damage - Anna Nagar",
          description =
            "Deep pothole near Anna Nagar 2nd Cross causing water stagnation and two-wheeler skidding during evening traffic.",
          category = ComplaintCategory.ROAD_DAMAGE,
          locationAddress = "Anna Nagar, Sivakasi",
          latitude = 9.4533,
          longitude = 77.7988,
          suggestedDepartmentId = "road_department",
          departmentId = "road_department",
          assignedStaffId = "stf_road",
          assignedStaffName = "Karthik Raja",
          priority = ComplaintPriority.HIGH,
          status = ComplaintStatus.IN_PROGRESS,
          createdAt = now - 2 * day,
          updatedAt = now - 6 * hour,
        ),
        ComplaintEntity(
          complaintId = "cmp_0002",
          referenceCode = "CCS-2026-0002",
          citizenId = "cit_suresh",
          citizenName = "Suresh Kumar",
          title = "Water Pipeline Leak - Kamarajar Rd",
          description =
            "Drinking water valve leaking near Kamarajar Road junction since morning, reducing pressure in nearby lanes.",
          category = ComplaintCategory.WATER_SUPPLY,
          locationAddress = "Kamarajar Road, Sivakasi",
          latitude = 9.4501,
          longitude = 77.8012,
          suggestedDepartmentId = "water_department",
          departmentId = "water_department",
          assignedStaffId = "stf_water",
          assignedStaffName = "Meena Devi",
          priority = ComplaintPriority.URGENT,
          status = ComplaintStatus.ASSIGNED,
          createdAt = now - day,
          updatedAt = now - 3 * hour,
        ),
        ComplaintEntity(
          complaintId = "cmp_0003",
          referenceCode = "CCS-2026-0003",
          citizenId = "cit_suresh",
          citizenName = "Suresh Kumar",
          title = "Overflowing Garbage Bin - Bus Stand",
          description =
            "Municipal waste container near Sivakasi Old Bus Stand entrance is overflowing and needs immediate clearance.",
          category = ComplaintCategory.GARBAGE,
          locationAddress = "Sivakasi Bus Stand, Sivakasi",
          latitude = 9.4494,
          longitude = 77.7972,
          suggestedDepartmentId = "sanitation_department",
          departmentId = "sanitation_department",
          assignedStaffId = "stf_sanitation",
          assignedStaffName = "Arjun Vel",
          priority = ComplaintPriority.MEDIUM,
          status = ComplaintStatus.AWAITING_VERIFICATION,
          completionRemarks = "Waste bin cleared and surrounding area sanitized.",
          createdAt = now - 3 * day,
          updatedAt = now - 4 * hour,
        ),
        ComplaintEntity(
          complaintId = "cmp_0004",
          referenceCode = "CCS-2026-0004",
          citizenId = "cit_suresh",
          citizenName = "Suresh Kumar",
          title = "Streetlight Outage - Thiruthangal Rd",
          description =
            "Three consecutive LED street lamps near the railway crossing on Thiruthangal Road have been dark for two nights.",
          category = ComplaintCategory.STREETLIGHT,
          locationAddress = "Thiruthangal Main Road, Sivakasi",
          latitude = 9.4682,
          longitude = 77.7945,
          suggestedDepartmentId = "electrical_department",
          departmentId = "admin_review",
          priority = ComplaintPriority.MEDIUM,
          status = ComplaintStatus.SUBMITTED,
          createdAt = now - 5 * hour,
          updatedAt = now - 5 * hour,
        ),
        ComplaintEntity(
          complaintId = "cmp_0005",
          referenceCode = "CCS-2026-0005",
          citizenId = "cit_suresh",
          citizenName = "Suresh Kumar",
          title = "Blocked Stormwater Drain - Bypass",
          description =
            "Silt and plastic debris blocking stormwater culvert along Bypass Road opposite printing complex.",
          category = ComplaintCategory.DRAINAGE,
          locationAddress = "Bypass Road, Sivakasi",
          latitude = 9.4439,
          longitude = 77.8104,
          suggestedDepartmentId = "drainage_department",
          departmentId = "drainage_department",
          assignedStaffId = "stf_drainage",
          assignedStaffName = "Prabhu S",
          priority = ComplaintPriority.HIGH,
          status = ComplaintStatus.RESOLVED,
          completionRemarks = "Culvert desilted and water flow restored cleanly.",
          createdAt = now - 6 * day,
          updatedAt = now - day,
          resolvedAt = now - day,
        ),
      )
    dao.insertComplaints(complaints)
    dao.upsertReferenceCounter(ReferenceCounterEntity(yearKey = 2026, lastNumber = 5))

    val updates =
      listOf(
        ComplaintUpdateEntity(
          updateId = "upd_001",
          complaintId = "cmp_0001",
          oldStatus = null,
          newStatus = ComplaintStatus.SUBMITTED,
          actorUid = "cit_suresh",
          actorName = "Suresh Kumar",
          actorRole = UserRole.CITIZEN,
          remarks = "Complaint submitted by citizen.",
          createdAt = now - 2 * day,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_002",
          complaintId = "cmp_0001",
          oldStatus = ComplaintStatus.SUBMITTED,
          newStatus = ComplaintStatus.UNDER_REVIEW,
          actorUid = "adm_main",
          actorName = "Sivakasi Admin",
          actorRole = UserRole.ADMIN,
          remarks = "Admin verified details and road category.",
          createdAt = now - 2 * day + hour,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_003",
          complaintId = "cmp_0001",
          oldStatus = ComplaintStatus.UNDER_REVIEW,
          newStatus = ComplaintStatus.ASSIGNED,
          actorUid = "adm_main",
          actorName = "Sivakasi Admin",
          actorRole = UserRole.ADMIN,
          remarks = "Assigned to Road Department (Karthik Raja).",
          createdAt = now - 2 * day + 2 * hour,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_004",
          complaintId = "cmp_0001",
          oldStatus = ComplaintStatus.ASSIGNED,
          newStatus = ComplaintStatus.IN_PROGRESS,
          actorUid = "stf_road",
          actorName = "Karthik Raja",
          actorRole = UserRole.STAFF,
          remarks = "Patch repair work started at Anna Nagar.",
          createdAt = now - 6 * hour,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_005",
          complaintId = "cmp_0002",
          oldStatus = null,
          newStatus = ComplaintStatus.SUBMITTED,
          actorUid = "cit_suresh",
          actorName = "Suresh Kumar",
          actorRole = UserRole.CITIZEN,
          remarks = "Complaint submitted by citizen.",
          createdAt = now - day,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_006",
          complaintId = "cmp_0002",
          oldStatus = ComplaintStatus.SUBMITTED,
          newStatus = ComplaintStatus.ASSIGNED,
          actorUid = "adm_main",
          actorName = "Sivakasi Admin",
          actorRole = UserRole.ADMIN,
          remarks = "Urgent leak assigned to Water Department (Meena Devi).",
          createdAt = now - 3 * hour,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_007",
          complaintId = "cmp_0003",
          oldStatus = null,
          newStatus = ComplaintStatus.SUBMITTED,
          actorUid = "cit_suresh",
          actorName = "Suresh Kumar",
          actorRole = UserRole.CITIZEN,
          remarks = "Complaint submitted by citizen.",
          createdAt = now - 3 * day,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_008",
          complaintId = "cmp_0003",
          oldStatus = ComplaintStatus.SUBMITTED,
          newStatus = ComplaintStatus.ASSIGNED,
          actorUid = "adm_main",
          actorName = "Sivakasi Admin",
          actorRole = UserRole.ADMIN,
          remarks = "Assigned to Sanitation Department (Arjun Vel).",
          createdAt = now - 2 * day,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_009",
          complaintId = "cmp_0003",
          oldStatus = ComplaintStatus.ASSIGNED,
          newStatus = ComplaintStatus.AWAITING_VERIFICATION,
          actorUid = "stf_sanitation",
          actorName = "Arjun Vel",
          actorRole = UserRole.STAFF,
          remarks = "Waste bin cleared and surrounding area sanitized.",
          createdAt = now - 4 * hour,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_010",
          complaintId = "cmp_0004",
          oldStatus = null,
          newStatus = ComplaintStatus.SUBMITTED,
          actorUid = "cit_suresh",
          actorName = "Suresh Kumar",
          actorRole = UserRole.CITIZEN,
          remarks = "Complaint submitted by citizen.",
          createdAt = now - 5 * hour,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_011",
          complaintId = "cmp_0005",
          oldStatus = null,
          newStatus = ComplaintStatus.SUBMITTED,
          actorUid = "cit_suresh",
          actorName = "Suresh Kumar",
          actorRole = UserRole.CITIZEN,
          remarks = "Complaint submitted by citizen.",
          createdAt = now - 6 * day,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_012",
          complaintId = "cmp_0005",
          oldStatus = ComplaintStatus.SUBMITTED,
          newStatus = ComplaintStatus.ASSIGNED,
          actorUid = "adm_main",
          actorName = "Sivakasi Admin",
          actorRole = UserRole.ADMIN,
          remarks = "Assigned to Drainage Department (Prabhu S).",
          createdAt = now - 5 * day,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_013",
          complaintId = "cmp_0005",
          oldStatus = ComplaintStatus.ASSIGNED,
          newStatus = ComplaintStatus.AWAITING_VERIFICATION,
          actorUid = "stf_drainage",
          actorName = "Prabhu S",
          actorRole = UserRole.STAFF,
          remarks = "Culvert desilted and water flow restored cleanly.",
          createdAt = now - 2 * day,
        ),
        ComplaintUpdateEntity(
          updateId = "upd_014",
          complaintId = "cmp_0005",
          oldStatus = ComplaintStatus.AWAITING_VERIFICATION,
          newStatus = ComplaintStatus.RESOLVED,
          actorUid = "adm_main",
          actorName = "Sivakasi Admin",
          actorRole = UserRole.ADMIN,
          remarks = "Verified completion and closed complaint.",
          createdAt = now - day,
        ),
      )
    dao.insertUpdates(updates)

    val notifications =
      listOf(
        NotificationEntity(
          notificationId = "ntf_001",
          recipientUid = "cit_suresh",
          complaintId = "cmp_0001",
          referenceCode = "CCS-2026-0001",
          title = "Repair Work Started",
          message = "Karthik Raja (Road Department) started work on CCS-2026-0001.",
          isRead = false,
          createdAt = now - 6 * hour,
        ),
        NotificationEntity(
          notificationId = "ntf_002",
          recipientUid = "cit_suresh",
          complaintId = "cmp_0005",
          referenceCode = "CCS-2026-0005",
          title = "Complaint Resolved",
          message = "CCS-2026-0005 has been verified and resolved. Share your feedback!",
          isRead = false,
          createdAt = now - day,
        ),
        NotificationEntity(
          notificationId = "ntf_003",
          recipientUid = "adm_main",
          complaintId = "cmp_0004",
          referenceCode = "CCS-2026-0004",
          title = "New Complaint Submitted",
          message = "CCS-2026-0004 (Streetlight Outage) awaits admin review.",
          isRead = false,
          createdAt = now - 5 * hour,
        ),
        NotificationEntity(
          notificationId = "ntf_004",
          recipientUid = "adm_main",
          complaintId = "cmp_0003",
          referenceCode = "CCS-2026-0003",
          title = "Completion Evidence Ready",
          message = "CCS-2026-0003 is awaiting admin verification.",
          isRead = false,
          createdAt = now - 4 * hour,
        ),
        NotificationEntity(
          notificationId = "ntf_005",
          recipientUid = "stf_water",
          complaintId = "cmp_0002",
          referenceCode = "CCS-2026-0002",
          title = "New Urgent Assignment",
          message = "CCS-2026-0002 (Water Pipeline Leak) has been assigned to you.",
          isRead = false,
          createdAt = now - 3 * hour,
        ),
      )
    dao.insertNotifications(notifications)
  }
}
