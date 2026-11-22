package com.example.studytasks

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studytasks.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.dataObjects
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.catch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    onAddClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onTaskClick: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val db = Firebase.firestore
    val user = auth.currentUser
    val userName = user?.displayName?.takeIf { it.isNotBlank() } ?: "there"

    val tasks by remember(user?.uid) {
        db.collection("tasks")
            .whereEqualTo("ownerId", user?.uid)
            .dataObjects<Task>()
            .catch { e ->
                Log.w("Schedly", "Reading tasks failed", e)
                emit(emptyList())
            }
    }.collectAsState(initial = emptyList())

    val nextTask = tasks.filter { it.status != "Completed" }.minByOrNull { it.dueDate }
    val completed = tasks.count { it.status == "Completed" }
    val inProgress = tasks.count { it.status == "In Progress" }
    val notStarted = tasks.count { it.status == "Not Started" }
    val highPriority = tasks.count { it.priority == "High" && it.status != "Completed" }

    val calendar = Calendar.getInstance(Locale.US)
    val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.US).format(calendar.time)
    val todayIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1
    calendar.add(Calendar.DAY_OF_MONTH, -todayIndex)
    val weekDays = (0..6).map {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        day
    }
    val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = Primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("+", fontSize = 28.sp)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(PrimaryLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        userName.first().uppercase(),
                        color = CompletedText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hello, $userName!", color = TextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Let's get your tasks done today", color = TextGray, fontSize = 13.sp)
                }
                TextButton(onClick = {
                    auth.signOut()
                    onSignOut()
                }) {
                    Text("Sign out", color = ErrorRed)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Primary, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(monthTitle, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0..6) {
                        val isToday = i == todayIndex
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isToday) Color.White else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                dayNames[i],
                                fontSize = 11.sp,
                                color = if (isToday) TextGray else Color(0xFFE3F1E0)
                            )
                            Text(
                                "${weekDays[i]}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isToday) TextDark else Color.White
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your next task", color = TextDark, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onSeeAllClick) {
                    Text("See all", color = Primary, fontWeight = FontWeight.SemiBold)
                }
            }
            NextTaskCard(nextTask, onTaskClick)

            Text("Tasks Progress", color = TextDark, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox("Completed", completed, CompletedBg, CompletedText, Modifier.weight(1f))
                StatBox("In Progress", inProgress, InProgressBg, InProgressText, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox("Not Started", notStarted, NotStartedBg, NotStartedText, Modifier.weight(1f))
                StatBox("High Priority", highPriority, HighBg, HighColor, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun NextTaskCard(task: Task?, onTaskClick: (String) -> Unit) {
    Column {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .height(8.dp)
                .background(CardYellow, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .fillMaxWidth()
                .height(8.dp)
                .background(CardPink, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        )
        if (task == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardPurple, RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                Text("No upcoming tasks. Tap + to add one.", color = TextGray, fontSize = 14.sp)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardPurple)
                    .clickable { onTaskClick(task.id) }
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${task.priority} Priority",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .background(priorityColor(task.priority), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
                Text(task.title, color = TextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(task.course, color = Color(0xFF4A3A73), fontSize = 14.sp)
                Text("Due ${task.dueDate}", color = TextDark, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun StatBox(label: String, value: Int, bg: Color, fg: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(bg, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text("$value", color = TextDark, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
fun StatusChip(status: String) {
    val bg = when (status) {
        "Completed" -> CompletedBg
        "In Progress" -> InProgressBg
        else -> NotStartedBg
    }
    val fg = when (status) {
        "Completed" -> CompletedText
        "In Progress" -> InProgressText
        else -> NotStartedText
    }
    Text(
        status,
        color = fg,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun CenterMessage(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = TextGray, fontSize = 15.sp)
    }
}

fun priorityColor(priority: String): Color {
    return when (priority) {
        "High" -> HighColor
        "Low" -> LowColor
        else -> MediumColor
    }
}