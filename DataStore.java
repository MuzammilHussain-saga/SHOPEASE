import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Saves the whole shop (products, users, orders, carts...) to a file
 * and loads it again, so nothing is lost when the program is closed.
 * Java does the hard work: because our classes "implements Serializable",
 * one writeObject() call stores everything.
 * To reset the shop to the starting data, delete the file shopease.dat.
 */
public class DataStore {

    private static final String FILE_NAME = "shopease.dat";

    public static void save(Shop shop) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(shop);
        } catch (IOException e) {
            Ui.error("Could not save data: " + e.getMessage());
        }
    }

    /** Loads the saved shop, or creates a new one with sample data if there is no usable file. */
    public static Shop load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return new Shop();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (Shop) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            Ui.error("Saved data could not be read, starting with fresh sample data.");
            return new Shop();
        }
    }
}
