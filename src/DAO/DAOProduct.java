package src.DAO;
import src.models.Product;
import java.util.List;

public interface DAOProduct {
    /**
     * Inserts a new product into the database.
     * @param product The product to be inserted.
     */
    void insert(Product product);
    /**
     * Retrieves a product from the database by its ID.
     * @param id The ID of the product to retrieve.
     * @return The product with the specified ID, or null if not found.
     */
    Product getById(int id);
    /**
     * Retrieves all products from the database.
     * @return A list of all products.
     */
    List<Product> getAll();
    /**
     * Updates an existing product in the database.
     * @param product The product with updated information.
     */
    void update(Product product);
    /**
     * Deletes a product from the database by its ID.
     * @param id The ID of the product to delete.
     */
    void delete(int id);
}
  
