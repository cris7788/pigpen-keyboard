package com.example.pigpenkeyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.InputMethodManager

class PigpenInputMethodService : InputMethodService(), PigpenKeyboardView.KeyListener {

    private lateinit var keyboardView: PigpenKeyboardView

    override fun onCreateInputView(): View {
        keyboardView = PigpenKeyboardView(this)
        keyboardView.keyListener = this
        return keyboardView
    }

    override fun onKeyCommit(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    override fun onBackspace() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    override fun onSwitchKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showInputMethodPicker()
    }
}
