package com.qsp.editor.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import org.json.JSONObject

/**
 * Экран запуска игры: официальный QSP-движок (@qsp/wasm-engine) внутри WebView.
 *
 * Движок и конвертер текста → бинарного формата лежат в assets/qsp.
 * Страница player.html поднимается через WebViewAssetLoader по https://appassets...,
 * поэтому fetch внутри страницы работает как обычный same-origin.
 */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RunScreen(
    gameText: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val assetLoader = remember {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()
    }
    // JSON-экранирование текста игры для передачи в JS
    val gameJs = remember(gameText) { JSONObject.quote(gameText) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Игра") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад к редактору")
                    }
                }
            )
        }
    ) { padding ->
        AndroidView(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mediaPlaybackRequiresUserGesture = true
                    setBackgroundColor(0xFF1E1E1E.toInt())
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            val url = request?.url ?: return null
                            // Обрабатываем только локальные ресурсы appassets
                            if (url.host == "appassets.androidplatform.net") {
                                return assetLoader.shouldInterceptRequest(url)
                            }
                            // Всё остальное (внешние ссылки) блокируем
                            return WebResourceResponse(
                                "text/plain", "utf-8",
                                "".byteInputStream()
                            )
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            // Передаём текст игры в движок (страница сама очередь управляет)
                            view?.evaluateJavascript(
                                "window.startGame && window.startGame($gameJs);",
                                null
                            )
                        }
                    }
                    loadUrl("https://appassets.androidplatform.net/assets/qsp/player.html")
                }
            }
        )
    }
}
