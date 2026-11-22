package com.example.studytasks

import androidx.compose.runtime.Composable

@Composable
fun TasksScreen(onBack: () -> Unit, onAddClick: () -> Unit, onTaskClick: (String) -> Unit) {
    CenterMessage("My Tasks screen")
}