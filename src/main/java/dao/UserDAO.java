
package dao;

import model.User;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // Login - find user by email
    public User getUserByEmail(String email) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return new User(
                            resultSet.getInt("user_id"),
                            resultSet.getString("name"),
                            resultSet.getString("email"),
                            resultSet.getString("password"),
                            resultSet.getString("role")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding user!");
            e.printStackTrace();
        }

        return null;
    }

    // Verify password and migrate old plain-text passwords
    public boolean verifyAndMigratePassword(User user, String enteredPassword) {

        if (user == null || user.getPassword() == null
                || enteredPassword == null) {
            return false;
        }

        String storedPassword = user.getPassword();

        try {

            // Verify an existing BCrypt password
            if (storedPassword.startsWith("$2a$")
                    || storedPassword.startsWith("$2b$")
                    || storedPassword.startsWith("$2y$")) {

                return PasswordUtil.checkPassword(
                        enteredPassword, storedPassword
                );
            }

            // Verify an old plain-text password
            if (enteredPassword.equals(storedPassword)) {

                String hashedPassword =
                        PasswordUtil.hashPassword(enteredPassword);

                String sql = "UPDATE users SET password = ? WHERE user_id = ?";

                try (Connection connection = DatabaseConnection.getConnection();
                     PreparedStatement statement = connection.prepareStatement(sql)) {

                    statement.setString(1, hashedPassword);
                    statement.setInt(2, user.getUserId());

                    return statement.executeUpdate() > 0;
                }
            }

        } catch (Exception e) {
            System.out.println("Password verification/migration failed!");
            e.printStackTrace();
        }

        return false;
    }

    // Get all users - Admin
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        String sql = "SELECT user_id, name, email, role FROM users";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                User user = new User(
                        resultSet.getInt("user_id"),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        "",
                        resultSet.getString("role")
                );

                users.add(user);
            }

        } catch (SQLException e) {
            System.out.println("Error fetching users!");
            e.printStackTrace();
        }

        return users;
    }

    // Add a new user - Admin
    public boolean addUser(String name, String email,
                           String password, String role) {

        String sql = "INSERT INTO users (name, email, password, role) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String hashedPassword = PasswordUtil.hashPassword(password);

            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, hashedPassword);
            statement.setString(4, role);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding user!");
            e.printStackTrace();
            return false;
        }
    }

    // Get user by ID
    public User getUserById(int userId) {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return new User(
                            resultSet.getInt("user_id"),
                            resultSet.getString("name"),
                            resultSet.getString("email"),
                            resultSet.getString("password"),
                            resultSet.getString("role")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding user by ID!");
            e.printStackTrace();
        }

        return null;
    }
}