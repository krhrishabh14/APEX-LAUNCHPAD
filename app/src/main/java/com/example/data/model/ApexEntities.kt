package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfile(
    @PrimaryKey val id: Int = 1,
    val studentName: String = "Apex Scholar",
    val collegeTier: String = "Tier 3 College",
    val targetRole: String = "Backend Engineer (MNC / Tier 1)",
    val dsaScore: Int = 45, // out of 100
    val systemDesignScore: Int = 30,
    val resumeScore: Int = 40,
    val interviewConfidenceScore: Int = 35,
    val streakDays: Int = 7,
    val totalPoints: Int = 320
)

@Entity(tableName = "daily_tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val title: String,
    val category: String, // "DSA", "System Design", "Resume Metric", "Elevator Pitch", "Cold Outreach"
    val description: String,
    val actionGuide: String,
    val impactPoints: Int = 20,
    val isCompleted: Boolean = false
)

@Entity(tableName = "skill_nodes")
data class SkillNodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trackName: String, // "Software Engineering", "AI/ML Engineer", "Product Management", "Data Engineering"
    val skillName: String,
    val tierGapTag: String, // "Tier 1 Standard", "High Impact", "Must Have"
    val description: String,
    val projectIdea: String,
    val isMastered: Boolean = false
)

@Entity(tableName = "counsellor_chat")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "USER" or "AI_COUNSELLOR"
    val message: String,
    val category: String = "General",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "interview_sessions")
data class InterviewSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roleTitle: String,
    val questionText: String,
    val userResponseText: String,
    val aiFeedbackText: String,
    val score: Int, // 0 to 100
    val timestamp: Long = System.currentTimeMillis()
)
