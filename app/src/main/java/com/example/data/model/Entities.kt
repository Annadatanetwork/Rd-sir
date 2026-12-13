package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val teacher: String,
    val classLevel: String,
    val subject: String,
    val description: String,
    val isFree: Boolean,
    val price: Int,
    val isFeatured: Boolean,
    val isEnrolled: Boolean,
    val progressPercent: Int,
    val totalLessons: Int,
    val completedLessons: Int,
    val badgeText: String = ""
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val title: String,
    val durationMinutes: Int,
    val videoUrl: String,
    val orderIndex: Int,
    val isCompleted: Boolean,
    val description: String,
    val notesSummary: String
)

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey val id: String,
    val courseId: String? = null,
    val title: String,
    val subject: String,
    val classLevel: String,
    val resourceType: String, // "Notes", "DPP", "Practice Sheets", "Modules", "Question Banks", "Revision Material"
    val date: String,
    val fileSize: String,
    val previewSnippet: String
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val date: String,
    val priority: String, // "HIGH", "NORMAL", "UPDATE"
    val category: String,
    val isFeatured: Boolean
)

@Entity(tableName = "teacher_doubts")
data class TeacherDoubtEntity(
    @PrimaryKey val id: String,
    val studentName: String,
    val subject: String,
    val category: String, // "Question", "Doubt", "Course Issue", "Resource Issue", "General Message"
    val courseTitle: String? = null,
    val messageText: String,
    val status: String = "PENDING", // "PENDING", "RESOLVED"
    val teacherReply: String? = null,
    val replyTeacherName: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Aarav Sharma",
    val email: String = "student@vertexacademy.in",
    val xp: Int = 420,
    val streakDays: Int = 5,
    val completedLessonsCount: Int = 4,
    val dppsCompletedCount: Int = 3,
    val badgesEarnedCsv: String = "First Lesson,Practice Starter,Consistent Learner",
    val isDarkMode: Boolean = false,
    val isAdminMode: Boolean = false
)
