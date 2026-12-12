package com.example.myprivatebrowser

import android.net.Uri
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView

class MainActivity : AppCompatActivity() {

    private lateinit var geckoView: GeckoView
    private lateinit var urlBar: EditText
    private lateinit var btnBack: Button
    private lateinit var session: GeckoSession
    private var canGoBack = false

    companion object {
        // GeckoRuntime создаётся один раз на всё приложение
        private var runtime: GeckoRuntime? = null
        private const val HOME = "https://duckduckgo.com"
        private const val SEARCH = "https://duckduckgo.com/?q="
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        geckoView = findViewById(R.id.geckoview)
        urlBar = findViewById(R.id.urlBar)
        btnBack = findViewById(R.id.btnBack)

        if (runtime == null) {
            val runtimeSettings = GeckoRuntimeSettings.Builder()
                .contentBlocking(
                    ContentBlocking.Settings.Builder()
                        .antiTracking(ContentBlocking.AntiTracking.DEFAULT)
                        .build()
                )
                // Прокси, resistFingerprinting и т.п. задаются здесь,
                // до GeckoRuntime.create()
                .build()
            runtime = GeckoRuntime.create(this, runtimeSettings)
        }

        val sessionSettings = GeckoSessionSettings.Builder()
            .usePrivateMode(true)
            .build()

        session = GeckoSession(sessionSettings)
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                this@MainActivity.canGoBack = canGoBack
                btnBack.isEnabled = canGoBack
            }
        }
        session.open(runtime!!)
        geckoView.setSession(session)

        btnBack.setOnClickListener { session.goBack() }
        findViewById<Button>(R.id.btnGo).setOnClickListener { openFromBar() }
        urlBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) { openFromBar(); true } else false
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (canGoBack) session.goBack() else finish()
            }
        })

        session.loadUri(HOME)
    }

    private fun openFromBar() {
        val text = urlBar.text.toString().trim()
        if (text.isEmpty()) return
        val looksLikeUrl = !text.contains(' ') && (text.contains('.') || text.contains("://"))
        val target = when {
            text.contains("://") -> text
            looksLikeUrl -> "https://$text"
            else -> SEARCH + Uri.encode(text)
        }
        session.loadUri(target)
        geckoView.requestFocus()
    }

    override fun onDestroy() {
        session.close()
        super.onDestroy()
    }
}
