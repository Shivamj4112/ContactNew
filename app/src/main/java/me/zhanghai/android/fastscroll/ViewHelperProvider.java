package me.zhanghai.android.fastscroll;

import androidx.annotation.NonNull;

public interface ViewHelperProvider {
    @NonNull
    FastScroller.ViewHelper getViewHelper();
}