package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.KaizenTicket
import com.example.data.model.KpiSummary
import com.example.data.model.TicketStatus
import com.example.data.model.TicketType
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.ui.components.KaznuLogoImage
import com.example.ui.components.TicketSummaryCard
import com.example.ui.theme.KaznuGold
import com.example.ui.theme.KaznuGoldSoft
import com.example.ui.theme.KaznuNavy
import com.example.ui.theme.KaznuRoyalBlue
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import java.util.Locale

@Composable
fun AdminProblemsTab(
    tickets: List<KaizenTicket>,
    onOpenTicket: (KaizenTicket) -> Unit
) {
    val problems = remember(tickets) { tickets.filter { it.ticketTypeEnum == TicketType.PROBLEM } }
    var filter by remember { mutableStateOf("ALL") } // ALL, NEW, ACTIVE, OVERDUE
    val filtered = remember(problems, filter) {
        when (filter) {
            "NEW" -> problems.filter { it.statusEnum == TicketStatus.NEW || it.statusEnum == TicketStatus.UNDER_REVIEW }
            "ACTIVE" -> problems.filter { !it.statusEnum.isTerminal && !it.statusEnum.isCompletedOutcome }
            "OVERDUE" -> problems.filter { it.isOverdue() }
            else -> problems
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
                "ALL" to "Все (${problems.size})",
                "NEW" to "Новые",
                "ACTIVE" to "Активные",
                "OVERDUE" to "Просроченные"
            ).forEach { (k, label) ->
                FilterChip(
                    selected = filter == k,
                    onClick = { filter = k },
                    label = { Text(label) },
                    modifier = Modifier.testTag("admin_prob_filter_$k")
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Нет проблем по выбранному фильтру", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(filtered, key = { "adm_prob_${it.id}_${it.ticketNumber}" }) { ticket ->
                    val needsAssign = ticket.statusEnum == TicketStatus.NEW || ticket.statusEnum == TicketStatus.UNDER_REVIEW
                    Box(modifier = Modifier.widthIn(max = 620.dp)) {
                        TicketSummaryCard(
                            ticket = ticket,
                            onClick = { onOpenTicket(ticket) },
                            highlightActionLabel = if (needsAssign) {
                                "Нажмите, чтобы назначить приоритет, исполнителя и срок"
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminKaizenTab(
    tickets: List<KaizenTicket>,
    onOpenTicket: (KaizenTicket) -> Unit
) {
    val kaizens = remember(tickets) { tickets.filter { it.ticketTypeEnum == TicketType.KAIZEN } }
    if (kaizens.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Kaizen-предложений пока нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(kaizens, key = { "adm_kz_${it.id}_${it.ticketNumber}" }) { ticket ->
                Box(modifier = Modifier.widthIn(max = 620.dp)) {
                    TicketSummaryCard(
                        ticket = ticket,
                        onClick = { onOpenTicket(ticket) },
                        highlightActionLabel = if (ticket.statusEnum == TicketStatus.NEW || ticket.statusEnum == TicketStatus.UNDER_REVIEW) {
                            "Нажмите для оценки целесообразности, одобрения или отклонения"
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
fun AdminVerificationTab(
    tickets: List<KaizenTicket>,
    onOpenTicket: (KaizenTicket) -> Unit
) {
    val pending = remember(tickets) {
        tickets.filter { it.statusEnum == TicketStatus.ON_VERIFICATION }
    }
    if (pending.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = KaznuNavy, modifier = Modifier.size(48.dp))
                Text(
                    text = "Нет отчётов на проверке",
                    style = MaterialTheme.typography.titleMedium,
                    color = KaznuNavy
                )
                Text(
                    text = "Когда исполнители завершат задачи и прикрепят фото «до/после», они появятся здесь.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(pending, key = { "adm_ver_${it.id}_${it.ticketNumber}" }) { ticket ->
                Box(modifier = Modifier.widthIn(max = 620.dp)) {
                    TicketSummaryCard(
                        ticket = ticket,
                        onClick = { onOpenTicket(ticket) },
                        highlightActionLabel = "Проверить фотоотчёт «до/после» и подтвердить выполнение"
                    )
                }
            }
        }
    }
}

@Composable
fun AdminKpiAndStaffTab(
    session: UserSession,
    customLogoPath: String?,
    kpi: KpiSummary,
    onOpenBranding: () -> Unit,
    onSwitchCloudRole: (UserRole) -> Unit,
    onLogout: () -> Unit
) {
    val avgRatingText = kpi.averageRating?.let {
        String.format(Locale.US, "%.2f / 5", it)
    } ?: "нет данных"

    val completionRateText = kpi.completionRatePercent?.let {
        String.format(Locale.US, "%.1f%%", it)
    } ?: "нет данных"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 620.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Аналитика KPI КазНУ",
                    style = MaterialTheme.typography.titleLarge,
                    color = KaznuNavy,
                    fontWeight = FontWeight.Bold
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Всего обращений", kpi.totalCount.toString(), KaznuNavy, Modifier.weight(1f))
                    KpiCard("Выполнено / Внедрено", kpi.completedCount.toString(), StatusSuccess, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("В работе в срок", kpi.inProgressOnTimeCount.toString(), KaznuRoyalBlue, Modifier.weight(1f))
                    KpiCard("Просрочено", kpi.overdueCount.toString(), StatusDanger, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        title = "Средняя оценка (${kpi.ratedCount})",
                        value = avgRatingText,
                        accent = KaznuGold,
                        modifier = Modifier.weight(1f),
                        showStar = kpi.averageRating != null
                    )
                    KpiCard(
                        title = "Доля выполненных",
                        value = completionRateText,
                        accent = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Сотрудники КазНУ (персонал)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Персонал КазНУ и нагрузка",
                            style = MaterialTheme.typography.titleMedium,
                            color = KaznuNavy
                        )
                        kpi.staffStats.forEach { stat ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = KaznuRoyalBlue, modifier = Modifier.size(16.dp))
                                        Text(stat.staff.fullDisplay, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                    Text(
                                        text = "Всего: ${stat.totalAssigned}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KaznuNavy
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Вып.: ${stat.completedCount}", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                                    Text("В работе: ${stat.inWorkCount}", style = MaterialTheme.typography.labelSmall, color = StatusWarning)
                                    Text("Просрочено: ${stat.overdueCount}", style = MaterialTheme.typography.labelSmall, color = StatusDanger)
                                }
                                val progress = if (stat.totalAssigned > 0) {
                                    stat.completedCount.toFloat() / stat.totalAssigned.toFloat()
                                } else 0f
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp),
                                    color = KaznuGold,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }

                // История операций по системе
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "История операций (последние события)",
                            style = MaterialTheme.typography.titleMedium,
                            color = KaznuNavy
                        )
                        if (kpi.recentHistory.isEmpty()) {
                            Text("Операций пока нет", style = MaterialTheme.typography.bodySmall)
                        } else {
                            kpi.recentHistory.take(10).forEach { entry ->
                                Text(
                                    text = "• $entry",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Профиль администратора и выход
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, KaznuGold)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            KaznuLogoImage(customLogoPath = customLogoPath, size = 48.dp)
                            Column {
                                Text(session.fullName, style = MaterialTheme.typography.titleSmall, color = KaznuNavy)
                                Text(session.department, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (session.isCloudAuthenticated) {
                            HorizontalDivider()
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
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onOpenBranding,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_branding_btn"),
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
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    showStar: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (showStar) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = KaznuGold, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
