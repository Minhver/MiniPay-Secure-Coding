package vn.phenikaa.minipay.core;

/** v1 — V01 (CWE-117): đã làm sạch dữ liệu đầu vào trước khi ghi nhật ký. */
public final class SafeLog {
    private SafeLog() {
    }

    private static final System.Logger LOG = System.getLogger("minipay");

    public static String sanitize(String s) {
        if (s == null)
            return "";
        String cleaned = s.replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
        StringBuilder sb = new StringBuilder(cleaned.length());
        for (int i = 0; i < cleaned.length(); i++) {
            char ch = cleaned.charAt(i);
            sb.append(Character.isISOControl(ch) ? '?' : ch);
        }
        String result = sb.toString();
        return result.length() > 200 ? result.substring(0, 200) : result;
    }

    public static String event(String name, Object... kv) {
        StringBuilder b = new StringBuilder(sanitize(name));
        for (int i = 0; i + 1 < kv.length; i += 2) {
            b.append(' ')
                    .append(sanitize(String.valueOf(kv[i])))
                    .append('=')
                    .append(sanitize(String.valueOf(kv[i + 1])));
        }
        return b.toString();
    }

    public static void info(String line) {
        LOG.log(System.Logger.Level.INFO, sanitize(line));
    }
}