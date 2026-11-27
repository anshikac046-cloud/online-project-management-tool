package service;

import dao.TaskDAO;
import model.Task;

public class TaskService implements TaskOperations {

    private final TaskDAO taskDAO;

    public TaskService() {
        this.taskDAO = new TaskDAO();
    }

    @Override
    public boolean createTask(Task task) {
        if (task == null) {
            return false;
        }

        try {
            validateTask(task.getTaskName());
            return taskDAO.createTask(task);
        } catch (TaskException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateTask(Task task) {
        if (task == null) {
            return false;
        }

        try {
            validateTask(task.getTaskName());
            return taskDAO.updateTask(task);
        } catch (TaskException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateTaskStatus(int taskId, String status) {
        if (taskId <= 0 || status == null || status.trim().isEmpty()) {
            return false;
        }

        return taskDAO.updateTaskStatus(taskId, status);
    }

    @Override
    public boolean deleteTask(int taskId) {
        if (taskId <= 0) {
            return false;
        }

        return taskDAO.deleteTask(taskId);
    }

    public void validateTask(String taskName) throws TaskException {
        if (taskName == null || taskName.trim().isEmpty()) {
            throw new TaskException("Task name cannot be empty.");
        }
    }
}