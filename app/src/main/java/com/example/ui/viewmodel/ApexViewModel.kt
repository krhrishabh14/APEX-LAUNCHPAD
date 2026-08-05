package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ApexDatabase
import com.example.data.model.*
import com.example.data.repository.ApexRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ApexViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ApexRepository

    val studentProfile: StateFlow<StudentProfile?>
    val dailyTasks: StateFlow<List<TaskEntity>>
    val chatMessages: StateFlow<List<ChatMessageEntity>>
    val interviewSessions: StateFlow<List<InterviewSessionEntity>>

    private val _selectedTrack = MutableStateFlow("Software Engineering")
    val selectedTrack: StateFlow<String> = _selectedTrack.asStateFlow()

    private val _skillNodes = MutableStateFlow<List<SkillNodeEntity>>(emptyList())
    val skillNodes: StateFlow<List<SkillNodeEntity>> = _skillNodes.asStateFlow()

    // Counsellor UI state
    private val _counsellorInput = MutableStateFlow("")
    val counsellorInput: StateFlow<String> = _counsellorInput.asStateFlow()

    private val _isCounsellorLoading = MutableStateFlow(false)
    val isCounsellorLoading: StateFlow<Boolean> = _isCounsellorLoading.asStateFlow()

    // Resume Analyzer State
    private val _resumeText = MutableStateFlow("")
    val resumeText: StateFlow<String> = _resumeText.asStateFlow()

    private val _resumeAnalysisResult = MutableStateFlow("")
    val resumeAnalysisResult: StateFlow<String> = _resumeAnalysisResult.asStateFlow()

    private val _isResumeAnalyzing = MutableStateFlow(false)
    val isResumeAnalyzing: StateFlow<Boolean> = _isResumeAnalyzing.asStateFlow()

    // Mock Interview State
    private val _selectedInterviewRole = MutableStateFlow("Backend Software Engineer")
    val selectedInterviewRole: StateFlow<String> = _selectedInterviewRole.asStateFlow()

    private val _interviewQuestion = MutableStateFlow("Design a distributed Rate Limiter for an API gateway handling 1,000,000 requests per minute. How would you handle race conditions across multiple nodes?")
    val interviewQuestion: StateFlow<String> = _interviewQuestion.asStateFlow()

    private val _userInterviewAnswer = MutableStateFlow("")
    val userInterviewAnswer: StateFlow<String> = _userInterviewAnswer.asStateFlow()

    private val _interviewFeedback = MutableStateFlow("")
    val interviewFeedback: StateFlow<String> = _interviewFeedback.asStateFlow()

    private val _isInterviewEvaluating = MutableStateFlow(false)
    val isInterviewEvaluating: StateFlow<Boolean> = _isInterviewEvaluating.asStateFlow()

    init {
        val dao = ApexDatabase.getInstance(application).apexDao()
        repository = ApexRepository(dao)

        viewModelScope.launch {
            repository.initializeDefaultData()
        }

        studentProfile = repository.studentProfile.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), StudentProfile()
        )

        dailyTasks = repository.dailyTasks.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        chatMessages = repository.chatMessages.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        interviewSessions = repository.interviewSessions.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        // Observe skill track changes
        viewModelScope.launch {
            _selectedTrack.collect { track ->
                repository.getSkillNodes(track).collect { nodes ->
                    _skillNodes.value = nodes
                }
            }
        }
    }

    fun setSelectedTrack(track: String) {
        _selectedTrack.value = track
    }

    fun toggleTaskCompletion(taskId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(taskId, isCompleted)
        }
    }

    fun toggleSkillMastery(nodeId: Int, isMastered: Boolean) {
        viewModelScope.launch {
            repository.toggleSkillMastery(nodeId, isMastered)
        }
    }

    fun updateCounsellorInput(text: String) {
        _counsellorInput.value = text
    }

    fun sendCounsellorPrompt(overridePrompt: String? = null) {
        val messageToSend = overridePrompt ?: _counsellorInput.value
        if (messageToSend.isBlank()) return

        _counsellorInput.value = ""
        _isCounsellorLoading.value = true

        viewModelScope.launch {
            repository.sendCounsellorMessage(messageToSend)
            _isCounsellorLoading.value = false
        }
    }

    fun updateResumeText(text: String) {
        _resumeText.value = text
    }

    fun analyzeResume() {
        val text = _resumeText.value
        if (text.isBlank()) return

        _isResumeAnalyzing.value = true
        _resumeAnalysisResult.value = ""

        viewModelScope.launch {
            val result = repository.analyzeResumeText(text)
            _resumeAnalysisResult.value = result
            _isResumeAnalyzing.value = false
        }
    }

    fun setSelectedInterviewRole(role: String) {
        _selectedInterviewRole.value = role
        _interviewQuestion.value = when (role) {
            "Backend Software Engineer" -> "Design a distributed Rate Limiter for an API gateway handling 1,000,000 requests per minute. How do you avoid race conditions with Redis?"
            "AI/ML Engineer" -> "Explain how RAG chunking strategy and embedding distance metric affect retrieval precision in enterprise search systems."
            "Product Manager" -> "How would you measure success for a new 'Instant Mentorship' feature on LinkedIn? Walk me through North Star metric and trade-off metrics."
            "Data Engineer" -> "How do you handle late-arriving data in streaming Apache Spark/Flink pipelines with watermarking?"
            else -> "Walk me through your most impactful technical project. What was the hardest bug or architectural tradeoff you encountered?"
        }
        _userInterviewAnswer.value = ""
        _interviewFeedback.value = ""
    }

    fun updateInterviewAnswer(text: String) {
        _userInterviewAnswer.value = text
    }

    fun evaluateInterviewAnswer() {
        val answer = _userInterviewAnswer.value
        if (answer.isBlank()) return

        _isInterviewEvaluating.value = true
        _interviewFeedback.value = ""

        viewModelScope.launch {
            val feedback = repository.conductMockInterview(
                roleTitle = _selectedInterviewRole.value,
                userResponse = answer,
                questionContext = _interviewQuestion.value
            )
            _interviewFeedback.value = feedback
            _isInterviewEvaluating.value = false
        }
    }
}
