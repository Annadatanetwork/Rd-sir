package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnnouncementEntity
import com.example.data.model.CourseEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.TeacherDoubtEntity
import com.example.ui.components.BadgePill
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.VertexEmerald
import com.example.ui.theme.VertexRose
import java.util.UUID

@Composable
fun AdminPanelScreen(
    courses: List<CourseEntity>,
    resources: List<ResourceEntity>,
    announcements: List<AnnouncementEntity>,
    doubts: List<TeacherDoubtEntity>,
    onAddCourse: (CourseEntity) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onAddResource: (ResourceEntity) -> Unit,
    onPostAnnouncement: (AnnouncementEntity) -> Unit,
    onReplyDoubt: (doubtId: String, reply: String, teacherName: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Doubts (${doubts.count { it.status == "PENDING" }})", "Courses", "Resources", "Announce")

    var isAddCourseOpen by remember { mutableStateOf(false) }
    var isAddResourceOpen by remember { mutableStateOf(false) }
    var isAddAnnouncementOpen by remember { mutableStateOf(false) }

    var selectedDoubtToReply by remember { mutableStateOf<TeacherDoubtEntity?>(null) }
    var teacherReplyText by remember { mutableStateOf("") }
    var replyingTeacherName by remember { mutableStateOf("Aditya Sir") }

    // Course form state
    var newCourseTitle by remember { mutableStateOf("") }
    var newCourseTeacher by remember { mutableStateOf("RD Sir") }
    var newCourseClass by remember { mutableStateOf("Class 11") }
    var newCourseSubject by remember { mutableStateOf("Physics") }
    var newCourseDesc by remember { mutableStateOf("") }
    var newCourseIsFree by remember { mutableStateOf(true) }

    // Resource form state
    var newResTitle by remember { mutableStateOf("") }
    var newResType by remember { mutableStateOf("DPP") }
    var newResSubject by remember { mutableStateOf("Physics") }
    var newResClass by remember { mutableStateOf("Class 11") }
    var newResSnippet by remember { mutableStateOf("") }

    // Announcement form state
    var newAnnTitle by remember { mutableStateOf("") }
    var newAnnDesc by remember { mutableStateOf("") }
    var newAnnPriority by remember { mutableStateOf("HIGH") }
    var newAnnCategory by remember { mutableStateOf("DPP Release") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("admin_panel_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Vertex Faculty & Admin Console",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Manage curricula, reply to student queries, and broadcast announcements",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 12.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                // Pending & All Student Doubts
                item {
                    Text(
                        text = "Student Doubts Queue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (doubts.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No Doubts Pending",
                            message = "All student queries have been responded to."
                        )
                    }
                } else {
                    items(doubts) { doubt ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${doubt.studentName} • ${doubt.subject}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    BadgePill(
                                        text = doubt.status,
                                        bgColor = if (doubt.status == "RESOLVED") VertexEmerald.copy(alpha = 0.2f) else VertexRose.copy(alpha = 0.2f),
                                        textColor = if (doubt.status == "RESOLVED") VertexEmerald else VertexRose
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = doubt.messageText,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                if (doubt.teacherReply != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Answer (${doubt.replyTeacherName}): ${doubt.teacherReply}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            selectedDoubtToReply = doubt
                                            teacherReplyText = ""
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Reply to Student", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Manage Courses
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Published Courses (${courses.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { isAddCourseOpen = true },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Course", fontSize = 12.sp)
                        }
                    }
                }

                items(courses) { course ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(course.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("${course.classLevel} • ${course.subject} • ${course.teacher}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteCourse(course.id) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            2 -> {
                // Manage Resources
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Resources (${resources.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { isAddResourceOpen = true },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Resource", fontSize = 12.sp)
                        }
                    }
                }

                items(resources) { res ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(res.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("${res.resourceType} • ${res.subject} • ${res.classLevel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            3 -> {
                // Manage Announcements
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Announcements (${announcements.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { isAddAnnouncementOpen = true },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Broadcast", fontSize = 12.sp)
                        }
                    }
                }

                items(announcements) { ann ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                BadgePill(text = ann.priority, bgColor = MaterialTheme.colorScheme.primary, textColor = androidx.compose.ui.graphics.Color.White)
                                Text(ann.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(ann.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Reply to Doubt Dialog
    if (selectedDoubtToReply != null) {
        val doubt = selectedDoubtToReply!!
        AlertDialog(
            onDismissRequest = { selectedDoubtToReply = null },
            title = { Text("Reply to ${doubt.studentName}") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Doubt: ${doubt.messageText}", style = MaterialTheme.typography.bodySmall)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = replyingTeacherName == "Aditya Sir",
                            onClick = { replyingTeacherName = "Aditya Sir" },
                            label = { Text("Aditya Sir") }
                        )
                        FilterChip(
                            selected = replyingTeacherName == "RD Sir",
                            onClick = { replyingTeacherName = "RD Sir" },
                            label = { Text("RD Sir") }
                        )
                    }

                    OutlinedTextField(
                        value = teacherReplyText,
                        onValueChange = { teacherReplyText = it },
                        placeholder = { Text("Write conceptual explanation and solution hint...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (teacherReplyText.isNotBlank()) {
                            onReplyDoubt(doubt.id, teacherReplyText, replyingTeacherName)
                            selectedDoubtToReply = null
                        }
                    }
                ) {
                    Text("Send Reply")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDoubtToReply = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Course Dialog
    if (isAddCourseOpen) {
        AlertDialog(
            onDismissRequest = { isAddCourseOpen = false },
            title = { Text("Publish New Course") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newCourseTitle,
                        onValueChange = { newCourseTitle = it },
                        label = { Text("Course Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newCourseDesc,
                        onValueChange = { newCourseDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = newCourseTeacher == "RD Sir", onClick = { newCourseTeacher = "RD Sir" }, label = { Text("RD Sir") })
                        FilterChip(selected = newCourseTeacher == "Aditya Sir", onClick = { newCourseTeacher = "Aditya Sir" }, label = { Text("Aditya Sir") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = newCourseClass == "Class 11", onClick = { newCourseClass = "Class 11" }, label = { Text("Class 11") })
                        FilterChip(selected = newCourseClass == "Class 12", onClick = { newCourseClass = "Class 12" }, label = { Text("Class 12") })
                        FilterChip(selected = newCourseClass == "Class 10", onClick = { newCourseClass = "Class 10" }, label = { Text("Class 10") })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCourseTitle.isNotBlank()) {
                            onAddCourse(
                                CourseEntity(
                                    id = "c_${System.currentTimeMillis()}",
                                    title = newCourseTitle,
                                    teacher = newCourseTeacher,
                                    classLevel = newCourseClass,
                                    subject = newCourseSubject,
                                    description = newCourseDesc,
                                    isFree = newCourseIsFree,
                                    price = 0,
                                    isFeatured = true,
                                    isEnrolled = false,
                                    progressPercent = 0,
                                    totalLessons = 4,
                                    completedLessons = 0,
                                    badgeText = "New"
                                )
                            )
                            isAddCourseOpen = false
                        }
                    }
                ) {
                    Text("Publish")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddCourseOpen = false }) { Text("Cancel") }
            }
        )
    }

    // Add Resource Dialog
    if (isAddResourceOpen) {
        AlertDialog(
            onDismissRequest = { isAddResourceOpen = false },
            title = { Text("Upload Resource / DPP") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newResTitle,
                        onValueChange = { newResTitle = it },
                        label = { Text("Resource Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newResSnippet,
                        onValueChange = { newResSnippet = it },
                        label = { Text("Preview Snippet / Questions") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DPP", "Notes", "Practice Sheets").forEach { type ->
                            FilterChip(selected = newResType == type, onClick = { newResType = type }, label = { Text(type) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newResTitle.isNotBlank()) {
                            onAddResource(
                                ResourceEntity(
                                    id = "res_${System.currentTimeMillis()}",
                                    courseId = null,
                                    title = newResTitle,
                                    subject = newResSubject,
                                    classLevel = newResClass,
                                    resourceType = newResType,
                                    date = "Today",
                                    fileSize = "2.1 MB",
                                    previewSnippet = newResSnippet
                                )
                            )
                            isAddResourceOpen = false
                        }
                    }
                ) {
                    Text("Upload")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddResourceOpen = false }) { Text("Cancel") }
            }
        )
    }

    // Add Announcement Dialog
    if (isAddAnnouncementOpen) {
        AlertDialog(
            onDismissRequest = { isAddAnnouncementOpen = false },
            title = { Text("Broadcast Announcement") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newAnnTitle,
                        onValueChange = { newAnnTitle = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newAnnDesc,
                        onValueChange = { newAnnDesc = it },
                        label = { Text("Details") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = newAnnPriority == "HIGH", onClick = { newAnnPriority = "HIGH" }, label = { Text("HIGH") })
                        FilterChip(selected = newAnnPriority == "NORMAL", onClick = { newAnnPriority = "NORMAL" }, label = { Text("NORMAL") })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newAnnTitle.isNotBlank()) {
                            onPostAnnouncement(
                                AnnouncementEntity(
                                    id = "ann_${System.currentTimeMillis()}",
                                    title = newAnnTitle,
                                    description = newAnnDesc,
                                    date = "Today",
                                    priority = newAnnPriority,
                                    category = newAnnCategory,
                                    isFeatured = true
                                )
                            )
                            isAddAnnouncementOpen = false
                        }
                    }
                ) {
                    Text("Broadcast")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddAnnouncementOpen = false }) { Text("Cancel") }
            }
        )
    }
}
