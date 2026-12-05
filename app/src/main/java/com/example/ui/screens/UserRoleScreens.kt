package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.KaizenTicket
import com.example.data.model.KaznuSeedData
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.TicketType
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.ui.components.KaznuLogoImage
import com.example.ui.components.PhotoAttachmentSelector
import com.example.ui.components.TicketSummaryCard
import com.example.ui.theme.KaznuGold
import com.example.ui.theme.KaznuGoldSoft
import com.example.ui.theme.KaznuNavy
import com.example.ui.theme.KaznuNavyDark
import com.example.ui.theme.KaznuRoyalBlue
import com.example.ui.theme.KaznuWhite
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import java.io.File

@Composable
fun UserHomeTab(
    session: UserSession,
    customLogoPath: String?,
    tickets: List<KaizenTicket>,
    onQuickCreate: (TicketType) -> Unit,
    onOpenTicket: (KaizenTicket) -> Unit
) {
    val awaitingRating = tickets.filter {
        it.statusEnum == TicketStatus.COMPLETED || it.statusEnum == TicketStatus.IMPLEMENTED
    }
    val activeCount = tickets.count { !it.statusEnum.isTerminal && !it.statusEnum.isCompletedOutcome }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 620.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Приветственный баннер КазНУ
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = KaznuNavy,
                    shadowElevation = 3.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(KaznuNavyDark, KaznuNavy, KaznuRoyalBlue)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KaznuLogoImage(customLogoPath = customLogoPath, size = 54.dp)
                                Column {
                                    Text(
                                        text = "Добро пожаловать,",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = KaznuGold
                                    )
                                    Text(
                                        text = session.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = KaznuWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = session.department,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KaznuWhite.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onQuickCreate(TicketType.PROBLEM) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_quick_problem_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = KaznuWhite,
                                        contentColor = KaznuNavy
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.ReportProblem, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Проблема", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                                Button(
                                    onClick = { onQuickCreate(TicketType.KAIZEN) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_quick_kaizen_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = KaznuGold,
                                        contentColor = KaznuNavyDark
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Kaizen-идея", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Сводка в цифрах
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeStatBox(
                        title = "Всего заявок",
                        value = tickets.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    HomeStatBox(
                        title = "В работе",
                        value = activeCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    HomeStatBox(
                        title = "Ждут оценки",
                        value = awaitingRating.size.toString(),
                        highlight = awaitingRating.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (awaitingRating.isNotEmpty()) {
                    Text(
                        text = "Требуют вашего подтверждения и оценки (1–5)",
                        style = MaterialTheme.typography.titleMedium,
                        color = KaznuNavy
                    )
                }
            }
        }

        items(awaitingRating, key = { "rate_${it.id}_${it.ticketNumber}" }) { ticket ->
            Box(modifier = Modifier.widthIn(max = 620.dp)) {
                TicketSummaryCard(
                    ticket = ticket,
                    onClick = { onOpenTicket(ticket) },
                    highlightActionLabel = "Нажмите, чтобы оценить работу (1–5) и закрыть заявку"
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth()) {
                Text(
                    text = "Последние обращения кампуса КазНУ",
                    style = MaterialTheme.typography.titleMedium,
                    color = KaznuNavy
                )
            }
        }

        items(tickets.take(6), key = { "recent_${it.id}_${it.ticketNumber}" }) { ticket ->
            Box(modifier = Modifier.widthIn(max = 620.dp)) {
                TicketSummaryCard(
                    ticket = ticket,
                    onClick = { onOpenTicket(ticket) }
                )
            }
        }
    }
}

@Composable
private fun HomeStatBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (highlight) KaznuGoldSoft else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (highlight) KaznuGold else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = KaznuNavy,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SubmitTicketTab(
    session: UserSession,
    initialType: TicketType,
    nextNumberPreview: String,
    onCreateCameraFile: () -> File,
    onCopyGalleryUri: (Uri, (String) -> Unit) -> Unit,
    onMessage: (String) -> Unit,
    onSubmitTicket: (
        type: TicketType,
        title: String,
        category: String,
        description: String,
        location: String,
        proposedSolution: String,
        expectedEffect: String,
        photoUri: String
    ) -> Boolean
) {
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TicketCategory.CLASSROOMS.labelRu) }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var proposedSolution by remember { mutableStateOf("") }
    var expectedEffect by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf("") }
    val currentDateTime = remember { KaznuSeedData.formatTimestamp() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Автозаполненные метаданные обращения
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = KaznuGoldSoft,
                border = BorderStroke(1.dp, KaznuGold)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Автоматическая регистрация: $nextNumberPreview",
                        style = MaterialTheme.typography.titleSmall,
                        color = KaznuNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Дата и время: $currentDateTime • Автор: ${session.fullName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = KaznuNavyDark
                    )
                }
            }

            // Переключатель типа обращения
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TicketType.entries.forEach { t ->
                    val active = selectedType == t
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_type_${t.name}")
                            .clickable { selectedType = t },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) KaznuNavy else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (active) KaznuNavy else MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (t == TicketType.PROBLEM) Icons.Default.ReportProblem else Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = if (active) KaznuGold else KaznuNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (t == TicketType.PROBLEM) "Сообщить о проблеме" else "Kaizen-предложение",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) KaznuWhite else KaznuNavy,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Наименование *") },
                placeholder = {
                    Text(
                        if (selectedType == TicketType.PROBLEM) "Например: Не работает проектор в ауд. 215"
                        else "Например: QR-коды с расписанием у аудиторий"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_title_input")
            )

            Text("Категория:", style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TicketCategory.allLabels.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.testTag("submit_cat_$cat")
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание *") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_desc_input")
            )

            val locLabel = if (selectedType == TicketType.PROBLEM) {
                "Место возникновения (корпус и аудитория КазНУ) *"
            } else {
                "Место внедрения (при необходимости)"
            }
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(locLabel) },
                placeholder = { Text("Например: ГУК, ауд. 215") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_location_input")
            )

            // Быстрые подсказки корпусов КазНУ
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KaznuSeedData.campusLocations.take(4).forEach { hint ->
                    Surface(
                        modifier = Modifier.clickable { location = hint },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            val solLabel = if (selectedType == TicketType.KAIZEN) {
                "Способ решения *"
            } else {
                "Способ решения (по желанию)"
            }
            OutlinedTextField(
                value = proposedSolution,
                onValueChange = { proposedSolution = it },
                label = { Text(solLabel) },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_solution_input")
            )

            if (selectedType == TicketType.KAIZEN) {
                OutlinedTextField(
                    value = expectedEffect,
                    onValueChange = { expectedEffect = it },
                    label = { Text("Ожидаемый эффект *") },
                    placeholder = { Text("Например: Экономия времени студентов и повышение качества обучения") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_effect_input")
                )
            }

            PhotoAttachmentSelector(
                label = if (selectedType == TicketType.PROBLEM) "Фотография (по желанию)" else "Фотография / эскиз (при необходимости)",
                currentPhotoUri = photoUri,
                onPhotoSelected = { photoUri = it },
                onCreateCameraFile = onCreateCameraFile,
                onCopyGalleryUri = onCopyGalleryUri,
                onPermissionDenied = onMessage,
                tagPrefix = "submit_photo"
            )

            Button(
                onClick = {
                    val ok = onSubmitTicket(
                        selectedType,
                        title,
                        category,
                        description,
                        location,
                        proposedSolution,
                        expectedEffect,
                        photoUri
                    )
                    if (ok) {
                        title = ""
                        description = ""
                        location = ""
                        proposedSolution = ""
                        expectedEffect = ""
                        photoUri = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_ticket_button"),
                colors = ButtonDefaults.buttonColors(containerColor = KaznuNavy, contentColor = KaznuWhite),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Отправить обращение", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun MyTicketsTab(
    tickets: List<KaizenTicket>,
    onOpenTicket: (KaizenTicket) -> Unit
) {
    var filterMode by remember { mutableStateOf("ALL") } // ALL, PROBLEM, KAIZEN, NEED_RATING
    val filtered = remember(tickets, filterMode) {
        when (filterMode) {
            "PROBLEM" -> tickets.filter { it.ticketTypeEnum == TicketType.PROBLEM }
            "KAIZEN" -> tickets.filter { it.ticketTypeEnum == TicketType.KAIZEN }
            "NEED_RATING" -> tickets.filter {
                it.statusEnum == TicketStatus.COMPLETED || it.statusEnum == TicketStatus.IMPLEMENTED
            }
            else -> tickets
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "ALL" to "Все (${tickets.size})",
                "NEED_RATING" to "На оценку",
                "PROBLEM" to "Проблемы",
                "KAIZEN" to "Kaizen"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = filterMode == key,
                    onClick = { filterMode = key },
                    label = { Text(label) },
                    modifier = Modifier.testTag("my_tickets_filter_$key")
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Обращений по выбранному фильтру пока нет",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(filtered, key = { "my_${it.id}_${it.ticketNumber}" }) { ticket ->
                    val needsAction = ticket.statusEnum == TicketStatus.COMPLETED ||
                        ticket.statusEnum == TicketStatus.IMPLEMENTED
                    Box(modifier = Modifier.widthIn(max = 620.dp)) {
                        TicketSummaryCard(
                            ticket = ticket,
                            onClick = { onOpenTicket(ticket) },
                            highlightActionLabel = if (needsAction) {
                                "Ожидает подтверждения и оценки (1–5)"
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UserNotificationsAndProfileTab(
    session: UserSession,
    customLogoPath: String?,
    notifications: List<AppNotification>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenBranding: () -> Unit,
    onSwitchCloudRole: (UserRole) -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 620.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Карточка профиля
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, KaznuGold)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KaznuLogoImage(customLogoPath = customLogoPath, size = 56.dp)
                            Column {
                                Text(session.fullName, style = MaterialTheme.typography.titleMedium, color = KaznuNavy)
                                Text(session.department, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "${session.email} • ${session.role.shortLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KaznuRoyalBlue
                                )
                            }
                        }

                        if (session.isCloudAuthenticated) {
                            HorizontalDivider()
                            Text("Режим интерфейса (Cloud):", style = MaterialTheme.typography.labelMedium, color = KaznuNavy)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                UserRole.entries.forEach { r ->
                                    FilterChip(
                                        selected = session.role == r,
                                        onClick = { onSwitchCloudRole(r) },
                                        label = { Text(r.shortLabel) }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenBranding,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("profile_branding_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Брендирование", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onLogout,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("logout_button"),
                                border = BorderStroke(1.dp, StatusDanger),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Выйти", color = StatusDanger, maxLines = 1)
                            }
                        }
                    }
                }

                // Заголовок уведомлений
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = KaznuNavy)
                        Text("Уведомления", style = MaterialTheme.typography.titleMedium, color = KaznuNavy)
                    }
                    if (notifications.any { !it.readFlag }) {
                        TextButton(onClick = onMarkAllRead) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Прочитать все")
                        }
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                Text(
                    text = "Новых уведомлений нет",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(notifications, key = { "${it.id}_${it.ticketNumber}_${it.title}" }) { notif ->
                Surface(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .clickable { onMarkRead(notif.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (notif.readFlag) MaterialTheme.colorScheme.surface else KaznuGoldSoft,
                    border = BorderStroke(1.dp, if (notif.readFlag) MaterialTheme.colorScheme.outline else KaznuGold)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (notif.readFlag) MaterialTheme.colorScheme.outline else StatusSuccess)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                                Text(notif.displayTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(notif.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
