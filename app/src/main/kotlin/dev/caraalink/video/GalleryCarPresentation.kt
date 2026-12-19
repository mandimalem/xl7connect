package dev.caraalink.video

import android.app.Presentation
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import java.util.concurrent.Executors

/**
 * A photo slideshow drawn to the car display. Reads image content URIs through the
 * app's own ContentResolver (the user picked them on the phone), downsamples to the
 * car resolution, and advances every few seconds or on a tap. No account, no gate.
 */
class GalleryCarPresentation(
    context: Context,
    display: Display,
    private val uris: List<String>,
) : Presentation(context, display) {

    private val main = Handler(Looper.getMainLooper())
    private val io = Executors.newSingleThreadExecutor()
    private lateinit var image: ImageView
    private var index = 0

    private val advance = object : Runnable {
        override fun run() {
            next()
            main.postDelayed(this, SLIDE_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = FrameLayout(context).apply { setBackgroundColor(Color.BLACK) }
        image = ImageView(context).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = FrameLayout.LayoutParams(MATCH, MATCH)
            isClickable = true
            setOnClickListener {
                main.removeCallbacks(advance)
                next()
                main.postDelayed(advance, SLIDE_MS)
            }
        }
        root.addView(image)
        if (uris.isEmpty()) {
            root.addView(
                TextView(context).apply {
                    text = "Tidak ada foto dipilih"
                    setTextColor(Color.WHITE)
                    textSize = 24f
                    gravity = Gravity.CENTER
                    layoutParams = FrameLayout.LayoutParams(MATCH, MATCH)
                },
            )
        }
        setContentView(root)
    }

    override fun onStart() {
        super.onStart()
        if (uris.isNotEmpty()) {
            show(0)
            main.postDelayed(advance, SLIDE_MS)
        }
    }

    private fun next() {
        if (uris.isNotEmpty()) show((index + 1) % uris.size)
    }

    private fun show(i: Int) {
        index = i
        val uri = Uri.parse(uris[i])
        io.execute {
            val bmp = decode(uri)
            if (bmp != null) main.post { image.setImageBitmap(bmp) }
        }
    }

    /** Two-pass decode so a 12 MP phone photo doesn't OOM: sample down to ~[MAX_DIM]. */
    private fun decode(uri: Uri): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        while (longest / sample > MAX_DIM) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }.getOrNull()

    override fun dismiss() {
        main.removeCallbacks(advance)
        io.shutdownNow()
        super.dismiss()
    }

    private companion object {
        const val SLIDE_MS = 6000L
        const val MAX_DIM = 1920
        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    }
}
