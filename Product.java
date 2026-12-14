import java.io.Serializable;
import java.util.ArrayList;

/**
 * A single product for sale, with all its details:
 * brand, description, discount, stock, sales and customer reviews.
 * Fields are private (encapsulation): other classes use getters/setters.
 */
public class Product implements Serializable {

    private final int id;
    private String name;
    private String brand;
    private String category;
    private String description;
    private double price;            // original price
    private int discountPercent;     // 0 means no discount
    private int stock;
    private int soldCount;
    private final ArrayList<Review> reviews = new ArrayList<>();

    public Product(int id, String name, String brand, String category, String description,
                   double price, int discountPercent, int stock) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.category = category;
        this.description = description;
        this.price = price;
        this.discountPercent = discountPercent;
        this.stock = stock;
    }

    // ----- getters -----
    public int getId() { return id; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getDiscountPercent() { return discountPercent; }
    public int getStock() { return stock; }
    public int getSoldCount() { return soldCount; }
    public ArrayList<Review> getReviews() { return reviews; }

    // ----- setters (used by the admin) -----
    public void setName(String name) { this.name = name; }
    public void setBrand(String brand) { this.brand = brand; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(double price) { this.price = price; }
    public void setDiscountPercent(int discountPercent) { this.discountPercent = discountPercent; }
    public void setStock(int stock) { this.stock = stock; }

    // ----- price -----

    /** The price the customer really pays (after discount), rounded to whole rupees. */
    public double getFinalPrice() {
        return Math.round(price * (100 - discountPercent) / 100.0);
    }

    // ----- stock -----

    /** Called when an order is placed: stock goes down, sold count goes up. */
    public void sell(int quantity) {
        stock -= quantity;
        soldCount += quantity;
    }

    /** Called when an order is cancelled: items go back on the shelf. */
    public void returnToStock(int quantity) {
        stock += quantity;
        soldCount -= quantity;
    }

    /** Called when the admin restocks. */
    public void addStock(int quantity) { stock += quantity; }

    // ----- reviews -----

    public double getAverageRating() {
        if (reviews.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (Review r : reviews) {
            sum += r.getRating();
        }
        return (double) sum / reviews.size();
    }

    /** Adds a review. If this customer already reviewed the product, the old one is replaced. */
    public void addReview(Review review) {
        for (int i = 0; i < reviews.size(); i++) {
            if (reviews.get(i).getUsername().equals(review.getUsername())) {
                reviews.set(i, review);
                return;
            }
        }
        reviews.add(review);
    }

    public boolean hasReviewFrom(String username) {
        for (Review r : reviews) {
            if (r.getUsername().equals(username)) {
                return true;
            }
        }
        return false;
    }

    /** Removes a review by its position in the list (0 = first). */
    public boolean removeReview(int index) {
        if (index < 0 || index >= reviews.size()) {
            return false;
        }
        reviews.remove(index);
        return true;
    }

    // ----- display -----

    public String stockText() {
        if (stock == 0) {
            return "OUT OF STOCK";
        }
        if (stock <= Shop.LOW_STOCK_LIMIT) {
            return "Only " + stock + " left";
        }
        return stock + " in stock";
    }

    /** The full product page. */
    public void printDetails() {
        System.out.println("  " + name);
        System.out.println("  Brand: " + brand + "   |   Category: " + category + "   |   ID: " + id);
        if (discountPercent > 0) {
            System.out.println("  Price: " + Ui.money(getFinalPrice()) + "   (was " + Ui.money(price)
                    + ", " + discountPercent + "% OFF - you save " + Ui.money(price - getFinalPrice()) + ")");
        } else {
            System.out.println("  Price: " + Ui.money(price));
        }
        System.out.println("  Rating: " + Ui.ratingText(getAverageRating(), reviews.size())
                + "   |   Sold: " + soldCount);
        System.out.println("  Availability: " + stockText());
        Ui.printWrapped("  About: ", description, 66);

        if (!reviews.isEmpty()) {
            Ui.line();
            System.out.println("  Customer reviews:");
            for (Review r : reviews) {
                System.out.println("    " + r);
            }
        }
    }

    /** Column titles that match the layout of toString(). */
    public static String tableHeader() {
        return String.format("%-3s %-25s %-12s %-11s %-4s %-6s %s",
                "ID", "Name", "Brand", "Price", "Off", "Rating", "Stock");
    }

    /** One row of the product table. */
    @Override
    public String toString() {
        String off = (discountPercent > 0) ? "-" + discountPercent + "%" : "";
        String rating = reviews.isEmpty() ? "-" : String.format("%.1f", getAverageRating());
        return String.format("%-3d %-25s %-12s %-11s %-4s %-6s %s",
                id, Ui.cut(name, 25), Ui.cut(brand, 12), Ui.money(getFinalPrice()), off, rating, stockText());
    }
}
