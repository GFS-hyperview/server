package org.example;

public class Utils {
    public static String statusToCompleted(boolean state) { if (state) { return "completed"; } else { return ""; } }
    public static String computeFilterClass(String string1, String string2) { if (string1.equals(string2)) { return "selected"; } else { return ""; } }
}
