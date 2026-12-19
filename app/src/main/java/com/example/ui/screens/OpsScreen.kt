package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.data.FeeCategory
import com.example.data.FeeInvoiceEntity
import com.example.data.FeeStatus
import com.example.data.NoticeCategory
import com.example.data.NoticeEntity
import com.example.data.SchoolProfileEntity
import com.example.data.safeEnum
import com.example.ui.OpsTab
import com.example.ui.SchoolUiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.NumericCompactStyle
import com.example.ui.theme.NumericMetricStyle
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpsScreen(
    state: SchoolUiState,
    activeTab: OpsTab,
    onTabChange: (OpsTab) -> Unit,
    onMarkFeePaid: (FeeInvoiceEntity) -> Unit,
    onEditFee: (FeeInvoiceEntity) -> Unit,
    onDeleteFee: (FeeInvoiceEntity) -> Unit,
    onTogglePin: (NoticeEntity) -> Unit,
    onEditNotice: (NoticeEntity) -> Unit,
    onDeleteNotice: (NoticeEntity) -> Unit,
    onSaveProfile: (SchoolProfileEntity) -> Unit,
    onResetSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val cc = LocalCampusColors.current
    val currency = NumberFormat.getCurrencyInstance(Locale.US)

    var feeFilter by remember { mutableStateOf("All") }
    var noticeFilter by remember { mutableStateOf("All") }
    var deleteFeeTarget by remember { mutableStateOf<FeeInvoiceEntity?>(null) }
    var deleteNoticeTarget by remember { mutableStateOf<NoticeEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val filteredFees = remember(state.fees, feeFilter) {
        if (feeFilter == "All") state.fees
        else state.fees.filter { it.status == feeFilter }
    }
    val filteredNotices = remember(state.notices, noticeFilter) {
        if (noticeFilter == "All") state.notices
        else state.notices.filter { it.category == noticeFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Operations",
            style = MaterialTheme.typography.headlineMedium,
            color = cs.onBackground
        )
        Text(
            text = "Fees, campus notices & school settings",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            OpsTab.values().forEachIndexed { idx, tab ->
                SegmentedButton(
                    selected = activeTab == tab,
                    onClick = { onTabChange(tab) },
                    shape = SegmentedButtonDefaults.itemShape(idx, OpsTab.values().size),
                    modifier = Modifier.testTag("ops_tab_${tab.name.lowercase()}")
                ) {
                    Text(tab.label, maxLines = 1, softWrap = false)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        when (activeTab) {
            OpsTab.FEES -> {
                FilterChipRow(
                    items = listOf("All") + FeeStatus.values().map { it.name },
                    selected = feeFilter,
                    labelOf = { code ->
                        if (code == "All") "All"
                        else safeEnum(code, FeeStatus.values(), FeeStatus.PENDING).label
                    },
                    onSelect = { feeFilter = it }
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        EditorialCard(containerColor = cs.surfaceContainerLow) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val total = state.totalFeesBilled.coerceAtLeast(1.0)
                                val collectedRatio = (state.totalFeesCollected / total * 100).toInt()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Collected", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                        Text(currency.format(state.totalFeesCollected), style = NumericMetricStyle, color = cc.present)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Pending / Overdue", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                        Text(
                                            currency.format(state.totalFeesPending + state.totalFeesOverdue),
                                            style = NumericCompactStyle.copy(fontWeight = FontWeight.Bold),
                                            color = if (state.totalFeesOverdue > 0) cc.absent else cc.late
                                        )
                                        Text("$collectedRatio% of billed", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(cs.surfaceContainerHighest)
                                ) {
                                    if (state.totalFeesCollected > 0) {
                                        Box(Modifier.weight((state.totalFeesCollected / total).toFloat()).height(8.dp).background(cc.present))
                                    }
                                    if (state.totalFeesPending > 0) {
                                        Box(Modifier.weight((state.totalFeesPending / total).toFloat()).height(8.dp).background(cc.late))
                                    }
                                    if (state.totalFeesOverdue > 0) {
                                        Box(Modifier.weight((state.totalFeesOverdue / total).toFloat()).height(8.dp).background(cc.absent))
                                    }
                                }
                            }
                        }
                    }

                    if (filteredFees.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No fee invoices",
                                message = "Create tuition, lab, or transport invoices to monitor balances.",
                                actionLabel = "Create Invoice",
                                onAction = onAddClick
                            )
                        }
                    } else {
                        items(filteredFees, key = { "fee_${it.id}" }) { inv ->
                            val status = safeEnum(inv.status, FeeStatus.values(), FeeStatus.PENDING)
                            val cat = safeEnum(inv.category, FeeCategory.values(), FeeCategory.TUITION)
                            val (bg, fg) = feeTone(status)
                            EditorialCard {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(text = "${cat.label} · ${status.label}", containerColor = bg, contentColor = fg)
                                        Text(
                                            text = currency.format(inv.amount),
                                            style = NumericCompactStyle.copy(fontWeight = FontWeight.Bold),
                                            color = cs.onSurface
                                        )
                                    }
                                    Text(inv.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${state.studentNameMap[inv.studentId] ?: "Student"} · Due ${DateUtils.formatMonthDay(inv.dueDateIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (status != FeeStatus.PAID) {
                                            FilledTonalButton(
                                                onClick = { onMarkFeePaid(inv) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                modifier = Modifier.testTag("mark_paid_${inv.id}")
                                            ) {
                                                Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(stringResource(R.string.action_mark_paid))
                                            }
                                        } else {
                                            Text(
                                                "Paid ${if (inv.paidDateIso.isNotBlank()) DateUtils.formatMonthDay(inv.paidDateIso) else ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cc.present
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = { onEditFee(inv) }) {
                                                Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = cs.onSurfaceVariant, modifier = Modifier.size(19.dp))
                                            }
                                            IconButton(onClick = { deleteFeeTarget = inv }) {
                                                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_delete), tint = cs.error, modifier = Modifier.size(19.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OpsTab.NOTICES -> {
                FilterChipRow(
                    items = listOf("All") + NoticeCategory.values().map { it.name },
                    selected = noticeFilter,
                    labelOf = { code ->
                        if (code == "All") "All"
                        else safeEnum(code, NoticeCategory.values(), NoticeCategory.ACADEMIC).label
                    },
                    onSelect = { noticeFilter = it }
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredNotices.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No announcements yet",
                                message = "Publish campus alerts, events, and academic updates for teachers and families.",
                                actionLabel = "Post Notice",
                                onAction = onAddClick
                            )
                        }
                    } else {
                        items(filteredNotices, key = { "nt_${it.id}" }) { notice ->
                            val cat = safeEnum(notice.category, NoticeCategory.values(), NoticeCategory.ACADEMIC)
                            val (bg, fg) = noticeColors(cat)
                            EditorialCard {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(text = cat.label, containerColor = bg, contentColor = fg)
                                        Text(
                                            DateUtils.formatReadable(notice.dateIso),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                    Text(notice.title, style = MaterialTheme.typography.titleMedium)
                                    Text(notice.body, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "By ${notice.authorName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row {
                                            IconButton(onClick = { onTogglePin(notice) }) {
                                                Icon(
                                                    imageVector = if (notice.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                                    contentDescription = stringResource(R.string.cd_pin),
                                                    tint = if (notice.pinned) cs.secondary else cs.onSurfaceVariant,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            IconButton(onClick = { onEditNotice(notice) }) {
                                                Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = cs.onSurfaceVariant, modifier = Modifier.size(19.dp))
                                            }
                                            IconButton(onClick = { deleteNoticeTarget = notice }) {
                                                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.cd_delete), tint = cs.error, modifier = Modifier.size(19.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OpsTab.SCHOOL -> {
                SchoolSettingsSection(
                    profile = state.profile,
                    onSaveProfile = onSaveProfile,
                    onRequestReset = { showResetConfirm = true },
                    onRequestClear = { showClearConfirm = true }
                )
            }
        }
    }

    deleteFeeTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Invoice?",
            message = "Delete ${target.title}?",
            onConfirm = {
                onDeleteFee(target)
                deleteFeeTarget = null
            },
            onDismiss = { deleteFeeTarget = null }
        )
    }
    deleteNoticeTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Notice?",
            message = "Delete \"${target.title}\"?",
            onConfirm = {
                onDeleteNotice(target)
                deleteNoticeTarget = null
            },
            onDismiss = { deleteNoticeTarget = null }
        )
    }
    if (showResetConfirm) {
        ConfirmDeleteDialog(
            title = "Restore Sample School?",
            message = "This replaces current records with the starter Oakridge Academy dataset.",
            confirmLabel = stringResource(R.string.action_reset),
            onConfirm = {
                showResetConfirm = false
                onResetSampleData()
            },
            onDismiss = { showResetConfirm = false }
        )
    }
    if (showClearConfirm) {
        ConfirmDeleteDialog(
            title = "Clear All Records?",
            message = "This deletes all students, staff, classes, attendance, grades, fees, and notices from this device.",
            confirmLabel = "Clear All",
            onConfirm = {
                showClearConfirm = false
                onClearAllData()
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}

@Composable
private fun SchoolSettingsSection(
    profile: SchoolProfileEntity,
    onSaveProfile: (SchoolProfileEntity) -> Unit,
    onRequestReset: () -> Unit,
    onRequestClear: () -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile.name) }
    var tagline by remember(profile) { mutableStateOf(profile.tagline) }
    var term by remember(profile) { mutableStateOf(profile.term) }
    var principal by remember(profile) { mutableStateOf(profile.principalName) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var phone by remember(profile) { mutableStateOf(profile.phone) }
    var address by remember(profile) { mutableStateOf(profile.address) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("School Identity", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("School Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Motto / Tagline") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Active Term") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = principal, onValueChange = { principal = it }, label = { Text("Principal") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Office Phone") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Office Email") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Campus Address") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveProfile(
                                profile.copy(
                                    name = name.trim().ifEmpty { profile.name },
                                    tagline = tagline.trim(),
                                    term = term.trim().ifEmpty { profile.term },
                                    principalName = principal.trim(),
                                    email = email.trim(),
                                    phone = phone.trim(),
                                    address = address.trim()
                                )
                            )
                        },
                        modifier = Modifier.align(Alignment.End).testTag("save_school_profile_button")
                    ) {
                        Text("Save Profile")
                    }
                }
            }
        }
        item {
            EditorialCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Storage, null, tint = MaterialTheme.colorScheme.primary)
                        Text("On-Device Data", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "All students, staff, classes, attendance logs, grades, fee invoices, and notices are stored locally in SQLite on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onRequestReset, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reset Sample", maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = onRequestClear,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Delete, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Clear All", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}
