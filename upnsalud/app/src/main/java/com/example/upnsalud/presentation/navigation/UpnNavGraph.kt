package com.example.upnsalud.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.upnsalud.di.AppContainer
import com.example.upnsalud.domain.model.HabitType
import com.example.upnsalud.presentation.ui.screens.analysis.HistoryScreen
import com.example.upnsalud.presentation.ui.screens.analysis.ProfileScreen
import com.example.upnsalud.presentation.ui.screens.analysis.RemindersScreen
import com.example.upnsalud.presentation.ui.screens.analysis.StatisticsScreen
import com.example.upnsalud.presentation.ui.screens.setup.CompleteProfileScreen
import com.example.upnsalud.presentation.ui.screens.setup.ForgotPasswordScreen
import com.example.upnsalud.presentation.ui.screens.setup.GoalsScreen
import com.example.upnsalud.presentation.ui.screens.setup.RegisterScreen
import com.example.upnsalud.presentation.ui.screens.tracking.DailyRegisterScreen
import com.example.upnsalud.presentation.ui.screens.tracking.DashboardScreen
import com.example.upnsalud.presentation.ui.screens.tracking.GenericHabitScreen
import com.example.upnsalud.presentation.ui.screens.tracking.SleepScreen
import com.example.upnsalud.presentation.ui.screens.tracking.WaterScreen
import com.example.upnsalud.presentation.ui.screens.welcome.LoginScreen
import com.example.upnsalud.presentation.ui.screens.welcome.OnboardingOneScreen
import com.example.upnsalud.presentation.ui.screens.welcome.OnboardingTwoScreen
import com.example.upnsalud.presentation.ui.screens.welcome.SplashScreen
import com.example.upnsalud.presentation.viewmodel.UpnViewModel
import com.example.upnsalud.presentation.viewmodel.UpnViewModelFactory
import com.example.upnsalud.presentation.ui.screens.analysis.AccountSettingsScreen
import com.example.upnsalud.presentation.ui.screens.analysis.CloudSyncScreen
import com.example.upnsalud.presentation.ui.screens.analysis.EditProfileScreen
import com.example.upnsalud.presentation.ui.screens.analysis.AddReminderScreen
import android.net.Uri
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.upnsalud.data.local.session.LocalSessionManager
import com.example.upnsalud.presentation.ui.screens.setup.ConfirmAccountScreen
import com.example.upnsalud.presentation.viewmodel.AuthViewModel
import com.example.upnsalud.presentation.ui.screens.setup.ChangePasswordScreen
import com.example.upnsalud.presentation.ui.screens.analysis.ReportsScreen
import androidx.compose.runtime.LaunchedEffect
import android.widget.Toast
import com.example.upnsalud.presentation.ui.screens.analysis.MyGoalsScreen
import com.example.upnsalud.presentation.ui.screens.analysis.EditHabitGoalsScreen

@Composable
fun UpnNavGraph() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val savedUser = LocalSessionManager.getLastUser(context)
    val viewModel: UpnViewModel = viewModel(
        factory = UpnViewModelFactory(
            appContext = context.applicationContext,
            repository = AppContainer.repository,
            habitRepository = AppContainer.habitRepository,
            cloudRepository = AppContainer.cloudRepository,
            updateWaterUseCase = AppContainer.updateWaterUseCase,
            updateSleepUseCase = AppContainer.updateSleepUseCase
        )
    )

    LaunchedEffect(savedUser?.email) {
        if (savedUser != null) {
            viewModel.setLoggedUser(
                name = savedUser.name,
                email = savedUser.email
            )
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onContinue = { navController.go(Routes.ONBOARDING_ONE) }
            )
        }

        composable(Routes.ONBOARDING_ONE) {
            OnboardingOneScreen(
                onNext = { navController.go(Routes.ONBOARDING_TWO) },
                onSkip = { navController.goAndClear(Routes.LOGIN) }
            )
        }

        composable(Routes.ONBOARDING_TWO) {
            OnboardingTwoScreen(
                onStart = { navController.goAndClear(Routes.LOGIN) },
                onSkip = { navController.goAndClear(Routes.LOGIN) }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                lastUserEmail = savedUser?.email.orEmpty(),
                onLogin = { email, name ->

                    LocalSessionManager.saveSession(
                        context = context,
                        email = email,
                        name = name
                    )

                    viewModel.setLoggedUser(
                        name = name,
                        email = email
                    )

                    navController.goAndClear(Routes.DASHBOARD)
                },
                onOfflineLogin = { typedEmail ->

                    if (savedUser == null) {
                        Toast.makeText(
                            context,
                            "No hay internet. Primero debes iniciar sesión con conexión.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else if (
                        typedEmail.isNotBlank() &&
                        typedEmail != savedUser.email
                    ) {
                        Toast.makeText(
                            context,
                            "Este correo no coincide con el último usuario guardado.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        viewModel.setLoggedUser(
                            name = savedUser.name,
                            email = savedUser.email
                        )

                        Toast.makeText(
                            context,
                            "Ingresaste en modo sin conexión.",
                            Toast.LENGTH_SHORT
                        ).show()

                        navController.goAndClear(Routes.DASHBOARD)
                    }
                },
                onRegister = { navController.go(Routes.REGISTER) },
                onForgot = { navController.go(Routes.FORGOT_PASSWORD) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onCodeSent = { email, name ->
                    navController.go(
                        "${Routes.CONFIRM_ACCOUNT_BASE}/${Uri.encode(email)}/${Uri.encode(name)}"
                    )
                }
            )
        }

        composable(
            route = Routes.CONFIRM_ACCOUNT,
            arguments = listOf(
                navArgument("email") {
                    type = NavType.StringType
                },
                navArgument("name") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val name = backStackEntry.arguments?.getString("name") ?: ""

            ConfirmAccountScreen(
                email = email,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onConfirmed = {
                    LocalSessionManager.saveSession(
                        context = context,
                        email = email,
                        name = name
                    )

                    viewModel.setLoggedUser(
                        name = name,
                        email = email
                    )

                    navController.goAndClear(Routes.COMPLETE_PROFILE)
                }
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                authViewModel = authViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onPasswordChanged = {
                    navController.goAndClear(Routes.LOGIN)
                }
            )
        }

        composable(Routes.COMPLETE_PROFILE) {
            CompleteProfileScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onContinue = { navController.go(Routes.GOALS) }
            )
        }

        composable(Routes.GOALS) {
            GoalsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSave = { navController.goAndClear(Routes.DASHBOARD) }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                viewModel = viewModel,
                onDailyRegister = { navController.go(Routes.DAILY_REGISTER) },
                onNavigate = { navController.go(it) }
            )
        }

        composable(Routes.DAILY_REGISTER) {
            DailyRegisterScreen(
                onBack = { navController.popBackStack() },
                onWater = { navController.go(Routes.WATER) },
                onSleep = { navController.go(Routes.SLEEP) },
                onExercise = { navController.go(Routes.EXERCISE) },
                onFood = { navController.go(Routes.FOOD) },
                onMood = { navController.go(Routes.MOOD) },
                onStudy = { navController.go(Routes.STUDY) },
                onNavigate = { navController.go(it) }
            )
        }

        composable(Routes.WATER) {
            WaterScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SLEEP) {
            SleepScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.EXERCISE) {
            GenericHabitScreen(
                viewModel = viewModel,
                habitType = HabitType.EXERCISE,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.FOOD) {
            GenericHabitScreen(
                viewModel = viewModel,
                habitType = HabitType.FOOD,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MOOD) {
            GenericHabitScreen(
                viewModel = viewModel,
                habitType = HabitType.MOOD,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.STUDY) {
            GenericHabitScreen(
                viewModel = viewModel,
                habitType = HabitType.STUDY,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                viewModel = viewModel,
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.go(Routes.DASHBOARD)
                    }
                },
                onNavigate = { navController.go(it) }
            )
        }

        composable(Routes.STATS) {
            StatisticsScreen(
                viewModel = viewModel,
                onNavigate = { navController.go(it) }
            )
        }

        composable(Routes.REPORTS) {
            ReportsScreen(
                viewModel = viewModel,
                onNavigate = { navController.go(it) }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = viewModel,
                onNavigate = { navController.go(it) },
                onGoals = { navController.go(Routes.MY_GOALS) },
                onEditProfile = { navController.go(Routes.EDIT_PROFILE) },
                onAccountSettings = { navController.go(Routes.ACCOUNT_SETTINGS) },
                onReminders = { navController.go(Routes.REMINDERS) },
                onCloudSync = { navController.go(Routes.CLOUD_SYNC) }
            )
        }

        composable(Routes.MY_GOALS) {
            MyGoalsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEditGoals = { navController.go(Routes.EDIT_HABIT_GOALS) },
                onNavigate = { navController.go(it) }
            )
        }

        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ACCOUNT_SETTINGS) {
            AccountSettingsScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onChangePassword = {
                    navController.go(Routes.CHANGE_PASSWORD)
                },
                onLogout = {
                    LocalSessionManager.closeAccessSession(context)

                    authViewModel.signOut()

                    navController.goAndClear(Routes.SPLASH)
                },
                onDeleteAccount = {
                    authViewModel.deleteAccount(
                        onSuccess = {
                            viewModel.clearLocalData {
                                LocalSessionManager.clearSession(context)
                                navController.goAndClear(Routes.LOGIN)
                            }
                        },
                        onError = { message ->
                            Log.e("UpnNavGraph", "Error eliminando cuenta: $message")
                        }
                    )
                }
            )
        }

        composable(Routes.CHANGE_PASSWORD) {
            ChangePasswordScreen(
                authViewModel = authViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.CLOUD_SYNC) {
            CloudSyncScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REMINDERS) {
            RemindersScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigate = { navController.go(it) },
                onAddReminder = { navController.go(Routes.ADD_REMINDER) }
            )
        }

        composable(Routes.ADD_REMINDER) {
            AddReminderScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.EDIT_HABIT_GOALS) {
            EditHabitGoalsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

private fun NavHostController.go(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

private fun NavHostController.goAndClear(route: String) {
    navigate(route) {
        popUpTo(0)
        launchSingleTop = true
    }
}
