package dev.caraalink.video

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * A full-screen [WebView] drawn to the car display (TV / YouTube / web). Whatever
 * it renders flows through the same VirtualDisplay -> encoder -> head unit path as
 * Android Auto, and car touches reach it via [CarDisplay.touch] -> decorView.
 *
 * No account, no login, no gate: it just loads a public URL (or a site the user is
 * already signed in to). Use only while parked.
 */
class WebCarPresentation(
    context: Context,
    display: Display,
    private val url: String,
) : Presentation(context, display) {

    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                mediaPlaybackRequiresUserGesture = false
                useWideViewPort = true
                loadWithOverviewMode = true
                javaScriptCanOpenWindowsAutomatically = true
            }
            // Keep navigations inside this WebView instead of spawning the phone browser.
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = false
            }
            webChromeClient = WebChromeClient()
        }
        webView = web
        setContentView(web)
        web.loadUrl(url)
    }

    override fun dismiss() {
        webView?.let {
            runCatching { it.loadUrl("about:blank") }
            runCatching { it.destroy() }
        }
        webView = null
        super.dismiss()
    }
}
