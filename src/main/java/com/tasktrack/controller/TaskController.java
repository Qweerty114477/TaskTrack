package com.tasktrack.controller;
import java.util.List;
import com.tasktrack.entity.Task;
import com.tasktrack.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/")
       public String home(
        @RequestParam(required = false, defaultValue = "") String keyword,
        @RequestParam(required = false, defaultValue = "") String priority,
        @RequestParam(required = false, defaultValue = "") String status,
        Model model) {

    List<Task> allTasks = taskService.getAllTasks();

    List<Task> tasks = taskService.getFilteredTasks(
            keyword, priority, status);

    long totalTasks = allTasks.size();

    long completedTasks = allTasks.stream()
            .filter(task -> "Completed".equals(task.getStatus()))
            .count();

    long pendingTasks = allTasks.stream()
            .filter(task -> "Pending".equals(task.getStatus()))
            .count();

    long inProgressTasks = allTasks.stream()
            .filter(task -> "In Progress".equals(task.getStatus()))
            .count();

    model.addAttribute("tasks", tasks);
    model.addAttribute("totalTasks", totalTasks);
    model.addAttribute("completedTasks", completedTasks);
    model.addAttribute("pendingTasks", pendingTasks);
    model.addAttribute("inProgressTasks", inProgressTasks);

    model.addAttribute("keyword", keyword);
    model.addAttribute("priority", priority);
    model.addAttribute("status", status);
    model.addAttribute("task", new Task());
    return "index";
}

    @PostMapping("/tasks")
public String createTask(
        @Valid @ModelAttribute Task task,
        BindingResult result,
        Model model) {

    if (result.hasErrors()) {

        List<Task> tasks = taskService.getAllTasks();

        model.addAttribute("tasks", tasks);
        model.addAttribute("totalTasks", tasks.size());

        model.addAttribute("completedTasks",
                tasks.stream()
                        .filter(t -> "Completed".equals(t.getStatus()))
                        .count());

        model.addAttribute("pendingTasks",
                tasks.stream()
                        .filter(t -> "Pending".equals(t.getStatus()))
                        .count());

        model.addAttribute("inProgressTasks",
                tasks.stream()
                        .filter(t -> "In Progress".equals(t.getStatus()))
                        .count());

        model.addAttribute("keyword", "");
        model.addAttribute("priority", "");
        model.addAttribute("status", "");

        return "index";
    }

    taskService.createTask(task);

    return "redirect:/";
}

    @GetMapping("/tasks/delete/{id}")
    public String deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return "redirect:/";
    }
    @GetMapping("/tasks/edit/{id}")
    public String editTask(@PathVariable Long id, Model model) {

    Task task = taskService.getTaskById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));

    model.addAttribute("task", task);

    return "edit";
}
@PostMapping("/tasks/update/{id}")
public String updateTask(@PathVariable Long id, @ModelAttribute Task task) {

    taskService.updateTask(id, task);

    return "redirect:/";
}
}
