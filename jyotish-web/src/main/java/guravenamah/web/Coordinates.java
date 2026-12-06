package guravenamah.web;

import java.util.Arrays;
import java.util.Locale;

/**
 * Latitude and longitude as people write them, read into decimal degrees (north and east positive).
 * For a latitude of 28 degrees 37 minutes north, any of:
 * <pre>
 * 28.6167   +28.6167   28.6167N   N 28.6167       decimal degrees
 * 28°37'N   28°37′N   28º 37’ N   28 37 N   28:37   degrees and minutes (seconds optional: 28°37'30"N)
 * 28N37     28n37'30                              the atlas form, hemisphere between degrees and minutes
 * </pre>
 * South and west are a minus sign or S / W. A plain number is always decimal: 28.37 is 28°22.2', not 28°37'.
 * Typographic quotes (’ ” as an iPad keyboard types them) and º work like ' " and °.
 */
final class Coordinates {
    private static final String SEPARATORS = "[°º:'′’\"″”\\s]+";

    private Coordinates() {
    }

    static double latitude(String text) {
        return parse(text, 'N', 'S', 90, "latitude");
    }

    static double longitude(String text) {
        return parse(text, 'E', 'W', 180, "longitude");
    }

    private static double parse(String text, char plus, char minus, int max, String what) {
        String s = text.strip().toUpperCase(Locale.ROOT);
        char hemi = 0;
        int at = -1;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 'A' || c > 'Z') continue;   // not Character.isLetter: º counts as a letter in Unicode
            if (hemi != 0 || "NSEW".indexOf(c) < 0) throw unreadable(text, what);
            hemi = c;
            at = i;
        }
        if (hemi != 0 && hemi != plus && hemi != minus) {
            throw new IllegalArgumentException(what + " takes " + plus + " or " + minus + ", not " + hemi + ": " + text);
        }
        String body = s;
        if (hemi != 0) {
            String before = s.substring(0, at).strip(), after = s.substring(at + 1).strip();
            if (!before.isEmpty() && !after.isEmpty()) {          // 28N37: degrees, hemisphere, minutes
                if (!before.matches("\\d+")) throw unreadable(text, what);
                body = before + " " + after;
            } else {
                body = before.isEmpty() ? after : before;
            }
        }
        boolean negative = false;
        if (body.startsWith("-") || body.startsWith("+")) {
            negative = body.charAt(0) == '-';
            body = body.substring(1).strip();
        }
        if (negative && hemi != 0) {
            throw new IllegalArgumentException(what + ": use a minus sign or " + minus + ", not both: " + text);
        }
        String[] parts = Arrays.stream(body.split(SEPARATORS)).filter(p -> !p.isEmpty()).toArray(String[]::new);
        if (parts.length == 0 || parts.length > 3) throw unreadable(text, what);
        for (String p : parts) if (!p.matches("\\d+(\\.\\d+)?")) throw unreadable(text, what);
        double deg;
        if (parts.length == 1) {
            deg = Double.parseDouble(parts[0]);
        } else {
            // Only the last part may have decimals: 28°37.5' is fine, 28.6°37' is not
            for (int i = 0; i < parts.length - 1; i++) if (!parts[i].matches("\\d+")) throw unreadable(text, what);
            double min = Double.parseDouble(parts[1]), sec = parts.length == 3 ? Double.parseDouble(parts[2]) : 0;
            if (min >= 60 || sec >= 60) throw new IllegalArgumentException(what + ": minutes and seconds must be below 60: " + text);
            deg = Integer.parseInt(parts[0]) + min / 60 + sec / 3600;
        }
        if (deg > max) throw new IllegalArgumentException(what + " must be within " + max + "°" + minus + ".." + max + "°" + plus + ": " + text);
        return negative || hemi == minus ? -deg : deg;
    }

    private static IllegalArgumentException unreadable(String text, String what) {
        return new IllegalArgumentException("cannot read " + what + " \"" + text + "\": use decimal degrees (28.6167)"
                + " or degrees and minutes (28°37'N, 28 37 N, 28N37)");
    }
}
