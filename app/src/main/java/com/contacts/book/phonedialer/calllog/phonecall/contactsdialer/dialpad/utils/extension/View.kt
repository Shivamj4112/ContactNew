package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension

import android.animation.ObjectAnimator
import android.app.Activity
import android.content.Context
import android.graphics.Rect
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupWindow

fun View.visible() = apply { visibility = View.VISIBLE }
fun View.gone() = apply { visibility = View.GONE }
fun View.invisible() = apply { visibility = View.INVISIBLE }
fun View.beVisibleIf(beVisible: Boolean) = if (beVisible) visible() else gone()

fun View.showDialPad() {
    visibility = View.VISIBLE
    val animator =
        ObjectAnimator.ofFloat(this, "translationY", height.toFloat(), 0f)
    animator.duration = 300
    animator.interpolator = AccelerateDecelerateInterpolator()
    animator.start()
}

fun Activity.getPopup(view: View, locationView: View, adjust: Boolean = false): PopupWindow {
    val popupWindow = PopupWindow(
        view, LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT, true
    )

    val layoutParams = window.attributes
    layoutParams.alpha = 0.5f
    window.attributes = layoutParams

    popupWindow.setOnDismissListener {
        layoutParams.alpha = 1.0f
        window.attributes = layoutParams
    }

    view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
    val popupHeight = view.measuredHeight

    val values = IntArray(2)
    locationView.getLocationOnScreen(values)
    val locationViewTop = values[1]

    val isEnoughSpaceAbove = locationViewTop >= popupHeight

    val layoutDirection =
        if (resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            View.LAYOUT_DIRECTION_RTL
        } else {
            View.LAYOUT_DIRECTION_LTR
        }

    popupWindow.contentView.layoutDirection = layoutDirection

    val gravity = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) {
        Gravity.START
    } else {
        Gravity.END
    }

    popupWindow.isTouchable = true
    popupWindow.isFocusable = true

    if (isEnoughSpaceAbove) {
        popupWindow.showAtLocation(
            locationView, Gravity.NO_GRAVITY, values[0], locationViewTop - popupHeight
        )
    } else {
        if (adjust) {
            popupWindow.showAsDropDown(locationView, 0, -55, 0)
        } else {
            popupWindow.showAsDropDown(locationView, 0, 0, gravity)
        }
    }
    return popupWindow
}

fun Activity.getPopup2(view: View, locationView: View): PopupWindow {
    val popupWindow = PopupWindow(
        view, LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    popupWindow.isTouchable = true
    popupWindow.isFocusable = true

    val layoutParams = window.attributes
    layoutParams.alpha = 0.5f
    window.attributes = layoutParams

    popupWindow.setOnDismissListener {
        val layoutParams1 = window.attributes
        layoutParams1.alpha = 1.0f
        window.attributes = layoutParams1
    }

    val isRtl = resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
    val xOffset = if (isRtl) {
        -locationView.width
    } else {
        0
    }
    popupWindow.showAsDropDown(locationView, xOffset, (-locationView.height / 1.5).toInt())
    return popupWindow
}

fun Activity.getPopup3(view: View, locationView: View): PopupWindow {
    val popupWindow = PopupWindow(
        view, LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    val layoutParams = window.attributes
    layoutParams.alpha = 0.5f
    window.attributes = layoutParams

    popupWindow.setOnDismissListener {
        val layoutParams1 = window.attributes
        layoutParams1.alpha = 1.0f
        window.attributes = layoutParams1
    }

    val displayMetrics: DisplayMetrics = resources.displayMetrics
    val height = displayMetrics.heightPixels * 2 / 3
    val values = IntArray(2)
    locationView.getLocationInWindow(values)
    val positionOfIcon = values[1]

    val currentLocale = resources.configuration.locale
    val layoutDirection = if (currentLocale.language == "ar") {
        View.LAYOUT_DIRECTION_RTL
    } else {
        View.LAYOUT_DIRECTION_LTR
    }
    popupWindow.contentView.layoutDirection = layoutDirection

    val gravity = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) {
        Gravity.START
    } else {
        Gravity.END
    }

    popupWindow.isTouchable = true
    popupWindow.isFocusable = true

    if (positionOfIcon > height) {
        popupWindow.showAsDropDown(locationView, 0, -300, gravity)
    } else {
        popupWindow.showAsDropDown(locationView, 0, 0, gravity)
    }
    return popupWindow
}

fun Activity.getPopup4(view: View, locationView: View): PopupWindow {
    val popupWindow = PopupWindow(
        view, LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    popupWindow.isTouchable = true
    popupWindow.isFocusable = true

    val layoutParams = window.attributes
    layoutParams.alpha = 0.5f
    window.attributes = layoutParams

    popupWindow.setOnDismissListener {
        val layoutParams1 = window.attributes
        layoutParams1.alpha = 1.0f
        window.attributes = layoutParams1
    }

    val xOffset = locationView.measuredWidth + 10

    popupWindow.showAsDropDown(locationView, xOffset, 0)
    return popupWindow
}

fun Context.hideKeyboard() {
    val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    val view = View(this)
    inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
}

fun Context.hideKeyboard(view: View) {
    val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    view.clearFocus()
    inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    view.clearFocus()
}

fun Context.showKeyboard(editText: EditText) {
    editText.requestFocus()
    val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
}


val View.boundingBox get() = Rect().also { getGlobalVisibleRect(it) }