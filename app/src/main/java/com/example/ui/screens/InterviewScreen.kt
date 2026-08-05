package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InterviewSessionEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewScreen(
    selectedRole: String,
    interviewQuestion: String,
    userAnswerText: String,
    feedbackText: String,
    isEvaluating: Boolean,
    pastSessions: List<InterviewSessionEntity>,
    onSelectRole: (String) -> Unit,
    onAnswerTextChange: (String) -> Unit,
    onEvaluateAnswer: () -> Unit,
    onBack: () -> Unit
) {
    val roles = listOf("Backend Software Engineer", "AI/ML Engineer", "Product Manager", "Data Engineer")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "AI Mock Interview Simulator",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Tier 1 Bar Raiser Evaluation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("interview_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Target Role Filter Chips
            item {
                Text(
                    text = "Select Target Role Focus",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                ScrollableTabRow(
                    selectedTabIndex = roles.indexOf(selectedRole).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    divider = {}
                ) {
                    roles.forEach { role ->
                        Tab(
                            selected = role == selectedRole,
                            onClick = { onSelectRole(role) },
                            text = {
                                Text(
                                    text = role,
                                    fontSize = 12.sp,
                                    fontWeight = if (role == selectedRole) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.testTag("interview_role_tab_${role.replace(" ", "_")}")
                        )
                    }
                }
            }

            // Question Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ApexDarkSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ApexAccentGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "BAR RAISER ROUND",
                                    color = ApexAccentGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = interviewQuestion,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 21.sp
                        )
                    }
                }
            }

            // Answer Input
            item {
                Column {
                    Text(
                        text = "Your Response / System Design Walkthrough",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = userAnswerText,
                        onValueChange = onAnswerTextChange,
                        placeholder = { Text("Explain your approach, components, time/space trade-offs, edge cases...", fontSize = 13.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .testTag("interview_answer_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            // Submit Button
            item {
                Button(
                    onClick = onEvaluateAnswer,
                    enabled = userAnswerText.isNotBlank() && !isEvaluating,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ApexSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("interview_evaluate_button")
                ) {
                    if (isEvaluating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Bar Raiser Evaluating Response...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = "Submit Answer"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Submit & Get Bar Raiser Feedback", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Evaluation Feedback Card
            if (feedbackText.isNotBlank()) {
                item {
                    Text(
                        text = "Bar Raiser Feedback & Model Answer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ApexSecondary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Assessment,
                                    contentDescription = "Score",
                                    tint = ApexSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Interview Score & Analysis",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = ApexSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = feedbackText,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // History Log
            if (pastSessions.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Practice Sessions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(pastSessions, key = { it.id }) { session ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = session.roleTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ApexTertiaryContainer
                                ) {
                                    Text(
                                        text = "${session.score}/100",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF047857),
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = session.questionText,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
