package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.model.KaznuSeedData
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.ui.components.KaznuLogoImage
import com.example.ui.components.TicketSummaryCard
import com.example.ui.theme.KaznuGold
import com.example.ui.theme.KaznuNavy
import com.example.ui.theme.KaznuRoyalBlue
import com.example.ui.theme.StatusDanger

@Composable
fun StaffAssignedTab(
    session: UserSession,
    tickets: List<KaizenTicket>,
    onOpenTicket: (KaizenTicket) -> Unit
) {
    var showAllStaff by remember { mutableStateOf(false) }
    val assigned = remember(tickets, session, showAllStaff) {
        tickets.filter { t ->
            val st = t.statusEnum
            val isAssignedStage = st == TicketStatus.ASSIGNED ||
                st == TicketStatus.APPROVED ||
                st == TicketStatus.PLANNED ||
                st == TicketStatus.RETURNED_FOR_REVISION
            val matchesMe = session.isCloudAuthenticated || showAllStaff ||
                t.executorId.isBlank() || t.executorId == session.staffMemberId
            isAssignedStage && matchesMe
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!session.isCloudAuthenticated) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Показать задачи всех служб КазНУ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Switch(
                    checked = showAllStaff,
                    onCheckedChange = { showAllStaff = it },
                    modifier = Modifier.testTag("staff_show_all_switch")
                )
            }
        }

        if (assigned.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Assignment, contentDescription = null, tint = KaznuNavy, modifier = Modifier.size(46.dp))
                    Text("Новых назначенных задач пока нет", style = MaterialTheme.typography.titleMedium, color = KaznuNavy)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(assigned, key = { "stf_ass_${it.id}_${it.ticketNumber}" }) { ticket ->
                    Box(modifier = Modifier.widthIn(max = 620.dp)) {
                        TicketSummaryCard(
                            ticket = ticket,
                            onClick = { onOpenTicket(ticket) },
                            highlightActionLabel = "Нажмите, чтобы принять задачу в работу"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StaffInProgressTab(
    session: UserSession,
    tickets: List<KaizenTicket>,
    onOpenTicket: (KaizenTicket) -> Unit
) {
    var showAllStaff by remember { mutableStateOf(false) }
    val inWork = remember(tickets, session, showAllStaff) {
        tickets.filter { t ->
            val st = t.statusEnum
            val isWorkStage = st == TicketStatus.IN_PROGRESS ||
                st == TicketStatus.IMPLEMENTING ||
                st == TicketStatus.ON_VERIFICATION
            val matchesMe = session.isCloudAuthenticated || showAllStaff ||
                t.executorId == session.staffMemberId
            isWorkStage && matchesMe
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!session.isCloudAuthenticated) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Показать задачи всех сотрудников",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Switch(
                    checked = showAllStaff,
                    onCheckedChange = { showAllStaff = it }
                )
            }
        }

        if (inWork.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = KaznuRoyalBlue, modifier = Modifier.size(46.dp))
                    Text("Нет активных задач в работе", style = MaterialTheme.typography.titleMedium, color = KaznuNavy)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(inWork, key = { "stf_work_${it.id}_${it.ticketNumber}" }) { ticket ->
                    Box(modifier = Modifier.widthIn(max = 620.dp)) {
                        TicketSummaryCard(
                            ticket = ticket,
                            onClick = { onOpenTicket(ticket) },
                            highlightActionLabel = if (ticket.statusEnum == TicketStatus.ON_VERIFICATION) {
                                "Отчёт отправлен • Ожидает проверки администратора"
                            } else {
                                "Прикрепите фото «до/после», отчёт или причину задержки"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StaffProfileTab(
    session: UserSession,
    customLogoPath: String?,
    tickets: List<KaizenTicket>,
    onOpenBranding: () -> Unit,
    onSwitchCloudRole: (UserRole) -> Unit,
    onLogout: () -> Unit
) {
    val myStaff = KaznuSeedData.staffMembers.firstOrNull { it.id == session.staffMemberId }
    val myTickets = tickets.filter { session.isCloudAuthenticated || it.executorId == session.staffMemberId }
    val completed = myTickets.count { it.statusEnum.isCompletedOutcome }
    val active = myTickets.count { !it.statusEnum.isTerminal && !it.statusEnum.isCompletedOutcome }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier.widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, KaznuGold)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KaznuLogoImage(customLogoPath = customLogoPath, size = 56.dp)
                        Column {
                            Text(
                                text = myStaff?.fullDisplay ?: session.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = KaznuNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(session.department, style = MaterialTheme.typography.bodySmall)
                            Text(session.email, style = MaterialTheme.typography.labelSmall, color = KaznuRoyalBlue)
                        }
                    }

                    HorizontalDivider()

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(active.toString(), style = MaterialTheme.typography.headlineSmall, color = KaznuNavy, fontWeight = FontWeight.Bold)
                            Text("В работе", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(completed.toString(), style = MaterialTheme.typography.headlineSmall, color = KaznuGold, fontWeight = FontWeight.Bold)
                            Text("Выполнено", style = MaterialTheme.typography.labelSmall)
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
                                .testTag("staff_branding_btn"),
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
