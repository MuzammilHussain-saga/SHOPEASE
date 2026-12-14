import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * The "database" of the shop: it keeps all products, users, orders and
 * coupons in lists and has the methods to find, add, change and remove them.
 * The menu classes only talk to the user; all the real shop logic lives here.
 */
public final class Shop implements Serializable {

    public static final int LOW_STOCK_LIMIT = 5;
    public static final double DELIVERY_FEE = 200;
    public static final double FREE_DELIVERY_ABOVE = 5000;

    private final ArrayList<Product> products = new ArrayList<>();
    private final ArrayList<User> users = new ArrayList<>();
    private final ArrayList<Order> orders = new ArrayList<>();
    private final ArrayList<Coupon> coupons = new ArrayList<>();
    private int nextProductId = 1;
    private int nextOrderId = 1001;

    public Shop() {
        loadSampleData();
    }

    /** Starting data so the app is not empty on the first run. */
    private void loadSampleData() {
        users.add(new Admin("admin", "admin123", "Store Manager"));
        users.add(new Customer("ali", "1234", "Ali Khan"));

        coupons.add(new Coupon("WELCOME10", 10, 1000, 500));
        coupons.add(new Coupon("SAVE20", 20, 10000, 5000));
        Coupon expired = new Coupon("OLDDEAL50", 50, 500, 2000);
        expired.setActive(false);
        coupons.add(expired);

        // name, brand, category, description, price, discount %, stock

        // ----- Electronics -----
        addProduct("Samsung Galaxy A15", "Samsung", "Electronics",
                "6.5-inch AMOLED display, 128GB storage, 6GB RAM, 50MP camera and a 5000mAh battery.",
                52999, 10, 10);
        addProduct("Redmi Note 13", "Xiaomi", "Electronics",
                "6.67-inch display, 108MP camera, 8GB RAM, 128GB storage and 33W fast charging.",
                49999, 5, 12);
        addProduct("Wireless Earbuds Pro", "QCY", "Electronics",
                "Bluetooth 5.3 earbuds with noise reduction and 30 hours of battery with the charging case.",
                3499, 20, 25);
        addProduct("Bluetooth Speaker Go 3", "JBL", "Electronics",
                "Small waterproof speaker with strong sound and 5 hours of playtime.",
                4999, 0, 3);
        addProduct("Smart Watch Active", "Haylou", "Electronics",
                "1.69-inch screen, heart-rate monitor, 14-day battery life and IP68 water resistance.",
                7999, 25, 15);
        addProduct("Laptop 15s Core i5", "HP", "Electronics",
                "15.6-inch Full HD display, Intel Core i5, 8GB RAM, 512GB SSD and Windows 11.",
                139999, 7, 5);
        addProduct("Wireless Mouse M185", "Logitech", "Electronics",
                "Compact wireless mouse with a nano receiver and 12 months of battery life.",
                1799, 0, 40);
        addProduct("Power Bank 20000mAh", "Anker", "Electronics",
                "Fast-charging power bank with dual USB ports. Charges a phone about 4 times.",
                6499, 15, 18);

        // ----- Fashion -----
        addProduct("Men's Cotton Kurta", "Bonanza", "Fashion",
                "Soft summer cotton kurta in regular fit. Available in white and sky blue.",
                2499, 10, 40);
        addProduct("Women's Lawn Suit 3-Piece", "Sapphire", "Fashion",
                "Printed lawn shirt with dyed trouser and chiffon dupatta. Unstitched.",
                3999, 15, 30);
        addProduct("Running Shoes Runner X", "Bata", "Fashion",
                "Lightweight, breathable running shoes with a cushioned sole and strong grip.",
                5999, 10, 15);
        addProduct("Men's Leather Wallet", "Urban Craft", "Fashion",
                "Genuine leather bifold wallet with 6 card slots and a coin pocket.",
                1499, 0, 35);
        addProduct("Women's Handbag", "Urban Craft", "Fashion",
                "Spacious faux-leather handbag with zip closure and an adjustable shoulder strap.",
                4299, 20, 12);
        addProduct("Kids Denim Jacket", "Little Star", "Fashion",
                "Warm and comfortable denim jacket for kids aged 4 to 8 years.",
                2199, 0, 22);

        // ----- Home & Kitchen -----
        addProduct("Non-Stick Fry Pan 28cm", "HomeChef", "Home & Kitchen",
                "Heavy-base non-stick fry pan with a heat-resistant handle. Works on gas and electric stoves.",
                1899, 10, 20);
        addProduct("Electric Kettle 1.8L", "Westpoint", "Home & Kitchen",
                "Stainless steel electric kettle with auto shut-off and boil-dry protection.",
                3299, 0, 12);
        addProduct("Air Fryer 4L", "Philips", "Home & Kitchen",
                "Cook crispy food with little or no oil. Digital touch screen and 8 cooking presets.",
                22999, 12, 6);
        addProduct("Cotton Bed Sheet King Size", "ComfortNest", "Home & Kitchen",
                "Soft 100% cotton king size bed sheet with 2 pillow covers. Colour-fast and easy to wash.",
                2799, 25, 18);
        addProduct("LED Desk Lamp", "BrightLite", "Home & Kitchen",
                "Rechargeable desk lamp with 3 brightness levels and a flexible neck. Good for studying.",
                1599, 0, 30);

        // ----- Beauty & Health -----
        addProduct("Oil-Free Face Wash 150ml", "Neutrogena", "Beauty & Health",
                "Gentle daily face wash that removes oil and dirt without drying the skin.",
                1250, 10, 50);
        addProduct("Sunscreen SPF 50", "Neutrogena", "Beauty & Health",
                "Lightweight, non-greasy sunscreen with SPF 50 protection. Suitable for all skin types.",
                2450, 0, 20);
        addProduct("Hair Dryer 2000W", "Remington", "Beauty & Health",
                "Powerful hair dryer with 3 heat settings, a cool shot button and a diffuser.",
                3999, 15, 14);
        addProduct("Oud Perfume 100ml", "Aroma Luxe", "Beauty & Health",
                "Long-lasting oud fragrance with warm woody notes. Unisex.",
                5499, 20, 10);

        // ----- Grocery -----
        addProduct("Basmati Rice 5kg", "Guard", "Grocery",
                "Premium long-grain basmati rice. Aged for rich aroma and fluffy cooking.",
                1650, 0, 100);
        addProduct("Extra Virgin Olive Oil 500ml", "Borges", "Grocery",
                "Cold-pressed extra virgin olive oil, perfect for salads and light cooking.",
                1450, 0, 0);
        addProduct("Green Tea 100 Bags", "Lipton", "Grocery",
                "Refreshing green tea bags in a pack of 100.",
                650, 5, 60);

        // ----- Sports -----
        addProduct("Yoga Mat 6mm", "FitPro", "Sports",
                "Non-slip, extra-thick 6mm yoga mat with a carry strap.",
                1499, 10, 25);
        addProduct("Football Size 5", "Forward Sports", "Sports",
                "Hand-stitched match football, Sialkot made. Size 5.",
                2499, 0, 15);
        addProduct("Badminton Racket Set", "Yonex", "Sports",
                "Set of 2 graphite rackets with 3 shuttlecocks and a carry bag.",
                3499, 10, 12);

        // ----- Books -----
        addProduct("Java: The Complete Reference", "McGraw-Hill", "Books",
                "Complete guide to Java by Herbert Schildt. Covers OOP, collections, streams and more.",
                4500, 10, 8);
        addProduct("Atomic Habits", "Penguin", "Books",
                "James Clear explains how tiny daily changes build remarkable results.",
                1800, 0, 20);
        addProduct("Data Structures in Java", "Pearson", "Books",
                "Clear explanations of lists, stacks, queues, trees and graphs with Java examples.",
                3200, 5, 10);

        // Sample reviews so the ratings are not empty (product id, username, name, rating, comment, days ago)
        addSampleReview(1, "hina", "Hina Raza", 5, "Great phone for the price. Battery easily lasts a full day.", 20);
        addSampleReview(1, "usman", "Usman Tariq", 4, "Smooth display and decent camera in daylight.", 9);
        addSampleReview(3, "zara", "Zara Malik", 4, "Good sound and comfortable fit. Case could be smaller.", 15);
        addSampleReview(3, "hina", "Hina Raza", 5, "Excellent value. Connects instantly.", 6);
        addSampleReview(6, "usman", "Usman Tariq", 5, "Fast laptop for university work. Highly recommended.", 30);
        addSampleReview(9, "zara", "Zara Malik", 4, "Soft fabric and true to size.", 12);
        addSampleReview(11, "hina", "Hina Raza", 5, "Very light and comfortable for jogging.", 5);
        addSampleReview(11, "usman", "Usman Tariq", 3, "Good shoes but the colour is slightly different from the photo.", 3);
        addSampleReview(17, "zara", "Zara Malik", 5, "Food comes out crispy with almost no oil.", 18);
        addSampleReview(30, "usman", "Usman Tariq", 5, "The best Java book for beginners and experts.", 25);
        addSampleReview(30, "hina", "Hina Raza", 4, "Very detailed, a bit heavy to carry.", 14);
        addSampleReview(31, "zara", "Zara Malik", 5, "Simple ideas, big impact. Loved it.", 8);
    }

    private void addSampleReview(int productId, String username, String name, int rating,
                                 String comment, int daysAgo) {
        Product p = findProductById(productId);
        p.addReview(new Review(username, name, rating, comment, LocalDate.now().minusDays(daysAgo)));
    }

    // ---------------------------------------------------------------
    // Products
    // ---------------------------------------------------------------

    public Product addProduct(String name, String brand, String category, String description,
                              double price, int discountPercent, int stock) {
        Product product = new Product(nextProductId++, name, brand, category, description,
                price, discountPercent, stock);
        products.add(product);
        return product;
    }

    public ArrayList<Product> getProducts() { return products; }

    public Product findProductById(int id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;   // not found
    }

    /** Finds products whose name, brand, category or description contains the keyword. */
    public ArrayList<Product> searchProducts(String keyword) {
        String key = keyword.toLowerCase();
        ArrayList<Product> results = new ArrayList<>();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(key)
                    || p.getBrand().toLowerCase().contains(key)
                    || p.getCategory().toLowerCase().contains(key)
                    || p.getDescription().toLowerCase().contains(key)) {
                results.add(p);
            }
        }
        return results;
    }

    public ArrayList<Product> getProductsByCategory(String category) {
        ArrayList<Product> results = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory().equalsIgnoreCase(category)) {
                results.add(p);
            }
        }
        return results;
    }

    /** Every category name once (no duplicates). */
    public ArrayList<String> getCategories() {
        ArrayList<String> categories = new ArrayList<>();
        for (Product p : products) {
            boolean alreadyListed = false;
            for (String c : categories) {
                if (c.equalsIgnoreCase(p.getCategory())) {
                    alreadyListed = true;
                }
            }
            if (!alreadyListed) {
                categories.add(p.getCategory());
            }
        }
        return categories;
    }

    /** If the category already exists (any upper/lower case), returns the existing spelling. */
    public String matchCategory(String input) {
        for (String c : getCategories()) {
            if (c.equalsIgnoreCase(input)) {
                return c;
            }
        }
        return input;
    }

    /** Products whose price after discount is between min and max. */
    public ArrayList<Product> getProductsInPriceRange(double min, double max) {
        ArrayList<Product> results = new ArrayList<>();
        for (Product p : products) {
            if (p.getFinalPrice() >= min && p.getFinalPrice() <= max) {
                results.add(p);
            }
        }
        return results;
    }

    public ArrayList<Product> getDiscountedProducts() {
        ArrayList<Product> results = new ArrayList<>();
        for (Product p : products) {
            if (p.getDiscountPercent() > 0) {
                results.add(p);
            }
        }
        return results;
    }

    /** Sort modes: 1 = price low to high, 2 = price high to low, 3 = top rated, 4 = best selling. */
    public ArrayList<Product> getSortedProducts(int mode) {
        ArrayList<Product> sorted = new ArrayList<>(products);
        switch (mode) {
            case 1:
                sorted.sort(Comparator.comparingDouble(Product::getFinalPrice));
                break;
            case 2:
                sorted.sort(Comparator.comparingDouble(Product::getFinalPrice).reversed());
                break;
            case 3:
                sorted.sort(Comparator.comparingDouble(Product::getAverageRating).reversed());
                break;
            case 4:
                sorted.sort(Comparator.comparingInt(Product::getSoldCount).reversed());
                break;
            default:
                break;
        }
        return sorted;
    }

    /** The best selling products (only those that sold at least one piece). */
    public ArrayList<Product> getTopSellers(int count) {
        ArrayList<Product> top = new ArrayList<>();
        for (Product p : getSortedProducts(4)) {
            if (p.getSoldCount() > 0 && top.size() < count) {
                top.add(p);
            }
        }
        return top;
    }

    /** The best rated products (only those that have at least one review). */
    public ArrayList<Product> getTopRated(int count) {
        ArrayList<Product> top = new ArrayList<>();
        for (Product p : getSortedProducts(3)) {
            if (!p.getReviews().isEmpty() && top.size() < count) {
                top.add(p);
            }
        }
        return top;
    }

    public ArrayList<Product> getLowStockProducts() {
        ArrayList<Product> results = new ArrayList<>();
        for (Product p : products) {
            if (p.getStock() <= LOW_STOCK_LIMIT) {
                results.add(p);
            }
        }
        return results;
    }

    public boolean deleteProduct(int id) {
        Product p = findProductById(id);
        if (p == null) {
            return false;
        }
        products.remove(p);
        return true;
    }

    // ----- inventory numbers for the admin report -----

    public int getTotalStockUnits() {
        int units = 0;
        for (Product p : products) {
            units += p.getStock();
        }
        return units;
    }

    public double getStockValue() {
        double value = 0;
        for (Product p : products) {
            value += p.getFinalPrice() * p.getStock();
        }
        return value;
    }

    public int countOutOfStock() {
        int count = 0;
        for (Product p : products) {
            if (p.getStock() == 0) {
                count++;
            }
        }
        return count;
    }

    // ---------------------------------------------------------------
    // Users
    // ---------------------------------------------------------------

    /** Returns the matching user, or null if the username/password is wrong. */
    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username) && u.checkPassword(password)) {
                return u;
            }
        }
        return null;
    }

    public boolean isUsernameTaken(String username) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    public Customer registerCustomer(String username, String password, String fullName) {
        Customer customer = new Customer(username, password, fullName);
        users.add(customer);
        return customer;
    }

    public ArrayList<Customer> getCustomers() {
        ArrayList<Customer> customers = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Customer) {
                customers.add((Customer) u);
            }
        }
        return customers;
    }

    public Customer findCustomer(String username) {
        for (Customer c : getCustomers()) {
            if (c.getUsername().equalsIgnoreCase(username)) {
                return c;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------
    // Cart
    // ---------------------------------------------------------------

    /**
     * Adds a product to the customer's cart after checking the stock.
     * Returns a message describing the problem, or null if it worked.
     */
    public String addToCart(Customer customer, Product product, int quantity) {
        if (quantity <= 0) {
            return "Quantity must be at least 1.";
        }
        if (product.getStock() == 0) {
            return product.getName() + " is out of stock.";
        }
        int alreadyInCart = customer.getCart().quantityOf(product.getId());
        if (quantity + alreadyInCart > product.getStock()) {
            return "Only " + product.getStock() + " in stock (you already have "
                    + alreadyInCart + " in your cart).";
        }
        customer.getCart().addProduct(product, quantity);
        return null;
    }

    /**
     * Checks that everything in the cart can still be bought.
     * Returns a message describing the problem, or null if all is fine.
     */
    public String checkCart(Cart cart) {
        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            if (findProductById(p.getId()) == null) {
                return p.getName() + " is no longer sold. Please remove it from your cart.";
            }
            if (item.getQuantity() > p.getStock()) {
                return "Only " + p.getStock() + " of " + p.getName() + " left. Please reduce the quantity.";
            }
        }
        return null;
    }

    // ---------------------------------------------------------------
    // Coupons
    // ---------------------------------------------------------------

    public ArrayList<Coupon> getCoupons() { return coupons; }

    public ArrayList<Coupon> getActiveCoupons() {
        ArrayList<Coupon> results = new ArrayList<>();
        for (Coupon c : coupons) {
            if (c.isActive()) {
                results.add(c);
            }
        }
        return results;
    }

    public Coupon findCoupon(String code) {
        for (Coupon c : coupons) {
            if (c.getCode().equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    /** Returns false if a coupon with this code already exists. */
    public boolean addCoupon(String code, int percent, double minOrder, double maxDiscount) {
        if (findCoupon(code) != null) {
            return false;
        }
        coupons.add(new Coupon(code.toUpperCase(), percent, minOrder, maxDiscount));
        return true;
    }

    // ---------------------------------------------------------------
    // Orders
    // ---------------------------------------------------------------

    /** Delivery is free for big orders, otherwise a flat fee. */
    public double calculateDeliveryFee(double amount) {
        return (amount >= FREE_DELIVERY_ABOVE) ? 0 : DELIVERY_FEE;
    }

    /**
     * Turns the customer's cart into an order, reduces stock and empties the cart.
     * The coupon may be null (no coupon used).
     */
    public Order placeOrder(Customer customer, String address, String phone,
                            String paymentMethod, Coupon coupon) {
        Cart cart = customer.getCart();
        double subtotal = cart.getTotal();
        double discount = (coupon == null) ? 0 : coupon.calculateDiscount(subtotal);
        double deliveryFee = calculateDeliveryFee(subtotal - discount);

        ArrayList<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            p.sell(item.getQuantity());
            orderItems.add(new OrderItem(p.getId(), p.getName(), p.getCategory(),
                    p.getFinalPrice(), item.getQuantity()));
        }

        String couponCode = (coupon == null) ? "" : coupon.getCode();
        Order order = new Order(nextOrderId++, customer.getUsername(), orderItems, discount,
                deliveryFee, couponCode, address, phone, paymentMethod);
        orders.add(order);
        cart.clear();
        return order;
    }

    /** Cancels an order and puts the items back in stock. */
    public void cancelOrder(Order order) {
        for (OrderItem item : order.getItems()) {
            Product p = findProductById(item.getProductId());
            if (p != null) {          // the product may have been deleted in the meantime
                p.returnToStock(item.getQuantity());
            }
        }
        order.setStatus(Order.CANCELLED);
    }

    public ArrayList<Order> getOrders() { return orders; }

    public ArrayList<Order> getOrdersOf(String username) {
        ArrayList<Order> results = new ArrayList<>();
        for (Order o : orders) {
            if (o.getCustomerUsername().equals(username)) {
                results.add(o);
            }
        }
        return results;
    }

    public ArrayList<Order> getOrdersWithStatus(String status) {
        ArrayList<Order> results = new ArrayList<>();
        for (Order o : orders) {
            if (o.getStatus().equals(status)) {
                results.add(o);
            }
        }
        return results;
    }

    public Order findOrder(int id) {
        for (Order o : orders) {
            if (o.getId() == id) {
                return o;
            }
        }
        return null;
    }

    public int countOrdersWithStatus(String status) {
        return getOrdersWithStatus(status).size();
    }

    /** Money earned from all orders that were not cancelled (includes delivery fees). */
    public double getTotalRevenue() {
        double revenue = 0;
        for (Order o : orders) {
            if (!o.getStatus().equals(Order.CANCELLED)) {
                revenue += o.getTotal();
            }
        }
        return revenue;
    }

    public double getTotalDiscountsGiven() {
        double total = 0;
        for (Order o : orders) {
            if (!o.getStatus().equals(Order.CANCELLED)) {
                total += o.getDiscount();
            }
        }
        return total;
    }

    public double getTotalDeliveryFees() {
        double total = 0;
        for (Order o : orders) {
            if (!o.getStatus().equals(Order.CANCELLED)) {
                total += o.getDeliveryFee();
            }
        }
        return total;
    }

    /** How much one customer has spent (cancelled orders are not counted). */
    public double getTotalSpentBy(String username) {
        double total = 0;
        for (Order o : getOrdersOf(username)) {
            if (!o.getStatus().equals(Order.CANCELLED)) {
                total += o.getTotal();
            }
        }
        return total;
    }

    /** Item sales of one category (before coupons), cancelled orders not counted. */
    public double getSalesForCategory(String category) {
        double total = 0;
        for (Order o : orders) {
            if (o.getStatus().equals(Order.CANCELLED)) {
                continue;
            }
            for (OrderItem item : o.getItems()) {
                if (item.getCategory().equalsIgnoreCase(category)) {
                    total += item.getSubtotal();
                }
            }
        }
        return total;
    }

    /** Products from this customer's delivered orders (they are allowed to review these). */
    public ArrayList<Product> getReviewableProducts(String username) {
        ArrayList<Product> results = new ArrayList<>();
        for (Order o : getOrdersOf(username)) {
            if (!o.getStatus().equals(Order.DELIVERED)) {
                continue;
            }
            for (OrderItem item : o.getItems()) {
                Product p = findProductById(item.getProductId());
                if (p != null && !results.contains(p)) {
                    results.add(p);
                }
            }
        }
        return results;
    }
}
