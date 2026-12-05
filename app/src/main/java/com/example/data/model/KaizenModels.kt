package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class UserRole(val labelRu: String, val shortLabel: String) {
    USER("Пользователь (Студент / Преподаватель)", "Пользователь"),
    STAFF("Персонал (Исполнитель)", "Персонал"),
    ADMIN("Администратор", "Администратор");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: USER
    }
}

enum class TicketType(val labelRu: String) {
    PROBLEM("Проблема кампуса"),
    KAIZEN("Kaizen-предложение");

    companion object {
        fun fromRaw(raw: String?): TicketType =
            entries.firstOrNull { it.name == raw } ?: PROBLEM
    }
}

enum class TicketStatus(
    val labelRu: String,
    val isTerminal: Boolean = false,
    val isCompletedOutcome: Boolean = false,
    val isKaizenStage: Boolean = false
) {
    NEW("Новая"),
    UNDER_REVIEW("На рассмотрении"),
    ASSIGNED("Назначен исполнитель"),
    IN_PROGRESS("Принята в работу / в процессе"),
    ON_VERIFICATION("На проверке"),
    COMPLETED("Выполнена", isCompletedOutcome = true),
    CLOSED("Закрыта", isTerminal = true, isCompletedOutcome = true),
    RETURNED_FOR_REVISION("Возвращена на доработку"),
    REJECTED("Отклонена", isTerminal = true),
    APPROVED("Одобрено", isKaizenStage = true),
    PLANNED("Запланировано", isKaizenStage = true),
    IMPLEMENTING("На этапе внедрения", isKaizenStage = true),
    IMPLEMENTED("Внедрено", isCompletedOutcome = true, isKaizenStage = true);

    companion object {
        fun fromRaw(raw: String?): TicketStatus =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

enum class TicketPriority(val labelRu: String) {
    LOW("Низкий"),
    MEDIUM("Средний"),
    HIGH("Высокий"),
    CRITICAL("Критический");

    companion object {
        fun fromRaw(raw: String?): TicketPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class TicketCategory(val labelRu: String) {
    CLASSROOMS("Аудитории"),
    EQUIPMENT("Оборудование"),
    WIFI_IT("Wi-Fi и ИТ"),
    CAMPUS_INFRA("Инфраструктура кампуса");

    companion object {
        val allLabels = entries.map { it.labelRu }
    }
}

data class StaffMember(
    val id: String,
    val fullDisplay: String,
    val shortName: String,
    val position: String
)

data class DemoAccount(
    val email: String,
    val password: String,
    val fullName: String,
    val department: String,
    val role: UserRole,
    val staffMemberId: String = ""
)

data class UserSession(
    val uid: String,
    val fullName: String,
    val email: String,
    val department: String,
    val role: UserRole,
    val staffMemberId: String = "",
    val isCloudAuthenticated: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class KaizenTicket(
    @DocumentId val id: String = "",
    val ticketNumber: String = "",
    val type: String = TicketType.PROBLEM.name,
    val title: String = "",
    val category: String = TicketCategory.CLASSROOMS.labelRu,
    val description: String = "",
    val location: String = "",
    val proposedSolution: String = "",
    val expectedEffect: String = "",
    val photoUri: String = "",
    val status: String = TicketStatus.NEW.name,
    val priority: String = TicketPriority.MEDIUM.name,
    val authorId: String = "",
    val authorName: String = "",
    val executorId: String = "",
    val executorName: String = "",
    val executorUid: String = "",
    val deadlineEpochMs: Long = 0L,
    val adminComment: String = "",
    val rejectionReason: String = "",
    val delayReason: String = "",
    val executorReport: String = "",
    val beforePhotoUri: String = "",
    val afterPhotoUri: String = "",
    val rating: Long = 0L,
    val ratingComment: String = "",
    val historyLog: List<String> = emptyList(),
    val displayDateTime: String = "",
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
) {
    val ticketTypeEnum: TicketType get() = TicketType.fromRaw(type)
    val statusEnum: TicketStatus get() = TicketStatus.fromRaw(status)
    val priorityEnum: TicketPriority get() = TicketPriority.fromRaw(priority)

    fun isOverdue(nowMs: Long = System.currentTimeMillis()): Boolean {
        val st = statusEnum
        if (st.isTerminal || st.isCompletedOutcome || st == TicketStatus.ON_VERIFICATION) return false
        return deadlineEpochMs > 0L && deadlineEpochMs < nowMs
    }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "ticketNumber" to ticketNumber,
        "type" to type,
        "title" to title,
        "category" to category,
        "description" to description,
        "location" to location,
        "proposedSolution" to proposedSolution,
        "expectedEffect" to expectedEffect,
        "photoUri" to photoUri,
        "status" to status,
        "priority" to priority,
        "authorId" to authorId,
        "authorName" to authorName,
        "executorId" to executorId,
        "executorName" to executorName,
        "executorUid" to executorUid,
        "deadlineEpochMs" to deadlineEpochMs,
        "adminComment" to adminComment,
        "rejectionReason" to rejectionReason,
        "delayReason" to delayReason,
        "executorReport" to executorReport,
        "beforePhotoUri" to beforePhotoUri,
        "afterPhotoUri" to afterPhotoUri,
        "rating" to rating,
        "ratingComment" to ratingComment,
        "historyLog" to historyLog.take(50),
        "displayDateTime" to displayDateTime,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ticketNumber: String = "",
    val title: String = "",
    val message: String = "",
    val readFlag: Boolean = false,
    val displayTime: String = "",
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "ticketNumber" to ticketNumber,
        "title" to title,
        "message" to message,
        "readFlag" to readFlag,
        "displayTime" to displayTime,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val department: String = "",
    val selectedViewRole: String = UserRole.USER.name,
    val staffMemberId: String = "ahmetov",
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "fullName" to fullName,
        "department" to department,
        "selectedViewRole" to selectedViewRole,
        "staffMemberId" to staffMemberId,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class StaffKpiStat(
    val staff: StaffMember,
    val totalAssigned: Int,
    val completedCount: Int,
    val inWorkCount: Int,
    val overdueCount: Int
)

data class KpiSummary(
    val totalCount: Int,
    val completedCount: Int,
    val inProgressOnTimeCount: Int,
    val overdueCount: Int,
    val averageRating: Double?,
    val ratedCount: Int,
    val completionRatePercent: Double?,
    val staffStats: List<StaffKpiStat>,
    val recentHistory: List<String>
)

fun ratingScaleLabel(rating: Int): String = when (rating) {
    1 -> "1 — Крайне неудовлетворительно"
    2 -> "2 — Неудовлетворительно"
    3 -> "3 — Удовлетворительно"
    4 -> "4 — Хорошо"
    5 -> "5 — Отлично"
    else -> "Выберите оценку от 1 до 5"
}
