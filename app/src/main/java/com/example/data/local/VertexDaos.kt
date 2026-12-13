package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AnnouncementEntity
import com.example.data.model.CourseEntity
import com.example.data.model.LessonEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.StudentProfileEntity
import com.example.data.model.TeacherDoubtEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY title ASC")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE isFeatured = 1 ORDER BY title ASC")
    fun getFeaturedCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE isEnrolled = 1 ORDER BY title ASC")
    fun getEnrolledCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
    fun getCourseById(id: String): Flow<CourseEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Query("DELETE FROM courses WHERE id = :id")
    suspend fun deleteCourseById(id: String)

    @Query("UPDATE courses SET isEnrolled = 1 WHERE id = :id")
    suspend fun enrollInCourse(id: String)

    @Query("UPDATE courses SET progressPercent = :progress, completedLessons = :completed WHERE id = :id")
    suspend fun updateCourseProgress(id: String, progress: Int, completed: Int)

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun count(): Int
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons WHERE courseId = :courseId ORDER BY orderIndex ASC")
    fun getLessonsForCourse(courseId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    fun getLessonById(lessonId: String): Flow<LessonEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: LessonEntity)

    @Query("UPDATE lessons SET isCompleted = :isCompleted WHERE id = :lessonId")
    suspend fun markLessonCompleted(lessonId: String, isCompleted: Boolean)

    @Query("SELECT COUNT(*) FROM lessons WHERE courseId = :courseId AND isCompleted = 1")
    suspend fun getCompletedCount(courseId: String): Int

    @Query("SELECT COUNT(*) FROM lessons WHERE courseId = :courseId")
    suspend fun getTotalCount(courseId: String): Int
}

@Dao
interface ResourceDao {
    @Query("SELECT * FROM resources ORDER BY title ASC")
    fun getAllResources(): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE resourceType = :type ORDER BY title ASC")
    fun getResourcesByType(type: String): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE courseId = :courseId ORDER BY title ASC")
    fun getResourcesForCourse(courseId: String): Flow<List<ResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResources(resources: List<ResourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(resource: ResourceEntity)

    @Query("SELECT COUNT(*) FROM resources")
    suspend fun count(): Int
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY id DESC")
    fun getAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements WHERE isFeatured = 1 ORDER BY id DESC")
    fun getFeaturedAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(announcements: List<AnnouncementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncement(id: String)

    @Query("SELECT COUNT(*) FROM announcements")
    suspend fun count(): Int
}

@Dao
interface TeacherDoubtDao {
    @Query("SELECT * FROM teacher_doubts ORDER BY timestamp DESC")
    fun getAllDoubts(): Flow<List<TeacherDoubtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubt(doubt: TeacherDoubtEntity)

    @Query("UPDATE teacher_doubts SET status = 'RESOLVED', teacherReply = :reply, replyTeacherName = :teacherName WHERE id = :id")
    suspend fun replyToDoubt(id: String, reply: String, teacherName: String)

    @Query("SELECT COUNT(*) FROM teacher_doubts")
    suspend fun count(): Int
}

@Dao
interface StudentProfileDao {
    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<StudentProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: StudentProfileEntity)

    @Query("UPDATE student_profile SET xp = xp + :amount WHERE id = 1")
    suspend fun addXp(amount: Int)

    @Query("UPDATE student_profile SET completedLessonsCount = completedLessonsCount + 1, xp = xp + :xpAward WHERE id = 1")
    suspend fun recordLessonCompleted(xpAward: Int = 50)

    @Query("UPDATE student_profile SET dppsCompletedCount = dppsCompletedCount + 1, xp = xp + :xpAward WHERE id = 1")
    suspend fun recordDppCompleted(xpAward: Int = 100)

    @Query("UPDATE student_profile SET isDarkMode = :isDark WHERE id = 1")
    suspend fun setDarkMode(isDark: Boolean)

    @Query("UPDATE student_profile SET isAdminMode = :isAdmin WHERE id = 1")
    suspend fun setAdminMode(isAdmin: Boolean)

    @Query("UPDATE student_profile SET name = :name, email = :email WHERE id = 1")
    suspend fun updateNameAndEmail(name: String, email: String)
}
