package dev.caraalink.video

import android.app.Presentation
import android.content.Context
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
 * Steering / hardware media buttons: a WebView does NOT bridge a web page's media
 * session to Android, so the steering next/prev would otherwise do nothing. While
 * this page is shown we hold our own active [MediaSession] so those buttons route
 * here, and forward them into the page as JavaScript. play/pause is reliable
 * (HTML5 media element); next/prev are best-effort -- they click the site's own
 * player buttons, so they depend on that site's markup (e.g. YouTube Music).
 *
 * No account, no login, no gate: it just loads a public URL (or a site the user is
 * already signed in to). Use only while parked.
 */
class WebCarPresentation(
    context: Context,
    display: Display,
    private val url: String,
) : Presentation(context, display) {

    private val main = Handler(Looper.getMainLooper())
    private var webView: WebView? = null
    private var session: MediaSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH, MATCH)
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
        setupMediaButtons()
    }

    /** Capture hardware / steering media buttons and forward them into the page. */
    private fun setupMediaButtons() {
        val s = MediaSession(context, "xl7-web")
        s.setCallback(
            object : MediaSession.Callback() {
                override fun onPlay() = inject(JS_PLAY_PAUSE)
                override fun onPause() = inject(JS_PLAY_PAUSE)
                override fun onSkipToNext() = inject(JS_NEXT)
                override fun onSkipToPrevious() = inject(JS_PREV)
            },
            main,
        )
        s.setPlaybackState(
            PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or
                        PlaybackState.ACTION_PLAY_PAUSE or
                        PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS,
                )
                .setState(PlaybackState.STATE_PLAYING, 0L, 1f)
                .build(),
        )
        s.isActive = true
        session = s
    }

    private fun inject(js: String) {
        main.post { webView?.evaluateJavascript(js, null) }
    }

    override fun dismiss() {
        session?.let { it.isActive = false; it.release() }
        session = null
        webView?.let {
            runCatching { it.loadUrl("about:blank") }
            runCatching { it.destroy() }
        }
        webView = null
        super.dismiss()
    }

    private companion object {
        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT

        /** Play/pause the first media element on the page (reliable across sites). */
        const val JS_PLAY_PAUSE =
            "(function(){var m=document.querySelector('video,audio');if(m){if(m.paused)m.play();else m.pause();}})();"

        /** Best-effort "next": click the site's own next button (YouTube / YT Music markup, then any aria-label). */
        const val JS_NEXT =
            "(function(){var s=['.next-button','a.ytp-next-button','ytmusic-player-bar .next-button'," +
                "'tp-yt-paper-icon-button.next-button'];for(var i=0;i<s.length;i++){var e=document.querySelector(s[i]);" +
                "if(e){e.click();return;}}var b=document.querySelectorAll('button,[role=button],a');" +
                "for(var j=0;j<b.length;j++){var l=((b[j].getAttribute('aria-label')||b[j].title||'')+'').toLowerCase();" +
                "if(l.indexOf('next')>-1||l.indexOf('berikut')>-1||l.indexOf('forward')>-1){b[j].click();return;}}})();"

        /** Best-effort "previous". */
        const val JS_PREV =
            "(function(){var s=['.previous-button','a.ytp-prev-button','ytmusic-player-bar .previous-button'," +
                "'tp-yt-paper-icon-button.previous-button'];for(var i=0;i<s.length;i++){var e=document.querySelector(s[i]);" +
                "if(e){e.click();return;}}var b=document.querySelectorAll('button,[role=button],a');" +
                "for(var j=0;j<b.length;j++){var l=((b[j].getAttribute('aria-label')||b[j].title||'')+'').toLowerCase();" +
                "if(l.indexOf('previous')>-1||l.indexOf('sebelum')>-1||l.indexOf('prev')>-1){b[j].click();return;}}})();"
    }
}
