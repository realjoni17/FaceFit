package com.example.facefit.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.facefit.domain.models.AuthState
import com.example.facefit.presentation.screens.AuthScreen
import com.example.facefit.presentation.screens.CameraScreen
import com.example.facefit.presentation.screens.SplashScreen
import com.example.facefit.viewmodels.AuthViewModel
import com.example.facefit.viewmodels.CameraViewModel
import org.koin.androidx.compose.koinViewModel


sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Auth : Screen("auth")
    object Camera : Screen("camera")
}

@Composable
fun FaceFitNavHost(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = koinViewModel(),
    cameraViewModel: CameraViewModel = koinViewModel()) {
    val authState by authViewModel.authState.collectAsState()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen()
            LaunchedEffect(authState) {
                when (authState) {
                    is AuthState.Authenticated -> navController.navigate(Screen.Camera.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    is AuthState.Unauthenticated -> navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    else -> Unit
                }
            }
        }

        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.Camera.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Camera.route) {
            CameraScreen(
                onSignOut = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Camera.route) { inclusive = true }
                    }
                },
                viewModel =cameraViewModel
            )
        }
    }
}
