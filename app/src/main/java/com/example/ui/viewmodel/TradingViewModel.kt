package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GeminiClient
import com.example.data.api.GenerateContentRequest
import com.example.data.api.Part
import com.example.data.db.AppDatabase
import com.example.data.model.Trade
import com.example.data.repository.TradeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface AiAnalysisState {
    object Idle : AiAnalysisState
    object Loading : AiAnalysisState
    data class Success(val adviceMarkdown: String) : AiAnalysisState
    data class Error(val message: String) : AiAnalysisState
}

class TradingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TradeRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TradeRepository(database.tradeDao())
    }

    val allTrades: StateFlow<List<Trade>> = repository.allTrades
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _aiAnalysisState = MutableStateFlow<AiAnalysisState>(AiAnalysisState.Idle)
    val aiAnalysisState: StateFlow<AiAnalysisState> = _aiAnalysisState.asStateFlow()

    fun addTrade(
        ticker: String,
        tradeType: String,
        quantity: Double,
        entryPrice: Double,
        exitPrice: Double,
        setup: String,
        notes: String,
        emotion: String,
        date: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val trade = Trade(
                ticker = ticker.uppercase(Locale.getDefault()).trim(),
                tradeType = tradeType,
                quantity = quantity,
                entryPrice = entryPrice,
                exitPrice = exitPrice,
                setup = setup,
                notes = notes,
                emotion = emotion,
                date = date
            )
            repository.insertTrade(trade)
        }
    }

    fun deleteTrade(trade: Trade) {
        viewModelScope.launch {
            repository.deleteTrade(trade)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAllTrades()
            _aiAnalysisState.value = AiAnalysisState.Idle
        }
    }

    fun clearAiState() {
        _aiAnalysisState.value = AiAnalysisState.Idle
    }

    fun triggerAiAnalysis() {
        viewModelScope.launch {
            _aiAnalysisState.value = AiAnalysisState.Loading
            val trades = allTrades.value

            if (trades.isEmpty()) {
                _aiAnalysisState.value = AiAnalysisState.Error("Jurnal keuangan kosong. Masukkan minimal 1 transaksi sebelum meminta review AI.")
                return@launch
            }

            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    _aiAnalysisState.value = AiAnalysisState.Error(
                        "API Key Gemini belum dikonfigurasi. Silakan tambahkan 'GEMINI_API_KEY' di panel Secrets Google AI Studio Anda."
                    )
                    return@launch
                }

                val prompt = buildPromptFromTrades(trades)
                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt))))
                )

                val response = GeminiClient.api.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (responseText != null) {
                    _aiAnalysisState.value = AiAnalysisState.Success(responseText)
                } else {
                    _aiAnalysisState.value = AiAnalysisState.Error("Gemini tidak mengembalikan analisis yang valid.")
                }
            } catch (e: Exception) {
                _aiAnalysisState.value = AiAnalysisState.Error("Masalah koneksi AI: ${e.localizedMessage ?: e.message}")
            }
        }
    }

    private fun buildPromptFromTrades(trades: List<Trade>): String {
        val sb = StringBuilder()
        sb.append("Kamu adalah seorang Trading Mentor & Coach profesional berkebangsaan Indonesia.\n")
        sb.append("Tugasmu adalah menganalisis kinerja trading personil berikut dan memberikan evaluasi psikologi trading, analisis setup terbaik/terburuk, serta rekomendasi taktis nyata agar trader ini bisa meningkat portofolionya secara berkelanjutan.\n\n")
        sb.append("Format analisis harus rapi menggunakan Markdown bahasa Indonesia dengan gaya kasual profesional (seperti Mentor Trading senior yang suportif namun tajam dan objektif).\n\n")
        sb.append("DAFTAR DETAIL TRANSAKSI:")
        
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        for ((idx, trade) in trades.withIndex()) {
            val dateStr = sdf.format(Date(trade.date))
            val pnl = trade.getPnl()
            val roi = trade.getRoiPercent()
            val statusStr = if (pnl >= 0.0) "WIN" else "LOSS"
            sb.append("\n${idx + 1}. Aset: ${trade.ticker} | Arah: ${trade.tradeType} | Qty: ${trade.quantity} | Entry: ${trade.entryPrice} | Exit: ${trade.exitPrice}\n")
            sb.append("   - Setup Mendasar: ${trade.setup} | Hasil: $statusStr (PnL: $pnl, ROI: ${String.format("%.2f", roi)}%)\n")
            sb.append("   - Keadaan Emosi: ${trade.emotion} | Tanggal: $dateStr\n")
            sb.append("   - Catatan Pengguna: \"${trade.notes}\"\n")
        }

        sb.append("\nSTRUKTUR OUTPUT ANALISIS YANG HARUS DISERTAKAN:")
        sb.append("\n- 📊 RINGKASAN PORTOPOLIO: (Nilai total Win Rate, keuntungan bersih/rugi bersih, setup mana yang mendominasi).")
        sb.append("\n- 💡 EVALUASI SETUP TERBAIK & TERBURUK: (Bahas setup mana yang menghasilkan profit konsisten, dan mana yang paling membocorkan dana. Mengapa?).")
        sb.append("\n- 🧠 DIAGNOSIS PSIKOLOGI & EMOSI TRADING: (Deteksi pola buruk seperti FOMO, Keserakahan, Kecemasan berdasarkan data catatan emosi. Berikan tips mental).")
        sb.append("\n- 🎯 REKOMENDASI TAKTIS BERIKUTNYA: (Berikan 3 poin tindakan aksi konkret ber-angka untuk segera dipraktikkan minggu depan).")

        return sb.toString()
    }
}

class TradingViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TradingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TradingViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
