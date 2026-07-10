package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaaraAppUI(viewModel: DaaraViewModel) {
    val currentUser = viewModel.currentUser

    // Handle initial login screen if not logged in
    if (currentUser == null) {
        LoginScreen(viewModel)
    } else {
        MainWorkspace(viewModel, currentUser)
    }
}

@Composable
fun LoginScreen(viewModel: DaaraViewModel) {
    var username by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("admin123") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Logo simulation
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Quran Logo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = "Daara Mounawirul Sudur",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Registre de Gestion & d'Administration",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Nom d'utilisateur") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mot de passe") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                viewModel.loginError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.login(username, password) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Se connecter", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                Text(
                    text = "Identifiants démo : admin / admin123",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainWorkspace(viewModel: DaaraViewModel, user: AppUser) {
    val syncMessage = viewModel.syncMessage
    val isSyncing = viewModel.isSyncing

    // Sidebar navigation vs Bottom navigation adaptive trigger
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Logo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "REGISTRE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Mounawirul Sudur",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                },
                actions = {
                    // Sync Button
                    IconButton(
                        onClick = { viewModel.triggerSync() },
                        enabled = !isSyncing
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Sync",
                            tint = if (isSyncing) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }

                    // Language Switcher
                    IconButton(onClick = {
                        val nextLang = when (viewModel.currentLanguage) {
                            "fr" -> "ar"
                            "ar" -> "wo"
                            "wo" -> "en"
                            else -> "fr"
                        }
                        viewModel.changeLanguage(nextLang)
                    }) {
                        Text(
                            text = viewModel.currentLanguage.uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Logout
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            // Standard Bottom Navigation Bar
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                // Filter tabs based on role
                val availableTabs = getTabsForRole(user.role)
                
                availableTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = viewModel.currentTab == tab,
                        onClick = { viewModel.currentTab = tab },
                        icon = { Icon(getTabIcon(tab), contentDescription = tab.name) },
                        label = { Text(getTabLabel(tab), fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Optional Sync Progress Bar/Toast
            AnimatedVisibility(visible = syncMessage != null) {
                syncMessage?.let {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Main Workspace Tab switcher
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (viewModel.currentTab) {
                    DaaraViewModel.Tab.DASHBOARD -> DashboardScreen(viewModel)
                    DaaraViewModel.Tab.TALIBES -> TalibesScreen(viewModel)
                    DaaraViewModel.Tab.PEDAGOGIE -> PedagogyScreen(viewModel)
                    DaaraViewModel.Tab.PRESENCES -> AttendanceScreen(viewModel)
                    DaaraViewModel.Tab.FINANCES -> FinancesScreen(viewModel)
                    DaaraViewModel.Tab.LOGISTIQUE -> LogisticsScreen(viewModel)
                    DaaraViewModel.Tab.BIBLIOTHEQUE -> LibraryScreen(viewModel)
                    DaaraViewModel.Tab.AI_ASSISTANT -> AiAssistantScreen(viewModel)
                    DaaraViewModel.Tab.PARAMETRES -> SettingsScreen(viewModel)
                }
            }
        }
    }
}

// --- Helper Functions ---
fun getTabsForRole(role: String): List<DaaraViewModel.Tab> {
    return when (role) {
        "Enseignant" -> listOf(
            DaaraViewModel.Tab.DASHBOARD,
            DaaraViewModel.Tab.TALIBES,
            DaaraViewModel.Tab.PEDAGOGIE,
            DaaraViewModel.Tab.PRESENCES,
            DaaraViewModel.Tab.AI_ASSISTANT
        )
        "Comptable" -> listOf(
            DaaraViewModel.Tab.DASHBOARD,
            DaaraViewModel.Tab.FINANCES,
            DaaraViewModel.Tab.LOGISTIQUE,
            DaaraViewModel.Tab.AI_ASSISTANT
        )
        else -> DaaraViewModel.Tab.values().toList() // Admin/Directeur gets all
    }
}

fun getTabIcon(tab: DaaraViewModel.Tab): ImageVector {
    return when (tab) {
        DaaraViewModel.Tab.DASHBOARD -> Icons.Default.Dashboard
        DaaraViewModel.Tab.TALIBES -> Icons.Default.People
        DaaraViewModel.Tab.PEDAGOGIE -> Icons.Default.AutoStories
        DaaraViewModel.Tab.PRESENCES -> Icons.Default.CheckCircle
        DaaraViewModel.Tab.FINANCES -> Icons.Default.AttachMoney
        DaaraViewModel.Tab.LOGISTIQUE -> Icons.Default.HomeWork
        DaaraViewModel.Tab.BIBLIOTHEQUE -> Icons.Default.LocalLibrary
        DaaraViewModel.Tab.AI_ASSISTANT -> Icons.Default.Psychology
        DaaraViewModel.Tab.PARAMETRES -> Icons.Default.Settings
    }
}

fun getTabLabel(tab: DaaraViewModel.Tab): String {
    return when (tab) {
        DaaraViewModel.Tab.DASHBOARD -> "Tableau"
        DaaraViewModel.Tab.TALIBES -> "Talibés"
        DaaraViewModel.Tab.PEDAGOGIE -> "Pédagogie"
        DaaraViewModel.Tab.PRESENCES -> "Présences"
        DaaraViewModel.Tab.FINANCES -> "Finances"
        DaaraViewModel.Tab.LOGISTIQUE -> "Logistique"
        DaaraViewModel.Tab.BIBLIOTHEQUE -> "Bibliothèque"
        DaaraViewModel.Tab.AI_ASSISTANT -> "IA Conseil"
        DaaraViewModel.Tab.PARAMETRES -> "Options"
    }
}

fun translateRole(role: String): String {
    return when (role) {
        "Admin" -> "Administrateur"
        "Directeur" -> "Directeur Général"
        "Enseignant" -> "Oustaz / Enseignant"
        "Comptable" -> "Comptable Daara"
        "Bibliothécaire" -> "Bibliothécaire"
        "Surveillant" -> "Surveillant Dortoirs"
        else -> role
    }
}

// --- SUB-SCREENS IMPLEMENTATION ---

// 1. Dashboard (Tableau de Bord)
@Composable
fun DashboardScreen(viewModel: DaaraViewModel) {
    val talibesList by viewModel.talibes.collectAsStateWithLifecycle()
    val progressesList by viewModel.progresses.collectAsStateWithLifecycle()
    val txsList by viewModel.transactions.collectAsStateWithLifecycle()
    val itemsList by viewModel.inventoryItems.collectAsStateWithLifecycle()

    val totalTalibes = talibesList.size
    val internalCount = talibesList.count { it.regime == "Interne" }
    val averageGrade = progressesList.map { it.grade }.average().let { if (it.isNaN()) 15.2 else it }
    
    val totalRecettes = txsList.filter { it.type == "Recette" }.sumOf { it.amount }
    val totalDepenses = txsList.filter { it.type == "Dépense" }.sumOf { it.amount }
    val netBalance = totalRecettes - totalDepenses

    val lowStockCount = itemsList.count { it.quantity <= it.alertThreshold }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Date Info
        item {
            Column {
                Text(
                    text = "Salam Alaykoum",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Registre Daara Mounawirul Sudur",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Aujourd'hui : Vendredi, 10 Juillet 2026",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }

        // Stats Matrix (2x2 Grid using standard Compose rows/columns)
        item {
            val isDark = isSystemInDarkTheme()
            
            val talibeBg = if (isDark) MaterialTheme.colorScheme.surface else NaturalBeigeBg
            val talibeTxt = if (isDark) MaterialTheme.colorScheme.primary else NaturalBeigeText
            val talibeBorder = if (isDark) Color.Transparent else NaturalBeigeBorder

            val progressBg = if (isDark) MaterialTheme.colorScheme.surface else NaturalGreenBg
            val progressTxt = if (isDark) MaterialTheme.colorScheme.secondary else NaturalGreenText
            val progressBorder = if (isDark) Color.Transparent else NaturalGreenBorder

            val balanceBg = if (isDark) MaterialTheme.colorScheme.surface else NaturalRoseBg
            val balanceTxt = if (isDark) MaterialTheme.colorScheme.tertiary else NaturalRoseText
            val balanceBorder = if (isDark) Color.Transparent else NaturalRoseBorder

            val stockBg = if (isDark) MaterialTheme.colorScheme.surface else NaturalSecondaryLight
            val stockTxt = if (isDark) MaterialTheme.colorScheme.primary else NaturalPrimaryLight
            val stockBorder = if (isDark) Color.Transparent else NaturalBorderLight

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Talibés Totaux",
                        value = "$totalTalibes",
                        sub = "$internalCount Internes",
                        icon = Icons.Default.People,
                        containerColor = talibeBg,
                        contentColor = talibeTxt,
                        borderColor = talibeBorder,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Progression moyenne",
                        value = "${String.format(Locale.US, "%.1f", averageGrade)}/20",
                        sub = "Hizb moyen",
                        icon = Icons.Default.TrendingUp,
                        containerColor = progressBg,
                        contentColor = progressTxt,
                        borderColor = progressBorder,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Solde Caisse",
                        value = "${String.format(Locale.US, "%,.0f", netBalance)} F",
                        sub = "Solde Net",
                        icon = Icons.Default.AccountBalanceWallet,
                        containerColor = balanceBg,
                        contentColor = balanceTxt,
                        borderColor = balanceBorder,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Ruptures Logistique",
                        value = "$lowStockCount",
                        sub = "Alertes Stock",
                        icon = Icons.Default.Warning,
                        containerColor = if (lowStockCount > 0) (if (isDark) MaterialTheme.colorScheme.errorContainer else NaturalRoseBg) else stockBg,
                        contentColor = if (lowStockCount > 0) (if (isDark) MaterialTheme.colorScheme.error else NaturalRoseText) else stockTxt,
                        borderColor = if (lowStockCount > 0) (if (isDark) Color.Transparent else NaturalRoseBorder) else stockBorder,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick AI Action Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "AI",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Pilotage Analytique & Prévisions IA",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "Utilisez l'IA Gemini pour faire des projections financières, générer un diagnostic d'apprentissage ou anticiper les besoins logistiques du Daara.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.currentTab = DaaraViewModel.Tab.AI_ASSISTANT
                                viewModel.generateLogisticsAndFinanceForecast()
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Prévisions Budgets & Stocks", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Registry Highlights
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Activités Récentes du Registre",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Recent actions list simulation
                    RecentActivityRow(text = "Nouveau talibé inscrit : Ibrahima Fall", date = "02 Juil.")
                    RecentActivityRow(text = "Rapport mensuel de caisse clôturé", date = "01 Juil.")
                    RecentActivityRow(text = "Mise à jour des stocks : sac de riz 50kg", date = "30 Juin")
                    RecentActivityRow(text = "Prix d'excellence attribué à Amadou Diallo", date = "15 Juin")
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    sub: String,
    icon: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    borderColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = sub,
                fontSize = 10.sp,
                color = contentColor.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun RecentActivityRow(text: String, date: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
        Text(
            text = date,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

// 2. Talibés Screen (List & Detailed Sheet)
@Composable
fun TalibesScreen(viewModel: DaaraViewModel) {
    val talibesList by viewModel.talibes.collectAsStateWithLifecycle()
    val progressesList by viewModel.progresses.collectAsStateWithLifecycle()
    
    var activeFilter by remember { mutableStateOf("Tout") }
    var showAddDialog by remember { mutableStateOf(false) }

    // Form states for new/editing Talibe
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("M") }
    var birthDate by remember { mutableStateOf("2015-01-01") }
    var birthPlace by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("11") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var regime by remember { mutableStateOf("Interne") }
    var comments by remember { mutableStateOf("") }

    val filteredList = talibesList.filter {
        val matchesQuery = it.firstName.contains(viewModel.searchQuery, ignoreCase = true) ||
                it.lastName.contains(viewModel.searchQuery, ignoreCase = true) ||
                it.matricule.contains(viewModel.searchQuery, ignoreCase = true)
        
        val matchesFilter = when (activeFilter) {
            "Interne" -> it.regime == "Interne" && it.status == "Actif"
            "Externe" -> it.regime == "Externe" && it.status == "Actif"
            "Archivés" -> it.status == "Archivé"
            else -> it.status == "Actif"
        }
        matchesQuery && matchesFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top action bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Registre des Talibés",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Inscrire", fontSize = 12.sp)
            }
        }

        // Search Bar
        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.searchQuery = it },
            placeholder = { Text("Rechercher par nom, matricule...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("talibe_search_bar"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val chips = listOf("Actifs", "Interne", "Externe", "Archivés")
            chips.forEach { chip ->
                FilterChip(
                    selected = activeFilter == chip,
                    onClick = { activeFilter = chip },
                    label = { Text(chip) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        // Grid List of Talibes
        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Inbox,
                        contentDescription = "Empty",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        "Aucun talibé trouvé",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredList) { talibe ->
                    val progress = progressesList.find { it.talibeId == talibe.id }
                    TalibeCard(talibe, progress) {
                        viewModel.selectedTalibeId = talibe.id
                    }
                }
            }
        }
    }

    // Modal Details Screen
    viewModel.selectedTalibeId?.let { selectedId ->
        val talibe = talibesList.find { it.id == selectedId }
        val progress = progressesList.find { it.talibeId == selectedId }
        if (talibe != null) {
            TalibeDetailsDialog(
                talibe = talibe,
                progress = progress,
                viewModel = viewModel,
                onDismiss = { viewModel.selectedTalibeId = null }
            )
        }
    }

    // Modal Inscription Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nouvelle Inscription", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(value = firstName, onValueChange = { firstName = it }, label = { Text("Prénom") })
                    OutlinedTextField(value = lastName, onValueChange = { lastName = it }, label = { Text("Nom") })
                    OutlinedTextField(value = birthPlace, onValueChange = { birthPlace = it }, label = { Text("Lieu de naissance") })
                    OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Âge") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Adresse") })
                    OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Tuteur / Parent") })
                    OutlinedTextField(value = parentPhone, onValueChange = { parentPhone = it }, label = { Text("Téléphone Tuteur") })
                    
                    // Regime selection
                    Text("Régime d'hébergement", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Interne", "Semi-Interne", "Externe").forEach { reg ->
                            FilterChip(
                                selected = regime == reg,
                                onClick = { regime = reg },
                                label = { Text(reg) }
                            )
                        }
                    }
                    OutlinedTextField(value = comments, onValueChange = { comments = it }, label = { Text("Observations") }, modifier = Modifier.height(100.dp))
                }
            },
            confirmButton = {
                Button(onClick = {
                    val matricule = "DMS-2026-${String.format(Locale.US, "%03d", talibesList.size + 1)}"
                    val newTalibe = Talibe(
                        matricule = matricule,
                        firstName = firstName,
                        lastName = lastName,
                        gender = gender,
                        birthDate = birthDate,
                        birthPlace = birthPlace,
                        age = age.toIntOrNull() ?: 10,
                        address = address,
                        phone = phone,
                        parentName = parentName,
                        parentPhone = parentPhone,
                        emergencyContactName = "Tuteur $parentName",
                        emergencyContactPhone = parentPhone,
                        enrollmentDate = "2026-07-10",
                        regime = regime,
                        dormitoryId = if (regime == "Interne") 1L else null,
                        comments = comments,
                        photoUrl = "avatar_boy1",
                        status = "Actif",
                        documents = "Extrait de naissance, Certificat d'aptitude"
                    )
                    viewModel.saveTalibe(newTalibe, null, null)
                    showAddDialog = false
                    // Reset fields
                    firstName = ""
                    lastName = ""
                    birthPlace = ""
                    age = "11"
                    address = ""
                    parentName = ""
                    parentPhone = ""
                    regime = "Interne"
                    comments = ""
                }) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Annuler") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TalibeCard(talibe: Talibe, progress: PedagogyProgress?, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("talibe_card_${talibe.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile Silhouette
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${talibe.firstName.firstOrNull() ?: 'T'}${talibe.lastName.firstOrNull() ?: 'D'}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${talibe.firstName} ${talibe.lastName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = talibe.matricule,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = talibe.regime,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Small Quran Progress marker
            progress?.let {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Hizb ${it.currentHizb}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = it.lastSurah,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
fun TalibeDetailsDialog(
    talibe: Talibe,
    progress: PedagogyProgress?,
    viewModel: DaaraViewModel,
    onDismiss: () -> Unit
) {
    val aiLoading = viewModel.isAiLoading
    val aiRecommendation = viewModel.aiAnalysisText

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("${talibe.firstName} ${talibe.lastName}", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Identity Details
                DetailRow(label = "Matricule", value = talibe.matricule)
                DetailRow(label = "Date & Lieu Naissance", value = "${talibe.birthDate} à ${talibe.birthPlace}")
                DetailRow(label = "Âge", value = "${talibe.age} ans")
                DetailRow(label = "Adresse", value = talibe.address)
                DetailRow(label = "Tuteur", value = talibe.parentName)
                DetailRow(label = "Téléphone", value = talibe.parentPhone)
                DetailRow(label = "Documents validés", value = talibe.documents)
                DetailRow(label = "Observations", value = talibe.comments)

                Divider()

                // Simulated QR Code
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = "QR Code",
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text("QR Code Unique d'identité", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Scannez pour assiduité ou cantine", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Divider()

                // AI Performance Analysis Integration
                Text("Analyse Cognitive & Conseil Pédagogique IA", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                
                if (aiRecommendation != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = aiRecommendation,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                if (aiLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                } else {
                    Button(
                        onClick = { viewModel.generatePerformanceRecommendation(talibe.id) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = "AI", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyser avec Gemini", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Fermer") }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        Text(text = value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

// 3. Pédagogie Screen (Progress and lessons updates)
@Composable
fun PedagogyScreen(viewModel: DaaraViewModel) {
    val talibesList by viewModel.talibes.collectAsStateWithLifecycle()
    val progressesList by viewModel.progresses.collectAsStateWithLifecycle()

    var showLessonDialog by remember { mutableStateOf(false) }
    var selectedTalibeForLesson by remember { mutableStateOf<Talibe?>(null) }

    // Lesson state inputs
    var hizb by remember { mutableStateOf("12.0") }
    var juz by remember { mutableStateOf("6") }
    var surah by remember { mutableStateOf("Al-Baqarah") }
    var quality by remember { mutableStateOf("Excellent") }
    var gradeInput by remember { mutableStateOf("16.0") }
    var recs by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Suivi de la Progression Coranique",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )

        // General Quran memorization summary card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Default.AutoStories,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text("Académie Coranique Mounawirul Sudur", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Enregistrez les leçons quotidiennes et suivez l'évolution des Hizbs.", fontSize = 11.sp)
                }
            }
        }

        // List of students with pedagogy status
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(talibesList.filter { it.status == "Actif" }) { talibe ->
                val progress = progressesList.find { it.talibeId == talibe.id }
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${talibe.firstName} ${talibe.lastName}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Button(
                                onClick = {
                                    selectedTalibeForLesson = talibe
                                    hizb = (progress?.currentHizb ?: 1.0).toString()
                                    juz = (progress?.currentJuz ?: 1).toString()
                                    surah = progress?.lastSurah ?: "Al-Fatihah"
                                    quality = progress?.revisionProgress ?: "Excellent"
                                    gradeInput = (progress?.grade ?: 15.0).toString()
                                    recs = progress?.recommendations ?: ""
                                    showLessonDialog = true
                                },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("Mise à jour", fontSize = 10.sp)
                            }
                        }

                        // Progress details
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hizb atteint", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                Text("${progress?.currentHizb ?: 1.0} / 60", fontWeight = FontWeight.Bold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dernière Sourate", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                Text(progress?.lastSurah ?: "Al-Fatihah", fontWeight = FontWeight.Bold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Révision", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = progress?.revisionProgress ?: "Excellent",
                                    fontWeight = FontWeight.Bold,
                                    color = when (progress?.revisionProgress) {
                                        "Excellent" -> MaterialTheme.colorScheme.primary
                                        "Moyen" -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Daily Lesson Update Dialog
    if (showLessonDialog && selectedTalibeForLesson != null) {
        AlertDialog(
            onDismissRequest = { showLessonDialog = false },
            title = { Text("Mettre à jour la progression", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${selectedTalibeForLesson!!.firstName} ${selectedTalibeForLesson!!.lastName}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    OutlinedTextField(value = hizb, onValueChange = { hizb = it }, label = { Text("Hizb (1.0 à 60.0)") })
                    OutlinedTextField(value = juz, onValueChange = { juz = it }, label = { Text("Juz (1 à 30)") })
                    OutlinedTextField(value = surah, onValueChange = { surah = it }, label = { Text("Dernière Sourate étudiée") })
                    
                    Text("Qualité de récitation/révision", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Excellent", "Moyen", "À revoir").forEach { q ->
                            FilterChip(
                                selected = quality == q,
                                onClick = { quality = q },
                                label = { Text(q) }
                            )
                        }
                    }
                    OutlinedTextField(value = gradeInput, onValueChange = { gradeInput = it }, label = { Text("Note d'évaluation (sur 20)") })
                    OutlinedTextField(value = recs, onValueChange = { recs = it }, label = { Text("Conseils ou Recommandations") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val progressUpdate = PedagogyProgress(
                        talibeId = selectedTalibeForLesson!!.id,
                        currentHizb = hizb.toDoubleOrNull() ?: 1.0,
                        currentJuz = juz.toIntOrNull() ?: 1,
                        lastSurah = surah,
                        revisionProgress = quality,
                        lastLessonDate = "2026-07-10",
                        grade = gradeInput.toDoubleOrNull() ?: 15.0,
                        recommendations = recs
                    )
                    viewModel.insertProgress(progressUpdate)
                    showLessonDialog = false
                    selectedTalibeForLesson = null
                }) {
                    Text("Valider")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLessonDialog = false }) { Text("Annuler") }
            }
        )
    }
}

// 4. Attendance Screen (Présences quotidienne)
@Composable
fun AttendanceScreen(viewModel: DaaraViewModel) {
    val talibesList by viewModel.talibes.collectAsStateWithLifecycle()
    val attendanceList by viewModel.attendance.collectAsStateWithLifecycle()

    val activeTalibes = talibesList.filter { it.status == "Actif" }
    var activeDate by remember { mutableStateOf("10 Juillet 2026") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Cahier d'Émargement des Présences",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = "Date : $activeDate", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
            }
        }

        // Attendance stats card
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Taux Global", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("96.4%", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                }
                Divider(modifier = Modifier.height(30.dp).width(1.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Présents", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${activeTalibes.size - 1}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                }
                Divider(modifier = Modifier.height(30.dp).width(1.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Absents", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("1", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Daily Registry List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(activeTalibes) { talibe ->
                // Simulated status check
                var selectedStatus by remember { mutableStateOf("Présent") }
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${talibe.firstName} ${talibe.lastName}", fontWeight = FontWeight.Bold)
                            Text(talibe.matricule, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        }

                        // 3 State toggle buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StatusButton("Présent", selectedStatus == "Présent", MaterialTheme.colorScheme.primary) {
                                selectedStatus = "Présent"
                                viewModel.recordAttendance(talibe.id, "Présent", false, "")
                            }
                            StatusButton("Absent", selectedStatus == "Absent", MaterialTheme.colorScheme.error) {
                                selectedStatus = "Absent"
                                viewModel.recordAttendance(talibe.id, "Absent", false, "Absence quotidienne")
                            }
                            StatusButton("Retard", selectedStatus == "Retard", MaterialTheme.colorScheme.secondary) {
                                selectedStatus = "Retard"
                                viewModel.recordAttendance(talibe.id, "Retard", false, "")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusButton(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .height(32.dp),
        shape = RoundedCornerShape(6.dp),
        color = if (selected) color else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, if (selected) color else Color.LightGray)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// 5. Finances Screen (Ledger, Ledger Dialogs)
@Composable
fun FinancesScreen(viewModel: DaaraViewModel) {
    val txsList by viewModel.transactions.collectAsStateWithLifecycle()
    val talibesList by viewModel.talibes.collectAsStateWithLifecycle()

    var showAddTxDialog by remember { mutableStateOf(false) }

    var txType by remember { mutableStateOf("Recette") }
    var category by remember { mutableStateOf("Scolarité") }
    var amount by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedTalibeIdForTx by remember { mutableStateOf<Long?>(null) }

    val totalRecettes = txsList.filter { it.type == "Recette" }.sumOf { it.amount }
    val totalDepenses = txsList.filter { it.type == "Dépense" }.sumOf { it.amount }
    val netBalance = totalRecettes - totalDepenses

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Caisse & Trésorerie Daara",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = { showAddTxDialog = true },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Tx")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Transaction", fontSize = 12.sp)
            }
        }

        // Budget overview board
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Répartition financière (FCFA)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Recettes", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("+${String.format(Locale.US, "%,.0f", totalRecettes)} F", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Column {
                        Text("Dépenses", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("-${String.format(Locale.US, "%,.0f", totalDepenses)} F", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                    Column {
                        Text("Solde Net", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${String.format(Locale.US, "%,.0f", netBalance)} F", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        // Ledger of recent transactions
        Text("Livre des Écritures Comptables", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(txsList) { tx ->
                val associatedTalibe = talibesList.find { it.id == tx.talibeId }
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (tx.type == "Recette") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                )
                                Text(tx.category, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Text(
                                text = associatedTalibe?.let { "${it.firstName} ${it.lastName}" } ?: tx.description,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(tx.date, fontSize = 9.sp, color = Color.Gray)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${if (tx.type == "Recette") "+" else "-"}${String.format(Locale.US, "%,.0f", tx.amount)} F",
                                fontWeight = FontWeight.Bold,
                                color = if (tx.type == "Recette") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Text(tx.receiptNumber, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }

    // Add Transaction Dialog
    if (showAddTxDialog) {
        AlertDialog(
            onDismissRequest = { showAddTxDialog = false },
            title = { Text("Nouvelle Écriture Comptable", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Type Selection
                    Text("Type", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Recette", "Dépense").forEach { type ->
                            FilterChip(
                                selected = txType == type,
                                onClick = { txType = type },
                                label = { Text(type) }
                            )
                        }
                    }

                    // Category Selection
                    Text("Catégorie", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val categories = if (txType == "Recette") listOf("Scolarité", "Inscription", "Don", "Autre") else listOf("Salaire", "Nourriture", "Électricité", "Autre")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Montant (FCFA)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description / Libellé") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addTransaction(
                        type = txType,
                        category = category,
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        talibeId = selectedTalibeIdForTx,
                        description = desc
                    )
                    showAddTxDialog = false
                    amount = ""
                    desc = ""
                }) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTxDialog = false }) { Text("Annuler") }
            }
        )
    }
}

// 6. Logistics Screen (Dorms, Inventory)
@Composable
fun LogisticsScreen(viewModel: DaaraViewModel) {
    val dormList by viewModel.dormitories.collectAsStateWithLifecycle()
    val itemList by viewModel.inventoryItems.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf("Dortoirs") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Logistique, Hébergement & Stocks",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Sub Tab selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Dortoirs", "Inventaire").forEach { sub ->
                Button(
                    onClick = { activeSubTab = sub },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubTab == sub) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = if (activeSubTab == sub) Color.White else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(sub)
                }
            }
        }

        if (activeSubTab == "Dortoirs") {
            // Dormitories view
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(dormList) { dorm ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(dorm.buildingName, fontWeight = FontWeight.Bold)
                                Text(dorm.roomNumber, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                            Text("Occupation : ${dorm.occupiedBeds} / ${dorm.capacity} lits", fontSize = 12.sp)
                            
                            // Linear Indicator representing capacity occupancy
                            val progress = dorm.occupiedBeds.toFloat() / dorm.capacity.toFloat()
                            LinearProgressIndicator(
                                progress = progress,
                                modifier = Modifier.fillMaxWidth(),
                                color = if (progress >= 0.9f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        } else {
            // Inventory view
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(itemList) { item ->
                    val outOfStock = item.quantity <= item.alertThreshold
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.itemName, fontWeight = FontWeight.Bold)
                                Text("Catégorie : ${item.category}", fontSize = 10.sp, color = Color.Gray)
                                Text("Dernière mise à jour : ${item.lastUpdate}", fontSize = 9.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${item.quantity} unités",
                                    fontWeight = FontWeight.Bold,
                                    color = if (outOfStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                                if (outOfStock) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Alerte Rupture", color = MaterialTheme.colorScheme.error, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 7. Bibliothèque Screen (Books and checkout)
@Composable
fun LibraryScreen(viewModel: DaaraViewModel) {
    val booksList by viewModel.books.collectAsStateWithLifecycle()

    var showQRDialogForBook by remember { mutableStateOf<Book?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Bibliothèque de l'Académie Coranique",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(booksList) { book ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(book.title, fontWeight = FontWeight.Bold)
                            Text("Auteur : ${book.author}", fontSize = 11.sp, color = Color.Gray)
                            Box(
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(book.category, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Dispo : ${book.availableCount} / ${book.totalCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { showQRDialogForBook = book }) {
                                Icon(Icons.Default.QrCode, contentDescription = "QR Book", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    // Simulated book QR checkout details dialog
    showQRDialogForBook?.let { book ->
        AlertDialog(
            onDismissRequest = { showQRDialogForBook = null },
            title = { Text(book.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = "QR Code",
                        modifier = Modifier.size(150.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("ID Unique : ${book.qrCode}", fontWeight = FontWeight.Bold)
                    Text("Présentez ce QR Code à l'élève pour valider l'emprunt d'ouvrage.", fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            },
            confirmButton = {
                Button(onClick = { showQRDialogForBook = null }) { Text("Fermer") }
            }
        )
    }
}

// 8. AI Assistant Screen (Interactive Chat, summaries and forecasts)
@Composable
fun AiAssistantScreen(viewModel: DaaraViewModel) {
    val chatHistory by viewModel.aiChatHistory
    val isAiLoading = viewModel.isAiLoading

    var userMessageInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // AI Header card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.Psychology,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Column {
                    Text("Assistant Décisionnel Gemini IA", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    Text("Posez des questions sur le budget, la progression des talibés ou des fiches de cours.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                }
            }
        }

        // Chat Bubble window
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                    RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chatHistory) { (msg, isUser) ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isUser) 12.dp else 0.dp,
                            bottomEnd = if (isUser) 0.dp else 12.dp
                        ),
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        Text(
                            text = msg,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 13.sp,
                            color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Pulsing progress bar if loading
            if (isAiLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gemini réfléchit...", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = userMessageInput,
                onValueChange = { userMessageInput = it },
                placeholder = { Text("Posez votre question à l'IA...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_input_field"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            IconButton(
                onClick = {
                    viewModel.askGemini(userMessageInput)
                    userMessageInput = ""
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .testTag("ai_send_button"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", modifier = Modifier.size(18.dp))
            }
        }
    }
}

// 9. Settings Screen (Language switcher, reset database, simulation switcher)
@Composable
fun SettingsScreen(viewModel: DaaraViewModel) {
    val usersList by viewModel.allUsers.collectAsStateWithLifecycle()
    val currentUser = viewModel.currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Paramètres de l'Application",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )

        // Profile details
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Utilisateur Connecté", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Nom complet : ${currentUser?.fullName ?: "Visiteur"}")
                Text("Identifiant : @${currentUser?.username ?: "aucun"}")
                Text("Permissions : ${currentUser?.permissions ?: "Aucune"}")
            }
        }

        // Simulating Roles Switcher (Crucial for proving multi-role logic in AI Studio!)
        Text("Simulation des Rôles (Tests)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(usersList) { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.login(user.username, user.passwordHash)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (user.username == currentUser?.username) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(user.fullName, fontWeight = FontWeight.Bold)
                            Text("Rôle : ${translateRole(user.role)}", fontSize = 11.sp, color = Color.Gray)
                        }
                        if (user.username == currentUser?.username) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
