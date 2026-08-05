package com.dicelock.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dicelock.domain.model.HomeDashboard
import com.dicelock.domain.model.UserSettings
import com.dicelock.domain.usecase.CompleteOnboardingUseCase
import com.dicelock.domain.usecase.CompleteSetupUseCase
import com.dicelock.domain.usecase.GetInstalledAppsUseCase
import com.dicelock.domain.usecase.GetStatisticsUseCase
import com.dicelock.domain.usecase.ObserveControlledAppsUseCase
import com.dicelock.domain.usecase.ObserveDashboardUseCase
import com.dicelock.domain.usecase.ObserveSettingsUseCase
import com.dicelock.domain.usecase.RollDiceUseCase
import com.dicelock.domain.usecase.SaveSelectedAppsUseCase
import com.dicelock.domain.usecase.UpdateDailyAllocationsUseCase
import com.dicelock.domain.usecase.UpdateSettingsUseCase
import com.dicelock.domain.model.Achievement
import com.dicelock.domain.model.ControlledApp
import com.dicelock.domain.model.DiceRollResult
import com.dicelock.domain.model.InstalledAppInfo
import com.dicelock.domain.model.StatisticsReport
import com.dicelock.domain.repository.AchievementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RootViewModel @Inject constructor(
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
    private val completeSetupUseCase: CompleteSetupUseCase,
) : ViewModel() {
    val settings = observeSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun completeOnboarding() {
        viewModelScope.launch { completeOnboardingUseCase() }
    }

    fun completeSetup() {
        viewModelScope.launch { completeSetupUseCase() }
    }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeDashboardUseCase: ObserveDashboardUseCase,
) : ViewModel() {
    val dashboard: StateFlow<HomeDashboard?> = observeDashboardUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@HiltViewModel
class AppSelectionViewModel @Inject constructor(
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase,
    private val saveSelectedAppsUseCase: SaveSelectedAppsUseCase,
) : ViewModel() {
    private val _apps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val apps = _apps.asStateFlow()

    private val _selected = MutableStateFlow<Set<String>>(emptySet())
    val selected = _selected.asStateFlow()

    init {
        viewModelScope.launch {
            _apps.value = getInstalledAppsUseCase()
        }
    }

    fun toggle(packageName: String) {
        _selected.value = _selected.value.toMutableSet().also { set ->
            if (set.contains(packageName)) set.remove(packageName) else set.add(packageName)
        }
    }

    fun saveSelection(onSaved: () -> Unit) {
        viewModelScope.launch {
            val selectedApps = _apps.value.filter { _selected.value.contains(it.packageName) }
            if (selectedApps.isNotEmpty()) {
                saveSelectedAppsUseCase(selectedApps)
                onSaved()
            }
        }
    }
}

@HiltViewModel
class DiceAssignmentViewModel @Inject constructor(
    observeControlledAppsUseCase: ObserveControlledAppsUseCase,
) : ViewModel() {
    val apps: StateFlow<List<ControlledApp>> = observeControlledAppsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@HiltViewModel
class AllocationViewModel @Inject constructor(
    observeControlledAppsUseCase: ObserveControlledAppsUseCase,
    private val updateDailyAllocationsUseCase: UpdateDailyAllocationsUseCase,
) : ViewModel() {
    val apps: StateFlow<List<ControlledApp>> = observeControlledAppsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _allocations = MutableStateFlow<Map<String, Int>>(emptyMap())
    val allocations = _allocations.asStateFlow()

    fun setAllocation(packageName: String, minutes: Int) {
        _allocations.value = _allocations.value + (packageName to minutes)
    }

    fun save(onSaved: () -> Unit) {
        viewModelScope.launch {
            val values = _allocations.value.ifEmpty {
                apps.value.associate { it.packageName to it.dailyAllocationMinutes }
            }
            updateDailyAllocationsUseCase(values)
            onSaved()
        }
    }
}

@HiltViewModel
class DiceRollViewModel @Inject constructor(
    private val rollDiceUseCase: RollDiceUseCase,
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
) : ViewModel() {
    private val _phase = MutableStateFlow(DicePhase.ROLLING)
    val phase = _phase.asStateFlow()

    private val _result = MutableStateFlow<DiceRollResult?>(null)
    val result = _result.asStateFlow()

    val settings = observeSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun roll(requestedPackage: String) {
        viewModelScope.launch {
            _phase.value = DicePhase.ROLLING
            kotlinx.coroutines.delay(1800)
            val rollResult = rollDiceUseCase(requestedPackage)
            _result.value = rollResult
            _phase.value = if (rollResult.isMatch) DicePhase.WIN else DicePhase.MISMATCH
        }
    }

    fun rollAgain(requestedPackage: String) {
        viewModelScope.launch {
            updateSettingsUseCase { it.copy(rollAgainUsedToday = true) }
            roll(requestedPackage)
        }
    }
}

enum class DicePhase {
    ROLLING,
    WIN,
    MISMATCH,
}

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val getStatisticsUseCase: GetStatisticsUseCase,
) : ViewModel() {
    private val _report = MutableStateFlow<StatisticsReport?>(null)
    val report = _report.asStateFlow()

    fun load(period: StatsPeriod) {
        viewModelScope.launch {
            _report.value = when (period) {
                StatsPeriod.DAILY -> getStatisticsUseCase.daily()
                StatsPeriod.WEEKLY -> getStatisticsUseCase.weekly()
                StatsPeriod.MONTHLY -> getStatisticsUseCase.monthly()
            }
        }
    }
}

enum class StatsPeriod { DAILY, WEEKLY, MONTHLY }

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    achievementRepository: AchievementRepository,
) : ViewModel() {
    val achievements: StateFlow<List<Achievement>> = achievementRepository.observeAchievements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
) : ViewModel() {
    val settings = observeSettingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun update(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { updateSettingsUseCase(transform) }
    }
}
