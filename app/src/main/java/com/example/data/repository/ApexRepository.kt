package com.example.data.repository

import com.example.data.local.ApexDao
import com.example.data.model.*
import com.example.data.remote.GeminiApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ApexRepository(private val dao: ApexDao) {

    val studentProfile: Flow<StudentProfile?> = dao.getStudentProfile()
    val dailyTasks: Flow<List<TaskEntity>> = dao.getAllDailyTasks()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.getAllChatMessages()
    val interviewSessions: Flow<List<InterviewSessionEntity>> = dao.getAllInterviewSessions()

    fun getSkillNodes(trackName: String): Flow<List<SkillNodeEntity>> = dao.getSkillNodesByTrack(trackName)

    suspend fun initializeDefaultData() {
        // Initialize Profile if null
        val currentProfile = studentProfile.first()
        if (currentProfile == null) {
            dao.insertStudentProfile(StudentProfile())
        }

        // Initialize Daily 30-Day Breakthrough Tasks
        val existingTasks = dailyTasks.first()
        if (existingTasks.isEmpty()) {
            dao.insertTasks(getInitialBreakthroughTasks())
        }

        // Initialize Skill Roadmaps
        val existingSkills = dao.getSkillNodesByTrack("Software Engineering").first()
        if (existingSkills.isEmpty()) {
            dao.insertSkillNodes(getInitialSkillRoadmaps())
        }

        // Initialize Counsellor Welcome Chat
        val existingChat = chatMessages.first()
        if (existingChat.isEmpty()) {
            dao.insertChatMessage(
                ChatMessageEntity(
                    sender = "AI_COUNSELLOR",
                    message = "Welcome to Apex Launchpad! 🚀 I am your AI Career Counsellor tuned for Tier 1 tech & product industries (FAANG, top Unicorns, MNCs).\n\nAs a Tier 2/3/4 student, your superpower is grit and real proof-of-work. Ask me anything about resume metric rewrites, off-campus shortlists, system design concepts, or cold messaging engineering managers!"
                )
            )
        }
    }

    suspend fun toggleTaskCompletion(taskId: Int, isCompleted: Boolean) {
        dao.updateTaskCompletion(taskId, isCompleted)
        // Also award points to profile
        val profile = dao.getStudentProfile().first() ?: StudentProfile()
        val newPoints = if (isCompleted) profile.totalPoints + 25 else (profile.totalPoints - 25).coerceAtLeast(0)
        dao.insertStudentProfile(profile.copy(totalPoints = newPoints))
    }

    suspend fun toggleSkillMastery(nodeId: Int, isMastered: Boolean) {
        dao.updateSkillMastery(nodeId, isMastered)
    }

    suspend fun sendCounsellorMessage(userMessageText: String): String {
        // Save user message
        val userMsg = ChatMessageEntity(sender = "USER", message = userMessageText)
        dao.insertChatMessage(userMsg)

        // Query Gemini API
        val systemPrompt = "You are Apex Launchpad AI Career Counsellor for Tier 2, 3, and 4 college students aiming for Tier 1 tech & MNC roles. Be extremely encouraging, structured, pragmatic, and actionable. Focus on proof-of-work, system design, LeetCode patterns, open source contributions, and off-campus outreach strategy."
        val reply = GeminiApiClient.queryGemini(userMessageText, systemPrompt)

        // Save AI reply
        val aiMsg = ChatMessageEntity(sender = "AI_COUNSELLOR", message = reply)
        dao.insertChatMessage(aiMsg)

        return reply
    }

    suspend fun analyzeResumeText(resumeContent: String): String {
        val prompt = "Analyze this resume excerpt for a Tier 1 Tech / High-Growth Industry role. " +
                "Evaluate and provide:\n" +
                "1) Impact Score (0 to 100)\n" +
                "2) Top 3 Weaknesses (e.g. lack of metrics, passive verbs, generic tech list)\n" +
                "3) Bullet Point Rewrites (3 stronger, quantified versions of their experience/projects)\n" +
                "4) Key Missing Tier-1 Skills\n\n" +
                "Resume Content:\n$resumeContent"

        val systemPrompt = "You are a Principal Tech Recruiter and Hiring Manager at a Tier 1 tech firm. Provide strict, constructive, bulleted feedback."
        return GeminiApiClient.queryGemini(prompt, systemPrompt)
    }

    suspend fun conductMockInterview(roleTitle: String, userResponse: String, questionContext: String): String {
        val prompt = "Mock Interviewer Evaluation:\n" +
                "Role Target: $roleTitle\n" +
                "Question asked: $questionContext\n" +
                "Candidate Response: $userResponse\n\n" +
                "Please provide:\n" +
                "1) Rating score out of 100\n" +
                "2) What candidate did well\n" +
                "3) Missing Tier-1 technical/behavioral keywords or edge cases\n" +
                "4) Ideal Tier-1 Candidate Answer Model"

        val systemPrompt = "You are a Senior Bar Raiser Interviewer at a Tier 1 tech company."
        val feedback = GeminiApiClient.queryGemini(prompt, systemPrompt)

        // Store session
        dao.insertInterviewSession(
            InterviewSessionEntity(
                roleTitle = roleTitle,
                questionText = questionContext,
                userResponseText = userResponse,
                aiFeedbackText = feedback,
                score = 85
            )
        )

        return feedback
    }

    private fun getInitialBreakthroughTasks(): List<TaskEntity> {
        return listOf(
            TaskEntity(
                dayNumber = 1,
                title = "Quantify 1 College Project",
                category = "Resume Metric",
                description = "Convert passive project lines like 'Built a shopping website' into active impact statements like 'Engineered a full-stack e-commerce API handling 500+ concurrent requests with Redis caching, reducing query latency by 45%'.",
                actionGuide = "Use formula: [Action Verb] + [Feature/System Built] + [Metric/Scale achieved] + [Key Technology]."
            ),
            TaskEntity(
                dayNumber = 2,
                title = "Master Two-Pointers & Sliding Window",
                category = "DSA",
                description = "Solve 2 Medium problems using Sliding Window pattern (e.g., Longest Substring Without Repeating Characters).",
                actionGuide = "Tier 1 interviewers test your pattern recognition speed. Avoid brute force before mentioning hash maps or pointer bounds."
            ),
            TaskEntity(
                dayNumber = 3,
                title = "Design Rate Limiter System",
                category = "System Design",
                description = "Learn Token Bucket and Leaky Bucket algorithms. Sketch an architectural flow using API Gateway, Redis, and Worker instances.",
                actionGuide = "System design separates Tier 1 engineers from standard coders. Practice drawing components and discussing trade-offs."
            ),
            TaskEntity(
                dayNumber = 4,
                title = "Craft 30-Sec Elevator Pitch",
                category = "Elevator Pitch",
                description = "Record or write a concise introduction highlighting your core tech stack, top project metric, and why you target Tier 1 teams.",
                actionGuide = "Tier 1 recruiters love candidates who communicate concisely without fluff."
            ),
            TaskEntity(
                dayNumber = 5,
                title = "Targeted Cold Messaging",
                category = "Cold Outreach",
                description = "Identify 3 Engineering Managers or Tech Leads at your dream companies on LinkedIn and send personalized impact messages.",
                actionGuide = "Do NOT ask for a referral immediately. Share a relevant project demo link and ask for 3-minute feedback."
            )
        )
    }

    private fun getInitialSkillRoadmaps(): List<SkillNodeEntity> {
        return listOf(
            // Software Engineering
            SkillNodeEntity(
                trackName = "Software Engineering",
                skillName = "Production Microservices & REST/gRPC",
                tierGapTag = "Tier 1 Standard",
                description = "Tier 1 companies expect clean layered architecture, API versioning, swagger docs, and gRPC inter-service communication.",
                projectIdea = "Build a distributed order processing service using Go/Java Spring Boot with gRPC and Docker."
            ),
            SkillNodeEntity(
                trackName = "Software Engineering",
                skillName = "Distributed Caching & DB Indexing",
                tierGapTag = "High Impact",
                description = "Understanding B-Trees, composite indexes, query execution plans, Redis eviction policies, and cache invalidation.",
                projectIdea = "Implement a cache-aside pattern benchmark comparing PostgreSQL raw queries vs Redis cached responses."
            ),
            SkillNodeEntity(
                trackName = "Software Engineering",
                skillName = "Asynchronous Queueing (Kafka / RabbitMQ)",
                tierGapTag = "Must Have",
                description = "Handling traffic bursts asynchronously with dead letter queues, idempotent consumers, and message retries.",
                projectIdea = "Build a real-time notification engine processing 10k mock push events via Apache Kafka."
            ),

            // AI/ML Engineer Track
            SkillNodeEntity(
                trackName = "AI/ML Engineer",
                skillName = "LLM Orchestration & RAG Pipelines",
                tierGapTag = "Tier 1 Standard",
                description = "Vector databases (ChromaDB/Pinecone), embedding generation, chunking strategies, and hybrid semantic search.",
                projectIdea = "Build an enterprise document QA assistant with HyDE retrieval and RAG evaluation metrics."
            ),
            SkillNodeEntity(
                trackName = "AI/ML Engineer",
                skillName = "Model Fine-Tuning & Quantization",
                tierGapTag = "High Impact",
                description = "LoRA, QLoRA, GGUF/vLLM inference optimization, and latency-throughput benchmarking.",
                projectIdea = "Fine-tune a lightweight 3B model on domain-specific dataset and serve via vLLM with low-latency API."
            ),

            // Product Management Track
            SkillNodeEntity(
                trackName = "Product Management",
                skillName = "Product Teardowns & PRD Drafting",
                tierGapTag = "Tier 1 Standard",
                description = "Writing structured PRDs with user personas, success metrics (DAU, Churn, NPS), wireframes, and edge case mappings.",
                projectIdea = "Publish a public product teardown and redesign strategy for a popular app like Spotify or Notion."
            ),

            // Data Engineering
            SkillNodeEntity(
                trackName = "Data Engineering",
                skillName = "ETL Pipelines with Apache Spark & Airflow",
                tierGapTag = "Must Have",
                description = "Batch vs Streaming data pipelines, data lakehouse architectures (Parquet/Delta Lake), and workflow scheduling.",
                projectIdea = "Build an automated Airflow DAG digesting streaming financial data into Snowflake/BigQuery tables."
            )
        )
    }
}
