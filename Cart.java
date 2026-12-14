import java.io.Serializable;
import java.util.ArrayList;

/**
 * A customer's shopping cart: a list of CartItems.
 */
public class Cart implements Serializable {

    private final ArrayList<CartItem> items = new ArrayList<>();

    /** Adds a product. If it is already in the cart, just increases the quantity. */
    public void addProduct(Product product, int quantity) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == product.getId()) {
                item.addQuantity(quantity);
                return;
            }
        }
        items.add(new CartItem(product, quantity));
    }

    /** Removes a product from the cart. Returns false if it was not there. */
    public boolean removeProduct(int productId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId() == productId) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    /** Sets the quantity of a product that is already in the cart. */
    public boolean setQuantity(int productId, int quantity) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) {
                item.setQuantity(quantity);
                return true;
            }
        }
        return false;
    }

    /** How many of this product are in the cart (0 if none). */
    public int quantityOf(int productId) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) {
                return item.getQuantity();
            }
        }
        return 0;
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /** Total number of pieces in the cart (2 shoes + 1 mouse = 3). */
    public int getTotalQuantity() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    public boolean isEmpty() { return items.isEmpty(); }

    public ArrayList<CartItem> getItems() { return items; }

    public void clear() { items.clear(); }

    /** Prints only the item lines. */
    public void displayItems() {
        System.out.println(String.format("  %-27s %11s %-4s %12s", "Item", "Price", "Qty", "Amount"));
        for (CartItem item : items) {
            System.out.println("  " + item);
        }
    }

    /** Prints the item lines and the subtotal. */
    public void display() {
        displayItems();
        Ui.line();
        System.out.println(String.format("  %-44s %12s", "Subtotal", Ui.money(getTotal())));
    }
}
