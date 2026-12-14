import java.io.Serializable;

/**
 * One line of a placed order. It remembers the name and the price at the
 * time of purchase, so old orders never change when the admin edits a product.
 */
public class OrderItem implements Serializable {

    private final int productId;
    private final String productName;
    private final String category;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(int productId, String productName, String category, double unitPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public int getProductId() { return productId; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }

    public double getSubtotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return String.format("%-27s %11s x%-3d %12s",
                Ui.cut(productName, 27), Ui.money(unitPrice), quantity, Ui.money(getSubtotal()));
    }
}
