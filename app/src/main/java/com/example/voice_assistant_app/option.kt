package com.example.voice_assistant_app

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class option : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_option)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val i = Intent(applicationContext, detection::class.java)
        val my = Intent(applicationContext, MainActivity::class.java)


        when(keyCode)
        {
            KeyEvent.KEYCODE_VOLUME_UP ->  startActivity(i)
            KeyEvent.KEYCODE_VOLUME_DOWN -> startActivity(my)

        }
        return true
    }
}