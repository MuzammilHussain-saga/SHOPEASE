import java.io.Serializable;

/**
 * Base class for everyone who can log in.
 * Customer and Admin both extend it (inheritance), and each one
 * decides for itself which menu to open (polymorphism).
 */
public abstract class User implements Serializable {

    private final String username;
    private String password;
    private final String fullName;

    public User(String username, String password, String fullName) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }

    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    /** Changes the password, but only if the old one is correct. */
    public boolean changePassword(String oldPassword, String newPassword) {
        if (!checkPassword(oldPassword)) {
            return false;
        }
        password = newPassword;
        return true;
    }

    /** Used by the admin when a customer forgets their password. */
    public void resetPassword(String newPassword) {
        password = newPassword;
    }

    /** "Customer" or "Admin". */
    public abstract String getRole();

    /** Opens the menu that belongs to this kind of user. */
    public abstract void showMenu(Shop shop);
}
