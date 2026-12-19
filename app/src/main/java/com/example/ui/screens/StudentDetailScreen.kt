package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceStatus
import com.example.data.DateUtils
import com.example.data.FeeInvoiceEntity
import com.example.data.FeeStatus
import com.example.data.StudentEntity
import com.example.data.StudentStatus
import com.example.data.safeEnum
import com.example.ui.SchoolUiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.NumericCompactStyle
import com.example.ui.theme.NumericMetricStyle
import java.text.NumberFormat
import java.util.Locale

@Composable
fun StudentDetailScreen(
    student: StudentEntity,
    state: SchoolUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMarkFeePaid: (FeeInvoiceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    var showDelete by remember { mutableStateOf(false) }

    val cs = MaterialTheme.colorScheme
    val cc = LocalCampusColors.current
    val currency = NumberFormat.getCurrencyInstance(Locale.US)
    val className = state.classNameMap[student.classId] ?: "Unassigned"
    val studentAttendance = state.attendance.filter { it.studentId == student.id }.take(8)
    val studentGrades = state.grades.filter { it.studentId == student.id }
    val studentFees = state.fees.filter { it.studentId == student.id }
    val avgPct = state.studentAveragePct(student.id)
    val attPct = state.studentAttendancePct(student.id).toInt()
    val status = safeEnum(student.status, StudentStatus.values(), StudentStatus.ACTIVE)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Text("Student Profile", style = MaterialTheme.typography.titleLarge)
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit))
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_delete), tint = cs.error)
                    }
                }
            }
        }

        // Header Card
        item {
            EditorialCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AvatarBadge(name = student.fullName, tintIndex = student.avatarTintIndex, size = 60.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(student.fullName, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "${student.rollNumber} · Grade ${student.gradeLevel}${student.section} · $className",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            StatusPill(
                                text = status.label,
                                containerColor = when (status) {
                                    StudentStatus.HONOR -> cs.tertiaryContainer
                                    StudentStatus.SUPPORT -> cc.absentContainer
                                    StudentStatus.ACTIVE -> cc.presentContainer
                                },
                                contentColor = when (status) {
                                    StudentStatus.HONOR -> cs.onTertiaryContainer
                                    StudentStatus.SUPPORT -> cc.absent
                                    StudentStatus.ACTIVE -> cc.present
                                }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditorialCard(
                            modifier = Modifier.weight(1f),
                            containerColor = cs.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Attendance", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                Text("$attPct%", style = NumericMetricStyle, color = if (attPct >= 85) cc.present else cc.absent)
                            }
                        }
                        EditorialCard(
                            modifier = Modifier.weight(1f),
                            containerColor = cs.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Grade Avg", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                Text(avgPct?.let { "${it.toInt()}%" } ?: "—", style = NumericMetricStyle, color = cs.primary)
                            }
                        }
                    }
                }
            }
        }

        // Contact Info
        item {
            EditorialCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Guardian & Contact", style = MaterialTheme.typography.titleMedium)
                    ContactRow(Icons.Outlined.Person, student.guardianName.ifBlank { "No guardian listed" })
                    ContactRow(Icons.Outlined.Phone, student.guardianPhone.ifBlank { "No phone recorded" })
                    ContactRow(Icons.Outlined.Email, student.email.ifBlank { "No email recorded" })
                    ContactRow(Icons.Outlined.Home, student.address.ifBlank { "No address recorded" })
                }
            }
        }

        // Recent Attendance
        item { SectionHeader(title = "Attendance History", subtitle = "${studentAttendance.size} recent logs") }
        if (studentAttendance.isEmpty()) {
            item {
                EditorialCard {
                    Text(
                        "No attendance records yet for this student.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(studentAttendance, key = { "sa_${it.id}" }) { row ->
                val st = safeEnum(row.status, AttendanceStatus.values(), AttendanceStatus.PRESENT)
                val (bg, fg) = attendanceTone(st)
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(DateUtils.formatReadable(row.dateIso), style = MaterialTheme.typography.titleSmall)
                            Text(state.classNameMap[row.classId] ?: "Class", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                        StatusPill(text = st.label, containerColor = bg, contentColor = fg)
                    }
                }
            }
        }

        // Grades
        item { SectionHeader(title = "Grades", subtitle = "${studentGrades.size} assessments recorded") }
        if (studentGrades.isEmpty()) {
            item {
                EditorialCard {
                    Text(
                        "No grades logged for this student yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(studentGrades, key = { "sg_${it.id}" }) { grade ->
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(grade.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${state.classNameMap[grade.classId] ?: "Class"} · ${DateUtils.formatMonthDay(grade.dateIso)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "${grade.score.toInt()}/${grade.maxScore.toInt()}",
                                style = NumericCompactStyle,
                                color = cs.onSurface
                            )
                            StatusPill(
                                text = grade.letterGrade,
                                containerColor = cs.primaryContainer,
                                contentColor = cs.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Fees
        item { SectionHeader(title = "Fee Invoices", subtitle = "${studentFees.size} billing items") }
        if (studentFees.isEmpty()) {
            item {
                EditorialCard {
                    Text(
                        "No fee invoices linked to this student.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(studentFees, key = { "sf_${it.id}" }) { inv ->
                val fStatus = safeEnum(inv.status, FeeStatus.values(), FeeStatus.PENDING)
                val (bg, fg) = feeTone(fStatus)
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(inv.title, style = MaterialTheme.typography.titleSmall)
                            Text("Due ${DateUtils.formatMonthDay(inv.dueDateIso)}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(currency.format(inv.amount), style = NumericCompactStyle.copy(fontWeight = FontWeight.Bold))
                            if (fStatus == FeeStatus.PAID) {
                                StatusPill(text = fStatus.label, containerColor = bg, contentColor = fg)
                            } else {
                                TextButton(onClick = { onMarkFeePaid(inv) }) {
                                    Text(stringResource(R.string.action_mark_paid), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showDelete) {
        ConfirmDeleteDialog(
            title = "Remove Student?",
            message = "Delete ${student.fullName}'s profile from the local database?",
            onConfirm = {
                showDelete = false
                onDelete()
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
private fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun attendanceTone(status: AttendanceStatus) = LocalCampusColors.current.let { cc ->
    when (status) {
        AttendanceStatus.PRESENT -> cc.presentContainer to cc.present
        AttendanceStatus.ABSENT -> cc.absentContainer to cc.absent
        AttendanceStatus.LATE -> cc.lateContainer to cc.late
        AttendanceStatus.EXCUSED -> cc.excusedContainer to cc.excused
    }
}

@Composable
fun feeTone(status: FeeStatus) = LocalCampusColors.current.let { cc ->
    when (status) {
        FeeStatus.PAID -> cc.presentContainer to cc.present
        FeeStatus.PENDING -> cc.lateContainer to cc.late
        FeeStatus.OVERDUE -> cc.absentContainer to cc.absent
    }
}
