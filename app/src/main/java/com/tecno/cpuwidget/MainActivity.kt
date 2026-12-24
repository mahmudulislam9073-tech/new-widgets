package com.tecno.cpuwidget

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RemoteViews
import android.widget.ScrollView
import android.widget.Toast
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showGallery()
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        startForegroundService(Intent(this, CpuService::class.java))
    }

    private fun showGallery() {
        val manager = AppWidgetManager.getInstance(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        list.addView(TextView(this).apply { text = "Tap a widget to add it"; textSize = 20f })
        widgets.forEach { widget ->
            val bitmap = widget.render(this)
            val name = ComponentName(this, widget.javaClass)
            val image = ImageView(this).apply {
                setImageBitmap(bitmap)
                adjustViewBounds = true
                setPadding(0, 40, 0, 0)
                contentDescription = widget.javaClass.simpleName
                setOnClickListener {
                    if (manager.isRequestPinAppWidgetSupported) {
                        // this is the preview shown in the "add widget" dialog
                        val preview = RemoteViews(packageName, R.layout.widget)
                        preview.setImageViewBitmap(R.id.image, widget.render(context))
                        val extras = Bundle().apply {
                            putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, preview)
                        }
                        manager.requestPinAppWidget(name, extras, null)
                    } else {
                        Toast.makeText(context, "Add it from your home screen's widget list", Toast.LENGTH_LONG).show()
                    }
                }
            }
            list.addView(image, LinearLayout.LayoutParams(600, -2).apply { gravity = Gravity.CENTER_HORIZONTAL })
        }
        setContentView(ScrollView(this).apply { addView(list) })
    }
}
