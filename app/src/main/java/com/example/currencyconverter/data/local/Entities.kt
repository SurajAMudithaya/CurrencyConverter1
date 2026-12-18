package com.example.currencyconverter.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "currencies")
data class CurrencyEntity(
    @PrimaryKey val code: String,
    val name: String
)

@Entity(
    tableName = "exchange_rates",
    primaryKeys = ["baseCode", "quoteCode"]
)
data class ExchangeRateEntity(
    val baseCode: String,
    val quoteCode: String,
    val rate: Double,
    val rateDate: String,
    val fetchedAt: Long
)

@Entity(tableName = "conversion_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromCode: String,
    val toCode: String,
    val amount: Double,
    val result: Double,
    val rate: Double,
    val createdAt: Long
)
