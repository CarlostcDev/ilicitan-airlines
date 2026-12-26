package com.carlostcdev.ilicitanairlines.ui.components.fields.enums

enum class TextFieldIconPosition {
    LEFT,
    RIGHT,
    NONE;

    val isLeft: Boolean get() = this == LEFT
    val isRight: Boolean get() = this == RIGHT
    val isNothing: Boolean get() = this == NONE
}