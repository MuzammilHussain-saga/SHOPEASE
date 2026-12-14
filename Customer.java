import java.util.ArrayList;

/**
 * A shopper. Every customer owns a Cart, a wishlist, and
 * can save a phone number and delivery address.
 */
public class Customer extends User {

    private final Cart cart = new Cart();
    private final ArrayList<Integer> wishlist = new ArrayList<>();   // product IDs
    private String phone = "";
    private String address = "";

    public Customer(String username, String password, String fullName) {
        super(username, password, fullName);
    }

    public Cart getCart() { return cart; }
    public ArrayList<Integer> getWishlist() { return wishlist; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }

    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }

    /** Returns false if the product was already in the wishlist. */
    public boolean addToWishlist(int productId) {
        if (wishlist.contains(productId)) {
            return false;
        }
        wishlist.add(productId);
        return true;
    }

    public boolean removeFromWishlist(int productId) {
        return wishlist.remove(Integer.valueOf(productId));
    }

    @Override
    public String getRole() { return "Customer"; }

    @Override
    public void showMenu(Shop shop) {
        new CustomerMenu(shop, this).run();
    }
}
