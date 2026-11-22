package com.example.studytasks

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studytasks.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val db = Firebase.firestore
    val user = FirebaseAuth.getInstance().currentUser

    var title by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var status by remember { mutableStateOf("Not Started") }

    var titleError by remember { mutableStateOf(false) }
    var courseError by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val dueDate = datePickerState.selectedDateMillis?.let { formatDate(it) } ?: ""

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenHeader("Add New Task", onBack)

            RoundTextField(title, {
                title = it
                titleError = false
            }, "Task Name *", isError = titleError)
            if (titleError) {
                ErrorText("Task name is required")
            }

            RoundTextField(course, {
                course = it
                courseError = false
            }, "Course *", isError = courseError)
            if (courseError) {
                ErrorText("Course is required")
            }

            RoundTextField(description, { description = it }, "Description", singleLine = false)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropdownPill(priority, listOf("High", "Medium", "Low"), Modifier.weight(1f)) {
                    priority = it
                }
                DropdownPill(status, listOf("Not Started", "In Progress", "Completed"), Modifier.weight(1f)) {
                    status = it
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Due Date:", color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (dueDate.isEmpty()) "Pick a date" else dueDate,
                    color = TextDark,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
            if (dateError) {
                ErrorText("Due date is required")
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
            ) {
                DatePicker(
                    state = datePickerState,
                    showModeToggle = false,
                    title = null,
                    headline = null,
                    colors = DatePickerDefaults.colors(
                        containerColor = Color.White,
                        selectedDayContainerColor = Primary,
                        todayDateBorderColor = Primary,
                        todayContentColor = Primary
                    )
                )
            }

            Button(
                onClick = {
                    titleError = title.isBlank()
                    courseError = course.isBlank()
                    dateError = dueDate.isEmpty()

                    if (!titleError && !courseError && !dateError) {
                        db.collection("tasks").add(
                            hashMapOf(
                                "title" to title.trim(),
                                "course" to course.trim(),
                                "description" to description.trim(),
                                "dueDate" to dueDate,
                                "priority" to priority,
                                "status" to status,
                                "ownerId" to user?.uid
                            )
                        ).addOnFailureListener {
                            Toast.makeText(context, "Failed to save. Try again.", Toast.LENGTH_SHORT).show()
                        }
                        Toast.makeText(context, "Task added", Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text("Save Task", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun DropdownPill(
    selected: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    bg: Color = Color.White,
    fg: Color = TextDark,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = bg, contentColor = fg)
        ) {
            Text(selected, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text("▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ErrorText(text: String) {
    Text(text, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.padding(start = 18.dp))
}

fun formatDate(millis: Long): String {
    val format = SimpleDateFormat("yyyy/MM/dd", Locale.US)
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(Date(millis))
}

@Composable
fun OptionRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterButton(option, option == selected) { onSelect(option) }
        }
    }
}