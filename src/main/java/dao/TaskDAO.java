package dao;

import model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    // READ: Get all tasks
    public List<Task> getAllTasks() {

        List<Task> tasks = new ArrayList<>();

        String sql = "SELECT * FROM tasks";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tasks.add(mapTask(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Error fetching tasks!");
            e.printStackTrace();
        }

        return tasks;
    }

    // READ: Get tasks assigned to a particular user
    public List<Task> getTasksByUser(int userId) {

        List<Task> tasks = new ArrayList<>();

        String sql = "SELECT * FROM tasks WHERE assigned_to = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    tasks.add(mapTask(resultSet));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching user's tasks!");
            e.printStackTrace();
        }

        return tasks;
    }

    // CREATE: Insert a new task
    public boolean createTask(Task task) {

        String sql = "INSERT INTO tasks "
                + "(project_id, assigned_to, task_name, description, "
                + "deadline, priority, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, task.getProjectId());
            statement.setInt(2, task.getAssignedTo());
            statement.setString(3, task.getTaskName());
            statement.setString(4, task.getDescription());

            if (task.getDeadline() != null) {
                statement.setDate(5, Date.valueOf(task.getDeadline()));
            } else {
                statement.setNull(5, Types.DATE);
            }

            statement.setString(6, task.getPriority());
            statement.setString(7, task.getStatus());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error creating task!");
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE: Update complete task details
    public boolean updateTask(Task task) {

        String sql = "UPDATE tasks SET project_id = ?, assigned_to = ?, "
                + "task_name = ?, description = ?, deadline = ?, "
                + "priority = ?, status = ? WHERE task_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, task.getProjectId());
            statement.setInt(2, task.getAssignedTo());
            statement.setString(3, task.getTaskName());
            statement.setString(4, task.getDescription());

            if (task.getDeadline() != null) {
                statement.setDate(5, Date.valueOf(task.getDeadline()));
            } else {
                statement.setNull(5, Types.DATE);
            }

            statement.setString(6, task.getPriority());
            statement.setString(7, task.getStatus());
            statement.setInt(8, task.getTaskId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating task!");
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE: Update only task status
    public boolean updateTaskStatus(int taskId, String status) {

        String sql = "UPDATE tasks SET status = ? WHERE task_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, taskId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating task status!");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE: Delete a task
    public boolean deleteTask(int taskId) {

        String sql = "DELETE FROM tasks WHERE task_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, taskId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting task!");
            e.printStackTrace();
            return false;
        }
    }

    // Convert database record into Task object
    private Task mapTask(ResultSet resultSet) throws SQLException {

        Date deadline = resultSet.getDate("deadline");

        return new Task(
                resultSet.getInt("task_id"),
                resultSet.getInt("project_id"),
                resultSet.getInt("assigned_to"),
                resultSet.getString("task_name"),
                resultSet.getString("description"),
                deadline == null ? null : deadline.toLocalDate(),
                resultSet.getString("priority"),
                resultSet.getString("status")
        );
    }
}