import java.util.ArrayList;

/**
 * The main menu of a customer. Bigger jobs (browsing, cart, wishlist, orders,
 * profile) have their own menu class, so every file stays short and easy to read.
 */
public class CustomerMenu {

    private final Shop shop;
    private final Customer customer;

    public CustomerMenu(Shop shop, Customer customer) {
        this.shop = shop;
        this.customer = customer;
    }

    public void run() {
        Ui.success("Welcome, " + customer.getFullName() + "!");
        boolean running = true;

        while (running) {
            printMenu();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: new BrowseMenu(shop, customer).run(); break;
                case 2: viewProductById(); break;
                case 3: new CartMenu(shop, customer).run(); break;
                case 4: new WishlistMenu(shop, customer).run(); break;
                case 5: new OrderMenu(shop, customer).run(); break;
                case 6: reviewProduct(); break;
                case 7: new ProfileMenu(shop, customer).run(); break;
                case 0:
                    running = false;
                    Ui.success("Logged out. See you soon!");
                    break;
                default:
                    Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    private void printMenu() {
        Ui.title("Customer menu");
        System.out.println("  Cart: " + customer.getCart().getTotalQuantity() + " item(s)    Wishlist: "
                + customer.getWishlist().size() + " item(s)");
        Ui.line();
        System.out.println("  1. Browse & search products");
        System.out.println("  2. Open a product by ID");
        System.out.println("  3. My cart & checkout");
        System.out.println("  4. My wishlist");
        System.out.println("  5. My orders");
        System.out.println("  6. Rate & review a product");
        System.out.println("  7. My profile");
        System.out.println("  0. Logout");
        Ui.line();
    }

    private void viewProductById() {
        int id = InputHelper.readInt("  Enter product ID: ");
        Product product = shop.findProductById(id);
        if (product == null) {
            Ui.error("No product with that ID.");
            return;
        }
        ProductPage.open(shop, customer, product);
    }

    /** A customer can only review products from an order that was delivered. */
    private void reviewProduct() {
        Ui.title("Rate & review");
        ArrayList<Product> reviewable = shop.getReviewableProducts(customer.getUsername());
        if (reviewable.isEmpty()) {
            Ui.info("You can review a product once an order containing it has been delivered.");
            return;
        }

        Ui.info("Products from your delivered orders:");
        Ui.printProducts(reviewable);
        int id = InputHelper.readInt("  Product ID to review (0 = cancel): ");
        if (id == 0) {
            return;
        }

        Product product = null;
        for (Product p : reviewable) {
            if (p.getId() == id) {
                product = p;
            }
        }
        if (product == null) {
            Ui.error("Please pick an ID from the list above.");
            return;
        }

        if (product.hasReviewFrom(customer.getUsername())) {
            Ui.info("You already reviewed this product. Your new review will replace the old one.");
        }
        int rating = InputHelper.readIntInRange("  Rating (1 = poor, 5 = excellent): ", 1, 5);
        String comment = InputHelper.readString("  Write a short comment: ");
        if (comment.isEmpty()) {
            comment = "(no comment)";
        }

        product.addReview(new Review(customer.getUsername(), customer.getFullName(), rating, comment));
        Ui.success("Thank you! Your review has been posted.");
    }
}
