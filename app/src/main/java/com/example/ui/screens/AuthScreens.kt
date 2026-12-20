package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.LocalStorageNoticeCard
import com.example.ui.theme.CivicError
import com.example.ui.theme.CivicErrorSoft
import com.example.ui.theme.CivicNavy
import com.example.ui.theme.CivicNavyDark
import com.example.ui.theme.CivicOutline
import com.example.ui.theme.CivicTeal
import com.example.ui.theme.CivicTextSecondary

@Composable
fun SplashScreen() {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(listOf(CivicNavyDark, CivicNavy, Color(0xFF1A4F94)))
        )
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(32.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        shadowElevation = 10.dp,
        modifier = Modifier.size(116.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_logo_clean),
          contentDescription = stringResource(R.string.cd_app_logo),
          contentScale = ContentScale.Fit,
          modifier = Modifier.padding(10.dp),
        )
      }
      Spacer(Modifier.height(24.dp))
      Text(
        text = stringResource(R.string.app_title_upper),
        style = MaterialTheme.typography.headlineLarge,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.app_tagline),
        style = MaterialTheme.typography.bodyLarge,
        color = Color(0xFFD5E6FA),
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(28.dp))
      CircularProgressIndicator(color = CivicTeal, strokeWidth = 3.dp)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
  isBusy: Boolean,
  errorMessage: String?,
  onSignIn: (email: String, password: String) -> Unit,
  onQuickDemoSignIn: (uid: String) -> Unit,
  onNavigateToRegister: () -> Unit,
  onClearError: () -> Unit,
) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { padding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(padding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.widthIn(max = 560.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Spacer(Modifier.height(12.dp))
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = Color.White,
          border = BorderStroke(1.dp, CivicOutline),
          shadowElevation = 4.dp,
          modifier = Modifier.size(88.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_logo_clean),
            contentDescription = stringResource(R.string.cd_app_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier.padding(8.dp),
          )
        }
        Spacer(Modifier.height(14.dp))
        Text(
          text = stringResource(R.string.app_title_upper),
          style = MaterialTheme.typography.headlineMedium,
          color = CivicNavy,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = stringResource(R.string.app_tagline),
          style = MaterialTheme.typography.bodyMedium,
          color = CivicTextSecondary,
          textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(16.dp))
        LocalStorageNoticeCard()
        Spacer(Modifier.height(16.dp))

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "Sign In to Civic Portal",
              style = MaterialTheme.typography.titleLarge,
              color = CivicNavy,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Use your registered email or choose a demonstration role below.",
              style = MaterialTheme.typography.bodySmall,
              color = CivicTextSecondary,
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
              value = email,
              onValueChange = {
                email = it
                onClearError()
              },
              label = { Text("Email Address") },
              leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
              value = password,
              onValueChange = {
                password = it
                onClearError()
              },
              label = { Text("Password") },
              leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
              trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                  Icon(
                    imageVector =
                      if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (showPassword) "Hide password" else "Show password",
                  )
                }
              },
              singleLine = true,
              visualTransformation =
                if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
              modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
            )

            if (!errorMessage.isNullOrBlank()) {
              Spacer(Modifier.height(12.dp))
              Surface(
                color = CivicErrorSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = errorMessage,
                  style = MaterialTheme.typography.bodySmall,
                  color = CivicError,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }

            Spacer(Modifier.height(16.dp))
            Button(
              onClick = { onSignIn(email, password) },
              enabled = !isBusy,
              colors = ButtonDefaults.buttonColors(containerColor = CivicNavy),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("login_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  color = Color.White,
                  strokeWidth = 2.dp,
                )
              } else {
                Text("Sign In", style = MaterialTheme.typography.labelLarge)
              }
            }

            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "New citizen?",
                style = MaterialTheme.typography.bodySmall,
                color = CivicTextSecondary,
              )
              TextButton(
                onClick = onNavigateToRegister,
                modifier = Modifier.testTag("go_to_register_button"),
              ) {
                Text("Create Citizen Account", color = CivicTeal, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }

        Spacer(Modifier.height(16.dp))

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Text(
              text = "Quick Demo Role Switcher",
              style = MaterialTheme.typography.titleMedium,
              color = CivicNavy,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "One-tap login to demonstrate the full Citizen → Admin → Staff lifecycle (password for manual login: civic@123).",
              style = MaterialTheme.typography.bodySmall,
              color = CivicTextSecondary,
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = false,
                onClick = { onQuickDemoSignIn("cit_suresh") },
                label = { Text("Citizen: Suresh Kumar") },
                leadingIcon = {
                  Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.testTag("demo_citizen_chip"),
              )
              FilterChip(
                selected = false,
                onClick = { onQuickDemoSignIn("adm_main") },
                label = { Text("Admin: Municipal Queue") },
                leadingIcon = {
                  Icon(
                    Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                },
                modifier = Modifier.testTag("demo_admin_chip"),
              )
              FilterChip(
                selected = false,
                onClick = { onQuickDemoSignIn("stf_road") },
                label = { Text("Staff: Road Dept") },
                leadingIcon = {
                  Icon(
                    Icons.Rounded.Engineering,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                },
                modifier = Modifier.testTag("demo_staff_road_chip"),
              )
              FilterChip(
                selected = false,
                onClick = { onQuickDemoSignIn("stf_water") },
                label = { Text("Staff: Water Dept") },
                leadingIcon = {
                  Icon(
                    Icons.Rounded.Engineering,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                },
                modifier = Modifier.testTag("demo_staff_water_chip"),
              )
              FilterChip(
                selected = false,
                onClick = { onQuickDemoSignIn("stf_sanitation") },
                label = { Text("Staff: Sanitation Dept") },
                leadingIcon = {
                  Icon(
                    Icons.Rounded.Engineering,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                },
                modifier = Modifier.testTag("demo_staff_sanitation_chip"),
              )
            }
          }
        }
        Spacer(Modifier.height(24.dp))
      }
    }
  }
}

@Composable
fun RegisterScreen(
  isBusy: Boolean,
  errorMessage: String?,
  onRegister: (fullName: String, email: String, phone: String, password: String) -> Unit,
  onBack: () -> Unit,
  onClearError: () -> Unit,
) {
  var fullName by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var localValidationError by remember { mutableStateOf<String?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      Surface(color = CivicNavy, contentColor = Color.White) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("register_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back_button),
            )
          }
          Spacer(Modifier.width(4.dp))
          Text(
            text = "Citizen Registration",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
        }
      }
    },
  ) { padding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(padding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.widthIn(max = 560.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
      ) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, CivicOutline),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "Create Your Citizen Account",
              style = MaterialTheme.typography.titleLarge,
              color = CivicNavy,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Public sign-up creates a Citizen account by default. Admin and staff accounts are provisioned by administrators.",
              style = MaterialTheme.typography.bodySmall,
              color = CivicTextSecondary,
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
              value = fullName,
              onValueChange = {
                fullName = it
                localValidationError = null
                onClearError()
              },
              label = { Text("Full Name") },
              leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("register_name_input"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
              value = email,
              onValueChange = {
                email = it
                localValidationError = null
                onClearError()
              },
              label = { Text("Email Address") },
              leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              modifier = Modifier.fillMaxWidth().testTag("register_email_input"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
              value = phone,
              onValueChange = {
                phone = it
                localValidationError = null
                onClearError()
              },
              label = { Text("Mobile Number") },
              leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              modifier = Modifier.fillMaxWidth().testTag("register_phone_input"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
              value = password,
              onValueChange = {
                password = it
                localValidationError = null
                onClearError()
              },
              label = { Text("Password (min 6 characters)") },
              leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
              singleLine = true,
              visualTransformation = PasswordVisualTransformation(),
              modifier = Modifier.fillMaxWidth().testTag("register_password_input"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
              value = confirmPassword,
              onValueChange = {
                confirmPassword = it
                localValidationError = null
                onClearError()
              },
              label = { Text("Confirm Password") },
              leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
              singleLine = true,
              visualTransformation = PasswordVisualTransformation(),
              modifier = Modifier.fillMaxWidth().testTag("register_confirm_password_input"),
            )

            val visibleError = localValidationError ?: errorMessage
            if (!visibleError.isNullOrBlank()) {
              Spacer(Modifier.height(12.dp))
              Surface(
                color = CivicErrorSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = visibleError,
                  style = MaterialTheme.typography.bodySmall,
                  color = CivicError,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }

            Spacer(Modifier.height(18.dp))
            Button(
              onClick = {
                if (password != confirmPassword) {
                  localValidationError = "Passwords do not match."
                } else {
                  onRegister(fullName, email, phone, password)
                }
              },
              enabled = !isBusy,
              colors = ButtonDefaults.buttonColors(containerColor = CivicTeal),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("register_submit_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  color = Color.White,
                  strokeWidth = 2.dp,
                )
              } else {
                Text("Create Citizen Account", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }
    }
  }
}
