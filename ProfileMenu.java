/**
 * A customer's profile: saved phone, saved address and password.
 */
public class ProfileMenu {

    private final Customer customer;

    public ProfileMenu(Shop shop, Customer customer) {
        this.customer = customer;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("My profile");
            System.out.println("  1. View my details");
            System.out.println("  2. Change phone number");
            System.out.println("  3. Change delivery address");
            System.out.println("  4. Change password");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: showDetails(); break;
                case 2: changePhone(); break;
                case 3: changeAddress(); break;
                case 4: changePassword(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    private void showDetails() {
        Ui.title("Your details");
        System.out.println("  Name    : " + customer.getFullName());
        System.out.println("  Username: " + customer.getUsername());
        System.out.println("  Phone   : " + (customer.getPhone().isEmpty() ? "(not saved)" : customer.getPhone()));
        System.out.println("  Address : " + (customer.getAddress().isEmpty() ? "(not saved)" : customer.getAddress()));
    }

    private void changePhone() {
        customer.setPhone(InputHelper.readPhone("  New phone number: "));
        Ui.success("Phone number saved.");
    }

    private void changeAddress() {
        String address = InputHelper.readString("  New delivery address: ");
        if (address.isEmpty()) {
            Ui.error("Address cannot be empty.");
            return;
        }
        customer.setAddress(address);
        Ui.success("Address saved.");
    }

    private void changePassword() {
        String oldPassword = InputHelper.readString("  Current password: ");
        String newPassword = InputHelper.readString("  New password (min 4 characters): ");
        if (newPassword.length() < 4) {
            Ui.error("The new password is too short.");
        } else if (customer.changePassword(oldPassword, newPassword)) {
            Ui.success("Password changed.");
        } else {
            Ui.error("Your current password is wrong.");
        }
    }
}
