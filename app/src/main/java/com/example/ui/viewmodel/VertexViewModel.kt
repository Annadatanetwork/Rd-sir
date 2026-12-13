package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AnnouncementEntity
import com.example.data.model.CourseEntity
import com.example.data.model.LessonEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.StudentProfileEntity
import com.example.data.model.TeacherDoubtEntity
import com.example.data.repository.VertexRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainNavTab {
    HOME,
    COURSES,
    MY_COURSES,
    RESOURCES,
    MORE
}

enum class SubScreen {
    MAIN,
    COURSE_DETAIL,
    VIDEO_PLAYER,
    TALK_TO_TEACHER,
    ANNOUNCEMENTS,
    ABOUT_LEADERSHIP,
    PROFILE,
    ADMIN_PANEL
}

data class VertexUiState(
    val courses: List<CourseEntity> = emptyList(),
    val featuredCourses: List<CourseEntity> = emptyList(),
    val enrolledCourses: List<CourseEntity> = emptyList(),
    val resources: List<ResourceEntity> = emptyList(),
    val announcements: List<AnnouncementEntity> = emptyList(),
    val featuredAnnouncements: List<AnnouncementEntity> = emptyList(),
    val doubts: List<TeacherDoubtEntity> = emptyList(),
    val profile: StudentProfileEntity = StudentProfileEntity(),

    // Navigation & Drilldown
    val activeTab: MainNavTab = MainNavTab.HOME,
    val activeSubScreen: SubScreen = SubScreen.MAIN,
    val selectedCourseId: String? = null,
    val selectedCourse: CourseEntity? = null,
    val selectedCourseLessons: List<LessonEntity> = emptyList(),
    val selectedLesson: LessonEntity? = null,

    // Video Player State
    val isPlaying: Boolean = true,
    val playerCurrentSec: Int = 120,
    val playerSpeed: Float = 1.0f,
    val playerQuality: String = "1080p",

    // Filters
    val searchQuery: String = "",
    val classFilter: String = "All",
    val subjectFilter: String = "All",
    val teacherFilter: String = "All",
    val pricingFilter: String = "All",
    val resourceTypeFilter: String = "All",

    // Modals / Overlays
    val isSearchOpen: Boolean = false,
    val isNotificationsOpen: Boolean = false,
    val isDoubtDialogOpen: Boolean = false,
    val isAuthDialogOpen: Boolean = false,
    val isPaymentDialogOpen: Boolean = false,
    val pendingPaidCourse: CourseEntity? = null,
    val previewResource: ResourceEntity? = null,

    // Feedback
    val userNotificationMessage: String? = null
)

class VertexViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VertexRepository

    private val _uiState = MutableStateFlow(VertexUiState())
    val uiState: StateFlow<VertexUiState> = _uiState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = VertexRepository(database)

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            observeData()
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            repository.allCourses.collect { courses ->
                _uiState.update { current ->
                    current.copy(
                        courses = courses,
                        selectedCourse = courses.find { it.id == current.selectedCourseId } ?: current.selectedCourse
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.featuredCourses.collect { featured ->
                _uiState.update { it.copy(featuredCourses = featured) }
            }
        }
        viewModelScope.launch {
            repository.enrolledCourses.collect { enrolled ->
                _uiState.update { it.copy(enrolledCourses = enrolled) }
            }
        }
        viewModelScope.launch {
            repository.allResources.collect { resources ->
                _uiState.update { it.copy(resources = resources) }
            }
        }
        viewModelScope.launch {
            repository.allAnnouncements.collect { announcements ->
                _uiState.update {
                    it.copy(
                        announcements = announcements,
                        featuredAnnouncements = announcements.filter { a -> a.isFeatured }
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.allDoubts.collect { doubts ->
                _uiState.update { it.copy(doubts = doubts) }
            }
        }
        viewModelScope.launch {
            repository.studentProfile.collect { profile ->
                if (profile != null) {
                    _uiState.update { it.copy(profile = profile) }
                }
            }
        }
    }

    fun selectTab(tab: MainNavTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                activeSubScreen = SubScreen.MAIN
            )
        }
    }

    fun openSubScreen(screen: SubScreen) {
        _uiState.update { it.copy(activeSubScreen = screen) }
    }

    fun navigateBack() {
        _uiState.update { current ->
            if (current.activeSubScreen == SubScreen.VIDEO_PLAYER) {
                current.copy(activeSubScreen = SubScreen.COURSE_DETAIL)
            } else {
                current.copy(activeSubScreen = SubScreen.MAIN)
            }
        }
    }

    fun selectCourse(courseId: String) {
        viewModelScope.launch {
            val course = _uiState.value.courses.find { it.id == courseId }
            val lessons = repository.getLessonsForCourse(courseId).first()
            _uiState.update {
                it.copy(
                    selectedCourseId = courseId,
                    selectedCourse = course,
                    selectedCourseLessons = lessons,
                    activeSubScreen = SubScreen.COURSE_DETAIL
                )
            }
        }
    }

    fun selectLesson(lesson: LessonEntity) {
        _uiState.update {
            it.copy(
                selectedLesson = lesson,
                activeSubScreen = SubScreen.VIDEO_PLAYER,
                isPlaying = true,
                playerCurrentSec = 0
            )
        }
    }

    fun playNextLesson() {
        val currentLesson = _uiState.value.selectedLesson ?: return
        val lessons = _uiState.value.selectedCourseLessons
        val currentIndex = lessons.indexOfFirst { it.id == currentLesson.id }
        if (currentIndex != -1 && currentIndex < lessons.size - 1) {
            selectLesson(lessons[currentIndex + 1])
        }
    }

    fun playPreviousLesson() {
        val currentLesson = _uiState.value.selectedLesson ?: return
        val lessons = _uiState.value.selectedCourseLessons
        val currentIndex = lessons.indexOfFirst { it.id == currentLesson.id }
        if (currentIndex > 0) {
            selectLesson(lessons[currentIndex - 1])
        }
    }

    fun togglePlayback() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun setPlayerSpeed(speed: Float) {
        _uiState.update { it.copy(playerSpeed = speed) }
    }

    fun setPlayerQuality(quality: String) {
        _uiState.update { it.copy(playerQuality = quality) }
    }

    fun seekPlayer(sec: Int) {
        _uiState.update { it.copy(playerCurrentSec = sec) }
    }

    fun markCurrentLessonCompleted() {
        val lesson = _uiState.value.selectedLesson ?: return
        val courseId = _uiState.value.selectedCourseId ?: return
        viewModelScope.launch {
            repository.markLessonCompleted(lesson.id, courseId, true)
            // Reload lessons
            val updatedLessons = repository.getLessonsForCourse(courseId).first()
            _uiState.update {
                it.copy(
                    selectedCourseLessons = updatedLessons,
                    selectedLesson = updatedLessons.find { l -> l.id == lesson.id },
                    userNotificationMessage = "Lesson Completed! +50 XP added to your profile."
                )
            }
        }
    }

    fun enrollCourse(course: CourseEntity) {
        if (!course.isFree && !course.isEnrolled) {
            // Paid course requires enrollment flow
            _uiState.update { it.copy(isPaymentDialogOpen = true, pendingPaidCourse = course) }
            return
        }
        viewModelScope.launch {
            repository.enrollInCourse(course.id)
            _uiState.update {
                it.copy(userNotificationMessage = "Successfully enrolled in ${course.title}!")
            }
            selectCourse(course.id)
        }
    }

    fun confirmPaidCourseEnrollment(course: CourseEntity) {
        viewModelScope.launch {
            repository.enrollInCourse(course.id)
            _uiState.update {
                it.copy(
                    isPaymentDialogOpen = false,
                    pendingPaidCourse = null,
                    userNotificationMessage = "Enrollment confirmed for ${course.title}! Welcome aboard."
                )
            }
            selectCourse(course.id)
        }
    }

    fun closePaymentDialog() {
        _uiState.update { it.copy(isPaymentDialogOpen = false, pendingPaidCourse = null) }
    }

    fun submitDoubt(
        subject: String,
        category: String,
        courseTitle: String?,
        messageText: String
    ) {
        val studentName = _uiState.value.profile.name
        viewModelScope.launch {
            repository.submitDoubt(
                studentName = studentName,
                subject = subject,
                category = category,
                courseTitle = courseTitle,
                messageText = messageText
            )
            _uiState.update {
                it.copy(
                    isDoubtDialogOpen = false,
                    userNotificationMessage = "Doubt submitted! Aditya Sir or RD Sir will review and respond shortly."
                )
            }
        }
    }

    fun replyToDoubtAsTeacher(doubtId: String, reply: String, teacherName: String) {
        viewModelScope.launch {
            repository.replyToDoubt(doubtId, reply, teacherName)
            _uiState.update {
                it.copy(userNotificationMessage = "Teacher reply sent to student.")
            }
        }
    }

    fun completePracticeResource(resource: ResourceEntity) {
        viewModelScope.launch {
            repository.completeDppPractice(xpGain = 100)
            _uiState.update {
                it.copy(
                    userNotificationMessage = "Practice DPP Completed! +100 XP awarded to your streak."
                )
            }
        }
    }

    fun setPreviewResource(resource: ResourceEntity?) {
        _uiState.update { it.copy(previewResource = resource) }
    }

    fun toggleDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(isDark)
        }
    }

    fun toggleAdminMode(isAdmin: Boolean) {
        viewModelScope.launch {
            repository.setAdminMode(isAdmin)
            _uiState.update {
                it.copy(
                    userNotificationMessage = if (isAdmin) "Admin Mode Activated" else "Switched to Student Mode"
                )
            }
        }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch {
            repository.updateProfile(name, email)
            _uiState.update {
                it.copy(userNotificationMessage = "Profile updated successfully.")
            }
        }
    }

    // Filters
    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setClassFilter(classLvl: String) {
        _uiState.update { it.copy(classFilter = classLvl) }
    }

    fun setSubjectFilter(subject: String) {
        _uiState.update { it.copy(subjectFilter = subject) }
    }

    fun setTeacherFilter(teacher: String) {
        _uiState.update { it.copy(teacherFilter = teacher) }
    }

    fun setPricingFilter(pricing: String) {
        _uiState.update { it.copy(pricingFilter = pricing) }
    }

    fun setResourceTypeFilter(type: String) {
        _uiState.update { it.copy(resourceTypeFilter = type) }
    }

    fun openSearch(open: Boolean) {
        _uiState.update { it.copy(isSearchOpen = open) }
    }

    fun openNotifications(open: Boolean) {
        _uiState.update { it.copy(isNotificationsOpen = open) }
    }

    fun openDoubtDialog(open: Boolean) {
        _uiState.update { it.copy(isDoubtDialogOpen = open) }
    }

    fun openAuthDialog(open: Boolean) {
        _uiState.update { it.copy(isAuthDialogOpen = open) }
    }

    fun clearNotificationMessage() {
        _uiState.update { it.copy(userNotificationMessage = null) }
    }

    // Admin operations
    fun adminAddCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.createCourse(course)
            _uiState.update { it.copy(userNotificationMessage = "New course published: ${course.title}") }
        }
    }

    fun adminDeleteCourse(courseId: String) {
        viewModelScope.launch {
            repository.deleteCourse(courseId)
            _uiState.update { it.copy(userNotificationMessage = "Course removed.") }
        }
    }

    fun adminAddResource(resource: ResourceEntity) {
        viewModelScope.launch {
            repository.addResource(resource)
            _uiState.update { it.copy(userNotificationMessage = "New ${resource.resourceType} resource published.") }
        }
    }

    fun adminPostAnnouncement(announcement: AnnouncementEntity) {
        viewModelScope.launch {
            repository.postAnnouncement(announcement)
            _uiState.update { it.copy(userNotificationMessage = "Announcement broadcasted to students.") }
        }
    }
}
