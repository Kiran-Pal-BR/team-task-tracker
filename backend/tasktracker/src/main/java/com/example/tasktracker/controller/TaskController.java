package com.example.tasktracker.controller;

import com.example.tasktracker.dto.TaskCreateRequest;
import com.example.tasktracker.dto.TaskPatchRequest;
import com.example.tasktracker.dto.TaskResponse;
import com.example.tasktracker.dto.TaskUpdateRequest;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import com.example.tasktracker.service.TaskService;
import com.example.tasktracker.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }


     //Post Create a new task

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskCreateRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        TaskResponse createdTask = taskService.createTask(request, currentUserId);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }


     // Get Retrieve all tasks with pagination, filtering, and sorting

    @GetMapping
    public ResponseEntity<Page<TaskResponse>> getAllTasks(
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) UUID assignedTo,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Priority priority,
            Pageable pageable) {
        Page<TaskResponse> tasks = taskService.getAllTasks(
            projectId, assignedTo, status, title, priority, pageable);
        return ResponseEntity.ok(tasks);
    }


     // Get: Retrieve a single task by ID

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable UUID id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

     // Put: Full replacement of an existing task

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> replaceTask(@PathVariable UUID id,
                                            @Valid @RequestBody TaskUpdateRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        TaskResponse replacedTask = taskService.replaceTask(id, request, currentUserId);
        return ResponseEntity.ok(replacedTask);
    }


     // Patch: Partial update of an existing task

    @PatchMapping("/{id}")
    public ResponseEntity<TaskResponse> patchTask(@PathVariable UUID id,
                                          @RequestBody TaskPatchRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        TaskResponse patchedTask = taskService.patchTask(id, request, currentUserId);
        return ResponseEntity.ok(patchedTask);
    }


     // Delete Delete a task by ID

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable UUID id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}