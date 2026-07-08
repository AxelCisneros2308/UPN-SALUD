package com.example.upnsalud.presentation.viewmodel

import androidx.lifecycle.ViewModel
import android.util.Log
import com.amplifyframework.auth.AuthUserAttributeKey
import com.amplifyframework.auth.options.AuthSignUpOptions
import com.amplifyframework.core.Amplify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val message: String = "",
    val isSignedIn: Boolean = false,
    val registeredEmail: String = "",
    val registeredName: String = ""
)

class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState

    fun signUp(
        name: String,
        email: String,
        password: String,
        onCodeSent: (String, String) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = password.trim()

        if (cleanName.isBlank()) {
            _authState.value = AuthUiState(
                isLoading = false,
                message = "Ingresa tu nombre completo."
            )
            return
        }

        if (cleanEmail.isBlank()) {
            _authState.value = AuthUiState(
                isLoading = false,
                message = "Ingresa tu correo electrónico."
            )
            return
        }

        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            _authState.value = AuthUiState(
                isLoading = false,
                message = "Ingresa un correo válido."
            )
            return
        }

        if (cleanPassword.length < 8) {
            _authState.value = AuthUiState(
                isLoading = false,
                message = "La contraseña debe tener al menos 8 caracteres."
            )
            return
        }

        _authState.value = AuthUiState(
            isLoading = true,
            message = ""
        )

        val options = AuthSignUpOptions.builder()
            .userAttribute(AuthUserAttributeKey.email(), cleanEmail)
            .userAttribute(AuthUserAttributeKey.name(), cleanName)
            .build()

        Amplify.Auth.signUp(
            cleanEmail,
            cleanPassword,
            options,
            { result ->
                viewModelScope.launch(Dispatchers.Main) {
                    _authState.value = AuthUiState(
                        isLoading = false,
                        message = "Código enviado al correo."
                    )

                    onCodeSent(cleanEmail, cleanName)
                }
            },
            { error ->
                viewModelScope.launch(Dispatchers.Main) {
                    _authState.value = AuthUiState(
                        isLoading = false,
                        message = error.localizedMessage
                            ?: error.message
                            ?: "No se pudo registrar el usuario."
                    )

                    Log.e("AuthViewModel", "Sign up failed", error)
                }
            }
        )
    }

    fun confirmSignUp(
        email: String,
        code: String,
        onConfirmed: () -> Unit
    ) {
        if (code.isBlank()) {
            _authState.value = _authState.value.copy(
                message = "Ingresa el código recibido."
            )
            return
        }

        _authState.value = _authState.value.copy(
            isLoading = true,
            message = "Validando código..."
        )

        Amplify.Auth.confirmSignUp(
            email,
            code,
            { result ->
                viewModelScope.launch(Dispatchers.Main) {
                    if (result.isSignUpComplete) {
                        _authState.value = AuthUiState(
                            isLoading = false,
                            message = "Cuenta confirmada correctamente."
                        )

                        onConfirmed()
                    } else {
                        _authState.value = AuthUiState(
                            isLoading = false,
                            message = "La confirmación aún no está completa."
                        )
                    }
                }
            },
            { error ->
                viewModelScope.launch(Dispatchers.Main) {
                    _authState.value = AuthUiState(
                        isLoading = false,
                        message = error.localizedMessage ?: "Código incorrecto o expirado."
                    )
                }
            }
        )
    }

    fun signIn(
        email: String,
        password: String,
        onSuccess: (String, String) -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = _authState.value.copy(
                message = "Ingresa correo y contraseña."
            )
            return
        }

        _authState.value = _authState.value.copy(
            isLoading = true,
            message = "Iniciando sesión..."
        )

        performSignIn(
            email = email.trim().lowercase(),
            password = password,
            onSuccess = onSuccess,
            retryAfterSignOut = true
        )
    }

    private fun performSignIn(
        email: String,
        password: String,
        onSuccess: (String, String) -> Unit,
        retryAfterSignOut: Boolean
    ) {
        Amplify.Auth.signIn(
            email,
            password,
            { result ->
                if (result.isSignedIn) {
                    fetchUserDataAndContinue(
                        fallbackEmail = email,
                        onSuccess = onSuccess
                    )
                } else {
                    viewModelScope.launch(Dispatchers.Main) {
                        _authState.value = AuthUiState(
                            isLoading = false,
                            message = "Inicio de sesión pendiente."
                        )
                    }
                }
            },
            { error ->
                val errorMessage = error.localizedMessage ?: ""

                if (
                    retryAfterSignOut &&
                    errorMessage.contains("already", ignoreCase = true) &&
                    errorMessage.contains("signed", ignoreCase = true)
                ) {
                    Amplify.Auth.signOut {
                        performSignIn(
                            email = email,
                            password = password,
                            onSuccess = onSuccess,
                            retryAfterSignOut = false
                        )
                    }
                } else {
                    viewModelScope.launch(Dispatchers.Main) {
                        _authState.value = AuthUiState(
                            isLoading = false,
                            message = errorMessage.ifBlank {
                                "No se pudo iniciar sesión."
                            }
                        )
                    }
                }
            }
        )
    }

    private fun fetchUserDataAndContinue(
        fallbackEmail: String,
        onSuccess: (String, String) -> Unit
    ) {
        Amplify.Auth.fetchUserAttributes(
            { attributes ->
                val email = attributes
                    .firstOrNull { it.key == AuthUserAttributeKey.email() }
                    ?.value
                    ?: fallbackEmail

                val name = attributes
                    .firstOrNull { it.key == AuthUserAttributeKey.name() }
                    ?.value
                    ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }

                viewModelScope.launch(Dispatchers.Main) {
                    _authState.value = AuthUiState(
                        isLoading = false,
                        isSignedIn = true,
                        message = "Inicio de sesión exitoso.",
                        registeredEmail = email,
                        registeredName = name
                    )

                    onSuccess(email, name)
                }
            },
            {
                val safeName = fallbackEmail
                    .substringBefore("@")
                    .replaceFirstChar { it.uppercase() }

                viewModelScope.launch(Dispatchers.Main) {
                    _authState.value = AuthUiState(
                        isLoading = false,
                        isSignedIn = true,
                        message = "Inicio de sesión exitoso.",
                        registeredEmail = fallbackEmail,
                        registeredName = safeName
                    )

                    onSuccess(fallbackEmail, safeName)
                }
            }
        )
    }

    fun resendCode(
        email: String
    ) {
        if (email.isBlank()) return

        _authState.value = _authState.value.copy(
            isLoading = true,
            message = "Reenviando código..."
        )

        Amplify.Auth.resendSignUpCode(
            email,
            {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    message = "Código reenviado a $email"
                )
            },
            { error ->
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    message = error.localizedMessage ?: "No se pudo reenviar el código."
                )
            }
        )
    }

    fun signOut(
        onComplete: () -> Unit = {}
    ) {
        Amplify.Auth.signOut {
            viewModelScope.launch(Dispatchers.Main) {
                _authState.value = AuthUiState()
                onComplete()
            }
        }
    }

    fun sendPasswordResetCode(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanEmail = email.trim().lowercase()

        if (cleanEmail.isBlank()) {
            onError("Ingresa tu correo electrónico.")
            return
        }

        Amplify.Auth.resetPassword(
            cleanEmail,
            { result ->
                viewModelScope.launch(Dispatchers.Main) {
                    onSuccess()
                }
            },
            { error ->
                viewModelScope.launch(Dispatchers.Main) {
                    onError(
                        error.localizedMessage
                            ?: "No se pudo enviar el código de recuperación."
                    )
                }
            }
        )
    }

    fun confirmPasswordReset(
        email: String,
        code: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanEmail = email.trim().lowercase()
        val cleanCode = code.trim()

        if (cleanEmail.isBlank()) {
            onError("Ingresa tu correo electrónico.")
            return
        }

        if (cleanCode.isBlank()) {
            onError("Ingresa el código enviado a tu correo.")
            return
        }

        if (newPassword.isBlank() || confirmPassword.isBlank()) {
            onError("Ingresa y confirma tu nueva contraseña.")
            return
        }

        if (newPassword != confirmPassword) {
            onError("Las contraseñas no coinciden.")
            return
        }

        if (newPassword.length < 8) {
            onError("La contraseña debe tener como mínimo 8 caracteres.")
            return
        }

        Amplify.Auth.confirmResetPassword(
            cleanEmail,
            newPassword,
            cleanCode,
            {
                viewModelScope.launch(Dispatchers.Main) {
                    onSuccess()
                }
            },
            { error ->
                viewModelScope.launch(Dispatchers.Main) {
                    onError(
                        error.localizedMessage
                            ?: "No se pudo restablecer la contraseña."
                    )
                }
            }
        )
    }

    fun deleteAccount(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        Amplify.Auth.deleteUser(
            {
                viewModelScope.launch(Dispatchers.Main) {
                    _authState.value = AuthUiState()
                    onSuccess()
                }
            },
            { error ->
                viewModelScope.launch(Dispatchers.Main) {
                    onError(
                        error.localizedMessage
                            ?: "No se pudo eliminar la cuenta."
                    )
                }
            }
        )
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (currentPassword.isBlank()) {
            onError("Ingresa tu contraseña actual.")
            return
        }

        if (newPassword.isBlank() || confirmPassword.isBlank()) {
            onError("Ingresa y confirma tu nueva contraseña.")
            return
        }

        if (newPassword != confirmPassword) {
            onError("Las contraseñas no coinciden.")
            return
        }

        if (newPassword.length < 8) {
            onError("La nueva contraseña debe tener como mínimo 8 caracteres.")
            return
        }

        Amplify.Auth.updatePassword(
            currentPassword,
            newPassword,
            {
                viewModelScope.launch(Dispatchers.Main) {
                    onSuccess()
                }
            },
            { error ->
                viewModelScope.launch(Dispatchers.Main) {
                    onError(
                        error.localizedMessage
                            ?: "No se pudo cambiar la contraseña."
                    )
                }
            }
        )
    }

}
