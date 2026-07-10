package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class DaaraRepository(private val daaraDao: DaaraDao) {

    // Flows
    val allTalibes: Flow<List<Talibe>> = daaraDao.getAllTalibes()
    val activeTalibes: Flow<List<Talibe>> = daaraDao.getTalibesByStatus("Actif")
    val archivedTalibes: Flow<List<Talibe>> = daaraDao.getTalibesByStatus("Archivé")
    
    val allProgress: Flow<List<PedagogyProgress>> = daaraDao.getAllProgress()
    val allAttendance: Flow<List<Attendance>> = daaraDao.getAllAttendance()
    val allDiscipline: Flow<List<Discipline>> = daaraDao.getAllDiscipline()
    val allTransactions: Flow<List<FinanceTransaction>> = daaraDao.getAllTransactions()
    val allDormitories: Flow<List<Dormitory>> = daaraDao.getAllDormitories()
    val allBooks: Flow<List<Book>> = daaraDao.getAllBooks()
    val allInventoryItems: Flow<List<InventoryItem>> = daaraDao.getAllInventoryItems()
    val allUsers: Flow<List<AppUser>> = daaraDao.getAllUsers()

    // Suspend CRUD operations
    suspend fun getTalibeById(id: Long): Talibe? = daaraDao.getTalibeById(id)
    
    suspend fun insertTalibe(talibe: Talibe): Long = daaraDao.insertTalibe(talibe)
    suspend fun updateTalibe(talibe: Talibe) = daaraDao.updateTalibe(talibe)
    suspend fun deleteTalibe(talibe: Talibe) = daaraDao.deleteTalibe(talibe)

    fun getProgressForTalibeFlow(talibeId: Long): Flow<PedagogyProgress?> = daaraDao.getProgressForTalibeFlow(talibeId)
    suspend fun getProgressForTalibe(talibeId: Long): PedagogyProgress? = daaraDao.getProgressForTalibe(talibeId)
    suspend fun insertProgress(progress: PedagogyProgress) = daaraDao.insertProgress(progress)

    fun getAttendanceForTalibe(talibeId: Long): Flow<List<Attendance>> = daaraDao.getAttendanceForTalibe(talibeId)
    suspend fun insertAttendance(attendance: Attendance) = daaraDao.insertAttendance(attendance)

    fun getDisciplineForTalibe(talibeId: Long): Flow<List<Discipline>> = daaraDao.getDisciplineForTalibe(talibeId)
    suspend fun insertDiscipline(discipline: Discipline) = daaraDao.insertDiscipline(discipline)

    fun getHealthForTalibeFlow(talibeId: Long): Flow<HealthRecord?> = daaraDao.getHealthForTalibeFlow(talibeId)
    suspend fun getHealthForTalibe(talibeId: Long): HealthRecord? = daaraDao.getHealthForTalibe(talibeId)
    suspend fun insertHealth(health: HealthRecord) = daaraDao.insertHealth(health)

    suspend fun insertTransaction(transaction: FinanceTransaction) = daaraDao.insertTransaction(transaction)
    suspend fun deleteTransaction(transaction: FinanceTransaction) = daaraDao.deleteTransaction(transaction)

    suspend fun insertDormitory(dormitory: Dormitory) = daaraDao.insertDormitory(dormitory)
    suspend fun updateDormitoryOccupancy(id: Long, occupied: Int) = daaraDao.updateDormitoryOccupancy(id, occupied)

    suspend fun insertBook(book: Book) = daaraDao.insertBook(book)
    suspend fun insertInventoryItem(item: InventoryItem) = daaraDao.insertInventoryItem(item)

    suspend fun getUser(username: String): AppUser? = daaraDao.getUser(username)
    suspend fun insertUser(user: AppUser) = daaraDao.insertUser(user)

    // Pre-seed Database
    suspend fun preSeedDatabaseIfEmpty() {
        val currentUsers = daaraDao.getAllUsers().firstOrNull()
        if (currentUsers.isNullOrEmpty()) {
            // 1. Seed Users
            val users = listOf(
                AppUser("admin", "admin123", "Directeur Seck", "Admin", "ALL"),
                AppUser("enseignant", "enseignant123", "Oustaz Ousmane", "Enseignant", "PEDAGOGY,ATTENDANCE"),
                AppUser("comptable", "comptable123", "Cheikh Diop", "Comptable", "FINANCE"),
                AppUser("surveillant", "surveillant123", "Moussa Sow", "Surveillant", "ATTENDANCE,DISCIPLINE,DORM")
            )
            for (u in users) {
                daaraDao.insertUser(u)
            }

            // 2. Seed Dormitories
            val dorms = listOf(
                Dormitory(1, "Bloc Al-Mounawir", "Chambre 101", 12, 4),
                Dormitory(2, "Bloc Al-Mounawir", "Chambre 102", 12, 2),
                Dormitory(3, "Bloc As-Sudur", "Chambre 201", 10, 0)
            )
            for (d in dorms) {
                daaraDao.insertDormitory(d)
            }

            // 3. Seed Talibés
            val talibes = listOf(
                Talibe(
                    id = 1,
                    matricule = "DMS-2026-001",
                    firstName = "Amadou",
                    lastName = "Diallo",
                    gender = "M",
                    birthDate = "2014-04-12",
                    birthPlace = "Louga",
                    age = 12,
                    address = "Quartier Santhiaba, Louga",
                    phone = "+221 77 123 45 67",
                    parentName = "Samba Diallo",
                    parentPhone = "+221 77 555 44 33",
                    emergencyContactName = "Oncle Ibrahima Diallo",
                    emergencyContactPhone = "+221 76 999 88 77",
                    enrollmentDate = "2026-01-05",
                    regime = "Interne",
                    dormitoryId = 1L,
                    comments = "Très appliqué, excellente mémoire.",
                    photoUrl = "avatar_boy1",
                    status = "Actif",
                    documents = "Extrait de naissance, Photo d'identité, Autorisation parentale"
                ),
                Talibe(
                    id = 2,
                    matricule = "DMS-2026-002",
                    firstName = "Moustapha",
                    lastName = "Ndiaye",
                    gender = "M",
                    birthDate = "2015-08-20",
                    birthPlace = "Touba",
                    age = 10,
                    address = "Mbacké, Touba",
                    phone = "+221 78 456 12 34",
                    parentName = "Serigne Ndiaye",
                    parentPhone = "+221 77 666 55 44",
                    emergencyContactName = "Grand-père Modou Ndiaye",
                    emergencyContactPhone = "+221 70 888 77 66",
                    enrollmentDate = "2026-01-10",
                    regime = "Interne",
                    dormitoryId = 1L,
                    comments = "Travaille bien les révisions.",
                    photoUrl = "avatar_boy2",
                    status = "Actif",
                    documents = "Extrait de naissance, Certificat médical"
                ),
                Talibe(
                    id = 3,
                    matricule = "DMS-2026-003",
                    firstName = "Khadidiatou",
                    lastName = "Sow",
                    gender = "F",
                    birthDate = "2016-11-03",
                    birthPlace = "Saint-Louis",
                    address = "Quartier Balacoss, Saint-Louis",
                    age = 9,
                    phone = "+221 76 789 45 12",
                    parentName = "Ousmane Sow",
                    parentPhone = "+221 77 111 22 33",
                    emergencyContactName = "Mère Mariama Sow",
                    emergencyContactPhone = "+221 77 444 33 22",
                    enrollmentDate = "2026-02-01",
                    regime = "Externe",
                    dormitoryId = null,
                    comments = "Besoin de soutien sur les nouvelles sourates (Tajwid).",
                    photoUrl = "avatar_girl1",
                    status = "Actif",
                    documents = "Extrait de naissance, Photo d'identité"
                ),
                Talibe(
                    id = 4,
                    matricule = "DMS-2026-004",
                    firstName = "Ibrahima",
                    lastName = "Fall",
                    gender = "M",
                    birthDate = "2013-02-15",
                    birthPlace = "Thiès",
                    age = 13,
                    address = "Quartier Keur Mame Elhadji, Thiès",
                    phone = "+221 77 234 56 78",
                    parentName = "Modou Fall",
                    parentPhone = "+221 77 999 00 11",
                    emergencyContactName = "Tante Aminata Fall",
                    emergencyContactPhone = "+221 78 333 44 55",
                    enrollmentDate = "2026-01-05",
                    regime = "Interne",
                    dormitoryId = 2L,
                    comments = "Élève calme et concentré. Très performant.",
                    photoUrl = "avatar_boy3",
                    status = "Actif",
                    documents = "Extrait de naissance, Autorisation parentale"
                ),
                Talibe(
                    id = 5,
                    matricule = "DMS-2026-005",
                    firstName = "Fatoumata",
                    lastName = "Bâ",
                    gender = "F",
                    birthDate = "2015-05-30",
                    birthPlace = "Dakar",
                    age = 11,
                    address = "Parcelles Assainies, Dakar",
                    phone = "+221 77 345 67 89",
                    parentName = "Aly Bâ",
                    parentPhone = "+221 77 888 99 00",
                    emergencyContactName = "Mère Coumba Bâ",
                    emergencyContactPhone = "+221 70 123 45 67",
                    enrollmentDate = "2026-03-01",
                    regime = "Semi-Interne",
                    dormitoryId = null,
                    comments = "Excellente progression en mémorisation.",
                    photoUrl = "avatar_girl2",
                    status = "Actif",
                    documents = "Extrait de naissance"
                ),
                Talibe(
                    id = 6,
                    matricule = "DMS-2025-012",
                    firstName = "Moussa",
                    lastName = "Gaye",
                    gender = "M",
                    birthDate = "2012-07-25",
                    birthPlace = "Kaolack",
                    age = 13,
                    address = "Quartier Médina Baye, Kaolack",
                    phone = "+221 77 987 65 43",
                    parentName = "Alassane Gaye",
                    parentPhone = "+221 76 123 00 99",
                    emergencyContactName = "Oncle Malick Gaye",
                    emergencyContactPhone = "+221 78 111 22 22",
                    enrollmentDate = "2025-09-10",
                    regime = "Interne",
                    dormitoryId = 2L,
                    comments = "A terminé la mémorisation de 10 Hizbs.",
                    photoUrl = "avatar_boy4",
                    status = "Archivé",
                    documents = "Extrait, Certificat, Photo"
                )
            )
            for (t in talibes) {
                daaraDao.insertTalibe(t)
            }

            // 4. Seed Pedagogy Progress
            val progresses = listOf(
                PedagogyProgress(1, 1, 45.5, 23, "Al-Kahf", "Excellent", "2026-07-09", 18.5, "Mémorise avec une grande facilité. Très attentif aux détails du Tajwid."),
                PedagogyProgress(2, 2, 12.0, 6, "Al-Baqarah", "Moyen", "2026-07-08", 14.0, "Doit redoubler d'efforts sur la mémorisation du vocabulaire."),
                PedagogyProgress(3, 3, 5.0, 3, "An-Naba", "À revoir", "2026-07-09", 11.5, "Difficultés de concentration. Recommander des séances de révision en groupe."),
                PedagogyProgress(4, 4, 30.2, 15, "Yasin", "Excellent", "2026-07-09", 19.0, "Très brillant. Prêt pour l'examen du niveau intermédiaire."),
                PedagogyProgress(5, 5, 8.5, 4, "Al-Mulk", "Excellent", "2026-07-08", 17.0, "Excellente récitation. Très assidue."),
                PedagogyProgress(6, 6, 10.0, 5, "Maryam", "Moyen", "2025-12-15", 13.5, "A quitté pour le Daara de Kaolack.")
            )
            for (p in progresses) {
                daaraDao.insertProgress(p)
            }

            // 5. Seed Attendance
            val dates = listOf("2026-07-07", "2026-07-08", "2026-07-09", "2026-07-10")
            for (date in dates) {
                daaraDao.insertAttendance(Attendance(0, 1, date, "Présent", false, ""))
                daaraDao.insertAttendance(Attendance(0, 2, date, "Présent", false, ""))
                daaraDao.insertAttendance(Attendance(0, 3, date, if (date == "2026-07-09") "Absent" else "Présent", date == "2026-07-09", "Maladie signalée par le tuteur"))
                daaraDao.insertAttendance(Attendance(0, 4, date, if (date == "2026-07-08") "Retard" else "Présent", false, ""))
                daaraDao.insertAttendance(Attendance(0, 5, date, "Présent", false, ""))
            }

            // 6. Seed Discipline
            daaraDao.insertDiscipline(Discipline(0, 1, "2026-06-15", "Récompense", "Prix de la meilleure récitation du Hizb 45", "Oustaz Ousmane"))
            daaraDao.insertDiscipline(Discipline(0, 4, "2026-07-01", "Récompense", "Félicitations pour le comportement exemplaire au dortoir", "Surveillant Moussa Sow"))
            daaraDao.insertDiscipline(Discipline(0, 2, "2026-07-05", "Avertissement", "Retard répété aux prières du matin", "Surveillant Moussa Sow"))

            // 7. Seed Health Records
            daaraDao.insertHealth(HealthRecord(1, "O+", "Aucune", "Aucun traitement en cours", "BCG, DTCP, ROR", "Consultation générale OK - Juin 2026"))
            daaraDao.insertHealth(HealthRecord(2, "A+", "Allergie aux arachides", "Ventoline en cas de crise d'asthme", "BCG, DTCP", "Suivi asthme par Dr. Fall"))
            daaraDao.insertHealth(HealthRecord(3, "B+", "Poussière", "Aucun", "BCG, ROR", "Aptitude générale OK"))
            daaraDao.insertHealth(HealthRecord(4, "O-", "Aucune", "Aucun", "BCG, DTCP, Hépatite B", "Consultation de routine OK"))
            daaraDao.insertHealth(HealthRecord(5, "AB+", "Pénicilline", "Aucun", "Toutes vaccinations à jour", "Suivi pédiatrique OK"))

            // 8. Seed Finance Transactions
            val txs = listOf(
                FinanceTransaction(0, null, "2026-07-01", "Recette", "Don", 250000.0, "Payé", "REC-2026-101", "Don généreux de l'association El-Ihsan"),
                FinanceTransaction(0, 1, "2026-07-01", "Recette", "Scolarité", 15000.0, "Payé", "REC-2026-102", "Paiement Mensualité Juillet - Amadou Diallo"),
                FinanceTransaction(0, 2, "2026-07-01", "Recette", "Scolarité", 15000.0, "Payé", "REC-2026-103", "Paiement Mensualité Juillet - Moustapha Ndiaye"),
                FinanceTransaction(0, 4, "2026-07-02", "Recette", "Inscription", 30000.0, "Payé", "REC-2026-104", "Frais d'inscription et pack uniforme - Ibrahima Fall"),
                FinanceTransaction(0, 3, "2026-07-02", "Recette", "Scolarité", 10000.0, "Payé", "REC-2026-105", "Paiement Mensualité Juillet (Externe) - Khadidiatou Sow"),
                FinanceTransaction(0, null, "2026-07-05", "Dépense", "Nourriture", 120000.0, "Payé", "DEP-2026-050", "Achat sac de riz, huile et légumes (Restauration)"),
                FinanceTransaction(0, null, "2026-07-05", "Dépense", "Électricité", 45000.0, "Payé", "DEP-2026-051", "Facture SENELEC électricité"),
                FinanceTransaction(0, null, "2026-07-05", "Dépense", "Salaire", 100000.0, "Payé", "DEP-2026-052", "Salaire mensuel Oustaz Ousmane (Enseignant)"),
                FinanceTransaction(0, null, "2026-07-05", "Dépense", "Salaire", 80000.0, "Payé", "DEP-2026-053", "Salaire mensuel Cheikh Diop (Comptable)"),
                FinanceTransaction(0, 5, "2026-07-06", "Recette", "Scolarité", 12000.0, "Partiel", "REC-2026-106", "Acompte Mensualité Juillet - Fatoumata Bâ"),
                FinanceTransaction(0, null, "2026-07-08", "Dépense", "Autre", 25000.0, "Payé", "DEP-2026-054", "Achat de médicaments de premiers soins (Infirmerie)")
            )
            for (t in txs) {
                daaraDao.insertTransaction(t)
            }

            // 9. Seed Library Books
            val books = listOf(
                Book(0, "Le Noble Coran (Rewayat Warsh)", "Coran", "Edition Madinah", 50, 50, "QR-BOOK-001"),
                Book(0, "Riyad as-Salihin (Le Jardin des Vertueux)", "Hadith", "L'Imam an-Nawawi", 15, 15, "QR-BOOK-002"),
                Book(0, "Al-Khulasa fi Fiqh Al-Maliki", "Fiqh", "Cheikh Al-Sanhaji", 10, 10, "QR-BOOK-003"),
                Book(0, "Al-Ajurrumiyya en Grammaire Arabe", "Arabe", "Ibn Adjurrum", 20, 20, "QR-BOOK-004"),
                Book(0, "La Citadelle du Musulman", "Autre", "Al-Qahtani", 40, 40, "QR-BOOK-005")
            )
            for (b in books) {
                daaraDao.insertBook(b)
            }

            // 10. Seed Inventory Items
            val items = listOf(
                InventoryItem(0, "Tablette en bois (Loah)", "Matériel pédagogique", 60, 10, "2026-07-09"),
                InventoryItem(0, "Matelas une place", "Mobilier", 35, 5, "2026-07-09"),
                InventoryItem(0, "Uniforme complet bleu", "Uniforme", 45, 15, "2026-07-09"),
                InventoryItem(0, "Sac de riz 50kg (Parfumé)", "Alimentation", 8, 3, "2026-07-10"),
                InventoryItem(0, "Bidon d'huile de cuisson 20L", "Alimentation", 4, 2, "2026-07-10"),
                InventoryItem(0, "Ardoises blanches et feutres", "Matériel pédagogique", 25, 8, "2026-07-09")
            )
            for (i in items) {
                daaraDao.insertInventoryItem(i)
            }
        }
    }
}
