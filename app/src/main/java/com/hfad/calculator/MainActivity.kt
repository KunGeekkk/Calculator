package com.hfad.calculator

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import net.objecthunter.exp4j.ExpressionBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var editNums: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editNums = findViewById(R.id.editText)

        // 1. Numbers setup (0-9)
        val numberButtons = mapOf(
            R.id.button_0 to "0", R.id.button_1 to "1", R.id.button_2 to "2",
            R.id.button_3 to "3", R.id.button_4 to "4", R.id.button_5 to "5",
            R.id.button_6 to "6", R.id.button_7 to "7", R.id.button_8 to "8",
            R.id.button_9 to "9"
        )

        for ((id, char) in numberButtons) {
            findViewById<Button>(id).setOnClickListener {
                editNums.append(char)
            }
        }

        // 2. Math operators with protection
        val operatorButtons = mapOf(
            R.id.button_plus to "+",
            R.id.button_minus to "-",
            R.id.button_multiply to "*",
            R.id.button_divide to "/"
        )

        for ((id, char) in operatorButtons) {
            findViewById<Button>(id).setOnClickListener {
                val text = editNums.text.toString()

                // Allow minus if screen is empty (for negative numbers)
                if (text.isEmpty()) {
                    if (char == "-") editNums.append(char)
                    return@setOnClickListener
                }

                // Get last character to check for duplicates
                val lastChar = text.last()
                val isLastCharOperator = lastChar == '+' || lastChar == '-' || lastChar == '*' || lastChar == '/' || lastChar == '.'

                if (isLastCharOperator) {
                    // Replace old operator with a new one
                    editNums.setText(text.substring(0, text.length - 1) + char)
                    editNums.setSelection(editNums.text.length)
                } else {
                    editNums.append(char)
                }
            }
        }

        // Dot button protection
        findViewById<Button>(R.id.button_comm).setOnClickListener {
            val text = editNums.text.toString()
            if (text.isNotEmpty() && !text.endsWith(".")) {
                editNums.append(".")
            }
        }

        // 3. Backspace button logic
        findViewById<Button>(R.id.button_del).setOnClickListener {
            val text = editNums.text.toString()
            if (text.isNotEmpty()) {
                editNums.setText(text.substring(0, text.length - 1))
                editNums.setSelection(editNums.text.length)
            }
        }

        // 4. Equal button logic
        findViewById<Button>(R.id.button_total).setOnClickListener {
            val text = editNums.text.toString()
            if (text.isEmpty()) return@setOnClickListener

            try {
                val expression = ExpressionBuilder(text).build()
                if (expression.validate().isValid) {
                    val finalResult = expression.evaluate()

                    // Formatting: hide .0 if the result is a whole number
                    val longResult = finalResult.toLong()
                    if (finalResult == longResult.toDouble()) {
                        editNums.setText(longResult.toString())
                    } else {
                        editNums.setText(finalResult.toString())
                    }

                    editNums.setSelection(editNums.text.length)
                }
            } catch (e: ArithmeticException) {
                Toast.makeText(this, "OOOOHHH GOD DAMN IT'S IMPOSSIBLE BROOO!!!!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "NAAHHHH, IT'S TRULY EXCEPTION BRO", Toast.LENGTH_SHORT).show()
            }
        }

        // 5. Utility buttons (AC, Brackets, Percent)

        // AC button: clear everything
        findViewById<Button>(R.id.button20).setOnClickListener {
            editNums.setText("")
        }

        // Brackets logic
        findViewById<Button>(R.id.button19).setOnClickListener {
            val text = editNums.text.toString()
            val openParens = text.count { it == '(' }
            val closedParens = text.count { it == ')' }

            if (openParens == closedParens || text.endsWith("(")) {
                editNums.append("(")
            } else {
                editNums.append(")")
            }
        }

        // Percent button
        findViewById<Button>(R.id.button18).setOnClickListener {
            editNums.append("%")
        }
    }
}