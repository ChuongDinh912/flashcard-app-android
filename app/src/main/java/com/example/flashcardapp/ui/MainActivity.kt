package com.example.flashcardapp.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.flashcardapp.R

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        createNotificationChannel()

        findViewById<Button>(R.id.btnGoToSearch).setOnClickListener {
            val intent = Intent(this@MainActivity, VocabularyActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnGoToStudy).setOnClickListener {
            val intent = Intent(this@MainActivity, StudyActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnGoToReminder).setOnClickListener {
            val intent = Intent(this@MainActivity, ReminderActivity::class.java)
            startActivity(intent)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "study_id",
                "Flashcard Reminder",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo nhắc nhở học từ vựng hàng ngày"
            }

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}