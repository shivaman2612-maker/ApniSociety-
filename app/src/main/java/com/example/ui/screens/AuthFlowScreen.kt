package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.auth.isFirebaseConfigured
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.components.SocietyCard
import com.example.ui.theme.LogoCreamBackdrop
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SocietyTheme

/**
 * Clean Login & Sign Up screen powered by Google Sign-In (Credential Manager).
 * Zero OTP, zero fake demo accounts.
 */
@Composable
fun AuthFlowScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Sign Up
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val firebaseReady = remember(context) { isFirebaseConfigured(context) }

    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = LogoCreamBackdrop,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 26.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.apni_society_logo),
                    contentDescription = "Apni Society Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .height(108.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Aapki Society, Aapka Digital Management.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NavyPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }

        SocietyCard {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceVariant
            ) {
                SecondaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = colors.surfaceVariant,
                    contentColor = colors.primary,
                    divider = {}
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0; errorMsg = null },
                        text = { Text("Login") },
                        modifier = Modifier.testTag("auth_tab_login")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1; errorMsg = null },
                        text = { Text("Sign Up") },
                        modifier = Modifier.testTag("auth_tab_signup")
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = if (selectedTab == 0) "Login to Your Society" else "Create Your Account",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (selectedTab == 0) {
                    "Sign in with your Google account to access your online housing society workspace."
                } else {
                    "Continue with Google, then create a new society as Admin or join an existing society using a Society Code."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )

            if (!firebaseReady && errorMsg == null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Firebase config missing in this APK build. Add app/google-services.json (GOOGLE_SERVICES_JSON secret in GitHub Actions) and rebuild to enable Google Sign-In.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.onWarningContainer
                )
            }

            if (errorMsg != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = errorMsg ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error
                )
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    isLoading = true
                    errorMsg = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMsg = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 0) colors.primary else ext.successSolid,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (selectedTab == 0) Icons.Rounded.Login else Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (selectedTab == 0) "Login with Google" else "Sign Up with Google",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        SocietyCard(containerColor = colors.surfaceVariant) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.successContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = ext.onSuccessContainer)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Online Society Service Platform", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                    Text(
                        "No OTP login. Dues are tracked online and updated exclusively by your Society Admin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private enum class OnboardingMode {
    CHOICE, CREATE_SOCIETY, JOIN_SOCIETY
}

/**
 * Shown right after Google Sign-In when the user does not yet have a society profile in Firestore.
 */
@Composable
fun SocietySetupScreen(
    defaultDisplayName: String,
    userEmail: String,
    isBusy: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onCreateSociety: (societyName: String, city: String, totalFlats: Int, adminName: String, phone: String) -> Unit,
    onJoinSociety: (joinCode: String, role: UserRole, fullName: String, phone: String, flatCode: String, gateShift: String) -> Unit,
    onSignOut: () -> Unit
) {
    var mode by remember { mutableStateOf(OnboardingMode.CHOICE) }
    var societyName by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var totalFlatsText by remember { mutableStateOf("40") }
    var fullName by remember { mutableStateOf(defaultDisplayName) }
    var phone by remember { mutableStateOf("") }
    var joinCode by remember { mutableStateOf("") }
    var joinRole by remember { mutableStateOf(UserRole.RESIDENT) }
    var flatCode by remember { mutableStateOf("") }
    var gateShift by remember { mutableStateOf("Main Gate 1 • Day") }

    val colors = MaterialTheme.colorScheme
    val ext = SocietyTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (mode != OnboardingMode.CHOICE) {
                    IconButton(onClick = { mode = OnboardingMode.CHOICE; onClearError() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.onBackground)
                    }
                }
                Column {
                    Text(
                        text = when (mode) {
                            OnboardingMode.CHOICE -> "Complete Sign Up"
                            OnboardingMode.CREATE_SOCIETY -> "Create Society"
                            OnboardingMode.JOIN_SOCIETY -> "Join Society"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground
                    )
                    if (userEmail.isNotBlank()) {
                        Text(userEmail, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }
            IconButton(onClick = onSignOut, modifier = Modifier.testTag("setup_sign_out_button")) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out", tint = ext.mutedText)
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            SocietyCard(containerColor = ext.dangerContainer, borderColor = ext.onDangerContainer.copy(alpha = 0.35f)) {
                Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = ext.onDangerContainer)
            }
        }

        when (mode) {
            OnboardingMode.CHOICE -> {
                Text(
                    text = "Set up your new housing society as Admin, or join an existing one with a Society Code.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                SocietyCard(
                    onClick = { mode = OnboardingMode.CREATE_SOCIETY; onClearError() },
                    modifier = Modifier.testTag("setup_create_society_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ext.warningContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AddBusiness, contentDescription = null, tint = ext.onWarningContainer)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Create New Society", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            Text("Register as Society Admin to manage flats, dues, notices & staff.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
                SocietyCard(
                    onClick = { mode = OnboardingMode.JOIN_SOCIETY; onClearError() },
                    modifier = Modifier.testTag("setup_join_society_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ext.successContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = ext.onSuccessContainer)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Join Existing Society", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            Text("Enter the Society Join Code shared by your Admin to join as Resident or Security.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }

            OnboardingMode.CREATE_SOCIETY -> {
                SocietyCard {
                    OutlinedTextField(
                        value = societyName,
                        onValueChange = { societyName = it; onClearError() },
                        label = { Text("Society Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = societyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("create_society_name")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it; onClearError() },
                        label = { Text("City / Locality") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = societyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = totalFlatsText,
                        onValueChange = { totalFlatsText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Total Flats") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = societyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; onClearError() },
                        label = { Text("Admin Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = societyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10) },
                        label = { Text("Contact Number (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = societyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        enabled = !isBusy && societyName.trim().length >= 2 && city.trim().length >= 2 && fullName.isNotBlank(),
                        onClick = {
                            onCreateSociety(
                                societyName,
                                city,
                                totalFlatsText.toIntOrNull() ?: 40,
                                fullName,
                                phone
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("create_society_submit"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = Color.White)
                    ) {
                        if (isBusy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Create Society")
                        }
                    }
                }
            }

            OnboardingMode.JOIN_SOCIETY -> {
                SocietyCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(UserRole.RESIDENT to Icons.Rounded.Home, UserRole.GUARD to Icons.Rounded.Shield).forEach { (r, ic) ->
                            val selected = joinRole == r
                            Surface(
                                onClick = { joinRole = r },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.primaryContainer else colors.surfaceContainer,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(ic, contentDescription = null, tint = if (selected) colors.primary else colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(r.displayLabel, style = MaterialTheme.typography.labelLarge, color = colors.onBackground)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = { joinCode = it.uppercase().take(12); onClearError() },
                        label = { Text("Society Join Code (e.g., AS-4F8K)") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = societyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("join_society_code")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; onClearError() },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = societyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10) },
                        label = { Text("Mobile Number (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = societyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    if (joinRole == UserRole.GUARD) {
                        OutlinedTextField(
                            value = gateShift,
                            onValueChange = { gateShift = it },
                            label = { Text("Assigned Gate & Shift") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = societyTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        OutlinedTextField(
                            value = flatCode,
                            onValueChange = { flatCode = it.uppercase().take(12); onClearError() },
                            label = { Text("Flat Number (e.g., A-101)") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = societyTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        enabled = !isBusy && joinCode.trim().length >= 4 && fullName.isNotBlank() && (joinRole == UserRole.GUARD || flatCode.isNotBlank()),
                        onClick = { onJoinSociety(joinCode, joinRole, fullName, phone, flatCode, gateShift) },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("join_society_submit"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.successSolid, contentColor = Color.White)
                    ) {
                        if (isBusy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text("Join Society")
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Text("Use a Different Google Account", color = colors.onSurfaceVariant)
        }
    }
}
