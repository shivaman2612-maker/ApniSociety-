package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.MiscellaneousServices
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.MiscellaneousServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.RolePreferences
import com.example.data.model.AppPrefsState
import com.example.data.model.BillStatus
import com.example.data.model.MaintenanceDue
import com.example.data.model.UserRole
import com.example.data.model.VisitorEntry
import com.example.data.repository.SocietyRepository
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.getFirebaseAuthOrNull
import com.example.ui.auth.performSignOut
import com.example.ui.components.DueDetailSheet
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.SocietyTopBar
import com.example.ui.components.VisitorQrPassSheet
import com.example.ui.screens.AdminManagementScreen
import com.example.ui.screens.AdminOverviewScreen
import com.example.ui.screens.AdminReportsScreen
import com.example.ui.screens.AdminResidentsScreen
import com.example.ui.screens.AuthFlowScreen
import com.example.ui.screens.GuardHistoryScreen
import com.example.ui.screens.GuardHomeScreen
import com.example.ui.screens.GuardInsideScreen
import com.example.ui.screens.GuardVerifyPassScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ResidentGateScreen
import com.example.ui.screens.ResidentHomeScreen
import com.example.ui.screens.ResidentServicesScreen
import com.example.ui.screens.SocietySetupScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.ApniSocietyTheme
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.L
import com.example.ui.theme.LocalSocietyStrings
import com.example.ui.theme.SaffronWarning
import com.example.ui.theme.stringsForLanguage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

const val ROUTE_ADMIN_DASHBOARD = "admin_dashboard"
const val ROUTE_ADMIN_RESIDENTS = "admin_residents"
const val ROUTE_ADMIN_MGMT = "admin_mgmt"
const val ROUTE_ADMIN_REPORTS = "admin_reports"

const val ROUTE_RES_HOME = "res_home"
const val ROUTE_RES_SERVICES = "res_services"
const val ROUTE_RES_VISITORS = "res_visitors"
const val ROUTE_RES_NOTICES = "res_notices"

const val ROUTE_GUARD_HOME = "guard_home"
const val ROUTE_GUARD_VERIFY = "guard_verify"
const val ROUTE_GUARD_ENTRIES = "guard_entries"
const val ROUTE_GUARD_HISTORY = "guard_history"

const val ROUTE_PROFILE = "profile"

private data class NavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun ApniSocietyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val rolePreferences = remember(context) { RolePreferences(context.applicationContext) }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val prefs by rolePreferences.prefsFlow.collectAsStateWithLifecycle(initialValue = AppPrefsState())

    val firebaseAuth = remember(context) { getFirebaseAuthOrNull(context) }
    var currentUser by remember { mutableStateOf(firebaseAuth?.currentUser) }
    var showSplash by remember { mutableStateOf(true) }
    var autoSignInAttempted by remember { mutableStateOf(false) }

    DisposableEffect(firebaseAuth) {
        if (firebaseAuth == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            firebaseAuth.addAuthStateListener(listener)
            onDispose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    LaunchedEffect(showSplash, prefs.onboardingCompleted, currentUser, firebaseAuth) {
        if (!showSplash && prefs.onboardingCompleted && currentUser == null && !autoSignInAttempted && firebaseAuth != null) {
            autoSignInAttempted = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = firebaseAuth.currentUser },
                onUnauthenticated = { /* stay on AuthFlowScreen */ },
                scope = scope
            )
        }
    }

    ApniSocietyTheme(darkTheme = prefs.darkModeEnabled) {
        CompositionLocalProvider(LocalSocietyStrings provides stringsForLanguage(prefs.language)) {
            when {
                showSplash -> SplashScreen(onFinished = { showSplash = false })
                !prefs.onboardingCompleted -> OnboardingScreen(
                    onComplete = { scope.launch { rolePreferences.completeOnboarding() } }
                )
                currentUser == null -> AuthFlowScreen(
                    onAuthSuccess = { currentUser = firebaseAuth?.currentUser }
                )
                else -> {
                    val user = currentUser!!
                    AuthenticatedSocietyRoot(
                        user = user,
                        rolePreferences = rolePreferences,
                        onSignOut = {
                            performSignOut(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = { currentUser = null }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedSocietyRoot(
    user: FirebaseUser,
    rolePreferences: RolePreferences,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val uid = user.uid

    key(uid) {
        val repository = remember(context) { SocietyRepository(context.applicationContext) }
        val viewModel: SocietyViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer { SocietyViewModel(uid, repository, rolePreferences) }
            }
        )

        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val passResult by viewModel.passResult.collectAsStateWithLifecycle()
        val selectedPass by viewModel.selectedPassForSheet.collectAsStateWithLifecycle()
        val selectedBill by viewModel.selectedBillForSheet.collectAsStateWithLifecycle()
        val setupBusy by viewModel.setupBusy.collectAsStateWithLifecycle()
        val setupError by viewModel.setupError.collectAsStateWithLifecycle()

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            state.userProfile == null || state.societyId.isBlank() -> {
                SocietySetupScreen(
                    defaultDisplayName = user.displayName.orEmpty(),
                    userEmail = user.email.orEmpty(),
                    isBusy = setupBusy,
                    errorMessage = setupError,
                    onClearError = viewModel::clearSetupError,
                    onCreateSociety = viewModel::createSociety,
                    onJoinSociety = viewModel::joinSociety,
                    onSignOut = onSignOut
                )
            }
            else -> {
                MainWorkspaceShell(
                    state = state,
                    passResult = passResult,
                    selectedPass = selectedPass,
                    selectedBill = selectedBill,
                    viewModel = viewModel,
                    onSignOut = onSignOut
                )
            }
        }
    }
}

@Composable
private fun MainWorkspaceShell(
    state: SocietyUiState,
    passResult: PassCodeVerificationResult,
    selectedPass: VisitorEntry?,
    selectedBill: MaintenanceDue?,
    viewModel: SocietyViewModel,
    onSignOut: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showNotifSheet by remember { mutableStateOf(false) }
    var currentTabIndex by remember { mutableIntStateOf(0) }
    var residentServiceSubTab by remember { mutableIntStateOf(0) }
    var adminMgmtSubTab by remember { mutableIntStateOf(0) }

    val colors = MaterialTheme.colorScheme
    val strings = L.strings

    LaunchedEffect(state.activeRole) {
        currentTabIndex = 0
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val destinations = remember(
        state.activeRole,
        state.prefs.language,
        state.residentPendingApprovals.size,
        state.openComplaintsCount,
        state.pendingBookingsCount,
        state.visitorsInsideCount,
        state.pendingApprovalsCount
    ) {
        when (state.activeRole) {
            UserRole.ADMIN -> listOf(
                NavDest(ROUTE_ADMIN_DASHBOARD, strings.navDashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
                NavDest(ROUTE_ADMIN_RESIDENTS, strings.navResidents, Icons.Rounded.Groups, Icons.Outlined.Groups),
                NavDest(ROUTE_ADMIN_MGMT, strings.navManagement, Icons.Rounded.ManageAccounts, Icons.Outlined.ManageAccounts, badgeCount = state.pendingBookingsCount + state.openComplaintsCount),
                NavDest(ROUTE_ADMIN_REPORTS, strings.navReports, Icons.Rounded.Assessment, Icons.Outlined.Assessment),
                NavDest(ROUTE_PROFILE, strings.navProfile, Icons.Rounded.Person, Icons.Outlined.Person),
            )
            UserRole.RESIDENT -> listOf(
                NavDest(ROUTE_RES_HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home),
                NavDest(ROUTE_RES_SERVICES, strings.navServices, Icons.Rounded.MiscellaneousServices, Icons.Outlined.MiscellaneousServices),
                NavDest(ROUTE_RES_VISITORS, strings.navVisitors, Icons.Rounded.QrCode2, Icons.Outlined.QrCode2, badgeCount = state.residentPendingApprovals.size),
                NavDest(ROUTE_RES_NOTICES, strings.navNotices, Icons.Rounded.Campaign, Icons.Outlined.Campaign),
                NavDest(ROUTE_PROFILE, strings.navProfile, Icons.Rounded.Person, Icons.Outlined.Person),
            )
            UserRole.GUARD -> listOf(
                NavDest(ROUTE_GUARD_HOME, strings.navHome, Icons.Rounded.Shield, Icons.Outlined.Shield, badgeCount = state.pendingApprovalsCount),
                NavDest(ROUTE_GUARD_VERIFY, strings.navVisitors, Icons.Rounded.Pin, Icons.Outlined.Pin),
                NavDest(ROUTE_GUARD_ENTRIES, strings.navEntries, Icons.Rounded.Groups, Icons.Outlined.Groups, badgeCount = state.visitorsInsideCount),
                NavDest(ROUTE_GUARD_HISTORY, strings.navHistory, Icons.Rounded.History, Icons.Outlined.History),
                NavDest(ROUTE_PROFILE, strings.navProfile, Icons.Rounded.Person, Icons.Outlined.Person),
            )
        }
    }

    val safeIndex = currentTabIndex.coerceIn(0, destinations.lastIndex)
    val activeRoute = destinations[safeIndex].route
    val unreadAlerts = state.pendingApprovalsCount + state.bills.count { it.status == BillStatus.OVERDUE } + state.pendingBookingsCount

    BackHandler(enabled = safeIndex != 0) {
        currentTabIndex = 0
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(colors.background)) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = colors.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = colors.onBackground,
                        contentColor = colors.background,
                        actionColor = EmeraldSecondary,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = colors.outlineVariant)
                        NavigationBar(
                            containerColor = colors.surfaceContainer,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            destinations.forEachIndexed { idx, dest ->
                                val selected = idx == safeIndex
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTabIndex = idx },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (dest.badgeCount > 0) {
                                                    Badge(containerColor = SaffronWarning, contentColor = Color.White) {
                                                        Text(dest.badgeCount.coerceAtMost(9).toString())
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = dest.label)
                                        }
                                    },
                                    label = {
                                        Text(dest.label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.primary,
                                        selectedTextColor = colors.primary,
                                        indicatorColor = colors.primaryContainer,
                                        unselectedIconColor = colors.onSurfaceVariant,
                                        unselectedTextColor = colors.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(containerColor = colors.surfaceContainer, modifier = Modifier.fillMaxHeight()) {
                        destinations.forEachIndexed { idx, dest ->
                            val selected = idx == safeIndex
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTabIndex = idx },
                                icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = dest.label) },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.primary,
                                    selectedTextColor = colors.primary,
                                    indicatorColor = colors.primaryContainer
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                    Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)) {
                        SocietyTopBar(
                            activeRole = state.activeRole,
                            societyName = state.societyName,
                            unreadAlerts = unreadAlerts,
                            onNotificationsClick = { showNotifSheet = true }
                        )
                        HorizontalDivider(color = colors.outlineVariant)

                        Crossfade(
                            targetState = Pair(state.activeRole, activeRoute),
                            animationSpec = tween(durationMillis = 160),
                            label = "workspace_route"
                        ) { (_, route) ->
                            when (route) {
                                // Admin 5 tabs
                                ROUTE_ADMIN_DASHBOARD -> AdminOverviewScreen(
                                    state = state,
                                    onOpenResidents = { currentTabIndex = 1 },
                                    onOpenManagementTab = { tab -> adminMgmtSubTab = tab; currentTabIndex = 2 },
                                    onOpenReports = { currentTabIndex = 3 },
                                    onViewVisitor = { viewModel.showPassSheet(it) },
                                    onSelectBill = { viewModel.showBillSheet(it) },
                                    onAddResident = viewModel::addResident,
                                    onCreateDue = viewModel::createDue,
                                    onAddStaff = viewModel::addStaff,
                                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                )
                                ROUTE_ADMIN_RESIDENTS -> AdminResidentsScreen(state = state, onAddResident = viewModel::addResident)
                                ROUTE_ADMIN_MGMT -> AdminManagementScreen(
                                    state = state,
                                    initialTab = adminMgmtSubTab,
                                    onTabChange = { adminMgmtSubTab = it },
                                    onAddStaff = viewModel::addStaff,
                                    onToggleDuty = viewModel::toggleStaffDuty,
                                    onAddFacility = viewModel::addFacility,
                                    onApproveBooking = viewModel::approveBooking,
                                    onRejectBooking = viewModel::rejectBooking,
                                    onAdvanceComplaint = viewModel::advanceComplaint,
                                    onPublishNotice = viewModel::publishNotice,
                                    onDeleteNotice = viewModel::deleteNotice
                                )
                                ROUTE_ADMIN_REPORTS -> AdminReportsScreen(
                                    state = state,
                                    onSelectBill = { viewModel.showBillSheet(it) },
                                    onCreateDue = viewModel::createDue
                                )

                                // Resident 5 tabs
                                ROUTE_RES_HOME -> ResidentHomeScreen(
                                    state = state,
                                    onViewDueClick = { viewModel.showBillSheet(it) },
                                    onOpenServiceSub = { sub -> residentServiceSubTab = sub; currentTabIndex = 1 },
                                    onOpenVisitors = { currentTabIndex = 2 },
                                    onOpenNotices = { currentTabIndex = 3 },
                                    onOpenProfile = { currentTabIndex = 4 },
                                    onApproveVisitor = viewModel::approveVisitor,
                                    onDenyVisitor = viewModel::denyVisitor,
                                    onViewPass = { viewModel.showPassSheet(it) }
                                )
                                ROUTE_RES_SERVICES -> ResidentServicesScreen(
                                    state = state,
                                    selectedSubTab = residentServiceSubTab,
                                    onSubTabChange = { residentServiceSubTab = it },
                                    onSelectBill = { viewModel.showBillSheet(it) },
                                    onRaiseComplaint = viewModel::raiseComplaint,
                                    onAdvanceComplaint = viewModel::advanceComplaint,
                                    onRequestBooking = viewModel::requestBooking
                                )
                                ROUTE_RES_VISITORS -> ResidentGateScreen(
                                    state = state,
                                    onGeneratePass = viewModel::generateGuestPass,
                                    onApproveVisitor = viewModel::approveVisitor,
                                    onDenyVisitor = viewModel::denyVisitor,
                                    onViewPass = { viewModel.showPassSheet(it) }
                                )
                                ROUTE_RES_NOTICES -> NoticesScreen(
                                    state = state,
                                    canPublish = false,
                                    onPublishNotice = viewModel::publishNotice,
                                    onDeleteNotice = viewModel::deleteNotice
                                )

                                // Security Guard 5 tabs
                                ROUTE_GUARD_HOME -> GuardHomeScreen(
                                    state = state,
                                    onLogEntry = viewModel::logGuardEntry,
                                    onOpenExitTab = { currentTabIndex = 2 },
                                    onApproveVisitor = viewModel::approveVisitor,
                                    onDenyVisitor = viewModel::denyVisitor,
                                    onViewPass = { viewModel.showPassSheet(it) }
                                )
                                ROUTE_GUARD_VERIFY -> GuardVerifyPassScreen(
                                    state = state,
                                    passResult = passResult,
                                    onVerifyPassCode = viewModel::verifyPassCode,
                                    onClearResult = viewModel::clearPassResult
                                )
                                ROUTE_GUARD_ENTRIES -> GuardInsideScreen(
                                    state = state,
                                    onMarkExit = viewModel::markVisitorExited,
                                    onViewPass = { viewModel.showPassSheet(it) }
                                )
                                ROUTE_GUARD_HISTORY -> GuardHistoryScreen(
                                    state = state,
                                    onViewPass = { viewModel.showPassSheet(it) }
                                )

                                // Shared Profile & Settings
                                else -> ProfileSettingsScreen(
                                    state = state,
                                    onToggleDarkMode = viewModel::setDarkMode,
                                    onSelectLanguage = viewModel::setLanguage,
                                    onToggleNotification = viewModel::setNotificationPref,
                                    onAddFamily = viewModel::addFamilyMember,
                                    onDeleteFamily = viewModel::deleteFamilyMember,
                                    onAddVehicle = viewModel::addVehicle,
                                    onDeleteVehicle = viewModel::deleteVehicle,
                                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                    onLogout = onSignOut
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotifSheet) {
        NotificationsSheet(state = state, onDismiss = { showNotifSheet = false })
    }
    selectedPass?.let { pass ->
        VisitorQrPassSheet(pass = pass, onMarkExit = viewModel::markVisitorExited, onDismiss = { viewModel.showPassSheet(null) })
    }
    selectedBill?.let { bill ->
        DueDetailSheet(
            bill = bill,
            isAdmin = state.activeRole == UserRole.ADMIN,
            onAdminUpdateStatus = viewModel::updateDueStatusByAdmin,
            onDismiss = { viewModel.showBillSheet(null) }
        )
    }
}
