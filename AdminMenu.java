/**
 * The main menu of the shop admin. Each area (products, orders, customers,
 * coupons, reports) has its own menu class.
 */
public class AdminMenu {

    private final Shop shop;
    private final Admin admin;

    public AdminMenu(Shop shop, Admin admin) {
        this.shop = shop;
        this.admin = admin;
    }

    public void run() {
        Ui.success("Welcome, " + admin.getFullName() + " (Admin)");
        boolean running = true;

        while (running) {
            printMenu();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: new ProductAdminMenu(shop).run(); break;
                case 2: new OrderAdminMenu(shop).run(); break;
                case 3: new CustomerAdminMenu(shop).run(); break;
                case 4: new CouponAdminMenu(shop).run(); break;
                case 5: new ReportMenu(shop).run(); break;
                case 6: changePassword(); break;
                case 0:
                    running = false;
                    Ui.success("Logged out.");
                    break;
                default:
                    Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    private void printMenu() {
        Ui.title("Admin menu");
        System.out.println("  Orders waiting to be shipped: " + shop.countOrdersWithStatus(Order.PLACED)
                + "    Low stock products: " + shop.getLowStockProducts().size());
        Ui.line();
        System.out.println("  1. Product management");
        System.out.println("  2. Order management");
        System.out.println("  3. Customer management");
        System.out.println("  4. Coupon management");
        System.out.println("  5. Reports");
        System.out.println("  6. Change my password");
        System.out.println("  0. Logout");
        Ui.line();
    }

    private void changePassword() {
        String oldPassword = InputHelper.readString("  Current password: ");
        String newPassword = InputHelper.readString("  New password (min 4 characters): ");
        if (newPassword.length() < 4) {
            Ui.error("The new password is too short.");
        } else if (admin.changePassword(oldPassword, newPassword)) {
            Ui.success("Password changed.");
        } else {
            Ui.error("Your current password is wrong.");
        }
    }
}
