package com.example.schedly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.schedly.ui.theme.SchedlyTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SchedlyTheme {
                val navController = rememberNavController()
                val start = if (FirebaseAuth.getInstance().currentUser != null) "home" else "login"
                NavHost(navController = navController, startDestination = start) {
                    composable("login") {
                        LoginScreen(onLoginSuccess = {
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        })
                    }
                    composable("home") {
                        HomeScreen(
                            onAddClick = { navController.navigate("add") },
                            onSeeAllClick = { navController.navigate("tasks") },
                            onTaskClick = { id -> navController.navigate("details/$id") },
                            onProfileClick = { navController.navigate("profile") },
                            onSignOut = {
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("profile") {
                        ProfileScreen(
                            onBack = { navController.popBackStack() },
                            onSignOut = {
                                FirebaseAuth.getInstance().signOut()
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("tasks") {
                        TasksScreen(
                            onBack = { navController.popBackStack() },
                            onAddClick = { navController.navigate("add") },
                            onTaskClick = { id -> navController.navigate("details/$id") }
                        )
                    }
                    composable("add") {
                        AddTaskScreen(onBack = { navController.popBackStack() })
                    }
                    composable("details/{taskId}") { entry ->
                        val taskId = entry.arguments?.getString("taskId") ?: ""
                        TaskDetailsScreen(taskId = taskId, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
