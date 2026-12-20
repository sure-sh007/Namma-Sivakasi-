package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.UserEntity
import com.example.domain.ComplaintCategory
import com.example.domain.UserRole
import com.example.ui.screens.AdminComplaintsScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminReportsScreen
import com.example.ui.screens.AdminReviewAssignScreen
import com.example.ui.screens.CitizenHomeScreen
import com.example.ui.screens.ComplaintDetailsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MyComplaintsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.ReportProblemScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StaffDashboardScreen
import com.example.ui.screens.StaffDetailScreen
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.CivicNavySoft
import kotlinx.coroutines.delay

private enum class AuthRoute {
  LOGIN,
  REGISTER,
}

private data class NavTab(
  val label: String,
  val icon: ImageVector,
  val badgeCount: Int = 0,
)

@Composable
fun NammaSivakasiApp(viewModel: CivicViewModel) {
  var splashComplete by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay(900L)
    splashComplete = true
  }

  val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
  val authError by viewModel.authError.collectAsStateWithLifecycle()
  val banner by viewModel.feedbackBanner.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(banner) {
    if (!banner.isNullOrBlank()) {
      snackbarHostState.showSnackbar(banner!!)
      viewModel.clearBanner()
    }
  }

  if (!splashComplete || sessionState is AuthSessionState.Loading) {
    SplashScreen()
    return
  }

  when (val state = sessionState) {
    AuthSessionState.Unauthenticated,
    AuthSessionState.Loading -> {
      var authRoute by rememberSaveable { mutableStateOf(AuthRoute.LOGIN) }
      if (authRoute == AuthRoute.REGISTER) {
        BackHandler { authRoute = AuthRoute.LOGIN }
        RegisterScreen(
          isBusy = isBusy,
          errorMessage = authError,
          onRegister = viewModel::registerCitizen,
          onBack = {
            viewModel.clearAuthError()
            authRoute = AuthRoute.LOGIN
          },
          onClearError = viewModel::clearAuthError,
        )
      } else {
        LoginScreen(
          isBusy = isBusy,
          errorMessage = authError,
          onSignIn = viewModel::signIn,
          onQuickDemoSignIn = viewModel::quickDemoSignIn,
          onNavigateToRegister = {
            viewModel.clearAuthError()
            authRoute = AuthRoute.REGISTER
          },
          onClearError = viewModel::clearAuthError,
        )
      }
    }

    is AuthSessionState.Authenticated -> {
      AuthenticatedShell(
        user = state.user,
        viewModel = viewModel,
        snackbarHostState = snackbarHostState,
      )
    }
  }
}

@Composable
private fun AuthenticatedShell(
  user: UserEntity,
  viewModel: CivicViewModel,
  snackbarHostState: SnackbarHostState,
) {
  val citizenComplaints by viewModel.citizenComplaints.collectAsStateWithLifecycle()
  val allComplaints by viewModel.allComplaints.collectAsStateWithLifecycle()
  val staffComplaints by viewModel.staffComplaints.collectAsStateWithLifecycle()
  val departments by viewModel.departments.collectAsStateWithLifecycle()
  val activeStaff by viewModel.activeStaff.collectAsStateWithLifecycle()
  val notifications by viewModel.notifications.collectAsStateWithLifecycle()
  val unreadCount by viewModel.unreadNotifications.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

  var selectedTab by rememberSaveable(user.uid) { mutableIntStateOf(0) }
  var selectedComplaintId by rememberSaveable(user.uid) { mutableStateOf<String?>(null) }
  var showReportForm by rememberSaveable(user.uid) { mutableStateOf(false) }
  var preselectedCategoryName by rememberSaveable(user.uid) { mutableStateOf<String?>(null) }
  var showNotificationsOverlay by rememberSaveable(user.uid) { mutableStateOf(false) }

  val tabs =
    when (user.role) {
      UserRole.CITIZEN ->
        listOf(
          NavTab("Home", Icons.Rounded.Home),
          NavTab("My Complaints", Icons.Rounded.ListAlt),
          NavTab("Notifications", Icons.Rounded.Notifications, badgeCount = unreadCount),
          NavTab("Profile", Icons.Rounded.Person),
        )
      UserRole.ADMIN ->
        listOf(
          NavTab("Dashboard", Icons.Rounded.Dashboard),
          NavTab("Complaints", Icons.Rounded.ListAlt),
          NavTab("Reports", Icons.Rounded.Assessment),
          NavTab("Profile", Icons.Rounded.Person),
        )
      UserRole.STAFF ->
        listOf(
          NavTab("Work Queue", Icons.Rounded.Engineering),
          NavTab("Notifications", Icons.Rounded.Notifications, badgeCount = unreadCount),
          NavTab("Profile", Icons.Rounded.Person),
        )
    }

  if (showReportForm) {
    BackHandler { showReportForm = false }
    val initialCat =
      preselectedCategoryName?.let { name ->
        enumValues<ComplaintCategory>().firstOrNull { it.name == name }
      }
    ReportProblemScreen(
      user = user,
      initialCategory = initialCat,
      isBusy = isBusy,
      onSubmit = { cat, title, desc, loc, lat, lng, photoUri ->
        viewModel.submitComplaint(user, cat, title, desc, loc, lat, lng, photoUri) { created ->
          showReportForm = false
          selectedComplaintId = created.complaintId
        }
      },
      onBack = { showReportForm = false },
    )
    return
  }

  val openComplaintId = selectedComplaintId
  if (openComplaintId != null) {
    BackHandler { selectedComplaintId = null }
    val complaint by
      viewModel.observeComplaint(openComplaintId).collectAsStateWithLifecycle(initialValue = null)
    val updates by
      viewModel.observeUpdates(openComplaintId).collectAsStateWithLifecycle(initialValue = emptyList())
    val feedback by
      viewModel.observeFeedback(openComplaintId).collectAsStateWithLifecycle(initialValue = null)

    when (user.role) {
      UserRole.ADMIN ->
        AdminReviewAssignScreen(
          complaint = complaint,
          updates = updates,
          departments = departments,
          staffList = activeStaff,
          isBusy = isBusy,
          onMarkUnderReview = { remarks ->
            viewModel.adminMarkUnderReview(user, openComplaintId, remarks)
          },
          onAssign = { cat, prio, deptId, staffUid, remarks ->
            viewModel.adminAssignComplaint(user, openComplaintId, cat, prio, deptId, staffUid, remarks)
          },
          onReject = { reason ->
            viewModel.adminRejectComplaint(user, openComplaintId, reason)
          },
          onVerify = { approve, remarks ->
            viewModel.adminVerifyCompletion(user, openComplaintId, approve, remarks)
          },
          onBack = { selectedComplaintId = null },
        )

      UserRole.STAFF ->
        StaffDetailScreen(
          staff = user,
          complaint = complaint,
          updates = updates,
          isBusy = isBusy,
          onSubmitUpdate = { targetStatus, remarks, evidenceUri ->
            viewModel.staffUpdateProgress(user, openComplaintId, targetStatus, remarks, evidenceUri)
          },
          onBack = { selectedComplaintId = null },
        )

      UserRole.CITIZEN ->
        ComplaintDetailsScreen(
          currentUser = user,
          complaint = complaint,
          updates = updates,
          feedback = feedback,
          isBusy = isBusy,
          onSubmitFeedback = { rating, comments ->
            viewModel.submitFeedback(user, openComplaintId, rating, comments)
          },
          onRequestReopening = { reason ->
            viewModel.requestReopening(user, openComplaintId, reason)
          },
          onBack = { selectedComplaintId = null },
        )
    }
    return
  }

  if (showNotificationsOverlay) {
    BackHandler { showNotificationsOverlay = false }
    Scaffold(
      snackbarHost = { SnackbarHost(snackbarHostState) },
      contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
      Box(modifier = Modifier.fillMaxSize().padding(padding)) {
        NotificationsScreen(
          notifications = notifications,
          onMarkAllRead = { viewModel.markAllNotificationsRead(user.uid) },
          onNotificationClick = { notice ->
            viewModel.markNotificationRead(notice.notificationId)
            showNotificationsOverlay = false
            selectedComplaintId = notice.complaintId
          },
        )
      }
    }
    return
  }

  if (selectedTab != 0) {
    BackHandler { selectedTab = 0 }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      snackbarHost = { SnackbarHost(snackbarHostState) },
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useRail) {
          NavigationBar(containerColor = Color.White) {
            tabs.forEachIndexed { index, tab ->
              NavigationBarItem(
                selected = selectedTab == index,
                onClick = { selectedTab = index },
                icon = {
                  BadgedBox(
                    badge = {
                      if (tab.badgeCount > 0) {
                        Badge { Text(tab.badgeCount.toString()) }
                      }
                    }
                  ) {
                    Icon(tab.icon, contentDescription = tab.label)
                  }
                },
                label = { Text(tab.label) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = CivicNavy,
                    selectedTextColor = CivicNavy,
                    indicatorColor = CivicNavySoft,
                  ),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(
            containerColor = Color.White,
            modifier = Modifier.fillMaxHeight(),
          ) {
            tabs.forEachIndexed { index, tab ->
              NavigationRailItem(
                selected = selectedTab == index,
                onClick = { selectedTab = index },
                icon = {
                  BadgedBox(
                    badge = {
                      if (tab.badgeCount > 0) {
                        Badge { Text(tab.badgeCount.toString()) }
                      }
                    }
                  ) {
                    Icon(tab.icon, contentDescription = tab.label)
                  }
                },
                label = { Text(tab.label) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = CivicNavy,
                    selectedTextColor = CivicNavy,
                    indicatorColor = CivicNavySoft,
                  ),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when (user.role) {
            UserRole.CITIZEN -> {
              when (selectedTab) {
                0 ->
                  CitizenHomeScreen(
                    user = user,
                    complaints = citizenComplaints,
                    unreadNotifications = unreadCount,
                    onReportProblem = { cat ->
                      preselectedCategoryName = cat?.name
                      showReportForm = true
                    },
                    onViewAllComplaints = { selectedTab = 1 },
                    onOpenComplaint = { id -> selectedComplaintId = id },
                    onOpenNotifications = { selectedTab = 2 },
                    onOpenProfile = { selectedTab = 3 },
                  )
                1 ->
                  MyComplaintsScreen(
                    complaints = citizenComplaints,
                    onOpenComplaint = { id -> selectedComplaintId = id },
                    onReportNew = {
                      preselectedCategoryName = null
                      showReportForm = true
                    },
                  )
                2 ->
                  NotificationsScreen(
                    notifications = notifications,
                    onMarkAllRead = { viewModel.markAllNotificationsRead(user.uid) },
                    onNotificationClick = { notice ->
                      viewModel.markNotificationRead(notice.notificationId)
                      selectedComplaintId = notice.complaintId
                    },
                  )
                else -> ProfileScreen(user = user, onSignOut = viewModel::signOut)
              }
            }

            UserRole.ADMIN -> {
              when (selectedTab) {
                0 ->
                  AdminDashboardScreen(
                    complaints = allComplaints,
                    unreadNotifications = unreadCount,
                    onOpenComplaint = { id -> selectedComplaintId = id },
                    onViewAllComplaints = { selectedTab = 1 },
                    onOpenReports = { selectedTab = 2 },
                    onOpenNotifications = { showNotificationsOverlay = true },
                  )
                1 ->
                  AdminComplaintsScreen(
                    complaints = allComplaints,
                    onOpenComplaint = { id -> selectedComplaintId = id },
                  )
                2 ->
                  AdminReportsScreen(
                    complaints = allComplaints,
                    departments = departments,
                    staffList = activeStaff,
                    isBusy = isBusy,
                    onCreateStaff = { name, email, phone, deptId, pwd, done ->
                      viewModel.adminCreateStaff(user, name, email, phone, deptId, pwd, done)
                    },
                  )
                else -> ProfileScreen(user = user, onSignOut = viewModel::signOut)
              }
            }

            UserRole.STAFF -> {
              when (selectedTab) {
                0 ->
                  StaffDashboardScreen(
                    staff = user,
                    complaints = staffComplaints,
                    unreadNotifications = unreadCount,
                    onOpenComplaint = { id -> selectedComplaintId = id },
                    onOpenNotifications = { selectedTab = 1 },
                  )
                1 ->
                  NotificationsScreen(
                    notifications = notifications,
                    onMarkAllRead = { viewModel.markAllNotificationsRead(user.uid) },
                    onNotificationClick = { notice ->
                      viewModel.markNotificationRead(notice.notificationId)
                      selectedComplaintId = notice.complaintId
                    },
                  )
                else -> ProfileScreen(user = user, onSignOut = viewModel::signOut)
              }
            }
          }
        }
      }
    }
  }
}
