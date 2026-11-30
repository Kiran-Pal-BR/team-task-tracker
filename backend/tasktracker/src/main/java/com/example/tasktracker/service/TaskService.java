package com.example.tasktracker.service;
import com.example.tasktracker.dto.TaskCreateRequest;
import com.example.tasktracker.dto.TaskPatchRequest;
import com.example.tasktracker.dto.TaskResponse;
import com.example.tasktracker.dto.TaskUpdateRequest;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.mapper.TaskMapper;
import com.example.tasktracker.model.entity.Task;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import com.example.tasktracker.repository.ProjectRepository;
import com.example.tasktracker.repository.TaskRepository;
import com.example.tasktracker.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository,
                       ProjectRepository projectRepository,
                       UserRepository userRepository,
                       TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
    }

    //Create new task
    @Transactional
    public TaskResponse createTask(TaskCreateRequest request, UUID currentUserId) {
        if (request == null) {
            throw new BadRequestException("Task payload cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }
        if (request.title() == null || request.title().isBlank()) {
            throw new BadRequestException("Task title cannot be null or blank");
        }

        validateReferences(request.projectId(), request.assignedTo());

        Task task = taskMapper.toEntity(request, currentUserId);
        if (task.getId() == null) {
            task.setId(UUID.randomUUID());
        }
        if (task.getStatus() == null) {
            task.setStatus(Status.TODO);
        }
        if (task.getPriority() == null) {
            task.setPriority(Priority.MEDIUM);
        }

        return taskMapper.toResponse(taskRepository.save(task));
    }

    //Retrieve all tasks with pagination, filtering, and sorting
    public Page<TaskResponse> getAllTasks(
            UUID projectId, UUID assignedTo, Status status,
            String title, Priority priority, Pageable pageable) {

        Page<Task> tasks;

        if (projectId != null && status != null) {
            tasks = taskRepository.findByProjectIdAndStatus(projectId, status, pageable);
        } else if (projectId != null && priority != null) {
            tasks = taskRepository.findByProjectIdAndPriority(projectId, priority, pageable);
        } else if (projectId != null) {
            tasks = taskRepository.findByProjectId(projectId, pageable);
        } else if (assignedTo != null) {
            tasks = taskRepository.findByAssignedTo(assignedTo, pageable);
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status, pageable);
        } else if (priority != null) {
            tasks = taskRepository.findByPriority(priority, pageable);
        } else if (title != null && !title.isBlank()) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(title, pageable);
        } else {
            tasks = taskRepository.findAll(pageable);
        }

        return tasks.map(taskMapper::toResponse);
    }

    public Page<TaskResponse> getAllTasks(
            UUID projectId, UUID assignedTo, Status status, String title, Priority priority,
            Pageable pageable, UUID userId, UUID keycloakId, boolean canViewAll) {
        if (!canViewAll && assignedTo == null) {
            return taskRepository.findVisibleToUser(userId, keycloakId, projectId, status, priority, title, pageable)
                    .map(taskMapper::toResponse);
        }
        return taskRepository.findMatchingTasks(canViewAll, userId, keycloakId, projectId, assignedTo,
                        status, priority, title, pageable)
                .map(taskMapper::toResponse);
    }

    //Retrieve a task by Id
    public TaskResponse getTaskById(UUID id) {
        if (id == null) {
            throw new BadRequestException("Task ID cannot be null");
        }
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.toResponse(task);
    }

    public TaskResponse getTaskById(UUID id, UUID userId, UUID keycloakId, boolean canViewAll) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        if (!canViewAll && !Objects.equals(userId, task.getAssignedTo())
                && !Objects.equals(keycloakId, task.getCreatedBy())) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        return taskMapper.toResponse(task);
    }

    //PUT Full replacement of an existing task.
    @Transactional
    public TaskResponse replaceTask(UUID id, TaskUpdateRequest request, UUID currentUserId) {
        if (id == null) {
            throw new BadRequestException("Task ID cannot be null");
        }
        if (request == null) {
            throw new BadRequestException("Updated task details cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }
        if (request.title() == null || request.title().isBlank()) {
            throw new BadRequestException("Task title cannot be null or blank");
        }

        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        validateReferences(request.projectId(), request.assignedTo());

        taskMapper.updateEntity(existingTask, request, currentUserId);
        return taskMapper.toResponse(taskRepository.save(existingTask));
    }

    //Patch Partial update of an existing task.
    @Transactional
    public TaskResponse patchTask(UUID id, TaskPatchRequest request, UUID currentUserId) {
        if (id == null) {
            throw new BadRequestException("Task ID cannot be null");
        }
        if (request == null) {
            throw new BadRequestException("Updated task details cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }

        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        UUID targetProjectId = request.projectId() != null
                ? request.projectId()
                : existingTask.getProjectId();
        UUID targetAssignedTo = request.assignedTo() != null
                ? request.assignedTo()
                : existingTask.getAssignedTo();

        validateReferences(targetProjectId, targetAssignedTo);

        if (request.title() != null && request.title().isBlank()) {
            throw new BadRequestException("Task title cannot be blank");
        }
        taskMapper.applyPatch(existingTask, request, currentUserId);
        return taskMapper.toResponse(taskRepository.save(existingTask));
    }

    //Delete by ID
    @Transactional
    public void deleteTask(UUID id) {
        if (id == null) {
            throw new BadRequestException("Task ID cannot be null for deletion");
        }
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    private void validateReferences(UUID projectId, UUID assignedTo) {
        if (projectId == null) {
            throw new BadRequestException("Project ID cannot be null");
        }
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        if (assignedTo != null && !userRepository.existsById(assignedTo)) {
            throw new ResourceNotFoundException("Assigned user not found with id: " + assignedTo);
        }
    }


}
