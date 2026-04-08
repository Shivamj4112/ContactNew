package me.zhanghai.android.fastscroll;

@FunctionalInterface
public interface Predicate<T> {
    boolean test(T t);
}