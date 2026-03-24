package com.seenu.dev.android.vibeplayer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.seenu.dev.android.vibeplayer.data.model.MusicTrackEntity
import com.seenu.dev.android.vibeplayer.data.model.PlaylistEntity
import com.seenu.dev.android.vibeplayer.data.model.PlaylistTrackCrossRef

@Database(
    entities = [MusicTrackEntity::class, PlaylistEntity::class, PlaylistTrackCrossRef::class],
    version = 2,
)
abstract class VibePlayerDatabase constructor() : RoomDatabase() {

    abstract val trackDao: TrackDao

    abstract val playlistDao: PlaylistDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Drop and recreate music_track_table with musicId as primary key
                db.execSQL("CREATE TABLE music_track_table_new (musicId INTEGER PRIMARY KEY NOT NULL, name TEXT NOT NULL, path TEXT NOT NULL, artist TEXT, albumId INTEGER NOT NULL, album TEXT, size INTEGER NOT NULL, duration INTEGER NOT NULL, isFavorite INTEGER NOT NULL)")
                db.execSQL("INSERT INTO music_track_table_new (musicId, name, path, artist, albumId, album, size, duration, isFavorite) SELECT musicId, name, path, artist, albumId, album, size, duration, isFavorite FROM music_track_table")
                db.execSQL("DROP TABLE music_track_table")
                db.execSQL("ALTER TABLE music_track_table_new RENAME TO music_track_table")

                // Create indices for music_track_table
                db.execSQL("CREATE INDEX index_music_track_table_name ON music_track_table(name)")
                db.execSQL("CREATE INDEX index_music_track_table_path ON music_track_table(path)")
                db.execSQL("CREATE INDEX index_music_track_table_artist ON music_track_table(artist)")

                // Drop and recreate playlist_track_cross_ref with musicId instead of trackId
                db.execSQL("CREATE TABLE playlist_track_cross_ref_new (playlistId INTEGER NOT NULL, musicId INTEGER NOT NULL, PRIMARY KEY(playlistId, musicId), FOREIGN KEY(playlistId) REFERENCES playlists(playlistId) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(musicId) REFERENCES music_track_table(musicId) ON UPDATE NO ACTION ON DELETE CASCADE)")
                // Since trackId was the same as musicId in the old version (during first scan), we can migrate data directly
                db.execSQL("INSERT INTO playlist_track_cross_ref_new (playlistId, musicId) SELECT playlistId, trackId FROM playlist_track_cross_ref")
                db.execSQL("DROP TABLE playlist_track_cross_ref")
                db.execSQL("ALTER TABLE playlist_track_cross_ref_new RENAME TO playlist_track_cross_ref")
            }
        }
    }
}
