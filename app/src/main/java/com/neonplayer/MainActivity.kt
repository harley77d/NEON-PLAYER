package com.neonplayer

import android.app.Activity
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.content.Intent
import android.provider.OpenableColumns
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var player: MediaPlayer? = null
    private var selectedUri: Uri? = null
    private lateinit var status: TextView
    private val pickAudio = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bg = 0xFF080B18.toInt()
        val cyan = 0xFF00E5FF.toInt()
        val purple = 0xFFB84DFF.toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(bg)
        }
        val title = TextView(this).apply {
            text = "NEON PLAYER"
            textSize = 30f
            setTextColor(cyan)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "MUSIC • YOUR WAY"
            textSize = 12f
            setTextColor(purple)
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Выберите композицию"
            textSize = 16f
            setTextColor(-1)
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 30)
        }
        fun neonButton(label: String, action: () -> Unit) =
            Button(this).apply {
                text = label
                setTextColor(cyan)
                setOnClickListener { action() }
            }
        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(status)
        layout.addView(neonButton("ВЫБРАТЬ МУЗЫКУ") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "audio/*"
            }
            startActivityForResult(intent, pickAudio)
        })
        layout.addView(neonButton("ВОСПРОИЗВЕСТИ / ПАУЗА") { togglePlayback() })
        layout.addView(neonButton("ОСТАНОВИТЬ") { stopPlayback() })
        layout.addView(neonButton("ОТКРЫТЬ ИНТЕРНЕТ-ПОТОК") {
            status.text = "Интернет-потоки добавим в следующей версии"
            Toast.makeText(this, "Поддержка потоков будет расширена", Toast.LENGTH_SHORT).show()
        })
        setContentView(layout)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickAudio && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                selectedUri = uri
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                status.text = "Композиция выбрана"
                try {
                    player?.release()
                    player = MediaPlayer().apply {
                        setDataSource(this@MainActivity, uri)
                        prepare()
                    }
                    status.text = "Готово к воспроизведению"
                } catch (e: Exception) {
                    status.text = "Не удалось открыть этот аудиофайл"
                }
            }
        }
    }

    private fun togglePlayback() {
        val p = player
        if (p == null) {
            Toast.makeText(this, "Сначала выберите аудиофайл", Toast.LENGTH_SHORT).show()
            return
        }
        if (p.isPlaying) {
            p.pause()
            status.text = "Пауза"
        } else {
            p.start()
            status.text = "Воспроизведение"
        }
    }

    private fun stopPlayback() {
        player?.let {
            if (it.isPlaying) it.pause()
            it.seekTo(0)
        }
        status.text = "Остановлено"
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
