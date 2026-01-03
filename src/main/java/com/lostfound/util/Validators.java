package com.lostfound.util;

public class Validators {
    public static void require(boolean cond, String msg) {
        if (!cond) throw new IllegalArgumentException(msg);
    }

    public static void nonEmpty(String s, String field) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
