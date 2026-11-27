import service.TaskService;
import model.Task;
import java.time.LocalDate;

public class TaskServiceTest {

    public static void main(String[] args) {

        TaskService taskService = new TaskService();

        Task task = new Task(
                0,
                1,
                1,
                "Test Task",
                "Testing task operations",
                LocalDate.now().plusDays(7),
                "MEDIUM",
                "TODO"
        );

        taskService.createTask(task);
        taskService.updateTaskStatus(1, "IN_PROGRESS");
        taskService.deleteTask(1);
    }
}