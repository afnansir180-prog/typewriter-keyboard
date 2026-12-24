package com.example.typewriterkb

import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class TypewriterImeService : InputMethodService() {

    private var isShifted = false
    private val keyButtons = mutableListOf<Button>()

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_typewriter, null)
        keyButtons.clear()

        fun collectButtons(parent: View) {
            if (parent is Button) {
                keyButtons.add(parent)
                parent.typeface = Typeface.SERIF
            } else if (parent is LinearLayout) {
                for (i in 0 until parent.childCount) {
                    collectButtons(parent.getChildAt(i))
                }
            }
        }
        collectButtons(view)

        val rows = listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("z", "x", "c", "v", "b", "n", "m")
        )

        keyButtons.forEach { btn ->
            val label = btn.text?.toString()?.lowercase() ?: return@forEach
            when {
                label in rows.flatten() -> {
                    btn.setOnClickListener {
                        val ch = if (isShifted) label.uppercase() else label
                        currentInputConnection?.commitText(ch, 1)
                        if (isShifted) {
                            isShifted = false
                            updateShiftState()
                        }
                    }
                }
                label == "shift" -> {
                    btn.setOnClickListener {
                        isShifted = !isShifted
                        updateShiftState()
                    }
                }
                label == "del" || label == "bksp" -> {
                    btn.setOnClickListener {
                        currentInputConnection?.deleteSurroundingText(1, 0)
                    }
                }
                label == "space" -> {
                    btn.setOnClickListener {
                        currentInputConnection?.commitText(" ", 1)
                    }
                }
                label == "enter" -> {
                    btn.setOnClickListener {
                        val ic = currentInputConnection ?: return@setOnClickListener
                        val info = currentInputEditorInfo
                        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
                        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                            ic.performEditorAction(action)
                        } else {
                            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                        }
                    }
                }
            }
        }

        updateShiftState()
        return view
    }

    private fun updateShiftState() {
        val letters = setOf(
            "q","w","e","r","t","y","u","i","o","p",
            "a","s","d","f","g","h","j","k","l",
            "z","x","c","v","b","n","m"
        )
        keyButtons.forEach { btn ->
            val current = btn.text?.toString() ?: return@forEach
            val lower = current.lowercase()
            if (lower in letters) {
                btn.text = if (isShifted) lower.uppercase() else lower
            }
        }
    }
}
