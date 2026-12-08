package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val categoryTag: String,
    val updatedAtMillis: Long,
)

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("conversationId")],
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val conversationId: Long,
    val isFromUser: Boolean,
    val text: String,
    val attachmentName: String? = null,
    val attachmentUri: String? = null,
    val attachmentIsImage: Boolean = false,
    val schemeName: String? = null,
    val followUpsEncoded: String = "",
    val isPlaceholderResponse: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_schemes")
data class SavedSchemeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val summary: String,
    val category: String,
    val portalUrl: String,
    val savedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "user_documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val docType: String,
    val status: String,
    val uriString: String? = null,
    val updatedDateLabel: String,
)

@Entity(tableName = "scheme_applications")
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val schemeName: String,
    val portalName: String,
    val referenceId: String,
    val statusName: String,
    val nextStep: String,
    val deadlineLabel: String,
)

@Dao
interface ChatDao {
    @Query("SELECT * FROM conversations ORDER BY updatedAtMillis DESC")
    fun observeConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT COUNT(*) FROM conversations")
    suspend fun getConversationCount(): Int

    @Query("SELECT * FROM conversations WHERE id = :conversationId LIMIT 1")
    fun observeConversation(conversationId: Long): Flow<ConversationEntity?>

    @Insert
    suspend fun insertConversation(conversation: ConversationEntity): Long

    @Query("UPDATE conversations SET title = :title, updatedAtMillis = :updatedAt WHERE id = :conversationId")
    suspend fun updateConversationMeta(conversationId: Long, title: String, updatedAt: Long)

    @Query("UPDATE conversations SET title = :title WHERE id = :conversationId")
    suspend fun renameConversation(conversationId: Long, title: String)

    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversation(conversationId: Long)

    @Query("DELETE FROM conversations")
    suspend fun deleteAllConversations()

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestampMillis ASC, id ASC")
    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestampMillis ASC, id ASC")
    suspend fun getMessagesOnce(conversationId: Long): List<MessageEntity>

    @Insert
    suspend fun insertMessage(message: MessageEntity): Long

    @Query("SELECT * FROM saved_schemes ORDER BY savedAtMillis DESC")
    fun observeSavedSchemes(): Flow<List<SavedSchemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedScheme(scheme: SavedSchemeEntity): Long

    @Query("DELETE FROM saved_schemes WHERE name = :schemeName")
    suspend fun deleteSavedSchemeByName(schemeName: String)

    @Query("DELETE FROM saved_schemes WHERE id = :schemeId")
    suspend fun deleteSavedSchemeById(schemeId: Long)

    @Query("SELECT * FROM user_documents ORDER BY id DESC")
    fun observeDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT COUNT(*) FROM user_documents")
    suspend fun getDocumentCount(): Int

    @Insert
    suspend fun insertDocument(doc: DocumentEntity): Long

    @Query("DELETE FROM user_documents WHERE id = :docId")
    suspend fun deleteDocument(docId: Long)

    @Query("SELECT * FROM scheme_applications ORDER BY id DESC")
    fun observeApplications(): Flow<List<ApplicationEntity>>

    @Query("SELECT COUNT(*) FROM scheme_applications")
    suspend fun getApplicationCount(): Int

    @Insert
    suspend fun insertApplication(app: ApplicationEntity): Long

    @Query("UPDATE scheme_applications SET statusName = :statusName, nextStep = :nextStep WHERE id = :appId")
    suspend fun updateApplicationStatus(appId: Long, statusName: String, nextStep: String)

    @Query("DELETE FROM scheme_applications WHERE id = :appId")
    suspend fun deleteApplication(appId: Long)
}

@Database(
    entities = [
        ConversationEntity::class,
        MessageEntity::class,
        SavedSchemeEntity::class,
        DocumentEntity::class,
        ApplicationEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class GSaathiDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: GSaathiDatabase? = null

        fun getInstance(context: Context): GSaathiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GSaathiDatabase::class.java,
                    "gsaathi_local.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
