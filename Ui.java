import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Helper for printing things neatly on the console,
 * so every screen in the app looks the same.
 */
public class Ui {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    public static void line() {
        System.out.println("---------------------------------------------------------------");
    }

    /** Prints a heading with lines above and below it. */
    public static void title(String text) {
        System.out.println();
        line();
        System.out.println("  " + text.toUpperCase());
        line();
    }

    public static void success(String message) {
        System.out.println("  [OK] " + message);
    }

    public static void error(String message) {
        System.out.println("  [!] " + message);
    }

    public static void info(String message) {
        System.out.println("  " + message);
    }

    /** Formats a number as money, e.g. 52999 -> "Rs. 52,999". */
    public static String money(double amount) {
        return String.format("Rs. %,.0f", amount);
    }

    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMAT);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME_FORMAT);
    }

    /** Shortens long text so tables stay neat: "Very long name" -> "Very lon..". */
    public static String cut(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 2) + "..";
    }

    private static String spaces(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    /** Prints long text in several lines, so it does not run off the screen. */
    public static void printWrapped(String prefix, String text, int width) {
        String indent = spaces(prefix.length());
        StringBuilder line = new StringBuilder(prefix);
        boolean lineHasWord = false;

        for (String word : text.split(" ")) {
            if (lineHasWord && line.length() + 1 + word.length() > width) {
                System.out.println(line);
                line = new StringBuilder(indent);
                lineHasWord = false;
            }
            if (lineHasWord) {
                line.append(' ');
            }
            line.append(word);
            lineHasWord = true;
        }
        System.out.println(line);
    }

    /** Example: "4.5/5 (2 reviews)" or "No reviews yet". */
    public static String ratingText(double average, int reviewCount) {
        if (reviewCount == 0) {
            return "No reviews yet";
        }
        return String.format("%.1f/5 (%d review%s)", average, reviewCount, reviewCount == 1 ? "" : "s");
    }

    /** Prints a list of products as a table. */
    public static void printProducts(ArrayList<Product> list) {
        if (list.isEmpty()) {
            info("No products found.");
            return;
        }
        System.out.println(Product.tableHeader());
        for (Product p : list) {
            System.out.println(p);
        }
        info(list.size() + " product(s) shown.");
    }

    /** Prints the money breakdown used at checkout and on order receipts. */
    public static void printTotals(double subtotal, double discount, String couponCode, double deliveryFee) {
        System.out.println(String.format("  %-44s %12s", "Subtotal", money(subtotal)));
        if (discount > 0) {
            System.out.println(String.format("  %-44s %12s", "Coupon (" + couponCode + ")", "-" + money(discount)));
        }
        System.out.println(String.format("  %-44s %12s", "Delivery fee", deliveryFee == 0 ? "FREE" : money(deliveryFee)));
        line();
        System.out.println(String.format("  %-44s %12s", "TOTAL", money(subtotal - discount + deliveryFee)));
    }
}
