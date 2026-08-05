package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.ApexPrimary
import com.example.ui.viewmodel.ApexViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Splash : Screen("splash", "Splash", Icons.Default.RocketLaunch)
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Counsellor : Screen("counsellor", "Counsellor", Icons.Default.SmartToy)
    object Roadmaps : Screen("roadmaps", "Roadmaps", Icons.Default.Map)
    object Resume : Screen("resume", "Resume", Icons.Default.Description)
    object Interview : Screen("interview", "Mock Interview", Icons.Default.RecordVoiceOver)
    object Playbook : Screen("playbook", "Playbook", Icons.Default.Send)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApexNavGraph(viewModel: ApexViewModel) {
    val navController = rememberNavController()

    val studentProfile by viewModel.studentProfile.collectAsState()
    val dailyTasks by viewModel.dailyTasks.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val counsellorInput by viewModel.counsellorInput.collectAsState()
    val isCounsellorLoading by viewModel.isCounsellorLoading.collectAsState()

    val selectedTrack by viewModel.selectedTrack.collectAsState()
    val skillNodes by viewModel.skillNodes.collectAsState()

    val resumeText by viewModel.resumeText.collectAsState()
    val resumeAnalysisResult by viewModel.resumeAnalysisResult.collectAsState()
    val isResumeAnalyzing by viewModel.isResumeAnalyzing.collectAsState()

    val selectedInterviewRole by viewModel.selectedInterviewRole.collectAsState()
    val interviewQuestion by viewModel.interviewQuestion.collectAsState()
    val userInterviewAnswer by viewModel.userInterviewAnswer.collectAsState()
    val interviewFeedback by viewModel.interviewFeedback.collectAsState()
    val isInterviewEvaluating by viewModel.isInterviewEvaluating.collectAsState()
    val interviewSessions by viewModel.interviewSessions.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavScreens = listOf(
        Screen.Home,
        Screen.Counsellor,
        Screen.Roadmaps,
        Screen.Resume,
        Screen.Interview
    )

    Scaffold(
        bottomBar = {
            if (bottomNavScreens.any { it.route == currentRoute }) {
                NavigationBar {
                    bottomNavScreens.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ApexPrimary,
                                selectedTextColor = ApexPrimary
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onLaunch = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    studentProfile = studentProfile,
                    dailyTasks = dailyTasks,
                    onToggleTask = { id, done -> viewModel.toggleTaskCompletion(id, done) },
                    onNavigateToCounsellor = { navController.navigate(Screen.Counsellor.route) },
                    onNavigateToRoadmaps = { navController.navigate(Screen.Roadmaps.route) },
                    onNavigateToResume = { navController.navigate(Screen.Resume.route) },
                    onNavigateToInterview = { navController.navigate(Screen.Interview.route) },
                    onNavigateToPlaybook = { navController.navigate(Screen.Playbook.route) }
                )
            }

            composable(Screen.Counsellor.route) {
                CounsellorScreen(
                    chatMessages = chatMessages,
                    inputText = counsellorInput,
                    isLoading = isCounsellorLoading,
                    onInputChange = { viewModel.updateCounsellorInput(it) },
                    onSendMessage = { override -> viewModel.sendCounsellorPrompt(override) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Roadmaps.route) {
                RoadmapScreen(
                    selectedTrack = selectedTrack,
                    skillNodes = skillNodes,
                    onSelectTrack = { viewModel.setSelectedTrack(it) },
                    onToggleMastery = { id, done -> viewModel.toggleSkillMastery(id, done) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Resume.route) {
                ResumeScreen(
                    resumeText = resumeText,
                    analysisResult = resumeAnalysisResult,
                    isAnalyzing = isResumeAnalyzing,
                    onResumeTextChange = { viewModel.updateResumeText(it) },
                    onAnalyzeResume = { viewModel.analyzeResume() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Interview.route) {
                InterviewScreen(
                    selectedRole = selectedInterviewRole,
                    interviewQuestion = interviewQuestion,
                    userAnswerText = userInterviewAnswer,
                    feedbackText = interviewFeedback,
                    isEvaluating = isInterviewEvaluating,
                    pastSessions = interviewSessions,
                    onSelectRole = { viewModel.setSelectedInterviewRole(it) },
                    onAnswerTextChange = { viewModel.updateInterviewAnswer(it) },
                    onEvaluateAnswer = { viewModel.evaluateInterviewAnswer() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Playbook.route) {
                PlaybookScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
