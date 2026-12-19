package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.data.GradeCategory
import com.example.data.GradeEntity
import com.example.data.SchoolClassEntity
import com.example.data.StudentEntity
import com.example.data.safeEnum
import com.example.ui.SchoolUiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PickerField
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.NumericCompactStyle
import com.example.ui.theme.NumericMetricStyle

@Composable
fun GradesScreen(
    state: SchoolUiState,
    onEditGrade: (GradeEntity) -> Unit,
    onDeleteGrade: (GradeEntity) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val cc = LocalCampusColors.current
    var selectedClassId by remember { mutableStateOf<Long?>(null) }
    var deleteTarget by remember { mutableStateOf<GradeEntity?>(null) }

    val classOptions = remember(state.classes) { listOf<Long?>(null) + state.classes.map { it.id } }
    val filtered = remember(state.grades, selectedClassId) {
        if (selectedClassId == null) state.grades
        else state.grades.filter { it.classId == selectedClassId }
    }

    val averagePct = if (filtered.isEmpty()) 0.0 else filtered.map { it.percentage }.average()
    val buckets = remember(filtered) {
        listOf(
            "A" to filtered.count { it.percentage >= 90.0 },
            "B" to filtered.count { it.percentage in 80.0..89.999 },
            "C" to filtered.count { it.percentage in 70.0..79.999 },
            "D" to filtered.count { it.percentage in 60.0..69.999 },
            "F" to filtered.count { it.percentage < 60.0 }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Gradebook",
            style = MaterialTheme.typography.headlineMedium,
            color = cs.onBackground
        )
        Text(
            text = "${filtered.size} assessments recorded",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        FilterChipRow(
            items = classOptions,
            selected = selectedClassId,
            labelOf = { id -> if (id == null) "All Classes" else state.classNameMap[id] ?: "Class" },
            onSelect = { selectedClassId = it }
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Analytics Card with Canvas Distribution Chart
            item {
                EditorialCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Class Average", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                Text(
                                    text = if (filtered.isEmpty()) "—" else "${"%.1f".format(averagePct)}%",
                                    style = NumericMetricStyle,
                                    color = cs.primary
                                )
                            }
                            StatusPill(
                                text = "${filtered.count { it.percentage >= 90.0 }} Honor Scores",
                                containerColor = cs.tertiaryContainer,
                                contentColor = cs.onTertiaryContainer
                            )
                        }
                        GradeDistributionChart(
                            buckets = buckets,
                            barColors = listOf(cc.present, cs.primary, cs.tertiary, cc.late, cc.absent),
                            trackColor = cs.surfaceContainer
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No grades logged yet",
                        message = "Record quizzes, exams, labs, and project scores to track academic progress.",
                        actionLabel = "Record Grade",
                        onAction = onAddClick
                    )
                }
            } else {
                items(filtered, key = { "gr_${it.id}" }) { grade ->
                    val cat = safeEnum(grade.category, GradeCategory.values(), GradeCategory.EXAM)
                    val pct = grade.percentage
                    val (badgeBg, badgeFg) = when {
                        pct >= 90.0 -> cc.presentContainer to cc.present
                        pct >= 80.0 -> cs.primaryContainer to cs.onPrimaryContainer
                        pct >= 70.0 -> cc.lateContainer to cc.late
                        else -> cc.absentContainer to cc.absent
                    }
                    EditorialCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatusPill(
                                text = grade.letterGrade,
                                containerColor = badgeBg,
                                contentColor = badgeFg
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = grade.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.studentNameMap[grade.studentId] ?: "Student"} · ${state.classNameMap[grade.classId] ?: "Class"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${cat.label} · ${DateUtils.formatMonthDay(grade.dateIso)} · ${grade.score.toInt()}/${grade.maxScore.toInt()} (${pct.toInt()}%)",
                                    style = NumericCompactStyle,
                                    color = cs.primary
                                )
                                if (grade.remark.isNotBlank()) {
                                    Text(
                                        text = grade.remark,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = { onEditGrade(grade) }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = cs.onSurfaceVariant, modifier = Modifier.size(19.dp))
                                }
                                IconButton(onClick = { deleteTarget = grade }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_delete), tint = cs.error, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Grade?",
            message = "Delete ${target.title} score?",
            onConfirm = {
                onDeleteGrade(target)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun GradeDistributionChart(
    buckets: List<Pair<String, Int>>,
    barColors: List<Color>,
    trackColor: Color
) {
    val maxCount = (buckets.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
        ) {
            val count = buckets.size
            val gap = 16.dp.toPx()
            val barWidth = (size.width - gap * (count - 1)) / count
            val radius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            buckets.forEachIndexed { idx, (_, value) ->
                val x = idx * (barWidth + gap)
                // Full track
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = radius
                )
                if (value > 0) {
                    val fraction = value.toFloat() / maxCount.toFloat()
                    val h = (size.height * fraction).coerceAtLeast(12.dp.toPx())
                    drawRoundRect(
                        color = barColors.getOrElse(idx) { barColors.last() },
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = radius
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            buckets.forEach { (label, value) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    Text("$value", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradeFormSheet(
    initial: GradeEntity?,
    students: List<StudentEntity>,
    classes: List<SchoolClassEntity>,
    onSave: (GradeEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var studentId by remember { mutableStateOf(initial?.studentId ?: students.firstOrNull()?.id ?: 0L) }
    var classId by remember { mutableStateOf(initial?.classId ?: classes.firstOrNull()?.id ?: 0L) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember {
        mutableStateOf(safeEnum(initial?.category ?: "", GradeCategory.values(), GradeCategory.EXAM))
    }
    var scoreText by remember { mutableStateOf(initial?.score?.toInt()?.toString() ?: "") }
    var maxScoreText by remember { mutableStateOf(initial?.maxScore?.toInt()?.toString() ?: "100") }
    var remark by remember { mutableStateOf(initial?.remark ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "Record Grade" else "Edit Grade",
                style = MaterialTheme.typography.headlineSmall
            )
            if (students.isNotEmpty()) {
                val chosenStudent = students.firstOrNull { it.id == studentId } ?: students.first()
                PickerField(
                    label = "Student",
                    selectedLabel = "${chosenStudent.fullName} (${chosenStudent.rollNumber})",
                    options = students,
                    optionLabel = { "${it.fullName} · Gr ${it.gradeLevel}" },
                    onSelect = {
                        studentId = it.id
                        if (it.classId != null && initial == null) classId = it.classId
                    }
                )
            }
            if (classes.isNotEmpty()) {
                val chosenClass = classes.firstOrNull { it.id == classId } ?: classes.first()
                PickerField(
                    label = "Class",
                    selectedLabel = chosenClass.name,
                    options = classes,
                    optionLabel = { "${it.name} (${it.courseCode})" },
                    onSelect = { classId = it.id }
                )
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorMsg = null },
                label = { Text("Assessment Title *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("grade_title_input")
            )
            PickerField(
                label = "Category",
                selectedLabel = category.label,
                options = GradeCategory.values().toList(),
                optionLabel = { it.label },
                onSelect = { category = it }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it; errorMsg = null },
                    label = { Text("Score *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("grade_score_input")
                )
                OutlinedTextField(
                    value = maxScoreText,
                    onValueChange = { maxScoreText = it },
                    label = { Text("Out Of") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = remark,
                onValueChange = { remark = it },
                label = { Text("Teacher Remark") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                Button(
                    onClick = {
                        val scoreVal = scoreText.toDoubleOrNull()
                        val maxVal = maxScoreText.toDoubleOrNull() ?: 100.0
                        when {
                            students.isEmpty() || classes.isEmpty() -> errorMsg = "Add a student and class first."
                            title.isBlank() -> errorMsg = "Enter an assessment title."
                            scoreVal == null || scoreVal < 0.0 -> errorMsg = "Enter a valid numeric score."
                            maxVal <= 0.0 -> errorMsg = "Max score must be greater than zero."
                            else -> onSave(
                                GradeEntity(
                                    id = initial?.id ?: 0L,
                                    studentId = studentId,
                                    classId = classId,
                                    title = title.trim(),
                                    category = category.name,
                                    score = scoreVal,
                                    maxScore = maxVal,
                                    dateIso = initial?.dateIso ?: DateUtils.todayIso(),
                                    remark = remark.trim()
                                )
                            )
                        }
                    },
                    modifier = Modifier.testTag("save_grade_button")
                ) { Text(stringResource(R.string.action_save)) }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
