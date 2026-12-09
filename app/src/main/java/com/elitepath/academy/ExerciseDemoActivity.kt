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

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = intent.getStringExtra("exercise_title") ?: "عرض التمرين ثلاثي الأبعاد"
        val url = intent.getStringExtra("exercise_url")
            ?: "https://binarydecimal.com/tools/exercise-library"

        window.statusBarColor = AndroidColor.rgb(5, 9, 13)
        window.navigationBarColor = AndroidColor.rgb(5, 9, 13)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(AndroidColor.WHITE)
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(14, 10, 14, 10)
            setBackgroundColor(AndroidColor.rgb(5, 18, 20))
        }
        val back = TextView(this).apply {
            text = "‹"
            textSize = 30f
            setTextColor(AndroidColor.rgb(255, 200, 87))
            gravity = Gravity.CENTER
            setPadding(4, 0, 16, 0)
            setOnClickListener { finish() }
        }
        val heading = TextView(this).apply {
            text = title + "\n3D MOVEMENT VIEW"
            textSize = 14f
            setTextColor(AndroidColor.WHITE)
            setPadding(4, 0, 4, 0)
        }
        top.addView(back, LinearLayout.LayoutParams(48, LinearLayout.LayoutParams.WRAP_CONTENT))
        top.addView(heading, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(top, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(AndroidColor.rgb(32, 217, 154))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(AndroidColor.rgb(230, 235, 235))
        }
        root.addView(progress, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 5))

        exerciseWebView = WebView(this).apply {
            setBackgroundColor(AndroidColor.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.mediaPlaybackRequiresUserGesture = true
            isVerticalScrollBarEnabled = true
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress.progress = newProgress
                    progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                    super.onPageFinished(view, finishedUrl)
                    view?.postDelayed({
                        view.evaluateJavascript(
                            "(function(){var b=[].slice.call(document.querySelectorAll('button')).find(function(x){return (x.innerText||'').trim().toLowerCase()==='man';});if(b)b.click();return !!b;})();",
                            null
                        )
                    }, 900)
                }

                override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        android.widget.Toast.makeText(this@ExerciseDemoActivity, "تعذر تحميل العرض. تأكد من اتصال الإنترنت ثم أعد المحاولة.", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        root.addView(exerciseWebView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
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