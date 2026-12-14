import java.util.ArrayList;

/**
 * The wishlist: products the customer wants to remember for later.
 */
public class WishlistMenu {

    private final Shop shop;
    private final Customer customer;

    public WishlistMenu(Shop shop, Customer customer) {
        this.shop = shop;
        this.customer = customer;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("My wishlist");
            System.out.println("  1. View wishlist");
            System.out.println("  2. Add a product (by ID)");
            System.out.println("  3. Remove a product");
            System.out.println("  4. Move a product to my cart");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: viewWishlist(); break;
                case 2: addProduct(); break;
                case 3: removeProduct(); break;
                case 4: moveToCart(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    /** Looks up the products for the saved IDs (and drops products the admin deleted). */
    private ArrayList<Product> getWishlistProducts() {
        ArrayList<Product> list = new ArrayList<>();
        for (int id : new ArrayList<>(customer.getWishlist())) {
            Product product = shop.findProductById(id);
            if (product == null) {
                customer.removeFromWishlist(id);
            } else {
                list.add(product);
            }
        }
        return list;
    }

    private void viewWishlist() {
        Ui.title("Your wishlist");
        ArrayList<Product> list = getWishlistProducts();
        if (list.isEmpty()) {
            Ui.info("Your wishlist is empty. Open a product and choose \"Add to wishlist\".");
        } else {
            Ui.printProducts(list);
        }
    }

    private void addProduct() {
        int id = InputHelper.readInt("  Product ID to add: ");
        Product product = shop.findProductById(id);
        if (product == null) {
            Ui.error("No product with that ID.");
        } else if (customer.addToWishlist(id)) {
            Ui.success(product.getName() + " added to your wishlist.");
        } else {
            Ui.info("It is already in your wishlist.");
        }
    }

    private void removeProduct() {
        viewWishlist();
        if (customer.getWishlist().isEmpty()) {
            return;
        }
        int id = InputHelper.readInt("  Product ID to remove: ");
        if (customer.removeFromWishlist(id)) {
            Ui.success("Removed from your wishlist.");
        } else {
            Ui.error("That product is not in your wishlist.");
        }
    }

    private void moveToCart() {
        viewWishlist();
        if (customer.getWishlist().isEmpty()) {
            return;
        }
        int id = InputHelper.readInt("  Product ID to move to your cart: ");
        Product product = shop.findProductById(id);
        if (product == null || !customer.getWishlist().contains(id)) {
            Ui.error("That product is not in your wishlist.");
            return;
        }

        int quantity = InputHelper.readInt("  Quantity: ");
        String problem = shop.addToCart(customer, product, quantity);
        if (problem != null) {
            Ui.error(problem);
        } else {
            customer.removeFromWishlist(id);
            Ui.success(quantity + " x " + product.getName() + " moved to your cart.");
        }
    }
}
