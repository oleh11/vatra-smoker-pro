package com.oleh11.vatrasmoker

import android.app.Application
import com.oleh11.vatrasmoker.service.GrillNotificationContent
import com.oleh11.vatrasmoker.service.GrillStatusService
import com.oleh11.vatrasmoker.service.TargetReachedNotification
import com.oleh11.vatrasmoker.service.TargetReachedTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import com.oleh11.vatrasmoker.data.repository.SmokerRepository
import com.oleh11.vatrasmoker.data.repository.SmokerRepositoryImpl

class SmokerApp : Application() {

    lateinit var repository: SmokerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = SmokerRepositoryImpl(this)

        val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
        scope.launch {
            combine(
                repository.connectionState,
                repository.smokerState,
                repository.liveNotification,
                repository.targetAlert
            ) { _, _, _, _ ->
                wantsStatusNotification()
            }.distinctUntilChanged().collect { wanted ->
                if (wanted) GrillStatusService.start(this@SmokerApp)
            }
        }
        scope.launch {
            val tracker = TargetReachedTracker()
            combine(repository.connectionState, repository.smokerState) { connection, state -> connection to state }
                .collect { (connection, state) ->
                    // Always tracked, so switching the alert on mid-heat still works
                    if (tracker.update(connection, state) && repository.targetAlert.value) {
                        TargetReachedNotification.show(this@SmokerApp, state)
                    }
                }
        }
    }

    // The target alert needs the same service, so the app is still running when the grill gets there
    private fun wantsStatusNotification(): Boolean =
        (repository.liveNotification.value || repository.targetAlert.value) &&
            GrillNotificationContent.from(repository.connectionState.value, repository.smokerState.value) != null

    /** Retries a start that Android refused while the app was in the background. */
    fun syncStatusNotification() {
        if (wantsStatusNotification()) GrillStatusService.start(this)
    }
}
