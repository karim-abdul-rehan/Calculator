package com.karim.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalculatorScreen() }
    }
}

@Composable
fun CalculatorScreen() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var history by remember { mutableStateOf(listOf<String>()) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "History", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.height(100.dp)) { items(history) { Text(it) } }
        TextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth())
        Text(text = "Result: $result", style = MaterialTheme.typography.headlineMedium)

        val buttons = listOf(
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("0", ".", "+", "="),
            listOf("sin(", "cos(", "tan(", "sqrt("),
            listOf("C")
        )

        buttons.forEach { row ->
            Row {
                row.forEach { char ->
                    Button(onClick = {
                        when (char) {
                            "=" -> {
                                val res = try { Parser(input).parse().toString() } catch (e: Exception) { "Error" }
                                result = res
                                history = history + "$input = $res"
                            }
                            "C" -> input = ""
                            else -> input += char
                        }
                    }) { Text(char) }
                }
            }
        }
    }
}

class Parser(private val input: String) {
    private var pos = 0
    private fun peek() = if (pos < input.length) input[pos] else '\u0000'
    private fun eat() = input[pos++]

    fun parse(): Double = expression()

    private fun expression(): Double {
        var x = term()
        while (true) {
            when (peek()) {
                '+' -> { eat(); x += term() }
                '-' -> { eat(); x -= term() }
                else -> return x
            }
        }
    }

    private fun term(): Double {
        var x = factor()
        while (true) {
            when (peek()) {
                '*' -> { eat(); x *= factor() }
                '/' -> { eat(); x /= factor() }
                else -> return x
            }
        }
    }

    private fun factor(): Double {
        if (peek() == '(') { eat(); val x = expression(); eat(); return x }
        if (input.startsWith("sin(", pos)) { pos += 4; val x = expression(); eat(); return sin(x) }
        if (input.startsWith("cos(", pos)) { pos += 4; val x = expression(); eat(); return cos(x) }
        if (input.startsWith("tan(", pos)) { pos += 4; val x = expression(); eat(); return tan(x) }
        if (input.startsWith("sqrt(", pos)) { pos += 5; val x = expression(); eat(); return sqrt(x) }
        var s = ""
        while (peek().isDigit() || peek() == '.') s += eat()
        return s.toDouble()
    }
}
