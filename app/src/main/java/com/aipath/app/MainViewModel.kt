package com.aipath.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipath.app.data.prefs.UserPrefsRepository
import com.aipath.app.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Decides the first screen once per process (BUILD_SPEC.md 3.2): onboarding on first run,
 * Home afterwards. Null while the saved settings are being read.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    prefs: UserPrefsRepository,
) : ViewModel() {
    val startRoute: StateFlow<Route?> = flow {
        emit(if (prefs.prefs.first().onboardingDone) Route.Home else Route.Welcome)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
