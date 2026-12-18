package com.simplemobiletools.gallery.pro.dialogs

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.extensions.baseConfig

class RgbColorPickerDialog(
    private val activity: BaseSimpleActivity,
    private val onOpenPresets: () -> Unit
) {
    private enum class ColorTarget(val label: String) {
        PRIMARY("Primary"),
        BACKGROUND("Background"),
        TEXT("Text"),
        ACCENT("Accent")
    }

    private var currentTarget = ColorTarget.PRIMARY
    private var currentColor = activity.baseConfig.primaryColor
    private var isUpdatingFromCode = false

    fun show() {
        val density = activity.resources.displayMetrics.density
        val pad = (20 * density).toInt()

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, (12 * density).toInt(), pad, (8 * density).toInt())
        }

        val targetRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val preview = View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (56 * density).toInt()
            ).apply {
                topMargin = (12 * density).toInt()
                bottomMargin = (12 * density).toInt()
            }
        }

        val hexInput = EditText(activity).apply {
            hint = "#RRGGBB"
            setSingleLine(true)
        }

        val (rRow, rSeek, rVal) = createSliderRow("R", density)
        val (gRow, gSeek, gVal) = createSliderRow("G", density)
        val (bRow, bSeek, bVal) = createSliderRow("B", density)

        fun updateUiFromColor(color: Int, updateHex: Boolean = true) {
            isUpdatingFromCode = true
            currentColor = color
            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)

            rSeek.progress = r
            gSeek.progress = g
            bSeek.progress = b
            rVal.text = r.toString()
            gVal.text = g.toString()
            bVal.text = b.toString()

            preview.background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = 16f * density
            }

            if (updateHex) {
                val hex = String.format("#%06X", 0xFFFFFF and color)
                if (hexInput.text.toString() != hex) {
                    hexInput.setText(hex)
                    hexInput.setSelection(hex.length)
                }
            }
            isUpdatingFromCode = false
        }

        fun getTargetColor(target: ColorTarget): Int = when (target) {
            ColorTarget.PRIMARY -> activity.baseConfig.primaryColor
            ColorTarget.BACKGROUND -> activity.baseConfig.backgroundColor
            ColorTarget.TEXT -> activity.baseConfig.textColor
            ColorTarget.ACCENT -> activity.baseConfig.accentColor
        }

        fun saveTargetColor(target: ColorTarget, color: Int) {
            val cfg = activity.baseConfig
            cfg.isUsingSystemTheme = false
            when (target) {
                ColorTarget.PRIMARY -> cfg.primaryColor = color
                ColorTarget.BACKGROUND -> cfg.backgroundColor = color
                ColorTarget.TEXT -> cfg.textColor = color
                ColorTarget.ACCENT -> cfg.accentColor = color
            }
        }

        ColorTarget.values().forEach { target ->
            val btn = MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = target.label
                textSize = 11f
                setPadding((8 * density).toInt(), 0, (8 * density).toInt(), 0)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = (4 * density).toInt()
                }
                setOnClickListener {
                    saveTargetColor(currentTarget, currentColor)
                    currentTarget = target
                    updateUiFromColor(getTargetColor(target))
                }
            }
            targetRow.addView(btn)
        }

        val seekListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && !isUpdatingFromCode) {
                    val color = Color.rgb(rSeek.progress, gSeek.progress, bSeek.progress)
                    updateUiFromColor(color)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }

        rSeek.setOnSeekBarChangeListener(seekListener)
        gSeek.setOnSeekBarChangeListener(seekListener)
        bSeek.setOnSeekBarChangeListener(seekListener)

        hexInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isUpdatingFromCode) return
                val raw = s?.toString()?.trim() ?: return
                val normalized = if (raw.startsWith("#")) raw else "#$raw"
                if (normalized.length == 7) {
                    try {
                        val parsed = Color.parseColor(normalized)
                        updateUiFromColor(parsed, updateHex = false)
                    } catch (_: IllegalArgumentException) {
                    }
                }
            }
        })

        root.addView(targetRow)
        root.addView(preview)
        root.addView(hexInput)
        root.addView(rRow)
        root.addView(gRow)
        root.addView(bRow)

        updateUiFromColor(getTargetColor(currentTarget))

        MaterialAlertDialogBuilder(activity)
            .setTitle("Theme")
            .setView(root)
            .setPositiveButton("Apply") { _, _ ->
                saveTargetColor(currentTarget, currentColor)
                activity.recreate()
            }
            .setNeutralButton("Presets") { _, _ ->
                onOpenPresets()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun createSliderRow(label: String, density: Float): Triple<LinearLayout, SeekBar, TextView> {
        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (8 * density).toInt()
            }
        }
        val lbl = TextView(activity).apply {
            text = label
            width = (24 * density).toInt()
        }
        val seek = SeekBar(activity).apply {
            max = 255
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val valueTv = TextView(activity).apply {
            width = (36 * density).toInt()
            gravity = Gravity.END
        }
        row.addView(lbl)
        row.addView(seek)
        row.addView(valueTv)
        return Triple(row, seek, valueTv)
    }
}
