import java.util.Scanner;

/**
 * Small helper for reading input safely from the keyboard.
 * Every method keeps asking until the user types something valid,
 * so the program never crashes on a typing mistake.
 */
public class InputHelper {

    private static final Scanner scanner = new Scanner(System.in);

    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    /** Reads a whole number that must be between min and max (both included). */
    public static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("  Please enter a number from " + min + " to " + max + ".");
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    /** Reads a phone number: 10 to 13 digits, optionally starting with +. */
    public static String readPhone(String prompt) {
        while (true) {
            String phone = readString(prompt);
            if (phone.matches("\\+?[0-9]{10,13}")) {
                return phone;
            }
            System.out.println("  Please enter a valid phone number (10-13 digits), e.g. 03001234567.");
        }
    }

    /** Asks a yes/no question. Returns true for "y" or "yes". */
    public static boolean askYesNo(String question) {
        String answer = readString(question + " (y/n): ").toLowerCase();
        return answer.equals("y") || answer.equals("yes");
    }
}
