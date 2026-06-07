package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trades")
data class Trade(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ticker: String,
    val tradeType: String, // "LONG" or "SHORT"
    val quantity: Double,
    val entryPrice: Double,
    val exitPrice: Double,
    val setup: String, // "Breakout", "Pullback", "Support/Resistance", "Fading", "Trend Following", "Other"
    val date: Long = System.currentTimeMillis(),
    val notes: String = "",
    val emotion: String = "Neutral", // "Calm", "Anxious", "Greedy", "FOMO", "Disciplined"
    val status: String = "CLOSED" // "CLOSED", "OPEN"
) {
    // Calculates actual gross PNL
    fun getPnl(): Double {
        return if (tradeType == "LONG") {
            (exitPrice - entryPrice) * quantity
        } else {
            (entryPrice - exitPrice) * quantity
        }
    }

    // Calculates ROI %
    fun getRoiPercent(): Double {
        if (entryPrice == 0.0) return 0.0
        val sign = if (tradeType == "LONG") 1.0 else -1.0
        return ((exitPrice - entryPrice) / entryPrice) * 100.0 * sign
    }
}
