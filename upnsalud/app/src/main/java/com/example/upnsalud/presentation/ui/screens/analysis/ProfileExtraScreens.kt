package com.example.upnsalud.presentation.ui.screens.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upnsalud.domain.model.Gender
import com.example.upnsalud.domain.validation.ProfileValidator
import com.example.upnsalud.ui.theme.*
import com.example.upnsalud.presentation.ui.components.*
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.ui.theme.UpnMuted
import com.example.upnsalud.ui.theme.UpnSoft
import com.example.upnsalud.ui.theme.UpnYellow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun EditProfileScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val user = state.user

    var name by remember(user.name) { mutableStateOf(user.name) }
    var cycle by remember(user.cycle) { mutableStateOf(user.cycle) }
    var age by remember(user.age) { mutableStateOf(user.age) }
    var weight by remember(user.weight) { mutableStateOf(user.weight) }
    var height by remember(user.height) { mutableStateOf(user.height) }
    var selectedGender by remember(user.gender) { mutableStateOf(user.gender) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Editar perfil",
                subtitle = "Actualiza tu información personal."
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(UpnSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarEmojiForGender(selectedGender),
                    fontSize = 44.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            UpnTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "Nombre completo",
                label = "Nombre",
                imeAction = ImeAction.Next
            )

            Spacer(modifier = Modifier.height(10.dp))

            UpnTextField(
                value = user.email,
                onValueChange = {},
                placeholder = "Correo electrónico",
                label = "Correo electrónico",
                enabled = false
            )

            Spacer(modifier = Modifier.height(10.dp))

            UpnTextField(
                value = user.career,
                onValueChange = {},
                placeholder = "Carrera",
                label = "Carrera",
                enabled = false
            )

            Spacer(modifier = Modifier.height(10.dp))

            DialogPickerRow(
                emoji = "📊",
                title = "Ciclo",
                value = cycle.ifBlank { "Selecciona tu ciclo" },
                options = (1..10).map { "Ciclo $it" },
                onSelected = {
                    cycle = it
                    errorMessage = ""
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            DialogPickerRow(
                emoji = "🗓",
                title = "Edad",
                value = age.ifBlank { "Selecciona tu edad" },
                options = (16..35).map { "$it años" },
                onSelected = {
                    age = it
                    errorMessage = ""
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UpnTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    placeholder = "Peso",
                    label = "Peso",
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                    modifier = Modifier.weight(1f),
                    suffix = {
                        Text("kg", color = UpnMuted, fontSize = 14.sp)
                    }
                )

                UpnTextField(
                    value = height,
                    onValueChange = { height = it },
                    placeholder = "Altura",
                    label = "Altura",
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    modifier = Modifier.weight(1f),
                    suffix = {
                        Text("cm", color = UpnMuted, fontSize = 14.sp)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Género",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GenderOptionCard(
                    label = "Hombre",
                    emoji = "👨",
                    selected = selectedGender == Gender.MALE,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedGender = Gender.MALE }
                )
                GenderOptionCard(
                    label = "Mujer",
                    emoji = "👩",
                    selected = selectedGender == Gender.FEMALE,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedGender = Gender.FEMALE }
                )
                GenderOptionCard(
                    label = "Otro",
                    emoji = "🧑",
                    selected = selectedGender == Gender.OTHER,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedGender = Gender.OTHER }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (errorMessage.isNotBlank()) {
                UpnCardBox(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = errorMessage,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color.Red
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            UpnPrimaryButton(
                text = "Guardar cambios",
                onClick = {
                    errorMessage = when {
                        name.isBlank() -> "Ingresa tu nombre completo."
                        !ProfileValidator.isCycleValid(cycle) -> "Selecciona tu ciclo académico."
                        !ProfileValidator.isAgeValid(age) -> "Selecciona una edad válida."
                        !ProfileValidator.isWeightValid(weight) -> "Ingresa un peso válido entre 30 y 200 kg."
                        !ProfileValidator.isHeightValid(height) -> "Ingresa una altura válida entre 120 y 220 cm."
                        selectedGender == Gender.UNSPECIFIED -> "Selecciona tu género."
                        else -> ""
                    }

                    if (errorMessage.isNotBlank()) {
                        return@UpnPrimaryButton
                    }

                    viewModel.updateProfile(
                        name = name,
                        cycle = cycle,
                        gender = selectedGender,
                        age = age,
                        weight = weight,
                        height = height
                    )

                    showSuccessDialog = true
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    text = "Perfil actualizado",
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Text("Tus datos se actualizaron correctamente.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onBack()
                    }
                ) {
                    Text(
                        text = "Aceptar",
                        color = UpnYellow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
fun AccountSettingsScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val settings = state.accountSettings

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Ajustes de cuenta",
                subtitle = "Configura seguridad, privacidad y preferencias."
            )

            Spacer(modifier = Modifier.height(20.dp))

            SettingsRow(
                emoji = "🔔",
                title = "Notificaciones",
                subtitle = if (settings.notificationsEnabled)
                    "Alertas activadas"
                else
                    "Alertas desactivadas",
                checked = settings.notificationsEnabled,
                onCheckedChange = {
                    viewModel.updateNotifications(it)
                }
            )

            SettingsRow(
                emoji = "🔐",
                title = "Acceso seguro",
                subtitle = if (settings.biometricEnabled)
                    "Biometría activada"
                else
                    "Biometría desactivada",
                checked = settings.biometricEnabled,
                onCheckedChange = {
                    viewModel.updateBiometric(it)
                }
            )

            SettingsRow(
                emoji = "🛡",
                title = "Perfil privado",
                subtitle = if (settings.privateProfileEnabled)
                    "Tu información está protegida"
                else
                    "Perfil visible",
                checked = settings.privateProfileEnabled,
                onCheckedChange = {
                    viewModel.updatePrivateProfile(it)
                }
            )

            Spacer(modifier = Modifier.height(22.dp))

            UpnCardBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(interactionSource = null, indication = null) {
                        onChangePassword()
                    }
            ) {
                Text(
                    text = "Cambiar contraseña",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Actualiza tu contraseña de acceso a la aplicación.",
                    fontSize = 13.sp,
                    color = UpnMuted,
                    lineHeight = 19.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            UpnCardBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(interactionSource = null, indication = null) {
                        showLogoutDialog = true
                    }
            ) {
                Text(
                    text = "Cerrar sesión",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = UpnBlack
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Salir de tu cuenta en este dispositivo.",
                    fontSize = 13.sp,
                    color = UpnMuted,
                    lineHeight = 19.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            UpnCardBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(interactionSource = null, indication = null) {
                        showDeleteAccountDialog = true
                    }
            ) {
                Text(
                    text = "Eliminar cuenta",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Red
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Eliminará tu cuenta de acceso de AWS Cognito. Esta acción no se puede deshacer.",
                    fontSize = 13.sp,
                    color = UpnMuted,
                    lineHeight = 19.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            UpnPrimaryButton(
                text = "Volver",
                onClick = onBack
            )

            Spacer(modifier = Modifier.height(20.dp))
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text("Cerrar sesión")
            },
            text = {
                Text("¿Estás seguro de que deseas cerrar sesión?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Cerrar sesión",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteAccountDialog = false
            },
            title = {
                Text("Eliminar cuenta")
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar tu cuenta? " +
                            "Esta acción eliminará tu usuario de AWS Cognito y no se podrá deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteAccountDialog = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun CloudSyncScreen(
    viewModel: UpnViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val syncEnabled = state.accountSettings.cloudSyncEnabled
    var isSyncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf("") }

    UpnDetailScreen(onBack = onBack) {
            UpnTitle(
                title = "Sincronización\nen la nube",
                subtitle = "Tus datos están preparados para AWS."
            )

            Spacer(modifier = Modifier.height(30.dp))

            UpnCardBox(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("☁", fontSize = 78.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (syncEnabled) "Conectado a AWS" else "Sincronización pausada",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (syncEnabled)
                            "Estado: los hábitos se guardan en la nube"
                        else
                            "Estado: los hábitos solo se guardarán localmente",
                        fontSize = 14.sp,
                        color = UpnMuted
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sincronización automática",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )

                            Text(
                                text = "Guardar cambios en AWS",
                                fontSize = 13.sp,
                                color = UpnMuted
                            )
                        }

                        Switch(
                            checked = syncEnabled,
                            onCheckedChange = {
                                viewModel.updateCloudSync(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = UpnYellow,
                                checkedThumbColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            UpnPrimaryButton(
                text = when {
                    isSyncing -> "Sincronizando..."
                    syncEnabled -> "Sincronizar ahora"
                    else -> "Activar sincronización"
                },
                onClick = {
                    if (!syncEnabled) {
                        viewModel.updateCloudSync(true)
                        syncMessage = "Sincronización activada. Si hay datos pendientes, se subirán cuando haya conexión."
                    } else if (!isSyncing) {
                        isSyncing = true

                        viewModel.syncPendingHabitsNow(
                            onSuccess = { count ->
                                isSyncing = false
                                syncMessage = if (count == 0) {
                                    "No había hábitos pendientes por sincronizar."
                                } else {
                                    "Se sincronizaron $count hábito(s) pendiente(s) con AWS."
                                }
                            },
                            onError = { message ->
                                isSyncing = false
                                syncMessage = message
                            }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Esta pantalla usa el estado real de configuración del usuario.",
                fontSize = 13.sp,
                color = UpnMuted,
                lineHeight = 18.sp
            )
    }

    if (syncMessage.isNotBlank()) {
        AlertDialog(
            onDismissRequest = { syncMessage = "" },
            confirmButton = {
                TextButton(onClick = { syncMessage = "" }) {
                    Text("Aceptar")
                }
            },
            title = { Text("Sincronización") },
            text = { Text(syncMessage) }
        )
    }
}

@Composable
private fun SettingsRow(
    emoji: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    UpnCardBox(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 82.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 30.sp)

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = UpnMuted
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = UpnYellow,
                    checkedThumbColor = androidx.compose.ui.graphics.Color.White
                )
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun GenderOptionCard(
    label: String,
    emoji: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) UpnYellow.copy(alpha = 0.20f)
                else UpnCard
            )
            .clickable(interactionSource = null, indication = null) { onClick() }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
                color = UpnBlack
            )
        }
    }
}
