
package com.tasktrack.service;

import com.tasktrack.entity.Task;
import com.tasktrack.repository.TaskRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }
    
    public List<Task> getFilteredTasks(String keyword, String priority, String status) {

           return taskRepository.findAll().stream()

             .filter(task -> keyword == null || keyword.isBlank()
                    || (task.getTitle() != null &&
                    task.getTitle().toLowerCase().contains(keyword.trim().toLowerCase())))

            .filter(task -> priority == null || priority.isBlank()
                    || priority.equals(task.getPriority()))

            .filter(task -> status == null || status.isBlank()
                    || status.equals(task.getStatus()))

            .toList();
       }
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    public Task updateTask(Long id, Task updatedTask) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        task.setTitle(updatedTask.getTitle());
        task.setDescription(updatedTask.getDescription());
        task.setPriority(updatedTask.getPriority());
        task.setStatus(updatedTask.getStatus());
        task.setDueDate(updatedTask.getDueDate());

        return taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}

