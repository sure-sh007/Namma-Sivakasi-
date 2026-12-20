package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.domain.UserRole
import kotlinx.coroutines.flow.Flow

@Dao
interface CivicDao {
  // Users
  @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
  fun observeUser(uid: String): Flow<UserEntity?>

  @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
  suspend fun getUserById(uid: String): UserEntity?

  @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
  suspend fun getUserByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users ORDER BY role ASC, fullName ASC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT * FROM users WHERE role = :role AND active = 1 ORDER BY fullName ASC")
  fun observeUsersByRole(role: UserRole): Flow<List<UserEntity>>

  @Query("SELECT * FROM users WHERE role = 'STAFF' AND departmentId = :departmentId AND active = 1 ORDER BY fullName ASC")
  fun observeStaffForDepartment(departmentId: String): Flow<List<UserEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUser(user: UserEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertUsers(users: List<UserEntity>)

  @Query("UPDATE users SET role = :role, departmentId = :departmentId WHERE uid = :uid")
  suspend fun updateUserRole(uid: String, role: UserRole, departmentId: String?)

  // Departments
  @Query("SELECT * FROM departments WHERE active = 1 ORDER BY name ASC")
  fun observeDepartments(): Flow<List<DepartmentEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertDepartments(departments: List<DepartmentEntity>)

  // Complaints
  @Query("SELECT * FROM complaints ORDER BY updatedAt DESC")
  fun observeAllComplaints(): Flow<List<ComplaintEntity>>

  @Query("SELECT * FROM complaints WHERE citizenId = :citizenId ORDER BY updatedAt DESC")
  fun observeCitizenComplaints(citizenId: String): Flow<List<ComplaintEntity>>

  @Query("SELECT * FROM complaints WHERE assignedStaffId = :staffId OR departmentId = :departmentId ORDER BY updatedAt DESC")
  fun observeStaffComplaints(staffId: String, departmentId: String): Flow<List<ComplaintEntity>>

  @Query("SELECT * FROM complaints WHERE complaintId = :complaintId LIMIT 1")
  fun observeComplaint(complaintId: String): Flow<ComplaintEntity?>

  @Query("SELECT * FROM complaints WHERE complaintId = :complaintId LIMIT 1")
  suspend fun getComplaintById(complaintId: String): ComplaintEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComplaint(complaint: ComplaintEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertComplaints(complaints: List<ComplaintEntity>)

  @Update
  suspend fun updateComplaint(complaint: ComplaintEntity)

  // Updates (Immutable Audit History)
  @Query("SELECT * FROM complaint_updates WHERE complaintId = :complaintId ORDER BY createdAt ASC")
  fun observeUpdates(complaintId: String): Flow<List<ComplaintUpdateEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertUpdate(update: ComplaintUpdateEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertUpdates(updates: List<ComplaintUpdateEntity>)

  // Notifications
  @Query("SELECT * FROM notifications WHERE recipientUid = :uid ORDER BY createdAt DESC")
  fun observeNotifications(uid: String): Flow<List<NotificationEntity>>

  @Query("SELECT COUNT(*) FROM notifications WHERE recipientUid = :uid AND isRead = 0")
  fun observeUnreadNotificationCount(uid: String): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertNotification(notification: NotificationEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertNotifications(notifications: List<NotificationEntity>)

  @Query("UPDATE notifications SET isRead = 1 WHERE notificationId = :notificationId")
  suspend fun markNotificationRead(notificationId: String)

  @Query("UPDATE notifications SET isRead = 1 WHERE recipientUid = :uid")
  suspend fun markAllNotificationsRead(uid: String)

  // Feedback
  @Query("SELECT * FROM feedback WHERE complaintId = :complaintId LIMIT 1")
  fun observeFeedbackForComplaint(complaintId: String): Flow<FeedbackEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFeedback(feedback: FeedbackEntity)

  // Reference Counter
  @Query("SELECT * FROM reference_counter WHERE yearKey = :year LIMIT 1")
  suspend fun getReferenceCounter(year: Int): ReferenceCounterEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertReferenceCounter(counter: ReferenceCounterEntity)

  @Transaction
  suspend fun nextReferenceNumber(year: Int): String {
    val current = getReferenceCounter(year)?.lastNumber ?: 0
    val next = current + 1
    upsertReferenceCounter(ReferenceCounterEntity(yearKey = year, lastNumber = next))
    return "CCS-$year-${next.toString().padStart(4, '0')}"
  }

  @Transaction
  suspend fun submitComplaintAtomically(
    year: Int,
    buildComplaint: (referenceCode: String) -> ComplaintEntity,
    buildUpdate: (complaint: ComplaintEntity) -> ComplaintUpdateEntity,
    buildNotifications: (complaint: ComplaintEntity) -> List<NotificationEntity>,
  ): ComplaintEntity {
    val refCode = nextReferenceNumber(year)
    val complaint = buildComplaint(refCode)
    insertComplaint(complaint)
    insertUpdate(buildUpdate(complaint))
    val notifications = buildNotifications(complaint)
    if (notifications.isNotEmpty()) {
      insertNotifications(notifications)
    }
    return complaint
  }

  @Transaction
  suspend fun transitionComplaintAtomically(
    updatedComplaint: ComplaintEntity,
    auditEntry: ComplaintUpdateEntity,
    notifications: List<NotificationEntity>,
  ) {
    updateComplaint(updatedComplaint)
    insertUpdate(auditEntry)
    if (notifications.isNotEmpty()) {
      insertNotifications(notifications)
    }
  }
}
