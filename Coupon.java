import java.io.Serializable;

/**
 * A discount code, for example WELCOME10 = 10% off (up to a maximum amount)
 * on orders above a minimum value.
 */
public class Coupon implements Serializable {

    private final String code;
    private final int percent;
    private final double minOrder;
    private final double maxDiscount;
    private boolean active;

    public Coupon(String code, int percent, double minOrder, double maxDiscount) {
        this.code = code;
        this.percent = percent;
        this.minOrder = minOrder;
        this.maxDiscount = maxDiscount;
        this.active = true;
    }

    public String getCode() { return code; }
    public boolean isActive() { return active; }

    public void setActive(boolean active) { this.active = active; }

    /** Returns a message explaining why the coupon cannot be used, or null if it can. */
    public String checkUsable(double subtotal) {
        if (!active) {
            return "This coupon is not active.";
        }
        if (subtotal < minOrder) {
            return "This coupon needs a minimum order of " + Ui.money(minOrder) + ".";
        }
        return null;
    }

    /** How many rupees this coupon takes off the given subtotal. */
    public double calculateDiscount(double subtotal) {
        double discount = Math.round(subtotal * percent / 100.0);
        if (discount > maxDiscount) {
            discount = maxDiscount;
        }
        return discount;
    }

    @Override
    public String toString() {
        return String.format("%-10s %2d%% off | min order %-10s | max discount %-9s | %s",
                code, percent, Ui.money(minOrder), Ui.money(maxDiscount), active ? "ACTIVE" : "INACTIVE");
    }
}
