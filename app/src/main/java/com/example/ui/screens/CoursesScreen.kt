package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CourseEntity
import com.example.ui.components.CourseCard
import com.example.ui.components.EmptyStateView

@Composable
fun CoursesScreen(
    courses: List<CourseEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    classFilter: String,
    onClassFilterChange: (String) -> Unit,
    subjectFilter: String,
    onSubjectFilterChange: (String) -> Unit,
    teacherFilter: String,
    onTeacherFilterChange: (String) -> Unit,
    pricingFilter: String,
    onPricingFilterChange: (String) -> Unit,
    onCourseClick: (String) -> Unit,
    onEnrollCourse: (CourseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val classes = listOf("All", "Class 9", "Class 10", "Class 11", "Class 12")
    val subjects = listOf("All", "Physics", "Mathematics", "Science")
    val teachers = listOf("All", "Aditya Sir", "RD Sir")
    val pricings = listOf("All", "Free", "Paid")

    val filteredCourses = courses.filter { course ->
        val matchesSearch = searchQuery.isBlank() ||
                course.title.contains(searchQuery, ignoreCase = true) ||
                course.description.contains(searchQuery, ignoreCase = true) ||
                course.subject.contains(searchQuery, ignoreCase = true)
        val matchesClass = classFilter == "All" || course.classLevel == classFilter
        val matchesSubject = subjectFilter == "All" || course.subject.equals(subjectFilter, ignoreCase = true)
        val matchesTeacher = teacherFilter == "All" || course.teacher == teacherFilter
        val matchesPricing = when (pricingFilter) {
            "Free" -> course.isFree
            "Paid" -> !course.isFree
            else -> true
        }

        matchesSearch && matchesClass && matchesSubject && matchesTeacher && matchesPricing
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("courses_catalog_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Course Catalog",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Structured conceptual courses designed for school & competitive excellence",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search courses...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_search_bar"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Filter row: Class
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Class Level",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    classes.forEach { cls ->
                        FilterChip(
                            selected = classFilter == cls,
                            onClick = { onClassFilterChange(cls) },
                            label = { Text(cls, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                // Filter row: Subject
                Text(
                    text = "Subject",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjects.forEach { subj ->
                        FilterChip(
                            selected = subjectFilter == subj,
                            onClick = { onSubjectFilterChange(subj) },
                            label = { Text(subj, fontSize = 12.sp) }
                        )
                    }
                }

                // Filter row: Teacher & Pricing
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    teachers.forEach { t ->
                        FilterChip(
                            selected = teacherFilter == t,
                            onClick = { onTeacherFilterChange(t) },
                            label = { Text(if (t == "All") "All Teachers" else t, fontSize = 12.sp) }
                        )
                    }
                    pricings.forEach { p ->
                        FilterChip(
                            selected = pricingFilter == p,
                            onClick = { onPricingFilterChange(p) },
                            label = { Text(if (p == "All") "All Fees" else p, fontSize = 12.sp) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Showing count indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Showing ${filteredCourses.size} Courses",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (searchQuery.isNotEmpty() || classFilter != "All" || subjectFilter != "All" || teacherFilter != "All" || pricingFilter != "All") {
                    Text(
                        text = "Reset Filters",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.clickable {
                            onSearchChange("")
                            onClassFilterChange("All")
                            onSubjectFilterChange("All")
                            onTeacherFilterChange("All")
                            onPricingFilterChange("All")
                        }
                    )
                }
            }
        }

        if (filteredCourses.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No courses found",
                    message = "We couldn't find any courses matching your filters. Try resetting the class or subject filters.",
                    actionLabel = "Reset Filters",
                    onActionClick = {
                        onSearchChange("")
                        onClassFilterChange("All")
                        onSubjectFilterChange("All")
                        onTeacherFilterChange("All")
                        onPricingFilterChange("All")
                    }
                )
            }
        } else {
            items(filteredCourses, key = { it.id }) { course ->
                CourseCard(
                    course = course,
                    onClick = { onCourseClick(course.id) },
                    onEnrollClick = { onEnrollCourse(course) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
