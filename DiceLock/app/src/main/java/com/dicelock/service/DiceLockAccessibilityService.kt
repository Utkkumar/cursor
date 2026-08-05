package com.dicelock.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.dicelock.MainActivity
import com.dicelock.domain.repository.AppRepository
import com.dicelock.domain.repository.SessionRepository
import com.dicelock.util.IntentInterceptor
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DiceLockAccessibilityService : AccessibilityService() {

    @Inject lateinit var appRepository: AppRepository
    @Inject lateinit var sessionRepository: SessionRepository
    @Inject lateinit var overlayController: OverlayController

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var controlledPackages: Set<String> = emptySet()
    private var lastForegroundPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        scope.launch {
            appRepository.observeEnabledApps().collect { apps ->
                controlledPackages = apps.map { it.packageName }.toSet()
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val packageName = event.packageName?.toString() ?: return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOWS_CHANGED,
            -> handleForegroundChange(packageName)
        }
    }

    private fun handleForegroundChange(packageName: String) {
        if (packageName == this.packageName) return
        if (packageName == lastForegroundPackage) return

        val previous = lastForegroundPackage
        lastForegroundPackage = packageName

        scope.launch {
            if (previous != null && IntentInterceptor.shouldIntercept(previous, controlledPackages)) {
                sessionRepository.onAppBackground()
                if (sessionRepository.isTimeUp(previous)) {
                    overlayController.showTimeUpOverlay()
                }
            }

            if (!IntentInterceptor.shouldIntercept(packageName, controlledPackages)) return@launch

            _blockedPackage.value = packageName
            val launchIntent = Intent(this@DiceLockAccessibilityService, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(MainActivity.EXTRA_START_ROUTE, MainActivity.ROUTE_DICE_ROLL)
                putExtra(MainActivity.EXTRA_REQUESTED_PACKAGE, packageName)
            }
            startActivity(launchIntent)
        }
    }

    override fun onInterrupt() = Unit

    companion object {
        private val _blockedPackage = MutableStateFlow<String?>(null)
        val blockedPackage = _blockedPackage.asStateFlow()

        fun clearBlockedPackage() {
            _blockedPackage.value = null
        }
    }
}
