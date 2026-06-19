package com.example.offlinemusicplayer.utils

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.example.offlinemusicplayer.data.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object MediaScanner {

    suspend fun scanFolderTree(context: Context, profileId: Long, rootUri: Uri): List<Song> = withContext(Dispatchers.IO) {
        val rootDoc = DocumentFile.fromTreeUri(context, rootUri)
        val songs = mutableListOf<Song>()
        if (rootDoc != null && rootDoc.isDirectory) {
            traverseDirectory(context, profileId, rootDoc, songs)
        }
        return@withContext songs
    }

    private fun traverseDirectory(context: Context, profileId: Long, docFile: DocumentFile, outSongs: MutableList<Song>) {
        val files = docFile.listFiles()
        for (file in files) {
            if (file.isDirectory) {
                traverseDirectory(context, profileId, file, outSongs)
            } else {
                val mimeType = file.type
                if (mimeType != null && mimeType.startsWith("audio/")) {
                    val song = extractMetadata(context, profileId, file)
                    if (song != null) {
                        outSongs.add(song)
                    }
                }
            }
        }
    }

    private fun extractMetadata(context: Context, profileId: Long, documentFile: DocumentFile): Song? {
        val uri = documentFile.uri
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            var title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            
            if (title.isNullOrBlank()) {
                title = documentFile.name ?: "Unknown Title"
                // Strip extension if present
                title = title.substringBeforeLast(".")
            }

            val duration = durationStr?.toLongOrNull() ?: 0L

            var coverArtPath: String? = null
            val pictureBytes = retriever.embeddedPicture
            if (pictureBytes != null) {
                val dir = File(context.filesDir, "artworks")
                if (!dir.exists()) dir.mkdirs()
                val safeName = uri.toString().hashCode().toString() + ".jpg"
                val file = File(dir, safeName)
                if (!file.exists()) {
                    FileOutputStream(file).use { it.write(pictureBytes) }
                }
                coverArtPath = file.absolutePath
            }

            Song(
                profileId = profileId,
                uri = uri.toString(),
                title = title,
                artist = artist ?: "Unknown Artist",
                album = album ?: "Unknown Album",
                duration = duration,
                coverArtPath = coverArtPath,
                dateAdded = documentFile.lastModified()
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {}
        }
    }
}
