package com.example.schedly

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.schedly.ui.theme.*

@Composable
fun TasksScreen(onBack: () -> Unit, onAddClick: () -> Unit, onTaskClick: (String) -> Unit) {
    val tasks = listOf<Task>()

    var selectedFilter by remember { mutableStateOf("All") }

    val shownTasks = when (selectedFilter) {
        "Pending" -> tasks.filter { it.status != "Completed" }
        "Completed" -> tasks.filter { it.status == "Completed" }
        else -> tasks
    }.sortedBy { it.dueDate }

    val cardColors = listOf(CardPink, CardGreen, CardPurple, CardYellow)
    val dotColors = listOf(Color(0xFFC2414F), Primary, Color(0xFF6B4BB3), Color(0xFFB58A00))

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader("My Tasks", onBack)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${shownTasks.size} tasks", color = TextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Text("+ Add Task", fontWeight = FontWeight.SemiBold)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Pending", "Completed").forEach { filter ->
                    FilterButton(filter, selectedFilter == filter) { selectedFilter = filter }
                }
            }

            if (shownTasks.isEmpty()) {
                CenterMessage("No tasks here yet. Tap Add Task to create one.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(shownTasks) { index, task ->
                        TimelineTaskCard(
                            task,
                            cardColors[index % cardColors.size],
                            dotColors[index % dotColors.size]
                        ) {
                            onTaskClick(task.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (selected) TextDark else BorderGray),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) TextDark else Color.White,
            contentColor = if (selected) Color.White else TextDark
        )
    ) {
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun TimelineTaskCard(task: Task, cardColor: Color, dotColor: Color, onClick: () -> Unit) {
    val parts = task.dueDate.split("/")
    val day = parts.getOrNull(2)?.toIntOrNull()?.toString() ?: ""
    val month = monthName(parts.getOrNull(1))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .width(48.dp)
                .fillMaxHeight()
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(day, color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(month, color = TextGray, fontSize = 12.sp)
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(dotColor, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(BorderGray)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(cardColor)
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(task.course, color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    task.priority,
                    color = priorityColor(task.priority),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(task.title, color = Color(0xFF2A352D), fontSize = 14.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Due ${task.dueDate}", color = Color(0xFF3A463E), fontSize = 12.sp)
                Text(
                    task.status,
                    color = TextDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

fun monthName(number: String?): String {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val index = number?.toIntOrNull() ?: return ""
    return months.getOrNull(index - 1) ?: ""
}
