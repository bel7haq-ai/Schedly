package com.example.schedly

import androidx.compose.runtime.Composable

@Composable
fun TaskDetailsScreen(taskId: String, onBack: () -> Unit) {
    CenterMessage("Task Detail screen")
}
