package com.elitepath.academy

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class ExerciseDemoActivity : androidx.activity.ComponentActivity() {
    private lateinit var exerciseWebView: WebView
    private lateinit var progress: ProgressBar

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = intent.getStringExtra("exercise_title") ?: "عرض التمرين ثلاثي الأبعاد"
        val url = intent.getStringExtra("exercise_url")
            ?: "https://binarydecimal.com/tools/exercise-library"

        window.statusBarColor = AndroidColor.rgb(4, 9, 12)
        window.navigationBarColor = AndroidColor.rgb(4, 9, 12)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(AndroidColor.rgb(4, 9, 12))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(11), dp(13), dp(11))
            setBackgroundColor(AndroidColor.rgb(12, 29, 27))
        }
        val back = TextView(this).apply {
            text = "‹"
            textSize = 34f
            setTextColor(AndroidColor.rgb(255, 200, 87))
            gravity = Gravity.CENTER
            setPadding(0, 0, dp(9), 0)
            setOnClickListener { finish() }
        }
        header.addView(back, LinearLayout.LayoutParams(dp(42), LinearLayout.LayoutParams.WRAP_CONTENT))

        val titleStack = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleStack.addView(TextView(this).apply {
            text = title
            textSize = 15f
            setTextColor(AndroidColor.WHITE)
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        titleStack.addView(TextView(this).apply {
            text = "ELITE PATH  •  3D MOVEMENT STUDIO"
            textSize = 8f
            letterSpacing = .08f
            setTextColor(AndroidColor.rgb(32, 217, 154))
            setPadding(0, dp(4), 0, 0)
        })
        header.addView(titleStack, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        val liveTag = TextView(this).apply {
            text = "LIVE"
            textSize = 9f
            letterSpacing = .08f
            setTextColor(AndroidColor.rgb(255, 210, 115))
            setPadding(dp(10), dp(7), dp(10), dp(7))
            setBackgroundColor(AndroidColor.rgb(31, 59, 47))
        }
        header.addView(liveTag)
        root.addView(header, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(AndroidColor.rgb(32, 217, 154))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(AndroidColor.rgb(32, 48, 45))
        }
        root.addView(progress, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(3)))

        val viewerFrame = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(7))
            setBackgroundColor(AndroidColor.rgb(4, 9, 12))
        }
        exerciseWebView = WebView(this).apply {
            setBackgroundColor(AndroidColor.rgb(7, 16, 19))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    this@ExerciseDemoActivity.progress.progress = newProgress
                    this@ExerciseDemoActivity.progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                    super.onPageFinished(view, finishedUrl)
                    // Apply a restrained dark studio skin without altering the provider's 3D canvas.
                    view?.evaluateJavascript(
                        "(function(){try{var s=document.createElement('style');s.textContent='html,body{background:#071013!important;color:#edf5f1!important;margin:0!important;}button,select{border-radius:10px!important;}::-webkit-scrollbar{width:4px;height:4px}::-webkit-scrollbar-thumb{background:#28745a;border-radius:8px}';document.head.appendChild(s);}catch(e){}return true;})();",
                        null
                    )
                    view?.postDelayed({
                        view?.evaluateJavascript(
                            "(function(){var b=[].slice.call(document.querySelectorAll('button')).find(function(x){return (x.innerText||'').trim().toLowerCase()==='man';});if(b)b.click();return !!b;})();",
                            null
                        )
                    }, 650)
                }

                override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        android.widget.Toast.makeText(
                            this@ExerciseDemoActivity,
                            "تعذر تحميل العرض. تأكد من اتصال الإنترنت ثم أعد المحاولة.",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
        viewerFrame.addView(exerciseWebView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(viewerFrame, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(10), dp(15), dp(10))
            setBackgroundColor(AndroidColor.rgb(10, 22, 25))
        }
        val footerText = TextView(this).apply {
            text = "حرّك النموذج وشاهد الأداء من أكثر من زاوية"
            textSize = 10f
            setTextColor(AndroidColor.rgb(190, 207, 201))
            maxLines = 2
        }
        footer.addView(footerText, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val reload = TextView(this).apply {
            text = "إعادة التحميل"
            textSize = 10f
            setTextColor(AndroidColor.rgb(255, 200, 87))
            setPadding(dp(10), dp(8), dp(10), dp(8))
            setOnClickListener { exerciseWebView.reload() }
        }
        footer.addView(reload)
        root.addView(footer, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        setContentView(root)
        exerciseWebView.loadUrl(url)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (::exerciseWebView.isInitialized && exerciseWebView.canGoBack()) {
            exerciseWebView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::exerciseWebView.isInitialized) {
            exerciseWebView.stopLoading()
            exerciseWebView.loadUrl("about:blank")
            exerciseWebView.destroy()
        }
        super.onDestroy()
    }
}
