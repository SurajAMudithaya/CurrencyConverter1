package com.example.currencyconverter.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.room.Room
import com.example.currencyconverter.data.CurrencyRepository
import com.example.currencyconverter.data.local.AppDatabase
import com.example.currencyconverter.data.remote.ApiClient

class RateRefreshWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val db = Room.databaseBuilder(
                applicationContext, AppDatabase::class.java, "currencyx.db"
            ).build()
            val repo = CurrencyRepository(db.currencyDao(), ApiClient.api)
            // Refresh common base currencies. WorkManager's periodic minimum is 15 minutes;
            // Frankfurter's published reference rates themselves are not tick-by-tick.
            listOf("EUR", "USD", "INR", "GBP").forEach { repo.refreshRates(it) }
            db.close()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
