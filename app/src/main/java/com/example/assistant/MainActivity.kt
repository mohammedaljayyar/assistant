package com.example.assistant
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.widget.*

class MainActivity : Activity() {
    lateinit var status: TextView
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40,40,40,40) }
        status = TextView(this).apply { text = "قول: افتح انستجرام / افتح مشغل الفيديوهات / رد على أحمد قوله أنا جاي"; textSize = 18f }
        val talk = Button(this).apply { text = "🎤 احكي"; setOnClickListener { listen() } }
        val perm = Button(this).apply { text = "فعّل صلاحية التحكم بالشاشة"; setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }
        layout.addView(status); layout.addView(talk); layout.addView(perm)
        setContentView(layout)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
    }
    fun listen() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar")
        }
        startActivityForResult(i, 2)
    }
    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (req != 2 || res != RESULT_OK) return
        val said = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: return
        status.text = "سمعتك بتقول: $said"
        handle(said)
    }
    fun openApp(pkg: String) {
        val i = packageManager.getLaunchIntentForPackage(pkg)
        if (i != null) startActivity(i) else Toast.makeText(this, "التطبيق مش منزل", Toast.LENGTH_LONG).show()
    }
    fun handle(s: String) {
        when {
            "انستجرام" in s || "انستغرام" in s -> openApp("com.instagram.android")
            "فيديو" in s -> {
                val i = Intent(Intent.ACTION_VIEW).apply { type = "video/*" }
                try { startActivity(i) } catch (e: Exception) { openApp("com.mxtech.videoplayer.ad") }
            }
            "رد على" in s -> {
                val after = s.substringAfter("رد على").trim()
                val name = after.substringBefore("قوله").trim()
                val msg = after.substringAfter("قوله", "").trim()
                if (name.isEmpty() || msg.isEmpty()) {
                    status.text = "قولها هيك: رد على أحمد قوله أنا جاي"; return
                }
                AssistantService.pendingName = name
                AssistantService.pendingMsg = msg
                AssistantService.step = 0
                openApp("com.whatsapp")
            }
            else -> status.text = "ما فهمت، جرب: افتح انستجرام"
        }
    }
}
