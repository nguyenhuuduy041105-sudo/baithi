package com.example.flashcard9.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcard9.data.ThemePreferences
import com.example.flashcard9.model.AppDatabase
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.model.FlashcardRepository
import com.example.flashcard9.receiver.ReminderReceiver
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.Calendar

data class HomeUiState(
    val itemList: List<Flashcard> = listOf(),
    val countNew: Int = 0,
    val countLearning: Int = 0,
    val countReviewing: Int = 0,
    val countMastered: Int = 0,
    val countAgain: Int = 0, // Thêm cho "Chưa nhớ"
    val countToReviewToday: Int = 0
)

data class HSKWord(
    val level: Int,
    val word: String,
    val pinyin: String,
    val meaning: String
)

class FlashcardViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val themePreferences = ThemePreferences(application)
    private var tts: TextToSpeech? = null

    private val repository: FlashcardRepository = FlashcardRepository(
        AppDatabase.getDatabase(application).flashcardDao()
    )

    // Luồng dữ liệu cho kết quả tìm kiếm (Dịch nghĩa tiếng Việt)
    private val _searchResult = MutableStateFlow<String?>(null)
    val searchResult: StateFlow<String?> = _searchResult.asStateFlow()

    private val _pinyinResult = MutableStateFlow<String?>(null)
    val pinyinResult: StateFlow<String?> = _pinyinResult.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _hskWords = MutableStateFlow<List<HSKWord>>(emptyList())
    val hskWords: StateFlow<List<HSKWord>> = _hskWords.asStateFlow()

    private val _isHskLoading = MutableStateFlow(true)
    val isHskLoading: StateFlow<Boolean> = _isHskLoading.asStateFlow()

    // Quản lý trạng thái giao diện (Dark Mode)
    val isDarkMode: StateFlow<Boolean> = themePreferences.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = false
        )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

    init {
        scheduleDailyReminder()
        loadHSKWords()
        // Khởi tạo TTS trên luồng chính (Main Thread) là an toàn nhất vì nó tự xử lý bất đồng bộ nội bộ
        tts = TextToSpeech(application, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = java.util.Locale.CHINESE
        }
    }

    fun speak(text: String) {
        if (text.isNotBlank()) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }

    private fun loadHSKWords() = viewModelScope.launch(Dispatchers.IO) {
        _isHskLoading.value = true
        try {
            val context = getApplication<Application>().applicationContext
            val jsonString = context.assets.open("hsk_words.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<HSKWord>>() {}.type
            val words: List<HSKWord> = Gson().fromJson(jsonString, listType)
            _hskWords.value = words
        } catch (e: Exception) {
            // Dữ liệu dự phòng nếu file JSON lỗi hoặc không tìm thấy
            _hskWords.value = listOf(
                HSKWord(1, "你好", "nǐ hǎo", "Xin chào"),
                HSKWord(1, "谢谢", "xiè xie", "Cảm ơn"),
                HSKWord(1, "老师", "lǎoshī", "Giáo viên"),
                HSKWord(2, "咖啡", "kāfēi", "Cà phê"),
                HSKWord(3, "虽然", "suīrán", "Mặc dù")
            )
            e.printStackTrace()
        } finally {
            _isHskLoading.value = false
        }
    }

    fun importFromUri(uri: Uri) = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            try {
                val inputStream = getApplication<Application>().contentResolver.openInputStream(uri)
                val reader = BufferedReader(InputStreamReader(inputStream))
                var line: String? = reader.readLine()
                
                // Bỏ qua dòng tiêu đề nếu có
                if (line?.contains("word", ignoreCase = true) == true || 
                    line?.contains("từ", ignoreCase = true) == true) {
                    line = reader.readLine()
                }

                while (line != null) {
                    if (line.isBlank()) {
                        line = reader.readLine()
                        continue
                    }
                    
                    val parts = line.split(",")
                    if (parts.size >= 3) {
                        // Trường hợp 1: Đã có đủ thông tin
                        repository.insert(Flashcard(
                            word = parts[0].trim(),
                            pinyin = parts[1].trim(),
                            meaning = parts[2].trim()
                        ))
                    } else if (parts.isNotEmpty()) {
                        // Trường hợp 2: Chỉ có từ vựng -> Tự động tra API dịch Trung-Việt
                        val word = parts[0].trim()
                        val translation = repository.fetchDefinition(word)
                        if (translation != null) {
                            repository.insert(Flashcard(
                                word = word,
                                pinyin = "", // Tạm thời để trống pinyin khi import tự động
                                meaning = translation
                            ))
                        }
                    }
                    line = reader.readLine()
                }
                reader.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun exportToUri(uri: Uri) = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            try {
                val outputStream = getApplication<Application>().contentResolver.openOutputStream(uri)
                val writer = BufferedWriter(OutputStreamWriter(outputStream))
                
                // Tiêu đề CSV
                writer.write("word,pinyin,meaning,level,quantity")
                writer.newLine()
                
                val cards = repository.allFlashcards.first()
                cards.forEach { card ->
                    writer.write("${card.word},${card.pinyin},${card.meaning},${card.level},${card.quantity}")
                    writer.newLine()
                }
                writer.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun scheduleDailyReminder() {
        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
        }

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            themePreferences.saveDarkMode(!isDarkMode.value)
        }
    }

    // Kết hợp các luồng dữ liệu thành một StateFlow duy nhất cho UI
    val homeUiState: StateFlow<HomeUiState> = combine(
        repository.allFlashcards,
        repository.getCountByLevel("New"),
        repository.getCountByLevel("Learning"),
        repository.getCountByLevel("Review"),
        repository.getCountByLevel("Mastered"),
        repository.getCountByLevel("Again"),
        repository.getCardsToReview(System.currentTimeMillis())
    ) { flows ->
        val allCards = flows[0] as List<Flashcard>
        val cNew = flows[1] as Int
        val cLearning = flows[2] as Int
        val cReview = flows[3] as Int
        val cMastered = flows[4] as Int
        val cAgain = flows[5] as Int
        val toReview = flows[6] as List<Flashcard>

        HomeUiState(
            itemList = allCards,
            countNew = cNew,
            countLearning = cLearning,
            countReviewing = cReview,
            countMastered = cMastered,
            countAgain = cAgain,
            countToReviewToday = toReview.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = HomeUiState()
    )

    val cardsToReview: StateFlow<List<Flashcard>> = repository.getCardsToReview(System.currentTimeMillis())
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    fun insert(flashcard: Flashcard) = viewModelScope.launch {
        repository.insert(flashcard)
    }

    fun addAllHskWords(words: List<HSKWord>) = viewModelScope.launch {
        val flashcards = words.map { hskWord ->
            Flashcard(
                word = hskWord.word,
                pinyin = hskWord.pinyin,
                meaning = hskWord.meaning,
                level = "New"
            )
        }
        repository.insertAll(flashcards)
    }

    fun delete(flashcard: Flashcard) = viewModelScope.launch {
        repository.delete(flashcard)
    }

    // Hàm hỗ trợ tìm kiếm không dấu
    private fun String.removeDiacritics(): String {
        val temp = java.text.Normalizer.normalize(this, java.text.Normalizer.Form.NFD)
        return temp.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .replace("đ", "d").replace("Đ", "D")
    }

    fun searchWord(word: String, isVietnamese: Boolean = false) = viewModelScope.launch {
        val query = word.trim()
        if (query.isBlank()) {
            _searchResult.value = null
            _pinyinResult.value = null
            _isLoading.value = false
            return@launch
        }
        
        _isLoading.value = true
        _searchResult.value = null // Xóa kết quả cũ ngay lập tức
        _pinyinResult.value = null

        // 1. Ưu tiên tìm trong dữ liệu HSK local (Độ chính xác cao nhất)
        val normalizedQuery = query.lowercase().removeDiacritics()
        val localMatch = _hskWords.value.find { hsk ->
            if (isVietnamese) {
                hsk.meaning.split(", ", "; ", "/").any { 
                    it.equals(query, ignoreCase = true) || 
                    it.removeDiacritics().equals(normalizedQuery, ignoreCase = true)
                }
            } else {
                hsk.word == query
            }
        }

        if (localMatch != null) {
            if (isVietnamese) {
                _searchResult.value = localMatch.word
                _pinyinResult.value = localMatch.pinyin
            } else {
                _searchResult.value = localMatch.meaning
                _pinyinResult.value = localMatch.pinyin
            }
            _isLoading.value = false
            return@launch
        }

        // 2. Nếu không có trong HSK, mới dùng API ngoại
        try {
            val langPair = if (isVietnamese) "vi|zh" else "zh|vi"
            val translation = repository.fetchDefinition(query, langPair)
            
            if (translation != null) {
                val cleaned = translation.trim()
                val hasChinese = cleaned.any { it in '\u4e00'..'\u9fa5' }
                
                if (isVietnamese) {
                    if (hasChinese) {
                        _searchResult.value = cleaned
                        _pinyinResult.value = com.example.flashcard9.utils.PinyinConverter.convert(cleaned)
                    } else {
                        // Nếu API trả về không phải chữ Hán, cố gắng tìm HSK một lần nữa với kết quả này
                        val secondaryMatch = _hskWords.value.find { it.pinyin.replace(" ", "").equals(cleaned.replace(" ", ""), ignoreCase = true) }
                        if (secondaryMatch != null) {
                            _searchResult.value = secondaryMatch.word
                            _pinyinResult.value = secondaryMatch.pinyin
                        } else {
                            _searchResult.value = "Không tìm thấy chữ Hán phù hợp"
                        }
                    }
                } else {
                    // Trung -> Việt
                    if (cleaned.equals(query, ignoreCase = true)) {
                        _searchResult.value = "Không tìm thấy nghĩa"
                    } else {
                        _searchResult.value = cleaned
                        _pinyinResult.value = com.example.flashcard9.utils.PinyinConverter.convert(query)
                    }
                }
            } else {
                _searchResult.value = "Không tìm thấy kết quả"
            }
        } catch (e: Exception) {
            _searchResult.value = "Lỗi kết nối API"
        } finally {
            _isLoading.value = false
        }
    }

    fun sellFlashcard(flashcard: Flashcard) = viewModelScope.launch {
        if (flashcard.quantity > 0) {
            repository.update(flashcard.copy(quantity = flashcard.quantity - 1))
        }
    }

    enum class ReviewResult {
        AGAIN,  // Chưa nhớ
        REVIEW, // Ôn lại (Nhớ nhưng cần xem lại sớm)
        MASTER  // Đã nhớ (Thuộc lòng)
    }

    fun updateProgress(flashcard: Flashcard, result: ReviewResult) = viewModelScope.launch {
        val nextLevel: String
        val interval: Long

        when (result) {
            ReviewResult.AGAIN -> {
                nextLevel = "Again" // Đổi từ Learning sang Again để phân biệt
                interval = 1 * 60 * 1000L // 1 phút sau xem lại ngay
            }
            ReviewResult.REVIEW -> {
                nextLevel = "Review"
                interval = 24 * 60 * 60 * 1000L // 1 ngày sau xem lại
            }
            ReviewResult.MASTER -> {
                nextLevel = "Mastered"
                interval = 7 * 24 * 60 * 60 * 1000L // 7 ngày sau xem lại
            }
        }

        repository.update(flashcard.copy(
            level = nextLevel,
            nextReview = System.currentTimeMillis() + interval
        ))
    }
}
