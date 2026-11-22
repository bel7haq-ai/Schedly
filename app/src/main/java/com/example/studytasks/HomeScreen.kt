package com.example.studytasks

import androidx.compose.runtime.Composable

@Composable
fun HomeScreen(
    onAddClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onTaskClick: (String) -> Unit,
    onSignOut: () -> Unit
) {
    CenterMessage("Home screen")
}