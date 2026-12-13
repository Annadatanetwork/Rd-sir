package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.ui.components.GlobalSearchDialog
import com.example.ui.components.NotificationsDialog
import com.example.ui.components.PaymentEnrollmentDialog
import com.example.ui.components.ResourcePreviewDialog
import com.example.ui.components.VertexBottomNavBar
import com.example.ui.components.VertexTopBar
import com.example.ui.screens.AboutLeadershipScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreMenuScreen
import com.example.ui.screens.MyCoursesScreen
import com.example.ui.screens.ProfileAuthScreen
import com.example.ui.screens.ResourcesScreen
import com.example.ui.screens.TalkToTeacherScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.VertexAcademyTheme
import com.example.ui.viewmodel.MainNavTab
import com.example.ui.viewmodel.SubScreen
import com.example.ui.viewmodel.VertexViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: VertexViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val isDarkTheme = uiState.profile.isDarkMode

            VertexAcademyTheme(darkTheme = isDarkTheme) {
                VertexAcademyApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}

@Composable
fun VertexAcademyApp(
    viewModel: VertexViewModel,
    isDarkTheme: Boolean
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Display user notification messages (XP gain, enrollment, doubt reply)
    LaunchedEffect(uiState.userNotificationMessage) {
        val msg = uiState.userNotificationMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearNotificationMessage()
        }
    }

    // Handle back button on sub-screens
    if (uiState.activeSubScreen != SubScreen.MAIN) {
        BackHandler {
            viewModel.navigateBack()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (uiState.activeSubScreen == SubScreen.MAIN) {
                VertexTopBar(
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = { viewModel.toggleDarkMode(!isDarkTheme) },
                    onSearchClick = { viewModel.openSearch(true) },
                    onNotificationsClick = { viewModel.openNotifications(true) },
                    onProfileClick = { viewModel.openSubScreen(SubScreen.PROFILE) }
                )
            }
        },
        bottomBar = {
            if (uiState.activeSubScreen == SubScreen.MAIN) {
                VertexBottomNavBar(
                    activeTab = uiState.activeTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = uiState.activeSubScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    SubScreen.MAIN -> {
                        when (uiState.activeTab) {
                            MainNavTab.HOME -> {
                                HomeScreen(
                                    featuredCourses = uiState.featuredCourses,
                                    announcements = uiState.announcements,
                                    profile = uiState.profile,
                                    onExploreCourses = { viewModel.selectTab(MainNavTab.COURSES) },
                                    onStartLearning = {
                                        val firstEnrolled = uiState.enrolledCourses.firstOrNull()
                                        if (firstEnrolled != null) {
                                            viewModel.selectCourse(firstEnrolled.id)
                                        } else {
                                            viewModel.selectTab(MainNavTab.COURSES)
                                        }
                                    },
                                    onCourseClick = { viewModel.selectCourse(it) },
                                    onEnrollCourse = { viewModel.enrollCourse(it) },
                                    onTalkToTeacherClick = { viewModel.openSubScreen(SubScreen.TALK_TO_TEACHER) },
                                    onViewAnnouncementsClick = { viewModel.openSubScreen(SubScreen.ANNOUNCEMENTS) },
                                    onLeadershipClick = { viewModel.openSubScreen(SubScreen.ABOUT_LEADERSHIP) }
                                )
                            }
                            MainNavTab.COURSES -> {
                                CoursesScreen(
                                    courses = uiState.courses,
                                    searchQuery = uiState.searchQuery,
                                    onSearchChange = { viewModel.setSearchQuery(it) },
                                    classFilter = uiState.classFilter,
                                    onClassFilterChange = { viewModel.setClassFilter(it) },
                                    subjectFilter = uiState.subjectFilter,
                                    onSubjectFilterChange = { viewModel.setSubjectFilter(it) },
                                    teacherFilter = uiState.teacherFilter,
                                    onTeacherFilterChange = { viewModel.setTeacherFilter(it) },
                                    pricingFilter = uiState.pricingFilter,
                                    onPricingFilterChange = { viewModel.setPricingFilter(it) },
                                    onCourseClick = { viewModel.selectCourse(it) },
                                    onEnrollCourse = { viewModel.enrollCourse(it) }
                                )
                            }
                            MainNavTab.MY_COURSES -> {
                                MyCoursesScreen(
                                    enrolledCourses = uiState.enrolledCourses,
                                    profile = uiState.profile,
                                    onCourseClick = { viewModel.selectCourse(it) },
                                    onExploreCourses = { viewModel.selectTab(MainNavTab.COURSES) }
                                )
                            }
                            MainNavTab.RESOURCES -> {
                                ResourcesScreen(
                                    resources = uiState.resources,
                                    selectedTypeFilter = uiState.resourceTypeFilter,
                                    onTypeFilterChange = { viewModel.setResourceTypeFilter(it) },
                                    onPreviewResource = { viewModel.setPreviewResource(it) }
                                )
                            }
                            MainNavTab.MORE -> {
                                MoreMenuScreen(
                                    profile = uiState.profile,
                                    onOpenTalkToTeacher = { viewModel.openSubScreen(SubScreen.TALK_TO_TEACHER) },
                                    onOpenAnnouncements = { viewModel.openSubScreen(SubScreen.ANNOUNCEMENTS) },
                                    onOpenAbout = { viewModel.openSubScreen(SubScreen.ABOUT_LEADERSHIP) },
                                    onOpenProfile = { viewModel.openSubScreen(SubScreen.PROFILE) },
                                    onOpenAdmin = { viewModel.openSubScreen(SubScreen.ADMIN_PANEL) }
                                )
                            }
                        }
                    }

                    SubScreen.COURSE_DETAIL -> {
                        CourseDetailScreen(
                            course = uiState.selectedCourse,
                            lessons = uiState.selectedCourseLessons,
                            resources = uiState.resources,
                            onBack = { viewModel.navigateBack() },
                            onEnroll = { viewModel.enrollCourse(it) },
                            onSelectLesson = { viewModel.selectLesson(it) },
                            onPreviewResource = { viewModel.setPreviewResource(it) }
                        )
                    }

                    SubScreen.VIDEO_PLAYER -> {
                        VideoPlayerScreen(
                            course = uiState.selectedCourse,
                            lesson = uiState.selectedLesson,
                            allLessons = uiState.selectedCourseLessons,
                            isPlaying = uiState.isPlaying,
                            playerCurrentSec = uiState.playerCurrentSec,
                            playerSpeed = uiState.playerSpeed,
                            playerQuality = uiState.playerQuality,
                            onTogglePlay = { viewModel.togglePlayback() },
                            onSeek = { viewModel.seekPlayer(it) },
                            onSetSpeed = { viewModel.setPlayerSpeed(it) },
                            onSetQuality = { viewModel.setPlayerQuality(it) },
                            onNextLesson = { viewModel.playNextLesson() },
                            onPrevLesson = { viewModel.playPreviousLesson() },
                            onMarkCompleted = { viewModel.markCurrentLessonCompleted() },
                            onSelectLesson = { viewModel.selectLesson(it) },
                            onBack = { viewModel.navigateBack() },
                            onOpenDpp = {
                                val dpp = uiState.resources.find { it.resourceType == "DPP" }
                                if (dpp != null) viewModel.setPreviewResource(dpp)
                            }
                        )
                    }

                    SubScreen.TALK_TO_TEACHER -> {
                        TalkToTeacherScreen(
                            doubts = uiState.doubts,
                            courses = uiState.courses,
                            isDialogOpen = uiState.isDoubtDialogOpen,
                            onOpenDialog = { viewModel.openDoubtDialog(it) },
                            onSubmitDoubt = { subject, category, courseTitle, message ->
                                viewModel.submitDoubt(subject, category, courseTitle, message)
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    SubScreen.ANNOUNCEMENTS -> {
                        AnnouncementsScreen(
                            announcements = uiState.announcements,
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    SubScreen.ABOUT_LEADERSHIP -> {
                        AboutLeadershipScreen(
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    SubScreen.PROFILE -> {
                        ProfileAuthScreen(
                            profile = uiState.profile,
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = { viewModel.toggleDarkMode(it) },
                            onToggleAdminMode = { viewModel.toggleAdminMode(it) },
                            onOpenAdminPanel = { viewModel.openSubScreen(SubScreen.ADMIN_PANEL) },
                            onUpdateProfile = { name, email -> viewModel.updateProfile(name, email) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    SubScreen.ADMIN_PANEL -> {
                        AdminPanelScreen(
                            courses = uiState.courses,
                            resources = uiState.resources,
                            announcements = uiState.announcements,
                            doubts = uiState.doubts,
                            onAddCourse = { viewModel.adminAddCourse(it) },
                            onDeleteCourse = { viewModel.adminDeleteCourse(it) },
                            onAddResource = { viewModel.adminAddResource(it) },
                            onPostAnnouncement = { viewModel.adminPostAnnouncement(it) },
                            onReplyDoubt = { doubtId, reply, teacherName ->
                                viewModel.replyToDoubtAsTeacher(doubtId, reply, teacherName)
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                }
            }
        }
    }

    // Modals
    GlobalSearchDialog(
        isOpen = uiState.isSearchOpen,
        onDismiss = { viewModel.openSearch(false) },
        searchQuery = uiState.searchQuery,
        onQueryChange = { viewModel.setSearchQuery(it) },
        courses = uiState.courses,
        resources = uiState.resources,
        announcements = uiState.announcements,
        onSelectCourse = { viewModel.selectCourse(it) },
        onSelectResource = { viewModel.setPreviewResource(it) }
    )

    NotificationsDialog(
        isOpen = uiState.isNotificationsOpen,
        onDismiss = { viewModel.openNotifications(false) },
        announcements = uiState.announcements
    )

    PaymentEnrollmentDialog(
        isOpen = uiState.isPaymentDialogOpen,
        course = uiState.pendingPaidCourse,
        onDismiss = { viewModel.closePaymentDialog() },
        onConfirmEnroll = { viewModel.confirmPaidCourseEnrollment(it) }
    )

    ResourcePreviewDialog(
        resource = uiState.previewResource,
        onDismiss = { viewModel.setPreviewResource(null) },
        onCompletePractice = { viewModel.completePracticeResource(it) }
    )
}
