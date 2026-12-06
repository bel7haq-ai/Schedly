
package com.example.schedly

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.schedly.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailsScreen(taskId: String, onBack: () -> Unit) {

    val context = LocalContext.current
    val taskRef = Firebase.firestore.collection("tasks").document(taskId)

    var title by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var dueTime by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var status by remember { mutableStateOf("Not Started") }

    var loading by remember { mutableStateOf(true) }
    var taskNotFound by remember { mutableStateOf(false) }
    var updating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    var titleError by remember { mutableStateOf(false) }
    var courseError by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    val calendar = Calendar.getInstance()

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->

            val selectedTime = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hourOfDay)
                set(Calendar.MINUTE, minute)
            }

            dueTime = SimpleDateFormat(
                "hh:mm a",
                Locale.US
            ).format(selectedTime.time)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        false
    )

    // Load Task Data
    LaunchedEffect(taskId) {

        loading = true
        taskNotFound = false

        taskRef.get()
            .addOnSuccessListener { doc ->

                if (doc.exists()) {

                    val task = doc.toObject(Task::class.java)

                    if (task != null) {
                        title = task.title
                        course = task.course
                        description = task.description
                        dueDate = task.dueDate
                        dueTime = task.dueTime
                        priority = task.priority
                        status = task.status
                    } else {
                        taskNotFound = true
                    }

                } else {
                    taskNotFound = true
                }

                loading = false
            }
            .addOnFailureListener { e ->

                loading = false
                taskNotFound = true

                android.util.Log.e(
                    "Schedly",
                    "Failed to load task",
                    e
                )

                Toast.makeText(
                    context,
                    "Could not load task. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    val statusBg = when (status) {
        "Completed" -> CompletedBg
        "In Progress" -> InProgressBg
        else -> NotStartedBg
    }

    val statusFg = when (status) {
        "Completed" -> CompletedText
        "In Progress" -> InProgressText
        else -> NotStartedText
    }

    val priorityBg = when (priority) {
        "High" -> HighBg
        "Low" -> CompletedBg
        else -> NotStartedBg
    }

    Scaffold { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            ScreenHeader("Task Detail", onBack)

            if (loading) {

                CenterMessage("Loading...")

            } else if (taskNotFound) {

                CenterMessage("Task not found or could not be loaded.")

            } else {

                RoundTextField(
                    title,
                    {
                        title = it
                        titleError = false
                    },
                    "Task Name *",
                    isError = titleError
                )

                if (titleError) {
                    ErrorText("Task name is required")
                }

                DetailRow("Status:") {

                    DropdownPill(
                        status,
                        listOf("Not Started", "In Progress", "Completed"),
                        Modifier.width(180.dp),
                        statusBg,
                        statusFg
                    ) {
                        status = it
                    }
                }

                DetailRow("Priority:") {

                    DropdownPill(
                        priority,
                        listOf("High", "Medium", "Low"),
                        Modifier.width(180.dp),
                        priorityBg,
                        priorityColor(priority)
                    ) {
                        priority = it
                    }
                }

                // Due Date
                DetailRow("Due Date:") {

                    OutlinedButton(
                        onClick = {
                            showDatePicker = true
                        },
                        modifier = Modifier.width(180.dp),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BorderGray),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White
                        )
                    ) {
                        Text(
                            dueDate.ifEmpty { "Pick a date" },
                            color = TextDark
                        )
                    }
                }

                // Due Time
                DetailRow("Due Time:") {

                    OutlinedButton(
                        onClick = {
                            timePickerDialog.show()
                        },
                        modifier = Modifier.width(180.dp),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BorderGray),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White
                        )
                    ) {
                        Text(
                            dueTime.ifEmpty { "Pick a time" },
                            color = TextDark
                        )
                    }
                }

                RoundTextField(
                    course,
                    {
                        course = it
                        courseError = false
                    },
                    "Course *",
                    isError = courseError
                )

                if (courseError) {
                    ErrorText("Course is required")
                }

                RoundTextField(
                    description,
                    { description = it },
                    "Description",
                    singleLine = false
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Update Task Button
                Button(
                    onClick = {

                        titleError = title.isBlank()
                        courseError = course.isBlank()

                        if (!titleError && !courseError && !updating) {

                            updating = true

                            taskRef.update(
                                mapOf(
                                    "title" to title.trim(),
                                    "course" to course.trim(),
                                    "description" to description.trim(),
                                    "dueDate" to dueDate,
                                    "dueTime" to dueTime,
                                    "priority" to priority,
                                    "status" to status
                                )
                            ).addOnSuccessListener {

                                updating = false

                                Toast.makeText(
                                    context,
                                    "Task updated successfully",
                                    Toast.LENGTH_SHORT
                                ).show()

                                onBack()

                            }.addOnFailureListener {

                                updating = false

                                Toast.makeText(
                                    context,
                                    "Failed to update. Try again.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(16.dp),
                    enabled = !updating && !deleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary
                    )
                ) {

                    Text(
                        if (updating) "Updating..." else "Update Task",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Delete Task Button
                OutlinedButton(
                    onClick = {
                        showDeleteDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(15.dp),
                    enabled = !updating && !deleting,
                    border = BorderStroke(1.5.dp, ErrorRed),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = ErrorRed
                    )
                ) {

                    Text(
                        "Delete Task",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        datePickerState.selectedDateMillis?.let {
                            dueDate = formatDate(it)
                        }

                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = Primary)
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Cancel", color = TextGray)
                }
            }
        ) {

            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = Primary,
                    todayDateBorderColor = Primary,
                    todayContentColor = Primary
                )
            )
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                if (!deleting) {
                    showDeleteDialog = false
                }
            },
            title = {
                Text("Delete this task?")
            },
            text = {
                Text(
                    "\"$title\" will be removed from the database. This can't be undone."
                )
            },
            confirmButton = {

                TextButton(
                    enabled = !deleting && !updating,
                    onClick = {

                        if (!deleting) {

                            deleting = true

                            taskRef.delete()
                                .addOnSuccessListener {

                                    deleting = false
                                    showDeleteDialog = false

                                    Toast.makeText(
                                        context,
                                        "Task deleted successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    onBack()
                                }
                                .addOnFailureListener {

                                    deleting = false

                                    Toast.makeText(
                                        context,
                                        "Failed to delete. Try again.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        }
                    }
                ) {

                    Text(
                        if (deleting) "Deleting..." else "Delete",
                        color = ErrorRed
                    )
                }
            },
            dismissButton = {

                TextButton(
                    enabled = !deleting,
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }
}

@Composable
fun DetailRow(
    label: String,
    content: @Composable () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            label,
            color = Color(0xFF3A463E),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        content()
    }
}
