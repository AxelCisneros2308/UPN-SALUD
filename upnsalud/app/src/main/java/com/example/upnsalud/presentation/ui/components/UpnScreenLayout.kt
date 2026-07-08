package com.example.upnsalud.presentation.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object UpnLayout {
    val horizontalPadding = 22.dp
    val formHorizontalPadding = 26.dp
}

/**
 * Pantalla principal con barra inferior de navegación (Inicio, Historial, etc.).
 */
@Composable
fun UpnTabScreen(
    selectedRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    UpnBackground {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                UpnBottomBar(
                    selectedRoute = selectedRoute,
                    onNavigate = onNavigate
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = UpnLayout.horizontalPadding)
                    .padding(top = 16.dp, bottom = 20.dp)
                    .imePadding(),
                content = content
            )
        }
    }
}

/**
 * Pantalla de detalle con botón atrás y contenido desplazable.
 */
@Composable
fun UpnDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
    horizontalPadding: Dp = UpnLayout.formHorizontalPadding,
    content: @Composable ColumnScope.() -> Unit
) {
    UpnBackground {
        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            BackTopBar(
                onBack = onBack,
                trailing = trailing
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding)
                    .padding(top = 4.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }
    }
}

/**
 * Pantalla con barra inferior y opcionalmente botón atrás (sub-pantallas del tab).
 */
@Composable
fun UpnTabDetailScreen(
    selectedRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    UpnBackground {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                UpnBottomBar(
                    selectedRoute = selectedRoute,
                    onNavigate = onNavigate
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .imePadding()
            ) {
                if (onBack != null) {
                    BackTopBar(
                        onBack = onBack,
                        trailing = trailing
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = UpnLayout.horizontalPadding)
                        .padding(
                            top = if (onBack != null) 4.dp else 16.dp,
                            bottom = 20.dp
                        ),
                    content = content
                )
            }
        }
    }
}

/**
 * Pantallas de autenticación / onboarding sin barra superior.
 */
@Composable
fun UpnAuthScreen(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = UpnLayout.formHorizontalPadding,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    UpnBackground {
        val scrollModifier = if (scrollable) {
            Modifier.verticalScroll(rememberScrollState())
        } else {
            Modifier
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .then(scrollModifier)
                .padding(horizontal = horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}
