package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Entities ---

@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "history_items")
data class HistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quick_notes")
data class QuickNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- DAOs ---

@Dao
interface AllAppsDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<Bookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: Bookmark)

    @Delete
    suspend fun deleteBookmark(bookmark: Bookmark)

    @Query("DELETE FROM bookmarks WHERE url = :url")
    suspend fun deleteBookmarkByUrl(url: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE url = :url LIMIT 1)")
    suspend fun isBookmarked(url: String): Boolean

    // History
    @Query("SELECT * FROM history_items ORDER BY timestamp DESC LIMIT 200")
    fun getAllHistory(): Flow<List<HistoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: HistoryItem)

    @Query("DELETE FROM history_items WHERE id = :id")
    suspend fun deleteHistoryItem(id: Long)

    @Query("DELETE FROM history_items")
    suspend fun clearHistory()

    // Notes
    @Query("SELECT * FROM quick_notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<QuickNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: QuickNote)

    @Delete
    suspend fun deleteNote(note: QuickNote)
}

// --- Database ---

@Database(entities = [Bookmark::class, HistoryItem::class, QuickNote::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AllAppsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "allapps_hub_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- Repository ---

class AllAppsRepository(private val dao: AllAppsDao) {
    val allBookmarks: Flow<List<Bookmark>> = dao.getAllBookmarks()
    val allHistory: Flow<List<HistoryItem>> = dao.getAllHistory()
    val allNotes: Flow<List<QuickNote>> = dao.getAllNotes()

    suspend fun insertBookmark(bookmark: Bookmark) = dao.insertBookmark(bookmark)
    suspend fun deleteBookmark(bookmark: Bookmark) = dao.deleteBookmark(bookmark)
    suspend fun deleteBookmarkByUrl(url: String) = dao.deleteBookmarkByUrl(url)
    suspend fun isBookmarked(url: String): Boolean = dao.isBookmarked(url)

    suspend fun insertHistory(item: HistoryItem) = dao.insertHistory(item)
    suspend fun deleteHistoryById(id: Long) = dao.deleteHistoryItem(id)
    suspend fun clearHistory() = dao.clearHistory()

    suspend fun insertNote(note: QuickNote) = dao.insertNote(note)
    suspend fun deleteNote(note: QuickNote) = dao.deleteNote(note)
}
