package com.bt.intentfilter

import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

class HumberBrowserActivity : ComponentActivity() {

override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    val data: Uri? = intent?.data
    val isValid = data != null &&
            (data.scheme == "http" || data.scheme == "https") &&
            data.host == "www.humber.ca"

    if(!isValid){
        Toast.makeText(this, "Invalid URL", Toast.LENGTH_SHORT).show()
        finish()
        return
    }

    val startUrl = data.toString()

    setContent {
        MaterialTheme {
            Surface (Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Welcome to Humber!",
                            style = MaterialTheme.typography.headlineMedium
                        )

                    }

                    AndroidView(
                        modifier = Modifier.fillMaxHeight()
                            .weight(1f, fill = true),
                        factory = { context ->
                            WebView(context).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                                webViewClient = object: WebViewClient() {}
                                webChromeClient = WebChromeClient()

                                loadUrl(startUrl)
                            }
                        },
                        update = { webView ->
                            if(webView.url != startUrl) {
                                webView.loadUrl(startUrl)
                            }
                        }
                    ).also{ }

                    DisposableEffect(Unit) {
                        onDispose {  }
                    }
                }
            }
        }
    }
    }
}