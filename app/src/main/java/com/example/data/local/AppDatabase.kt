package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AnnouncementEntity
import com.example.data.model.CourseEntity
import com.example.data.model.LessonEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.StudentProfileEntity
import com.example.data.model.TeacherDoubtEntity

@Database(
    entities = [
        CourseEntity::class,
        LessonEntity::class,
        ResourceEntity::class,
        AnnouncementEntity::class,
        TeacherDoubtEntity::class,
        StudentProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun lessonDao(): LessonDao
    abstract fun resourceDao(): ResourceDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun teacherDoubtDao(): TeacherDoubtDao
    abstract fun studentProfileDao(): StudentProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vertex_academy_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
