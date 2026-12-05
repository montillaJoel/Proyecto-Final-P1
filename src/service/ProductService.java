package src.service;

import java.math.BigDecimal;
import src.DAO.DAOProduct;
import src.DAO.DAOProductMySQL;
import src.models.Product;
import java.util.List;


public final class ProductService {
    private static final ProductService INSTANCE = new ProductService();
    private static final int MAX_TEXT_LENGTH = 140;
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final DAOProduct productDAO = new DAOProductMySQL();

    private ProductService() {
    }

    public static ProductService getInstance() {
        return INSTANCE;
    }

        public void registerProduct(Product product) {
        validateProduct(product);
        productDAO.insert(product);
    }

      public Product findProductById(int id) {
        validateId(id);
        return productDAO.getById(id);
    }

    public List<Product> listAllProducts() {
        return productDAO.getAll();
    }

    public void updateProduct(Product product) {
        validateProduct(product);
        validateId(product.getId());
        productDAO.update(product);
    }

    public void deleteProduct(int id) {
        validateId(id);
        productDAO.delete(id);
    }

    private static void validateProduct(Product product){
        if (product == null){
            throw new IllegalArgumentException("Debe indicar un producto.");
        }

        validateText(product.getName(), "Nombre");
        validateText(product.getBrand(), "Marca");
        validateText(product.getCategory(), "Categoría");
        
        BigDecimal price = product.getPrice();
        if (price == null || price.signum() < 0 || price.scale() > 2 || price.compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("El precio debe estar entre 0.00 y 99999999.99, con hasta dos decimales.");
        }

        if (product.getStock() < 0) {
            throw new IllegalArgumentException("La cantidad disponible debe ser cero o mayor.") ;
        }
    }

    private static void validateText(String value, String fieldName) {
       if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El campo " + fieldName + " es obligatorio.");
        }

        if (value.codePointCount(0, value.length()) > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(
                    "El campo " + fieldName + " admite hasta " + MAX_TEXT_LENGTH + " caracteres.");
        }
    }

      private static void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del producto debe ser mayor que cero.");
        }
    }
}
