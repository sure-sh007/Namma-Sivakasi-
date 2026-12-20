package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MediaAndLocationHelper
import com.example.data.local.ComplaintEntity
import com.example.data.local.UserEntity
import com.example.domain.ComplaintCategory
import com.example.domain.ComplaintStatus
import com.example.ui.components.ComplaintSummaryCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.icon
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.CivicNavyDark
import com.example.ui.theme.CivicNavySoft
import com.example.ui.theme.CivicOutline
import com.example.ui.theme.CivicSuccess
import com.example.ui.theme.CivicSuccessSoft
import com.example.ui.theme.CivicTeal
import com.example.ui.theme.CivicTextSecondary
import com.example.ui.theme.CivicWarning
import com.example.ui.theme.CivicWarningSoft
import kotlinx.coroutines.launch

@Composable
fun CitizenHomeScreen(
  user: UserEntity,
  complaints: List<ComplaintEntity>,
  unreadNotifications: Int,
  onReportProblem: (ComplaintCategory?) -> Unit,
  onViewAllComplaints: () -> Unit,
  onOpenComplaint: (String) -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenProfile: () -> Unit,
) {
  val totalCount = complaints.size
  val resolvedCount = complaints.count { it.status == ComplaintStatus.RESOLVED }
  val pendingCount =
    complaints.count {
      it.status != ComplaintStatus.RESOLVED && it.status != ComplaintStatus.REJECTED
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item {
      // Navy Header matching mockup
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(
              Brush.verticalGradient(listOf(CivicNavyDark, CivicNavy)),
              shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            )
            .padding(horizontal = 20.dp, vertical = 18.dp)
      ) {
        Column(modifier = Modifier.widthIn(max = 720.dp).align(Alignment.Center)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Hello, ${user.fullName}!",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Welcome to Namma Sivakasi",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD5E6FA),
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("home_notifications_button"),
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
              IconButton(
                onClick = onOpenProfile,
                modifier = Modifier.testTag("home_profile_button"),
              ) {
                Box(
                  modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = stringResource(R.string.cd_profile),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }

          Spacer(Modifier.height(14.dp))

          // Sivakasi Skyline Hero Banner
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(124.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFEAF2FC))
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_skyline_clean),
              contentDescription = stringResource(R.string.cd_skyline_banner),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.horizontalGradient(
                      listOf(
                        Color.Transparent,
                        CivicNavyDark.copy(alpha = 0.55f),
                      )
                    )
                  )
            )
            Text(
              text = stringResource(R.string.banner_tagline),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
            )
          }

          Spacer(Modifier.height(14.dp))

          // Prominent Teal Report CTA
          Button(
            onClick = { onReportProblem(null) },
            colors = ButtonDefaults.buttonColors(containerColor = CivicTeal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("report_problem_cta"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Campaign,
              contentDescription = null,
              tint = Color.White,
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.action_report_problem),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
            )
            Spacer(Modifier.weight(1f))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              tint = Color.White,
            )
          }
        }
      }
    }

    // Categories Section
    item {
      Column(
        modifier =
          Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
          Text(
            text = "Categories",
            style = MaterialTheme.typography.titleLarge,
            color = CivicNavy,
          )
          Spacer(Modifier.height(10.dp))

          val gridCategories = ComplaintCategory.entries
          val rows = gridCategories.chunked(3)
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                rowItems.forEach { category ->
                  Card(
                    modifier =
                      Modifier.weight(1f)
                        .testTag("category_shortcut_${category.name}")
                        .clickable { onReportProblem(category) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CivicOutline),
                  ) {
                    Column(
                      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Box(
                        modifier =
                          Modifier.size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CivicNavySoft),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = category.icon(),
                          contentDescription = category.label,
                          tint = CivicNavy,
                          modifier = Modifier.size(22.dp),
                        )
                      }
                      Spacer(Modifier.height(6.dp))
                      Text(
                        text = category.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                      )
                    }
                  }
                }
                repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
              }
            }
          }

          Spacer(Modifier.height(18.dp))

          // Complaint Status Summary Card
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Complaint Status",
              style = MaterialTheme.typography.titleLarge,
              color = CivicNavy,
            )
            TextButton(
              onClick = onViewAllComplaints,
              modifier = Modifier.testTag("citizen_view_all_button"),
            ) {
              Text("View All >", color = CivicTeal, fontWeight = FontWeight.SemiBold)
            }
          }

          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, CivicOutline),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              HomeCountStat(
                label = "Total",
                count = totalCount,
                icon = Icons.Rounded.Assignment,
                tint = CivicNavy,
                bg = CivicNavySoft,
                modifier = Modifier.weight(1f),
              )
              HomeCountStat(
                label = "Pending",
                count = pendingCount,
                icon = Icons.Rounded.HourglassTop,
                tint = CivicWarning,
                bg = CivicWarningSoft,
                modifier = Modifier.weight(1f),
              )
              HomeCountStat(
                label = "Resolved",
                count = resolvedCount,
                icon = Icons.Rounded.CheckCircle,
                tint = CivicSuccess,
                bg = CivicSuccessSoft,
                modifier = Modifier.weight(1f),
              )
            }
          }

          Spacer(Modifier.height(18.dp))
          Text(
            text = "Recent Updates",
            style = MaterialTheme.typography.titleLarge,
            color = CivicNavy,
          )
          Spacer(Modifier.height(10.dp))
        }
      }
    }

    if (complaints.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
          EmptyStateCard(
            title = "No complaints submitted yet",
            subtitle = "Tap Report a Problem above to register a civic issue in Sivakasi.",
            modifier = Modifier.widthIn(max = 720.dp).align(Alignment.Center),
          )
        }
      }
    } else {
      items(complaints.take(5), key = { it.complaintId }) { item ->
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)) {
          ComplaintSummaryCard(
            complaint = item,
            onClick = { onOpenComplaint(item.complaintId) },
            modifier = Modifier.widthIn(max = 720.dp).align(Alignment.Center),
          )
        }
      }
    }
  }
}

@Composable
private fun HomeCountStat(
  label: String,
  count: Int,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  bg: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier.size(38.dp).clip(CircleShape).background(bg),
      contentAlignment = Alignment.Center,
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
    Spacer(Modifier.height(6.dp))
    Text(
      text = count.toString(),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = CivicTextSecondary,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportProblemScreen(
  user: UserEntity,
  initialCategory: ComplaintCategory?,
  isBusy: Boolean,
  onSubmit: (
    category: ComplaintCategory,
    title: String,
    description: String,
    locationAddress: String,
    latitude: Double?,
    longitude: Double?,
    photoUri: String?,
  ) -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var selectedCategory by remember(initialCategory) {
    mutableStateOf(initialCategory ?: ComplaintCategory.ROAD_DAMAGE)
  }
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var locationAddress by remember { mutableStateOf("") }
  var latitude by remember { mutableStateOf<Double?>(null) }
  var longitude by remember { mutableStateOf<Double?>(null) }
  var photoUri by remember { mutableStateOf<String?>(null) }
  var validationError by remember { mutableStateOf<String?>(null) }
  var isCapturingLocation by remember { mutableStateOf(false) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri ->
        if (uri != null) {
          scope.launch {
            photoUri = MediaAndLocationHelper.copyImageToInternalStorage(context, uri) ?: uri.toString()
          }
        }
      },
    )

  fun fetchCoarseLocation() {
    isCapturingLocation = true
    scope.launch {
      val captured = MediaAndLocationHelper.readCurrentCoarseLocation(context)
      locationAddress = captured.address
      latitude = captured.latitude
      longitude = captured.longitude
      isCapturingLocation = false
    }
  }

  val locationPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission(),
      onResult = { granted ->
        if (granted) {
          fetchCoarseLocation()
        } else {
          validationError = "Location permission denied. You can type or pick a Sivakasi area below."
        }
      },
    )

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Surface(color = CivicNavy, contentColor = Color.White) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("report_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back_button),
            )
          }
          Spacer(Modifier.width(4.dp))
          Text(
            text = "Report a Problem",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
        }
      }
    },
  ) { padding ->
    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier =
          Modifier.widthIn(max = 640.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Select Category",
          style = MaterialTheme.typography.titleMedium,
          color = CivicNavy,
        )

        val rows = ComplaintCategory.entries.chunked(3)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          rows.forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowItems.forEach { category ->
                val isSelected = selectedCategory == category
                Surface(
                  modifier =
                    Modifier.weight(1f)
                      .testTag("select_category_${category.name}")
                      .clickable { selectedCategory = category },
                  shape = RoundedCornerShape(14.dp),
                  color = if (isSelected) CivicNavySoft else MaterialTheme.colorScheme.surface,
                  border =
                    BorderStroke(
                      width = if (isSelected) 2.dp else 1.dp,
                      color = if (isSelected) CivicNavy else CivicOutline,
                    ),
                ) {
                  Box(modifier = Modifier.padding(10.dp)) {
                    Column(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Icon(
                        imageVector = category.icon(),
                        contentDescription = category.label,
                        tint = if (isSelected) CivicNavy else CivicTextSecondary,
                        modifier = Modifier.size(24.dp),
                      )
                      Spacer(Modifier.height(4.dp))
                      Text(
                        text = category.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) CivicNavy else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                      )
                    }
                    if (isSelected) {
                      Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = CivicNavy,
                        modifier = Modifier.size(16.dp).align(Alignment.TopEnd),
                      )
                    }
                  }
                }
              }
              repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
          }
        }

        Surface(
          color = CivicNavySoft,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Suggested Routing: ${selectedCategory.departmentNote} (subject to admin review)",
            style = MaterialTheme.typography.bodySmall,
            color = CivicNavy,
            modifier = Modifier.padding(10.dp),
          )
        }

        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            validationError = null
          },
          label = { Text("Title") },
          placeholder = { Text("Enter problem title (e.g., Pothole near Anna Nagar)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complaint_title_input"),
        )

        OutlinedTextField(
          value = description,
          onValueChange = {
            description = it
            validationError = null
          },
          label = { Text("Description") },
          placeholder = { Text("Describe the civic issue in detail...") },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier.fillMaxWidth().testTag("complaint_description_input"),
        )

        // Photo Picker Card
        Text(
          text = "Add Photograph (Optional)",
          style = MaterialTheme.typography.titleMedium,
          color = CivicNavy,
        )
        if (photoUri != null) {
          Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CivicOutline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Box {
              AsyncImage(
                model = photoUri,
                contentDescription = stringResource(R.string.cd_complaint_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(170.dp),
              )
              IconButton(
                onClick = { photoUri = null },
                modifier =
                  Modifier.align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(Color.Black.copy(alpha = 0.55f), CircleShape),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Remove photo",
                  tint = Color.White,
                )
              }
            }
          }
        } else {
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .height(92.dp)
                .testTag("add_photo_button")
                .clickable {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
            shape = RoundedCornerShape(14.dp),
            color = CivicNavySoft.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, CivicNavy.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(16.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.AddAPhoto,
                contentDescription = null,
                tint = CivicNavy,
                modifier = Modifier.size(26.dp),
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = stringResource(R.string.action_add_photo),
                style = MaterialTheme.typography.bodyMedium,
                color = CivicNavy,
                fontWeight = FontWeight.Medium,
              )
            }
          }
        }

        // Location Card
        Text(
          text = "Location",
          style = MaterialTheme.typography.titleMedium,
          color = CivicNavy,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = locationAddress,
            onValueChange = {
              locationAddress = it
              validationError = null
            },
            label = { Text("Street / Landmark in Sivakasi") },
            leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("complaint_location_input"),
          )
          OutlinedButton(
            onClick = {
              val hasPermission =
                ContextCompat.checkSelfPermission(
                  context,
                  Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
              if (hasPermission) {
                fetchCoarseLocation()
              } else {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
              }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(54.dp).testTag("use_gps_button"),
          ) {
            if (isCapturingLocation) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
              Icon(Icons.Rounded.MyLocation, contentDescription = "Capture GPS", tint = CivicNavy)
              Spacer(Modifier.width(4.dp))
              Text("GPS", color = CivicNavy)
            }
          }
        }

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          listOf(
            "Anna Nagar, Sivakasi" to (9.4533 to 77.7988),
            "Kamarajar Road, Sivakasi" to (9.4501 to 77.8012),
            "Sivakasi Bus Stand" to (9.4494 to 77.7972),
            "Thiruthangal Main Road" to (9.4682 to 77.7945),
          ).forEach { (place, coords) ->
            AssistChip(
              onClick = {
                locationAddress = place
                latitude = coords.first
                longitude = coords.second
                validationError = null
              },
              label = { Text(place) },
            )
          }
        }

        if (!validationError.isNullOrBlank()) {
          Text(
            text = validationError!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }

        Spacer(Modifier.height(4.dp))
        Button(
          onClick = {
            when {
              title.trim().length < 4 ->
                validationError = "Please enter a problem title (at least 4 characters)."
              description.trim().length < 10 ->
                validationError = "Please enter a description (at least 10 characters)."
              locationAddress.trim().length < 3 ->
                validationError = "Please enter or select the problem location."
              else ->
                onSubmit(
                  selectedCategory,
                  title,
                  description,
                  locationAddress,
                  latitude,
                  longitude,
                  photoUri,
                )
            }
          },
          enabled = !isBusy,
          colors = ButtonDefaults.buttonColors(containerColor = CivicNavy),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_complaint_button"),
        ) {
          if (isBusy) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              color = Color.White,
              strokeWidth = 2.dp,
            )
          } else {
            Text(
              text = stringResource(R.string.action_submit_complaint),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
            )
          }
        }
        Spacer(Modifier.height(20.dp))
      }
    }
  }
}

@Composable
fun MyComplaintsScreen(
  complaints: List<ComplaintEntity>,
  onOpenComplaint: (String) -> Unit,
  onReportNew: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf("All") }

  val filters = listOf("All", "Pending", "In Progress", "Resolved", "Rejected")

  val filtered =
    remember(complaints, searchQuery, selectedFilter) {
      complaints.filter { c ->
        val matchesFilter =
          when (selectedFilter) {
            "Pending" ->
              c.status == ComplaintStatus.SUBMITTED ||
                c.status == ComplaintStatus.UNDER_REVIEW ||
                c.status == ComplaintStatus.ASSIGNED ||
                c.status == ComplaintStatus.REOPENED
            "In Progress" ->
              c.status == ComplaintStatus.IN_PROGRESS ||
                c.status == ComplaintStatus.ON_HOLD ||
                c.status == ComplaintStatus.AWAITING_VERIFICATION
            "Resolved" -> c.status == ComplaintStatus.RESOLVED
            "Rejected" -> c.status == ComplaintStatus.REJECTED
            else -> true
          }
        val q = searchQuery.trim().lowercase()
        val matchesSearch =
          q.isEmpty() ||
            c.referenceCode.lowercase().contains(q) ||
            c.title.lowercase().contains(q) ||
            c.locationAddress.lowercase().contains(q)
        matchesFilter && matchesSearch
      }
    }

  Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    Surface(color = CivicNavy, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("My Complaints", style = MaterialTheme.typography.titleLarge, color = Color.White)
        TextButton(onClick = onReportNew) {
          Text("+ New", color = CivicTeal, fontWeight = FontWeight.Bold)
        }
      }
    }

    Column(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp),
    ) {
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search by reference (CCS-2026-...), title, or place") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("my_complaints_search"),
      )

      Spacer(Modifier.height(10.dp))
      androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(filters) { filter ->
          FilterChip(
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            label = { Text(filter) },
          )
        }
      }
      Spacer(Modifier.height(10.dp))

      if (filtered.isEmpty()) {
        EmptyStateCard(
          title = "No matching complaints",
          subtitle = "Try changing your search filter or submit a new complaint.",
        )
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 24.dp),
        ) {
          items(filtered, key = { it.complaintId }) { complaint ->
            ComplaintSummaryCard(
              complaint = complaint,
              onClick = { onOpenComplaint(complaint.complaintId) },
            )
          }
        }
      }
    }
  }
}
