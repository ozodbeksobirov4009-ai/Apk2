package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "cached_dialogs")
data class CachedDialogEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: String,
    val last: String,
    val date: Long,
    val out: Boolean,
    val read: Boolean,
    val pinned: Boolean,
    val archived: Boolean,
    val thumb: Int,
    val top: Int,
    val unread: Int,
    val muted: Boolean,
    val readOnly: Boolean,
    val username: String,
)

@Entity(tableName = "cached_messages", primaryKeys = ["chatId", "id"])
data class CachedMessageEntity(
    val chatId: String,
    val id: Int,
    val grp: String,
    val out: Boolean,
    val read: Boolean,
    val who: String,
    val uid: String,
    val date: Long,
    val text: String,
    val media: String,
    val file: String,
    val info: String,
    val title: String,
    val artist: String,
    val dur: Int,
    val reply: Int,
    val edited: Boolean,
    val deleted: Boolean,
    val via: String,
    val views: Int?,
    val comments: Int?,
)

@Dao
interface UchqunCacheDao {
    @Query("SELECT * FROM cached_dialogs ORDER BY pinned DESC, date DESC")
    suspend fun getDialogs(): List<CachedDialogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDialogs(items: List<CachedDialogEntity>)

    @Query("DELETE FROM cached_dialogs")
    suspend fun clearDialogs()

    @Query("SELECT * FROM cached_messages WHERE chatId = :chatId ORDER BY date ASC, id ASC")
    suspend fun getMessages(chatId: String): List<CachedMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(items: List<CachedMessageEntity>)

    @Query("DELETE FROM cached_messages WHERE chatId = :chatId")
    suspend fun clearChatMessages(chatId: String)

    @Query("DELETE FROM cached_messages")
    suspend fun clearAllMessages()
}

@Database(entities = [CachedDialogEntity::class, CachedMessageEntity::class], version = 1, exportSchema = false)
abstract class UchqunDatabase : RoomDatabase() {
    abstract fun cacheDao(): UchqunCacheDao

    companion object {
        @Volatile private var instance: UchqunDatabase? = null

        fun get(context: Context): UchqunDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    UchqunDatabase::class.java,
                    "uchqun_cache.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}

fun DialogItem.toEntity() = CachedDialogEntity(
    id = id, name = name, kind = kind, last = last, date = date, out = out,
    read = read, pinned = pinned, archived = archived, thumb = thumb, top = top,
    unread = unread, muted = muted, readOnly = readOnly, username = username
)

fun CachedDialogEntity.toModel() = DialogItem(
    id = id, name = name, kind = kind, last = last, date = date, out = out,
    read = read, pinned = pinned, archived = archived, thumb = thumb, top = top,
    unread = unread, muted = muted, readOnly = readOnly, username = username
)

fun ChatMessage.toEntity(chatId: String) = CachedMessageEntity(
    chatId = chatId, id = id, grp = grp, out = out, read = read, who = who, uid = uid,
    date = date, text = text, media = media, file = file, info = info, title = title,
    artist = artist, dur = dur, reply = reply, edited = edited, deleted = deleted,
    via = via, views = views, comments = comments
)

fun CachedMessageEntity.toModel() = ChatMessage(
    id = id, grp = grp, out = out, read = read, who = who, uid = uid, date = date,
    text = text, media = media, file = file, info = info, title = title, artist = artist,
    dur = dur, reply = reply, edited = edited, deleted = deleted, via = via,
    views = views, comments = comments
)
