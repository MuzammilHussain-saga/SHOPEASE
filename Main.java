/**
 * Starting point of the program: the login / register screen.
 * After login, user.showMenu() opens the right menu automatically
 * (CustomerMenu for a Customer, AdminMenu for an Admin).
 * The shop is loaded from the save file at start and saved again
 * every time someone logs out or the program exits.
 */
public class Main {

    public static void main(String[] args) {
        Shop shop = DataStore.load();
        boolean running = true;

        System.out.println("===============================================================");
        System.out.println("                    SHOPEASE ONLINE STORE");
        System.out.println("===============================================================");
        System.out.println("  Demo logins ->  admin / admin123   |   ali / 1234");

        while (running) {
            Ui.title("Main menu");
            System.out.println("  1. Login");
            System.out.println("  2. Register as new customer");
            System.out.println("  3. Exit");
            Ui.line();

            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: login(shop); break;
                case 2: register(shop); break;
                case 3:
                    running = false;
                    DataStore.save(shop);
                    System.out.println("  Thank you for visiting ShopEase. Goodbye!");
                    break;
                default:
                    Ui.error("Invalid choice. Please enter 1, 2 or 3.");
            }
        }
    }

    private static void login(Shop shop) {
        Ui.title("Login");
        // The user gets 3 attempts before going back to the main menu.
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = InputHelper.readString("  Username: ");
            String password = InputHelper.readString("  Password: ");

            User user = shop.login(username, password);
            if (user != null) {
                user.showMenu(shop);       // polymorphism: Customer and Admin open their own menu
                DataStore.save(shop);
                return;
            }
            Ui.error("Wrong username or password. (attempt " + attempt + " of 3)");
        }
    }

    private static void register(Shop shop) {
        Ui.title("Register");
        String fullName = InputHelper.readString("  Full name: ");
        String username = InputHelper.readString("  Choose a username: ");
        String password = InputHelper.readString("  Choose a password (min 4 characters): ");
        String confirm = InputHelper.readString("  Type the password again: ");

        if (fullName.isEmpty() || username.isEmpty()) {
            Ui.error("Name and username cannot be empty.");
            return;
        }
        if (password.length() < 4) {
            Ui.error("Password is too short.");
            return;
        }
        if (!password.equals(confirm)) {
            Ui.error("The two passwords do not match.");
            return;
        }
        if (shop.isUsernameTaken(username)) {
            Ui.error("That username is already taken. Try another one.");
            return;
        }

        Customer customer = shop.registerCustomer(username, password, fullName);
        Ui.success("Account created!");
        customer.showMenu(shop);
        DataStore.save(shop);
    }
}
