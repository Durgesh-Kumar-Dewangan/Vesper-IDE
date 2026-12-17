package com.example

import android.app.PictureInPictureParams
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.VesperIdeApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            VesperIdeApp()
        }
    }
}

fun Context.tryEnterPictureInPicture(): Boolean {
    val activity = findComponentActivity() ?: return false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        return runCatching {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(9, 14))
                .build()
            activity.enterPictureInPictureMode(params)
        }.getOrDefault(false)
    }
    return false
}

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
