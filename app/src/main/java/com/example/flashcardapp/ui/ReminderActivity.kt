package com.example.flashcardapp.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.flashcardapp.R
import com.example.flashcardapp.worker.ReminderWorker
import java.util.*
import java.util.concurrent.TimeUnit

class ReminderActivity : AppCompatActivity() {
    private var selectedCal = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reminder)

        val tvInfoDate = findViewById<TextView>(R.id.tvSelectedDate)
        val tvInfoTime = findViewById<TextView>(R.id.tvSelectedTime)

        // 1. Xử lý nút quay về bằng Icon (ImageButton)
        findViewById<ImageButton>(R.id.btnBackHomeReminder).setOnClickListener {
            finish()
        }

        // 2. Xử lý nút quay về bằng Button chữ (Mới thêm)
        findViewById<Button>(R.id.btnGoHomeReminder).setOnClickListener {
            finish()
        }

        // 3. Chọn ngày
        findViewById<Button>(R.id.btnPickDate).setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                selectedCal.set(y, m, d)
                tvInfoDate.text = "Ngày: $d/${m+1}/$y"
            }, 2026, 3, 5).show()
        }

        // 4. Chọn giờ
        findViewById<Button>(R.id.btnPickTime).setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                selectedCal.set(Calendar.HOUR_OF_DAY, h)
                selectedCal.set(Calendar.MINUTE, m)
                tvInfoTime.text = "Giờ: $h:$m"
            }, 12, 0, true).show()
        }

        // 5. Lưu nhắc nhở
        findViewById<Button>(R.id.btnSaveReminder).setOnClickListener {
            val delay = selectedCal.timeInMillis - System.currentTimeMillis()
            if (delay > 0) {
                val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .build()
                WorkManager.getInstance(this).enqueue(request)
                Toast.makeText(this, "Đã hẹn giờ học!", Toast.LENGTH_SHORT).show()

                // Sau khi lưu xong, tự động quay về trang chủ
                finish()
            } else {
                Toast.makeText(this, "Vui lòng chọn thời gian ở tương lai!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}