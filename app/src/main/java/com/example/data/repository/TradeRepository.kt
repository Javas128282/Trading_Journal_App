package com.example.data.repository

import com.example.data.db.TradeDao
import com.example.data.model.Trade
import kotlinx.coroutines.flow.Flow

class TradeRepository(private val tradeDao: TradeDao) {
    val allTrades: Flow<List<Trade>> = tradeDao.getAllTrades()

    suspend fun insertTrade(trade: Trade) {
        tradeDao.insertTrade(trade)
    }

    suspend fun deleteTrade(trade: Trade) {
        tradeDao.deleteTrade(trade)
    }

    suspend fun clearAllTrades() {
        tradeDao.clearAllTrades()
    }
}
