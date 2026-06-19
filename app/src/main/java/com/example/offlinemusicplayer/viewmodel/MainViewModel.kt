package com.example.offlinemusicplayer.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.offlinemusicplayer.data.AppDatabase
import com.example.offlinemusicplayer.data.Profile
import com.example.offlinemusicplayer.data.Song
import com.example.offlinemusicplayer.utils.MediaScanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job

enum class SortOption { ALPHA_ASC, ALPHA_DESC, DATE_ASC, DATE_DESC }

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val PREFS_GLOBAL = "GlobalAppPrefs"
    private val PREF_LAST_PROFILE = "LastSelectedProfileId"

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "music-database"
    ).fallbackToDestructiveMigration().build()

    private val dao = db.musicDao()

    val profiles = dao.getAllProfiles()
    
    private val _currentProfileId = MutableStateFlow<Long?>(null)
    val currentProfileId: StateFlow<Long?> = _currentProfileId.asStateFlow()

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.ALPHA_ASC)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private var currentQuery = ""
    private var dbJob: Job? = null

    init {
        val prefs = application.getSharedPreferences(PREFS_GLOBAL, Context.MODE_PRIVATE)
        val lastProfile = prefs.getLong(PREF_LAST_PROFILE, -1L)
        if (lastProfile != -1L) {
            _currentProfileId.value = lastProfile
            loadSongs()
        }
    }

    fun selectProfile(profileId: Long) {
        _currentProfileId.value = profileId
        getApplication<Application>().getSharedPreferences(PREFS_GLOBAL, Context.MODE_PRIVATE)
            .edit().putLong(PREF_LAST_PROFILE, profileId).apply()
        loadSongs()
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
        loadSongs()
    }

    fun searchSongs(query: String) {
        currentQuery = query
        loadSongs()
    }

    private fun loadSongs() {
        val pid = _currentProfileId.value ?: return
        dbJob?.cancel()
        dbJob = viewModelScope.launch(Dispatchers.IO) {
            val dbFlow = if (currentQuery.isBlank()) {
                dao.getSongsForProfile(pid)
            } else {
                dao.searchSongs(pid, currentQuery)
            }

            dbFlow.collect { rawList ->
                val sorted = when (_sortOption.value) {
                    SortOption.ALPHA_ASC -> rawList.sortedBy { it.title.lowercase() }
                    SortOption.ALPHA_DESC -> rawList.sortedByDescending { it.title.lowercase() }
                    SortOption.DATE_ASC -> rawList.sortedBy { it.dateAdded }
                    SortOption.DATE_DESC -> rawList.sortedByDescending { it.dateAdded }
                }
                _songs.value = sorted
            }
        }
    }

    fun createProfileAndSelect(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = dao.insertProfile(Profile(name = name, rootFolderUri = null))
            selectProfile(id)
        }
    }

    fun deleteProfile(profileId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteProfile(profileId)
            if (_currentProfileId.value == profileId) {
                _currentProfileId.value = null
                getApplication<Application>().getSharedPreferences(PREFS_GLOBAL, Context.MODE_PRIVATE)
                    .edit().remove(PREF_LAST_PROFILE).apply()
                _songs.value = emptyList()
            }
        }
    }

    fun setRootFolderForCurrentProfile(uri: Uri) {
        val pid = _currentProfileId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateProfileRootUri(pid, uri.toString())
            scanFolder(pid, uri)
        }
    }

    private fun scanFolder(profileId: Long, rootUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _isScanning.value = true
            dao.clearSongsForProfile(profileId)
            
            val scannedSongs = MediaScanner.scanFolderTree(getApplication(), profileId, rootUri)
            dao.insertSongs(scannedSongs)
            
            _isScanning.value = false
        }
    }
}
