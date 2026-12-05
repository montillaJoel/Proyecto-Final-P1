package src.DAO;

import src.utils.ConnectionDB;
import src.models.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acceso a usuarios en las bases MySQL del proyecto. */
public class DAOMySQL implements DAOUser {

    private static final String LOCAL_SELECT =
            "SELECT id, name, last_name, phone_number, email, user_name, hash_key FROM users";
    private static final String AIVEN_SELECT = """
            SELECT idUser AS id, Nombre AS name, Apellido AS last_name,
                   COALESCE(Telefono, '') AS phone_number, Email AS email,
                   UserName AS user_name, `Password` AS hash_key
            FROM usuarios WHERE deleted_at IS NULL
            """;

    private static final UserQueries LOCAL = new UserQueries(
            "INSERT INTO users (name, last_name, phone_number, email, user_name, hash_key) VALUES (?, ?, ?, ?, ?, ?)",
            LOCAL_SELECT + " WHERE id = ?",
            LOCAL_SELECT,
            "UPDATE users SET name = ?, last_name = ?, phone_number = ?, email = ?, user_name = ?, hash_key = ? WHERE id = ?",
            "DELETE FROM users WHERE id = ?"
    );

    private static final UserQueries AIVEN = new UserQueries(
            "INSERT INTO usuarios (Nombre, Apellido, Telefono, Email, UserName, `Password`) VALUES (?, ?, ?, ?, ?, ?)",
            AIVEN_SELECT + " AND idUser = ?",
            AIVEN_SELECT,
            """
            UPDATE usuarios
            SET Nombre = ?, Apellido = ?, Telefono = ?, Email = ?, UserName = ?, `Password` = ?
            WHERE idUser = ? AND deleted_at IS NULL
            """,
            "DELETE FROM usuarios WHERE idUser = ? AND deleted_at IS NULL"
    );

    @Override
    public void insert(User user) {
        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(
                     queries(connection).insert(), Statement.RETURN_GENERATED_KEYS)) {
            setUserFields(statement, user);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next() || keys.getInt(1) <= 0) {
                    throw new IllegalStateException("La base de datos no devolvió el ID del usuario.");
                }
                user.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw writeError("No se pudo guardar el usuario en la base de datos.", e);
        }
    }

    @Override
    public User getById(int id) {
        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(queries(connection).byId())) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readUser(result) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el usuario en la base de datos.", e);
        }
    }

    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(queries(connection).all());
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                users.add(readUser(result));
            }
            return users;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los usuarios en la base de datos.", e);
        }
    }

    @Override
    public void update(User user) {
        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(queries(connection).update())) {
            setUserFields(statement, user);
            statement.setInt(7, user.getId());
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("No se encontró el usuario con ID " + user.getId() + ".");
            }
        } catch (SQLException e) {
            throw writeError("No se pudo actualizar el usuario en la base de datos.", e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection connection = ConnectionDB.open();
             PreparedStatement statement = connection.prepareStatement(queries(connection).delete())) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("No se encontró el usuario con ID " + id + ".");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el usuario en la base de datos.", e);
        }
    }

    private static UserQueries queries(Connection connection) throws SQLException {
        return "almacenitlafinal".equalsIgnoreCase(connection.getCatalog()) ? AIVEN : LOCAL;
    }

    private static void setUserFields(PreparedStatement statement, User user) throws SQLException {
        statement.setString(1, user.getName());
        statement.setString(2, user.getLastName());
        statement.setString(3, user.getPhoneNumber());
        statement.setString(4, user.getEmail());
        statement.setString(5, user.getUserName());
        statement.setString(6, user.getHashKey());
    }

    private static User readUser(ResultSet result) throws SQLException {
        User user = new User(
                result.getString("name"), result.getString("last_name"),
                result.getString("phone_number"), result.getString("email"),
                result.getString("user_name"), result.getString("hash_key"));
        user.setId(result.getInt("id"));
        return user;
    }

    private static IllegalStateException writeError(String message, SQLException cause) {
        if (cause.getErrorCode() == 1062) {
            return new IllegalStateException("El nombre de usuario o el correo ya están registrados.", cause);
        }
        return new IllegalStateException(message, cause);
    }

    private record UserQueries(String insert, String byId, String all, String update, String delete) {
    }
}
