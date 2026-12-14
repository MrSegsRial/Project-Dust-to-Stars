package dusttostars;

import java.util.Locale;

final class Units {
    static String number(double d) {
        return d == (long) d ? Long.toString((long) d) : String.format(Locale.ROOT, "%.2f", d);
    }

    static String rate(long hundredths, boolean graphics) {
        boolean mega = hundredths >= 100000;
        return number(hundredths / (mega ? 100000d : 100d))
                + (graphics ? (mega ? " MFLOPS" : " KFLOPS") : (mega ? " MHz" : " kHz"));
    }

    static String memory(long n) {
        return n >= 1024 ? number(n / 1024d) + " KB" : n + " B";
    }
}
