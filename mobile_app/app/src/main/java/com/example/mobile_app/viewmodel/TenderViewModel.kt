package com.example.mobile_app.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_app.data.AppNotification
import com.example.mobile_app.data.AuthException
import com.example.mobile_app.data.AuthSession
import com.example.mobile_app.data.CategorySlice
import com.example.mobile_app.data.MockTenders
import com.example.mobile_app.data.MonthPoint
import com.example.mobile_app.data.RegistryDatabase
import com.example.mobile_app.data.RegistryRepository
import com.example.mobile_app.data.Subscription
import com.example.mobile_app.data.Tender
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RegistryRefresh(val loading: Boolean = false, val error: String? = null)

class TenderViewModel(application: Application) : AndroidViewModel(application) {
    private val registry = RegistryRepository(RegistryDatabase.get(application).registryDao())
    val tenders: StateFlow<List<Tender>> =
        registry.tenders.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val recommendedIds = MockTenders.recommended.map { it.id }
    private var refreshJob: Job? = null
    private var favoritesJob: Job? = null
    private val _registryRefresh = MutableStateFlow(RegistryRefresh())
    val registryRefresh = _registryRefresh.asStateFlow()
    private val _session = MutableStateFlow<AuthSession?>(null)
    val session = _session.asStateFlow()

    fun signIn(session: AuthSession) {
        _session.value = session
        favoritesJob?.cancel()
        favoritesJob = viewModelScope.launch {
            registry.observeFavorites(session.profile.email).collect { _favorites.value = it }
        }
        refreshRegistry()
    }

    fun signOut() {
        refreshJob?.cancel()
        refreshJob = null
        favoritesJob?.cancel()
        _favorites.value = emptySet()
        _registryRefresh.value = RegistryRefresh()
        _session.value = null
    }

    fun refreshRegistry() {
        val token = _session.value?.accessToken ?: return
        if (refreshJob?.isActive == true) return
        _registryRefresh.value = RegistryRefresh(loading = true)
        refreshJob = viewModelScope.launch {
            val error = try {
                registry.refresh(token)
                null
            } catch (failure: AuthException) {
                failure.message
            } catch (_: SQLiteException) {
                "Не удалось сохранить реестр"
            }
            _registryRefresh.value = RegistryRefresh(error = error)
        }
    }

    val subscriptions: List<Subscription> = MockTenders.subscriptions
    val notifications: List<AppNotification> = MockTenders.notifications
    val monthlyVolume: List<MonthPoint> = MockTenders.monthlyVolume
    val categoryShare: List<CategorySlice> = MockTenders.categoryShare

    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())
    val favorites: StateFlow<Set<Int>> = _favorites.asStateFlow()

    private val _darkMode = MutableStateFlow<Boolean?>(null)
    val darkMode: StateFlow<Boolean?> = _darkMode.asStateFlow()
    fun setDarkMode(value: Boolean?) { _darkMode.value = value }

    fun toggleFavorite(id: Int) {
        val account = _session.value ?: return
        viewModelScope.launch {
            try {
                registry.toggleFavorite(account.profile.email, id)
            } catch (_: SQLiteException) {
                if (_session.value === account) {
                    _registryRefresh.value = _registryRefresh.value.copy(error = "Не удалось сохранить избранное")
                }
            }
        }
    }
}
