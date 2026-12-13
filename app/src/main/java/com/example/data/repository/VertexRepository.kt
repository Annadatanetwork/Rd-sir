package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AnnouncementEntity
import com.example.data.model.CourseEntity
import com.example.data.model.LessonEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.StudentProfileEntity
import com.example.data.model.TeacherDoubtEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class VertexRepository(private val db: AppDatabase) {

    private val courseDao = db.courseDao()
    private val lessonDao = db.lessonDao()
    private val resourceDao = db.resourceDao()
    private val announcementDao = db.announcementDao()
    private val doubtDao = db.teacherDoubtDao()
    private val profileDao = db.studentProfileDao()

    val allCourses: Flow<List<CourseEntity>> = courseDao.getAllCourses()
    val featuredCourses: Flow<List<CourseEntity>> = courseDao.getFeaturedCourses()
    val enrolledCourses: Flow<List<CourseEntity>> = courseDao.getEnrolledCourses()
    val allResources: Flow<List<ResourceEntity>> = resourceDao.getAllResources()
    val allAnnouncements: Flow<List<AnnouncementEntity>> = announcementDao.getAllAnnouncements()
    val featuredAnnouncements: Flow<List<AnnouncementEntity>> = announcementDao.getFeaturedAnnouncements()
    val allDoubts: Flow<List<TeacherDoubtEntity>> = doubtDao.getAllDoubts()
    val studentProfile: Flow<StudentProfileEntity?> = profileDao.getProfile()

    fun getCourseById(id: String): Flow<CourseEntity?> = courseDao.getCourseById(id)
    fun getLessonsForCourse(courseId: String): Flow<List<LessonEntity>> = lessonDao.getLessonsForCourse(courseId)
    fun getLessonById(id: String): Flow<LessonEntity?> = lessonDao.getLessonById(id)
    fun getResourcesByType(type: String): Flow<List<ResourceEntity>> = resourceDao.getResourcesByType(type)
    fun getResourcesForCourse(courseId: String): Flow<List<ResourceEntity>> = resourceDao.getResourcesForCourse(courseId)

    suspend fun enrollInCourse(courseId: String) = withContext(Dispatchers.IO) {
        courseDao.enrollInCourse(courseId)
    }

    suspend fun markLessonCompleted(lessonId: String, courseId: String, completed: Boolean) = withContext(Dispatchers.IO) {
        lessonDao.markLessonCompleted(lessonId, completed)
        val completedCount = lessonDao.getCompletedCount(courseId)
        val total = lessonDao.getTotalCount(courseId)
        val progress = if (total > 0) (completedCount * 100) / total else 0
        courseDao.updateCourseProgress(courseId, progress, completedCount)

        if (completed) {
            profileDao.recordLessonCompleted(xpAward = 50)
        }
    }

    suspend fun completeDppPractice(xpGain: Int = 100) = withContext(Dispatchers.IO) {
        profileDao.recordDppCompleted(xpGain)
    }

    suspend fun submitDoubt(
        studentName: String,
        subject: String,
        category: String,
        courseTitle: String?,
        messageText: String
    ) = withContext(Dispatchers.IO) {
        val doubt = TeacherDoubtEntity(
            id = "d_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
            studentName = studentName,
            subject = subject,
            category = category,
            courseTitle = courseTitle,
            messageText = messageText,
            status = "PENDING",
            timestamp = System.currentTimeMillis()
        )
        doubtDao.insertDoubt(doubt)
        profileDao.addXp(25) // Gamification award for asking questions
    }

    suspend fun replyToDoubt(doubtId: String, reply: String, teacherName: String) = withContext(Dispatchers.IO) {
        doubtDao.replyToDoubt(doubtId, reply, teacherName)
    }

    suspend fun createCourse(course: CourseEntity) = withContext(Dispatchers.IO) {
        courseDao.insertCourse(course)
    }

    suspend fun deleteCourse(courseId: String) = withContext(Dispatchers.IO) {
        courseDao.deleteCourseById(courseId)
    }

    suspend fun addLesson(lesson: LessonEntity) = withContext(Dispatchers.IO) {
        lessonDao.insertLesson(lesson)
    }

    suspend fun addResource(resource: ResourceEntity) = withContext(Dispatchers.IO) {
        resourceDao.insertResource(resource)
    }

    suspend fun postAnnouncement(announcement: AnnouncementEntity) = withContext(Dispatchers.IO) {
        announcementDao.insertAnnouncement(announcement)
    }

    suspend fun deleteAnnouncement(id: String) = withContext(Dispatchers.IO) {
        announcementDao.deleteAnnouncement(id)
    }

    suspend fun setDarkMode(isDark: Boolean) = withContext(Dispatchers.IO) {
        profileDao.setDarkMode(isDark)
    }

    suspend fun setAdminMode(isAdmin: Boolean) = withContext(Dispatchers.IO) {
        profileDao.setAdminMode(isAdmin)
    }

    suspend fun updateProfile(name: String, email: String) = withContext(Dispatchers.IO) {
        profileDao.updateNameAndEmail(name, email)
    }

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        if (courseDao.count() > 0) return@withContext

        // Initial Profile
        profileDao.insertOrUpdateProfile(
            StudentProfileEntity(
                id = 1,
                name = "Aarav Sharma",
                email = "aarav.student@vertexacademy.in",
                xp = 650,
                streakDays = 5,
                completedLessonsCount = 6,
                dppsCompletedCount = 4,
                badgesEarnedCsv = "First Lesson,Practice Starter,Consistent Learner,7-Day Streak",
                isDarkMode = false,
                isAdminMode = false
            )
        )

        // Seed Courses
        val courses = listOf(
            CourseEntity(
                id = "c1",
                title = "Foundation Physics: Laws of Motion & Kinematics",
                teacher = "RD Sir",
                classLevel = "Class 11",
                subject = "Physics",
                description = "Deep dive into classical mechanics, Newton's laws, friction, impulse, and kinematic equations with conceptual problem solving.",
                isFree = true,
                price = 0,
                isFeatured = true,
                isEnrolled = true,
                progressPercent = 40,
                totalLessons = 5,
                completedLessons = 2,
                badgeText = "Most Popular"
            ),
            CourseEntity(
                id = "c2",
                title = "Board Master Series: Science & Mathematics",
                teacher = "Aditya Sir",
                classLevel = "Class 10",
                subject = "Science",
                description = "Complete syllabus coverage for Class 10 Board exams focusing on concept clarity, regular practice problems, and step-by-step solutions.",
                isFree = true,
                price = 0,
                isFeatured = true,
                isEnrolled = true,
                progressPercent = 25,
                totalLessons = 4,
                completedLessons = 1,
                badgeText = "Featured"
            ),
            CourseEntity(
                id = "c3",
                title = "Advanced Electrostatics & Current Electricity",
                teacher = "RD Sir",
                classLevel = "Class 12",
                subject = "Physics",
                description = "Rigorous mastery of Coulomb's law, Gauss's law, electric potential, capacitance, and Kirchhoff's circuit rules.",
                isFree = false,
                price = 1499,
                isFeatured = true,
                isEnrolled = false,
                progressPercent = 0,
                totalLessons = 6,
                completedLessons = 0,
                badgeText = "Comprehensive"
            ),
            CourseEntity(
                id = "c4",
                title = "Calculus & Coordinate Geometry Mastery",
                teacher = "Aditya Sir",
                classLevel = "Class 12",
                subject = "Mathematics",
                description = "Comprehensive module on limits, derivatives, applications of derivatives, integrals, straight lines, and conic sections.",
                isFree = true,
                price = 0,
                isFeatured = true,
                isEnrolled = true,
                progressPercent = 50,
                totalLessons = 4,
                completedLessons = 2,
                badgeText = "Recommended"
            ),
            CourseEntity(
                id = "c5",
                title = "Class 9 Conceptual Physics: Motion & Forces",
                teacher = "RD Sir",
                classLevel = "Class 9",
                subject = "Physics",
                description = "Foundational concepts for Class 9 students covering uniform motion, acceleration, force, momentum, and universal gravitation.",
                isFree = true,
                price = 0,
                isFeatured = false,
                isEnrolled = false,
                progressPercent = 0,
                totalLessons = 4,
                completedLessons = 0,
                badgeText = "Foundation"
            ),
            CourseEntity(
                id = "c6",
                title = "Polynomials, Quadratic Equations & Real Numbers",
                teacher = "Aditya Sir",
                classLevel = "Class 10",
                subject = "Mathematics",
                description = "Structured algebraic foundations, factor theorem, roots of quadratic equations, and arithmetic progressions with DPP practice.",
                isFree = false,
                price = 999,
                isFeatured = false,
                isEnrolled = false,
                progressPercent = 0,
                totalLessons = 5,
                completedLessons = 0,
                badgeText = "In-Depth"
            )
        )
        courseDao.insertCourses(courses)

        // Seed Lessons
        val lessons = listOf(
            LessonEntity(
                id = "l_c1_1",
                courseId = "c1",
                title = "Introduction to 1D Motion & Frame of Reference",
                durationMinutes = 42,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                orderIndex = 1,
                isCompleted = true,
                description = "Understanding position vectors, displacement vs distance, and inertial reference frames.",
                notesSummary = "Core takeaways: Displacement is a state function; velocity is the time derivative of displacement."
            ),
            LessonEntity(
                id = "l_c1_2",
                courseId = "c1",
                title = "Newton's First & Second Laws with Free Body Diagrams",
                durationMinutes = 50,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                orderIndex = 2,
                isCompleted = true,
                description = "Mastering force resolution, normal contact forces, tension in strings, and Newton's second law formulation.",
                notesSummary = "Sum of external forces = mass * acceleration. Always establish a clear orthogonal coordinate axis."
            ),
            LessonEntity(
                id = "l_c1_3",
                courseId = "c1",
                title = "Friction: Static, Kinetic and Angle of Repose",
                durationMinutes = 48,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                orderIndex = 3,
                isCompleted = false,
                description = "Self-adjusting nature of static friction, limiting friction threshold, and coefficient calculations on inclined planes.",
                notesSummary = "f_s <= mu_s * N. Kinetic friction remains nearly independent of contact area."
            ),
            LessonEntity(
                id = "l_c1_4",
                courseId = "c1",
                title = "Work-Energy Theorem & Conservative Forces",
                durationMinutes = 45,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                orderIndex = 4,
                isCompleted = false,
                description = "Line integral of force, scalar dot products, and energy conservation across closed systems.",
                notesSummary = "Work done by all forces equals the change in kinetic energy: W_net = Delta K."
            ),
            LessonEntity(
                id = "l_c1_5",
                courseId = "c1",
                title = "Circular Motion: Centripetal & Tangential Acceleration",
                durationMinutes = 52,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                orderIndex = 5,
                isCompleted = false,
                description = "Dynamics of banking of roads, conical pendulums, and centrifugal pseudo-forces in rotating frames.",
                notesSummary = "a_c = v^2 / r directed inward toward curvature center."
            ),

            // c2 lessons
            LessonEntity(
                id = "l_c2_1",
                courseId = "c2",
                title = "Chemical Reactions & Equations: Balancing Fundamentals",
                durationMinutes = 38,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                orderIndex = 1,
                isCompleted = true,
                description = "Law of conservation of mass, oxidation-reduction concepts, and balancing techniques.",
                notesSummary = "Classify reactions into combination, decomposition, displacement, and double displacement."
            ),
            LessonEntity(
                id = "l_c2_2",
                courseId = "c2",
                title = "Acids, Bases and Salts: pH Scale & Indicators",
                durationMinutes = 44,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                orderIndex = 2,
                isCompleted = false,
                description = "Arrhenius theory, universal indicators, chlor-alkali process, and plaster of Paris chemistry.",
                notesSummary = "pH = -log[H+]. Neutral is 7; lower values indicate acidic character."
            ),
            LessonEntity(
                id = "l_c2_3",
                courseId = "c2",
                title = "Light: Reflection, Spherical Mirrors & Ray Diagrams",
                durationMinutes = 54,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                orderIndex = 3,
                isCompleted = false,
                description = "Concave and convex mirrors, mirror formula 1/f = 1/v + 1/u, and sign conventions.",
                notesSummary = "All distances measured from mirror pole along incident light are positive."
            ),
            LessonEntity(
                id = "l_c2_4",
                courseId = "c2",
                title = "Electricity: Ohm's Law, Resistance & Power",
                durationMinutes = 46,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                orderIndex = 4,
                isCompleted = false,
                description = "Current flow, drift velocity, resistivity factors, and series-parallel circuit problems.",
                notesSummary = "V = IR; Joule heating H = I^2 R t."
            ),

            // c4 lessons
            LessonEntity(
                id = "l_c4_1",
                courseId = "c4",
                title = "Limits, Continuity and L'Hopital's Rule",
                durationMinutes = 40,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                orderIndex = 1,
                isCompleted = true,
                description = "Evaluating indeterminate forms 0/0 and inf/inf, left and right hand limits, and piecewise functions.",
                notesSummary = "Continuity requires limit x->c f(x) == f(c)."
            ),
            LessonEntity(
                id = "l_c4_2",
                courseId = "c4",
                title = "Differentiation Rules: Chain Rule & Implicit Derivation",
                durationMinutes = 45,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                orderIndex = 2,
                isCompleted = true,
                description = "Product rule, quotient rule, logarithmic differentiation, and parametric equations.",
                notesSummary = "d/dx [f(g(x))] = f'(g(x)) * g'(x)."
            ),
            LessonEntity(
                id = "l_c4_3",
                courseId = "c4",
                title = "Applications of Derivatives: Maxima, Minima & Monotonicity",
                durationMinutes = 55,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                orderIndex = 3,
                isCompleted = false,
                description = "First and second derivative tests, points of inflection, and tangents/normals.",
                notesSummary = "Critical points occur where f'(x) = 0 or undefined."
            ),
            LessonEntity(
                id = "l_c4_4",
                courseId = "c4",
                title = "Definite Integrals & Fundamental Theorem of Calculus",
                durationMinutes = 60,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                orderIndex = 4,
                isCompleted = false,
                description = "Riemann sums, integration by parts, substitution method, and area under curves.",
                notesSummary = "Integral from a to b f(x) dx = F(b) - F(a) where F' = f."
            )
        )
        lessonDao.insertLessons(lessons)

        // Seed Resources (Notes, DPP, Practice Sheets, Modules, Question Banks, Revision Material)
        val resources = listOf(
            ResourceEntity(
                id = "res_1",
                courseId = "c1",
                title = "DPP 01: Kinematics & Velocity-Time Graphs",
                subject = "Physics",
                classLevel = "Class 11",
                resourceType = "DPP",
                date = "15 Sep 2026",
                fileSize = "1.8 MB",
                previewSnippet = "15 conceptual multi-choice problems and 5 numerical problems on acceleration, deceleration, and slope analysis of x-t and v-t diagrams."
            ),
            ResourceEntity(
                id = "res_2",
                courseId = "c1",
                title = "Comprehensive Formula Sheet: Laws of Motion",
                subject = "Physics",
                classLevel = "Class 11",
                resourceType = "Notes",
                date = "12 Sep 2026",
                fileSize = "2.4 MB",
                previewSnippet = "Key summary tables for equilibrium conditions, tension in strings with pulleys, wedge constraints, and friction coefficients."
            ),
            ResourceEntity(
                id = "res_3",
                courseId = "c2",
                title = "Practice Sheet: Chemical Reactions & Equation Balancing",
                subject = "Science",
                classLevel = "Class 10",
                resourceType = "Practice Sheets",
                date = "10 Sep 2026",
                fileSize = "1.2 MB",
                previewSnippet = "Step-by-step 30 chemical equations for practice covering redox reaction identification, precipitation, and thermal decomposition."
            ),
            ResourceEntity(
                id = "res_4",
                courseId = "c4",
                title = "Calculus Formula & Identities Handbook",
                subject = "Mathematics",
                classLevel = "Class 12",
                resourceType = "Revision Material",
                date = "08 Sep 2026",
                fileSize = "3.1 MB",
                previewSnippet = "Complete compilation of standard derivative formulas, trigonometric transforms, standard integral forms, and integration by parts rules."
            ),
            ResourceEntity(
                id = "res_5",
                courseId = "c2",
                title = "Class 10 Board Question Bank: 10-Year Chapterwise",
                subject = "Science",
                classLevel = "Class 10",
                resourceType = "Question Banks",
                date = "05 Sep 2026",
                fileSize = "4.5 MB",
                previewSnippet = "Categorized past questions for Class 10 Board examinations with official marking scheme hints and expected answers."
            ),
            ResourceEntity(
                id = "res_6",
                courseId = "c1",
                title = "Module 01: Mechanics & Newton's Principles",
                subject = "Physics",
                classLevel = "Class 11",
                resourceType = "Modules",
                date = "01 Sep 2026",
                fileSize = "6.2 MB",
                previewSnippet = "Structured theoretical textbook module authored by RD Sir with solved illustrations, conceptual cautions, and graded exercises."
            ),
            ResourceEntity(
                id = "res_7",
                courseId = "c4",
                title = "DPP 02: Applications of Derivatives & Rate Measure",
                subject = "Mathematics",
                classLevel = "Class 12",
                resourceType = "DPP",
                date = "02 Sep 2026",
                fileSize = "1.5 MB",
                previewSnippet = "Targeted practice on dy/dx as rate of change, marginal revenue, approximation errors, and finding tangent slopes."
            )
        )
        resourceDao.insertResources(resources)

        // Seed Announcements
        val announcements = listOf(
            AnnouncementEntity(
                id = "ann_1",
                title = "New DPP Batch Uploaded for Kinematics & Calculus",
                description = "Fresh Daily Practice Problem sets for Class 11 Physics and Class 12 Mathematics are now live in the Resources tab. Solve them today to boost your streak!",
                date = "Today, 10:00 AM",
                priority = "HIGH",
                category = "DPP Release",
                isFeatured = true
            ),
            AnnouncementEntity(
                id = "ann_2",
                title = "Welcome to Vertex Academy Learning Platform",
                description = "Learn concepts with clarity, practice regularly through curated DPPs, and improve every single day. Prepared under the mentorship of Aditya Sir and RD Sir.",
                date = "16 Sep 2026",
                priority = "NORMAL",
                category = "Platform Update",
                isFeatured = true
            ),
            AnnouncementEntity(
                id = "ann_3",
                title = "Sunday Doubt Clearance Schedule with RD Sir",
                description = "Submit all pending conceptual doubts in Mechanics & Electrostatics via the 'Talk to Teacher' section before Saturday evening for direct review.",
                date = "14 Sep 2026",
                priority = "UPDATE",
                category = "Doubt Sessions",
                isFeatured = false
            )
        )
        announcementDao.insertAnnouncements(announcements)

        // Seed Doubts
        val doubts = listOf(
            TeacherDoubtEntity(
                id = "d_init_1",
                studentName = "Aarav Sharma",
                subject = "Physics",
                category = "Doubt",
                courseTitle = "Foundation Physics: Laws of Motion & Kinematics",
                messageText = "Sir, in inclined plane problems, when does static friction act upward vs downward along the plane when an external force is applied?",
                status = "RESOLVED",
                teacherReply = "Hello Aarav! Static friction always opposes the impending relative motion. If the applied force pushes the block upward and exceeds mg sin(theta), friction acts downward. If the block tends to slide down due to gravity, friction acts upward along the incline.",
                replyTeacherName = "RD Sir",
                timestamp = System.currentTimeMillis() - 86400000L
            ),
            TeacherDoubtEntity(
                id = "d_init_2",
                studentName = "Aarav Sharma",
                subject = "Mathematics",
                category = "Question",
                courseTitle = "Calculus & Coordinate Geometry Mastery",
                messageText = "Aditya Sir, could you clarify when we should apply L'Hopital's rule vs algebraic factorization for trigonometric limits?",
                status = "RESOLVED",
                teacherReply = "Great question Aarav. Always check standard expansions or sin(x)/x -> 1 first as it's faster and avoids lengthy successive derivatives. Use L'Hopital only when trigonometric terms lead to 0/0 and single differentiation simplifies the denominator cleanly.",
                replyTeacherName = "Aditya Sir",
                timestamp = System.currentTimeMillis() - 43200000L
            )
        )
        doubts.forEach { doubtDao.insertDoubt(it) }
    }
}
