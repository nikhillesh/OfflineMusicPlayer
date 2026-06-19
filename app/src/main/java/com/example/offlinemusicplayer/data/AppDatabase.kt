package com.example.offlinemusicplayer.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// -- Entities --

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val rootFolderUri: String? // The Document Tree URI chosen by the user
)

@Entity(
    tableName = "songs",
    foreignKeys = [
        ForeignKey(entity = Profile::class, parentColumns = ["id"], childColumns = ["profileId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("profileId")]
)
data class Song(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val uri: String,
    val title: String,
    val artist: String?,
    val album: String?,
    val duration: Long,
    val coverArtPath: String? = null,
    val dateAdded: Long = 0L
)

@Entity(
    tableName = "playlists",
    foreignKeys = [
        ForeignKey(entity = Profile::class, parentColumns = ["id"], childColumns = ["profileId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("profileId")]
)
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val name: String
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    foreignKeys = [
        ForeignKey(entity = Playlist::class, parentColumns = ["id"], childColumns = ["playlistId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Song::class, parentColumns = ["id"], childColumns = ["songId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("songId")]
)
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: Long
)

// -- DAOs --

@Dao
interface MusicDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertProfile(profile: Profile): Long

    @Query("SELECT * FROM profiles")
    fun getAllProfiles(): Flow<List<Profile>>
    
    @Query("SELECT * FROM profiles WHERE id = :id")
    fun getProfileSync(id: Long): Profile?

    @Query("UPDATE profiles SET rootFolderUri = :uri WHERE id = :profileId")
    fun updateProfileRootUri(profileId: Long, uri: String)

    @Query("DELETE FROM profiles WHERE id = :profileId")
    fun deleteProfile(profileId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSongs(songs: List<Song>)

    @Query("DELETE FROM songs WHERE profileId = :profileId")
    fun clearSongsForProfile(profileId: Long)

    @Query("SELECT * FROM songs WHERE profileId = :profileId ORDER BY title ASC")
    fun getSongsForProfile(profileId: Long): Flow<List<Song>>

    @Query("SELECT * FROM songs WHERE profileId = :profileId AND (title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%' OR album LIKE '%' || :query || '%') ORDER BY title ASC")
    fun searchSongs(profileId: Long, query: String): Flow<List<Song>>
}

// -- Database --

@Database(entities = [Profile::class, Song::class, Playlist::class, PlaylistSongCrossRef::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao
}
