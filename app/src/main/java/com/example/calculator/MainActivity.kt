package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView

    private var currentInput: String = "0"
    private var previousValue: Double? = null
    private var pendingOperator: String? = null
    private var resetOnNextDigit: Boolean = false
    private var hasError: Boolean = false

    private val decimalFormat = DecimalFormat("0.##########", DecimalFormatSymbols(Locale.US))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)

        val digitIds = mapOf(
            R.id.btn0 to "0",
            R.id.btn1 to "1",
            R.id.btn2 to "2",
            R.id.btn3 to "3",
            R.id.btn4 to "4",
            R.id.btn5 to "5",
            R.id.btn6 to "6",
            R.id.btn7 to "7",
            R.id.btn8 to "8",
            R.id.btn9 to "9"
        )

        digitIds.forEach { (id, digit) ->
            findViewById<Button>(id).setOnClickListener { appendDigit(digit) }
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener { appendDecimal() }

        val operatorIds = mapOf(
            R.id.btnAdd to "+",
            R.id.btnSubtract to "-",
            R.id.btnMultiply to "×",
            R.id.btnDivide to "÷"
        )

        operatorIds.forEach { (id, operator) ->
            findViewById<Button>(id).setOnClickListener { setOperator(operator) }
        }

        findViewById<Button>(R.id.btnEquals).setOnClickListener { calculateResult() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { clearAll() }
        findViewById<Button>(R.id.btnBackspace).setOnClickListener { backspace() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { applyPercent() }

        updateDisplay()
    }

    private fun appendDigit(digit: String) {
        if (hasError) {
            clearAll()
        }

        if (resetOnNextDigit) {
            currentInput = digit
            resetOnNextDigit = false
        } else if (currentInput == "0") {
            currentInput = digit
        } else if (currentInput.length < 15) {
            currentInput += digit
        }
        updateDisplay()
    }

    private fun appendDecimal() {
        if (hasError) {
            clearAll()
        }

        if (resetOnNextDigit) {
            currentInput = "0."
            resetOnNextDigit = false
        } else if (!currentInput.contains(".")) {
            currentInput += "."
        }
        updateDisplay()
    }

    private fun setOperator(operator: String) {
        if (hasError) return

        val inputValue = currentInput.toDoubleOrNull() ?: return

        if (previousValue != null && pendingOperator != null && !resetOnNextDigit) {
            val result = performOperation(previousValue!!, inputValue, pendingOperator!!)
            if (result == null) {
                showError()
                return
            }
            previousValue = result
            currentInput = formatNumber(result)
        } else {
            previousValue = inputValue
        }

        pendingOperator = operator
        resetOnNextDigit = true
        tvExpression.text = "${formatNumber(previousValue!!)} $operator"
        updateDisplay()
    }

    private fun calculateResult() {
        if (hasError) return
        val first = previousValue ?: return
        val operator = pendingOperator ?: return
        val second = currentInput.toDoubleOrNull() ?: return

        val result = performOperation(first, second, operator)
        if (result == null) {
            showError()
            return
        }

        tvExpression.text = "${formatNumber(first)} $operator ${formatNumber(second)} ="
        currentInput = formatNumber(result)
        previousValue = null
        pendingOperator = null
        resetOnNextDigit = true
        updateDisplay()
    }

    private fun performOperation(first: Double, second: Double, operator: String): Double? {
        return when (operator) {
            "+" -> first + second
            "-" -> first - second
            "×" -> first * second
            "÷" -> if (second == 0.0) null else first / second
            else -> second
        }
    }

    private fun applyPercent() {
        if (hasError) return
        val value = currentInput.toDoubleOrNull() ?: return
        currentInput = formatNumber(value / 100.0)
        resetOnNextDigit = true
        updateDisplay()
    }

    private fun backspace() {
        if (hasError) {
            clearAll()
            return
        }
        if (resetOnNextDigit) return

        currentInput = if (currentInput.length > 1) {
            currentInput.dropLast(1)
        } else {
            "0"
        }
        updateDisplay()
    }

    private fun clearAll() {
        currentInput = "0"
        previousValue = null
        pendingOperator = null
        resetOnNextDigit = false
        hasError = false
        tvExpression.text = ""
        updateDisplay()
    }

    private fun showError() {
        hasError = true
        previousValue = null
        pendingOperator = null
        resetOnNextDigit = true
        currentInput = "Error"
        tvExpression.text = ""
        updateDisplay()
    }

    private fun formatNumber(value: Double): String {
        val cleaned = if (value == -0.0) 0.0 else value
        return decimalFormat.format(cleaned)
    }

    private fun updateDisplay() {
        tvResult.text = currentInput
    }
}
