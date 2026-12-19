package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceStatus
import com.example.data.DateUtils
import com.example.data.StudentEntity
import com.example.data.safeEnum
import com.example.ui.SchoolUiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipRow
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.NumericCompactStyle
import com.example.ui.theme.NumericMetricStyle

@Composable
fun AttendanceScreen(
    state: SchoolUiState,
    selectedDateIso: String,
    selectedClassId: Long?,
    onSelectDate: (String) -> Unit,
    onSelectClass: (Long?) -> Unit,
    onMarkStatus: (dateIso: String, classId: Long, studentId: Long, status: AttendanceStatus) -> Unit,
    onMarkAllPresent: (dateIso: String, students: List<StudentEntity>, defaultClassId: Long) -> Unit,
    onOpenStudent: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val cc = LocalCampusColors.current
    val weekDates = remember(selectedDateIso) { DateUtils.relativeWeek(selectedDateIso) }
    val defaultClassId = selectedClassId ?: state.classes.firstOrNull()?.id ?: 0L

    val roster = remember(state.students, selectedClassId) {
        if (selectedClassId == null) state.students
        else state.students.filter { it.classId == selectedClassId }
    }

    val dayStatusMap = remember(state.attendance, selectedDateIso) {
        state.attendance
            .filter { it.dateIso == selectedDateIso }
            .associate { it.studentId to safeEnum(it.status, AttendanceStatus.values(), AttendanceStatus.PRESENT) }
    }

    val presentCount = roster.count { dayStatusMap[it.id] == AttendanceStatus.PRESENT }
    val absentCount = roster.count { dayStatusMap[it.id] == AttendanceStatus.ABSENT }
    val lateCount = roster.count { dayStatusMap[it.id] == AttendanceStatus.LATE }
    val excusedCount = roster.count { dayStatusMap[it.id] == AttendanceStatus.EXCUSED }
    val markedCount = presentCount + absentCount + lateCount + excusedCount
    val attendanceRate = if (markedCount == 0) 0 else ((presentCount + lateCount) * 100 / markedCount)

    val classOptions = remember(state.classes) { listOf<Long?>(null) + state.classes.map { it.id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Attendance",
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onBackground
                )
                Text(
                    text = DateUtils.formatReadable(selectedDateIso),
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
            FilledTonalButton(
                onClick = {
                    if (roster.isNotEmpty()) {
                        onMarkAllPresent(selectedDateIso, roster, defaultClassId)
                    }
                },
                enabled = roster.isNotEmpty(),
                modifier = Modifier.testTag("mark_all_present_button")
            ) {
                Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_mark_all_present), maxLines = 1, softWrap = false)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Interactive 7-day strip
        EditorialCard(containerColor = cs.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onSelectDate(DateUtils.offsetDaysIso(selectedDateIso, -1)) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.cd_previous_day))
                }
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    weekDates.forEach { iso ->
                        val isSelected = iso == selectedDateIso
                        val isToday = iso == DateUtils.todayIso()
                        Surface(
                            onClick = { onSelectDate(iso) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) cs.primary else if (isToday) cs.primaryContainer else cs.surface,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = DateUtils.dayOfWeekShort(iso).take(1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) cs.onPrimary else cs.onSurfaceVariant
                                )
                                Text(
                                    text = DateUtils.dayNumber(iso),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) cs.onPrimary else cs.onSurface
                                )
                            }
                        }
                    }
                }
                IconButton(onClick = { onSelectDate(DateUtils.offsetDaysIso(selectedDateIso, 1)) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.cd_next_day))
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        FilterChipRow(
            items = classOptions,
            selected = selectedClassId,
            labelOf = { id -> if (id == null) "All Classes" else state.classNameMap[id] ?: "Class" },
            onSelect = onSelectClass
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Summary Bar Card
        EditorialCard(containerColor = cs.surfaceContainerLow) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = if (markedCount > 0) "$attendanceRate%" else "—",
                            style = NumericMetricStyle,
                            color = cs.primary
                        )
                        Text(
                            text = "$markedCount of ${roster.size} marked",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CountChip("P", presentCount, cc.present)
                        CountChip("A", absentCount, cc.absent)
                        CountChip("L", lateCount, cc.late)
                        CountChip("E", excusedCount, cc.excused)
                    }
                }

                // Segmented Progress Strip
                val total = roster.size.coerceAtLeast(1).toFloat()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(cs.surfaceContainerHighest)
                ) {
                    if (presentCount > 0) {
                        Box(Modifier.weight(presentCount / total).height(8.dp).background(cc.present))
                    }
                    if (lateCount > 0) {
                        Box(Modifier.weight(lateCount / total).height(8.dp).background(cc.late))
                    }
                    if (excusedCount > 0) {
                        Box(Modifier.weight(excusedCount / total).height(8.dp).background(cc.excused))
                    }
                    if (absentCount > 0) {
                        Box(Modifier.weight(absentCount / total).height(8.dp).background(cc.absent))
                    }
                    val unmarked = (roster.size - markedCount).coerceAtLeast(0)
                    if (unmarked > 0) {
                        Spacer(Modifier.weight(unmarked / total))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (roster.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No students in this class",
                        message = "Assign students to this class in the Directory tab or switch back to All Classes."
                    )
                }
            } else {
                items(roster, key = { "att_${it.id}" }) { student ->
                    val currentStatus = dayStatusMap[student.id]
                    val effectiveClassId = student.classId ?: defaultClassId
                    EditorialCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenStudent(student.id) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AvatarBadge(name = student.fullName, tintIndex = student.avatarTintIndex, size = 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${student.rollNumber} · ${state.classNameMap[student.classId] ?: "General"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AttendanceStatus.values().forEach { status ->
                                    val selected = currentStatus == status
                                    val (bgToken, fgToken) = attendanceTone(status)
                                    val containerColor by animateColorAsState(
                                        targetValue = if (selected) fgToken else bgToken.copy(alpha = 0.45f),
                                        label = "att_bg"
                                    )
                                    val contentColor by animateColorAsState(
                                        targetValue = if (selected) cs.surface else fgToken,
                                        label = "att_fg"
                                    )
                                    Surface(
                                        onClick = {
                                            onMarkStatus(selectedDateIso, effectiveClassId, student.id, status)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = containerColor,
                                        border = if (selected) null else BorderStroke(1.dp, fgToken.copy(alpha = 0.25f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("att_${student.id}_${status.code}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = status.label,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = contentColor,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountChip(code: String, count: Int, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$count", style = NumericCompactStyle.copy(fontWeight = FontWeight.Bold), color = color)
        Text(text = code, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
