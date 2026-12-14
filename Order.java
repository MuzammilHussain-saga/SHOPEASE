import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * An order placed by a customer. Once created, the items, prices and
 * address never change; only the status does (Placed -> Shipped -> Delivered).
 */
public class Order implements Serializable {

    public static final String PLACED = "Placed";
    public static final String SHIPPED = "Shipped";
    public static final String DELIVERED = "Delivered";
    public static final String CANCELLED = "Cancelled";

    private final int id;
    private final String customerUsername;
    private final ArrayList<OrderItem> items;
    private final double subtotal;
    private final double discount;
    private final double deliveryFee;
    private final String couponCode;      // "" when no coupon was used
    private final String address;
    private final String phone;
    private final String paymentMethod;
    private final LocalDateTime placedAt;
    private String status;

    public Order(int id, String customerUsername, ArrayList<OrderItem> items, double discount,
                 double deliveryFee, String couponCode, String address, String phone, String paymentMethod) {
        this.id = id;
        this.customerUsername = customerUsername;
        this.items = items;
        this.discount = discount;
        this.deliveryFee = deliveryFee;
        this.couponCode = couponCode;
        this.address = address;
        this.phone = phone;
        this.paymentMethod = paymentMethod;
        this.placedAt = LocalDateTime.now();
        this.status = PLACED;

        double sum = 0;
        for (OrderItem item : items) {
            sum += item.getSubtotal();
        }
        this.subtotal = sum;
    }

    public int getId() { return id; }
    public String getCustomerUsername() { return customerUsername; }
    public ArrayList<OrderItem> getItems() { return items; }
    public double getDiscount() { return discount; }
    public double getDeliveryFee() { return deliveryFee; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public double getTotal() {
        return subtotal - discount + deliveryFee;
    }

    public int getItemCount() {
        int count = 0;
        for (OrderItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    /** One line for order lists. The admin also wants to see who ordered. */
    public String getSummaryLine(boolean showCustomer) {
        String who = showCustomer ? String.format("%-10s ", customerUsername) : "";
        return String.format("  #%-5d %-22s %-10s %s%2d item(s) %12s",
                id, Ui.formatDateTime(placedAt), status, who, getItemCount(), Ui.money(getTotal()));
    }

    /** A simple progress line, e.g. "[x] Placed > [x] Shipped > [ ] Delivered". */
    public String getTrackingLine() {
        if (status.equals(CANCELLED)) {
            return "This order was cancelled.";
        }
        String[] steps = {PLACED, SHIPPED, DELIVERED};
        StringBuilder line = new StringBuilder();
        boolean reached = true;
        for (int i = 0; i < steps.length; i++) {
            line.append(reached ? "[x] " : "[ ] ").append(steps[i]);
            if (steps[i].equals(status)) {
                reached = false;     // everything after the current step is not reached yet
            }
            if (i < steps.length - 1) {
                line.append("  >  ");
            }
        }
        return line.toString();
    }

    /** The full order receipt. */
    public void display() {
        System.out.println();
        System.out.println("  ORDER #" + id + "   (" + Ui.formatDateTime(placedAt) + ")");
        System.out.println("  Customer: " + customerUsername + "   |   Phone: " + phone);
        Ui.line();
        for (OrderItem item : items) {
            System.out.println("  " + item);
        }
        Ui.line();
        Ui.printTotals(subtotal, discount, couponCode, deliveryFee);
        Ui.line();
        System.out.println("  Deliver to: " + address);
        System.out.println("  Payment   : " + paymentMethod);
        System.out.println("  Status    : " + status);
        System.out.println("  Tracking  : " + getTrackingLine());
    }
}
