package com.example.currencyconverter.data

import com.example.currencyconverter.data.local.CurrencyDao
import com.example.currencyconverter.data.local.CurrencyEntity
import com.example.currencyconverter.data.local.ExchangeRateEntity
import com.example.currencyconverter.data.local.HistoryEntity
import com.example.currencyconverter.data.remote.FrankfurterApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class CurrencyRepository(
    private val dao: CurrencyDao,
    private val api: FrankfurterApi
) {
    val currencies = dao.observeCurrencies()
    val history = dao.observeHistory()

    fun rates(base: String) = dao.observeRates(base)

    suspend fun refreshCurrencies() = withContext(Dispatchers.IO) {
        val data = api.currencies().map { (code, name) -> CurrencyEntity(code, name) }
        dao.upsertCurrencies(data)
    }

    suspend fun refreshRates(base: String) = withContext(Dispatchers.IO) {
        val response = api.latest(base)
        val now = System.currentTimeMillis()
        val rows = response.rates.map { (quote, value) ->
            ExchangeRateEntity(
                baseCode = response.base,
                quoteCode = quote,
                rate = value,
                rateDate = response.date,
                fetchedAt = now
            )
        }
        // Keep existing saved rates if the request fails; replace only after a successful response.
        dao.upsertRates(rows)
    }

    suspend fun convert(base: String, quote: String, amount: Double): Pair<Double, ExchangeRateEntity?> {
        if (base == quote) return amount to null
        val saved = dao.getRate(base, quote)
        if (saved != null && System.currentTimeMillis() - saved.fetchedAt < TimeUnit.HOURS.toMillis(20)) {
            return amount * saved.rate to saved
        }
        return try {
            refreshRates(base)
            val fresh = dao.getRate(base, quote)
            if (fresh != null) amount * fresh.rate to fresh
            else if (saved != null) amount * saved.rate to saved
            else throw IllegalStateException("No saved rate for $base → $quote")
        } catch (e: Exception) {
            if (saved != null) amount * saved.rate to saved else throw e
        }
    }

    suspend fun saveConversion(
        from: String, to: String, amount: Double, result: Double, rate: Double
    ) = withContext(Dispatchers.IO) {
        dao.addHistory(
            HistoryEntity(
                fromCode = from,
                toCode = to,
                amount = amount,
                result = result,
                rate = rate,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun chartHistory(from: String, to: String) = dao.chartHistory(from, to)
}
