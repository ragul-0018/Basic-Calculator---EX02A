package com.example.scientificcalculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import net.objecthunter.exp4j.ExpressionBuilder
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var textView: TextView
    private var lastNumeric: Boolean = false
    private var stateError: Boolean = false
    private var lastDot: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        textView = findViewById(R.id.textView)
        setNumericOnClickListener()
        setOperatorOnClickListener()
    }

    private fun setNumericOnClickListener() {
        val numericButtons = intArrayOf(
            R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
            R.id.btn_pi, R.id.btn_e
        )
        val listener = { v: android.view.View ->
            val button = v as Button
            if (stateError) {
                textView.text = button.text
                stateError = false
            } else {
                if (textView.text == "0") {
                    textView.text = button.text
                } else {
                    textView.append(button.text)
                }
            }
            lastNumeric = true
        }
        for (id in numericButtons) {
            findViewById<Button>(id).setOnClickListener(listener)
        }
    }

    private fun setOperatorOnClickListener() {
        val operatorButtons = intArrayOf(
            R.id.btn_add, R.id.btn_sub, R.id.btn_mul, R.id.btn_div,
            R.id.btn_sin, R.id.btn_cos, R.id.btn_tan, R.id.btn_log,
            R.id.btn_ln, R.id.btn_sqrt, R.id.btn_power, R.id.btn_lparen,
            R.id.btn_rparen, R.id.btn_percent
        )
        val listener = { v: android.view.View ->
            val button = v as Button
            if (lastNumeric && !stateError) {
                val op = when(button.text.toString()) {
                    "÷" -> "/"
                    "×" -> "*"
                    "−" -> "-"
                    "√" -> "sqrt("
                    "sin" -> "sin("
                    "cos" -> "cos("
                    "tan" -> "tan("
                    "log" -> "log10("
                    "ln" -> "log("
                    else -> button.text.toString()
                }
                textView.append(op)
                lastNumeric = false
                lastDot = false
            } else if (!stateError && (button.text == "sin" || button.text == "cos" || button.text == "tan" || button.text == "log" || button.text == "ln" || button.text == "√" || button.text == "(")) {
                 val op = when(button.text.toString()) {
                    "√" -> "sqrt("
                    "sin" -> "sin("
                    "cos" -> "cos("
                    "tan" -> "tan("
                    "log" -> "log10("
                    "ln" -> "log("
                    else -> button.text.toString()
                }
                if (textView.text == "0") textView.text = op else textView.append(op)
                lastNumeric = false
                lastDot = false
            }
        }
        for (id in operatorButtons) {
            findViewById<Button>(id).setOnClickListener(listener)
        }

        findViewById<Button>(R.id.btn_dot).setOnClickListener {
            if (lastNumeric && !stateError && !lastDot) {
                textView.append(".")
                lastNumeric = false
                lastDot = true
            }
        }

        findViewById<Button>(R.id.btn_ac).setOnClickListener {
            textView.text = "0"
            lastNumeric = false
            stateError = false
            lastDot = false
        }

        findViewById<Button>(R.id.btn_del).setOnClickListener {
            val text = textView.text.toString()
            if (text.isNotEmpty() && text != "0") {
                textView.text = text.substring(0, text.length - 1)
                if (textView.text.isEmpty()) textView.text = "0"
                
                val newText = textView.text.toString()
                lastNumeric = newText.isNotEmpty() && Character.isDigit(newText.last())
            }
        }

        findViewById<Button>(R.id.btn_equal).setOnClickListener {
            onEqual()
        }
    }

    private fun onEqual() {
        if (lastNumeric && !stateError) {
            val txt = textView.text.toString()
                .replace("÷", "/")
                .replace("×", "*")
                .replace("−", "-")
                .replace("π", "PI")
                .replace("e", "E")
            
            try {
                val expression = ExpressionBuilder(txt).build()
                val result = expression.evaluate()
                textView.text = result.toString()
                lastDot = textView.text.contains(".")
            } catch (ex: Exception) {
                textView.text = "Error"
                stateError = true
                lastNumeric = false
            }
        }
    }
}