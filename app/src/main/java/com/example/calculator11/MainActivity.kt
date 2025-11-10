package com.example.calculator11

import android.os.Bundle
import android.text.method.DigitsKeyListener
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged

class MainActivity : AppCompatActivity() {

    private lateinit var inputNumber: EditText
    private lateinit var numberTypeGroup: RadioGroup
    private lateinit var numberList: ListView
    private lateinit var emptyState: TextView

    private lateinit var adapter: ArrayAdapter<Int>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inputNumber = findViewById(R.id.inputNumber)
        numberTypeGroup = findViewById(R.id.numberTypeGroup)
        numberList = findViewById(R.id.numberListView)
        emptyState = findViewById(R.id.emptyState)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        numberList.adapter = adapter
        numberList.emptyView = emptyState

        // Restrict input to non-negative integers only
        inputNumber.keyListener = DigitsKeyListener.getInstance("0123456789")

        // Default selection
        numberTypeGroup.check(R.id.radioOdd)

        inputNumber.doAfterTextChanged { updateNumbers() }
        numberTypeGroup.setOnCheckedChangeListener { _, _ -> updateNumbers() }

        updateNumbers()
    }

    private fun updateNumbers() {
        val limit = inputNumber.text.toString().toIntOrNull()
        val selectedType = when (numberTypeGroup.checkedRadioButtonId) {
            R.id.radioOdd -> NumberType.ODD
            R.id.radioPrime -> NumberType.PRIME
            R.id.radioPerfect -> NumberType.PERFECT
            R.id.radioEven -> NumberType.EVEN
            R.id.radioSquare -> NumberType.SQUARE
            R.id.radioFibonacci -> NumberType.FIBONACCI
            else -> null
        }

        if (limit == null || limit <= 1 || selectedType == null) {
            setNumbers(emptyList())
            return
        }

        val numbers = generateNumbers(limit, selectedType)
        setNumbers(numbers)
    }

    private fun setNumbers(numbers: List<Int>) {
        adapter.clear()
        adapter.addAll(numbers)
        adapter.notifyDataSetChanged()
        emptyState.text = if (numbers.isEmpty()) {
            getString(R.string.no_match_message)
        } else {
            ""
        }
    }

    private fun generateNumbers(limit: Int, type: NumberType): List<Int> {
        val result = mutableListOf<Int>()
        when (type) {
            NumberType.ODD -> {
                for (i in 1 until limit step 2) {
                    result.add(i)
                }
            }
            NumberType.EVEN -> {
                for (i in 2 until limit step 2) {
                    result.add(i)
                }
            }
            NumberType.PRIME -> {
                for (i in 2 until limit) {
                    if (isPrime(i)) result.add(i)
                }
            }
            NumberType.PERFECT -> {
                for (i in 2 until limit) {
                    if (isPerfect(i)) result.add(i)
                }
            }
            NumberType.SQUARE -> {
                var n = 1
                while (n * n < limit) {
                    result.add(n * n)
                    n++
                }
            }
            NumberType.FIBONACCI -> {
                var a = 0
                var b = 1
                while (b < limit) {
                    if (b != 0) {
                        result.add(b)
                    }
                    val next = a + b
                    a = b
                    b = next
                }
                // Include 0 if limit greater than 0 and user expects it
                result.removeAll { it >= limit }
                if (limit > 0 && !result.contains(0)) {
                    result.add(0, 0)
                }
            }
        }
        return result
    }

    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n == 2) return true
        if (n % 2 == 0) return false
        var i = 3
        while (i * i <= n) {
            if (n % i == 0) return false
            i += 2
        }
        return true
    }

    private fun isPerfect(n: Int): Boolean {
        if (n < 2) return false
        var sum = 1
        var i = 2
        while (i * i <= n) {
            if (n % i == 0) {
                sum += i
                val other = n / i
                if (other != i) sum += other
            }
            i++
        }
        return sum == n
    }

    private enum class NumberType {
        ODD, EVEN, PRIME, PERFECT, SQUARE, FIBONACCI
    }
}