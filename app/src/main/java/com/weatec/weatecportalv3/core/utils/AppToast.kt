package com.weatec.weatecportalv3.core.utils

import android.content.Context
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import com.weatec.weatecportalv3.R

object AppToast {
    fun makeText(context: Context, message: String, length: Int = Toast.LENGTH_SHORT): Toast {
        val toast = Toast.makeText(context, message, length)

        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.custom_toast, null)
        val textView = view.findViewById<TextView>(R.id.toast_message)
        textView.text = message

        toast.view = view
        return toast
    }
    fun makeText(context: Context, @StringRes message: Int, length: Int = Toast.LENGTH_SHORT): Toast {
        val toast = Toast.makeText(context, message, length)

        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.custom_toast, null)
        val textView = view.findViewById<TextView>(R.id.toast_message)
        textView.text = context.getString(message)

        toast.view = view
        return toast
    }
}