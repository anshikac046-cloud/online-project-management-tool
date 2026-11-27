package gui;

import dao.TaskDAO;
import model.Task;
import service.TaskService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ManagerTasksFrame extends JFrame {

    private JTable taskTable;
    private DefaultTableModel model;
    private TaskService taskService;

    public ManagerTasksFrame() {

        taskService = new TaskService();

        setTitle("Manage Tasks");
        setSize(950, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel(
                "Task Management", SwingConstants.CENTER
        );
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        String[] columns = {
                "Task ID", "Project ID", "Assigned To",
                "Task Name", "Description", "Deadline",
                "Priority", "Status"
        };

        model = new DefaultTableModel(columns, 0);
        taskTable = new JTable(model);

        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Add Task");
        JButton updateButton = new JButton("Update Task");
        JButton statusButton = new JButton("Update Status");
        JButton deleteButton = new JButton("Delete Task");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(statusButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(titleLabel, BorderLayout.NORTH);
        add(new JScrollPane(taskTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addTask());
        updateButton.addActionListener(e -> updateTask());
        statusButton.addActionListener(e -> updateStatus());
        deleteButton.addActionListener(e -> deleteTask());
        refreshButton.addActionListener(e -> loadTasks());

        loadTasks();
    }

    private void loadTasks() {

        model.setRowCount(0);

        TaskDAO taskDAO = new TaskDAO();
        List<Task> tasks = taskDAO.getAllTasks();

        for (Task task : tasks) {
            model.addRow(new Object[]{
                    task.getTaskId(),
                    task.getProjectId(),
                    task.getAssignedTo(),
                    task.getTaskName(),
                    task.getDescription(),
                    task.getDeadline(),
                    task.getPriority(),
                    task.getStatus()
            });
        }
    }

    private void addTask() {

        try {
            int projectId = Integer.parseInt(
                    JOptionPane.showInputDialog(this, "Project ID:")
            );

            int assignedTo = Integer.parseInt(
                    JOptionPane.showInputDialog(this, "Assigned User ID:")
            );

            String name = JOptionPane.showInputDialog(this, "Task Name:");
            String description = JOptionPane.showInputDialog(this, "Description:");
            LocalDate deadline = LocalDate.parse(
                    JOptionPane.showInputDialog(this, "Deadline (YYYY-MM-DD):")
            );

            String priority = JOptionPane.showInputDialog(
                    this, "Priority (LOW/MEDIUM/HIGH):"
            );

            Task task = new Task(
                    0, projectId, assignedTo, name,
                    description, deadline, priority, "TODO"
            );

            if (taskService.createTask(task)) {
                JOptionPane.showMessageDialog(this, "Task added successfully!");
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(this, "Unable to add task.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + e.getMessage());
        }
    }

    private int getSelectedTaskId() {

        int row = taskTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task first.");
            return -1;
        }

        return Integer.parseInt(model.getValueAt(row, 0).toString());
    }

    private void updateTask() {

        int row = taskTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task first.");
            return;
        }

        try {
            int taskId = Integer.parseInt(model.getValueAt(row, 0).toString());
            int projectId = Integer.parseInt(model.getValueAt(row, 1).toString());
            int assignedTo = Integer.parseInt(model.getValueAt(row, 2).toString());

            String name = JOptionPane.showInputDialog(
                    this, "Task Name:", model.getValueAt(row, 3)
            );

            String description = JOptionPane.showInputDialog(
                    this, "Description:", model.getValueAt(row, 4)
            );

            LocalDate deadline = LocalDate.parse(
                    JOptionPane.showInputDialog(
                            this, "Deadline (YYYY-MM-DD):",
                            model.getValueAt(row, 5)
                    )
            );

            String priority = JOptionPane.showInputDialog(
                    this, "Priority:", model.getValueAt(row, 6)
            );

            String status = model.getValueAt(row, 7).toString();

            Task task = new Task(
                    taskId, projectId, assignedTo, name,
                    description, deadline, priority, status
            );

            if (taskService.updateTask(task)) {
                JOptionPane.showMessageDialog(this, "Task updated successfully!");
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(this, "Unable to update task.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + e.getMessage());
        }
    }

    private void updateStatus() {

        int taskId = getSelectedTaskId();

        if (taskId == -1) return;

        String[] statuses = {"TO DO", "IN PROGRESS", "COMPLETED"};

        String status = (String) JOptionPane.showInputDialog(
                this,
                "Select new status:",
                "Update Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                statuses[0]
        );

        if (status != null) {
            if (taskService.updateTaskStatus(taskId, status)) {
                JOptionPane.showMessageDialog(this, "Status updated!");
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(this, "Status update failed.");
            }
        }
    }

    private void deleteTask() {

        int taskId = getSelectedTaskId();

        if (taskId == -1) return;

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this task?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            if (taskService.deleteTask(taskId)) {
                JOptionPane.showMessageDialog(this, "Task deleted!");
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(this, "Delete failed.");
            }
        }
    }
}