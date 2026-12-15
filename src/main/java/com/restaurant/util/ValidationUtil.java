package com.restaurant.util;

import java.util.regex.Pattern;

/** Méthodes de validation partagées. [TOUS] */
public final class ValidationUtil {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$");
    private static final Pattern PHONE = Pattern.compile("^[+0-9 ]{8,15}$");

    private ValidationUtil() { }

    public static boolean isNotBlank(String s)      { return s != null && !s.trim().isEmpty(); }
    public static boolean isPositive(double n)      { return n > 0; }
    public static boolean isEmail(String s)         { return s != null && EMAIL.matcher(s).matches(); }
    public static boolean isPhone(String s)         { return s != null && PHONE.matcher(s).matches(); }
}
