package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.local.DepartmentEntity
import com.example.data.local.UserEntity
import com.example.domain.ComplaintCategory
import com.example.domain.ComplaintPriority
import com.example.domain.ComplaintStatus
import com.example.ui.components.ComplaintSummaryCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusBadge
import com.example.ui.components.departmentDisplayName
import com.example.ui.components.formatCivicTimestamp
import com.example.ui.theme.CivicError
import com.example.ui.theme.CivicErrorSoft
import com.example.ui.theme.CivicInfo
import com.example.ui.theme.CivicInfoSoft
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.CivicNavySoft
import com.example.ui.theme.CivicOutline
import com.example.ui.theme.CivicSuccess
import com.example.ui.theme.CivicSuccessSoft
import com.example.ui.theme.CivicTeal
import com.example.ui.theme.CivicTextSecondary
import com.example.ui.theme.CivicWarning
import com.example.ui.theme.CivicWarningSoft

@Composable
fun AdminDashboardScreen(
  complaints: List<ComplaintEntity>,
  unreadNotifications: Int,
  onOpenComplaint: (String) -> Unit,
  onViewAllComplaints: () -> Unit,
  onOpenReports: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val total = complaints.size
  val pending =
    complaints.count {
      it.status != ComplaintStatus.RESOLVED && it.status != ComplaintStatus.REJECTED
    }
  val resolved = complaints.count { it.status == ComplaintStatus.RESOLVED }
  val reviewQueue =
    complaints.filter {
      it.status == ComplaintStatus.SUBMITTED ||
        it.status == ComplaintStatus.UNDER_REVIEW ||
        it.status == ComplaintStatus.AWAITING_VERIFICATION ||
        it.status == ComplaintStatus.REOPENED
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item {
      Surface(color = CivicNavy, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(10.dp))
            Column {
              Text("Admin Panel", style = MaterialTheme.typography.titleLarge, color = Color.White)
              Text(
                "Sivakasi Civic Review & Routing",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD5E6FA),
              )
            }
          }
          IconButton(
            onClick = onOpenNotifications,
            modifier = Modifier.testTag("admin_notifications_button"),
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
    }

    item {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
          modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            MetricTile(
              label = "Total",
              value = total.toString(),
              icon = Icons.Rounded.Assignment,
              containerColor = CivicInfoSoft,
              accentColor = CivicInfo,
              modifier = Modifier.weight(1f),
              onClick = onViewAllComplaints,
            )
            MetricTile(
              label = "Pending",
              value = pending.toString(),
              icon = Icons.Rounded.HourglassTop,
              containerColor = CivicWarningSoft,
              accentColor = CivicWarning,
              modifier = Modifier.weight(1f),
              onClick = onViewAllComplaints,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            MetricTile(
              label = "Resolved",
              value = resolved.toString(),
              icon = Icons.Rounded.CheckCircle,
              containerColor = CivicSuccessSoft,
              accentColor = CivicSuccess,
              modifier = Modifier.weight(1f),
              onClick = onViewAllComplaints,
            )
            MetricTile(
              label = "Reports",
              value = "View",
              icon = Icons.Rounded.Assessment,
              containerColor = CivicNavySoft,
              accentColor = CivicNavy,
              modifier = Modifier.weight(1f).testTag("admin_reports_tile"),
              onClick = onOpenReports,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Action Queue (${reviewQueue.size})",
              style = MaterialTheme.typography.titleLarge,
              color = CivicNavy,
            )
            TextButton(onClick = onViewAllComplaints) {
              Text("View All >", color = CivicTeal, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    }

    if (reviewQueue.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
          EmptyStateCard(
            title = "Review queue is clear",
            subtitle = "All submitted complaints and completion evidence have been processed.",
            modifier = Modifier.widthIn(max = 760.dp).align(Alignment.Center),
          )
        }
      }
    } else {
      items(reviewQueue, key = { it.complaintId }) { item ->
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)) {
          ComplaintSummaryCard(
            complaint = item,
            onClick = { onOpenComplaint(item.complaintId) },
            showCitizenName = true,
            modifier = Modifier.widthIn(max = 760.dp).align(Alignment.Center),
          )
        }
      }
    }

    item {
      Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
        Button(
          onClick = {
            val nextTarget = reviewQueue.firstOrNull() ?: complaints.firstOrNull()
            if (nextTarget != null) onOpenComplaint(nextTarget.complaintId) else onViewAllComplaints()
          },
          colors = ButtonDefaults.buttonColors(containerColor = CivicNavy),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().height(50.dp).testTag("admin_assign_cta"),
        ) {
          Icon(Icons.Rounded.Groups, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Assign Department & Review Queue")
          Spacer(Modifier.weight(1f))
          Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
      }
    }
  }
}

@Composable
fun AdminComplaintsScreen(
  complaints: List<ComplaintEntity>,
  onOpenComplaint: (String) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf("All") }
  val filters =
    listOf("All", "Needs Review", "Verify Evidence", "In Progress", "Resolved", "Rejected")

  val filtered =
    remember(complaints, searchQuery, selectedFilter) {
      complaints.filter { c ->
        val matchesStatus =
          when (selectedFilter) {
            "Needs Review" ->
              c.status == ComplaintStatus.SUBMITTED ||
                c.status == ComplaintStatus.UNDER_REVIEW ||
                c.status == ComplaintStatus.REOPENED
            "Verify Evidence" -> c.status == ComplaintStatus.AWAITING_VERIFICATION
            "In Progress" ->
              c.status == ComplaintStatus.ASSIGNED ||
                c.status == ComplaintStatus.IN_PROGRESS ||
                c.status == ComplaintStatus.ON_HOLD
            "Resolved" -> c.status == ComplaintStatus.RESOLVED
            "Rejected" -> c.status == ComplaintStatus.REJECTED
            else -> true
          }
        val q = searchQuery.trim().lowercase()
        val matchesSearch =
          q.isEmpty() ||
            c.referenceCode.lowercase().contains(q) ||
            c.title.lowercase().contains(q) ||
            c.citizenName.lowercase().contains(q)
        matchesStatus && matchesSearch
      }
    }

  Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    Surface(color = CivicNavy, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "All Civic Complaints",
        style = MaterialTheme.typography.titleLarge,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
      )
    }

    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize().padding(horizontal = 16.dp)) {
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search reference, citizen, or title") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(10.dp))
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
          title = "No complaints in this view",
          subtitle = "Select another status filter or clear the search box.",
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminReviewAssignScreen(
  complaint: ComplaintEntity?,
  updates: List<ComplaintUpdateEntity>,
  departments: List<DepartmentEntity>,
  staffList: List<UserEntity>,
  isBusy: Boolean,
  onMarkUnderReview: (remarks: String) -> Unit,
  onAssign: (
    category: ComplaintCategory,
    priority: ComplaintPriority,
    departmentId: String,
    staffUid: String,
    remarks: String,
  ) -> Unit,
  onReject: (reason: String) -> Unit,
  onVerify: (approve: Boolean, remarks: String) -> Unit,
  onBack: () -> Unit,
) {
  var showRejectDialog by remember { mutableStateOf(false) }
  var rejectReason by remember { mutableStateOf("") }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Surface(color = CivicNavy, contentColor = Color.White) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("admin_review_back")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back_button),
            )
          }
          Spacer(Modifier.width(4.dp))
          Text("Admin Review & Verification", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
      }
    },
  ) { padding ->
    if (complaint == null) {
      Box(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
        EmptyStateCard(title = "Complaint not found", subtitle = "Please return to the queue.")
      }
      return@Scaffold
    }

    val assignableDepartments =
      remember(departments) { departments.filter { it.departmentId != "admin_review" } }

    var selectedCategory by remember(complaint.complaintId) { mutableStateOf(complaint.category) }
    var selectedPriority by remember(complaint.complaintId) { mutableStateOf(complaint.priority) }
    var selectedDeptId by remember(complaint.complaintId) {
      mutableStateOf(
        if (complaint.departmentId != "admin_review") complaint.departmentId
        else complaint.suggestedDepartmentId.takeIf { it != "admin_review" }
          ?: assignableDepartments.firstOrNull()?.departmentId
          ?: "road_department"
      )
    }

    val deptStaff =
      remember(staffList, selectedDeptId) {
        staffList.filter { it.departmentId == selectedDeptId }.ifEmpty { staffList }
      }
    var selectedStaffUid by remember(complaint.complaintId, selectedDeptId) {
      mutableStateOf(
        complaint.assignedStaffId?.takeIf { id -> deptStaff.any { it.uid == id } }
          ?: deptStaff.firstOrNull()?.uid
          ?: ""
      )
    }

    var adminRemarks by remember { mutableStateOf("") }
    var verifyRemarks by remember { mutableStateOf("") }
    var deptExpanded by remember { mutableStateOf(false) }
    var staffExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier =
          Modifier.widthIn(max = 700.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Complaint Overview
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
            Text(complaint.description, style = MaterialTheme.typography.bodyMedium, color = CivicTextSecondary)
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CivicTeal, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(
                "${complaint.locationAddress} • Citizen: ${complaint.citizenName}",
                style = MaterialTheme.typography.bodySmall,
                color = CivicTextSecondary,
              )
            }
            Text(
              "Suggested Department: ${departmentDisplayName(complaint.suggestedDepartmentId)}",
              style = MaterialTheme.typography.labelMedium,
              color = CivicNavy,
            )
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

        // Verification Card if Awaiting Verification
        if (complaint.status == ComplaintStatus.AWAITING_VERIFICATION) {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CivicWarningSoft.copy(alpha = 0.45f)),
            border = BorderStroke(1.dp, CivicWarning),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = CivicNavy)
                Spacer(Modifier.width(8.dp))
                Text("Verify Completion Evidence", style = MaterialTheme.typography.titleMedium, color = CivicNavy)
              }
              if (!complaint.completionRemarks.isNullOrBlank()) {
                Text(
                  "Staff Remarks: ${complaint.completionRemarks}",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
              if (!complaint.completionPhotoUri.isNullOrBlank()) {
                AsyncImage(
                  model = complaint.completionPhotoUri,
                  contentDescription = stringResource(R.string.cd_completion_photo),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)),
                )
              }
              OutlinedTextField(
                value = verifyRemarks,
                onValueChange = { verifyRemarks = it },
                label = { Text("Verification remarks (required if returning)") },
                modifier = Modifier.fillMaxWidth().testTag("admin_verify_remarks"),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedButton(
                  onClick = { onVerify(false, verifyRemarks) },
                  enabled = !isBusy,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).testTag("admin_return_work_button"),
                ) {
                  Text("Return Work", color = CivicError)
                }
                Button(
                  onClick = { onVerify(true, verifyRemarks) },
                  enabled = !isBusy,
                  colors = ButtonDefaults.buttonColors(containerColor = CivicTeal),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).testTag("admin_resolve_button"),
                ) {
                  Text("Verify & Resolve")
                }
              }
            }
          }
        }

        // Assignment & Routing Controls
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              "Approve Routing & Assign Staff",
              style = MaterialTheme.typography.titleMedium,
              color = CivicNavy,
            )

            Text("Category", style = MaterialTheme.typography.labelMedium, color = CivicTextSecondary)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              ComplaintCategory.entries.forEach { cat ->
                FilterChip(
                  selected = selectedCategory == cat,
                  onClick = {
                    selectedCategory = cat
                    if (cat.suggestedDepartmentId != "admin_review") {
                      selectedDeptId = cat.suggestedDepartmentId
                    }
                  },
                  label = { Text(cat.shortLabel) },
                )
              }
            }

            Text("Priority", style = MaterialTheme.typography.labelMedium, color = CivicTextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ComplaintPriority.entries.forEach { p ->
                FilterChip(
                  selected = selectedPriority == p,
                  onClick = { selectedPriority = p },
                  label = { Text(p.label) },
                )
              }
            }

            ExposedDropdownMenuBox(
              expanded = deptExpanded,
              onExpandedChange = { deptExpanded = !deptExpanded },
            ) {
              OutlinedTextField(
                value = departmentDisplayName(selectedDeptId),
                onValueChange = {},
                readOnly = true,
                label = { Text("Target Department") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                modifier =
                  Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("admin_department_dropdown"),
              )
              ExposedDropdownMenu(
                expanded = deptExpanded,
                onDismissRequest = { deptExpanded = false },
              ) {
                assignableDepartments.forEach { dept ->
                  DropdownMenuItem(
                    text = { Text(dept.name) },
                    onClick = {
                      selectedDeptId = dept.departmentId
                      deptExpanded = false
                    },
                  )
                }
              }
            }

            ExposedDropdownMenuBox(
              expanded = staffExpanded,
              onExpandedChange = { staffExpanded = !staffExpanded },
            ) {
              val selectedStaffName =
                deptStaff.firstOrNull { it.uid == selectedStaffUid }?.fullName ?: "Select Staff"
              OutlinedTextField(
                value = selectedStaffName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Authorised Staff Account") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffExpanded) },
                modifier =
                  Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("admin_staff_dropdown"),
              )
              ExposedDropdownMenu(
                expanded = staffExpanded,
                onDismissRequest = { staffExpanded = false },
              ) {
                deptStaff.forEach { staff ->
                  DropdownMenuItem(
                    text = { Text("${staff.fullName} (${departmentDisplayName(staff.departmentId ?: "")})") },
                    onClick = {
                      selectedStaffUid = staff.uid
                      staffExpanded = false
                    },
                  )
                }
              }
            }

            OutlinedTextField(
              value = adminRemarks,
              onValueChange = { adminRemarks = it },
              label = { Text("Admin Remarks (optional)") },
              modifier = Modifier.fillMaxWidth().testTag("admin_remarks_input"),
            )

            Button(
              onClick = {
                onAssign(
                  selectedCategory,
                  selectedPriority,
                  selectedDeptId,
                  selectedStaffUid,
                  adminRemarks,
                )
              },
              enabled = !isBusy && selectedStaffUid.isNotBlank(),
              colors = ButtonDefaults.buttonColors(containerColor = CivicNavy),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_assign_button"),
            ) {
              Text("Approve & Assign Staff")
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              if (complaint.status == ComplaintStatus.SUBMITTED ||
                complaint.status == ComplaintStatus.REOPENED
              ) {
                OutlinedButton(
                  onClick = { onMarkUnderReview(adminRemarks) },
                  enabled = !isBusy,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Text("Mark Under Review", color = CivicNavy)
                }
              }
              if (complaint.status != ComplaintStatus.RESOLVED &&
                complaint.status != ComplaintStatus.REJECTED
              ) {
                OutlinedButton(
                  onClick = { showRejectDialog = true },
                  enabled = !isBusy,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).testTag("admin_reject_button"),
                ) {
                  Icon(Icons.Rounded.Cancel, contentDescription = null, tint = CivicError, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Reject", color = CivicError)
                }
              }
            }
          }
        }

        // Audit Trail
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Audit History", style = MaterialTheme.typography.titleMedium, color = CivicNavy)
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

  if (showRejectDialog) {
    AlertDialog(
      onDismissRequest = { showRejectDialog = false },
      title = { Text("Reject Complaint") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            "Provide a clear rejection reason visible to the citizen.",
            style = MaterialTheme.typography.bodySmall,
          )
          OutlinedTextField(
            value = rejectReason,
            onValueChange = { rejectReason = it },
            label = { Text("Rejection Reason") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("admin_reject_reason_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onReject(rejectReason)
            rejectReason = ""
            showRejectDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = CivicError),
        ) {
          Text("Reject")
        }
      },
      dismissButton = {
        TextButton(onClick = { showRejectDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportsScreen(
  complaints: List<ComplaintEntity>,
  departments: List<DepartmentEntity>,
  staffList: List<UserEntity>,
  isBusy: Boolean,
  onCreateStaff: (
    fullName: String,
    email: String,
    phone: String,
    departmentId: String,
    password: String,
    onDone: () -> Unit,
  ) -> Unit,
) {
  var showAddStaffDialog by remember { mutableStateOf(false) }
  val total = complaints.size.coerceAtLeast(1)

  Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    Surface(color = CivicNavy, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Analytics & Staff", style = MaterialTheme.typography.titleLarge, color = Color.White)
        TextButton(onClick = { showAddStaffDialog = true }) {
          Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = CivicTeal, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Add Staff", color = CivicTeal)
        }
      }
    }

    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Complaints by Status", style = MaterialTheme.typography.titleMedium, color = CivicNavy)
            ComplaintStatus.entries.forEach { st ->
              val count = complaints.count { it.status == st }
              if (count > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(st.label, style = MaterialTheme.typography.bodySmall)
                    Text("$count", style = MaterialTheme.typography.labelMedium, color = CivicNavy)
                  }
                  LinearProgressIndicator(
                    progress = { count.toFloat() / total.toFloat() },
                    color = if (st == ComplaintStatus.RESOLVED) CivicTeal else CivicNavy,
                    trackColor = CivicNavySoft,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                  )
                }
              }
            }
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Complaints by Category", style = MaterialTheme.typography.titleMedium, color = CivicNavy)
            ComplaintCategory.entries.forEach { cat ->
              val count = complaints.count { it.category == cat }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(cat.label, style = MaterialTheme.typography.bodySmall)
                Surface(color = CivicNavySoft, shape = RoundedCornerShape(50)) {
                  Text(
                    "$count",
                    style = MaterialTheme.typography.labelSmall,
                    color = CivicNavy,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                  )
                }
              }
            }
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Complaints by Department", style = MaterialTheme.typography.titleMedium, color = CivicNavy)
            departments.forEach { dept ->
              val count = complaints.count { it.departmentId == dept.departmentId }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(dept.name, style = MaterialTheme.typography.bodySmall)
                Text("$count", style = MaterialTheme.typography.labelMedium, color = CivicTeal)
              }
            }
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              "Authorised Department Staff (${staffList.size})",
              style = MaterialTheme.typography.titleMedium,
              color = CivicNavy,
            )
            staffList.forEach { staff ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column {
                  Text(staff.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                  Text(staff.email, style = MaterialTheme.typography.labelSmall, color = CivicTextSecondary)
                }
                Text(
                  departmentDisplayName(staff.departmentId ?: ""),
                  style = MaterialTheme.typography.labelSmall,
                  color = CivicNavy,
                )
              }
              HorizontalDivider(color = CivicOutline)
            }
          }
        }
      }
    }
  }

  if (showAddStaffDialog) {
    val assignable = departments.filter { it.departmentId != "admin_review" }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("civic@123") }
    var deptId by remember { mutableStateOf(assignable.firstOrNull()?.departmentId ?: "road_department") }
    var deptMenu by remember { mutableStateOf(false) }

    AlertDialog(
      onDismissRequest = { showAddStaffDialog = false },
      title = { Text("Provision Staff Account") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
          OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
          OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
          ExposedDropdownMenuBox(expanded = deptMenu, onExpandedChange = { deptMenu = !deptMenu }) {
            OutlinedTextField(
              value = departmentDisplayName(deptId),
              onValueChange = {},
              readOnly = true,
              label = { Text("Department") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptMenu) },
              modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = deptMenu, onDismissRequest = { deptMenu = false }) {
              assignable.forEach { d ->
                DropdownMenuItem(
                  text = { Text(d.name) },
                  onClick = {
                    deptId = d.departmentId
                    deptMenu = false
                  },
                )
              }
            }
          }
          OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Initial Password") }, singleLine = true)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onCreateStaff(name, email, phone, deptId, password) { showAddStaffDialog = false }
          },
          enabled = !isBusy,
          colors = ButtonDefaults.buttonColors(containerColor = CivicNavy),
        ) {
          Text("Create")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddStaffDialog = false }) { Text("Cancel") }
      },
    )
  }
}
