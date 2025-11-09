package com.example.zoroastervers.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context

import com.example.zoroastervers.data.local.LocalBook
import com.example.zoroastervers.data.local.dao.LocalBookDao

import com.example.zoroastervers.data.model.ReadingSession
import com.example.zoroastervers.data.model.ReadingGoal
import com.example.zoroastervers.data.local.entity.Chapter
import com.example.zoroastervers.data.local.entity.ReadingProgress
import com.example.zoroastervers.data.local.entity.User
import com.example.zoroastervers.data.dao.ChapterDao
import com.example.zoroastervers.data.dao.ReadingProgressDao
import com.example.zoroastervers.data.dao.UserDao
import com.example.zoroastervers.data.dao.AudiobookDao
import com.example.zoroastervers.data.dao.CharacterDao
import com.example.zoroastervers.data.local.entity.Audiobook
import com.example.zoroastervers.data.local.entity.Character
import com.example.zoroastervers.data.local.Converters
import com.example.zoroastervers.data.model.ListeningProgress
import com.example.zoroastervers.data.model.Bookmark
import com.example.zoroastervers.data.dao.BookmarkDao
import com.example.zoroastervers.data.dao.HighlightDao
import com.example.zoroastervers.data.local.entity.Highlight

@Database(
    entities = [
        Chapter::class,
        ReadingProgress::class,
        User::class,
        ReadingSession::class,
        ReadingGoal::class,
        Character::class,
        ListeningProgress::class,
        Audiobook::class,
        Bookmark::class,
        Highlight::class,
        LocalBook::class
    ],
    version = 7,  // Incremented version
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ZoroasterversDatabase : RoomDatabase() {
    abstract fun chapterDao(): ChapterDao
    abstract fun readingProgressDao(): ReadingProgressDao
    abstract fun userDao(): UserDao
    abstract fun readingSessionDao(): com.example.zoroastervers.data.dao.ReadingSessionDao
    abstract fun characterDao(): CharacterDao
    abstract fun audiobookDao(): AudiobookDao
    abstract fun listeningProgressDao(): com.example.zoroastervers.data.dao.ListeningProgressDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun highlightDao(): HighlightDao
    abstract fun localBookDao(): LocalBookDao
    
    companion object {
        @Volatile
        private var INSTANCE: ZoroasterversDatabase? = null
        
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reading_progress` ("
                            + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                            + "`userId` TEXT NOT NULL, "
                            + "`chapterId` INTEGER NOT NULL, "
                            + "`currentPosition` INTEGER NOT NULL, "
                            + "`totalLength` INTEGER NOT NULL, "
                            + "`lastReadTime` INTEGER NOT NULL, "
                            + "`completed` INTEGER NOT NULL DEFAULT 0)"
                )
            }
        }
        
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // No changes needed
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""CREATE TABLE IF NOT EXISTS `audiobooks` (
                            `id` TEXT NOT NULL PRIMARY KEY,
                            `title` TEXT NOT NULL,
                            `author` TEXT NOT NULL,
                            `narrator` TEXT,
                            `description` TEXT,
                            `coverImageUrl` TEXT,
                            `audioFileUrl` TEXT NOT NULL,
                            `totalDurationMillis` INTEGER NOT NULL,
                            `chapters` TEXT NOT NULL,
                            `characterSlugs` TEXT NOT NULL)""")
                database.execSQL("ALTER TABLE `characters` ADD COLUMN `userNotes` TEXT")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""CREATE TABLE IF NOT EXISTS `listening_progress` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `userId` TEXT NOT NULL,
                    `episodeId` TEXT NOT NULL,
                    `currentPositionMillis` INTEGER NOT NULL,
                    `totalDurationMillis` INTEGER NOT NULL,
                    `lastListenedAt` INTEGER NOT NULL)""")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""CREATE TABLE IF NOT EXISTS `bookmarks` (\r\n                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,\r\n                    `userId` TEXT NOT NULL,\r\n                    `episodeId` TEXT NOT NULL,\r\n                    `positionMillis` INTEGER NOT NULL,\r\n                    `title` TEXT NOT NULL,\r\n                    `timestamp` INTEGER NOT NULL)""")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""CREATE TABLE IF NOT EXISTS `local_books` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `title` TEXT NOT NULL,
                    `author` TEXT NOT NULL,
                    `filePath` TEXT NOT NULL,
                    `coverImagePath` TEXT,
                    `lastReadPosition` INTEGER NOT NULL,
                    `lastReadDate` INTEGER NOT NULL,
                    `isAudiobook` INTEGER NOT NULL,
                    `totalDuration` INTEGER NOT NULL,
                    `currentProgress` REAL NOT NULL,
                    `category` TEXT NOT NULL,
                    `addedDate` INTEGER NOT NULL)""")
            }
        }
        
        fun getDatabase(context: Context): ZoroasterversDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ZoroasterversDatabase::class.java,
                    "zoroastervers_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}