package com.example.currencyconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.room.Room
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.currencyconverter.data.CurrencyRepository
import com.example.currencyconverter.data.local.AppDatabase
import com.example.currencyconverter.data.remote.ApiClient
import com.example.currencyconverter.ui.CurrencyApp
import com.example.currencyconverter.worker.RateRefreshWorker
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private val database by lazy {
        Room.databaseBuilder(applicationContext, AppDatabase::class.java, "currencyx.db")
            .build()
    }
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(CurrencyRepository(database.currencyDao(), ApiClient.api))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scheduleRefresh()
        setContent { CurrencyApp(viewModel) }
    }

    private fun scheduleRefresh() {
        val request = PeriodicWorkRequestBuilder<RateRefreshWorker>(
            12, TimeUnit.HOURS
        ).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "currency_rate_refresh",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
