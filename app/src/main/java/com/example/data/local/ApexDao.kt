package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ApexDao {
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun getStudentProfile(): Flow<StudentProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentProfile(profile: StudentProfile)

    @Query("SELECT * FROM daily_tasks ORDER BY dayNumber ASC")
    fun getAllDailyTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Query("UPDATE daily_tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskCompletion(taskId: Int, isCompleted: Boolean)

    @Query("SELECT * FROM skill_nodes WHERE trackName = :track ORDER BY id ASC")
    fun getSkillNodesByTrack(track: String): Flow<List<SkillNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkillNodes(nodes: List<SkillNodeEntity>)

    @Query("UPDATE skill_nodes SET isMastered = :isMastered WHERE id = :nodeId")
    suspend fun updateSkillMastery(nodeId: Int, isMastered: Boolean)

    @Query("SELECT * FROM counsellor_chat ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM counsellor_chat")
    suspend fun clearChatHistory()

    @Query("SELECT * FROM interview_sessions ORDER BY timestamp DESC")
    fun getAllInterviewSessions(): Flow<List<InterviewSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInterviewSession(session: InterviewSessionEntity)
}
