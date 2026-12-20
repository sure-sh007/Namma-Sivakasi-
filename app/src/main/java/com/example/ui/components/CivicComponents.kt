package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddRoad
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ComplaintEntity
import com.example.domain.ComplaintCategory
import com.example.domain.ComplaintPriority
import com.example.domain.ComplaintStatus
import com.example.ui.theme.CivicError
import com.example.ui.theme.CivicErrorSoft
import com.example.ui.theme.CivicInfo
import com.example.ui.theme.CivicInfoSoft
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.CivicNavySoft
import com.example.ui.theme.CivicOutline
import com.example.ui.theme.CivicSuccess
import com.example.ui.theme.CivicSuccessSoft
import com.example.ui.theme.CivicTextSecondary
import com.example.ui.theme.CivicWarning
import com.example.ui.theme.CivicWarningSoft
import com.example.ui.theme.CivicWarningText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatCivicTimestamp(epochMillis: Long): String {
  val fmt = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault())
  return fmt.format(Date(epochMillis))
}

fun formatRelativeTime(epochMillis: Long): String {
  val diff = (System.currentTimeMillis() - epochMillis).coerceAtLeast(0L)
  val mins = diff / 60_000L
  val hours = diff / 3_600_000L
  val days = diff / 86_400_000L
  return when {
    mins < 2 -> "Just now"
    mins < 60 -> "${mins}m ago"
    hours < 24 -> "${hours}h ago"
    days < 7 -> "${days}d ago"
    else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(epochMillis))
  }
}

fun ComplaintCategory.icon(): ImageVector =
  when (this) {
    ComplaintCategory.ROAD_DAMAGE -> Icons.Rounded.AddRoad
    ComplaintCategory.WATER_SUPPLY -> Icons.Rounded.WaterDrop
    ComplaintCategory.GARBAGE -> Icons.Rounded.DeleteOutline
    ComplaintCategory.DRAINAGE -> Icons.Rounded.Waves
    ComplaintCategory.STREETLIGHT -> Icons.Rounded.Lightbulb
    ComplaintCategory.PUBLIC_PARK -> Icons.Rounded.Park
    ComplaintCategory.OTHER -> Icons.Rounded.Category
  }

fun departmentDisplayName(departmentId: String): String =
  when (departmentId) {
    "road_department" -> "Road Department"
    "water_department" -> "Water Department"
    "sanitation_department" -> "Sanitation Department"
    "drainage_department" -> "Drainage Department"
    "electrical_department" -> "Electrical Department"
    "parks_department" -> "Parks Department"
    "admin_review" -> "Admin Review Queue"
    else -> departmentId.replace('_', ' ').replaceFirstChar { it.uppercase() }
  }

@Composable
fun statusStyle(status: ComplaintStatus): Triple<Color, Color, ImageVector> =
  when (status) {
    ComplaintStatus.SUBMITTED -> Triple(CivicWarningSoft, CivicWarningText, Icons.Rounded.Schedule)
    ComplaintStatus.UNDER_REVIEW -> Triple(CivicInfoSoft, CivicNavy, Icons.Rounded.FactCheck)
    ComplaintStatus.ASSIGNED -> Triple(CivicInfoSoft, CivicInfo, Icons.Rounded.AssignmentTurnedIn)
    ComplaintStatus.IN_PROGRESS -> Triple(CivicNavySoft, CivicNavy, Icons.Rounded.Build)
    ComplaintStatus.ON_HOLD -> Triple(CivicWarningSoft, CivicWarningText, Icons.Rounded.PauseCircle)
    ComplaintStatus.AWAITING_VERIFICATION ->
      Triple(CivicWarningSoft, CivicWarningText, Icons.Rounded.HourglassTop)
    ComplaintStatus.RESOLVED -> Triple(CivicSuccessSoft, CivicSuccess, Icons.Rounded.CheckCircle)
    ComplaintStatus.REJECTED -> Triple(CivicErrorSoft, CivicError, Icons.Rounded.Cancel)
    ComplaintStatus.REOPENED -> Triple(CivicWarningSoft, CivicWarningText, Icons.Rounded.Refresh)
  }

@Composable
fun StatusBadge(status: ComplaintStatus, modifier: Modifier = Modifier) {
  val (bg, fg, icon) = statusStyle(status)
  Surface(
    color = bg,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(13.dp),
      )
      Spacer(Modifier.width(4.dp))
      Text(
        text = status.label,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun PriorityBadge(priority: ComplaintPriority, modifier: Modifier = Modifier) {
  val (bg, fg) =
    when (priority) {
      ComplaintPriority.LOW -> CivicNavySoft to CivicNavy
      ComplaintPriority.MEDIUM -> CivicInfoSoft to CivicInfo
      ComplaintPriority.HIGH -> CivicWarningSoft to CivicWarningText
      ComplaintPriority.URGENT -> CivicErrorSoft to CivicError
    }
  Surface(color = bg, shape = RoundedCornerShape(50), modifier = modifier) {
    Text(
      text = "${priority.label} Priority",
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun ComplaintSummaryCard(
  complaint: ComplaintEntity,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  showCitizenName: Boolean = false,
) {
  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("complaint_card_${complaint.referenceCode}")
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, CivicOutline),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (!complaint.photoUri.isNullOrBlank()) {
        AsyncImage(
          model = complaint.photoUri,
          contentDescription = "Photo for ${complaint.title}",
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)),
        )
      } else {
        Box(
          modifier =
            Modifier.size(54.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(CivicNavySoft),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = complaint.category.icon(),
            contentDescription = complaint.category.label,
            tint = CivicNavy,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      Spacer(Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = complaint.referenceCode,
            style = MaterialTheme.typography.labelLarge,
            color = CivicNavy,
            fontWeight = FontWeight.Bold,
          )
          StatusBadge(status = complaint.status)
        }

        Spacer(Modifier.height(4.dp))

        Text(
          text = complaint.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(3.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = CivicTextSecondary,
            modifier = Modifier.size(14.dp),
          )
          Spacer(Modifier.width(3.dp))
          Text(
            text = complaint.locationAddress,
            style = MaterialTheme.typography.bodySmall,
            color = CivicTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = formatRelativeTime(complaint.updatedAt),
            style = MaterialTheme.typography.labelSmall,
            color = CivicTextSecondary,
          )
        }

        if (showCitizenName) {
          Spacer(Modifier.height(4.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "By ${complaint.citizenName}",
              style = MaterialTheme.typography.labelSmall,
              color = CivicTextSecondary,
            )
            PriorityBadge(priority = complaint.priority)
          }
        }
      }
    }
  }
}

@Composable
fun LocalStorageNoticeCard(modifier: Modifier = Modifier) {
  Surface(
    color = CivicInfoSoft,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, CivicNavy.copy(alpha = 0.15f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.Info,
        contentDescription = null,
        tint = CivicNavy,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = "Local Storage Mode active on this device. Connect Firebase in Project Setup for cloud sync and push alerts.",
        style = MaterialTheme.typography.bodySmall,
        color = CivicNavy,
      )
    }
  }
}

@Composable
fun EmptyStateCard(
  title: String,
  subtitle: String,
  icon: ImageVector = Icons.Rounded.AccountBalance,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, CivicOutline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier.size(56.dp).clip(CircleShape).background(CivicNavySoft),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = CivicNavy,
          modifier = Modifier.size(28.dp),
        )
      }
      Spacer(Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = CivicTextSecondary,
      )
    }
  }
}

@Composable
fun MetricTile(
  label: String,
  value: String,
  icon: ImageVector,
  containerColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)),
    modifier =
      modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(Modifier.width(12.dp))
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = CivicTextSecondary,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
