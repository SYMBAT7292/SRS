package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.GoogleAuthHelper
import com.example.data.firebase.KaizenFirestoreRepository
import com.example.data.local.BrandingAndDemoStore
import com.example.data.local.DemoKaizenRepository
import com.example.data.model.TicketType
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.ui.components.KaznuTopAppBar
import com.example.ui.screens.AdminKaizenTab
import com.example.ui.screens.AdminKpiAndStaffTab
import com.example.ui.screens.AdminProblemsTab
import com.example.ui.screens.AdminVerificationTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BrandingSettingsScreen
import com.example.ui.screens.MyTicketsTab
import com.example.ui.screens.StaffAssignedTab
import com.example.ui.screens.StaffInProgressTab
import com.example.ui.screens.StaffProfileTab
import com.example.ui.screens.SubmitTicketTab
import com.example.ui.screens.TicketDetailScreen
import com.example.ui.screens.UserHomeTab
import com.example.ui.screens.UserNotificationsAndProfileTab
import com.example.ui.theme.KaizenHubTheme
import com.example.ui.theme.KaznuGold
import com.example.ui.theme.KaznuGoldSoft
import com.example.ui.theme.KaznuNavy
import com.example.ui.theme.KaznuWhite
import com.example.ui.theme.StatusWarningBg
import com.example.ui.viewmodel.KaizenHubViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KaizenHubTheme {
                AlFarabiKaizenApp()
            }
        }
    }
}

private data class NavTabItem(
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
    val tag: String
)

@Composable
fun AlFarabiKaizenApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var cloudUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            cloudUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val vmKey = cloudUser?.uid ?: "local_demo_workspace"
    val viewModel: KaizenHubViewModel = key(vmKey) {
        viewModel(
            key = vmKey,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    KaizenHubViewModel(
                        firestoreRepo = KaizenFirestoreRepository(db, Firebase.auth),
                        demoRepo = DemoKaizenRepository(),
                        brandingStore = BrandingAndDemoStore(app.applicationContext),
                        auth = Firebase.auth
                    )
                }
            }
        )
    }

    LaunchedEffect(cloudUser?.uid) {
        val user = cloudUser
        if (user != null) {
            viewModel.onCloudUserAuthenticated(user)
        }
    }

    val session by viewModel.session.collectAsStateWithLifecycle()
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val kpi by viewModel.kpiSummary.collectAsStateWithLifecycle()
    val customLogoPath by viewModel.customLogoPath.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val cloudSyncError by viewModel.cloudSyncError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val activeSession = session
    if (activeSession == null) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AuthScreen(
                    customLogoPath = customLogoPath,
                    onDemoLogin = { role, staffId -> viewModel.loginDemoWithRole(role, staffId) },
                    onCredentialsLogin = { email, pass -> viewModel.loginDemoCredentials(email, pass) },
                    onRegister = { name, dept, email, pass, role ->
                        viewModel.registerDemoAccount(name, dept, email, pass, role)
                    },
                    onCloudAuthSuccess = { user, role ->
                        viewModel.onCloudUserAuthenticated(user, role)
                    },
                    onError = { msg -> viewModel.showMessage(msg) }
                )
            }
        }
    } else {
        AuthenticatedWorkspace(
            session = activeSession,
            viewModel = viewModel,
            tickets = tickets,
            notifications = notifications,
            kpi = kpi,
            customLogoPath = customLogoPath,
            cloudSyncError = cloudSyncError,
            snackbarHostState = snackbarHostState,
            onLogout = {
                viewModel.logout(
                    onCloudSignOutRequested = {
                        GoogleAuthHelper.signOut(credentialManager, scope)
                    }
                )
            }
        )
    }
}

@Composable
private fun AuthenticatedWorkspace(
    session: UserSession,
    viewModel: KaizenHubViewModel,
    tickets: List<com.example.data.model.KaizenTicket>,
    notifications: List<com.example.data.model.AppNotification>,
    kpi: com.example.data.model.KpiSummary,
    customLogoPath: String?,
    cloudSyncError: String?,
    snackbarHostState: SnackbarHostState,
    onLogout: () -> Unit
) {
    var selectedTabIndex by remember(session.role, session.uid) { mutableIntStateOf(0) }
    var quickCreateType by remember { mutableStateOf(TicketType.PROBLEM) }
    var selectedTicketId by remember { mutableStateOf<String?>(null) }
    var showBrandingScreen by remember { mutableStateOf(false) }

    val selectedTicket = remember(tickets, selectedTicketId) {
        tickets.firstOrNull { it.id == selectedTicketId }
    }

    if (showBrandingScreen) {
        BrandingSettingsScreen(
            session = session,
            customLogoPath = customLogoPath,
            onLogoPicked = { uri -> viewModel.updateCustomLogo(uri) },
            onResetLogo = { viewModel.resetCustomLogo() },
            onSeedOrResetData = { viewModel.seedCloudDemoData() },
            onBack = { showBrandingScreen = false }
        )
        return
    }

    if (selectedTicket != null) {
        TicketDetailScreen(
            ticket = selectedTicket,
            session = session,
            customLogoPath = customLogoPath,
            onBack = { selectedTicketId = null },
            onCreateCameraFile = { viewModel.createCameraTempFile() },
            onCopyGalleryUri = { uri, cb -> viewModel.copyPickedPhoto(uri, "ticket", cb) },
            onMessage = { viewModel.showMessage(it) },
            onUserConfirmOrReturn = { t, confirm, rating, comment ->
                viewModel.userConfirmOrReturn(t, confirm, rating, comment)
            },
            onAdminAssignProblem = { t, prio, staff, deadline, comment ->
                viewModel.adminAssignProblem(t, prio, staff, deadline, comment)
            },
            onAdminUpdateKaizen = { t, st, staff, deadline, comment, reason ->
                viewModel.adminUpdateKaizen(t, st, staff, deadline, comment, reason)
            },
            onAdminVerifyReport = { t, approve, comment ->
                viewModel.adminVerifyReport(t, approve, comment)
            },
            onStaffAccept = { t -> viewModel.staffAcceptTicket(t) },
            onStaffSaveOrSubmit = { t, delay, before, after, report, submit ->
                viewModel.staffSaveProgressOrSubmit(t, delay, before, after, report, submit)
            }
        )
        return
    }

    val unreadCount = notifications.count { !it.readFlag }
    val verificationCount = tickets.count { it.statusEnum == com.example.data.model.TicketStatus.ON_VERIFICATION }

    val tabs = when (session.role) {
        UserRole.USER -> listOf(
            NavTabItem("Главная", Icons.Default.Home, tag = "tab_user_home"),
            NavTabItem("Подать", Icons.Default.AddCircle, tag = "tab_user_submit"),
            NavTabItem("Обращения", Icons.Default.FolderShared, tag = "tab_user_tickets"),
            NavTabItem("Профиль", Icons.Default.Notifications, badgeCount = unreadCount, tag = "tab_user_profile")
        )
        UserRole.ADMIN -> listOf(
            NavTabItem("Проблемы", Icons.Default.ReportProblem, tag = "tab_admin_problems"),
            NavTabItem("Kaizen", Icons.Default.Lightbulb, tag = "tab_admin_kaizen"),
            NavTabItem("Проверка", Icons.Default.AssignmentTurnedIn, badgeCount = verificationCount, tag = "tab_admin_verify"),
            NavTabItem("KPI и штат", Icons.Default.Analytics, tag = "tab_admin_kpi")
        )
        UserRole.STAFF -> listOf(
            NavTabItem("Назначены", Icons.Default.Assignment, tag = "tab_staff_assigned"),
            NavTabItem("В работе", Icons.Default.Build, tag = "tab_staff_work"),
            NavTabItem("Профиль", Icons.Default.Person, tag = "tab_staff_profile")
        )
    }

    val safeTab = selectedTabIndex.coerceIn(0, tabs.lastIndex)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            topBar = {
                KaznuTopAppBar(
                    customLogoPath = customLogoPath,
                    role = session.role,
                    isCloudMode = session.isCloudAuthenticated,
                    onOpenBranding = { showBrandingScreen = true }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = KaznuWhite,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        tabs.forEachIndexed { idx, item ->
                            NavigationBarItem(
                                selected = safeTab == idx,
                                onClick = { selectedTabIndex = idx },
                                modifier = Modifier.testTag(item.tag),
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (item.badgeCount > 0) {
                                                Badge(containerColor = KaznuGold, contentColor = KaznuNavy) {
                                                    Text(item.badgeCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = KaznuNavy,
                                    selectedTextColor = KaznuNavy,
                                    indicatorColor = KaznuGoldSoft
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = KaznuWhite) {
                        tabs.forEachIndexed { idx, item ->
                            NavigationRailItem(
                                selected = safeTab == idx,
                                onClick = { selectedTabIndex = idx },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (item.badgeCount > 0) {
                                                Badge(containerColor = KaznuGold, contentColor = KaznuNavy) {
                                                    Text(item.badgeCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (!cloudSyncError.isNullOrBlank()) {
                        Surface(
                            color = StatusWarningBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cloudSyncError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }

                    when (session.role) {
                        UserRole.USER -> when (safeTab) {
                            0 -> UserHomeTab(
                                session = session,
                                customLogoPath = customLogoPath,
                                tickets = tickets,
                                onQuickCreate = { type ->
                                    quickCreateType = type
                                    selectedTabIndex = 1
                                },
                                onOpenTicket = { t -> selectedTicketId = t.id }
                            )
                            1 -> SubmitTicketTab(
                                session = session,
                                initialType = quickCreateType,
                                nextNumberPreview = "KZ-%03d".format((tickets.mapNotNull { it.ticketNumber.removePrefix("KZ-").toIntOrNull() }.maxOrNull() ?: 0) + 1),
                                onCreateCameraFile = { viewModel.createCameraTempFile() },
                                onCopyGalleryUri = { uri, cb -> viewModel.copyPickedPhoto(uri, "ticket", cb) },
                                onMessage = { viewModel.showMessage(it) },
                                onSubmitTicket = { type, title, cat, desc, loc, sol, eff, photo ->
                                    val ok = viewModel.submitTicket(type, title, cat, desc, loc, sol, eff, photo)
                                    if (ok) selectedTabIndex = 2
                                    ok
                                }
                            )
                            2 -> MyTicketsTab(
                                tickets = tickets,
                                onOpenTicket = { t -> selectedTicketId = t.id }
                            )
                            else -> UserNotificationsAndProfileTab(
                                session = session,
                                customLogoPath = customLogoPath,
                                notifications = notifications,
                                onMarkRead = { viewModel.markNotificationRead(it) },
                                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                onOpenBranding = { showBrandingScreen = true },
                                onSwitchCloudRole = { r -> viewModel.switchCloudRolePreview(r) },
                                onLogout = onLogout
                            )
                        }

                        UserRole.ADMIN -> when (safeTab) {
                            0 -> AdminProblemsTab(
                                tickets = tickets,
                                onOpenTicket = { t -> selectedTicketId = t.id }
                            )
                            1 -> AdminKaizenTab(
                                tickets = tickets,
                                onOpenTicket = { t -> selectedTicketId = t.id }
                            )
                            2 -> AdminVerificationTab(
                                tickets = tickets,
                                onOpenTicket = { t -> selectedTicketId = t.id }
                            )
                            else -> AdminKpiAndStaffTab(
                                session = session,
                                customLogoPath = customLogoPath,
                                kpi = kpi,
                                onOpenBranding = { showBrandingScreen = true },
                                onSwitchCloudRole = { r -> viewModel.switchCloudRolePreview(r) },
                                onLogout = onLogout
                            )
                        }

                        UserRole.STAFF -> when (safeTab) {
                            0 -> StaffAssignedTab(
                                session = session,
                                tickets = tickets,
                                onOpenTicket = { t -> selectedTicketId = t.id }
                            )
                            1 -> StaffInProgressTab(
                                session = session,
                                tickets = tickets,
                                onOpenTicket = { t -> selectedTicketId = t.id }
                            )
                            else -> StaffProfileTab(
                                session = session,
                                customLogoPath = customLogoPath,
                                tickets = tickets,
                                onOpenBranding = { showBrandingScreen = true },
                                onSwitchCloudRole = { r -> viewModel.switchCloudRolePreview(r) },
                                onLogout = onLogout
                            )
                        }
                    }
                }
            }
        }
    }
}
