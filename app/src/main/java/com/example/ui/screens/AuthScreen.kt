package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.firebase.GoogleAuthHelper
import com.example.data.model.KaznuSeedData
import com.example.data.model.UserRole
import com.example.ui.components.KaznuLogoImage
import com.example.ui.theme.KaznuGold
import com.example.ui.theme.KaznuGoldSoft
import com.example.ui.theme.KaznuNavy
import com.example.ui.theme.KaznuNavyDark
import com.example.ui.theme.KaznuRoyalBlue
import com.example.ui.theme.KaznuWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

@Composable
fun AuthScreen(
    customLogoPath: String?,
    onDemoLogin: (UserRole, String) -> Unit,
    onCredentialsLogin: (String, String) -> Boolean,
    onRegister: (String, String, String, String, UserRole) -> Boolean,
    onCloudAuthSuccess: (FirebaseUser, UserRole) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Вход, 1 = Регистрация
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.USER) }
    var selectedStaffId by remember { mutableStateOf("ahmetov") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(KaznuNavyDark, KaznuNavy, MaterialTheme.colorScheme.background)
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Шапка авторизации с логотипом КазНУ
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                KaznuLogoImage(customLogoPath = customLogoPath, size = 68.dp)
                Column {
                    Text(
                        text = "Al-Farabi Kaizen Hub",
                        style = MaterialTheme.typography.headlineSmall,
                        color = KaznuWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "КазНУ имени аль-Фараби",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KaznuGold
                    )
                    Text(
                        text = "Система улучшений и заявок кампуса",
                        style = MaterialTheme.typography.labelSmall,
                        color = KaznuWhite.copy(alpha = 0.85f)
                    )
                }
            }

            // Карточка Входа и Регистрации
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = KaznuNavy
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.testTag("auth_tab_login"),
                            text = { Text("Вход", fontWeight = FontWeight.SemiBold) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.testTag("auth_tab_register"),
                            text = { Text("Регистрация", fontWeight = FontWeight.SemiBold) }
                        )
                    }

                    AnimatedVisibility(visible = selectedTab == 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("ФИО *") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_fullname_input")
                            )
                            OutlinedTextField(
                                value = department,
                                onValueChange = { department = it },
                                label = { Text("Факультет / подразделение КазНУ") },
                                leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_department_input")
                            )
                            Text(
                                text = "Выберите роль:",
                                style = MaterialTheme.typography.titleSmall,
                                color = KaznuNavy
                            )
                            UserRole.entries.forEach { role ->
                                val isSelected = selectedRole == role
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("register_role_${role.name}")
                                        .clickable { selectedRole = role },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) KaznuGoldSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) KaznuGold else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Text(
                                        text = role.labelRu,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = KaznuNavyDark,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Логин / Email (например, student@kaznu.kz)") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Пароль") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Показать пароль"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    Button(
                        onClick = {
                            if (selectedTab == 0) {
                                onCredentialsLogin(email, password)
                            } else {
                                onRegister(fullName, department, email, password, selectedRole)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_submit_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KaznuNavy,
                            contentColor = KaznuWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (selectedTab == 0) "Войти в систему" else "Зарегистрироваться и войти",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                    // Облачный вход через Google (Firebase Firestore + Credential Manager)
                    OutlinedButton(
                        onClick = {
                            isGoogleLoading = true
                            GoogleAuthHelper.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isGoogleLoading = false
                                    Firebase.auth.currentUser?.let { user ->
                                        onCloudAuthSuccess(user, selectedRole)
                                    }
                                },
                                onAuthError = { msg ->
                                    isGoogleLoading = false
                                    onError(msg)
                                },
                                scope = scope,
                                onAuthCancelled = { isGoogleLoading = false }
                            )
                        },
                        enabled = !isGoogleLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_signin_button"),
                        border = BorderStroke(1.dp, KaznuRoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isGoogleLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = KaznuRoyalBlue
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = KaznuRoyalBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Войти через Google (Firebase Cloud)",
                                color = KaznuRoyalBlue,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Блок быстрого входа для демонстрации на защите
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, KaznuGold)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Быстрый демо-вход для защиты (8 примеров КазНУ)",
                        style = MaterialTheme.typography.titleSmall,
                        color = KaznuNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Мгновенный запуск без ввода пароля — все изменения синхронизируются между ролями.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { onDemoLogin(UserRole.USER, "") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("demo_login_user"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KaznuRoyalBlue,
                            contentColor = KaznuWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Войти как Студент (Пользователь)")
                    }

                    Button(
                        onClick = { onDemoLogin(UserRole.ADMIN, "") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("demo_login_admin"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KaznuNavy,
                            contentColor = KaznuGold
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Войти как Администратор")
                    }

                    // Выбор сотрудника для демо-входа персонала
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KaznuSeedData.staffMembers.forEach { staff ->
                            val selected = selectedStaffId == staff.id
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("demo_staff_pick_${staff.id}")
                                    .clickable { selectedStaffId = staff.id },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) KaznuGoldSoft else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (selected) KaznuGold else MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = staff.shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KaznuNavyDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onDemoLogin(UserRole.STAFF, selectedStaffId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("demo_login_staff"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KaznuGold,
                            contentColor = KaznuNavyDark
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Войти как Персонал (Исполнитель)")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
