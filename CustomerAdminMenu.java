import java.util.ArrayList;

/**
 * Admin tools for customers: list, see one customer's details and orders,
 * and reset a forgotten password.
 */
public class CustomerAdminMenu {

    private final Shop shop;

    public CustomerAdminMenu(Shop shop) {
        this.shop = shop;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("Customer management");
            System.out.println("  1. View all customers");
            System.out.println("  2. Customer details & orders");
            System.out.println("  3. Reset a customer's password");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: viewAll(); break;
                case 2: viewDetails(); break;
                case 3: resetPassword(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    private void viewAll() {
        Ui.title("Customers");
        ArrayList<Customer> customers = shop.getCustomers();
        if (customers.isEmpty()) {
            Ui.info("No customers registered.");
            return;
        }
        System.out.println(String.format("  %-12s %-20s %-8s %s", "Username", "Name", "Orders", "Total spent"));
        for (Customer c : customers) {
            System.out.println(String.format("  %-12s %-20s %-8d %s", c.getUsername(),
                    Ui.cut(c.getFullName(), 20), shop.getOrdersOf(c.getUsername()).size(),
                    Ui.money(shop.getTotalSpentBy(c.getUsername()))));
        }
    }

    private Customer askForCustomer() {
        String username = InputHelper.readString("  Customer username: ");
        Customer customer = shop.findCustomer(username);
        if (customer == null) {
            Ui.error("No customer with that username.");
        }
        return customer;
    }

    private void viewDetails() {
        Customer customer = askForCustomer();
        if (customer == null) {
            return;
        }
        Ui.title("Customer details");
        System.out.println("  Name    : " + customer.getFullName());
        System.out.println("  Username: " + customer.getUsername());
        System.out.println("  Phone   : " + (customer.getPhone().isEmpty() ? "(not saved)" : customer.getPhone()));
        System.out.println("  Address : " + (customer.getAddress().isEmpty() ? "(not saved)" : customer.getAddress()));
        System.out.println("  Spent   : " + Ui.money(shop.getTotalSpentBy(customer.getUsername())));
        Ui.line();

        ArrayList<Order> orders = shop.getOrdersOf(customer.getUsername());
        if (orders.isEmpty()) {
            Ui.info("This customer has no orders yet.");
        } else {
            for (Order order : orders) {
                System.out.println(order.getSummaryLine(false));
            }
        }
    }

    private void resetPassword() {
        Customer customer = askForCustomer();
        if (customer == null) {
            return;
        }
        String newPassword = InputHelper.readString("  New password for " + customer.getUsername() + " (min 4 characters): ");
        if (newPassword.length() < 4) {
            Ui.error("The password is too short.");
            return;
        }
        customer.resetPassword(newPassword);
        Ui.success("Password reset. Tell the customer their new password.");
    }
}
