package service;

import model.Task;

public interface TaskOperations {

    boolean createTask(Task task);

    boolean updateTask(Task task);

    boolean updateTaskStatus(int taskId, String status);

    boolean deleteTask(int taskId);
}