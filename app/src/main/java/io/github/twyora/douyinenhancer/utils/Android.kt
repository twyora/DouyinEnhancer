package io.github.twyora.douyinenhancer.utils

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.net.toUri

object Android {
    fun Context.openUrl(url: String) = runCatching {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }

    fun Context.toast(text: CharSequence, duration: Int = Toast.LENGTH_SHORT) {
        Handler(mainLooper).post {
            Toast.makeText(this, text, duration).show()
        }
    }

    fun Context.toast(@StringRes resId: Int, duration: Int = Toast.LENGTH_SHORT) {
        toast(this.getString(resId), duration)
    }
}
