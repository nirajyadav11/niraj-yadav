package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Room
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SchoolClassEntity
import com.example.data.StaffEntity
import com.example.data.StaffStatus
import com.example.data.StudentEntity
import com.example.data.StudentStatus
import com.example.data.safeEnum
import com.example.ui.DirectoryTab
import com.example.ui.SchoolUiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialSearchBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCampusColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectoryScreen(
    state: SchoolUiState,
    activeTab: DirectoryTab,
    onTabChange: (DirectoryTab) -> Unit,
    onOpenStudent: (Long) -> Unit,
    onEditStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onEditStaff: (StaffEntity) -> Unit,
    onDeleteStaff: (StaffEntity) -> Unit,
    onEditClass: (SchoolClassEntity) -> Unit,
    onDeleteClass: (SchoolClassEntity) -> Unit,
    onTakeRollForClass: (Long) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var gradeFilter by remember { mutableStateOf("All") }
    var staffDeptFilter by remember { mutableStateOf("All") }
    var deleteStudentTarget by remember { mutableStateOf<StudentEntity?>(null) }
    var deleteStaffTarget by remember { mutableStateOf<StaffEntity?>(null) }
    var deleteClassTarget by remember { mutableStateOf<SchoolClassEntity?>(null) }

    val gradeOptions = remember(state.students) {
        listOf("All") + state.students.map { "Grade ${it.gradeLevel}" }.distinct().sorted()
    }
    val deptOptions = remember(state.staff) {
        listOf("All") + state.staff.map { it.department }.distinct().sorted()
    }

    val filteredStudents = remember(state.students, query, gradeFilter) {
        val q = query.trim().lowercase()
        state.students.filter { s ->
            val matchesGrade = gradeFilter == "All" || "Grade ${s.gradeLevel}" == gradeFilter
            val matchesQuery = q.isEmpty() ||
                s.fullName.lowercase().contains(q) ||
                s.rollNumber.lowercase().contains(q) ||
                s.guardianName.lowercase().contains(q)
            matchesGrade && matchesQuery
        }
    }

    val filteredStaff = remember(state.staff, query, staffDeptFilter) {
        val q = query.trim().lowercase()
        state.staff.filter { m ->
            val matchesDept = staffDeptFilter == "All" || m.department == staffDeptFilter
            val matchesQuery = q.isEmpty() ||
                m.fullName.lowercase().contains(q) ||
                m.role.lowercase().contains(q) ||
                m.subject.lowercase().contains(q) ||
                m.employeeCode.lowercase().contains(q)
            matchesDept && matchesQuery
        }
    }

    val filteredClasses = remember(state.classes, query) {
        val q = query.trim().lowercase()
        state.classes.filter { c ->
            q.isEmpty() ||
                c.name.lowercase().contains(q) ||
                c.courseCode.lowercase().contains(q) ||
                c.teacherName.lowercase().contains(q) ||
                c.subject.lowercase().contains(q)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Directory",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "${state.students.size} students · ${state.staff.size} faculty · ${state.classes.size} classes",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("directory_tabs")
        ) {
            DirectoryTab.values().forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = activeTab == tab,
                    onClick = { onTabChange(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index, DirectoryTab.values().size),
                    modifier = Modifier.testTag("directory_tab_${tab.name.lowercase()}")
                ) {
                    Text(tab.label, maxLines = 1, softWrap = false)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        EditorialSearchBar(
            query = query,
            onQueryChange = { query = it },
            placeholder = when (activeTab) {
                DirectoryTab.STUDENTS -> "Search name, roll ID, or guardian"
                DirectoryTab.STAFF -> "Search teacher, role, or subject"
                DirectoryTab.CLASSES -> "Search course, code, or teacher"
            },
            testTag = "directory_search"
        )
        Spacer(modifier = Modifier.height(8.dp))

        when (activeTab) {
            DirectoryTab.STUDENTS -> FilterChipRow(
                items = gradeOptions,
                selected = gradeFilter,
                labelOf = { it },
                onSelect = { gradeFilter = it }
            )
            DirectoryTab.STAFF -> FilterChipRow(
                items = deptOptions,
                selected = staffDeptFilter,
                labelOf = { it },
                onSelect = { staffDeptFilter = it }
            )
            DirectoryTab.CLASSES -> Unit
        }
        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 6.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeTab) {
                DirectoryTab.STUDENTS -> {
                    if (filteredStudents.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No students found",
                                message = "Enroll a student or clear your search filters to see your roster.",
                                actionLabel = "Enroll Student",
                                onAction = onAddClick
                            )
                        }
                    } else {
                        items(filteredStudents, key = { "st_${it.id}" }) { student ->
                            StudentDirectoryCard(
                                student = student,
                                className = state.classNameMap[student.classId] ?: "Unassigned",
                                attendancePct = state.studentAttendancePct(student.id).toInt(),
                                avgGrade = state.studentAveragePct(student.id),
                                onClick = { onOpenStudent(student.id) },
                                onEdit = { onEditStudent(student) },
                                onDelete = { deleteStudentTarget = student }
                            )
                        }
                    }
                }
                DirectoryTab.STAFF -> {
                    if (filteredStaff.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No faculty found",
                                message = "Add teachers and administrative staff to manage your campus roster.",
                                actionLabel = "Add Staff Member",
                                onAction = onAddClick
                            )
                        }
                    } else {
                        items(filteredStaff, key = { "sf_${it.id}" }) { member ->
                            StaffDirectoryCard(
                                member = member,
                                onEdit = { onEditStaff(member) },
                                onDelete = { deleteStaffTarget = member }
                            )
                        }
                    }
                }
                DirectoryTab.CLASSES -> {
                    if (filteredClasses.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No classes scheduled",
                                message = "Create a class with room, teacher, and schedule to start taking attendance.",
                                actionLabel = "Create Class",
                                onAction = onAddClick
                            )
                        }
                    } else {
                        items(filteredClasses, key = { "cl_${it.id}" }) { cls ->
                            val enrolled = state.students.count { it.classId == cls.id }
                            ClassDirectoryCard(
                                schoolClass = cls,
                                enrolled = enrolled,
                                onTakeRoll = { onTakeRollForClass(cls.id) },
                                onEdit = { onEditClass(cls) },
                                onDelete = { deleteClassTarget = cls }
                            )
                        }
                    }
                }
            }
        }
    }

    deleteStudentTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Remove Student?",
            message = "Remove ${target.fullName} (${target.rollNumber}) from the school roster?",
            onConfirm = {
                onDeleteStudent(target)
                deleteStudentTarget = null
            },
            onDismiss = { deleteStudentTarget = null }
        )
    }
    deleteStaffTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Remove Staff Member?",
            message = "Remove ${target.fullName} from faculty records?",
            onConfirm = {
                onDeleteStaff(target)
                deleteStaffTarget = null
            },
            onDismiss = { deleteStaffTarget = null }
        )
    }
    deleteClassTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Class?",
            message = "Delete ${target.name} (${target.courseCode}) from the timetable?",
            onConfirm = {
                onDeleteClass(target)
                deleteClassTarget = null
            },
            onDismiss = { deleteClassTarget = null }
        )
    }
}

@Composable
private fun StudentDirectoryCard(
    student: StudentEntity,
    className: String,
    attendancePct: Int,
    avgGrade: Double?,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val cc = LocalCampusColors.current
    val status = safeEnum(student.status, StudentStatus.values(), StudentStatus.ACTIVE)
    val (pillBg, pillFg) = when (status) {
        StudentStatus.HONOR -> cs.tertiaryContainer to cs.onTertiaryContainer
        StudentStatus.SUPPORT -> cc.absentContainer to cc.absent
        StudentStatus.ACTIVE -> cc.presentContainer to cc.present
    }

    EditorialCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AvatarBadge(name = student.fullName, tintIndex = student.avatarTintIndex, size = 46.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusPill(text = status.label, containerColor = pillBg, contentColor = pillFg)
                }
                Text(
                    text = "${student.rollNumber} · Gr ${student.gradeLevel}${student.section} · $className",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Att: $attendancePct%",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = if (attendancePct >= 85) cc.present else cc.absent
                    )
                    if (avgGrade != null) {
                        Text(
                            text = "Avg: ${avgGrade.toInt()}%",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = cs.primary
                        )
                    }
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = cs.onSurfaceVariant, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_delete), tint = cs.error, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun StaffDirectoryCard(
    member: StaffEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val cc = LocalCampusColors.current
    val status = safeEnum(member.status, StaffStatus.values(), StaffStatus.ACTIVE)
    val (bg, fg) = if (status == StaffStatus.ACTIVE) {
        cc.presentContainer to cc.present
    } else {
        cc.lateContainer to cc.late
    }
    EditorialCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 10.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarBadge(name = member.fullName, tintIndex = 2, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = member.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        StatusPill(text = status.label, containerColor = bg, contentColor = fg)
                    }
                    Text(
                        text = "${member.role} · ${member.department}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${member.employeeCode} · ${member.subject}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = cs.onSurfaceVariant, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_delete), tint = cs.error, modifier = Modifier.size(19.dp))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Room, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(member.room, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                if (member.phone.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Phone, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Text(member.phone, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
            if (member.email.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Email, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(member.email, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ClassDirectoryCard(
    schoolClass: SchoolClassEntity,
    enrolled: Int,
    onTakeRoll: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    EditorialCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 6.dp, end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusPill(
                    text = "${schoolClass.courseCode} · ${schoolClass.subject}",
                    containerColor = cs.primaryContainer,
                    contentColor = cs.onPrimaryContainer
                )
                StatusPill(
                    text = "$enrolled / ${schoolClass.capacity} seats",
                    containerColor = cs.surfaceContainer,
                    contentColor = cs.onSurfaceVariant
                )
            }
            Text(
                text = schoolClass.name,
                style = MaterialTheme.typography.titleLarge,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Teacher: ${schoolClass.teacherName} · Grade ${schoolClass.gradeLevel}${schoolClass.section}",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Schedule, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text("${schoolClass.scheduleTime} · ${schoolClass.daysLabel}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Room, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text(schoolClass.room, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onTakeRoll) {
                    Text(stringResource(R.string.action_take_roll))
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = cs.onSurfaceVariant, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_delete), tint = cs.error, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}
