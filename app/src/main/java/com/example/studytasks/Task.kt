package com.example.studytasks

import com.google.firebase.firestore.DocumentId

data class Task(
    @DocumentId val id: String = "",
    val title: String = "",
    val course: String = "",
    val description: String = "",
    val dueDate: String = "",
    val priority: String = "Medium",
    val status: String = "Not Started",
    val ownerId: String = ""
)
