package com.example.portfoliogenerator

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.portfoliogenerator.viewmodel.AuthUiState
import com.example.portfoliogenerator.viewmodel.AuthViewModel
import com.example.portfoliogenerator.viewmodel.AuthViewModelFactory
import com.google.firebase.auth.FirebaseAuth

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
    val authUiState by authViewModel.authUiState.collectAsState()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            LaunchedEffect(key1 = true) {
                // Check if user is already logged in
                if (FirebaseAuth.getInstance().currentUser != null) {
                    navController.navigate("home") {
                        popUpTo("splash") { inclusive = true }
                    }
                } else {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
        }
        composable("login") {
            LoginScreen(
                authUiState = authUiState,
                onLoginClick = { email, password -> authViewModel.loginUser(email, password) },
                onRegisterClick = { navController.navigate("register") },
                onForgotPasswordClick = { navController.navigate("forgot_password") }
            )
        }
        composable("register") {
            RegisterScreen(
                authUiState = authUiState,
                onRegisterClick = { name, email, password -> authViewModel.registerUser(name, email, password) },
                onLoginClick = { navController.navigate("login") }
            )
        }
        composable("home") {
            HomeScreen(
                onLogoutClick = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onCreatePortfolioClick = { navController.navigate("create_portfolio") },
                onViewPortfolioClick = { navController.navigate("view_portfolio") }
            )
        }
        composable("create_portfolio") {
            CreatePortfolioScreen()
        }
        composable("view_portfolio") {
            ViewPortfolioScreen()
        }
        composable("forgot_password") {
            ForgotPasswordScreen()
        }
    }

    // Observe the authentication state to handle navigation and toasts
    when (authUiState) {
        is AuthUiState.Success -> {
            navController.navigate("home") {
                popUpTo("login") { inclusive = true }
                popUpTo("register") { inclusive = true }
            }
            authViewModel.resetAuthState() // Reset state after navigation
        }
        is AuthUiState.Error -> {
            val message = (authUiState as AuthUiState.Error).message
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            authViewModel.resetAuthState() // Reset state after showing error
        }
        else -> {}
    }
}
