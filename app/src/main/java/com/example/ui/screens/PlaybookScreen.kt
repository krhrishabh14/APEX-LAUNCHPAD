package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class PlaybookItem(
    val title: String,
    val category: String,
    val summary: String,
    val templateContent: String
)

data class OffCampusDrive(
    val companyName: String,
    val roleTitle: String,
    val eligibility: String,
    val deadline: String,
    val status: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybookScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Cold Outreach", "Off-Campus Drives", "Offer Negotiation")

    val outreachTemplates = listOf(
        PlaybookItem(
            title = "Cold Email to Engineering Manager",
            category = "LinkedIn / Email",
            summary = "High-converting 3-sentence email showcasing real proof of work rather than begging for a referral.",
            templateContent = """
Subject: Impressed by your team's work on [System Feature] / Quick question on [Tech Stack]

Hi [Manager Name],

I was reading about how [Company] handles [System Challenge, e.g. real-time order processing], and it inspired me to build a open-source project benchmarking [Tech Stack, e.g. Go + Kafka vs Node.js] handling 5,000 req/sec.

Live Demo & Code: [Link to GitHub/Portfolio]

I would love to get 3 minutes of your brief technical feedback on how my cache-invalidation logic compares to production standards at [Company].

Best regards,
[Your Name]
Tier 2/3 College CS Senior | [Your Portfolio Link]
            """.trimIndent()
        ),
        PlaybookItem(
            title = "Referral Request to Senior Engineer Alum",
            category = "LinkedIn DM",
            summary = "Concise DM sent to alumni or senior developers after building an impactful project.",
            templateContent = """
Hi [Name],

Hope you are doing well! As a fellow student passionate about backend systems, I've been following your journey at [Company].

I recently applied for the [Role Name, Job ID: 12345] position. I've built [1-sentence description of relevant project with metrics, e.g. Redis-cached microservice reducing latency by 40%].

Job Link & Resume: [Link]

If you feel my profile aligns with the team, would you be open to submitting an internal referral? I'd be super grateful!

Best,
[Your Name]
            """.trimIndent()
        )
    )

    val driveList = listOf(
        OffCampusDrive(
            companyName = "Uber / Razorpay / Swiggy",
            roleTitle = "Software Development Engineer - 1",
            eligibility = "B.Tech/BE (2025/2026 Graduates from Any College)",
            deadline = "Apply via Off-Campus Portal / Employee Referral",
            status = "Hiring Active"
        ),
        OffCampusDrive(
            companyName = "Google / Atlassian / Microsoft",
            roleTitle = "Early Career Software Engineer",
            eligibility = "Tier 1/2/3/4 College Students (Passouts & Seniors)",
            deadline = "Global Hiring Challenge",
            status = "Registration Open"
        ),
        OffCampusDrive(
            companyName = "High-Growth AI Unicorns (Perplexity / Pinecone)",
            roleTitle = "Junior AI Engineer / Backend Dev",
            eligibility = "Open to Candidates with Top GitHub Proof-of-Work",
            deadline = "Direct Outreach to Hiring Managers",
            status = "Continuous Hiring"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Off-Campus & Outreach Playbook",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Tier 1 Recruiter Hacks & Cold Messaging",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("playbook_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("playbook_tab_$index")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }

                when (selectedTab) {
                    0 -> {
                        items(outreachTemplates) { template ->
                            PlaybookCard(
                                item = template,
                                onCopy = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Template", template.templateContent))
                                    Toast.makeText(context, "Template copied to clipboard!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                    1 -> {
                        items(driveList) { drive ->
                            DriveCard(drive = drive)
                        }
                    }
                    2 -> {
                        item {
                            NegotiationRuleCard()
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun PlaybookCard(
    item: PlaybookItem,
    onCopy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ApexPrimaryContainer
                ) {
                    Text(
                        text = item.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ApexPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Template",
                        tint = ApexPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.summary,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.templateContent,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun DriveCard(drive: OffCampusDrive) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = drive.companyName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ApexPrimary
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ApexTertiaryContainer
                ) {
                    Text(
                        text = drive.status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = drive.roleTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Eligibility: ${drive.eligibility}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Strategy: ${drive.deadline}",
                fontSize = 12.sp,
                color = ApexSecondary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun NegotiationRuleCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Paid,
                    contentDescription = "Money",
                    tint = ApexAccentGold,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tier 1 Salary & Offer Negotiation Principles",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val rules = listOf(
                "Rule 1: Never state your exact past salary or low expectations first. Ask for the company's budgeted compensation band for the role.",
                "Rule 2: Compete with competing offers or clear market benchmarks (e.g. Level.fyi) rather than personal expenses.",
                "Rule 3: Negotiate total compensation (Base Salary + Joining Bonus + ESOPs/RSU grants + Relocation Allowance).",
                "Rule 4: Always get offer revisions in formal written email format before declining other processes."
            )

            rules.forEach { rule ->
                Text(
                    text = "• $rule",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}
