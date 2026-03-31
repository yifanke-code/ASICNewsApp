package com.asicnews.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import com.asicnews.app.worker.NewsFetchWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ASICNewsApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        schedulePeriodicNewsFetch()
    }

    private fun schedulePeriodicNewsFetch() {
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            NewsFetchWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            NewsFetchWorker.buildPeriodicRequest()
        )
    }
}
