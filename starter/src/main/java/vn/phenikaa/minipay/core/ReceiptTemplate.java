package vn.phenikaa.minipay.core;

import java.util.Map;

/**
 * v1 — V03 (CWE-134): chuẩn hóa mẫu, giới hạn độ dài, chặn ký tự điều khiển và
 * chỉ thay thế chỗ trống cố định.
 */
public final class ReceiptTemplate {
    private ReceiptTemplate() {
    }

    public static final String DEFAULT = "Giao dich ${id}: ${from} -> ${to}, so tien ${amount}";

    public static String render(String template, Map<String, String> values) {
        String out = Validators.canonical(template, 200, false);
        if (values != null) {
            out = out.replace("${id}", String.valueOf(values.getOrDefault("id", "")))
                    .replace("${from}", String.valueOf(values.getOrDefault("from", "")))
                    .replace("${to}", String.valueOf(values.getOrDefault("to", "")))
                    .replace("${amount}", String.valueOf(values.getOrDefault("amount", "")));
        }
        return out;
    }
}