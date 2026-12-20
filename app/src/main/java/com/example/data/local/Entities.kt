package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.ComplaintCategory
import com.example.domain.ComplaintPriority
import com.example.domain.ComplaintStatus
import com.example.domain.UserRole

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey val uid: String,
  val fullName: String,
  val email: String,
  val phone: String,
  val passwordHash: String,
  val role: UserRole,
  val departmentId: String? = null,
  val active: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "departments")
data class DepartmentEntity(
  @PrimaryKey val departmentId: String,
  val name: String,
  val categoryKeys: String,
  val active: Boolean = true,
  val description: String,
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
  @PrimaryKey val complaintId: String,
  val referenceCode: String,
  val citizenId: String,
  val citizenName: String,
  val title: String,
  val description: String,
  val category: ComplaintCategory,
  val photoUri: String? = null,
  val locationAddress: String,
  val latitude: Double? = null,
  val longitude: Double? = null,
  val suggestedDepartmentId: String,
  val departmentId: String,
  val assignedStaffId: String? = null,
  val assignedStaffName: String? = null,
  val priority: ComplaintPriority = ComplaintPriority.MEDIUM,
  val status: ComplaintStatus = ComplaintStatus.SUBMITTED,
  val rejectionReason: String? = null,
  val completionRemarks: String? = null,
  val completionPhotoUri: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
  val resolvedAt: Long? = null,
)

@Entity(tableName = "complaint_updates")
data class ComplaintUpdateEntity(
  @PrimaryKey val updateId: String,
  val complaintId: String,
  val oldStatus: ComplaintStatus?,
  val newStatus: ComplaintStatus,
  val actorUid: String,
  val actorName: String,
  val actorRole: UserRole,
  val remarks: String,
  val evidenceUri: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notifications")
data class NotificationEntity(
  @PrimaryKey val notificationId: String,
  val recipientUid: String,
  val complaintId: String,
  val referenceCode: String,
  val title: String,
  val message: String,
  val isRead: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "feedback")
data class FeedbackEntity(
  @PrimaryKey val feedbackId: String,
  val complaintId: String,
  val citizenId: String,
  val rating: Int,
  val comments: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reference_counter")
data class ReferenceCounterEntity(
  @PrimaryKey val yearKey: Int,
  val lastNumber: Int,
)
