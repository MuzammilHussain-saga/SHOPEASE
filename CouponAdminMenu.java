/**
 * Admin tools for discount coupons: list, create, switch on/off.
 */
public class CouponAdminMenu {

    private final Shop shop;

    public CouponAdminMenu(Shop shop) {
        this.shop = shop;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("Coupon management");
            System.out.println("  1. View all coupons");
            System.out.println("  2. Create a coupon");
            System.out.println("  3. Activate / deactivate a coupon");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: viewAll(); break;
                case 2: createCoupon(); break;
                case 3: toggleCoupon(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    private void viewAll() {
        Ui.title("All coupons");
        if (shop.getCoupons().isEmpty()) {
            Ui.info("No coupons yet.");
            return;
        }
        for (Coupon coupon : shop.getCoupons()) {
            System.out.println("  " + coupon);
        }
    }

    private void createCoupon() {
        Ui.title("Create coupon");
        String code = InputHelper.readString("  Coupon code (no spaces): ");
        int percent = InputHelper.readIntInRange("  Discount % (1-90): ", 1, 90);
        double minOrder = InputHelper.readDouble("  Minimum order amount (Rs.): ");
        double maxDiscount = InputHelper.readDouble("  Maximum discount amount (Rs.): ");

        if (code.isEmpty() || code.contains(" ")) {
            Ui.error("The code cannot be empty or contain spaces.");
        } else if (minOrder < 0 || maxDiscount <= 0) {
            Ui.error("Minimum order cannot be negative and maximum discount must be above 0.");
        } else if (!shop.addCoupon(code, percent, minOrder, maxDiscount)) {
            Ui.error("A coupon with that code already exists.");
        } else {
            Ui.success("Coupon " + code.toUpperCase() + " created.");
        }
    }

    private void toggleCoupon() {
        String code = InputHelper.readString("  Coupon code: ");
        Coupon coupon = shop.findCoupon(code);
        if (coupon == null) {
            Ui.error("No coupon with that code.");
            return;
        }
        coupon.setActive(!coupon.isActive());
        Ui.success(coupon.getCode() + " is now " + (coupon.isActive() ? "ACTIVE" : "INACTIVE") + ".");
    }
}
