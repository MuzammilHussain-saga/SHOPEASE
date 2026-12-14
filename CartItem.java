import java.io.Serializable;

/**
 * One line in a cart: a product and how many of it.
 * The price is always the product's current price (after discount).
 */
public class CartItem implements Serializable {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void addQuantity(int more) { quantity += more; }

    public double getSubtotal() {
        return product.getFinalPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("%-27s %11s x%-3d %12s",
                Ui.cut(product.getName(), 27), Ui.money(product.getFinalPrice()), quantity, Ui.money(getSubtotal()));
    }
}
