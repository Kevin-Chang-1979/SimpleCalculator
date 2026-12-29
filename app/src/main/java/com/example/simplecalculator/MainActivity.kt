package com.example.simplecalculator

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private var currentInput = ""
    private var operator = ""
    private var firstValue = 0.0
    private var isNewOp = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 主容器
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(32, 64, 32, 32)
        }

        // 頂部顯示螢幕
        tvDisplay = TextView(this).apply {
            text = "0"
            textSize = 56f
            setTextColor(Color.WHITE)
            gravity = Gravity.END or Gravity.BOTTOM
            setPadding(16, 64, 16, 48)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        mainLayout.addView(tvDisplay)

        // 按鍵網格 (4 欄 x 5 列)
        val gridLayout = GridLayout(this).apply {
            columnCount = 4
            rowCount = 5
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val buttons = listOf(
            "C", "⌫", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", "=", ""
        )

        for (label in buttons) {
            if (label.isEmpty()) continue
            val btn = Button(this).apply {
                text = label
                textSize = 24f
                setTextColor(Color.WHITE)
                val bgColor = when (label) {
                    "C", "⌫", "%" -> "#3A3A3C"
                    "÷", "×", "-", "+", "=" -> "#FF9F0A"
                    else -> "#1C1C1E"
                }
                setBackgroundColor(Color.parseColor(bgColor))
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 200
                    columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED,
                        if (label == "0") 2 else 1,
                        if (label == "0") 2f else 1f
                    )
                    setMargins(8, 8, 8, 8)
                }
                layoutParams = params
                setOnClickListener { onButtonClick(label) }
            }
            gridLayout.addView(btn)
        }

        mainLayout.addView(gridLayout)
        setContentView(mainLayout)
    }

    private fun onButtonClick(label: String) {
        when (label) {
            "C" -> {
                currentInput = ""
                operator = ""
                firstValue = 0.0
                tvDisplay.text = "0"
                isNewOp = true
            }
            "⌫" -> {
                if (currentInput.isNotEmpty()) {
                    currentInput = currentInput.dropLast(1)
                    tvDisplay.text = if (currentInput.isEmpty()) "0" else currentInput
                }
            }
            "+", "-", "×", "÷" -> {
                firstValue = tvDisplay.text.toString().toDoubleOrNull() ?: 0.0
                operator = label
                isNewOp = true
            }
            "%" -> {
                val value = tvDisplay.text.toString().toDoubleOrNull() ?: 0.0
                val result = value / 100.0
                tvDisplay.text = formatResult(result)
                currentInput = tvDisplay.text.toString()
                isNewOp = true
            }
            "=" -> {
                val secondValue = tvDisplay.text.toString().toDoubleOrNull() ?: 0.0
                val result = when (operator) {
                    "+" -> firstValue + secondValue
                    "-" -> firstValue - secondValue
                    "×" -> firstValue * secondValue
                    "÷" -> if (secondValue != 0.0) firstValue / secondValue else Double.NaN
                    else -> secondValue
                }
                tvDisplay.text = if (result.isNaN()) "錯誤" else formatResult(result)
                currentInput = tvDisplay.text.toString()
                operator = ""
                isNewOp = true
            }
            "." -> {
                if (isNewOp) {
                    currentInput = "0."
                    isNewOp = false
                } else if (!currentInput.contains(".")) {
                    currentInput += "."
                }
                tvDisplay.text = currentInput
            }
            else -> { // 數字 0-9
                if (isNewOp || tvDisplay.text == "0" || tvDisplay.text == "錯誤") {
                    currentInput = label
                    isNewOp = false
                } else {
                    currentInput += label
                }
                tvDisplay.text = currentInput
            }
        }
    }

    private fun formatResult(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else String.format("%.6f", value).trimEnd('0').trimEnd('.')
    }
}
