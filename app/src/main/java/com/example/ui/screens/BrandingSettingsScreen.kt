package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserSession
import com.example.ui.components.KaznuLogoImage
import com.example.ui.components.KaznuTopAppBar
import com.example.ui.theme.KaznuGold
import com.example.ui.theme.KaznuNavy
import com.example.ui.theme.KaznuNavyDark
import com.example.ui.theme.KaznuRoyalBlue
import com.example.ui.theme.KaznuWhite

@Composable
fun BrandingSettingsScreen(
    session: UserSession,
    customLogoPath: String?,
    onLogoPicked: (Uri) -> Unit,
    onResetLogo: () -> Unit,
    onSeedOrResetData: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onLogoPicked(uri)
        }
    }

    Scaffold(
        topBar = {
            KaznuTopAppBar(
                customLogoPath = customLogoPath,
                role = session.role,
                isCloudMode = session.isCloudAuthenticated,
                onOpenBranding = {},
                showBack = true,
                onBack = onBack,
                overrideTitle = "Настройки / Брендирование"
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, KaznuGold)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Фирменный логотип КазНУ им. аль-Фараби",
                            style = MaterialTheme.typography.titleMedium,
                            color = KaznuNavy,
                            fontWeight = FontWeight.Bold
                        )
                        KaznuLogoImage(customLogoPath = customLogoPath, size = 112.dp)
                        Text(
                            text = if (customLogoPath != null) {
                                "Используется загруженный пользовательский логотип (сохранён в памяти устройства)"
                            } else {
                                "Используется встроенный фирменный логотип КазНУ"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = {
                                logoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("upload_custom_logo_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KaznuNavy,
                                contentColor = KaznuWhite
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Загрузить / заменить логотип КазНУ")
                        }

                        if (customLogoPath != null) {
                            OutlinedButton(
                                onClick = onResetLogo,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reset_default_logo_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Восстановить логотип по умолчанию")
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "База данных и демонстрация на защите",
                            style = MaterialTheme.typography.titleMedium,
                            color = KaznuNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (session.isCloudAuthenticated) {
                                "Активна синхронизация в реальном времени с Firebase Firestore. Вы можете загрузить 8 демонстрационных заявок КазНУ в своё облачное хранилище."
                            } else {
                                "Активен встроенный демо-режим с 8 предзаполненными заявками КазНУ. Вы можете сбросить тестовые данные к исходному виду в любой момент."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = KaznuNavy,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "#003366 Синий КазНУ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KaznuWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                color = KaznuGold,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "#D4AF37 Золотой акцент",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KaznuNavyDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onSeedOrResetData,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("seed_or_reset_demo_btn"),
                            border = BorderStroke(1.dp, KaznuRoyalBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (session.isCloudAuthenticated) {
                                    "Загрузить 8 демо-заявок КазНУ в Firestore"
                                } else {
                                    "Сбросить демо-данные КазНУ (8 примеров)"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
