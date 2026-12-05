package src.DAO;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import src.models.Product;
import src.utils.ConnectionDB;

public class DAOProductMySQL  implements DAOProduct {
    
    private static final String COLUMNS = "idProducto, NombreProducto, MarcaProducto, CategoriaProducto, PrecioProducto, StockProducto";

    @Override 
    public void insert(Product product){
        String sql = """
                INSERT INTO productos (NombreProducto, MarcaProducto, CategoriaProducto, PrecioProducto, StockProducto)
                VALUES (?, ?, ?, ?, ?)
                """;
            try (Connection connection = ConnectionDB.open(); 
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                setProductFields(statement, product);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()){
                    if (keys.next()) {
                        product.setId(keys.getInt(1));
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("No se pudo guardar el producto.", e);
             }
    }

    @Override
    public Product getById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM productos WHERE idProducto = ?";

        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readProduct(result) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el producto.", e);
        }
    }

    @Override
    public List<Product> getAll() {
        String sql = "SELECT " + COLUMNS + " FROM productos ORDER BY idProducto";
        List<Product> products = new ArrayList<>();

        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                products.add(readProduct(result));
            }
            return products;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo listar los productos.", e);
        }
    }

    @Override
    public void update(Product product) {
        String sql = """
                UPDATE productos
                SET NombreProducto = ?, MarcaProducto = ?, CategoriaProducto = ?,
                    PrecioProducto = ?, StockProducto = ?
                WHERE idProducto = ?
                """;

        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setProductFields(statement, product);
            statement.setInt(6, product.getId());

            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("No se actualizó el producto con ID " + product.getId() + ".");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el producto.", e);
        }
    }

     @Override
    public void delete(int id) {
        String sql = "DELETE FROM productos WHERE idProducto = ?";

        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("No se encontró el producto con ID " + id + ".");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el producto.", e);
        }
    }

    private static void setProductFields(PreparedStatement statement, Product product) throws SQLException {
        statement.setString(1, product.getName());
        statement.setString(2, product.getBrand());
        statement.setString(3, product.getCategory());
        statement.setBigDecimal(4, product.getPrice());
        statement.setInt(5, product.getStock());
    }

    private static Product readProduct(ResultSet result) throws SQLException {
        return new Product(
                result.getInt("idProducto"),
                result.getString("NombreProducto"),
                result.getString("MarcaProducto"),
                result.getString("CategoriaProducto"),
                result.getBigDecimal("PrecioProducto").setScale(2),
                result.getInt("StockProducto")
        );
    }

}
