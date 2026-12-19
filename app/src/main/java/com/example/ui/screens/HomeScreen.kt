package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Room
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.data.NoticeCategory
import com.example.data.SchoolClassEntity
import com.example.data.safeEnum
import com.example.ui.DirectoryTab
import com.example.ui.MainDestination
import com.example.ui.OpsTab
import com.example.ui.QuickAction
import com.example.ui.SchoolUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCampusColors
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeScreen(
    state: SchoolUiState,
    onNavigate: (MainDestination) -> Unit,
    onOpenDirectoryTab: (DirectoryTab) -> Unit,
    onOpenOpsTab: (OpsTab) -> Unit,
    onTakeRollForClass: (Long) -> Unit,
    onQuickAction: (QuickAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val campusColors = LocalCampusColors.current
    val cs = MaterialTheme.colorScheme
    val currency = NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
    val attendanceRate = state.todayAttendanceRate
    val pendingCount = state.fees.count { it.status != "PAID" }
    val collectionPct = if (state.totalFeesBilled > 0) {
        (state.totalFeesCollected / state.totalFeesBilled * 100.0).toInt()
    } else 0
    val pinnedNotices = state.notices.take(3)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Editorial Campus Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_campus_banner),
                    contentDescription = stringResource(R.string.cd_campus_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(campusColors.heroScrimStart, campusColors.heroScrimEnd)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = state.profile.term,
                            containerColor = Color(0x38FFFFFF),
                            contentColor = Color(0xFFFAF7F2)
                        )
                        StatusPill(
                            text = DateUtils.formatMonthDay(DateUtils.todayIso()),
                            containerColor = Color(0x38FFFFFF),
                            contentColor = Color(0xFFFAF7F2)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = state.profile.name,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color(0xFFFAF7F2),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.profile.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFEBE4D7),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { onQuickAction(QuickAction.TAKE_ATTENDANCE) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFAF7F2),
                                contentColor = Color(0xFF184240)
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("hero_take_attendance_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FactCheck,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Start Roll Call",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Local-only subtle banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.surfaceContainer)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Storage,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Offline mode · ${stringResource(R.string.local_storage_notice)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        // KPI 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = "Enrolled Students",
                        value = "${state.students.size}",
                        caption = "${state.classes.size} classes",
                        icon = Icons.Filled.School,
                        accentColor = cs.primary,
                        accentContainer = cs.primaryContainer,
                        onClick = {
                            onOpenDirectoryTab(DirectoryTab.STUDENTS)
                            onNavigate(MainDestination.DIRECTORY)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_students"
                    )
                    MetricTile(
                        label = "Today's Attendance",
                        value = "${attendanceRate.toInt()}%",
                        caption = "${state.todayAttendanceRecords.size} logged",
                        icon = Icons.Filled.FactCheck,
                        accentColor = campusColors.present,
                        accentContainer = campusColors.presentContainer,
                        onClick = { onNavigate(MainDestination.ATTENDANCE) },
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_attendance"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = "Faculty & Staff",
                        value = "${state.activeStaffCount}/${state.staff.size}",
                        caption = "Active",
                        icon = Icons.Filled.Groups,
                        accentColor = cs.tertiary,
                        accentContainer = cs.tertiaryContainer,
                        onClick = {
                            onOpenDirectoryTab(DirectoryTab.STAFF)
                            onNavigate(MainDestination.DIRECTORY)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_staff"
                    )
                    MetricTile(
                        label = "Fees Collected",
                        value = currency.format(state.totalFeesCollected),
                        caption = "$collectionPct% · $pendingCount due",
                        icon = Icons.Filled.Payments,
                        accentColor = cs.secondary,
                        accentContainer = cs.secondaryContainer,
                        onClick = {
                            onOpenOpsTab(OpsTab.FEES)
                            onNavigate(MainDestination.OPS)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_fees"
                    )
                }
            }
        }

        // Quick Actions Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Quick Actions")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile("Enroll\nStudent", Icons.Filled.PersonAdd, cs.primaryContainer, cs.onPrimaryContainer, "qa_add_student") {
                        onQuickAction(QuickAction.ADD_STUDENT)
                    }
                    QuickActionTile("Mark\nAttendance", Icons.Filled.FactCheck, campusColors.presentContainer, campusColors.present, "qa_attendance") {
                        onQuickAction(QuickAction.TAKE_ATTENDANCE)
                    }
                    QuickActionTile("Record\nGrade", Icons.Filled.Grade, cs.tertiaryContainer, cs.onTertiaryContainer, "qa_grade") {
                        onQuickAction(QuickAction.LOG_GRADE)
                    }
                    QuickActionTile("New Fee\nInvoice", Icons.Filled.ReceiptLong, cs.secondaryContainer, cs.onSecondaryContainer, "qa_fee") {
                        onQuickAction(QuickAction.LOG_FEE)
                    }
                    QuickActionTile("Post\nNotice", Icons.Filled.Campaign, campusColors.excusedContainer, campusColors.excused, "qa_notice") {
                        onQuickAction(QuickAction.POST_NOTICE)
                    }
                }
            }
        }

        // Today's Class Schedule
        item {
            SectionHeader(
                title = "Today's Classes",
                subtitle = "${state.classes.size} scheduled sessions",
                actionLabel = "See All",
                onActionClick = {
                    onOpenDirectoryTab(DirectoryTab.CLASSES)
                    onNavigate(MainDestination.DIRECTORY)
                }
            )
        }
        items(state.classes.take(4), key = { "cls_${it.id}" }) { schoolClass ->
            val enrolled = state.students.count { it.classId == schoolClass.id }
            ScheduleClassCard(
                schoolClass = schoolClass,
                enrolledCount = enrolled,
                onTakeRoll = { onTakeRollForClass(schoolClass.id) }
            )
        }

        // Campus Notices
        item {
            SectionHeader(
                title = "Campus Notices",
                subtitle = "Updates for staff and families",
                actionLabel = "Manage",
                onActionClick = {
                    onOpenOpsTab(OpsTab.NOTICES)
                    onNavigate(MainDestination.OPS)
                }
            )
        }
        items(pinnedNotices, key = { "ntc_${it.id}" }) { notice ->
            val cat = safeEnum(notice.category, NoticeCategory.values(), NoticeCategory.ACADEMIC)
            val (bg, fg) = noticeColors(cat)
            EditorialCard(
                onClick = {
                    onOpenOpsTab(OpsTab.NOTICES)
                    onNavigate(MainDestination.OPS)
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = cat.label, containerColor = bg, contentColor = fg)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (notice.pinned) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = "Pinned",
                                    tint = cs.secondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = DateUtils.formatMonthDay(notice.dateIso),
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = notice.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = notice.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier
            .width(104.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ScheduleClassCard(
    schoolClass: SchoolClassEntity,
    enrolledCount: Int,
    onTakeRoll: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    EditorialCard(onClick = onTakeRoll) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(74.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.surfaceContainer)
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = schoolClass.scheduleTime.substringBefore(" "),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cs.onSurface
                )
                Text(
                    text = schoolClass.scheduleTime.substringAfter(" ", ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = schoolClass.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${schoolClass.teacherName} · Grade ${schoolClass.gradeLevel}${schoolClass.section}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Room,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${schoolClass.room} · $enrolledCount/${schoolClass.capacity} seats",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
            StatusPill(
                text = "Roll",
                containerColor = cs.primaryContainer,
                contentColor = cs.onPrimaryContainer
            )
        }
    }
}

@Composable
fun noticeColors(category: NoticeCategory): Pair<Color, Color> {
    val cs = MaterialTheme.colorScheme
    val cc = LocalCampusColors.current
    return when (category) {
        NoticeCategory.ACADEMIC -> cs.primaryContainer to cs.onPrimaryContainer
        NoticeCategory.EVENT -> cs.tertiaryContainer to cs.onTertiaryContainer
        NoticeCategory.URGENT -> cc.absentContainer to cc.absent
        NoticeCategory.FINANCE -> cs.secondaryContainer to cs.onSecondaryContainer
    }
}
