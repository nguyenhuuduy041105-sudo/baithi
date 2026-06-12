package com.example.flashcard9.model

import kotlinx.coroutines.flow.Flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class FlashcardRepository(private val flashcardDao: FlashcardDao) {

    private val okHttpClient = okhttp3.OkHttpClient.Builder()
        .connectTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val dictionaryApi: DictionaryApi by lazy {
        retrofit2.Retrofit.Builder()
            .baseUrl("https://api.mymemory.translated.net/")
            .client(okHttpClient)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(DictionaryApi::class.java)
    }

    val allFlashcards: Flow<List<Flashcard>> = flashcardDao.getAllFlashcards()

    fun getCardsToReview(currentTime: Long): Flow<List<Flashcard>> {
        return flashcardDao.getCardsToReview(currentTime)
    }

    suspend fun insert(flashcard: Flashcard) {
        flashcardDao.insertFlashcard(flashcard)
    }

    suspend fun insertAll(flashcards: List<Flashcard>) {
        flashcardDao.insertAll(flashcards)
    }

    suspend fun update(flashcard: Flashcard) {
        flashcardDao.updateFlashcard(flashcard)
    }

    suspend fun delete(flashcard: Flashcard) {
        flashcardDao.deleteFlashcard(flashcard)
    }

    fun getCountByLevel(level: String): Flow<Int> {
        return flashcardDao.getCountByLevel(level)
    }

    suspend fun fetchDefinition(word: String, langPair: String = "zh|vi"): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val response = dictionaryApi.getTranslation(word, langPair)
            response.responseData.translatedText
        } catch (e: Exception) {
            null
        }
    }

    suspend fun fetchPinyin(text: String): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val response = dictionaryApi.getPinyin(text)
            response.pinyin.joinToString(" ")
        } catch (e: Exception) {
            null
        }
    }
}
