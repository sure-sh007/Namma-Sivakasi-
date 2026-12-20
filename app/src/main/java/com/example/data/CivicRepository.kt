package com.example.data

import com.example.data.local.CivicDao
import com.example.data.local.ComplaintEntity
import com.example.data.local.ComplaintUpdateEntity
import com.example.data.local.DepartmentEntity
import com.example.data.local.FeedbackEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.UserEntity
import com.example.domain.ComplaintCategory
import com.example.domain.ComplaintPriority
import com.example.domain.ComplaintStatus
import com.example.domain.UserRole
import java.util.Calendar
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CivicRepository(
  private val dao: CivicDao,
  private val sessionStore: SessionStore,
) {
  val activeUserId: Flow<String?> = sessionStore.activeUserId

  fun observeUser(uid: String): Flow<UserEntity?> = dao.observeUser(uid)

  fun observeDepartments(): Flow<List<DepartmentEntity>> = dao.observeDepartments()

  fun observeAllUsers(): Flow<List<UserEntity>> = dao.observeAllUsers()

  fun observeActiveStaff(): Flow<List<UserEntity>> = dao.observeUsersByRole(UserRole.STAFF)

  fun observeAllComplaints(): Flow<List<ComplaintEntity>> = dao.observeAllComplaints()

  fun observeCitizenComplaints(citizenId: String): Flow<List<ComplaintEntity>> =
    dao.observeCitizenComplaints(citizenId)

  fun observeStaffComplaints(staffId: String, departmentId: String): Flow<List<ComplaintEntity>> =
    dao.observeStaffComplaints(staffId, departmentId)

  fun observeComplaint(complaintId: String): Flow<ComplaintEntity?> =
    dao.observeComplaint(complaintId)

  fun observeComplaintUpdates(complaintId: String): Flow<List<ComplaintUpdateEntity>> =
    dao.observeUpdates(complaintId)

  fun observeNotifications(uid: String): Flow<List<NotificationEntity>> =
    dao.observeNotifications(uid)

  fun observeUnreadNotificationCount(uid: String): Flow<Int> =
    dao.observeUnreadNotificationCount(uid)

  fun observeFeedback(complaintId: String): Flow<FeedbackEntity?> =
    dao.observeFeedbackForComplaint(complaintId)

  suspend fun signIn(email: String, password: String): Result<UserEntity> {
    val cleanEmail = email.trim()
    if (cleanEmail.isBlank() || password.isBlank()) {
      return Result.failure(IllegalArgumentException("Email and password are required."))
    }
    val user =
      dao.getUserByEmail(cleanEmail)
        ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail."))
    if (!user.active) {
      return Result.failure(IllegalStateException("This account has been deactivated by an admin."))
    }
    if (!PasswordHasher.verify(password, user.passwordHash)) {
      return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
    }
    sessionStore.setActiveUserId(user.uid)
    return Result.success(user)
  }

  suspend fun quickDemoSignIn(uid: String): Result<UserEntity> {
    val user =
      dao.getUserById(uid)
        ?: return Result.failure(IllegalStateException("Demo user not found."))
    sessionStore.setActiveUserId(user.uid)
    return Result.success(user)
  }

  suspend fun registerCitizen(
    fullName: String,
    email: String,
    phone: String,
    password: String,
  ): Result<UserEntity> {
    val cleanName = fullName.trim()
    val cleanEmail = email.trim()
    val cleanPhone = phone.trim()
    if (cleanName.length < 2) {
      return Result.failure(IllegalArgumentException("Please enter your full name."))
    }
    if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
      return Result.failure(IllegalArgumentException("Please enter a valid email address."))
    }
    if (cleanPhone.length < 10) {
      return Result.failure(IllegalArgumentException("Please enter a valid 10-digit phone number."))
    }
    if (password.length < 6) {
      return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
    }
    if (dao.getUserByEmail(cleanEmail) != null) {
      return Result.failure(IllegalStateException("An account with this email already exists."))
    }
    val newUser =
      UserEntity(
        uid = "cit_${UUID.randomUUID().toString().take(8)}",
        fullName = cleanName,
        email = cleanEmail,
        phone = cleanPhone,
        passwordHash = PasswordHasher.hash(password),
        role = UserRole.CITIZEN,
        departmentId = null,
        active = true,
        createdAt = System.currentTimeMillis(),
      )
    dao.insertUser(newUser)
    sessionStore.setActiveUserId(newUser.uid)
    return Result.success(newUser)
  }

  suspend fun signOut() {
    sessionStore.setActiveUserId(null)
  }

  suspend fun submitComplaint(
    citizen: UserEntity,
    category: ComplaintCategory,
    title: String,
    description: String,
    locationAddress: String,
    latitude: Double?,
    longitude: Double?,
    photoUri: String?,
  ): Result<ComplaintEntity> {
    val cleanTitle = title.trim()
    val cleanDesc = description.trim()
    val cleanLoc = locationAddress.trim()
    if (cleanTitle.length < 4) {
      return Result.failure(IllegalArgumentException("Title must be at least 4 characters."))
    }
    if (cleanDesc.length < 10) {
      return Result.failure(IllegalArgumentException("Please describe the problem (min 10 chars)."))
    }
    if (cleanLoc.length < 3) {
      return Result.failure(IllegalArgumentException("Please enter or capture the issue location."))
    }

    val admins = dao.observeUsersByRole(UserRole.ADMIN).first()
    val now = System.currentTimeMillis()
    val year = Calendar.getInstance().get(Calendar.YEAR)
    val complaintId = "cmp_${UUID.randomUUID().toString().take(10)}"

    val created =
      dao.submitComplaintAtomically(
        year = year,
        buildComplaint = { refCode ->
          ComplaintEntity(
            complaintId = complaintId,
            referenceCode = refCode,
            citizenId = citizen.uid,
            citizenName = citizen.fullName,
            title = cleanTitle,
            description = cleanDesc,
            category = category,
            photoUri = photoUri,
            locationAddress = cleanLoc,
            latitude = latitude,
            longitude = longitude,
            suggestedDepartmentId = category.suggestedDepartmentId,
            departmentId = "admin_review",
            priority = ComplaintPriority.MEDIUM,
            status = ComplaintStatus.SUBMITTED,
            createdAt = now,
            updatedAt = now,
          )
        },
        buildUpdate = { complaint ->
          ComplaintUpdateEntity(
            updateId = "upd_${UUID.randomUUID().toString().take(10)}",
            complaintId = complaint.complaintId,
            oldStatus = null,
            newStatus = ComplaintStatus.SUBMITTED,
            actorUid = citizen.uid,
            actorName = citizen.fullName,
            actorRole = citizen.role,
            remarks =
              "Submitted under ${category.label}. Suggested department: ${category.departmentNote}.",
            evidenceUri = photoUri,
            createdAt = now,
          )
        },
        buildNotifications = { complaint ->
          val adminNotices =
            admins.map { admin ->
              NotificationEntity(
                notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
                recipientUid = admin.uid,
                complaintId = complaint.complaintId,
                referenceCode = complaint.referenceCode,
                title = "New Complaint ${complaint.referenceCode}",
                message = "${citizen.fullName} reported ${complaint.title} (${category.label}).",
                createdAt = now,
              )
            }
          val citizenNotice =
            NotificationEntity(
              notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
              recipientUid = citizen.uid,
              complaintId = complaint.complaintId,
              referenceCode = complaint.referenceCode,
              title = "Complaint Received",
              message = "Reference ${complaint.referenceCode} has been queued for admin review.",
              createdAt = now,
            )
          adminNotices + citizenNotice
        },
      )
    return Result.success(created)
  }

  suspend fun adminMarkUnderReview(admin: UserEntity, complaintId: String, remarks: String): Result<Unit> {
    if (admin.role != UserRole.ADMIN) {
      return Result.failure(SecurityException("Only an administrator can review complaints."))
    }
    val complaint = dao.getComplaintById(complaintId)
      ?: return Result.failure(IllegalArgumentException("Complaint not found."))
    val now = System.currentTimeMillis()
    val updated = complaint.copy(status = ComplaintStatus.UNDER_REVIEW, updatedAt = now)
    val note = remarks.trim().ifBlank { "Admin started reviewing details and routing." }
    dao.transitionComplaintAtomically(
      updatedComplaint = updated,
      auditEntry =
        ComplaintUpdateEntity(
          updateId = "upd_${UUID.randomUUID().toString().take(10)}",
          complaintId = complaintId,
          oldStatus = complaint.status,
          newStatus = ComplaintStatus.UNDER_REVIEW,
          actorUid = admin.uid,
          actorName = admin.fullName,
          actorRole = UserRole.ADMIN,
          remarks = note,
          createdAt = now,
        ),
      notifications =
        listOf(
          NotificationEntity(
            notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
            recipientUid = complaint.citizenId,
            complaintId = complaintId,
            referenceCode = complaint.referenceCode,
            title = "Under Admin Review",
            message = "${complaint.referenceCode}: $note",
            createdAt = now,
          )
        ),
    )
    return Result.success(Unit)
  }

  suspend fun adminAssignComplaint(
    admin: UserEntity,
    complaintId: String,
    correctedCategory: ComplaintCategory,
    priority: ComplaintPriority,
    departmentId: String,
    staffUid: String,
    remarks: String,
  ): Result<Unit> {
    if (admin.role != UserRole.ADMIN) {
      return Result.failure(SecurityException("Only an administrator can assign complaints."))
    }
    val complaint = dao.getComplaintById(complaintId)
      ?: return Result.failure(IllegalArgumentException("Complaint not found."))
    val staff = dao.getUserById(staffUid)
      ?: return Result.failure(IllegalArgumentException("Please select an authorised staff member."))
    if (staff.role != UserRole.STAFF) {
      return Result.failure(IllegalArgumentException("Selected account is not department staff."))
    }
    val now = System.currentTimeMillis()
    val note =
      remarks.trim().ifBlank {
        "Approved ${correctedCategory.label} ($priority) and assigned to ${staff.fullName}."
      }
    val updated =
      complaint.copy(
        category = correctedCategory,
        priority = priority,
        departmentId = departmentId,
        assignedStaffId = staff.uid,
        assignedStaffName = staff.fullName,
        status = ComplaintStatus.ASSIGNED,
        updatedAt = now,
      )
    dao.transitionComplaintAtomically(
      updatedComplaint = updated,
      auditEntry =
        ComplaintUpdateEntity(
          updateId = "upd_${UUID.randomUUID().toString().take(10)}",
          complaintId = complaintId,
          oldStatus = complaint.status,
          newStatus = ComplaintStatus.ASSIGNED,
          actorUid = admin.uid,
          actorName = admin.fullName,
          actorRole = UserRole.ADMIN,
          remarks = note,
          createdAt = now,
        ),
      notifications =
        listOf(
          NotificationEntity(
            notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
            recipientUid = complaint.citizenId,
            complaintId = complaintId,
            referenceCode = complaint.referenceCode,
            title = "Assigned to Department",
            message = "${complaint.referenceCode} assigned to ${staff.fullName}.",
            createdAt = now,
          ),
          NotificationEntity(
            notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
            recipientUid = staff.uid,
            complaintId = complaintId,
            referenceCode = complaint.referenceCode,
            title = "New Assignment: ${complaint.referenceCode}",
            message = "${complaint.title} (${priority.label} priority) at ${complaint.locationAddress}.",
            createdAt = now,
          ),
        ),
    )
    return Result.success(Unit)
  }

  suspend fun adminRejectComplaint(
    admin: UserEntity,
    complaintId: String,
    reason: String,
  ): Result<Unit> {
    if (admin.role != UserRole.ADMIN) {
      return Result.failure(SecurityException("Only an administrator can reject complaints."))
    }
    val cleanReason = reason.trim()
    if (cleanReason.length < 5) {
      return Result.failure(IllegalArgumentException("Please provide a clear rejection reason."))
    }
    val complaint = dao.getComplaintById(complaintId)
      ?: return Result.failure(IllegalArgumentException("Complaint not found."))
    val now = System.currentTimeMillis()
    val updated =
      complaint.copy(
        status = ComplaintStatus.REJECTED,
        rejectionReason = cleanReason,
        updatedAt = now,
      )
    dao.transitionComplaintAtomically(
      updatedComplaint = updated,
      auditEntry =
        ComplaintUpdateEntity(
          updateId = "upd_${UUID.randomUUID().toString().take(10)}",
          complaintId = complaintId,
          oldStatus = complaint.status,
          newStatus = ComplaintStatus.REJECTED,
          actorUid = admin.uid,
          actorName = admin.fullName,
          actorRole = UserRole.ADMIN,
          remarks = "Rejected: $cleanReason",
          createdAt = now,
        ),
      notifications =
        listOf(
          NotificationEntity(
            notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
            recipientUid = complaint.citizenId,
            complaintId = complaintId,
            referenceCode = complaint.referenceCode,
            title = "Complaint Rejected",
            message = "${complaint.referenceCode}: $cleanReason",
            createdAt = now,
          )
        ),
    )
    return Result.success(Unit)
  }

  suspend fun staffUpdateProgress(
    staff: UserEntity,
    complaintId: String,
    targetStatus: ComplaintStatus,
    remarks: String,
    evidenceUri: String?,
  ): Result<Unit> {
    if (staff.role != UserRole.STAFF) {
      return Result.failure(SecurityException("Only department staff can update work progress."))
    }
    val complaint = dao.getComplaintById(complaintId)
      ?: return Result.failure(IllegalArgumentException("Complaint not found."))
    if (complaint.assignedStaffId != staff.uid && complaint.departmentId != staff.departmentId) {
      return Result.failure(SecurityException("This complaint is not assigned to your department."))
    }
    val cleanRemarks = remarks.trim()
    if (targetStatus == ComplaintStatus.ON_HOLD && cleanRemarks.length < 5) {
      return Result.failure(IllegalArgumentException("A reason is required when placing work On Hold."))
    }
    if (targetStatus == ComplaintStatus.AWAITING_VERIFICATION && cleanRemarks.length < 5) {
      return Result.failure(
        IllegalArgumentException("Please add completion remarks before submitting for verification.")
      )
    }
    val now = System.currentTimeMillis()
    val effectiveRemarks =
      cleanRemarks.ifBlank {
        when (targetStatus) {
          ComplaintStatus.IN_PROGRESS -> "Staff accepted work and started field inspection."
          else -> "Progress updated to ${targetStatus.label}."
        }
      }
    val updated =
      complaint.copy(
        status = targetStatus,
        assignedStaffId = complaint.assignedStaffId ?: staff.uid,
        assignedStaffName = complaint.assignedStaffName ?: staff.fullName,
        completionRemarks =
          if (targetStatus == ComplaintStatus.AWAITING_VERIFICATION) effectiveRemarks
          else complaint.completionRemarks,
        completionPhotoUri = evidenceUri ?: complaint.completionPhotoUri,
        updatedAt = now,
      )
    val admins = dao.observeUsersByRole(UserRole.ADMIN).first()
    val notifications = buildList {
      add(
        NotificationEntity(
          notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
          recipientUid = complaint.citizenId,
          complaintId = complaintId,
          referenceCode = complaint.referenceCode,
          title = "Status: ${targetStatus.label}",
          message = "${complaint.referenceCode}: $effectiveRemarks",
          createdAt = now,
        )
      )
      if (targetStatus == ComplaintStatus.AWAITING_VERIFICATION) {
        admins.forEach { admin ->
          add(
            NotificationEntity(
              notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
              recipientUid = admin.uid,
              complaintId = complaintId,
              referenceCode = complaint.referenceCode,
              title = "Verify Completion: ${complaint.referenceCode}",
              message = "${staff.fullName} submitted completion evidence for review.",
              createdAt = now,
            )
          )
        }
      }
    }
    dao.transitionComplaintAtomically(
      updatedComplaint = updated,
      auditEntry =
        ComplaintUpdateEntity(
          updateId = "upd_${UUID.randomUUID().toString().take(10)}",
          complaintId = complaintId,
          oldStatus = complaint.status,
          newStatus = targetStatus,
          actorUid = staff.uid,
          actorName = staff.fullName,
          actorRole = UserRole.STAFF,
          remarks = effectiveRemarks,
          evidenceUri = evidenceUri,
          createdAt = now,
        ),
      notifications = notifications,
    )
    return Result.success(Unit)
  }

  suspend fun adminVerifyCompletion(
    admin: UserEntity,
    complaintId: String,
    approve: Boolean,
    remarks: String,
  ): Result<Unit> {
    if (admin.role != UserRole.ADMIN) {
      return Result.failure(SecurityException("Only an administrator can verify resolution."))
    }
    val complaint = dao.getComplaintById(complaintId)
      ?: return Result.failure(IllegalArgumentException("Complaint not found."))
    val cleanRemarks = remarks.trim()
    if (!approve && cleanRemarks.length < 5) {
      return Result.failure(
        IllegalArgumentException("Please enter instructions when returning work to staff.")
      )
    }
    val now = System.currentTimeMillis()
    val newStatus = if (approve) ComplaintStatus.RESOLVED else ComplaintStatus.IN_PROGRESS
    val note =
      cleanRemarks.ifBlank {
        if (approve) "Completion evidence verified and complaint resolved."
        else "Returned to staff for further work."
      }
    val updated =
      complaint.copy(
        status = newStatus,
        updatedAt = now,
        resolvedAt = if (approve) now else null,
      )
    val notifications = buildList {
      add(
        NotificationEntity(
          notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
          recipientUid = complaint.citizenId,
          complaintId = complaintId,
          referenceCode = complaint.referenceCode,
          title = if (approve) "Complaint Resolved" else "Further Work Requested",
          message = "${complaint.referenceCode}: $note",
          createdAt = now,
        )
      )
      if (!approve && complaint.assignedStaffId != null) {
        add(
          NotificationEntity(
            notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
            recipientUid = complaint.assignedStaffId,
            complaintId = complaintId,
            referenceCode = complaint.referenceCode,
            title = "Returned: ${complaint.referenceCode}",
            message = "Admin returned work: $note",
            createdAt = now,
          )
        )
      }
    }
    dao.transitionComplaintAtomically(
      updatedComplaint = updated,
      auditEntry =
        ComplaintUpdateEntity(
          updateId = "upd_${UUID.randomUUID().toString().take(10)}",
          complaintId = complaintId,
          oldStatus = complaint.status,
          newStatus = newStatus,
          actorUid = admin.uid,
          actorName = admin.fullName,
          actorRole = UserRole.ADMIN,
          remarks = note,
          createdAt = now,
        ),
      notifications = notifications,
    )
    return Result.success(Unit)
  }

  suspend fun requestReopening(
    citizen: UserEntity,
    complaintId: String,
    reason: String,
  ): Result<Unit> {
    val cleanReason = reason.trim()
    if (cleanReason.length < 5) {
      return Result.failure(IllegalArgumentException("Please explain why the issue needs reopening."))
    }
    val complaint = dao.getComplaintById(complaintId)
      ?: return Result.failure(IllegalArgumentException("Complaint not found."))
    if (complaint.citizenId != citizen.uid) {
      return Result.failure(SecurityException("You can only reopen your own complaints."))
    }
    val now = System.currentTimeMillis()
    val updated =
      complaint.copy(
        status = ComplaintStatus.REOPENED,
        updatedAt = now,
        resolvedAt = null,
      )
    val admins = dao.observeUsersByRole(UserRole.ADMIN).first()
    val notifications =
      admins.map { admin ->
        NotificationEntity(
          notificationId = "ntf_${UUID.randomUUID().toString().take(10)}",
          recipientUid = admin.uid,
          complaintId = complaintId,
          referenceCode = complaint.referenceCode,
          title = "Reopen Requested: ${complaint.referenceCode}",
          message = "${citizen.fullName}: $cleanReason",
          createdAt = now,
        )
      }
    dao.transitionComplaintAtomically(
      updatedComplaint = updated,
      auditEntry =
        ComplaintUpdateEntity(
          updateId = "upd_${UUID.randomUUID().toString().take(10)}",
          complaintId = complaintId,
          oldStatus = complaint.status,
          newStatus = ComplaintStatus.REOPENED,
          actorUid = citizen.uid,
          actorName = citizen.fullName,
          actorRole = UserRole.CITIZEN,
          remarks = "Reopening requested: $cleanReason",
          createdAt = now,
        ),
      notifications = notifications,
    )
    return Result.success(Unit)
  }

  suspend fun submitFeedback(
    citizen: UserEntity,
    complaintId: String,
    rating: Int,
    comments: String,
  ): Result<Unit> {
    if (rating !in 1..5) {
      return Result.failure(IllegalArgumentException("Please select a rating between 1 and 5 stars."))
    }
    val complaint = dao.getComplaintById(complaintId)
      ?: return Result.failure(IllegalArgumentException("Complaint not found."))
    if (complaint.citizenId != citizen.uid) {
      return Result.failure(SecurityException("You can rate only your own complaints."))
    }
    dao.insertFeedback(
      FeedbackEntity(
        feedbackId = "fb_${complaintId}",
        complaintId = complaintId,
        citizenId = citizen.uid,
        rating = rating,
        comments = comments.trim().ifBlank { "Rated $rating/5 stars." },
        createdAt = System.currentTimeMillis(),
      )
    )
    return Result.success(Unit)
  }

  suspend fun adminCreateStaffAccount(
    admin: UserEntity,
    fullName: String,
    email: String,
    phone: String,
    departmentId: String,
    password: String,
  ): Result<UserEntity> {
    if (admin.role != UserRole.ADMIN) {
      return Result.failure(SecurityException("Only an admin can provision staff accounts."))
    }
    val cleanName = fullName.trim()
    val cleanEmail = email.trim()
    if (cleanName.length < 2 || !cleanEmail.contains("@") || password.length < 6) {
      return Result.failure(IllegalArgumentException("Enter valid staff name, email, and password (6+ chars)."))
    }
    if (dao.getUserByEmail(cleanEmail) != null) {
      return Result.failure(IllegalStateException("Email is already registered."))
    }
    val staff =
      UserEntity(
        uid = "stf_${UUID.randomUUID().toString().take(8)}",
        fullName = cleanName,
        email = cleanEmail,
        phone = phone.trim().ifBlank { "9876500999" },
        passwordHash = PasswordHasher.hash(password),
        role = UserRole.STAFF,
        departmentId = departmentId,
        active = true,
        createdAt = System.currentTimeMillis(),
      )
    dao.insertUser(staff)
    return Result.success(staff)
  }

  suspend fun markNotificationRead(notificationId: String) {
    dao.markNotificationRead(notificationId)
  }

  suspend fun markAllNotificationsRead(uid: String) {
    dao.markAllNotificationsRead(uid)
  }
}
