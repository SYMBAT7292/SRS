package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.KaizenTicket
import com.example.data.model.KaznuSeedData
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.data.model.TicketType
import com.example.data.model.UserRole
import com.example.ui.theme.KaznuGold
import com.example.ui.theme.KaznuGoldSoft
import com.example.ui.theme.KaznuNavy
import com.example.ui.theme.KaznuNavyDark
import com.example.ui.theme.KaznuRoyalBlue
import com.example.ui.theme.KaznuWhite
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoBg
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.StatusPurpleBg
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import java.io.File

@Composable
fun KaznuLogoImage(
    customLogoPath: String?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = KaznuWhite,
        border = BorderStroke(1.5.dp, KaznuGold),
        shadowElevation = 2.dp
    ) {
        if (!customLogoPath.isNullOrBlank() && File(customLogoPath).exists()) {
            AsyncImage(
                model = File(customLogoPath),
                contentDescription = "Логотип КазНУ им. аль-Фараби",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_kaznu_logo),
                contentDescription = "Логотип КазНУ им. аль-Фараби",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaznuTopAppBar(
    customLogoPath: String?,
    role: UserRole,
    isCloudMode: Boolean,
    onOpenBranding: () -> Unit,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    overrideTitle: String? = null
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = KaznuNavy,
            titleContentColor = KaznuWhite,
            actionIconContentColor = KaznuGold,
            navigationIconContentColor = KaznuWhite
        ),
        navigationIcon = {
            if (showBack && onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад"
                    )
                }
            } else {
                Box(modifier = Modifier.padding(start = 12.dp, end = 4.dp)) {
                    KaznuLogoImage(customLogoPath = customLogoPath, size = 38.dp)
                }
            }
        },
        title = {
            Column {
                Text(
                    text = overrideTitle ?: "Al-Farabi Kaizen Hub",
                    style = MaterialTheme.typography.titleMedium,
                    color = KaznuWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = role.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = KaznuGold
                    )
                    Text(
                        text = if (isCloudMode) "• Облако Firestore" else "• Демо-режим КазНУ",
                        style = MaterialTheme.typography.labelSmall,
                        color = KaznuWhite.copy(alpha = 0.78f)
                    )
                }
            }
        },
        actions = {
            if (!showBack) {
                IconButton(
                    onClick = onOpenBranding,
                    modifier = Modifier.testTag("open_branding_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Настройки / Брендирование КазНУ",
                        tint = KaznuGold
                    )
                }
            }
        }
    )
}

@Composable
fun StatusBadge(status: TicketStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        TicketStatus.NEW -> StatusInfoBg to StatusInfo
        TicketStatus.UNDER_REVIEW -> StatusPurpleBg to StatusPurple
        TicketStatus.ASSIGNED, TicketStatus.PLANNED -> KaznuGoldSoft to KaznuNavyDark
        TicketStatus.IN_PROGRESS, TicketStatus.IMPLEMENTING -> StatusWarningBg to StatusWarning
        TicketStatus.ON_VERIFICATION -> StatusPurpleBg to StatusPurple
        TicketStatus.COMPLETED, TicketStatus.CLOSED, TicketStatus.IMPLEMENTED, TicketStatus.APPROVED ->
            StatusSuccessBg to StatusSuccess
        TicketStatus.RETURNED_FOR_REVISION -> StatusWarningBg to StatusDanger
        TicketStatus.REJECTED -> StatusDangerBg to StatusDanger
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.5.dp, fg.copy(alpha = 0.25f))
    ) {
        Text(
            text = status.labelRu,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PriorityBadge(priority: TicketPriority, modifier: Modifier = Modifier) {
    val (bg, fg) = when (priority) {
        TicketPriority.LOW -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        TicketPriority.MEDIUM -> StatusInfoBg to StatusInfo
        TicketPriority.HIGH -> StatusWarningBg to StatusWarning
        TicketPriority.CRITICAL -> StatusDangerBg to StatusDanger
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = "Приоритет: ${priority.labelRu}",
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TicketPhotoImage(
    photoUri: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (photoUri.isBlank()) return
    val rounded = modifier.clip(RoundedCornerShape(12.dp))
    when (photoUri) {
        "drawable:projector" -> Image(
            painter = painterResource(id = R.drawable.img_demo_projector),
            contentDescription = contentDescription,
            modifier = rounded,
            contentScale = ContentScale.Crop
        )
        "drawable:qr" -> Image(
            painter = painterResource(id = R.drawable.img_demo_qr_schedule),
            contentDescription = contentDescription,
            modifier = rounded,
            contentScale = ContentScale.Crop
        )
        "drawable:library" -> Image(
            painter = painterResource(id = R.drawable.img_demo_library_wifi),
            contentDescription = contentDescription,
            modifier = rounded,
            contentScale = ContentScale.Crop
        )
        else -> AsyncImage(
            model = Uri.parse(photoUri),
            contentDescription = contentDescription,
            modifier = rounded,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun TicketSummaryCard(
    ticket: KaizenTicket,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlightActionLabel: String? = null
) {
    val isKaizen = ticket.ticketTypeEnum == TicketType.KAIZEN
    val overdue = ticket.isOverdue()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ticket_card_${ticket.ticketNumber}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (overdue) 1.5.dp else 1.dp,
            color = if (overdue) StatusDanger.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (isKaizen) KaznuGoldSoft else StatusInfoBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isKaizen) Icons.Default.Lightbulb else Icons.Default.ReportProblem,
                                contentDescription = null,
                                tint = if (isKaizen) KaznuNavy else KaznuRoyalBlue,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = ticket.ticketNumber,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = KaznuNavy
                            )
                        }
                    }
                    Text(
                        text = ticket.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(status = ticket.statusEnum)
            }

            Text(
                text = ticket.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = ticket.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (ticket.location.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = KaznuRoyalBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = ticket.location,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${ticket.displayDateTime} • ${ticket.authorName.substringBefore(" ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (ticket.rating > 0L) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Оценка",
                            tint = KaznuGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${ticket.rating}/5",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = KaznuNavy
                        )
                    }
                }
            }

            if (ticket.executorName.isNotBlank() || overdue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (ticket.executorName.isNotBlank()) {
                        Text(
                            text = "Исп.: ${ticket.executorName.substringBefore("—").trim()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = KaznuRoyalBlue
                        )
                    }
                    if (ticket.deadlineEpochMs > 0L) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (overdue) StatusDanger else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (overdue) {
                                    "Просрочено (${KaznuSeedData.formatDateOnly(ticket.deadlineEpochMs)})"
                                } else {
                                    "Срок: ${KaznuSeedData.formatDateOnly(ticket.deadlineEpochMs)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (overdue) StatusDanger else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (overdue) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            if (!highlightActionLabel.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(KaznuNavy.copy(alpha = 0.08f), KaznuGold.copy(alpha = 0.14f))
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = highlightActionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = KaznuNavy,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun PhotoAttachmentSelector(
    label: String,
    currentPhotoUri: String,
    onPhotoSelected: (String) -> Unit,
    onCreateCameraFile: () -> File,
    onCopyGalleryUri: (Uri, (String) -> Unit) -> Unit,
    onPermissionDenied: (String) -> Unit,
    tagPrefix: String
) {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onPhotoSelected(uri.toString())
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = onCreateCameraFile()
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onPermissionDenied("Доступ к камере отклонён. Выберите фото из галереи или демо-набора.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onCopyGalleryUri(uri) { saved -> onPhotoSelected(saved) }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        val file = onCreateCameraFile()
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        pendingCameraUri = uri
                        takePictureLauncher.launch(uri)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${tagPrefix}_camera_btn")
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Камера", maxLines = 1)
            }

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${tagPrefix}_gallery_btn")
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Галерея", maxLines = 1)
            }
        }

        // Быстрый выбор готовых демо-фото КазНУ для защиты
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Collections,
                contentDescription = null,
                tint = KaznuRoyalBlue,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Демо-фото:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            listOf(
                "drawable:projector" to "Проектор",
                "drawable:qr" to "QR-табличка",
                "drawable:library" to "Библиотека"
            ).forEach { (key, title) ->
                val selected = currentPhotoUri == key
                Surface(
                    modifier = Modifier
                        .testTag("${tagPrefix}_demo_$key")
                        .clickable { onPhotoSelected(key) },
                    color = if (selected) KaznuNavy else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) KaznuWhite else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (currentPhotoUri.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            ) {
                TicketPhotoImage(
                    photoUri = currentPhotoUri,
                    contentDescription = "Прикреплённое фото",
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clickable { onPhotoSelected("") },
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Убрать",
                        style = MaterialTheme.typography.labelSmall,
                        color = KaznuWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
