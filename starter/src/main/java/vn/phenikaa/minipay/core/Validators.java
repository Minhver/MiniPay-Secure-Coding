package vn.phenikaa.minipay.core;

import java.text.Normalizer;

/**
 * v1 — V04: chuẩn hóa NFC, kiểm tra danh sách trắng, giới hạn độ dài và miền
 * giá trị.
 */
public final class Validators {
    private Validators() {
    }

    public static final int MAX_PAGE_SIZE = 100;
    public static final int MAX_PAGE = 10_000;

    public static String canonical(String s, int maxLen, boolean allowNewlines) {
        if (s == null) {
            throw new IllegalArgumentException("null");
        }
        String n = Normalizer.normalize(s, Normalizer.Form.NFC);
        if (n.length() > maxLen) {
            throw new IllegalArgumentException("too long");
        }
        for (char ch : n.toCharArray()) {
            if (allowNewlines && (ch == '\n' || ch == '\t')) {
                continue;
            }
            if (Character.isISOControl(ch) || Character.getType(ch) == Character.FORMAT) {
                throw new IllegalArgumentException("control character");
            }
        }
        return n;
    }

    public static String username(String s) {
        String n = canonical(s, 32, false);
        if (!n.matches("[A-Za-z0-9._-]{3,32}")) {
            throw new IllegalArgumentException("bad username");
        }
        return n;
    }

    public static String memo(String s) {
        if (s == null) {
            return "";
        }
        return canonical(s, 140, false);
    }

    public static String requestId(String s) {
        String n = canonical(s, 36, false);
        if (!n.matches("[A-Za-z0-9-]{8,36}")) {
            throw new IllegalArgumentException("bad requestId");
        }
        return n;
    }

    public static String keyword(String s) {
        if (s == null) {
            return "";
        }
        return canonical(s, 64, false);
    }

    public static int page(int p) {
        if (p < 0 || p > MAX_PAGE) {
            throw new IllegalArgumentException("bad page");
        }
        return p;
    }

    public static int pageSize(int n) {
        if (n < 1 || n > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("bad pageSize");
        }
        return n;
    }

    public static void password(char[] pw, String username) {
        /* V07: xử lý ở Lab sau */
    }
}