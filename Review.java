import java.io.Serializable;
import java.time.LocalDate;

/**
 * A customer's rating (1 to 5 stars) and comment for one product.
 */
public class Review implements Serializable {

    private final String username;
    private final String customerName;
    private final int rating;
    private final String comment;
    private final LocalDate date;

    public Review(String username, String customerName, int rating, String comment) {
        this(username, customerName, rating, comment, LocalDate.now());
    }

    public Review(String username, String customerName, int rating, String comment, LocalDate date) {
        this.username = username;
        this.customerName = customerName;
        this.rating = rating;
        this.comment = comment;
        this.date = date;
    }

    public String getUsername() { return username; }
    public int getRating() { return rating; }

    @Override
    public String toString() {
        return "[" + rating + "/5] " + customerName + " (" + Ui.formatDate(date) + "): " + comment;
    }
}
