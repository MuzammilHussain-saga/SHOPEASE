import java.util.ArrayList;

/**
 * Admin reports: sales summary, best sellers, top rated, sales by category
 * and an inventory overview.
 */
public class ReportMenu {

    private final Shop shop;

    public ReportMenu(Shop shop) {
        this.shop = shop;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("Reports");
            System.out.println("  1. Sales summary");
            System.out.println("  2. Best selling products");
            System.out.println("  3. Top rated products");
            System.out.println("  4. Sales by category");
            System.out.println("  5. Inventory overview");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: salesSummary(); break;
                case 2: showProducts("Best selling products", shop.getTopSellers(5)); break;
                case 3: showProducts("Top rated products", shop.getTopRated(5)); break;
                case 4: salesByCategory(); break;
                case 5: inventoryOverview(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    private void salesSummary() {
        Ui.title("Sales summary");
        int totalOrders = shop.getOrders().size();
        int validOrders = totalOrders - shop.countOrdersWithStatus(Order.CANCELLED);
        double revenue = shop.getTotalRevenue();

        System.out.println("  Total orders      : " + totalOrders);
        System.out.println("    Placed          : " + shop.countOrdersWithStatus(Order.PLACED));
        System.out.println("    Shipped         : " + shop.countOrdersWithStatus(Order.SHIPPED));
        System.out.println("    Delivered       : " + shop.countOrdersWithStatus(Order.DELIVERED));
        System.out.println("    Cancelled       : " + shop.countOrdersWithStatus(Order.CANCELLED));
        Ui.line();
        System.out.println("  Revenue (not cancelled, incl. delivery): " + Ui.money(revenue));
        System.out.println("  Delivery fees collected               : " + Ui.money(shop.getTotalDeliveryFees()));
        System.out.println("  Coupon discounts given                : " + Ui.money(shop.getTotalDiscountsGiven()));
        double average = (validOrders == 0) ? 0 : revenue / validOrders;
        System.out.println("  Average order value                   : " + Ui.money(average));
    }

    private void showProducts(String heading, ArrayList<Product> list) {
        Ui.title(heading);
        if (list.isEmpty()) {
            Ui.info("Nothing to show yet.");
            return;
        }
        System.out.println(String.format("  %-4s %-27s %-6s %s", "ID", "Name", "Sold", "Rating"));
        for (Product p : list) {
            System.out.println(String.format("  %-4d %-27s %-6d %s", p.getId(), Ui.cut(p.getName(), 27),
                    p.getSoldCount(), Ui.ratingText(p.getAverageRating(), p.getReviews().size())));
        }
    }

    private void salesByCategory() {
        Ui.title("Sales by category (before coupons)");
        for (String category : shop.getCategories()) {
            System.out.println(String.format("  %-20s %s", category, Ui.money(shop.getSalesForCategory(category))));
        }
    }

    private void inventoryOverview() {
        Ui.title("Inventory overview");
        System.out.println("  Products listed   : " + shop.getProducts().size());
        System.out.println("  Units in stock    : " + shop.getTotalStockUnits());
        System.out.println("  Stock value       : " + Ui.money(shop.getStockValue()) + " (at selling prices)");
        System.out.println("  Out of stock      : " + shop.countOutOfStock() + " product(s)");
        System.out.println("  Low stock (<= " + Shop.LOW_STOCK_LIMIT + ")  : " + shop.getLowStockProducts().size() + " product(s)");
    }
}
