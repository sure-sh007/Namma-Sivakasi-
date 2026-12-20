package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CivicRepository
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthSessionState {
  data object Loading : AuthSessionState

  data object Unauthenticated : AuthSessionState

  data class Authenticated(val user: UserEntity) : AuthSessionState
}

@OptIn(ExperimentalCoroutinesApi::class)
class CivicViewModel(private val repository: CivicRepository) : ViewModel() {

  val sessionState: StateFlow<AuthSessionState> =
    repository.activeUserId
      .flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
          flowOf(AuthSessionState.Unauthenticated)
        } else {
          repository.observeUser(uid).flatMapLatest { user ->
            flowOf(
              if (user != null) AuthSessionState.Authenticated(user)
              else AuthSessionState.Unauthenticated
            )
          }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AuthSessionState.Loading,
      )

  val departments: StateFlow<List<DepartmentEntity>> =
    repository
      .observeDepartments()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  val activeStaff: StateFlow<List<UserEntity>> =
    repository
      .observeActiveStaff()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  val allComplaints: StateFlow<List<ComplaintEntity>> =
    sessionState
      .flatMapLatest { state ->
        if (state is AuthSessionState.Authenticated && state.user.role == UserRole.ADMIN) {
          repository.observeAllComplaints()
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  val citizenComplaints: StateFlow<List<ComplaintEntity>> =
    sessionState
      .flatMapLatest { state ->
        if (state is AuthSessionState.Authenticated) {
          repository.observeCitizenComplaints(state.user.uid)
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  val staffComplaints: StateFlow<List<ComplaintEntity>> =
    sessionState
      .flatMapLatest { state ->
        if (state is AuthSessionState.Authenticated && state.user.role == UserRole.STAFF) {
          repository.observeStaffComplaints(
            staffId = state.user.uid,
            departmentId = state.user.departmentId ?: "",
          )
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  val notifications: StateFlow<List<NotificationEntity>> =
    sessionState
      .flatMapLatest { state ->
        if (state is AuthSessionState.Authenticated) {
          repository.observeNotifications(state.user.uid)
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  val unreadNotifications: StateFlow<Int> =
    sessionState
      .flatMapLatest { state ->
        if (state is AuthSessionState.Authenticated) {
          repository.observeUnreadNotificationCount(state.user.uid)
        } else {
          flowOf(0)
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _authError = MutableStateFlow<String?>(null)
  val authError: StateFlow<String?> = _authError.asStateFlow()

  private val _feedbackBanner = MutableStateFlow<String?>(null)
  val feedbackBanner: StateFlow<String?> = _feedbackBanner.asStateFlow()

  fun clearAuthError() {
    _authError.value = null
  }

  fun clearBanner() {
    _feedbackBanner.value = null
  }

  fun observeComplaint(complaintId: String): Flow<ComplaintEntity?> =
    repository.observeComplaint(complaintId)

  fun observeUpdates(complaintId: String): Flow<List<ComplaintUpdateEntity>> =
    repository.observeComplaintUpdates(complaintId)

  fun observeFeedback(complaintId: String): Flow<FeedbackEntity?> =
    repository.observeFeedback(complaintId)

  fun signIn(email: String, password: String) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      _authError.value = null
      repository.signIn(email, password).onFailure { err ->
        _authError.value = err.message ?: "Sign in failed."
      }
      _isBusy.value = false
    }
  }

  fun quickDemoSignIn(uid: String) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      _authError.value = null
      repository.quickDemoSignIn(uid).onFailure { err ->
        _authError.value = err.message ?: "Demo sign in failed."
      }
      _isBusy.value = false
    }
  }

  fun registerCitizen(fullName: String, email: String, phone: String, password: String) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      _authError.value = null
      repository.registerCitizen(fullName, email, phone, password).onFailure { err ->
        _authError.value = err.message ?: "Registration failed."
      }
      _isBusy.value = false
    }
  }

  fun signOut() {
    viewModelScope.launch {
      repository.signOut()
      _feedbackBanner.value = null
      _authError.value = null
    }
  }

  fun submitComplaint(
    citizen: UserEntity,
    category: ComplaintCategory,
    title: String,
    description: String,
    locationAddress: String,
    latitude: Double?,
    longitude: Double?,
    photoUri: String?,
    onSuccess: (ComplaintEntity) -> Unit,
  ) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .submitComplaint(
          citizen = citizen,
          category = category,
          title = title,
          description = description,
          locationAddress = locationAddress,
          latitude = latitude,
          longitude = longitude,
          photoUri = photoUri,
        )
        .onSuccess { created ->
          _feedbackBanner.value = "Complaint ${created.referenceCode} submitted."
          onSuccess(created)
        }
        .onFailure { err ->
          _feedbackBanner.value = err.message ?: "Failed to submit complaint."
        }
      _isBusy.value = false
    }
  }

  fun adminMarkUnderReview(admin: UserEntity, complaintId: String, remarks: String) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .adminMarkUnderReview(admin, complaintId, remarks)
        .onSuccess { _feedbackBanner.value = "Marked as Under Review." }
        .onFailure { _feedbackBanner.value = it.message ?: "Action failed." }
      _isBusy.value = false
    }
  }

  fun adminAssignComplaint(
    admin: UserEntity,
    complaintId: String,
    correctedCategory: ComplaintCategory,
    priority: ComplaintPriority,
    departmentId: String,
    staffUid: String,
    remarks: String,
    onDone: () -> Unit = {},
  ) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .adminAssignComplaint(
          admin = admin,
          complaintId = complaintId,
          correctedCategory = correctedCategory,
          priority = priority,
          departmentId = departmentId,
          staffUid = staffUid,
          remarks = remarks,
        )
        .onSuccess {
          _feedbackBanner.value = "Department & staff assigned."
          onDone()
        }
        .onFailure { _feedbackBanner.value = it.message ?: "Assignment failed." }
      _isBusy.value = false
    }
  }

  fun adminRejectComplaint(
    admin: UserEntity,
    complaintId: String,
    reason: String,
    onDone: () -> Unit = {},
  ) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .adminRejectComplaint(admin, complaintId, reason)
        .onSuccess {
          _feedbackBanner.value = "Complaint rejected with reason."
          onDone()
        }
        .onFailure { _feedbackBanner.value = it.message ?: "Rejection failed." }
      _isBusy.value = false
    }
  }

  fun adminVerifyCompletion(
    admin: UserEntity,
    complaintId: String,
    approve: Boolean,
    remarks: String,
    onDone: () -> Unit = {},
  ) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .adminVerifyCompletion(admin, complaintId, approve, remarks)
        .onSuccess {
          _feedbackBanner.value =
            if (approve) "Complaint verified and resolved." else "Returned to staff for further work."
          onDone()
        }
        .onFailure { _feedbackBanner.value = it.message ?: "Verification failed." }
      _isBusy.value = false
    }
  }

  fun staffUpdateProgress(
    staff: UserEntity,
    complaintId: String,
    targetStatus: ComplaintStatus,
    remarks: String,
    evidenceUri: String?,
    onDone: () -> Unit = {},
  ) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .staffUpdateProgress(staff, complaintId, targetStatus, remarks, evidenceUri)
        .onSuccess {
          _feedbackBanner.value = "Updated status to ${targetStatus.label}."
          onDone()
        }
        .onFailure { _feedbackBanner.value = it.message ?: "Update failed." }
      _isBusy.value = false
    }
  }

  fun requestReopening(citizen: UserEntity, complaintId: String, reason: String) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .requestReopening(citizen, complaintId, reason)
        .onSuccess { _feedbackBanner.value = "Reopening request submitted to admin." }
        .onFailure { _feedbackBanner.value = it.message ?: "Could not request reopening." }
      _isBusy.value = false
    }
  }

  fun submitFeedback(citizen: UserEntity, complaintId: String, rating: Int, comments: String) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .submitFeedback(citizen, complaintId, rating, comments)
        .onSuccess { _feedbackBanner.value = "Thank you for your feedback!" }
        .onFailure { _feedbackBanner.value = it.message ?: "Could not save feedback." }
      _isBusy.value = false
    }
  }

  fun adminCreateStaff(
    admin: UserEntity,
    fullName: String,
    email: String,
    phone: String,
    departmentId: String,
    password: String,
    onDone: () -> Unit = {},
  ) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      repository
        .adminCreateStaffAccount(admin, fullName, email, phone, departmentId, password)
        .onSuccess { created ->
          _feedbackBanner.value = "Staff account created for ${created.fullName}."
          onDone()
        }
        .onFailure { _feedbackBanner.value = it.message ?: "Could not create staff account." }
      _isBusy.value = false
    }
  }

  fun markNotificationRead(notificationId: String) {
    viewModelScope.launch { repository.markNotificationRead(notificationId) }
  }

  fun markAllNotificationsRead(uid: String) {
    viewModelScope.launch { repository.markAllNotificationsRead(uid) }
  }
}
