import java.util.ArrayList;

/**
 * A customer's orders: list, track, cancel and buy again.
 */
public class OrderMenu {

    private final Shop shop;
    private final Customer customer;

    public OrderMenu(Shop shop, Customer customer) {
        this.shop = shop;
        this.customer = customer;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("My orders");
            System.out.println("  1. View my orders");
            System.out.println("  2. Order details & tracking");
            System.out.println("  3. Cancel an order");
            System.out.println("  4. Buy the same items again");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: listOrders(); break;
                case 2: showOrderDetails(); break;
                case 3: cancelOrder(); break;
                case 4: buyAgain(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    /** Prints one line per order. Returns false if the customer has no orders. */
    private boolean listOrders() {
        Ui.title("Your orders");
        ArrayList<Order> myOrders = shop.getOrdersOf(customer.getUsername());
        if (myOrders.isEmpty()) {
            Ui.info("You have not placed any orders yet.");
            return false;
        }
        for (Order order : myOrders) {
            System.out.println(order.getSummaryLine(false));
        }
        return true;
    }

    /** Asks for an order number and returns it only if it belongs to this customer. */
    private Order askForMyOrder() {
        int id = InputHelper.readInt("  Order number: ");
        Order order = shop.findOrder(id);
        if (order == null || !order.getCustomerUsername().equals(customer.getUsername())) {
            Ui.error("You have no order with that number.");
            return null;
        }
        return order;
    }

    private void showOrderDetails() {
        if (!listOrders()) {
            return;
        }
        Order order = askForMyOrder();
        if (order != null) {
            order.display();
        }
    }

    private void cancelOrder() {
        if (!listOrders()) {
            return;
        }
        Order order = askForMyOrder();
        if (order == null) {
            return;
        }
        if (!order.getStatus().equals(Order.PLACED)) {
            Ui.error("Only orders that are still \"Placed\" can be cancelled (this one is "
                    + order.getStatus() + ").");
            return;
        }
        if (InputHelper.askYesNo("  Really cancel order #" + order.getId() + "?")) {
            shop.cancelOrder(order);
            Ui.success("Order #" + order.getId() + " cancelled.");
        }
    }

    /** Puts the items of an old order back into the cart (as far as they are in stock). */
    private void buyAgain() {
        if (!listOrders()) {
            return;
        }
        Order order = askForMyOrder();
        if (order == null) {
            return;
        }

        int added = 0;
        for (OrderItem item : order.getItems()) {
            Product product = shop.findProductById(item.getProductId());
            if (product == null) {
                Ui.info("Skipped an item that is no longer sold.");
                continue;
            }
            String problem = shop.addToCart(customer, product, item.getQuantity());
            if (problem != null) {
                Ui.info("Skipped " + product.getName() + ": " + problem);
            } else {
                added++;
            }
        }
        Ui.success(added + " item(s) added to your cart. Go to My cart & checkout to order.");
    }
}
