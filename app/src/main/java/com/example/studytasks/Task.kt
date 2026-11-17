package com.example.studytasks

data class Task(
    var id: String = "",
    var title: String = "",
    var course: String = "",
    var description: String = "",
    var dueDate: String = "",
    var priority: String = "Medium",
    var status: String = "Not Started"
)

