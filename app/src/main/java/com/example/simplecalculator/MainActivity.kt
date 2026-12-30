package com.example.simplecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var currentInput by remember { mutableStateOf("") }
    var operator by remember { mutableStateOf("") }
    var firstValue by remember { mutableDoubleStateOf(0.0) }
    var isNewOp by remember { mutableStateOf(true) }

    fun formatResult(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString()
        else String.format("%.6f", value).trimEnd('0').trimEnd('.')
    }

    fun onButtonClick(label: String) {
        when (label) {
            "C" -> {
                currentInput = ""; operator = ""; firstValue = 0.0
                display = "0"; isNewOp = true
            }
            "⌫" -> {
                if (currentInput.isNotEmpty()) {
                    currentInput = currentInput.dropLast(1)
                    display = if (currentInput.isEmpty()) "0" else currentInput
                }
            }
            "+", "-", "×", "÷" -> {
                firstValue = display.toDoubleOrNull() ?: 0.0
                operator = label; isNewOp = true
            }
            "%" -> {
                val res = (display.toDoubleOrNull() ?: 0.0) / 100.0
                display = formatResult(res); currentInput = display; isNewOp = true
            }
            "=" -> {
                val secondValue = display.toDoubleOrNull() ?: 0.0
                val res = when (operator) {
                    "+" -> firstValue + secondValue
                    "-" -> firstValue - secondValue
                    "×" -> firstValue * secondValue
                    "÷" -> if (secondValue != 0.0) firstValue / secondValue else Double.NaN
                    else -> secondValue
                }
                display = if (res.isNaN()) "錯誤" else formatResult(res)
                currentInput = display; operator = ""; isNewOp = true
            }
            "." -> {
                if (isNewOp) { currentInput = "0."; isNewOp = false }
                else if (!currentInput.contains(".")) currentInput += "."
                display = currentInput
            }
            else -> {
                if (isNewOp || display == "0" || display == "錯誤") {
                    currentInput = label; isNewOp = false
                } else {
                    currentInput += label
                }
                display = currentInput
            }
        }
    }

    val buttonRows = listOf(
        listOf("C", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    // 深色漸層背景
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ) {
            // 算式提示與結果顯示區
            Text(
                text = if (operator.isNotEmpty()) "${formatResult(firstValue)} $operator" else "",
                fontSize = 24.sp,
                color = Color(0xFFB0BEC5),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            )
            Text(
                text = display,
                fontSize = 64.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 24.dp)
            )

            // 圓角膠囊按鍵區
            buttonRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { label ->
                        val isZero = label == "0"
                        val bgColor = when (label) {
                            "C", "⌫", "%" -> Color(0xFF455A64).copy(alpha = 0.7f)
                            "÷", "×", "-", "+", "=" -> Color(0xFFFF9800)
                            else -> Color(0xFFFFFFFF).copy(alpha = 0.12f)
                        }
                        Button(
                            onClick = { onButtonClick(label) },
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = bgColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(if (isZero) 2.15f else 1f)
                                .height(76.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
