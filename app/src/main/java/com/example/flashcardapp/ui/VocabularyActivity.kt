package com.example.flashcardapp.ui

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.flashcardapp.R
import com.example.flashcardapp.model.DictionaryEntry
import com.example.flashcardapp.network.RetrofitClient
import com.example.flashcardapp.network.TranslateRetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class VocabularyActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var currentWord: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vocabulary)

        tts = TextToSpeech(this, this)

        val edtSearch = findViewById<EditText>(R.id.edtSearchWord)
        val btnSearch = findViewById<Button>(R.id.btnSearchWord)
        val tvWord = findViewById<TextView>(R.id.txtWordDisplay)
        val tvMeaning = findViewById<TextView>(R.id.txtMeaning)
        val btnAdd = findViewById<Button>(R.id.btnAddToReview)

        btnAdd.isEnabled = false

        btnSearch.setOnClickListener {
            val word = edtSearch.text.toString().trim()
            if (word.isNotEmpty()) {
                searchWord(word, tvWord, tvMeaning, btnAdd)
            } else {
                Toast.makeText(this, "Vui lòng nhập từ cần tra!", Toast.LENGTH_SHORT).show()
            }
        }

        tvWord.setOnClickListener {
            if (currentWord.isNotEmpty()) {
                speakOut(currentWord)
            }
        }

        btnAdd.setOnClickListener {
            if (currentWord.isNotEmpty()) {
                Toast.makeText(this, "Đã thêm \"$currentWord\" vào ôn tập!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun searchWord(
        word: String,
        tvWord: TextView,
        tvMeaning: TextView,
        btnAdd: Button
    ) {
        tvWord.text = "Đang tra từ..."
        tvMeaning.text = "Đang dịch nghĩa..."
        btnAdd.isEnabled = false

        RetrofitClient.instance.getDefinition(word).enqueue(object : Callback<List<DictionaryEntry>> {
            override fun onResponse(
                call: Call<List<DictionaryEntry>>,
                response: Response<List<DictionaryEntry>>
            ) {
                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    val entry = response.body()!![0]
                    val firstMeaning = entry.meanings
                        .firstOrNull()
                        ?.definitions
                        ?.firstOrNull()
                        ?.definition
                        ?: "Không tìm thấy nghĩa"

                    currentWord = entry.word
                    tvWord.text = "Từ: ${entry.word} (Loa 🔊)"

                    translateMeaning(firstMeaning, tvMeaning, btnAdd)
                } else {
                    tvWord.text = "Không tìm thấy từ!"
                    tvMeaning.text = ""
                    btnAdd.isEnabled = false
                }
            }

            override fun onFailure(call: Call<List<DictionaryEntry>>, t: Throwable) {
                tvWord.text = "Không tìm thấy từ hoặc lỗi mạng!"
                tvMeaning.text = ""
                btnAdd.isEnabled = false
            }
        })
    }

    private fun translateMeaning(
        englishMeaning: String,
        tvMeaning: TextView,
        btnAdd: Button
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = TranslateRetrofitClient.instance.translate(englishMeaning).execute()

                val translatedText = if (response.isSuccessful) {
                    val body = response.body()
                    val responseData = body?.get("responseData") as? Map<*, *>
                    responseData?.get("translatedText")?.toString() ?: englishMeaning
                } else {
                    englishMeaning
                }

                withContext(Dispatchers.Main) {
                    tvMeaning.text = "Nghĩa: $translatedText"
                    btnAdd.isEnabled = true
                    speakOut(currentWord)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    tvMeaning.text = "Nghĩa: $englishMeaning"
                    btnAdd.isEnabled = true
                    speakOut(currentWord)
                }
            }
        }
    }

    private fun speakOut(text: String) {
        if (::tts.isInitialized) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}