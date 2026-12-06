
package com.example.schedly

import android.app.TimePickerDialog
import android.widget.Toast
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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.schedly.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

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

    var dueTime by remember { mutableStateOf("") }

    var titleError by remember { mutableStateOf(false) }
    var courseError by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    val dueDate = datePickerState.selectedDateMillis
        ?.let { formatDate(it) } ?: ""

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

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                DropdownPill(
                    priority,
                    listOf("High", "Medium", "Low"),
                    Modifier.weight(1f)
                ) {
                    priority = it
                }

                DropdownPill(
                    status,
                    listOf("Not Started", "In Progress", "Completed"),
                    Modifier.weight(1f)
                ) {
                    status = it
                }
            }

            // Due Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Due Date:",
                    color = TextDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (dueDate.isEmpty()) "Pick a date" else dueDate,
                    color = TextDark,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .background(
                            Color.White,
                            RoundedCornerShape(50)
                        )
                        .padding(
                            horizontal = 16.dp,
                            vertical = 9.dp
                        )
                )
            }

            if (dateError) {
                ErrorText("Due date is required")
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(20.dp)
                    )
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

            // Due Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Due Time:",
                    color = TextDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = {
                        timePickerDialog.show()
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = TextDark
                    )
                ) {
                    Text(
                        if (dueTime.isEmpty()) {
                            "Pick a time"
                        } else {
                            dueTime
                        }
                    )
                }
            }

            // Save Task
            Button(
                onClick = {

                    titleError = title.isBlank()
                    courseError = course.isBlank()
                    dateError = dueDate.isEmpty()

                    if (user == null) {

                        Toast.makeText(
                            context,
                            "Please sign in before adding a task.",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@Button
                    }

                    if (
                        !titleError &&
                        !courseError &&
                        !dateError &&
                        !isSaving
                    ) {

                        isSaving = true

                        val task = hashMapOf(
                            "title" to title.trim(),
                            "course" to course.trim(),
                            "description" to description.trim(),
                            "dueDate" to dueDate,
                            "dueTime" to dueTime,
                            "priority" to priority,
                            "status" to status,
                            "ownerId" to user.uid
                        )

                        db.collection("tasks")
                            .add(task)
                            .addOnSuccessListener {

                                isSaving = false

                                Toast.makeText(
                                    context,
                                    "Task added successfully!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                onBack()
                            }
                            .addOnFailureListener { e ->

                                isSaving = false

                                Toast.makeText(
                                    context,
                                    "Failed to save task. Please try again.",
                                    Toast.LENGTH_LONG
                                ).show()

                                android.util.Log.e(
                                    "Schedly",
                                    "Failed to add task",
                                    e
                                )
                            }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary
                )
            ) {

                Text(
                    if (isSaving) "Saving..." else "Save Task",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
