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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;

    @Spy
    private TaskMapper taskMapper = new TaskMapper();

    @InjectMocks
    private TaskService taskService;

    private UUID taskId;
    private UUID projectId;
    private UUID userId;
    private UUID actorId;
    private TaskCreateRequest createRequest;
    private Task testTask;

    @BeforeEach
    void setUp() {
        taskId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        userId = UUID.randomUUID();
        actorId = UUID.randomUUID();
        createRequest = new TaskCreateRequest(projectId, userId, "Test Task", "Desc", Status.TODO, Priority.HIGH, null);
        testTask = Task.builder()
                .id(taskId)
                .projectId(projectId)
                .assignedTo(userId)
                .title("Test Task")
                .description("Desc")
                .status(Status.TODO)
                .priority(Priority.HIGH)
                .createdBy(actorId)
                .updatedBy(actorId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Create task successfully")
    void createTask_Success() {
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRepository.existsById(userId)).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        TaskResponse response = taskService.createTask(createRequest, actorId);

        assertThat(response).isNotNull();
        assertThat(response.title()).isEqualTo("Test Task");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("Create task fails when project not found")
    void createTask_ProjectNotFound() {
        when(projectRepository.existsById(projectId)).thenReturn(false);

        assertThatThrownBy(() -> taskService.createTask(createRequest, actorId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Project not found");
    }

    @Test
    @DisplayName("Create task fails when assigned user not found")
    void createTask_UserNotFound() {
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThatThrownBy(() -> taskService.createTask(createRequest, actorId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Assigned user not found");
    }

    @Test
    @DisplayName("Create task rejects a blank title before querying references")
    void createTask_BlankTitle() {
        TaskCreateRequest request = new TaskCreateRequest(projectId, userId, " ", null, null, null, null);

        assertThatThrownBy(() -> taskService.createTask(request, actorId))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Task title");

        verifyNoInteractions(projectRepository, userRepository, taskRepository);
    }

    @Test
    @DisplayName("Get all tasks with pagination")
    void getAllTasks_Success() {
        when(taskRepository.findAll(any(org.springframework.data.domain.Pageable.class))).thenReturn(org.springframework.data.domain.Page.<com.example.tasktracker.model.entity.Task>empty());

        var response = taskService.getAllTasks(null, null, null, null, null, org.springframework.data.domain.PageRequest.of(0, 5));

        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Get task by ID successfully")
    void getTaskById_Success() {
        when(taskRepository.findById(taskId)).thenReturn(java.util.Optional.of(testTask));

        TaskResponse response = taskService.getTaskById(taskId);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(taskId);
    }

    @Test
    @DisplayName("Get task by ID throws when not found")
    void getTaskById_NotFound() {
        when(taskRepository.findById(taskId)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(taskId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Replace task successfully")
    void replaceTask_Success() {
        TaskUpdateRequest updateRequest = new TaskUpdateRequest(projectId, userId, "Updated", "Desc", Status.IN_PROGRESS, Priority.LOW, null);
        when(taskRepository.findById(taskId)).thenReturn(java.util.Optional.of(testTask));
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRepository.existsById(userId)).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        TaskResponse response = taskService.replaceTask(taskId, updateRequest, actorId);

        assertThat(response).isNotNull();
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("Patch task successfully")
    void patchTask_Success() {
        TaskPatchRequest patchRequest = new TaskPatchRequest(null, null, "Patched", null, Status.COMPLETED, null, null);
        when(taskRepository.findById(taskId)).thenReturn(java.util.Optional.of(testTask));
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRepository.existsById(userId)).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        TaskResponse response = taskService.patchTask(taskId, patchRequest, actorId);

        assertThat(response).isNotNull();
        assertThat(response.projectId()).isEqualTo(projectId);
        assertThat(response.assignedTo()).isEqualTo(userId);
        assertThat(response.description()).isEqualTo("Desc");
        assertThat(response.title()).isEqualTo("Patched");
        assertThat(response.status()).isEqualTo(Status.COMPLETED);
        assertThat(response.priority()).isEqualTo(Priority.HIGH);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("Get all tasks uses visibility query for scoped users")
    void getAllTasks_ScopedUser() {
        var pageable = org.springframework.data.domain.PageRequest.of(0, 5);
        when(taskRepository.findVisibleToUser(actorId, actorId, projectId, Status.TODO,
                Priority.HIGH, "Task", pageable))
                .thenReturn(org.springframework.data.domain.Page.empty());

        var response = taskService.getAllTasks(projectId, null, Status.TODO, "Task", Priority.HIGH,
                pageable, actorId, actorId, false);

        assertThat(response.getContent()).isEmpty();
        verify(taskRepository).findVisibleToUser(actorId, actorId, projectId, Status.TODO,
                Priority.HIGH, "Task", pageable);
    }

    @Test
    @DisplayName("Delete task successfully")
    void deleteTask_Success() {
        when(taskRepository.existsById(taskId)).thenReturn(true);

        taskService.deleteTask(taskId);

        verify(taskRepository).deleteById(taskId);
    }

    @Test
    @DisplayName("Delete task throws when not found")
    void deleteTask_NotFound() {
        when(taskRepository.existsById(taskId)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(taskId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
