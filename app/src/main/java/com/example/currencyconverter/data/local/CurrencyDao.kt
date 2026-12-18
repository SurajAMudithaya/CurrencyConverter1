package com.example.currencyconverter.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrencyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCurrencies(items: List<CurrencyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRates(items: List<ExchangeRateEntity>)

    @Insert
    suspend fun addHistory(item: HistoryEntity)

    @Query("SELECT * FROM currencies ORDER BY code")
    fun observeCurrencies(): Flow<List<CurrencyEntity>>

    @Query("SELECT * FROM exchange_rates WHERE baseCode = :base ORDER BY quoteCode")
    fun observeRates(base: String): Flow<List<ExchangeRateEntity>>

    @Query("SELECT * FROM exchange_rates WHERE baseCode = :base AND quoteCode = :quote LIMIT 1")
    suspend fun getRate(base: String, quote: String): ExchangeRateEntity?

    @Query("SELECT * FROM conversion_history ORDER BY createdAt DESC LIMIT 200")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM conversion_history WHERE fromCode = :base AND toCode = :quote ORDER BY createdAt ASC LIMIT 90")
    suspend fun chartHistory(base: String, quote: String): List<HistoryEntity>

    @Query("SELECT COUNT(*) FROM currencies")
    suspend fun currencyCount(): Int
}
