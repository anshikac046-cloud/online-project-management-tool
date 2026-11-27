package servlet;

import dao.TaskDAO;
import model.Task;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/api/tasks")
public class TaskServlet extends HttpServlet {

    private TaskDAO taskDAO;

    @Override
    public void init() {
        taskDAO = new TaskDAO();
    }

    // GET: Display all tasks
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        List<Task> tasks = taskDAO.getAllTasks();

        StringBuilder json = new StringBuilder("[");
        
        for (int i = 0; i < tasks.size(); i++) {

            Task task = tasks.get(i);

            if (i > 0) {
                json.append(",");
            }

            json.append("{")
                .append("\"taskId\":").append(task.getTaskId()).append(",")
                .append("\"taskName\":\"").append(escape(task.getTaskName())).append("\",")
                .append("\"status\":\"").append(escape(task.getStatus())).append("\",")
                .append("\"priority\":\"").append(escape(task.getPriority())).append("\"")
                .append("}");
        }

        json.append("]");

        response.getWriter().write(json.toString());
    }

    // POST: Create a new task
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {

            int projectId = Integer.parseInt(request.getParameter("projectId"));
            int assignedTo = Integer.parseInt(request.getParameter("assignedTo"));

            String taskName = request.getParameter("taskName");
            String description = request.getParameter("description");
            String deadlineValue = request.getParameter("deadline");
            String priority = request.getParameter("priority");

            LocalDate deadline = deadlineValue == null ||
                    deadlineValue.isBlank()
                    ? null : LocalDate.parse(deadlineValue);

            Task task = new Task(
                    0,
                    projectId,
                    assignedTo,
                    taskName,
                    description,
                    deadline,
                    priority,
                    "TO DO"
            );

            if (taskDAO.createTask(task)) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                response.getWriter().write("{\"message\":\"Task created successfully\"}");
            } else {
                response.sendError(500, "Unable to create task");
            }

        } catch (Exception e) {
            response.sendError(400, "Invalid task details");
        }
    }

    // PUT: Update task status
    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        try {

            int taskId = Integer.parseInt(request.getParameter("taskId"));
            String status = request.getParameter("status");

            if (status == null || status.isBlank()) {
                response.sendError(400, "Status is required");
                return;
            }

            if (taskDAO.updateTaskStatus(taskId, status)) {
                response.getWriter().write(
                        "{\"message\":\"Task status updated successfully\"}"
                );
            } else {
                response.sendError(404, "Task not found or update failed");
            }

        } catch (Exception e) {
            response.sendError(400, "Invalid request");
        }
    }

    // DELETE: Delete a task
    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        try {

            int taskId = Integer.parseInt(request.getParameter("taskId"));

            if (taskDAO.deleteTask(taskId)) {
                response.getWriter().write(
                        "{\"message\":\"Task deleted successfully\"}"
                );
            } else {
                response.sendError(404, "Task not found");
            }

        } catch (Exception e) {
            response.sendError(400, "Invalid task ID");
        }
    }

    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}