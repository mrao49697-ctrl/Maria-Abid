package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.R
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DailyLog
import com.example.data.Lead
import com.example.ui.theme.AloeGold
import com.example.ui.theme.AloeGreen
import com.example.ui.theme.DarkForest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CRMScreen(
    viewModel: CRMViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val currentDateLog by viewModel.currentDateLog.collectAsStateWithLifecycle()

    val leads by viewModel.filteredLeads.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()

    // Dashboard cumulative states
    val totalTimeSpent by viewModel.totalTimeSpent.collectAsStateWithLifecycle()
    val totalInterviews by viewModel.totalInterviews.collectAsStateWithLifecycle()
    val totalTrainings by viewModel.totalTrainings.collectAsStateWithLifecycle()
    val totalClosings by viewModel.totalClosings.collectAsStateWithLifecycle()
    val totalCalls by viewModel.totalCalls.collectAsStateWithLifecycle()

    // Navigation and screen sub-states
    var selectedTab by remember { mutableStateOf(0) } // 0: Dashboard, 1: Leads, 2: History
    var showAddLeadDialog by remember { mutableStateOf(false) }
    var leadToEdit by remember { mutableStateOf<Lead?>(null) }
    var leadToDelete by remember { mutableStateOf<Lead?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_logo),
                            contentDescription = "App Logo",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = Trans.get("app_title", currentLanguage),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                            Text(
                                text = Trans.get("app_sub_title", currentLanguage),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text(Trans.get("dashboard", currentLanguage)) },
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Leads") },
                    label = { Text(Trans.get("leads_tracker", currentLanguage)) },
                    modifier = Modifier.testTag("nav_leads")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = "Logs") },
                    label = { Text(Trans.get("daily_logs", currentLanguage)) },
                    modifier = Modifier.testTag("nav_logs")
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                ExtendedFloatingActionButton(
                    text = { Text(Trans.get("add_lead", currentLanguage)) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    onClick = {
                        leadToEdit = null
                        showAddLeadDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_lead_fab")
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        // Fluidity limits standard width on wide screens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "tab_switch"
                ) { targetTab ->
                    when (targetTab) {
                        0 -> DashboardTab(
                            currentLanguage = currentLanguage,
                            selectedDate = selectedDate,
                            currentLog = currentDateLog ?: DailyLog(date = selectedDate),
                            totalTime = totalTimeSpent,
                            totalInterviews = totalInterviews,
                            totalTrainings = totalTrainings,
                            totalClosings = totalClosings,
                            totalCalls = totalCalls,
                            onDateChange = { days ->
                                val newDate = changeDateByDays(days, selectedDate)
                                viewModel.setSelectedDate(newDate)
                            },
                            onSaveLog = { time, interviews, trainings, closings, calls ->
                                viewModel.saveDailyLog(time, interviews, trainings, closings, calls)
                                Toast.makeText(context, Trans.get("log_saved", currentLanguage), Toast.LENGTH_SHORT).show()
                            }
                        )
                        1 -> LeadsTab(
                            leads = leads,
                            currentLanguage = currentLanguage,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            onEditLead = {
                                leadToEdit = it
                                showAddLeadDialog = true
                            },
                            onDeleteLead = { leadToDelete = it },
                            onStatusChange = { lead, newStatus ->
                                viewModel.saveLead(
                                    id = lead.id,
                                    name = lead.name,
                                    phoneNumber = lead.phoneNumber,
                                    status = newStatus,
                                    notes = lead.notes
                                )
                                Toast.makeText(context, Trans.get("lead_status_changed", currentLanguage), Toast.LENGTH_SHORT).show()
                            }
                        )
                        2 -> HistoryLogsTab(
                            logs = logs,
                            currentLanguage = currentLanguage,
                            onSelectLog = { log ->
                                viewModel.setSelectedDate(log.date)
                                selectedTab = 0
                            }
                        )
                    }
                }
            }
        }
    }

    // Add / Edit Lead Dialog
    if (showAddLeadDialog) {
        LeadDialog(
            lead = leadToEdit,
            currentLanguage = currentLanguage,
            onDismiss = { showAddLeadDialog = false },
            onConfirm = { name, phone, status, notes ->
                viewModel.saveLead(
                    id = leadToEdit?.id ?: 0,
                    name = name,
                    phoneNumber = phone,
                    status = status,
                    notes = notes
                )
                showAddLeadDialog = false
                Toast.makeText(context, Trans.get("lead_saved", currentLanguage), Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Delete Confirmation Dialog
    if (leadToDelete != null) {
        AlertDialog(
            onDismissRequest = { leadToDelete = null },
            title = { Text(Trans.get("delete", currentLanguage)) },
            text = { Text(Trans.get("delete_confirm", currentLanguage)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        leadToDelete?.let { viewModel.deleteLead(it) }
                        leadToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(Trans.get("delete", currentLanguage))
                }
            },
            dismissButton = {
                TextButton(onClick = { leadToDelete = null }) {
                    Text(Trans.get("cancel", currentLanguage))
                }
            }
        )
    }
}

// Helper to add/subtract days from String date representation
fun changeDateByDays(days: Int, currentDateStr: String): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return try {
        val date = sdf.parse(currentDateStr) ?: Date()
        val cal = Calendar.getInstance()
        cal.time = date
        cal.add(Calendar.DAY_OF_YEAR, days)
        sdf.format(cal.time)
    } catch (e: Exception) {
        currentDateStr
    }
}

@Composable
fun DashboardTab(
    currentLanguage: Language,
    selectedDate: String,
    currentLog: DailyLog,
    totalTime: Float,
    totalInterviews: Int,
    totalTrainings: Int,
    totalClosings: Int,
    totalCalls: Int,
    onDateChange: (Int) -> Unit,
    onSaveLog: (Float, Int, Int, Int, Int) -> Unit
) {
    var editTimeSpent by remember(currentLog) { mutableStateOf(currentLog.timeSpent.toString()) }
    var editInterviews by remember(currentLog) { mutableStateOf(currentLog.interviewsCount) }
    var editTrainings by remember(currentLog) { mutableStateOf(currentLog.trainingsCount) }
    var editClosings by remember(currentLog) { mutableStateOf(currentLog.closingsCount) }
    var editCalls by remember(currentLog) { mutableStateOf(currentLog.callsCount) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Date Navigation Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onDateChange(-1) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Previous Day")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (selectedDate == SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) {
                                "${Trans.get("today", currentLanguage)} ($selectedDate)"
                            } else {
                                selectedDate
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = Trans.get("summary_today", currentLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(onClick = { onDateChange(1) }) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Next Day")
                    }
                }
            }
        }

        // Today's Stats Row
        item {
            Text(
                text = Trans.get("summary_today", currentLanguage),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = AloeGreen
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = Trans.get("total_time", currentLanguage),
                    value = "${currentLog.timeSpent} ${Trans.get("hours", currentLanguage)}",
                    icon = Icons.Default.AccessTime,
                    color = AloeGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = Trans.get("total_calls", currentLanguage),
                    value = currentLog.callsCount.toString(),
                    icon = Icons.Default.Call,
                    color = AloeGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = Trans.get("total_interviews", currentLanguage),
                    value = currentLog.interviewsCount.toString(),
                    icon = Icons.Default.AssignmentInd,
                    color = Color(0xFF1E88E5),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = Trans.get("total_trainings", currentLanguage),
                    value = currentLog.trainingsCount.toString(),
                    icon = Icons.Default.Book,
                    color = Color(0xFF673AB7),
                    modifier = Modifier.weight(1.0f)
                )
                StatCard(
                    title = Trans.get("total_closings", currentLanguage),
                    value = currentLog.closingsCount.toString(),
                    icon = Icons.Default.EmojiEvents,
                    color = Color(0xFFE53935),
                    modifier = Modifier.weight(1.0f)
                )
            }
        }

        // Quick Input/Update Daily Log Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = Trans.get("log_today", currentLanguage),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Hours Input
                    OutlinedTextField(
                        value = editTimeSpent,
                        onValueChange = { editTimeSpent = it },
                        label = { Text(Trans.get("time_spent", currentLanguage)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Calls Incrementor
                    CounterSelector(
                        label = Trans.get("calls_made", currentLanguage),
                        count = editCalls,
                        onValueChange = { editCalls = it }
                    )

                    // Interviews Incrementor
                    CounterSelector(
                        label = Trans.get("interviews", currentLanguage),
                        count = editInterviews,
                        onValueChange = { editInterviews = it }
                    )

                    // Trainings Incrementor
                    CounterSelector(
                        label = Trans.get("trainings", currentLanguage),
                        count = editTrainings,
                        onValueChange = { editTrainings = it }
                    )

                    // Closings Incrementor
                    CounterSelector(
                        label = Trans.get("closings", currentLanguage),
                        count = editClosings,
                        onValueChange = { editClosings = it }
                    )

                    Button(
                        onClick = {
                            val time = editTimeSpent.toFloatOrNull() ?: 0f
                            onSaveLog(time, editInterviews, editTrainings, editClosings, editCalls)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_log_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = AloeGreen)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                        Text(
                            text = Trans.get("save_log", currentLanguage),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Cumulative All-Time Stats Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = DarkForest)
                        Text(
                            text = Trans.get("stats_all_time", currentLanguage),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkForest
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = Trans.get("total_time", currentLanguage), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "$totalTime ${Trans.get("hours", currentLanguage)}",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = Trans.get("total_calls", currentLanguage), style = MaterialTheme.typography.bodyMedium)
                        Text(text = totalCalls.toString(), fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = Trans.get("total_interviews", currentLanguage), style = MaterialTheme.typography.bodyMedium)
                        Text(text = totalInterviews.toString(), fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = Trans.get("total_trainings", currentLanguage), style = MaterialTheme.typography.bodyMedium)
                        Text(text = totalTrainings.toString(), fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = Trans.get("total_closings", currentLanguage), style = MaterialTheme.typography.bodyMedium)
                        Text(text = totalClosings.toString(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CounterSelector(
    label: String,
    count: Int,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { if (count > 0) onValueChange(count - 1) },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease")
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.widthIn(min = 24.dp),
                textAlign = TextAlign.Center
            )
            IconButton(
                onClick = { onValueChange(count + 1) },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase")
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LeadsTab(
    leads: List<Lead>,
    currentLanguage: Language,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onEditLead: (Lead) -> Unit,
    onDeleteLead: (Lead) -> Unit,
    onStatusChange: (Lead, String) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text(Trans.get("search_hint", currentLanguage)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_leads_input"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        if (leads.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Text(
                        text = Trans.get("no_leads", currentLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(leads, key = { it.id }) { lead ->
                    LeadCard(
                        lead = lead,
                        currentLanguage = currentLanguage,
                        onEdit = { onEditLead(lead) },
                        onDelete = { onDeleteLead(lead) },
                        onStatusChange = { newStatus -> onStatusChange(lead, newStatus) },
                        onCall = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:${lead.phoneNumber}")
                            }
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LeadCard(
    lead: Lead,
    currentLanguage: Language,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStatusChange: (String) -> Unit,
    onCall: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("lead_card_${lead.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar + Name + Phone
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = getStatusColor(lead.status).copy(alpha = 0.15f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lead.name.firstOrNull()?.toString()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = getStatusColor(lead.status)
                        )
                    }

                    Column {
                        Text(
                            text = lead.name,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = lead.phoneNumber,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Call & Status Action Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onCall,
                        colors = IconButtonDefaults.iconButtonColors(contentColor = AloeGreen)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Call Lead")
                    }

                    // Status Badge
                    StatusBadge(
                        status = lead.status,
                        currentLanguage = currentLanguage,
                        onClick = { expanded = !expanded }
                    )
                }
            }

            // Expanded Section (Notes & Edit/Delete triggers)
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    // Training Progress Notes
                    Column {
                        Text(
                            text = Trans.get("notes", currentLanguage),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lead.notes.ifBlank { Trans.get("not_provided", currentLanguage) },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    // Direct Status Pilling for simple Excel-like toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Trans.get("status", currentLanguage),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Called", "No Response", "Training In-Progress", "Closed").forEach { item ->
                                val selected = lead.status == item
                                Surface(
                                    modifier = Modifier.clickable { onStatusChange(item) },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (selected) getStatusColor(item) else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ) {
                                    Text(
                                        text = when(item) {
                                            "Called" -> Trans.get("called", currentLanguage)
                                            "No Response" -> Trans.get("no_response", currentLanguage)
                                            "Training In-Progress" -> Trans.get("training_in_progress", currentLanguage)
                                            "Closed" -> Trans.get("closed", currentLanguage)
                                            else -> item
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onEdit,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(Trans.get("edit_lead", currentLanguage))
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(Trans.get("delete", currentLanguage))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    status: String,
    currentLanguage: Language,
    onClick: () -> Unit
) {
    Surface(
        color = getStatusColor(status),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = when (status) {
                "Called" -> Trans.get("called", currentLanguage)
                "No Response" -> Trans.get("no_response", currentLanguage)
                "Training In-Progress" -> Trans.get("training_in_progress", currentLanguage)
                "Closed" -> Trans.get("closed", currentLanguage)
                else -> status
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

fun getStatusColor(status: String): Color {
    return when (status) {
        "Called" -> Color(0xFF1E88E5) // Blue
        "No Response" -> Color(0xFF757575) // Gray
        "Training In-Progress" -> AloeGold // Gold/Amber
        "Closed" -> AloeGreen // Forest Green
        else -> Color.Gray
    }
}

@Composable
fun HistoryLogsTab(
    logs: List<DailyLog>,
    currentLanguage: Language,
    onSelectLog: (DailyLog) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = Trans.get("daily_logs", currentLanguage),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = AloeGreen
        )

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Text(
                        text = Trans.get("no_logs", currentLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(logs, key = { it.date }) { log ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLog(log) }
                            .testTag("log_card_${log.date}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = log.date,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = "${Trans.get("total_time", currentLanguage)}: ${log.timeSpent}h",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "📞 ${log.callsCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Badge(containerColor = Color(0xFF1E88E5).copy(alpha = 0.15f)) {
                                    Text("I: ${log.interviewsCount}", color = Color(0xFF1E88E5), style = MaterialTheme.typography.labelSmall)
                                }
                                Badge(containerColor = Color(0xFF673AB7).copy(alpha = 0.15f)) {
                                    Text("T: ${log.trainingsCount}", color = Color(0xFF673AB7), style = MaterialTheme.typography.labelSmall)
                                }
                                Badge(containerColor = Color(0xFFE53935).copy(alpha = 0.15f)) {
                                    Text("C: ${log.closingsCount}", color = Color(0xFFE53935), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadDialog(
    lead: Lead?,
    currentLanguage: Language,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(lead?.name ?: "") }
    var phone by remember { mutableStateOf(lead?.phoneNumber ?: "") }
    var status by remember { mutableStateOf(lead?.status ?: "Called") }
    var notes by remember { mutableStateOf(lead?.notes ?: "") }

    val statusList = listOf("Called", "No Response", "Training In-Progress", "Closed")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (lead == null) Trans.get("add_lead", currentLanguage) else Trans.get("edit_lead", currentLanguage),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                // Name Input
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(Trans.get("name", currentLanguage)) },
                    modifier = Modifier.fillMaxWidth().testTag("lead_dialog_name"),
                    singleLine = true
                )

                // Phone Input
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(Trans.get("phone", currentLanguage)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("lead_dialog_phone"),
                    singleLine = true
                )

                // Status Dropdown / Selection Pill row
                Column {
                    Text(
                        text = Trans.get("status", currentLanguage),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        statusList.forEach { s ->
                            val selected = status == s
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { status = s }
                                    .testTag("lead_dialog_status_$s"),
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) getStatusColor(s) else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ) {
                                Text(
                                    text = when (s) {
                                        "Called" -> Trans.get("called", currentLanguage)
                                        "No Response" -> Trans.get("no_response", currentLanguage)
                                        "Training In-Progress" -> Trans.get("training_in_progress", currentLanguage)
                                        "Closed" -> Trans.get("closed", currentLanguage)
                                        else -> s
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Notes Input
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(Trans.get("notes", currentLanguage)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("lead_dialog_notes"),
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, phone, status, notes)
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AloeGreen),
                modifier = Modifier.testTag("lead_dialog_confirm")
            ) {
                Text(Trans.get("save", currentLanguage))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("lead_dialog_cancel")
            ) {
                Text(Trans.get("cancel", currentLanguage))
            }
        }
    )
}
