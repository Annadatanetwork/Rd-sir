package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.CourseEntity
import com.example.data.model.StudentProfileEntity
import com.example.data.repository.VertexRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: VertexRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = VertexRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read string from context verifies Vertex Academy app name`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Vertex Academy", appName)
    }

    @Test
    fun `seedInitialData populates courses, lessons, and leadership data`() = runBlocking {
        repository.seedInitialDataIfEmpty()

        val courses = repository.allCourses.first()
        assertTrue("Courses should be seeded", courses.isNotEmpty())

        val rdSirCourse = courses.find { it.teacher == "RD Sir" }
        assertNotNull("RD Sir course should exist", rdSirCourse)

        val adityaSirCourse = courses.find { it.teacher == "Aditya Sir" }
        assertNotNull("Aditya Sir course should exist", adityaSirCourse)

        val profile = repository.studentProfile.first()
        assertNotNull("Student profile should be seeded", profile)
        assertEquals("Aarav Sharma", profile?.name)
    }

    @Test
    fun `submitDoubt creates pending doubt and awards XP`() = runBlocking {
        repository.seedInitialDataIfEmpty()

        val initialProfile = repository.studentProfile.first()
        val initialXp = initialProfile?.xp ?: 0

        repository.submitDoubt(
            studentName = "Aarav Sharma",
            subject = "Physics",
            category = "Doubt",
            courseTitle = "Foundation Physics",
            messageText = "How do we resolve normal reaction on an inclined plane?"
        )

        val doubts = repository.allDoubts.first()
        val newDoubt = doubts.find { it.messageText.contains("inclined plane") }
        assertNotNull("Submitted doubt should be persisted", newDoubt)
        assertEquals("PENDING", newDoubt?.status)

        val updatedProfile = repository.studentProfile.first()
        assertTrue("Student XP should increase after asking question", (updatedProfile?.xp ?: 0) > initialXp)
    }
}
