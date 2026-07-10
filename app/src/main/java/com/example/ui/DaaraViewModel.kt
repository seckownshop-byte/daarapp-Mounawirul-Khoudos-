package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DaaraViewModel(private val repository: DaaraRepository) : ViewModel() {

    // Tab enum representing the active screen
    enum class Tab {
        DASHBOARD,
        TALIBES,
        PEDAGOGIE,
        PRESENCES,
        FINANCES,
        LOGISTIQUE, // Dorms, Restoration, Inventory
        BIBLIOTHEQUE,
        AI_ASSISTANT,
        PARAMETRES
    }

    // Role-based state
    var currentUser by mutableStateOf<AppUser?>(null)
        private set
    var loginError by mutableStateOf<String?>(null)

    // Navigation and Filtering State
    var currentTab by mutableStateOf(Tab.DASHBOARD)
    var searchQuery by mutableStateOf("")
    var selectedTalibeId by mutableStateOf<Long?>(null)
    var isEditingTalibe by mutableStateOf(false)
    var isAddingTalibe by mutableStateOf(false)

    // Sync state
    var isSyncing by mutableStateOf(false)
    var syncMessage by mutableStateOf<String?>(null)

    // Flows from Repository
    val talibes: StateFlow<List<Talibe>> = repository.allTalibes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTalibes: StateFlow<List<Talibe>> = repository.activeTalibes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progresses: StateFlow<List<PedagogyProgress>> = repository.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<Attendance>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val discipline: StateFlow<List<Discipline>> = repository.allDiscipline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<FinanceTransaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dormitories: StateFlow<List<Dormitory>> = repository.allDormitories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val books: StateFlow<List<Book>> = repository.allBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventoryItems: StateFlow<List<InventoryItem>> = repository.allInventoryItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<AppUser>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI Assistant States ---
    var aiChatHistory = mutableStateOf<List<Pair<String, Boolean>>>(
        listOf(
            "Salam Alaykoum ! Je suis l'assistant IA du Daara Mounawirul Sudur. Je peux vous aider à analyser la progression des talibés, générer des prévisions financières ou des recommandations pédagogiques." to false
        )
    )
    var isAiLoading by mutableStateOf(false)
    var aiAnalysisText by mutableStateOf<String?>(null)

    // Language state
    var currentLanguage by mutableStateOf("fr") // fr, ar, wo, en

    init {
        // Pre-seed and auto-login
        viewModelScope.launch {
            repository.preSeedDatabaseIfEmpty()
            // Auto-login as administrator for rapid prototyping
            currentUser = repository.getUser("admin")
        }
    }

    // --- Authentication ---
    fun login(username: String, passwordCheck: String) {
        viewModelScope.launch {
            val user = repository.getUser(username)
            if (user != null && user.passwordHash == passwordCheck) {
                currentUser = user
                loginError = null
            } else {
                loginError = "Identifiants incorrects."
            }
        }
    }

    fun logout() {
        currentUser = null
    }

    fun changeLanguage(lang: String) {
        currentLanguage = lang
    }

    // --- Database Operations ---

    fun saveTalibe(
        talibe: Talibe,
        progress: PedagogyProgress?,
        health: HealthRecord?
    ) {
        viewModelScope.launch {
            val talibeId = repository.insertTalibe(talibe)
            
            if (progress != null) {
                repository.insertProgress(progress.copy(talibeId = talibeId))
            } else {
                // Insert empty progress if new
                repository.insertProgress(
                    PedagogyProgress(
                        talibeId = talibeId,
                        currentHizb = 1.0,
                        currentJuz = 1,
                        lastSurah = "Al-Fatihah",
                        revisionProgress = "Excellent",
                        lastLessonDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                        grade = 15.0,
                        recommendations = "Nouveau talibé"
                    )
                )
            }

            if (health != null) {
                repository.insertHealth(health.copy(talibeId = talibeId))
            } else {
                repository.insertHealth(
                    HealthRecord(
                        talibeId = talibeId,
                        bloodGroup = "O+",
                        allergies = "Aucune",
                        treatments = "Aucun",
                        vaccinations = "Toutes",
                        consultations = "Aptitude générale OK"
                    )
                )
            }
            
            // Reload list / clean states
            isAddingTalibe = false
            isEditingTalibe = false
            selectedTalibeId = null
        }
    }

    fun deleteTalibe(talibe: Talibe) {
        viewModelScope.launch {
            repository.deleteTalibe(talibe)
            selectedTalibeId = null
        }
    }

    fun insertProgress(progress: PedagogyProgress) {
        viewModelScope.launch {
            repository.insertProgress(progress)
        }
    }

    fun recordAttendance(talibeId: Long, status: String, justified: Boolean, justification: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.insertAttendance(
                Attendance(
                    talibeId = talibeId,
                    date = date,
                    status = status,
                    justified = justified,
                    justification = justification
                )
            )
        }
    }

    fun addDisciplineRecord(talibeId: Long, type: String, description: String, authority: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.insertDiscipline(
                Discipline(
                    talibeId = talibeId,
                    date = date,
                    type = type,
                    description = description,
                    authority = authority
                )
            )
        }
    }

    fun addTransaction(type: String, category: String, amount: Double, talibeId: Long?, description: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val receiptNum = "REC-${System.currentTimeMillis().toString().takeLast(6)}"
            repository.insertTransaction(
                FinanceTransaction(
                    talibeId = talibeId,
                    date = date,
                    type = type,
                    category = category,
                    amount = amount,
                    paymentStatus = "Payé",
                    receiptNumber = receiptNum,
                    description = description
                )
            )
        }
    }

    fun addDormitory(buildingName: String, roomNumber: String, capacity: Int) {
        viewModelScope.launch {
            repository.insertDormitory(
                Dormitory(
                    buildingName = buildingName,
                    roomNumber = roomNumber,
                    capacity = capacity,
                    occupiedBeds = 0
                )
            )
        }
    }

    fun addBook(title: String, author: String, category: String, total: Int) {
        viewModelScope.launch {
            val qrCode = "QR-BOOK-${System.currentTimeMillis().toString().takeLast(4)}"
            repository.insertBook(
                Book(
                    title = title,
                    author = author,
                    category = category,
                    availableCount = total,
                    totalCount = total,
                    qrCode = qrCode
                )
            )
        }
    }

    fun addInventoryItem(itemName: String, category: String, quantity: Int, alertThreshold: Int) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.insertInventoryItem(
                InventoryItem(
                    itemName = itemName,
                    category = category,
                    quantity = quantity,
                    alertThreshold = alertThreshold,
                    lastUpdate = date
                )
            )
        }
    }

    // --- Gemini AI Assistant Actions ---

    fun askGemini(message: String) {
        val userPrompt = message.trim()
        if (userPrompt.isEmpty()) return

        // Add to chat history
        aiChatHistory.value = aiChatHistory.value + (userPrompt to true)
        isAiLoading = true

        viewModelScope.launch {
            val context = buildAiContextString()
            val systemInstruction = """
                Tu es l'assistant d'administration IA expert du 'Daara Mounawirul Sudur'. 
                Tu réponds en français, wolof, arabe ou anglais selon la langue choisie.
                Donne des conseils professionnels, bienveillants et pragmatiques pour la mémorisation du Coran,
                la discipline, l'équilibre budgétaire et la logistique.
                Voici les données actuelles réelles du Daara pour t'aider à formuler des réponses précises :
                $context
            """.trimIndent()

            val reply = GeminiClient.generateResponse(userPrompt, systemInstruction)
            aiChatHistory.value = aiChatHistory.value + (reply to false)
            isAiLoading = false
        }
    }

    fun generatePerformanceRecommendation(talibeId: Long) {
        isAiLoading = true
        aiAnalysisText = null
        viewModelScope.launch {
            val talibe = repository.getTalibeById(talibeId)
            val progress = repository.getProgressForTalibe(talibeId)
            
            if (talibe == null) {
                aiAnalysisText = "Erreur : Talibé non trouvé."
                isAiLoading = false
                return@launch
            }

            val prompt = """
                Génère une analyse de performance détaillée et des recommandations pédagogiques personnalisées en français pour le talibé suivant :
                Nom : ${talibe.firstName} ${talibe.lastName}
                Matricule : ${talibe.matricule}
                Régime : ${talibe.regime}
                Hizb actuel : ${progress?.currentHizb ?: 1.0}
                Juz actuel : ${progress?.currentJuz ?: 1}
                Dernière Sourate étudiée : ${progress?.lastSurah ?: "Al-Fatihah"}
                Qualité des révisions : ${progress?.revisionProgress ?: "Inconnue"}
                Moyenne actuelle : ${progress?.grade ?: 10.0}/20
                Commentaires précédents : ${talibe.comments}
                
                Donne :
                1. Une analyse globale des performances actuelles (est-il en retard ou avance ?).
                2. Une détection des difficultés potentielles (concentration, Tajwid, rythme).
                3. Un plan d'action de mémorisation précis pour les 4 prochaines semaines.
                4. Des recommandations de révision (Wolof/Répétitions/Écoute).
            """.trimIndent()

            val reply = GeminiClient.generateResponse(prompt)
            aiAnalysisText = reply
            isAiLoading = false
        }
    }

    fun generateLogisticsAndFinanceForecast() {
        isAiLoading = true
        aiAnalysisText = null
        viewModelScope.launch {
            val allTx = transactions.value
            val allT = talibes.value
            val allI = inventoryItems.value
            val allD = dormitories.value

            val totalRecettes = allTx.filter { it.type == "Recette" }.sumOf { it.amount }
            val totalDepenses = allTx.filter { it.type == "Dépense" }.sumOf { it.amount }
            val balance = totalRecettes - totalDepenses

            val prompt = """
                Analyse la situation financière et logistique globale du Daara Mounawirul Sudur et fournis des prévisions et recommandations détaillées sous forme de rapport professionnel :
                
                Données financières :
                - Total recettes perçues : $totalRecettes FCFA
                - Total dépenses payées : $totalDepenses FCFA
                - Solde de caisse actuel : $balance FCFA
                - Nombre de transactions de scolarité : ${allTx.filter { it.category == "Scolarité" }.size}
                
                Données logistiques :
                - Nombre total de talibés : ${allT.size}
                - Répartition par régime : Interne (${allT.count { it.regime == "Interne" }}), Semi-Interne (${allT.count { it.regime == "Semi-Interne" }}), Externe (${allT.count { it.regime == "Externe" }})
                - Occupation des dortoirs : Capacité totale ${allD.sumOf { it.capacity }}, Lits occupés ${allD.sumOf { it.occupiedBeds }}
                - Inventaire bas en stock (Alertes) : ${allI.filter { it.quantity <= it.alertThreshold }.map { it.itemName }}
                
                Veuillez générer un rapport prévisionnel complet contenant :
                1. Une évaluation de la viabilité financière actuelle (gestion de la caisse, dépendance aux dons).
                2. Des prévisions d'approvisionnement logistique (alimentation, lits, matériel).
                3. Des recommandations concrètes d'optimisation (recherche de parrainages, réduction de dépenses énergétiques).
                4. Une projection du budget pour le mois prochain.
            """.trimIndent()

            val reply = GeminiClient.generateResponse(prompt)
            aiAnalysisText = reply
            isAiLoading = false
        }
    }

    // --- Synchronisation Simulator ---
    fun triggerSync() {
        isSyncing = true
        syncMessage = "Connexion aux serveurs Firestore en cours..."
        viewModelScope.launch {
            kotlinx.coroutines.delay(1500)
            syncMessage = "Stockage local consolidé. Analyse de 14 écritures en attente..."
            kotlinx.coroutines.delay(1200)
            syncMessage = "Synchronisation bidirectionnelle réussie avec Cloud Firestore !"
            kotlinx.coroutines.delay(1000)
            isSyncing = false
            syncMessage = null
        }
    }

    private fun buildAiContextString(): String {
        val talibesCount = talibes.value.size
        val interCount = talibes.value.count { it.regime == "Interne" }
        val extCount = talibes.value.count { it.regime == "Externe" }
        val avgGrade = progresses.value.map { it.grade }.average().let { if (it.isNaN()) 14.5 else it }
        val booksCount = books.value.sumOf { it.totalCount }
        
        return """
            - Nombre de talibés : $talibesCount ($interCount internes, $extCount externes)
            - Moyenne générale des notes pédagogiques : ${String.format(Locale.US, "%.2f", avgGrade)}/20
            - Nombre de dortoirs : ${dormitories.value.size} bâtiments
            - Nombre de livres disponibles en bibliothèque : $booksCount
        """.trimIndent()
    }
}

class DaaraViewModelFactory(private val repository: DaaraRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DaaraViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DaaraViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
