package com.example.calculator11

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.calculator11.R

class MainActivity : AppCompatActivity() {

    private lateinit var display: TextView

    private var current = "0"          // toán hạng đang nhập
    private var pendingOp: Char? = null
    private var left: Long? = null
    private var justEvaluated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        display = findViewById(R.id.display)

        if (savedInstanceState != null) {
            current = savedInstanceState.getString("current", "0")
            // Use containsKey to avoid type/key issues across API levels
            pendingOp = if (savedInstanceState.containsKey("pendingOp")) {
                val c = savedInstanceState.getChar("pendingOp")
                if (c == '\u0000') null else c
            } else null
            left = savedInstanceState.getString("left")?.toLongOrNull()
            justEvaluated = savedInstanceState.getBoolean("justEvaluated", false)
        }
        render()

        // Digits
        val digitIds = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        digitIds.forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                val d = (it as Button).text.first()
                onDigit(d)
            }
        }

        // Operators
        findViewById<Button>(R.id.btnAdd).setOnClickListener { onOperator('+') }
        findViewById<Button>(R.id.btnSubtract).setOnClickListener { onOperator('-') }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperator('x') }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperator('/') }

        // Equals
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEquals() }

        // Specials
        findViewById<Button>(R.id.btnCE).setOnClickListener { onClearEntry() }
        findViewById<Button>(R.id.btnC).setOnClickListener { onClearAll() }
        findViewById<Button>(R.id.btnBS).setOnClickListener { onBackspace() }
        findViewById<Button>(R.id.btnSign).setOnClickListener { onToggleSign() }

        // Disable decimal for integer-only calculator (null-safe if view missing)
        val decimalBtn: Button? = findViewById(R.id.btnDecimal)
        decimalBtn?.isEnabled = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("current", current)
        outState.putChar("pendingOp", pendingOp ?: '\u0000')
        outState.putString("left", left?.toString())
        outState.putBoolean("justEvaluated", justEvaluated)
    }

    private fun onDigit(d: Char) {
        if (justEvaluated && pendingOp == null) {
            current = "0"
            justEvaluated = false
        }
        current = if (current == "0") d.toString() else current + d
        render()
    }

    private fun onOperator(op: Char) {
        if (pendingOp == null) {
            left = current.toLongOrNull() ?: 0L
            pendingOp = op
            current = "0"
        } else {
            onEquals()
            pendingOp = op
        }
        justEvaluated = false
        render()
    }

    private fun onEquals() {
        val a = left
        val b = current.toLongOrNull()
        val o = pendingOp
        if (a == null || b == null || o == null) return

        val res = when (o) {
            '+' -> a + b
            '-' -> a - b
            'x' -> a * b
            '/' -> {
                if (b == 0L) {
                    display.text = "Error"
                    return
                } else a / b
            }
            else -> return
        }

        current = res.toString()
        left = null
        pendingOp = null
        justEvaluated = true
        render()
    }

    private fun onClearEntry() {
        current = "0"
        justEvaluated = false
        render()
    }

    private fun onClearAll() {
        current = "0"
        left = null
        pendingOp = null
        justEvaluated = false
        render()
    }

    private fun onBackspace() {
        current = if (current.length > 1) current.dropLast(1) else "0"
        justEvaluated = false
        render()
    }

    private fun onToggleSign() {
        if (current == "0") return
        current = if (current.startsWith("-")) current.drop(1) else "-$current"
        render()
    }

    private fun render() {
        display.text = current
    }
}