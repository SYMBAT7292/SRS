package com.example.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.KaizenFirestoreRepository
import com.example.data.local.BrandingAndDemoStore
import com.example.data.local.DemoKaizenRepository
import com.example.data.model.AppNotification
import com.example.data.model.KaizenTicket
import com.example.data.model.KaznuSeedData
import com.example.data.model.KpiSummary
import com.example.data.model.StaffKpiStat
import com.example.data.model.StaffMember
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.data.model.TicketType
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

sealed interface DataSyncUiState {
    data object Ready : DataSyncUiState
    data object Loading : DataSyncUiState
    data class Error(val message: String) : DataSyncUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class KaizenHubViewModel(
    private val firestoreRepo: KaizenFirestoreRepository,
    private val demoRepo: DemoKaizenRepository,
    private val brandingStore: BrandingAndDemoStore,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _session = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = _session.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _cloudSyncError = MutableStateFlow<String?>(null)
    val cloudSyncError: StateFlow<String?> = _cloudSyncError.asStateFlow()

    val customLogoPath: StateFlow<String?> = brandingStore.customLogoPathFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val tickets: StateFlow<List<KaizenTicket>> = _session
        .flatMapLatest { currentSession ->
            if (currentSession == null) {
                flowOf(emptyList())
            } else if (currentSession.isCloudAuthenticated) {
                firestoreRepo.observeTicketsForRole(currentSession.uid, currentSession.role)
                    .map { list ->
                        _cloudSyncError.value = null
                        list
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w("KaizenVM", "Cloud observe error, showing local fallback info", rootError)
                        _cloudSyncError.value = "Облачная синхронизация ограничена правами доступа или сетью: ${rootError.localizedMessage ?: "ошибка"}"
                        emit(emptyList())
                    }
            } else {
                demoRepo.tickets
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<AppNotification>> = _session
        .flatMapLatest { currentSession ->
            if (currentSession == null) {
                flowOf(emptyList())
            } else if (currentSession.isCloudAuthenticated) {
                firestoreRepo.observeNotifications(currentSession.uid)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(emptyList())
                    }
            } else {
                demoRepo.notifications
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val kpiSummary: StateFlow<KpiSummary> = tickets
        .map { list -> computeKpi(list) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            computeKpi(emptyList())
        )

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun showMessage(msg: String) {
        _bannerMessage.value = msg
    }

    fun onCloudUserAuthenticated(firebaseUser: FirebaseUser, preferredRole: UserRole = UserRole.USER) {
        val displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
            ?: firebaseUser.email?.substringBefore("@")
            ?: "Пользователь КазНУ"
        val initialSession = UserSession(
            uid = firebaseUser.uid,
            fullName = displayName,
            email = firebaseUser.email ?: "",
            department = "КазНУ им. аль-Фараби (Cloud)",
            role = preferredRole,
            staffMemberId = "ahmetov",
            isCloudAuthenticated = true
        )
        _session.value = initialSession
        viewModelScope.launch {
            firestoreRepo.getOrCreateProfile(
                uid = firebaseUser.uid,
                defaultName = displayName,
                defaultDepartment = "КазНУ им. аль-Фараби"
            ).onSuccess { profile ->
                _session.update { current ->
                    current?.copy(
                        fullName = profile.fullName.ifBlank { displayName },
                        department = profile.department.ifBlank { "КазНУ им. аль-Фараби" },
                        role = if (preferredRole != UserRole.USER) preferredRole else UserRole.fromRaw(profile.selectedViewRole),
                        staffMemberId = profile.staffMemberId.ifBlank { "ahmetov" }
                    )
                }
            }
        }
    }

    fun loginDemoWithRole(role: UserRole, staffMemberId: String = "ahmetov") {
        val account = when (role) {
            UserRole.USER -> KaznuSeedData.demoAccounts.first { it.role == UserRole.USER }
            UserRole.ADMIN -> KaznuSeedData.demoAccounts.first { it.role == UserRole.ADMIN }
            UserRole.STAFF -> KaznuSeedData.demoAccounts.firstOrNull {
                it.role == UserRole.STAFF && it.staffMemberId == staffMemberId
            } ?: KaznuSeedData.demoAccounts.first { it.role == UserRole.STAFF }
        }
        val uid = when (role) {
            UserRole.USER -> "demo_student_uid"
            UserRole.ADMIN -> "demo_admin_uid"
            UserRole.STAFF -> "demo_staff_${account.staffMemberId}"
        }
        _session.value = UserSession(
            uid = uid,
            fullName = account.fullName,
            email = account.email,
            department = account.department,
            role = account.role,
            staffMemberId = account.staffMemberId,
            isCloudAuthenticated = false
        )
        _cloudSyncError.value = null
    }

    fun loginDemoCredentials(email: String, password: String): Boolean {
        val found = demoRepo.loginWithCredentials(email, password)
        if (found == null) {
            _bannerMessage.value = "Неверный логин/email или пароль. Для быстрого входа используйте демо-кнопки ниже."
            return false
        }
        val uid = when (found.role) {
            UserRole.USER -> "demo_student_uid"
            UserRole.ADMIN -> "demo_admin_uid"
            UserRole.STAFF -> "demo_staff_${found.staffMemberId.ifBlank { "ahmetov" }}"
        }
        _session.value = UserSession(
            uid = uid,
            fullName = found.fullName,
            email = found.email,
            department = found.department,
            role = found.role,
            staffMemberId = found.staffMemberId.ifBlank { "ahmetov" },
            isCloudAuthenticated = false
        )
        _cloudSyncError.value = null
        return true
    }

    fun registerDemoAccount(
        fullName: String,
        department: String,
        email: String,
        password: String,
        role: UserRole
    ): Boolean {
        if (fullName.trim().length < 2) {
            _bannerMessage.value = "Введите ФИО (минимум 2 символа)"
            return false
        }
        if (email.trim().length < 3 || !email.contains("@")) {
            _bannerMessage.value = "Введите корректный email (например, user@kaznu.kz)"
            return false
        }
        if (password.length < 4) {
            _bannerMessage.value = "Пароль должен содержать минимум 4 символа"
            return false
        }
        val result = demoRepo.registerDemoAccount(fullName, department, email, password, role)
        return result.fold(
            onSuccess = { acc ->
                _session.value = UserSession(
                    uid = if (role == UserRole.USER) "demo_student_uid" else "demo_${acc.email.hashCode()}",
                    fullName = acc.fullName,
                    email = acc.email,
                    department = acc.department,
                    role = acc.role,
                    staffMemberId = acc.staffMemberId,
                    isCloudAuthenticated = false
                )
                _bannerMessage.value = "Аккаунт создан: ${acc.fullName} (${acc.role.shortLabel})"
                true
            },
            onFailure = { err ->
                _bannerMessage.value = err.message ?: "Ошибка регистрации"
                false
            }
        )
    }

    fun switchCloudRolePreview(role: UserRole, staffMemberId: String = "ahmetov") {
        val current = _session.value ?: return
        _session.value = current.copy(role = role, staffMemberId = staffMemberId)
        if (current.isCloudAuthenticated) {
            viewModelScope.launch {
                firestoreRepo.updateProfileRole(current.uid, role, staffMemberId)
            }
        }
    }

    fun logout(onCloudSignOutRequested: () -> Unit) {
        val wasCloud = _session.value?.isCloudAuthenticated == true
        _session.value = null
        _cloudSyncError.value = null
        if (wasCloud) {
            onCloudSignOutRequested()
        }
    }

    fun submitTicket(
        type: TicketType,
        title: String,
        category: String,
        description: String,
        location: String,
        proposedSolution: String,
        expectedEffect: String,
        photoUri: String
    ): Boolean {
        val current = _session.value ?: return false
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        val cleanLoc = location.trim()
        val cleanSol = proposedSolution.trim()
        val cleanEff = expectedEffect.trim()

        if (cleanTitle.length < 3) {
            _bannerMessage.value = "Укажите наименование (минимум 3 символа)"
            return false
        }
        if (cleanDesc.length < 5) {
            _bannerMessage.value = "Заполните описание обращения (минимум 5 символов)"
            return false
        }
        if (type == TicketType.PROBLEM && cleanLoc.isBlank()) {
            _bannerMessage.value = "Для сообщения о проблеме обязательно укажите корпус и аудиторию КазНУ"
            return false
        }
        if (type == TicketType.KAIZEN && cleanSol.isBlank()) {
            _bannerMessage.value = "Для Kaizen-предложения обязательно укажите способ решения"
            return false
        }
        if (type == TicketType.KAIZEN && cleanEff.isBlank()) {
            _bannerMessage.value = "Для Kaizen-предложения обязательно укажите ожидаемый эффект"
            return false
        }

        val nowStr = KaznuSeedData.formatTimestamp()
        val nextNum = if (current.isCloudAuthenticated) {
            val maxNum = tickets.value.mapNotNull { it.ticketNumber.removePrefix("KZ-").toIntOrNull() }.maxOrNull() ?: 0
            "KZ-%03d".format(maxNum + 1)
        } else {
            demoRepo.nextTicketNumber()
        }

        val newTicket = KaizenTicket(
            ticketNumber = nextNum,
            type = type.name,
            title = cleanTitle,
            category = category,
            description = cleanDesc,
            location = cleanLoc,
            proposedSolution = cleanSol,
            expectedEffect = cleanEff,
            photoUri = photoUri,
            status = TicketStatus.NEW.name,
            priority = TicketPriority.MEDIUM.name,
            authorId = current.uid,
            authorName = current.fullName,
            historyLog = listOf("$nowStr — Обращение $nextNum создано (${current.fullName})"),
            displayDateTime = nowStr
        )

        if (current.isCloudAuthenticated) {
            viewModelScope.launch {
                firestoreRepo.createTicket(newTicket)
                    .onSuccess {
                        firestoreRepo.addNotification(
                            current.uid,
                            AppNotification(
                                userId = current.uid,
                                ticketNumber = nextNum,
                                title = "Обращение $nextNum отправлено",
                                message = "${newTicket.title} принято в систему КазНУ",
                                readFlag = false,
                                displayTime = nowStr.takeLast(5)
                            )
                        )
                        _bannerMessage.value = "Заявка $nextNum успешно отправлена в облако"
                    }
                    .onFailure { err ->
                        _bannerMessage.value = "Ошибка отправки в Firestore: ${err.localizedMessage}"
                    }
            }
        } else {
            demoRepo.addTicket(newTicket)
            _bannerMessage.value = "Заявка $nextNum успешно создана"
        }
        return true
    }

    // Администратор: назначить приоритет, исполнителя и срок по проблеме
    fun adminAssignProblem(
        ticket: KaizenTicket,
        priority: TicketPriority,
        staff: StaffMember,
        deadlineEpochMs: Long,
        adminComment: String
    ) {
        val current = _session.value ?: return
        val nowStr = KaznuSeedData.formatTimestamp()
        val deadlineLabel = KaznuSeedData.formatDateOnly(deadlineEpochMs)
        val newStatus = TicketStatus.ASSIGNED
        val logEntry = "$nowStr — Администратор назначил: ${staff.shortName}, приоритет «${priority.labelRu}», срок $deadlineLabel"
        val updatedHistory = (ticket.historyLog + logEntry).takeLast(50)

        if (current.isCloudAuthenticated) {
            viewModelScope.launch {
                firestoreRepo.updateTicketFields(
                    ticket.id,
                    mapOf(
                        "priority" to priority.name,
                        "executorId" to staff.id,
                        "executorName" to staff.fullDisplay,
                        "executorUid" to current.uid,
                        "deadlineEpochMs" to deadlineEpochMs,
                        "adminComment" to adminComment.trim().take(1000),
                        "status" to newStatus.name,
                        "historyLog" to updatedHistory
                    )
                ).onSuccess {
                    _bannerMessage.value = "Назначен исполнитель ${staff.shortName} по ${ticket.ticketNumber}"
                }.onFailure { err ->
                    _bannerMessage.value = "Ошибка обновления: ${err.localizedMessage}"
                }
            }
        } else {
            demoRepo.updateTicket(
                ticketId = ticket.id,
                transform = {
                    it.copy(
                        priority = priority.name,
                        executorId = staff.id,
                        executorName = staff.fullDisplay,
                        executorUid = "demo_staff_${staff.id}",
                        deadlineEpochMs = deadlineEpochMs,
                        adminComment = adminComment.trim(),
                        status = newStatus.name,
                        historyLog = updatedHistory
                    )
                },
                notifyTitle = "Назначен исполнитель по ${ticket.ticketNumber}",
                notifyMsg = "${staff.fullDisplay}. Срок: $deadlineLabel"
            )
            _bannerMessage.value = "Задача ${ticket.ticketNumber} передана исполнителю ${staff.shortName}"
        }
    }

    // Администратор: рассмотрение Kaizen-инициативы (одобрить/этап/отклонить)
    fun adminUpdateKaizen(
        ticket: KaizenTicket,
        newStatus: TicketStatus,
        staff: StaffMember?,
        deadlineEpochMs: Long,
        adminComment: String,
        rejectionReason: String
    ): Boolean {
        val current = _session.value ?: return false
        if (newStatus == TicketStatus.REJECTED && rejectionReason.trim().length < 5) {
            _bannerMessage.value = "При отклонении Kaizen-инициативы обязательно укажите мотивированную причину"
            return false
        }
        val nowStr = KaznuSeedData.formatTimestamp()
        val reasonClean = if (newStatus == TicketStatus.REJECTED) rejectionReason.trim() else ""
        val logEntry = buildString {
            append("$nowStr — Kaizen-статус: «${newStatus.labelRu}»")
            if (staff != null) append(", ответственный: ${staff.shortName}")
            if (reasonClean.isNotBlank()) append(" (причина: $reasonClean)")
        }
        val updatedHistory = (ticket.historyLog + logEntry).takeLast(50)

        if (current.isCloudAuthenticated) {
            viewModelScope.launch {
                val updates = mutableMapOf<String, Any>(
                    "status" to newStatus.name,
                    "adminComment" to adminComment.trim().take(1000),
                    "rejectionReason" to reasonClean.take(1000),
                    "historyLog" to updatedHistory
                )
                if (staff != null) {
                    updates["executorId"] = staff.id
                    updates["executorName"] = staff.fullDisplay
                    updates["executorUid"] = current.uid
                }
                if (deadlineEpochMs > 0L) {
                    updates["deadlineEpochMs"] = deadlineEpochMs
                }
                firestoreRepo.updateTicketFields(ticket.id, updates)
                    .onSuccess { _bannerMessage.value = "Статус ${ticket.ticketNumber}: ${newStatus.labelRu}" }
                    .onFailure { _bannerMessage.value = "Ошибка: ${it.localizedMessage}" }
            }
        } else {
            demoRepo.updateTicket(
                ticketId = ticket.id,
                transform = {
                    it.copy(
                        status = newStatus.name,
                        executorId = staff?.id ?: it.executorId,
                        executorName = staff?.fullDisplay ?: it.executorName,
                        executorUid = staff?.let { s -> "demo_staff_${s.id}" } ?: it.executorUid,
                        deadlineEpochMs = if (deadlineEpochMs > 0L) deadlineEpochMs else it.deadlineEpochMs,
                        adminComment = adminComment.trim(),
                        rejectionReason = reasonClean,
                        historyLog = updatedHistory
                    )
                },
                notifyTitle = "Решение по инициативе ${ticket.ticketNumber}",
                notifyMsg = "Новый статус: «${newStatus.labelRu}»" +
                    if (reasonClean.isNotBlank()) ". Причина: $reasonClean" else ""
            )
            _bannerMessage.value = "Инициатива ${ticket.ticketNumber} переведена в статус «${newStatus.labelRu}»"
        }
        return true
    }

    // Администратор: проверка отчёта исполнителя
    fun adminVerifyReport(ticket: KaizenTicket, approve: Boolean, comment: String): Boolean {
        val current = _session.value ?: return false
        if (!approve && comment.trim().length < 4) {
            _bannerMessage.value = "Укажите комментарий при возврате на доработку"
            return false
        }
        val nowStr = KaznuSeedData.formatTimestamp()
        val nextStatus = if (approve) {
            if (ticket.ticketTypeEnum == TicketType.KAIZEN) TicketStatus.IMPLEMENTED else TicketStatus.COMPLETED
        } else {
            TicketStatus.RETURNED_FOR_REVISION
        }
        val logEntry = "$nowStr — Проверка администратора: «${nextStatus.labelRu}»" +
            if (comment.isNotBlank()) " (${comment.trim()})" else ""
        val updatedHistory = (ticket.historyLog + logEntry).takeLast(50)

        if (current.isCloudAuthenticated) {
            viewModelScope.launch {
                firestoreRepo.updateTicketFields(
                    ticket.id,
                    mapOf(
                        "status" to nextStatus.name,
                        "adminComment" to comment.trim().take(1000),
                        "historyLog" to updatedHistory
                    )
                ).onSuccess {
                    _bannerMessage.value = "Статус ${ticket.ticketNumber}: ${nextStatus.labelRu}"
                }.onFailure { _bannerMessage.value = "Ошибка: ${it.localizedMessage}" }
            }
        } else {
            demoRepo.updateTicket(
                ticketId = ticket.id,
                transform = {
                    it.copy(
                        status = nextStatus.name,
                        adminComment = comment.trim(),
                        historyLog = updatedHistory
                    )
                },
                notifyTitle = if (approve) "Заявка ${ticket.ticketNumber} выполнена!" else "Возврат на доработку ${ticket.ticketNumber}",
                notifyMsg = if (approve) "Оцените качество выполнения в разделе «Мои обращения»." else "Комментарий: ${comment.trim()}"
            )
            _bannerMessage.value = if (approve) "Выполнение ${ticket.ticketNumber} подтверждено" else "${ticket.ticketNumber} возвращена на доработку"
        }
        return true
    }

    // Персонал: принять в работу
    fun staffAcceptTicket(ticket: KaizenTicket) {
        val current = _session.value ?: return
        val nowStr = KaznuSeedData.formatTimestamp()
        val nextStatus = if (ticket.ticketTypeEnum == TicketType.KAIZEN) {
            TicketStatus.IMPLEMENTING
        } else {
            TicketStatus.IN_PROGRESS
        }
        val logEntry = "$nowStr — Исполнитель принял задачу в работу («${nextStatus.labelRu}»)"
        val updatedHistory = (ticket.historyLog + logEntry).takeLast(50)

        if (current.isCloudAuthenticated) {
            viewModelScope.launch {
                firestoreRepo.updateTicketFields(
                    ticket.id,
                    mapOf("status" to nextStatus.name, "historyLog" to updatedHistory)
                ).onSuccess { _bannerMessage.value = "${ticket.ticketNumber} принята в работу" }
                    .onFailure { _bannerMessage.value = "Ошибка: ${it.localizedMessage}" }
            }
        } else {
            demoRepo.updateTicket(
                ticketId = ticket.id,
                transform = { it.copy(status = nextStatus.name, historyLog = updatedHistory) },
                notifyTitle = "${ticket.ticketNumber} принята в работу",
                notifyMsg = "Исполнитель ${ticket.executorName.ifBlank { current.fullName }} приступил к выполнению"
            )
            _bannerMessage.value = "Задача ${ticket.ticketNumber} принята в работу"
        }
    }

    // Персонал: сохранить причину задержки или отправить на проверку администратору
    fun staffSaveProgressOrSubmit(
        ticket: KaizenTicket,
        delayReason: String,
        beforePhotoUri: String,
        afterPhotoUri: String,
        executorReport: String,
        submitForVerification: Boolean
    ): Boolean {
        val current = _session.value ?: return false
        if (submitForVerification && executorReport.trim().length < 5) {
            _bannerMessage.value = "Заполните текстовый отчёт о выполненной работе (минимум 5 символов)"
            return false
        }
        val nowStr = KaznuSeedData.formatTimestamp()
        val nextStatus = if (submitForVerification) TicketStatus.ON_VERIFICATION else ticket.statusEnum
        val logEntry = if (submitForVerification) {
            "$nowStr — Исполнитель отправил отчёт на проверку администратору"
        } else {
            "$nowStr — Обновлена информация о ходе работ" +
                if (delayReason.isNotBlank()) " (задержка: ${delayReason.trim()})" else ""
        }
        val updatedHistory = (ticket.historyLog + logEntry).takeLast(50)

        if (current.isCloudAuthenticated) {
            viewModelScope.launch {
                firestoreRepo.updateTicketFields(
                    ticket.id,
                    mapOf(
                        "status" to nextStatus.name,
                        "delayReason" to delayReason.trim().take(1000),
                        "beforePhotoUri" to beforePhotoUri.take(500),
                        "afterPhotoUri" to afterPhotoUri.take(500),
                        "executorReport" to executorReport.trim().take(1500),
                        "historyLog" to updatedHistory
                    )
                ).onSuccess {
                    _bannerMessage.value = if (submitForVerification) {
                        "Отчёт по ${ticket.ticketNumber} отправлен на проверку"
                    } else {
                        "Данные по ${ticket.ticketNumber} обновлены"
                    }
                }.onFailure { _bannerMessage.value = "Ошибка: ${it.localizedMessage}" }
            }
        } else {
            demoRepo.updateTicket(
                ticketId = ticket.id,
                transform = {
                    it.copy(
                        status = nextStatus.name,
                        delayReason = delayReason.trim(),
                        beforePhotoUri = beforePhotoUri,
                        afterPhotoUri = afterPhotoUri,
                        executorReport = executorReport.trim(),
                        historyLog = updatedHistory
                    )
                },
                notifyTitle = if (submitForVerification) "${ticket.ticketNumber} на проверке" else "Обновление по ${ticket.ticketNumber}",
                notifyMsg = if (submitForVerification) "Исполнитель загрузил фотоотчёт и передал заявку администратору." else "Обновлена причина задержки / материалы."
            )
            _bannerMessage.value = if (submitForVerification) {
                "Отчёт по ${ticket.ticketNumber} отправлен администратору"
            } else {
                "Прогресс по ${ticket.ticketNumber} сохранён"
            }
        }
        return true
    }

    // Пользователь: подтвердить и закрыть (с оценкой 1-5) ИЛИ вернуть на доработку
    fun userConfirmOrReturn(
        ticket: KaizenTicket,
        confirmClose: Boolean,
        rating: Int,
        comment: String
    ): Boolean {
        val current = _session.value ?: return false
        if (confirmClose && rating !in 1..5) {
            _bannerMessage.value = "Выберите оценку от 1 до 5 баллов"
            return false
        }
        if (!confirmClose && comment.trim().length < 4) {
            _bannerMessage.value = "Укажите, что нужно доработать"
            return false
        }
        val nowStr = KaznuSeedData.formatTimestamp()
        val nextStatus = if (confirmClose) TicketStatus.CLOSED else TicketStatus.RETURNED_FOR_REVISION
        val logEntry = if (confirmClose) {
            "$nowStr — Подтверждено автором и закрыто (оценка: $rating/5)"
        } else {
            "$nowStr — Возвращено автором на доработку: ${comment.trim()}"
        }
        val updatedHistory = (ticket.historyLog + logEntry).takeLast(50)

        if (current.isCloudAuthenticated) {
            viewModelScope.launch {
                firestoreRepo.updateTicketFields(
                    ticket.id,
                    mapOf(
                        "status" to nextStatus.name,
                        "rating" to (if (confirmClose) rating.toLong() else 0L),
                        "ratingComment" to comment.trim().take(1000),
                        "historyLog" to updatedHistory
                    )
                ).onSuccess {
                    _bannerMessage.value = if (confirmClose) "Заявка ${ticket.ticketNumber} закрыта. Спасибо за оценку!" else "Заявка ${ticket.ticketNumber} возвращена на доработку"
                }.onFailure { _bannerMessage.value = "Ошибка: ${it.localizedMessage}" }
            }
        } else {
            demoRepo.updateTicket(
                ticketId = ticket.id,
                transform = {
                    it.copy(
                        status = nextStatus.name,
                        rating = if (confirmClose) rating.toLong() else 0L,
                        ratingComment = comment.trim(),
                        historyLog = updatedHistory
                    )
                },
                notifyTitle = if (confirmClose) "Заявка ${ticket.ticketNumber} закрыта" else "Заявка ${ticket.ticketNumber} возвращена",
                notifyMsg = if (confirmClose) "Оценка $rating/5 зафиксирована в KPI." else "Причина: ${comment.trim()}"
            )
            _bannerMessage.value = if (confirmClose) "Заявка ${ticket.ticketNumber} подтверждена и закрыта!" else "Заявка возвращена на доработку"
        }
        return true
    }

    fun markNotificationRead(notifId: String) {
        val current = _session.value ?: return
        if (current.isCloudAuthenticated) {
            viewModelScope.launch { firestoreRepo.markNotificationRead(current.uid, notifId) }
        } else {
            demoRepo.markNotificationRead(notifId)
        }
    }

    fun markAllNotificationsRead() {
        val current = _session.value ?: return
        if (!current.isCloudAuthenticated) {
            demoRepo.markAllNotificationsRead()
        } else {
            notifications.value.filter { !it.readFlag }.forEach { notif ->
                viewModelScope.launch { firestoreRepo.markNotificationRead(current.uid, notif.id) }
            }
        }
    }

    fun updateCustomLogo(uri: Uri) {
        viewModelScope.launch {
            brandingStore.saveCustomLogoFromUri(uri)
                .onSuccess { _bannerMessage.value = "Фирменный логотип КазНУ обновлён и сохранён" }
                .onFailure { _bannerMessage.value = "Не удалось загрузить логотип: ${it.localizedMessage}" }
        }
    }

    fun resetCustomLogo() {
        viewModelScope.launch {
            brandingStore.resetCustomLogo()
            _bannerMessage.value = "Восстановлен стандартный логотип КазНУ"
        }
    }

    fun copyPickedPhoto(uri: Uri, prefix: String, onCopied: (String) -> Unit) {
        viewModelScope.launch {
            brandingStore.copyPhotoToAppStorage(uri, prefix)
                .onSuccess { savedUri -> onCopied(savedUri) }
                .onFailure { _bannerMessage.value = "Не удалось прикрепить фото: ${it.localizedMessage}" }
        }
    }

    fun createCameraTempFile(): File = brandingStore.createCameraCaptureFile()

    fun seedCloudDemoData() {
        val current = _session.value ?: return
        if (!current.isCloudAuthenticated) {
            demoRepo.resetDemoData()
            _bannerMessage.value = "8 демонстрационных заявок КазНУ восстановлены"
            return
        }
        viewModelScope.launch {
            firestoreRepo.seedDemoDataForUser(current.uid, current.fullName)
                .onSuccess { _bannerMessage.value = "8 демо-заявок КазНУ загружены в Firestore" }
                .onFailure { _bannerMessage.value = "Ошибка загрузки в Firestore: ${it.localizedMessage}" }
        }
    }

    private fun computeKpi(list: List<KaizenTicket>): KpiSummary {
        val total = list.size
        val completed = list.count {
            val st = it.statusEnum
            st == TicketStatus.COMPLETED || st == TicketStatus.CLOSED || st == TicketStatus.IMPLEMENTED
        }
        val nowMs = System.currentTimeMillis()
        val overdue = list.count { it.isOverdue(nowMs) }
        val inProgressOnTime = list.count {
            val st = it.statusEnum
            !st.isTerminal && !st.isCompletedOutcome && !it.isOverdue(nowMs) &&
                st != TicketStatus.NEW && st != TicketStatus.UNDER_REVIEW
        }

        val rated = list.filter { it.rating in 1..5 }
        val avgRating: Double? = if (rated.isEmpty()) {
            null
        } else {
            rated.sumOf { it.rating }.toDouble() / rated.size.toDouble()
        }

        val completionRate: Double? = if (total == 0) {
            null
        } else {
            (completed.toDouble() / total.toDouble()) * 100.0
        }

        val staffStats = KaznuSeedData.staffMembers.map { staff ->
            val assigned = list.filter { it.executorId == staff.id }
            StaffKpiStat(
                staff = staff,
                totalAssigned = assigned.size,
                completedCount = assigned.count { it.statusEnum.isCompletedOutcome },
                inWorkCount = assigned.count { !it.statusEnum.isTerminal && !it.statusEnum.isCompletedOutcome && !it.isOverdue(nowMs) },
                overdueCount = assigned.count { it.isOverdue(nowMs) }
            )
        }

        val history = list.flatMap { t ->
            t.historyLog.map { "${t.ticketNumber}: $it" }
        }.reversed().take(25)

        return KpiSummary(
            totalCount = total,
            completedCount = completed,
            inProgressOnTimeCount = inProgressOnTime,
            overdueCount = overdue,
            averageRating = avgRating,
            ratedCount = rated.size,
            completionRatePercent = completionRate,
            staffStats = staffStats,
            recentHistory = history
        )
    }
}
