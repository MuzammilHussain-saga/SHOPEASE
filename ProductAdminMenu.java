import java.util.ArrayList;

/**
 * Admin tools for products: add, edit, discount, restock, delete,
 * low stock alert and removing unwanted reviews.
 */
public class ProductAdminMenu {

    private final Shop shop;

    public ProductAdminMenu(Shop shop) {
        this.shop = shop;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("Product management");
            System.out.println("  1. View all products");
            System.out.println("  2. View product details & reviews");
            System.out.println("  3. Add new product");
            System.out.println("  4. Edit product details");
            System.out.println("  5. Set a discount");
            System.out.println("  6. Add stock (restock)");
            System.out.println("  7. Delete a product");
            System.out.println("  8. Low stock alert");
            System.out.println("  9. Delete a review");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: viewAll(); break;
                case 2: viewDetails(); break;
                case 3: addProduct(); break;
                case 4: editProduct(); break;
                case 5: setDiscount(); break;
                case 6: restock(); break;
                case 7: deleteProduct(); break;
                case 8: lowStock(); break;
                case 9: deleteReview(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    /** Asks for a product ID and returns the product, or null (after printing an error). */
    private Product askForProduct() {
        int id = InputHelper.readInt("  Product ID: ");
        Product product = shop.findProductById(id);
        if (product == null) {
            Ui.error("No product with that ID.");
        }
        return product;
    }

    private void viewAll() {
        Ui.title("All products");
        Ui.printProducts(shop.getProducts());
    }

    private void viewDetails() {
        Product product = askForProduct();
        if (product != null) {
            Ui.title("Product details");
            product.printDetails();
        }
    }

    private void addProduct() {
        Ui.title("Add new product");
        String name = InputHelper.readString("  Name: ");
        String brand = InputHelper.readString("  Brand: ");
        Ui.info("Existing categories: " + shop.getCategories());
        String category = shop.matchCategory(InputHelper.readString("  Category (existing or new): "));
        String description = InputHelper.readString("  Description: ");
        double price = InputHelper.readDouble("  Price (Rs.): ");
        int discount = InputHelper.readInt("  Discount % (0 for none): ");
        int stock = InputHelper.readInt("  Stock quantity: ");

        if (name.isEmpty() || brand.isEmpty() || category.isEmpty() || description.isEmpty()) {
            Ui.error("Name, brand, category and description cannot be empty.");
            return;
        }
        if (price <= 0 || stock < 0 || discount < 0 || discount > 90) {
            Ui.error("Price must be above 0, stock cannot be negative and discount must be 0-90%.");
            return;
        }

        Product product = shop.addProduct(name, brand, category, description, price, discount, stock);
        Ui.success("Product added with ID " + product.getId() + ".");
    }

    private void editProduct() {
        Product product = askForProduct();
        if (product == null) {
            return;
        }

        System.out.println(Product.tableHeader());
        System.out.println(product);
        System.out.println("  What do you want to change?");
        System.out.println("    1. Name");
        System.out.println("    2. Brand");
        System.out.println("    3. Category");
        System.out.println("    4. Description");
        System.out.println("    5. Price");
        System.out.println("    6. Stock quantity (set exact number)");
        int choice = InputHelper.readIntInRange("  Choose 1-6: ", 1, 6);

        if (choice <= 4) {
            String text = InputHelper.readString("  New value: ");
            if (text.isEmpty()) {
                Ui.error("The value cannot be empty.");
                return;
            }
            if (choice == 1) product.setName(text);
            if (choice == 2) product.setBrand(text);
            if (choice == 3) product.setCategory(shop.matchCategory(text));
            if (choice == 4) product.setDescription(text);
            Ui.success("Product updated.");
        } else if (choice == 5) {
            double price = InputHelper.readDouble("  New price (Rs.): ");
            if (price <= 0) {
                Ui.error("Price must be above 0.");
            } else {
                product.setPrice(price);
                Ui.success("Price updated.");
            }
        } else {
            int stock = InputHelper.readInt("  New stock quantity: ");
            if (stock < 0) {
                Ui.error("Stock cannot be negative.");
            } else {
                product.setStock(stock);
                Ui.success("Stock updated.");
            }
        }
    }

    private void setDiscount() {
        Product product = askForProduct();
        if (product == null) {
            return;
        }
        Ui.info(product.getName() + " - current discount: " + product.getDiscountPercent() + "%");
        int discount = InputHelper.readIntInRange("  New discount % (0 removes it, max 90): ", 0, 90);
        product.setDiscountPercent(discount);
        Ui.success("New price: " + Ui.money(product.getFinalPrice()));
    }

    private void restock() {
        Product product = askForProduct();
        if (product == null) {
            return;
        }
        int quantity = InputHelper.readInt("  How many pieces to add? ");
        if (quantity <= 0) {
            Ui.error("Please enter a number above 0.");
            return;
        }
        product.addStock(quantity);
        Ui.success(product.getName() + " now has " + product.getStock() + " in stock.");
    }

    private void deleteProduct() {
        Product product = askForProduct();
        if (product == null) {
            return;
        }
        if (InputHelper.askYesNo("  Delete \"" + product.getName() + "\"?")) {
            shop.deleteProduct(product.getId());
            Ui.success("Product deleted.");
        }
    }

    private void lowStock() {
        Ui.title("Low stock (" + Shop.LOW_STOCK_LIMIT + " or fewer)");
        Ui.printProducts(shop.getLowStockProducts());
    }

    private void deleteReview() {
        Product product = askForProduct();
        if (product == null) {
            return;
        }
        ArrayList<Review> reviews = product.getReviews();
        if (reviews.isEmpty()) {
            Ui.info("This product has no reviews.");
            return;
        }
        for (int i = 0; i < reviews.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + reviews.get(i));
        }
        int number = InputHelper.readInt("  Review number to delete (0 = cancel): ");
        if (number == 0) {
            return;
        }
        if (product.removeReview(number - 1)) {
            Ui.success("Review deleted.");
        } else {
            Ui.error("There is no review with that number.");
        }
    }
}
