package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.data.FeeCategory
import com.example.data.FeeInvoiceEntity
import com.example.data.FeeStatus
import com.example.data.NoticeCategory
import com.example.data.NoticeEntity
import com.example.data.StudentEntity
import com.example.data.safeEnum
import com.example.ui.components.PickerField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeeFormSheet(
    initial: FeeInvoiceEntity?,
    students: List<StudentEntity>,
    onSave: (FeeInvoiceEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var studentId by remember { mutableStateOf(initial?.studentId ?: students.firstOrNull()?.id ?: 0L) }
    var title by remember { mutableStateOf(initial?.title ?: "Fall Tuition Installment") }
    var category by remember { mutableStateOf(safeEnum(initial?.category ?: "", FeeCategory.values(), FeeCategory.TUITION)) }
    var status by remember { mutableStateOf(safeEnum(initial?.status ?: "", FeeStatus.values(), FeeStatus.PENDING)) }
    var amountText by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var dueDateIso by remember { mutableStateOf(initial?.dueDateIso ?: DateUtils.offsetDaysIso(DateUtils.todayIso(), 14)) }
    var note by remember { mutableStateOf(initial?.note ?: "") }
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
            Text(if (initial == null) "New Fee Invoice" else "Edit Invoice", style = MaterialTheme.typography.headlineSmall)
            if (students.isNotEmpty()) {
                val chosen = students.firstOrNull { it.id == studentId } ?: students.first()
                PickerField(
                    label = "Student",
                    selectedLabel = "${chosen.fullName} (${chosen.rollNumber})",
                    options = students,
                    optionLabel = { "${it.fullName} · Gr ${it.gradeLevel}" },
                    onSelect = { studentId = it.id }
                )
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorMsg = null },
                label = { Text("Invoice Label *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("fee_title_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; errorMsg = null },
                    label = { Text("Amount ($) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("fee_amount_input")
                )
                OutlinedTextField(
                    value = dueDateIso,
                    onValueChange = { dueDateIso = it },
                    label = { Text("Due (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PickerField(
                    label = "Category",
                    selectedLabel = category.label,
                    options = FeeCategory.values().toList(),
                    optionLabel = { it.label },
                    onSelect = { category = it },
                    modifier = Modifier.weight(1f)
                )
                PickerField(
                    label = "Status",
                    selectedLabel = status.label,
                    options = FeeStatus.values().toList(),
                    optionLabel = { it.label },
                    onSelect = { status = it },
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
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
                        val amt = amountText.toDoubleOrNull()
                        when {
                            students.isEmpty() -> errorMsg = "Enroll a student first."
                            title.isBlank() -> errorMsg = "Enter an invoice label."
                            amt == null || amt <= 0.0 -> errorMsg = "Enter a valid positive amount."
                            else -> onSave(
                                FeeInvoiceEntity(
                                    id = initial?.id ?: 0L,
                                    studentId = studentId,
                                    title = title.trim(),
                                    category = category.name,
                                    amount = amt,
                                    dueDateIso = dueDateIso.trim().ifEmpty { DateUtils.todayIso() },
                                    status = status.name,
                                    paidDateIso = if (status == FeeStatus.PAID) {
                                        initial?.paidDateIso?.ifBlank { DateUtils.todayIso() } ?: DateUtils.todayIso()
                                    } else "",
                                    note = note.trim()
                                )
                            )
                        }
                    },
                    modifier = Modifier.testTag("save_fee_button")
                ) { Text(stringResource(R.string.action_save)) }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeFormSheet(
    initial: NoticeEntity?,
    defaultAuthor: String,
    onSave: (NoticeEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var author by remember { mutableStateOf(initial?.authorName ?: defaultAuthor) }
    var category by remember { mutableStateOf(safeEnum(initial?.category ?: "", NoticeCategory.values(), NoticeCategory.ACADEMIC)) }
    var pinned by remember { mutableStateOf(initial?.pinned ?: false) }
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
            Text(if (initial == null) "Post Campus Notice" else "Edit Notice", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorMsg = null },
                label = { Text("Headline *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("notice_title_input")
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it; errorMsg = null },
                label = { Text("Details *") },
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("notice_body_input")
            )
            PickerField(
                label = "Category",
                selectedLabel = category.label,
                options = NoticeCategory.values().toList(),
                optionLabel = { it.label },
                onSelect = { category = it }
            )
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Posted By") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                Text("Pin to top of campus announcements", style = MaterialTheme.typography.bodyMedium)
            }
            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                Button(
                    onClick = {
                        when {
                            title.isBlank() -> errorMsg = "Enter a notice headline."
                            body.isBlank() -> errorMsg = "Enter notice details."
                            else -> onSave(
                                NoticeEntity(
                                    id = initial?.id ?: 0L,
                                    title = title.trim(),
                                    body = body.trim(),
                                    category = category.name,
                                    authorName = author.trim().ifEmpty { "Administration" },
                                    dateIso = initial?.dateIso ?: DateUtils.todayIso(),
                                    pinned = pinned,
                                    createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                )
                            )
                        }
                    },
                    modifier = Modifier.testTag("save_notice_button")
                ) { Text(stringResource(R.string.action_save)) }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
