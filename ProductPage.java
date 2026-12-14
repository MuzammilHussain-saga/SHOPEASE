/**
 * The page of one product, as a customer sees it.
 * Shows all details and lets the customer add it to the cart or wishlist.
 */
public class ProductPage {

    public static void open(Shop shop, Customer customer, Product product) {
        boolean open = true;

        while (open) {
            Ui.title("Product details");
            product.printDetails();
            Ui.line();
            System.out.println("  1. Add to cart");
            System.out.println("  2. Add to wishlist");
            System.out.println("  0. Back");
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1:
                    addToCart(shop, customer, product);
                    break;
                case 2:
                    if (customer.addToWishlist(product.getId())) {
                        Ui.success(product.getName() + " added to your wishlist.");
                    } else {
                        Ui.info("It is already in your wishlist.");
                    }
                    break;
                case 0:
                    open = false;
                    break;
                default:
                    Ui.error("Invalid choice.");
            }
        }
    }

    private static void addToCart(Shop shop, Customer customer, Product product) {
        if (product.getStock() == 0) {
            Ui.error("Sorry, this product is out of stock.");
            return;
        }
        int quantity = InputHelper.readInt("  Quantity: ");
        String problem = shop.addToCart(customer, product, quantity);
        if (problem != null) {
            Ui.error(problem);
        } else {
            Ui.success(quantity + " x " + product.getName() + " added to your cart.");
        }
    }
}
