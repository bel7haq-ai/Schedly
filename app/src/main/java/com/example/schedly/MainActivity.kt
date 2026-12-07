
package com.example.schedly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.schedly.ui.theme.SchedlyTheme
import com.example.schedly.ui.theme.Background
import com.example.schedly.ui.theme.Primary
import com.example.schedly.ui.theme.PrimaryLight
import com.example.schedly.ui.theme.TextGray
import com.google.firebase.auth.FirebaseAuth

private data class BottomNavItem(
    val route: String,
    val label: String,
    val symbol: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SchedlyTheme {
                val navController = rememberNavController()

                val start = if (
                    FirebaseAuth.getInstance().currentUser != null
                ) "home" else "login"

                val navItems = listOf(
                    BottomNavItem("home", "Home", "⌂"),
                    BottomNavItem("tasks", "Tasks", "☷"),
                    BottomNavItem("profile", "Profile", "●")
                )

                val backStackEntry by
                navController.currentBackStackEntryAsState()

                val currentRoute = backStackEntry?.destination?.route

                val showBottomBar =
                    currentRoute in navItems.map { it.route }

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = Background,
                                contentColor = Primary
                            ) {
                                navItems.forEach { item ->
                                    NavigationBarItem(
                                        selected = currentRoute == item.route,

                                        onClick = {
                                            if (currentRoute != item.route) {
                                                navController.navigate(item.route) {
                                                    popUpTo("home") {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },

                                        icon = {
                                            Text(
                                                text = item.symbol,
                                                color = if (
                                                    currentRoute == item.route
                                                ) Primary else TextGray
                                            )
                                        },

                                        label = {
                                            Text(item.label)
                                        },

                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Primary,
                                            selectedTextColor = Primary,
                                            indicatorColor = PrimaryLight,
                                            unselectedIconColor = TextGray,
                                            unselectedTextColor = TextGray
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = start,
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate("home") {
                                        popUpTo("login") {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        composable("home") {
                            HomeScreen(
                                onAddClick = {
                                    navController.navigate("add")
                                },

                                onSeeAllClick = {
                                    navController.navigate("tasks")
                                },

                                onTaskClick = { id ->
                                    navController.navigate("details/$id")
                                },

                                onProfileClick = {
                                    navController.navigate("profile")
                                },

                                onSignOut = {
                                    navController.navigate("login") {
                                        popUpTo("home") {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        composable("tasks") {
                            TasksScreen(
                                onBack = {
                                    navController.popBackStack()
                                },

                                onAddClick = {
                                    navController.navigate("add")
                                },

                                onTaskClick = { id ->
                                    navController.navigate("details/$id")
                                }
                            )
                        }

                        composable("profile") {
                            ProfileScreen(
                                onBack = {
                                    navController.popBackStack()
                                },

                                onSignOut = {
                                    FirebaseAuth.getInstance().signOut()

                                    navController.navigate("login") {
                                        popUpTo("home") {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        composable("add") {
                            AddTaskScreen(
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("details/{taskId}") { entry ->
                            val taskId =
                                entry.arguments?.getString("taskId") ?: ""

                            TaskDetailsScreen(
                                taskId = taskId,
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
