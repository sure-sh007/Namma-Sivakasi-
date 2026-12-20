package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MediaAndLocationHelper
import com.example.data.local.ComplaintEntity
import com.example.data.local.ComplaintUpdateEntity
import com.example.data.local.UserEntity
import com.example.domain.ComplaintStatus
import com.example.ui.components.ComplaintSummaryCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.departmentDisplayName
import com.example.ui.components.formatCivicTimestamp
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.CivicNavySoft
import com.example.ui.theme.CivicOutline
import com.example.ui.theme.CivicTeal
import com.example.ui.theme.CivicTextSecondary
import kotlinx.coroutines.launch

@Composable
fun StaffDashboardScreen(
  staff: UserEntity,
  complaints: List<ComplaintEntity>,
  unreadNotifications: Int,
  onOpenComplaint: (String) -> Unit,
  onOpenNotifications: () -> Unit,
) {
  var selectedFilter by remember { mutableStateOf("Active") }
  val filters = listOf("Active", "Assigned", "In Progress", "On Hold", "Awaiting Verification", "Resolved", "All")

  val filtered =
    remember(complaints, selectedFilter) {
      complaints.filter { c ->
        when (selectedFilter) {
          "Active" ->
            c.status == ComplaintStatus.ASSIGNED ||
              c.status == ComplaintStatus.IN_PROGRESS ||
              c.status == ComplaintStatus.ON_HOLD
          "Assigned" -> c.status == ComplaintStatus.ASSIGNED
          "In Progress" -> c.status == ComplaintStatus.IN_PROGRESS
          "On Hold" -> c.status == ComplaintStatus.ON_HOLD
          "Awaiting Verification" -> c.status == ComplaintStatus.AWAITING_VERIFICATION
          "Resolved" -> c.status == ComplaintStatus.RESOLVED
          else -> true
        }
      }
    }

  Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    Surface(color = CivicNavy, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Engineering, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(10.dp))
          Column {
            Text(
              text = departmentDisplayName(staff.departmentId ?: "staff"),
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
            )
            Text(
              text = "${staff.fullName} • Work Queue",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFD5E6FA),
            )
          }
        }
        IconButton(
          onClick = onOpenNotifications,
          modifier = Modifier.testTag("staff_notifications_button"),
        ) {
          BadgedBox(
            badge = {
              if (unreadNotifications > 0) {
                Badge(containerColor = CivicTeal, contentColor = Color.White) {
                  Text(unreadNotifications.toString())
                }
              }
            }
          ) {
            Icon(
              imageVector = Icons.Rounded.Notifications,
              contentDescription = stringResource(R.string.cd_notifications),
              tint = Color.White,
            )
          }
        }
      }
    }

    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize().padding(horizontal = 16.dp)) {
      Spacer(Modifier.height(12.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filters) { f ->
          FilterChip(
            selected = selectedFilter == f,
            onClick = { selectedFilter = f },
            label = { Text(f) },
          )
        }
      }
      Spacer(Modifier.height(10.dp))

      if (filtered.isEmpty()) {
        EmptyStateCard(
          title = "No assigned complaints here",
          subtitle = "Tasks assigned to ${departmentDisplayName(staff.departmentId ?: "")} will appear in this queue.",
          icon = Icons.Rounded.Engineering,
        )
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 24.dp),
        ) {
          items(filtered, key = { it.complaintId }) { item ->
            ComplaintSummaryCard(
              complaint = item,
              onClick = { onOpenComplaint(item.complaintId) },
              showCitizenName = true,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffDetailScreen(
  staff: UserEntity,
  complaint: ComplaintEntity?,
  updates: List<ComplaintUpdateEntity>,
  isBusy: Boolean,
  onSubmitUpdate: (
    targetStatus: ComplaintStatus,
    remarks: String,
    evidenceUri: String?,
  ) -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Surface(color = CivicNavy, contentColor = Color.White) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("staff_detail_back")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back_button),
            )
          }
          Spacer(Modifier.width(4.dp))
          Text(
            text = departmentDisplayName(staff.departmentId ?: "Staff Task"),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
        }
      }
    },
  ) { padding ->
    if (complaint == null) {
      Box(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
        EmptyStateCard(title = "Task not found", subtitle = "Return to your work queue.")
      }
      return@Scaffold
    }

    val allowedStatuses =
      listOf(
        ComplaintStatus.IN_PROGRESS,
        ComplaintStatus.ON_HOLD,
        ComplaintStatus.AWAITING_VERIFICATION,
      )

    var selectedStatus by remember(complaint.complaintId, complaint.status) {
      mutableStateOf(
        when (complaint.status) {
          ComplaintStatus.ASSIGNED -> ComplaintStatus.IN_PROGRESS
          ComplaintStatus.IN_PROGRESS -> ComplaintStatus.AWAITING_VERIFICATION
          ComplaintStatus.ON_HOLD -> ComplaintStatus.IN_PROGRESS
          else -> ComplaintStatus.IN_PROGRESS
        }
      )
    }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var remarks by remember { mutableStateOf("") }
    var completionPhotoUri by remember(complaint.complaintId) {
      mutableStateOf(complaint.completionPhotoUri)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val completionPicker =
      rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
          if (uri != null) {
            scope.launch {
              completionPhotoUri =
                MediaAndLocationHelper.copyImageToInternalStorage(context, uri) ?: uri.toString()
            }
          }
        },
      )

    val canEdit =
      complaint.status != ComplaintStatus.RESOLVED && complaint.status != ComplaintStatus.REJECTED

    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier =
          Modifier.widthIn(max = 680.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Issue Header Card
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
            Text(complaint.title, style = MaterialTheme.typography.titleMedium)
            PriorityBadge(priority = complaint.priority)
            Text(complaint.description, style = MaterialTheme.typography.bodyMedium, color = CivicTextSecondary)
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CivicTeal, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(complaint.locationAddress, style = MaterialTheme.typography.bodySmall)
            }
            if (!complaint.photoUri.isNullOrBlank()) {
              AsyncImage(
                model = complaint.photoUri,
                contentDescription = stringResource(R.string.cd_complaint_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)),
              )
            }
          }
        }

        if (canEdit) {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, CivicOutline),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Update Progress",
                style = MaterialTheme.typography.titleMedium,
                color = CivicNavy,
              )

              ExposedDropdownMenuBox(
                expanded = statusMenuExpanded,
                onExpandedChange = { statusMenuExpanded = !statusMenuExpanded },
              ) {
                val displayLabel =
                  when (selectedStatus) {
                    ComplaintStatus.IN_PROGRESS -> "Accept / Work Started (In Progress)"
                    ComplaintStatus.ON_HOLD -> "Put On Hold (Reason Required)"
                    ComplaintStatus.AWAITING_VERIFICATION -> "Submit Completion (Awaiting Verification)"
                    else -> selectedStatus.label
                  }
                OutlinedTextField(
                  value = displayLabel,
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("Progress Action") },
                  trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusMenuExpanded)
                  },
                  modifier =
                    Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                      .fillMaxWidth()
                      .testTag("staff_status_dropdown"),
                )
                ExposedDropdownMenu(
                  expanded = statusMenuExpanded,
                  onDismissRequest = { statusMenuExpanded = false },
                ) {
                  allowedStatuses.forEach { st ->
                    DropdownMenuItem(
                      text = { Text(st.label) },
                      onClick = {
                        selectedStatus = st
                        statusMenuExpanded = false
                        validationError = null
                      },
                    )
                  }
                }
              }

              OutlinedTextField(
                value = remarks,
                onValueChange = {
                  remarks = it
                  validationError = null
                },
                label = {
                  Text(
                    if (selectedStatus == ComplaintStatus.IN_PROGRESS) "Remarks (Optional)"
                    else "Remarks (Required)"
                  )
                },
                placeholder = { Text("Repair work status, parts used, or delay reason...") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("staff_remarks_input"),
              )

              Text(
                text = "Upload Completion Photo",
                style = MaterialTheme.typography.labelLarge,
                color = CivicNavy,
              )
              if (!completionPhotoUri.isNullOrBlank()) {
                AsyncImage(
                  model = completionPhotoUri,
                  contentDescription = stringResource(R.string.cd_completion_photo),
                  contentScale = ContentScale.Crop,
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(150.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        completionPicker.launch(
                          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                      },
                )
              } else {
                Surface(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(84.dp)
                      .testTag("staff_add_photo_button")
                      .clickable {
                        completionPicker.launch(
                          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                      },
                  shape = RoundedCornerShape(14.dp),
                  color = CivicNavySoft.copy(alpha = 0.5f),
                  border = BorderStroke(1.dp, CivicNavy.copy(alpha = 0.3f)),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, tint = CivicNavy)
                    Spacer(Modifier.width(8.dp))
                    Text("Add Completion Photo", color = CivicNavy, fontWeight = FontWeight.Medium)
                  }
                }
              }

              if (!validationError.isNullOrBlank()) {
                Text(
                  text = validationError!!,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.error,
                )
              }

              Button(
                onClick = {
                  if ((selectedStatus == ComplaintStatus.ON_HOLD ||
                      selectedStatus == ComplaintStatus.AWAITING_VERIFICATION) &&
                    remarks.trim().length < 5
                  ) {
                    validationError = "Please enter remarks (at least 5 characters)."
                  } else {
                    onSubmitUpdate(selectedStatus, remarks, completionPhotoUri)
                  }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CivicTeal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("staff_submit_update_button"),
              ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Submit Update", style = MaterialTheme.typography.titleMedium)
              }
            }
          }
        }

        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Work History", style = MaterialTheme.typography.titleMedium, color = CivicNavy)
            updates.forEach { entry ->
              Text(
                text = "${entry.newStatus.label} • ${entry.actorName} (${formatCivicTimestamp(entry.createdAt)})",
                style = MaterialTheme.typography.labelMedium,
                color = CivicNavy,
              )
              Text(entry.remarks, style = MaterialTheme.typography.bodySmall, color = CivicTextSecondary)
              HorizontalDivider(color = CivicOutline)
            }
          }
        }
        Spacer(Modifier.height(20.dp))
      }
    }
  }
}
