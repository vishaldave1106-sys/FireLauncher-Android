package com.vishal.firelauncher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class AppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D1117"))
            setPadding(48, 36, 48, 24)
        }

        val header = TextView(this).apply {
            text = "FireLauncher"
            textSize = 26f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(12, 0, 0, 24)
        }
        root.addView(header)

        val recycler = RecyclerView(this).apply {
            layoutManager = GridLayoutManager(this@MainActivity, 5)
            adapter = AppAdapter(loadInstalledApps())
        }
        root.addView(recycler, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))

        setContentView(root)
    }

    private fun loadInstalledApps(): List<AppItem> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val leanbackIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }

        val resolved = (pm.queryIntentActivities(intent, 0) + pm.queryIntentActivities(leanbackIntent, 0))
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName != packageName }

        return resolved.map {
            AppItem(
                label = it.loadLabel(pm).toString(),
                packageName = it.activityInfo.packageName,
                icon = it.loadIcon(pm)
            )
        }.sortedBy { it.label.lowercase() }
    }

    inner class AppAdapter(private val apps: List<AppItem>) : RecyclerView.Adapter<AppAdapter.ViewHolder>() {

        inner class ViewHolder(val container: LinearLayout, val iconView: ImageView, val labelView: TextView) :
            RecyclerView.ViewHolder(container)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val card = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isFocusable = true
                isFocusableInTouchMode = true
                setPadding(20, 24, 20, 24)
                val params = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    220
                ).apply {
                    setMargins(14, 14, 14, 14)
                }
                layoutParams = params
                background = makeCardBg(false)
            }

            val icon = ImageView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(96, 96)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            val label = TextView(parent.context).apply {
                textSize = 14f
                setTextColor(Color.parseColor("#E6EDF3"))
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(0, 14, 0, 0)
            }

            card.addView(icon)
            card.addView(label)

            card.setOnFocusChangeListener { v, hasFocus ->
                v.background = makeCardBg(hasFocus)
                v.scaleX = if (hasFocus) 1.06f else 1.0f
                v.scaleY = if (hasFocus) 1.06f else 1.0f
            }

            return ViewHolder(card, icon, label)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = apps[position]
            holder.iconView.setImageDrawable(item.icon)
            holder.labelView.text = item.label
            holder.container.setOnClickListener {
                val launch = packageManager.getLeanbackLaunchIntentForPackage(item.packageName)
                    ?: packageManager.getLaunchIntentForPackage(item.packageName)
                if (launch != null) startActivity(launch)
            }
        }

        override fun getItemCount() = apps.size

        private fun makeCardBg(focused: Boolean): GradientDrawable {
            return GradientDrawable().apply {
                cornerRadius = 18f
                setColor(if (focused) Color.parseColor("#1F6FEB") else Color.parseColor("#161B22"))
                setStroke(if (focused) 4 else 2, if (focused) Color.WHITE else Color.parseColor("#30363D"))
            }
        }
    }
}
