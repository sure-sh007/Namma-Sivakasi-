package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ComplaintEntity
import com.example.data.local.ComplaintUpdateEntity
import com.example.data.local.FeedbackEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.UserEntity
import com.example.domain.ComplaintStatus
import com.example.domain.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LocalStorageNoticeCard
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.departmentDisplayName
import com.example.ui.components.formatCivicTimestamp
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.statusStyle
import com.example.ui.theme.CivicError
import com.example.ui.theme.CivicErrorSoft
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.CivicNavySoft
import com.example.ui.theme.CivicOutline
import com.example.ui.theme.CivicSuccess
import com.example.ui.theme.CivicTeal
import com.example.ui.theme.CivicTextSecondary
import com.example.ui.theme.CivicWarning

@Composable
fun ComplaintDetailsScreen(
  currentUser: UserEntity,
  complaint: ComplaintEntity?,
  updates: List<ComplaintUpdateEntity>,
  feedback: FeedbackEntity?,
  isBusy: Boolean,
  onSubmitFeedback: (rating: Int, comments: String) -> Unit,
  onRequestReopening: (reason: String) -> Unit,
  onBack: () -> Unit,
) {
  var showReopenDialog by remember { mutableStateOf(false) }
  var reopenReason by remember { mutableStateOf("") }
  var rating by remember { mutableIntStateOf(5) }
  var feedbackComments by remember { mutableStateOf("") }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Surface(color = CivicNavy, contentColor = Color.White) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("details_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back_button),
            )
          }
          Spacer(Modifier.width(4.dp))
          Text(
            text = "Track Complaint",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
        }
      }
    },
  ) { padding ->
    if (complaint == null) {
      Box(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
        EmptyStateCard(title = "Complaint not found", subtitle = "It may have been removed.")
      }
      return@Scaffold
    }

    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier =
          Modifier.widthIn(max = 680.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header Summary Card
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = complaint.referenceCode,
                style = MaterialTheme.typography.titleLarge,
                color = CivicNavy,
                fontWeight = FontWeight.Bold,
              )
              StatusBadge(status = complaint.status)
            }
            Text(
              text = complaint.title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = complaint.description,
              style = MaterialTheme.typography.bodyMedium,
              color = CivicTextSecondary,
            )

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              PriorityBadge(priority = complaint.priority)
              Surface(color = CivicNavySoft, shape = RoundedCornerShape(50)) {
                Text(
                  text = departmentDisplayName(complaint.departmentId),
                  style = MaterialTheme.typography.labelSmall,
                  color = CivicNavy,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            HorizontalDivider(color = CivicOutline)

            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = CivicTeal,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = complaint.locationAddress,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            if (!complaint.assignedStaffName.isNullOrBlank()) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Build,
                  contentDescription = null,
                  tint = CivicNavy,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "Assigned Staff: ${complaint.assignedStaffName}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }

            if (!complaint.rejectionReason.isNullOrBlank() && complaint.status == ComplaintStatus.REJECTED) {
              Surface(
                color = CivicErrorSoft,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "Rejection Reason: ${complaint.rejectionReason}",
                  style = MaterialTheme.typography.bodySmall,
                  color = CivicError,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          }
        }

        // Photo Evidence Cards
        if (!complaint.photoUri.isNullOrBlank() || !complaint.completionPhotoUri.isNullOrBlank()) {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, CivicOutline),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "Photographic Evidence",
                style = MaterialTheme.typography.titleMedium,
                color = CivicNavy,
              )
              if (!complaint.photoUri.isNullOrBlank()) {
                Text("Citizen Report Photo", style = MaterialTheme.typography.labelSmall, color = CivicTextSecondary)
                AsyncImage(
                  model = complaint.photoUri,
                  contentDescription = stringResource(R.string.cd_complaint_photo),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)),
                )
              }
              if (!complaint.completionPhotoUri.isNullOrBlank()) {
                Text("Staff Completion Photo", style = MaterialTheme.typography.labelSmall, color = CivicSuccess)
                AsyncImage(
                  model = complaint.completionPhotoUri,
                  contentDescription = stringResource(R.string.cd_completion_photo),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)),
                )
              }
            }
          }
        }

        // Chronological Audit Timeline
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Status Timeline",
              style = MaterialTheme.typography.titleMedium,
              color = CivicNavy,
            )
            Spacer(Modifier.height(14.dp))
            updates.forEachIndexed { index, entry ->
              val (_, fg, icon) = statusStyle(entry.newStatus)
              val isLast = index == updates.lastIndex
              Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Box(
                    modifier =
                      Modifier.size(30.dp)
                        .clip(CircleShape)
                        .background(fg),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = icon,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  if (!isLast) {
                    Box(
                      modifier =
                        Modifier.width(2.dp)
                          .fillMaxHeight()
                          .padding(vertical = 2.dp)
                          .background(CivicOutline)
                    )
                  }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 18.dp)) {
                  Text(
                    text = entry.newStatus.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${formatCivicTimestamp(entry.createdAt)} • ${entry.actorName} (${entry.actorRole.label})",
                    style = MaterialTheme.typography.labelSmall,
                    color = CivicTextSecondary,
                  )
                  Spacer(Modifier.height(3.dp))
                  Text(
                    text = entry.remarks,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        // Citizen Feedback & Reopening when Resolved
        if (currentUser.role == UserRole.CITIZEN &&
          currentUser.uid == complaint.citizenId &&
          complaint.status == ComplaintStatus.RESOLVED
        ) {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, CivicOutline),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "Resolution Feedback",
                style = MaterialTheme.typography.titleMedium,
                color = CivicNavy,
              )
              if (feedback != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  repeat(5) { idx ->
                    Icon(
                      imageVector =
                        if (idx < feedback.rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                      contentDescription = null,
                      tint = CivicWarning,
                    )
                  }
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = "${feedback.rating}/5",
                    style = MaterialTheme.typography.labelLarge,
                    color = CivicNavy,
                  )
                }
                Text(
                  text = feedback.comments,
                  style = MaterialTheme.typography.bodyMedium,
                  color = CivicTextSecondary,
                )
              } else {
                Text(
                  text = "Rate how well the civic issue was resolved.",
                  style = MaterialTheme.typography.bodySmall,
                  color = CivicTextSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  (1..5).forEach { star ->
                    IconButton(
                      onClick = { rating = star },
                      modifier = Modifier.testTag("feedback_star_$star"),
                    ) {
                      Icon(
                        imageVector =
                          if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Rate $star stars",
                        tint = CivicWarning,
                        modifier = Modifier.size(28.dp),
                      )
                    }
                  }
                }
                OutlinedTextField(
                  value = feedbackComments,
                  onValueChange = { feedbackComments = it },
                  label = { Text("Comments (optional)") },
                  modifier = Modifier.fillMaxWidth().testTag("feedback_comments_input"),
                )
                Button(
                  onClick = { onSubmitFeedback(rating, feedbackComments) },
                  enabled = !isBusy,
                  colors = ButtonDefaults.buttonColors(containerColor = CivicTeal),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth().testTag("submit_feedback_button"),
                ) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                  Spacer(Modifier.width(6.dp))
                  Text("Submit Feedback")
                }
              }

              OutlinedButton(
                onClick = { showReopenDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("request_reopen_button"),
              ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = CivicNavy)
                Spacer(Modifier.width(6.dp))
                Text("Issue Still Persists? Request Reopening", color = CivicNavy)
              }
            }
          }
        }
        Spacer(Modifier.height(20.dp))
      }
    }
  }

  if (showReopenDialog) {
    AlertDialog(
      onDismissRequest = { showReopenDialog = false },
      title = { Text("Request Reopening") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Explain why ${complaint?.referenceCode} needs further attention from the department.",
            style = MaterialTheme.typography.bodySmall,
          )
          OutlinedTextField(
            value = reopenReason,
            onValueChange = { reopenReason = it },
            label = { Text("Reason") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("reopen_reason_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onRequestReopening(reopenReason)
            reopenReason = ""
            showReopenDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = CivicNavy),
        ) {
          Text("Submit Request")
        }
      },
      dismissButton = {
        TextButton(onClick = { showReopenDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
fun NotificationsScreen(
  notifications: List<NotificationEntity>,
  onMarkAllRead: () -> Unit,
  onNotificationClick: (NotificationEntity) -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    Surface(color = CivicNavy, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Notifications", style = MaterialTheme.typography.titleLarge, color = Color.White)
        if (notifications.any { !it.isRead }) {
          TextButton(onClick = onMarkAllRead, modifier = Modifier.testTag("mark_all_read_button")) {
            Icon(
              imageVector = Icons.Rounded.DoneAll,
              contentDescription = null,
              tint = CivicTeal,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text("Mark all read", color = CivicTeal)
          }
        }
      }
    }

    if (notifications.isEmpty()) {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().padding(16.dp)) {
        EmptyStateCard(
          title = "All caught up",
          subtitle = "Status updates, assignments, and verification alerts will appear here.",
          icon = Icons.Rounded.Notifications,
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(notifications, key = { it.notificationId }) { notice ->
          Card(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onNotificationClick(notice) },
            shape = RoundedCornerShape(16.dp),
            colors =
              CardDefaults.cardColors(
                containerColor =
                  if (notice.isRead) MaterialTheme.colorScheme.surface else CivicNavySoft.copy(alpha = 0.55f)
              ),
            border = BorderStroke(1.dp, CivicOutline),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Box(
                modifier =
                  Modifier.padding(top = 5.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (notice.isRead) CivicOutline else CivicTeal)
              )
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = notice.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CivicNavy,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = formatRelativeTime(notice.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = CivicTextSecondary,
                  )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                  text = notice.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ProfileScreen(
  user: UserEntity,
  onSignOut: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    Surface(color = CivicNavy, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "Profile & Help",
        style = MaterialTheme.typography.titleLarge,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
      )
    }

    Column(
      modifier =
        Modifier.widthIn(max = 680.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CivicOutline),
      ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier.size(56.dp).clip(CircleShape).background(CivicNavy),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = user.fullName.take(2).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(Modifier.width(14.dp))
            Column {
              Text(
                text = user.fullName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Surface(color = CivicNavySoft, shape = RoundedCornerShape(50)) {
                val roleLabel =
                  if (user.role == UserRole.STAFF && !user.departmentId.isNullOrBlank()) {
                    "${user.role.label} • ${departmentDisplayName(user.departmentId)}"
                  } else {
                    user.role.label
                  }
                Text(
                  text = roleLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = CivicNavy,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
          }

          HorizontalDivider(color = CivicOutline)

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Email, contentDescription = null, tint = CivicTextSecondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(user.email, style = MaterialTheme.typography.bodyMedium)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Phone, contentDescription = null, tint = CivicTextSecondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(user.phone, style = MaterialTheme.typography.bodyMedium)
          }
        }
      }

      LocalStorageNoticeCard()

      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CivicOutline),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = CivicNavy)
            Spacer(Modifier.width(8.dp))
            Text("How Namma Sivakasi Works", style = MaterialTheme.typography.titleMedium, color = CivicNavy)
          }
          Text(
            text = "1. Citizens report local issues with category, photo, and location.\n" +
              "2. System creates a unique reference (CCS-YYYY-XXXX) and suggests a department.\n" +
              "3. Administrator reviews, confirms department, and assigns staff.\n" +
              "4. Department staff update progress and upload completion evidence.\n" +
              "5. Admin verifies and closes the issue; citizens can rate or request reopening.",
            style = MaterialTheme.typography.bodySmall,
            color = CivicTextSecondary,
          )
          Text(
            text = "Note: This academic project models civic workflows locally and does not forward directly to an official government portal without formal API integration.",
            style = MaterialTheme.typography.labelSmall,
            color = CivicTextSecondary,
          )
        }
      }

      Button(
        onClick = onSignOut,
        colors = ButtonDefaults.buttonColors(containerColor = CivicError),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button"),
      ) {
        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.action_sign_out), style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
