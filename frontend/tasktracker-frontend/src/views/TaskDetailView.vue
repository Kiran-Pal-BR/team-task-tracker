<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { taskService } from '../services/taskService';
import { projectService } from '../services/projectService';
import { userService } from '../services/userService';
import { useToastStore } from '../stores/toastStore';
import ConfirmDeleteDialog from '../components/ConfirmDeleteDialog.vue';
import type { Task, Project, User, TaskUpdateRequest } from '../types';

const route = useRoute();
const router = useRouter();
const toast = useToastStore();

const taskId = route.params.id as string;
const task = ref<Task | null>(null);
const project = ref<Project | null>(null);
const assignedUser = ref<User | null>(null);
const availableUsers = ref<User[]>([]);
const loading = ref(true);

const showEditDialog = ref(false);
const showDeleteDialog = ref(false);
const deleting = ref(false);
const editForm = ref<TaskUpdateRequest>({
  title: '',
  description: '',
  status: 'TODO',
  priority: 'MEDIUM',
  projectId: ''
});

onMounted(async () => {
  await Promise.all([loadTaskDetails(), loadUsers()]);
});

const loadUsers = async () => {
  try {
    const response = await userService.getAll({ page: 0, size: 100 });
    availableUsers.value = response.data.content;
  } catch (err) {
    console.warn('Could not load users for task assignment:', err);
  }
};

const getCreatedByName = (keycloakId?: string) => {
  if (!keycloakId) return '—';
  return availableUsers.value.find((user) => user.keycloakId === keycloakId)?.username || 'Unknown user';
};

const loadTaskDetails = async () => {
  loading.value = true;
  try {
    const taskRes = await taskService.getById(taskId);
    task.value = taskRes.data;

    editForm.value = {
      title: task.value.title,
      description: task.value.description || '',
      status: task.value.status,
      priority: task.value.priority,
      projectId: task.value.projectId,
      assignedTo: task.value.assignedTo,
      dueDate: task.value.dueDate?.slice(0, 16)
    };

    if (task.value.projectId) {
      try {
        const projRes = await projectService.getById(task.value.projectId);
        project.value = projRes.data;
      } catch (err) {
        console.warn('Could not fetch project details:', err);
      }
    }

    if (task.value.assignedTo) {
      try {
        const userRes = await userService.getById(task.value.assignedTo);
        assignedUser.value = userRes.data;
      } catch (err) {
        console.warn('Could not fetch assigned user details:', err);
      }
    }
  } catch (err) {
    console.error('Failed to load task:', err);
  } finally {
    loading.value = false;
  }
};

const handleUpdateTask = async () => {
  try {
    await taskService.update(taskId, {
      ...editForm.value,
      assignedTo: editForm.value.assignedTo || undefined,
      dueDate: editForm.value.dueDate ? `${editForm.value.dueDate}:00` : undefined
    });
    showEditDialog.value = false;
    await loadTaskDetails();
    toast.success('Task updated successfully.');
  } catch (err) {
    console.error('Failed to update task:', err);
    toast.error((err as any).response?.data?.message || 'Failed to update task.');
  }
};

const handleDeleteTask = async () => {
  if (deleting.value) return;
  deleting.value = true;
  try {
    await taskService.delete(taskId);
    showDeleteDialog.value = false;
    toast.success('Task deleted successfully.');
    router.push({ name: 'Tasks' });
  } catch (err) {
    console.error('Failed to delete task:', err);
    toast.error((err as any).response?.data?.message || 'Failed to delete task.');
  } finally {
    deleting.value = false;
  }
};

const goBack = () => {
  router.push({ name: 'Tasks' });
};

const getStatusColor = (status?: string) => {
  switch (status) {
    case 'COMPLETED': return 'success';
    case 'IN_PROGRESS': return 'warning';
    default: return 'info';
  }
};

const getPriorityColor = (priority?: string) => {
  switch (priority) {
    case 'HIGH': return 'error';
    case 'URGENT': return 'error';
    case 'MEDIUM': return 'warning';
    default: return 'grey';
  }
};
</script>

<template>
  <div class="task-detail-container pa-4">
    <div class="d-flex align-center justify-space-between mb-4">
      <v-btn prepend-icon="mdi-arrow-left" variant="tonal" @click="goBack">
        Back to Tasks
      </v-btn>
      <div v-if="task">
        <v-btn color="primary" class="mr-2" prepend-icon="mdi-pencil" @click="showEditDialog = true">
          Edit Task
        </v-btn>
        <v-btn color="error" variant="outlined" prepend-icon="mdi-delete" @click="showDeleteDialog = true">
          Delete Task
        </v-btn>
      </div>
    </div>

    <v-progress-linear v-if="loading" indeterminate color="primary" class="mb-4" />

    <v-card v-else-if="task" elevation="2" class="pa-6">
      <div class="d-flex align-center justify-space-between mb-3 flex-wrap gap-2">
        <h1 class="text-h4 font-weight-bold">{{ task.title }}</h1>
        <div class="d-flex gap-2">
          <v-chip :color="getStatusColor(task.status)" variant="elevated">
            {{ task.status }}
          </v-chip>
          <v-chip :color="getPriorityColor(task.priority)" variant="tonal">
            Priority: {{ task.priority }}
          </v-chip>
        </div>
      </div>

      <p class="text-caption text-grey mb-4">Task ID: {{ task.id }}</p>

      <v-divider class="my-4" />

      <v-row class="mb-4">
        <v-col cols="12" md="6">
          <h3 class="text-subtitle-2 text-grey-darken-1 mb-1">Associated Project</h3>
          <div v-if="project">
            <router-link :to="{ name: 'ProjectDetail', params: { id: project.id } }" class="text-h6 text-primary text-decoration-none font-weight-medium">
              📁 {{ project.name }}
            </router-link>
            <p v-if="project.description" class="text-body-2 text-grey mt-1">{{ project.description }}</p>
          </div>
          <div v-else class="text-body-1 text-grey font-italic">
            Project ID: {{ task.projectId }}
          </div>
        </v-col>

        <v-col cols="12" md="6">
          <h3 class="text-subtitle-2 text-grey-darken-1 mb-1">Assigned To</h3>
          <div v-if="assignedUser" class="d-flex align-center">
            <v-avatar color="primary" size="32" class="mr-2">
              <span class="text-white text-caption">{{ assignedUser.username.charAt(0).toUpperCase() }}</span>
            </v-avatar>
            <div>
              <p class="text-body-1 font-weight-medium mb-0">{{ assignedUser.username }}</p>
              <p class="text-caption text-grey mb-0">{{ assignedUser.email }}</p>
            </div>
          </div>
          <p v-else class="text-body-1 text-grey font-italic">Unassigned</p>
        </v-col>
        <v-col v-if="task.dueDate" cols="12" md="6">
          <h3 class="text-subtitle-2 text-grey-darken-1 mb-1">Due Date</h3>
          <p class="text-body-1">{{ new Date(task.dueDate).toLocaleString() }}</p>
        </v-col>
        <v-col cols="12" md="6">
          <h3 class="text-subtitle-2 text-grey-darken-1 mb-1">Created By</h3>
          <p class="text-body-1">{{ getCreatedByName(task.createdBy) }}</p>
        </v-col>
      </v-row>

      <v-divider class="my-4" />

      <div class="mb-6">
        <h3 class="text-subtitle-2 text-grey-darken-1 mb-2">Description</h3>
        <v-sheet class="pa-4 bg-grey-lighten-4 rounded" min-height="80">
          <p v-if="task.description" class="text-body-1 mb-0" style="white-space: pre-wrap;">{{ task.description }}</p>
          <p v-else class="text-grey font-italic mb-0">No description provided.</p>
        </v-sheet>
      </div>

      <v-divider class="my-4" />

      <v-row dense class="text-caption text-grey">
        <v-col cols="12" sm="6" v-if="task.createdAt">
          <span>Created: {{ new Date(task.createdAt).toLocaleString() }}</span>
        </v-col>
        <v-col cols="12" sm="6" v-if="task.updatedAt">
          <span>Last Updated: {{ new Date(task.updatedAt).toLocaleString() }}</span>
        </v-col>
      </v-row>
    </v-card>

    <v-alert v-else type="error" variant="tonal" class="mt-4">
      Task not found with ID: {{ taskId }}
    </v-alert>

    <ConfirmDeleteDialog
      v-model="showDeleteDialog"
      title="Delete task?"
      :message="`Are you sure you want to delete ${task?.title ?? 'this task'}? This action cannot be undone.`"
      :loading="deleting"
      @confirm="handleDeleteTask"
    />

    <!-- Edit Dialog -->
    <v-dialog v-model="showEditDialog" max-width="600">
      <v-card class="pa-4">
        <v-card-title class="text-h6">Edit Task</v-card-title>
        <v-card-text>
          <v-text-field v-model="editForm.title" label="Title *" required class="mb-2" />
          <v-text-field
            v-model="editForm.dueDate"
            type="datetime-local"
            label="Due date (optional)"
            prepend-inner-icon="mdi-calendar-clock"
            clearable
            class="mb-2"
          />
          <v-textarea v-model="editForm.description" label="Description" rows="3" class="mb-2" />
          <v-select
            v-model="editForm.assignedTo"
            :items="availableUsers"
            item-title="username"
            item-value="id"
            label="Assign to"
            clearable
            class="mb-2"
          />
          <v-select
            v-model="editForm.status"
            :items="['TODO', 'IN_PROGRESS', 'COMPLETED']"
            label="Status"
            class="mb-2"
          />
          <v-select
            v-model="editForm.priority"
            :items="['LOW', 'MEDIUM', 'HIGH', 'URGENT']"
            label="Priority"
            class="mb-2"
          />
        </v-card-text>
        <v-card-actions class="justify-end">
          <v-btn variant="text" @click="showEditDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="handleUpdateTask">Save Changes</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<style scoped>
.task-detail-container {
  max-width: 900px;
  margin: 0 auto;
}
.gap-2 {
  gap: 0.5rem;
}
</style>
