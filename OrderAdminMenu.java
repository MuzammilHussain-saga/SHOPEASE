import java.util.ArrayList;

/**
 * Admin tools for orders: list, filter by status, look up, and move
 * an order forward (Placed -> Shipped -> Delivered) or cancel it.
 */
public class OrderAdminMenu {

    private final Shop shop;

    public OrderAdminMenu(Shop shop) {
        this.shop = shop;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("Order management");
            System.out.println("  1. View all orders");
            System.out.println("  2. View orders by status");
            System.out.println("  3. Find an order by number");
            System.out.println("  4. Update order status");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: printOrders("All orders", shop.getOrders()); break;
                case 2: viewByStatus(); break;
                case 3: findOrder(); break;
                case 4: updateStatus(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    private void printOrders(String heading, ArrayList<Order> list) {
        Ui.title(heading);
        if (list.isEmpty()) {
            Ui.info("No orders found.");
            return;
        }
        for (Order order : list) {
            System.out.println(order.getSummaryLine(true));
        }
        Ui.info(list.size() + " order(s). Use \"Find an order\" to see full details.");
    }

    private void viewByStatus() {
        System.out.println("  1. Placed");
        System.out.println("  2. Shipped");
        System.out.println("  3. Delivered");
        System.out.println("  4. Cancelled");
        int choice = InputHelper.readIntInRange("  Choose 1-4: ", 1, 4);
        String[] statuses = {"", Order.PLACED, Order.SHIPPED, Order.DELIVERED, Order.CANCELLED};
        printOrders(statuses[choice] + " orders", shop.getOrdersWithStatus(statuses[choice]));
    }

    private void findOrder() {
        int id = InputHelper.readInt("  Order number: ");
        Order order = shop.findOrder(id);
        if (order == null) {
            Ui.error("No order with that number.");
        } else {
            order.display();
        }
    }

    private void updateStatus() {
        int id = InputHelper.readInt("  Order number: ");
        Order order = shop.findOrder(id);
        if (order == null) {
            Ui.error("No order with that number.");
            return;
        }

        String current = order.getStatus();
        if (current.equals(Order.DELIVERED) || current.equals(Order.CANCELLED)) {
            Ui.error("This order is already " + current + " and cannot be changed.");
            return;
        }

        // The next step depends on where the order is now.
        String next = current.equals(Order.PLACED) ? Order.SHIPPED : Order.DELIVERED;
        System.out.println("  Current status: " + current);
        System.out.println("    1. Mark as " + next);
        System.out.println("    2. Cancel order (stock is returned)");
        int choice = InputHelper.readIntInRange("  Choose 1-2: ", 1, 2);

        if (choice == 1) {
            order.setStatus(next);
            Ui.success("Order #" + id + " is now " + next + ".");
        } else {
            shop.cancelOrder(order);
            Ui.success("Order #" + id + " cancelled and stock returned.");
        }
    }
}
