import java.util.ArrayList;

/**
 * Finding products: list all, search, categories, price filter, sorting and deals.
 * After every list the customer can open a product by typing its ID.
 */
public class BrowseMenu {

    private final Shop shop;
    private final Customer customer;

    public BrowseMenu(Shop shop, Customer customer) {
        this.shop = shop;
        this.customer = customer;
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("Browse & search");
            System.out.println("  1. All products");
            System.out.println("  2. Search by keyword (name, brand, category...)");
            System.out.println("  3. Browse by category");
            System.out.println("  4. Filter by price range");
            System.out.println("  5. Sort products");
            System.out.println("  6. Hot deals (discounted items)");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: showList("All products", shop.getProducts()); break;
                case 2: search(); break;
                case 3: browseByCategory(); break;
                case 4: filterByPrice(); break;
                case 5: sort(); break;
                case 6: showList("Hot deals", shop.getDiscountedProducts()); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    /** Prints a product table, then lets the customer open one of the products. */
    private void showList(String heading, ArrayList<Product> list) {
        Ui.title(heading);
        Ui.printProducts(list);
        if (list.isEmpty()) {
            return;
        }

        int id = InputHelper.readInt("  Enter a product ID to open it (0 = back): ");
        if (id == 0) {
            return;
        }
        Product product = shop.findProductById(id);
        if (product == null) {
            Ui.error("No product with that ID.");
        } else {
            ProductPage.open(shop, customer, product);
        }
    }

    private void search() {
        String keyword = InputHelper.readString("  Search for: ");
        if (keyword.isEmpty()) {
            Ui.error("Please type something to search for.");
            return;
        }
        showList("Results for \"" + keyword + "\"", shop.searchProducts(keyword));
    }

    private void browseByCategory() {
        ArrayList<String> categories = shop.getCategories();
        Ui.title("Categories");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + categories.get(i));
        }
        int choice = InputHelper.readInt("  Pick a category number (0 = back): ");
        if (choice == 0) {
            return;
        }
        if (choice < 1 || choice > categories.size()) {
            Ui.error("That category does not exist.");
            return;
        }
        String category = categories.get(choice - 1);
        showList(category, shop.getProductsByCategory(category));
    }

    private void filterByPrice() {
        double min = InputHelper.readDouble("  Minimum price (Rs.): ");
        double max = InputHelper.readDouble("  Maximum price (Rs.): ");
        if (min > max) {
            Ui.error("The minimum cannot be higher than the maximum.");
            return;
        }
        showList("Products from " + Ui.money(min) + " to " + Ui.money(max),
                shop.getProductsInPriceRange(min, max));
    }

    private void sort() {
        Ui.title("Sort products");
        System.out.println("  1. Price: low to high");
        System.out.println("  2. Price: high to low");
        System.out.println("  3. Top rated first");
        System.out.println("  4. Best selling first");
        int mode = InputHelper.readIntInRange("  Choose 1-4: ", 1, 4);

        String[] names = {"", "Price: low to high", "Price: high to low", "Top rated", "Best selling"};
        showList("Sorted - " + names[mode], shop.getSortedProducts(mode));
    }
}
