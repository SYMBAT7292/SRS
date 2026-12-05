package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.KaizenTicket
import com.example.data.model.KaznuSeedData
import com.example.data.model.StaffMember
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.data.model.TicketType
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.model.ratingScaleLabel
import com.example.ui.components.KaznuTopAppBar
import com.example.ui.components.PhotoAttachmentSelector
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.TicketPhotoImage
import com.example.ui.theme.KaznuGold
import com.example.ui.theme.KaznuGoldSoft
import com.example.ui.theme.KaznuNavy
import com.example.ui.theme.KaznuNavyDark
import com.example.ui.theme.KaznuRoyalBlue
import com.example.ui.theme.KaznuWhite
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketDetailScreen(
    ticket: KaizenTicket,
    session: UserSession,
    customLogoPath: String?,
    onBack: () -> Unit,
    onCreateCameraFile: () -> File,
    onCopyGalleryUri: (Uri, (String) -> Unit) -> Unit,
    onMessage: (String) -> Unit,
    onUserConfirmOrReturn: (KaizenTicket, Boolean, Int, String) -> Boolean,
    onAdminAssignProblem: (KaizenTicket, TicketPriority, StaffMember, Long, String) -> Unit,
    onAdminUpdateKaizen: (KaizenTicket, TicketStatus, StaffMember?, Long, String, String) -> Boolean,
    onAdminVerifyReport: (KaizenTicket, Boolean, String) -> Boolean,
    onStaffAccept: (KaizenTicket) -> Unit,
    onStaffSaveOrSubmit: (KaizenTicket, String, String, String, String, Boolean) -> Boolean
) {
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            KaznuTopAppBar(
                customLogoPath = customLogoPath,
                role = session.role,
                isCloudMode = session.isCloudAuthenticated,
                onOpenBranding = {},
                showBack = true,
                onBack = onBack,
                overrideTitle = "${ticket.ticketNumber} • ${ticket.ticketTypeEnum.labelRu}"
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Основная карточка деталей обращения
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(status = ticket.statusEnum)
                            PriorityBadge(priority = ticket.priorityEnum)
                        }

                        Text(
                            text = ticket.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = KaznuNavy
                        )

                        DetailMetaRow("Номер обращения", ticket.ticketNumber)
                        DetailMetaRow("Дата и время", ticket.displayDateTime)
                        DetailMetaRow("Автор", ticket.authorName)
                        DetailMetaRow("Категория", ticket.category)
                        if (ticket.location.isNotBlank()) {
                            DetailMetaRow("Место в КазНУ", ticket.location)
                        }
                        if (ticket.executorName.isNotBlank()) {
                            DetailMetaRow("Исполнитель", ticket.executorName)
                        }
                        if (ticket.deadlineEpochMs > 0L) {
                            DetailMetaRow("Срок выполнения", KaznuSeedData.formatDateOnly(ticket.deadlineEpochMs))
                        }

                        HorizontalDivider()

                        Text("Описание", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                        Text(ticket.description, style = MaterialTheme.typography.bodyMedium)

                        if (ticket.proposedSolution.isNotBlank()) {
                            Text("Предлагаемый способ решения", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                            Text(ticket.proposedSolution, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (ticket.expectedEffect.isNotBlank()) {
                            Text("Ожидаемый эффект", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                            Text(ticket.expectedEffect, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (ticket.photoUri.isNotBlank()) {
                            Text("Прикреплённое фото", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                            TicketPhotoImage(
                                photoUri = ticket.photoUri,
                                contentDescription = "Фото к заявке ${ticket.ticketNumber}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            )
                        }
                        if (ticket.adminComment.isNotBlank()) {
                            DetailNoticeBox("Комментарий администратора", ticket.adminComment, KaznuGoldSoft, KaznuNavyDark)
                        }
                        if (ticket.rejectionReason.isNotBlank()) {
                            DetailNoticeBox("Причина отклонения", ticket.rejectionReason, StatusDangerBg, StatusDanger)
                        }
                        if (ticket.delayReason.isNotBlank()) {
                            DetailNoticeBox("Причина задержки", ticket.delayReason, KaznuGoldSoft, StatusWarning)
                        }
                    }
                }

                // Отчёт исполнителя (фото ДО и ПОСЛЕ)
                if (ticket.executorReport.isNotBlank() || ticket.beforePhotoUri.isNotBlank() || ticket.afterPhotoUri.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Отчёт исполнителя",
                                style = MaterialTheme.typography.titleMedium,
                                color = KaznuNavy
                            )
                            if (ticket.executorReport.isNotBlank()) {
                                Text(ticket.executorReport, style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (ticket.beforePhotoUri.isNotBlank()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Фото ДО", style = MaterialTheme.typography.labelMedium, color = KaznuNavy)
                                        Spacer(Modifier.height(4.dp))
                                        TicketPhotoImage(
                                            photoUri = ticket.beforePhotoUri,
                                            contentDescription = "Фото до выполнения",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp)
                                        )
                                    }
                                }
                                if (ticket.afterPhotoUri.isNotBlank()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Фото ПОСЛЕ", style = MaterialTheme.typography.labelMedium, color = StatusSuccess)
                                        Spacer(Modifier.height(4.dp))
                                        TicketPhotoImage(
                                            photoUri = ticket.afterPhotoUri,
                                            contentDescription = "Фото после выполнения",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Действия по ролям
                when (session.role) {
                    UserRole.USER -> {
                        if (ticket.statusEnum == TicketStatus.COMPLETED || ticket.statusEnum == TicketStatus.IMPLEMENTED) {
                            UserRatingConfirmationCard(
                                ticket = ticket,
                                onSubmit = { confirm, rating, comment ->
                                    if (onUserConfirmOrReturn(ticket, confirm, rating, comment)) {
                                        onBack()
                                    }
                                }
                            )
                        } else if (ticket.rating > 0L) {
                            DetailNoticeBox(
                                title = "Оценка заявителя: ${ratingScaleLabel(ticket.rating.toInt())}",
                                body = ticket.ratingComment.ifBlank { "Работа принята и закрыта." },
                                bg = KaznuGoldSoft,
                                fg = KaznuNavyDark
                            )
                        }
                    }

                    UserRole.ADMIN -> {
                        AdminTicketActionCard(
                            ticket = ticket,
                            onAssignProblem = { prio, staff, deadline, comment ->
                                onAdminAssignProblem(ticket, prio, staff, deadline, comment)
                                onBack()
                            },
                            onUpdateKaizen = { status, staff, deadline, comment, reason ->
                                val ok = onAdminUpdateKaizen(ticket, status, staff, deadline, comment, reason)
                                if (ok) onBack()
                                ok
                            },
                            onVerifyReport = { approve, comment ->
                                val ok = onAdminVerifyReport(ticket, approve, comment)
                                if (ok) onBack()
                                ok
                            }
                        )
                    }

                    UserRole.STAFF -> {
                        StaffTicketActionCard(
                            ticket = ticket,
                            onCreateCameraFile = onCreateCameraFile,
                            onCopyGalleryUri = onCopyGalleryUri,
                            onMessage = onMessage,
                            onAccept = {
                                onStaffAccept(ticket)
                                onBack()
                            },
                            onSaveOrSubmit = { delay, before, after, report, submit ->
                                val ok = onStaffSaveOrSubmit(ticket, delay, before, after, report, submit)
                                if (ok) onBack()
                                ok
                            }
                        )
                    }
                }

                // История операций по обращению
                if (ticket.historyLog.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "История операций",
                                style = MaterialTheme.typography.titleMedium,
                                color = KaznuNavy
                            )
                            ticket.historyLog.reversed().forEach { entry ->
                                Text(
                                    text = "• $entry",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DetailNoticeBox(
    title: String,
    body: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = fg)
            Text(body, style = MaterialTheme.typography.bodySmall, color = fg)
        }
    }
}

@Composable
private fun UserRatingConfirmationCard(
    ticket: KaizenTicket,
    onSubmit: (Boolean, Int, String) -> Unit
) {
    var selectedRating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = KaznuGoldSoft,
        border = BorderStroke(1.5.dp, KaznuGold)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Подтверждение и оценка выполнения (${ticket.ticketNumber})",
                style = MaterialTheme.typography.titleMedium,
                color = KaznuNavy,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Оцените результат по 5-балльной шкале КазНУ:",
                style = MaterialTheme.typography.bodySmall,
                color = KaznuNavyDark
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                (1..5).forEach { score ->
                    IconButton(
                        onClick = { selectedRating = score },
                        modifier = Modifier.testTag("rating_star_$score")
                    ) {
                        Icon(
                            imageVector = if (score <= selectedRating) Icons.Default.Star else Icons.Default.StarOutline,
                            contentDescription = "Оценка $score",
                            tint = if (score <= selectedRating) KaznuGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            Text(
                text = ratingScaleLabel(selectedRating),
                style = MaterialTheme.typography.labelLarge,
                color = KaznuNavy,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Комментарий (обязателен при возврате на доработку)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("user_rating_comment_input"),
                minLines = 2
            )

            Button(
                onClick = { onSubmit(true, selectedRating, comment) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("confirm_and_close_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusSuccess,
                    contentColor = KaznuWhite
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Подтвердить и закрыть")
            }

            OutlinedButton(
                onClick = { onSubmit(false, selectedRating, comment) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("return_for_revision_button"),
                border = BorderStroke(1.dp, StatusDanger),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Replay, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Вернуть на доработку", color = StatusDanger)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminTicketActionCard(
    ticket: KaizenTicket,
    onAssignProblem: (TicketPriority, StaffMember, Long, String) -> Unit,
    onUpdateKaizen: (TicketStatus, StaffMember?, Long, String, String) -> Boolean,
    onVerifyReport: (Boolean, String) -> Boolean
) {
    val st = ticket.statusEnum
    var selectedPriority by remember { mutableStateOf(ticket.priorityEnum) }
    var selectedStaff by remember {
        mutableStateOf(
            KaznuSeedData.staffMembers.firstOrNull { it.id == ticket.executorId }
                ?: KaznuSeedData.staffMembers.first()
        )
    }
    var deadlineMs by remember {
        mutableLongStateOf(
            if (ticket.deadlineEpochMs > 0L) ticket.deadlineEpochMs
            else System.currentTimeMillis() + 3 * 86_400_000L
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var adminComment by remember { mutableStateOf(ticket.adminComment) }
    var rejectionReason by remember { mutableStateOf(ticket.rejectionReason) }
    var selectedKaizenStatus by remember {
        mutableStateOf(
            if (st == TicketStatus.NEW || st == TicketStatus.UNDER_REVIEW) TicketStatus.APPROVED else st
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = deadlineMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { deadlineMs = it }
                    showDatePicker = false
                }) { Text("Выбрать") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, KaznuNavy)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Панель администратора КазНУ",
                style = MaterialTheme.typography.titleMedium,
                color = KaznuNavy,
                fontWeight = FontWeight.Bold
            )

            if (st == TicketStatus.ON_VERIFICATION) {
                Text(
                    text = "Исполнитель завершил задачу. Проверьте отчёт и фото «до/после»:",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = adminComment,
                    onValueChange = { adminComment = it },
                    label = { Text("Комментарий проверки") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_verify_comment_input"),
                    minLines = 2
                )
                Button(
                    onClick = { onVerifyReport(true, adminComment) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_approve_execution_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess, contentColor = KaznuWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Подтвердить выполнение")
                }
                OutlinedButton(
                    onClick = { onVerifyReport(false, adminComment) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_return_revision_btn"),
                    border = BorderStroke(1.dp, StatusDanger),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Вернуть на доработку", color = StatusDanger)
                }
            } else if (ticket.ticketTypeEnum == TicketType.KAIZEN) {
                Text("Статус рассмотрения / внедрения Kaizen:", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                val kaizenStatuses = listOf(
                    TicketStatus.UNDER_REVIEW,
                    TicketStatus.APPROVED,
                    TicketStatus.PLANNED,
                    TicketStatus.IMPLEMENTING,
                    TicketStatus.IMPLEMENTED,
                    TicketStatus.REJECTED
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    kaizenStatuses.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach { ks ->
                                val isSelected = selectedKaizenStatus == ks
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("kaizen_status_opt_${ks.name}")
                                        .clickable { selectedKaizenStatus = ks },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) KaznuNavy else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = ks.labelRu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) KaznuWhite else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedKaizenStatus != TicketStatus.REJECTED) {
                    Text("Ответственный сотрудник КазНУ:", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                    KaznuSeedData.staffMembers.forEach { staff ->
                        val active = selectedStaff.id == staff.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedStaff = staff },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) KaznuGoldSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (active) KaznuGold else MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = staff.fullDisplay,
                                style = MaterialTheme.typography.bodySmall,
                                color = KaznuNavyDark,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Срок внедрения: ${KaznuSeedData.formatDateOnly(deadlineMs)}")
                    }
                } else {
                    OutlinedTextField(
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        label = { Text("Причина отклонения (обязательно) *") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kaizen_rejection_reason_input"),
                        minLines = 2
                    )
                }

                OutlinedTextField(
                    value = adminComment,
                    onValueChange = { adminComment = it },
                    label = { Text("Оценка целесообразности / комментарий") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Button(
                    onClick = {
                        onUpdateKaizen(
                            selectedKaizenStatus,
                            if (selectedKaizenStatus == TicketStatus.REJECTED) null else selectedStaff,
                            deadlineMs,
                            adminComment,
                            rejectionReason
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_kaizen_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedKaizenStatus == TicketStatus.REJECTED) StatusDanger else KaznuNavy,
                        contentColor = KaznuWhite
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (selectedKaizenStatus == TicketStatus.REJECTED) Icons.Default.Close else Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (selectedKaizenStatus == TicketStatus.REJECTED) "Отклонить с указанной причиной"
                        else "Сохранить решение по инициативе"
                    )
                }
            } else {
                // Назначение приоритета, исполнителя и срока по проблеме
                Text("Приоритет:", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TicketPriority.entries.forEach { p ->
                        val active = selectedPriority == p
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_prio_${p.name}")
                                .clickable { selectedPriority = p },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) KaznuNavy else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = p.labelRu,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) KaznuWhite else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }

                Text("Исполнитель (сотрудник КазНУ):", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                KaznuSeedData.staffMembers.forEach { staff ->
                    val active = selectedStaff.id == staff.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_staff_${staff.id}")
                            .clickable { selectedStaff = staff },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) KaznuGoldSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (active) KaznuGold else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = staff.fullDisplay,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = KaznuNavyDark,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_deadline_picker_btn")
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Срок выполнения: ${KaznuSeedData.formatDateOnly(deadlineMs)}")
                }

                OutlinedTextField(
                    value = adminComment,
                    onValueChange = { adminComment = it },
                    label = { Text("Инструкция исполнителю") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Button(
                    onClick = { onAssignProblem(selectedPriority, selectedStaff, deadlineMs, adminComment) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_assign_problem_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = KaznuNavy, contentColor = KaznuWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Назначить исполнителя и срок")
                }
            }
        }
    }
}

@Composable
private fun StaffTicketActionCard(
    ticket: KaizenTicket,
    onCreateCameraFile: () -> File,
    onCopyGalleryUri: (Uri, (String) -> Unit) -> Unit,
    onMessage: (String) -> Unit,
    onAccept: () -> Unit,
    onSaveOrSubmit: (String, String, String, String, Boolean) -> Boolean
) {
    val st = ticket.statusEnum
    var delayReason by remember { mutableStateOf(ticket.delayReason) }
    var beforePhoto by remember { mutableStateOf(ticket.beforePhotoUri.ifBlank { ticket.photoUri }) }
    var afterPhoto by remember { mutableStateOf(ticket.afterPhotoUri) }
    var reportText by remember { mutableStateOf(ticket.executorReport) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, KaznuRoyalBlue)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Рабочая область исполнителя",
                style = MaterialTheme.typography.titleMedium,
                color = KaznuNavy,
                fontWeight = FontWeight.Bold
            )

            if (st == TicketStatus.ASSIGNED || st == TicketStatus.APPROVED || st == TicketStatus.PLANNED || st == TicketStatus.RETURNED_FOR_REVISION) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("staff_accept_task_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = KaznuNavy, contentColor = KaznuWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Принять в работу")
                }
            }

            if (st == TicketStatus.IN_PROGRESS || st == TicketStatus.IMPLEMENTING || st == TicketStatus.RETURNED_FOR_REVISION) {
                OutlinedTextField(
                    value = delayReason,
                    onValueChange = { delayReason = it },
                    label = { Text("Причина задержки (если срок сдвигается)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("staff_delay_reason_input"),
                    minLines = 2
                )

                PhotoAttachmentSelector(
                    label = "Фото «ДО» ремонта / внедрения",
                    currentPhotoUri = beforePhoto,
                    onPhotoSelected = { beforePhoto = it },
                    onCreateCameraFile = onCreateCameraFile,
                    onCopyGalleryUri = onCopyGalleryUri,
                    onPermissionDenied = onMessage,
                    tagPrefix = "staff_before"
                )

                PhotoAttachmentSelector(
                    label = "Фото «ПОСЛЕ» ремонта / внедрения",
                    currentPhotoUri = afterPhoto,
                    onPhotoSelected = { afterPhoto = it },
                    onCreateCameraFile = onCreateCameraFile,
                    onCopyGalleryUri = onCopyGalleryUri,
                    onPermissionDenied = onMessage,
                    tagPrefix = "staff_after"
                )

                OutlinedTextField(
                    value = reportText,
                    onValueChange = { reportText = it },
                    label = { Text("Текстовый отчёт о выполнении *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("staff_report_input"),
                    minLines = 3
                )

                OutlinedButton(
                    onClick = { onSaveOrSubmit(delayReason, beforePhoto, afterPhoto, reportText, false) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("staff_save_progress_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Сохранить причину задержки / черновик")
                }

                Button(
                    onClick = { onSaveOrSubmit(delayReason, beforePhoto, afterPhoto, reportText, true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("staff_submit_verification_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess, contentColor = KaznuWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Отправить на проверку администратору")
                }
            }
        }
    }
}
