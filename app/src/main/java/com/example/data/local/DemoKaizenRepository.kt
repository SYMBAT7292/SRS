package com.example.data.local

import com.example.data.model.AppNotification
import com.example.data.model.DemoAccount
import com.example.data.model.KaizenTicket
import com.example.data.model.KaznuSeedData
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class DemoKaizenRepository {

    private val _accounts = MutableStateFlow(KaznuSeedData.demoAccounts)
    val accounts: StateFlow<List<DemoAccount>> = _accounts.asStateFlow()

    private val _tickets = MutableStateFlow(KaznuSeedData.buildDemoTickets())
    val tickets: StateFlow<List<KaizenTicket>> = _tickets.asStateFlow()

    private val _notifications = MutableStateFlow(KaznuSeedData.buildDemoNotifications())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    fun loginWithCredentials(email: String, password: String): DemoAccount? {
        val cleanEmail = email.trim().lowercase()
        return _accounts.value.firstOrNull {
            it.email.lowercase() == cleanEmail && it.password == password
        }
    }

    fun registerDemoAccount(
        fullName: String,
        department: String,
        email: String,
        password: String,
        role: UserRole
    ): Result<DemoAccount> {
        val cleanEmail = email.trim().lowercase()
        if (_accounts.value.any { it.email.lowercase() == cleanEmail }) {
            return Result.failure(IllegalArgumentException("Пользователь с таким email уже зарегистрирован"))
        }
        val staffId = if (role == UserRole.STAFF) "ahmetov" else ""
        val created = DemoAccount(
            email = cleanEmail,
            password = password,
            fullName = fullName.trim(),
            department = department.trim().ifBlank { "КазНУ им. аль-Фараби" },
            role = role,
            staffMemberId = staffId
        )
        _accounts.update { it + created }
        return Result.success(created)
    }

    fun nextTicketNumber(): String {
        val maxNum = _tickets.value.mapNotNull { t ->
            t.ticketNumber.removePrefix("KZ-").toIntOrNull()
        }.maxOrNull() ?: 0
        return "KZ-%03d".format(maxNum + 1)
    }

    fun addTicket(ticket: KaizenTicket) {
        val withId = ticket.copy(
            id = ticket.id.ifBlank { "kz_${UUID.randomUUID().toString().take(8)}" }
        )
        _tickets.update { listOf(withId) + it }
        pushNotification(
            ticketNumber = withId.ticketNumber,
            title = "Заявка ${withId.ticketNumber} зарегистрирована",
            message = "${withId.title} — статус «${withId.statusEnum.labelRu}»"
        )
    }

    fun updateTicket(ticketId: String, transform: (KaizenTicket) -> KaizenTicket, notifyTitle: String? = null, notifyMsg: String? = null) {
        var updatedTicket: KaizenTicket? = null
        _tickets.update { list ->
            list.map { existing ->
                if (existing.id == ticketId) {
                    transform(existing).also { updatedTicket = it }
                } else {
                    existing
                }
            }
        }
        val target = updatedTicket
        if (target != null && !notifyTitle.isNullOrBlank() && !notifyMsg.isNullOrBlank()) {
            pushNotification(target.ticketNumber, notifyTitle, notifyMsg)
        }
    }

    fun pushNotification(ticketNumber: String, title: String, message: String) {
        val notif = AppNotification(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            userId = "demo_student_uid",
            ticketNumber = ticketNumber,
            title = title,
            message = message,
            readFlag = false,
            displayTime = KaznuSeedData.formatTimestamp().takeLast(5)
        )
        _notifications.update { listOf(notif) + it }
    }

    fun markNotificationRead(notifId: String) {
        _notifications.update { list ->
            list.map { if (it.id == notifId) it.copy(readFlag = true) else it }
        }
    }

    fun markAllNotificationsRead() {
        _notifications.update { list ->
            list.map { it.copy(readFlag = true) }
        }
    }

    fun resetDemoData() {
        _tickets.value = KaznuSeedData.buildDemoTickets()
        _notifications.value = KaznuSeedData.buildDemoNotifications()
    }
}
