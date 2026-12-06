package com.example.schedly

import com.google.firebase.firestore.DocumentId

data class Task(
    @DocumentId val id: String = "",
    val title: String = "",
    val course: String = "",
    val description: String = "",
    val dueDate: String = "",
    val dueTime: String = "",
    val priority: String = "Medium",
    val status: String = "Not Started",
    val ownerId: String = ""
)
