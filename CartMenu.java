/**
 * Everything about the cart, including checkout (address, coupon, payment).
 */
public class CartMenu {

    private final Shop shop;
    private final Customer customer;
    private final Cart cart;

    public CartMenu(Shop shop, Customer customer) {
        this.shop = shop;
        this.customer = customer;
        this.cart = customer.getCart();
    }

    public void run() {
        boolean running = true;

        while (running) {
            Ui.title("My cart");
            System.out.println("  1. View cart");
            System.out.println("  2. Add a product (by ID)");
            System.out.println("  3. Change quantity");
            System.out.println("  4. Remove an item");
            System.out.println("  5. Empty the cart");
            System.out.println("  6. Available coupons");
            System.out.println("  7. Checkout");
            System.out.println("  0. Back");
            Ui.line();
            int choice = InputHelper.readInt("  Your choice: ");

            switch (choice) {
                case 1: viewCart(); break;
                case 2: addProduct(); break;
                case 3: changeQuantity(); break;
                case 4: removeItem(); break;
                case 5: emptyCart(); break;
                case 6: showCoupons(); break;
                case 7: checkout(); break;
                case 0: running = false; break;
                default: Ui.error("Invalid choice. Please pick a number from the menu.");
            }
        }
    }

    private void viewCart() {
        Ui.title("Your cart");
        if (cart.isEmpty()) {
            Ui.info("Your cart is empty.");
            return;
        }
        cart.display();

        double subtotal = cart.getTotal();
        if (subtotal < Shop.FREE_DELIVERY_ABOVE) {
            Ui.info("Add " + Ui.money(Shop.FREE_DELIVERY_ABOVE - subtotal) + " more to get FREE delivery!");
        } else {
            Ui.info("You get FREE delivery on this order.");
        }
    }

    private void addProduct() {
        int id = InputHelper.readInt("  Enter product ID: ");
        Product product = shop.findProductById(id);
        if (product == null) {
            Ui.error("No product with that ID.");
            return;
        }
        if (product.getStock() == 0) {
            Ui.error("Sorry, " + product.getName() + " is out of stock.");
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

    private void changeQuantity() {
        if (cart.isEmpty()) {
            Ui.error("Your cart is empty.");
            return;
        }
        viewCart();
        int id = InputHelper.readInt("  Product ID to change: ");
        int current = cart.quantityOf(id);
        if (current == 0) {
            Ui.error("That product is not in your cart.");
            return;
        }

        Product product = shop.findProductById(id);
        int newQuantity = InputHelper.readInt("  New quantity (0 removes the item): ");
        if (newQuantity < 0) {
            Ui.error("Quantity cannot be negative.");
        } else if (newQuantity == 0) {
            cart.removeProduct(id);
            Ui.success("Item removed from your cart.");
        } else if (product == null) {
            Ui.error("This product is no longer sold.");
        } else if (newQuantity > product.getStock()) {
            Ui.error("Only " + product.getStock() + " in stock.");
        } else {
            cart.setQuantity(id, newQuantity);
            Ui.success("Quantity updated.");
        }
    }

    private void removeItem() {
        if (cart.isEmpty()) {
            Ui.error("Your cart is empty.");
            return;
        }
        viewCart();
        int id = InputHelper.readInt("  Product ID to remove: ");
        if (cart.removeProduct(id)) {
            Ui.success("Item removed from your cart.");
        } else {
            Ui.error("That product is not in your cart.");
        }
    }

    private void emptyCart() {
        if (cart.isEmpty()) {
            Ui.info("Your cart is already empty.");
        } else if (InputHelper.askYesNo("  Remove everything from your cart?")) {
            cart.clear();
            Ui.success("Cart emptied.");
        }
    }

    private void showCoupons() {
        Ui.title("Available coupons");
        if (shop.getActiveCoupons().isEmpty()) {
            Ui.info("There are no coupons right now.");
            return;
        }
        for (Coupon coupon : shop.getActiveCoupons()) {
            System.out.println("  " + coupon);
        }
        Ui.info("Enter the code during checkout.");
    }

    // ---------------------------------------------------------------
    // Checkout
    // ---------------------------------------------------------------

    private void checkout() {
        if (cart.isEmpty()) {
            Ui.error("Your cart is empty. Add something first!");
            return;
        }

        Ui.title("Checkout");
        cart.displayItems();

        // Step 1: is everything still available?
        String problem = shop.checkCart(cart);
        if (problem != null) {
            Ui.error(problem);
            return;
        }

        // Step 2: delivery details
        String address = askAddress();
        if (address.isEmpty()) {
            Ui.error("Address cannot be empty.");
            return;
        }
        String phone = askPhone();

        // Step 3: coupon and payment
        double subtotal = cart.getTotal();
        Coupon coupon = askForCoupon(subtotal);
        String payment = choosePaymentMethod();

        // Step 4: show the final amount and ask for confirmation
        double discount = (coupon == null) ? 0 : coupon.calculateDiscount(subtotal);
        double deliveryFee = shop.calculateDeliveryFee(subtotal - discount);
        Ui.title("Order summary");
        Ui.printTotals(subtotal, discount, (coupon == null) ? "" : coupon.getCode(), deliveryFee);
        Ui.info("Deliver to: " + address);
        Ui.info("Payment   : " + payment);
        if (!InputHelper.askYesNo("  Place this order?")) {
            Ui.info("Checkout cancelled. Your cart is unchanged.");
            return;
        }

        // Step 5: place the order
        Order order = shop.placeOrder(customer, address, phone, payment, coupon);
        Ui.success("Order #" + order.getId() + " placed! Thank you for shopping with us.");
        Ui.info("You can follow it under My orders.");

        if (customer.getAddress().isEmpty() && InputHelper.askYesNo("  Save this address for next time?")) {
            customer.setAddress(address);
        }
        if (customer.getPhone().isEmpty() && InputHelper.askYesNo("  Save this phone number for next time?")) {
            customer.setPhone(phone);
        }
    }

    private String askAddress() {
        if (!customer.getAddress().isEmpty()
                && InputHelper.askYesNo("  Deliver to your saved address (" + customer.getAddress() + ")?")) {
            return customer.getAddress();
        }
        return InputHelper.readString("  Delivery address: ");
    }

    private String askPhone() {
        if (!customer.getPhone().isEmpty()
                && InputHelper.askYesNo("  Use your saved phone number (" + customer.getPhone() + ")?")) {
            return customer.getPhone();
        }
        return InputHelper.readPhone("  Phone number: ");
    }

    /** Returns the coupon to use, or null if the customer has none (or it is not valid). */
    private Coupon askForCoupon(double subtotal) {
        if (!InputHelper.askYesNo("  Do you have a coupon code?")) {
            return null;
        }
        String code = InputHelper.readString("  Enter coupon code: ");
        Coupon coupon = shop.findCoupon(code);
        if (coupon == null) {
            Ui.error("That coupon code does not exist. Continuing without a coupon.");
            return null;
        }
        String reason = coupon.checkUsable(subtotal);
        if (reason != null) {
            Ui.error(reason + " Continuing without a coupon.");
            return null;
        }
        Ui.success("Coupon " + coupon.getCode() + " applied! You save "
                + Ui.money(coupon.calculateDiscount(subtotal)) + ".");
        return coupon;
    }

    /** Asks how the customer wants to pay (payment is only recorded, not processed). */
    private String choosePaymentMethod() {
        System.out.println("  Payment method:");
        System.out.println("    1. Cash on Delivery");
        System.out.println("    2. Easypaisa / JazzCash");
        System.out.println("    3. Debit / Credit Card");
        int choice = InputHelper.readIntInRange("  Choose 1-3: ", 1, 3);
        if (choice == 1) return "Cash on Delivery";
        if (choice == 2) return "Easypaisa / JazzCash";
        return "Debit / Credit Card";
    }
}
