<template>
  <div class="tasks-view">
    <div class="header">
      <h1>Tasks</h1>
      <v-btn color="primary" prepend-icon="mdi-plus" @click="openCreateDialog">
        New Task
      </v-btn>
    </div>
    
    <!-- Search and Filters Bar -->
    <v-card class="pa-4 mb-4" variant="outlined">
      <v-row dense align="center">
        <v-col cols="12" sm="3">
          <v-text-field
            v-model="search"
            label="Search by title..."
            prepend-inner-icon="mdi-magnify"
            density="compact"
            variant="outlined"
            hide-details
            clearable
            @update:modelValue="debounceSearch"
          />
        </v-col>
        <v-col cols="12" sm="3">
          <v-select
            v-model="selectedProject"
            :items="[{ id: '', name: 'All Projects' }, ...availableProjects]"
            item-title="name"
            item-value="id"
            label="Filter Project"
            density="compact"
            variant="outlined"
            hide-details
            @update:modelValue="onFilterChange"
          />
        </v-col>
        <v-col cols="12" sm="2">
          <v-select
            v-model="selectedStatus"
            :items="['ALL', 'TODO', 'IN_PROGRESS', 'COMPLETED']"
            label="Filter Status"
            density="compact"
            variant="outlined"
            hide-details
            @update:modelValue="onFilterChange"
          />
        </v-col>
        <v-col cols="12" sm="2">
          <v-select
            v-model="selectedPriority"
            :items="['ALL', 'LOW', 'MEDIUM', 'HIGH', 'URGENT']"
            label="Filter Priority"
            density="compact"
            variant="outlined"
            hide-details
            @update:modelValue="onFilterChange"
          />
        </v-col>
        <v-col cols="12" sm="2">
          <v-select
            v-model="selectedSort"
            :items="sortOptions"
            item-title="title"
            item-value="value"
            label="Sort By"
            density="compact"
            variant="outlined"
            hide-details
            @update:modelValue="onFilterChange"
          />
        </v-col>
      </v-row>
    </v-card>
    
    <!-- Tasks Table -->
    <v-data-table
      :headers="headers"
      :items="tasks"
      :loading="loading"
      :items-per-page="-1"
      hide-default-footer
    >
      <template #[`item.title`]="{ item }">
        <a href="#" @click.prevent="goToTask(item.id)" class="text-primary font-weight-bold text-decoration-none">
          {{ item.title }}
        </a>
      </template>
      <template #[`item.projectId`]="{ item }">
        <v-chip size="small" color="primary" variant="tonal">
          {{ getProjectName(item.projectId) }}
        </v-chip>
      </template>
      <template #[`item.createdBy`]="{ item }">
        {{ getCreatedByName(item.createdBy) }}
      </template>
      <template #[`item.dueDate`]="{ item }">
        {{ formatDueDate(item.dueDate) }}
      </template>
      <template #[`item.status`]="{ item }">
        <v-chip size="small" :color="getStatusColor(item.status)" variant="elevated">
          {{ item.status }}
        </v-chip>
      </template>
      <template #[`item.priority`]="{ item }">
        <v-chip size="small" :color="getPriorityColor(item.priority)" variant="tonal">
          {{ item.priority }}
        </v-chip>
      </template>
      <template #[`item.actions`]="{ item }">
        <div class="d-flex flex-nowrap align-center justify-end">
          <v-btn icon size="small" density="compact" variant="text" color="primary" @click="goToTask(item.id)" title="View details" aria-label="View task details">
            <ActionIcon name="view" />
          </v-btn>
          <v-btn icon size="small" density="compact" variant="text" color="secondary" @click="editTask(item)" title="Edit task" aria-label="Edit task">
            <ActionIcon name="edit" />
          </v-btn>
          <v-btn icon size="small" density="compact" variant="text" color="error" @click="deleteTask(item)" title="Delete task" aria-label="Delete task">
            <ActionIcon name="delete" />
          </v-btn>
        </div>
      </template>
    </v-data-table>
    
    <!-- Pagination -->
    <v-pagination
      v-model="page"
      :length="totalPages"
      @update:modelValue="fetchTasks"
    />
    
    <!-- Create/Edit Dialog -->
    <v-dialog v-model="showCreateDialog" max-width="500">
      <v-card>
        <v-card-title>{{ isEdit ? 'Edit' : 'Create' }} Task</v-card-title>
        <v-card-text>
          <v-select
            v-model="form.projectId"
            :items="availableProjects"
            item-title="name"
            item-value="id"
            label="Project *"
            required
            class="mb-2"
          />
          <v-text-field v-model="form.title" label="Title *" required />
          <v-text-field
            v-model="form.dueDate"
            type="datetime-local"
            label="Due date (optional)"
            prepend-inner-icon="mdi-calendar-clock"
            clearable
          />
          <v-select
            v-model="form.assignedTo"
            :items="availableUsers"
            item-title="username"
            item-value="id"
            label="Assign to"
            clearable
          />
          <v-textarea v-model="form.description" label="Description" />
          <v-select
            v-model="form.status"
            :items="['TODO', 'IN_PROGRESS', 'COMPLETED']"
            label="Status"
          />
          <v-select
            v-model="form.priority"
            :items="['LOW', 'MEDIUM', 'HIGH', 'URGENT']"
            label="Priority"
          />
        </v-card-text>
        <v-card-actions>
          <v-btn @click="showCreateDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveTask">Save</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <ConfirmDeleteDialog
      v-model="showDeleteDialog"
      title="Delete task?"
      :message="`Are you sure you want to delete ${taskToDelete?.title ?? 'this task'}? This action cannot be undone.`"
      :loading="deleting"
      @confirm="confirmDeleteTask"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useTaskStore } from '../stores/taskStore';
import { useToastStore } from '../stores/toastStore';
import { projectService } from '../services/projectService';
import { userService } from '../services/userService';
import ActionIcon from '../components/ActionIcon.vue';
import ConfirmDeleteDialog from '../components/ConfirmDeleteDialog.vue';
import type { Task, TaskCreateRequest, Project, User } from '../types';

const router = useRouter();
const taskStore = useTaskStore();
const toast = useToastStore();
const tasks = ref<Task[]>([]);
const availableProjects = ref<Project[]>([]);
const availableUsers = ref<User[]>([]);
const loading = ref(false);
const search = ref('');
const page = ref(1);
const totalPages = ref(1);

const selectedProject = ref('');
const selectedStatus = ref('ALL');
const selectedPriority = ref('ALL');
const selectedSort = ref('title,asc');

const showCreateDialog = ref(false);
const showDeleteDialog = ref(false);
const deleting = ref(false);
const taskToDelete = ref<Task | null>(null);
const isEdit = ref(false);
const currentId = ref('');
const form = ref<TaskCreateRequest>({ title: '', description: '', status: 'TODO', priority: 'MEDIUM', projectId: '' });

const sortOptions = [
  { title: 'Title (A-Z)', value: 'title,asc' },
  { title: 'Title (Z-A)', value: 'title,desc' },
  { title: 'Status', value: 'status,asc' },
  { title: 'Priority', value: 'priority,asc' },
  { title: 'Newest First', value: 'createdAt,desc' },
  { title: 'Oldest First', value: 'createdAt,asc' }
];

const headers = [
  { title: 'Title', key: 'title' },
  { title: 'Project', key: 'projectId' },
  { title: 'Created By', key: 'createdBy' },
  { title: 'Due Date', key: 'dueDate' },
  { title: 'Description', key: 'description' },
  { title: 'Status', key: 'status' },
  { title: 'Priority', key: 'priority' },
  { title: 'Actions', key: 'actions', sortable: false, align: 'end' as const, width: 120 }
];

const loadProjects = async () => {
  try {
    const res = await projectService.getAll({ page: 0, size: 100 });
    const data = res.data as any;
    if (Array.isArray(data)) {
      availableProjects.value = data;
    } else if (data?.content) {
      availableProjects.value = data.content;
    }
  } catch (err) {
    console.error('Failed to load projects for dropdown:', err);
  }
};

const loadUsers = async () => {
  try {
    const response = await userService.getAll({ page: 0, size: 100 });
    availableUsers.value = response.data.content;
  } catch (err) {
    console.error('Failed to load users for task assignment:', err);
  }
};

const getProjectName = (projectId: string) => {
  if (!projectId) return '—';
  const found = availableProjects.value.find(p => p.id === projectId);
  return found ? found.name : projectId;
};

const getCreatedByName = (keycloakId?: string) => {
  if (!keycloakId) return '—';
  return availableUsers.value.find((user) => user.keycloakId === keycloakId)?.username || 'Unknown user';
};

const formatDueDate = (dueDate?: string) => {
  if (!dueDate) return '—';
  const date = new Date(dueDate);
  return Number.isNaN(date.getTime()) ? dueDate : date.toLocaleString();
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

onMounted(() => {
  fetchTasks();
  loadProjects();
  loadUsers();
});

let debounceTimer: any = null;
const debounceSearch = () => {
  clearTimeout(debounceTimer);
  debounceTimer = setTimeout(() => {
    page.value = 1;
    fetchTasks();
  }, 300);
};

const onFilterChange = () => {
  page.value = 1;
  fetchTasks();
};

const goToTask = (id: string) => {
  router.push({ name: 'TaskDetail', params: { id } });
};

const fetchTasks = async (newPage?: number) => {
  loading.value = true;
  const targetPage = typeof newPage === 'number' ? newPage : page.value;
  await taskStore.fetchTasks({
    page: Math.max(0, targetPage - 1),
    size: 5,
    title: search.value || undefined,
    projectId: selectedProject.value || undefined,
    status: selectedStatus.value === 'ALL' ? undefined : selectedStatus.value,
    priority: selectedPriority.value === 'ALL' ? undefined : selectedPriority.value,
    sort: selectedSort.value
  });
  tasks.value = taskStore.tasks;
  totalPages.value = taskStore.pagination.totalPages;
  loading.value = false;
};

const openCreateDialog = () => {
  isEdit.value = false;
  currentId.value = '';
  form.value = {
    title: '',
    description: '',
    status: 'TODO',
    priority: 'MEDIUM',
    projectId: availableProjects.value[0]?.id || '',
    assignedTo: undefined,
    dueDate: undefined
  };
  showCreateDialog.value = true;
};

const editTask = (task: Task) => {
  isEdit.value = true;
  currentId.value = task.id;
  form.value = {
    title: task.title,
    description: task.description || '',
    status: task.status,
    priority: task.priority,
    projectId: task.projectId,
    assignedTo: task.assignedTo || '',
    dueDate: task.dueDate?.slice(0, 16)
  };
  showCreateDialog.value = true;
};

const saveTask = async () => {
  if (!form.value.projectId) {
    alert('Please select a project');
    return;
  }
  if (!form.value.title || form.value.title.trim() === '') {
    alert('Task title is required');
    return;
  }
  const wasEditing = isEdit.value;
  const request = {
    ...form.value,
    status: form.value.status ?? 'TODO',
    priority: form.value.priority ?? 'MEDIUM',
    assignedTo: form.value.assignedTo || undefined,
    dueDate: form.value.dueDate ? `${form.value.dueDate}:00` : undefined
  };
  try {
    if (wasEditing) {
      await taskStore.updateTask(currentId.value, request);
    } else {
      await taskStore.createTask(request);
    }
    await fetchTasks(page.value);
    showCreateDialog.value = false;
    isEdit.value = false;
    currentId.value = '';
    form.value = { title: '', description: '', status: 'TODO', priority: 'MEDIUM', projectId: '' };
    toast.success(wasEditing ? 'Task updated successfully.' : 'Task created successfully.');
  } catch (error: any) {
    toast.error(error.response?.data?.message || (wasEditing ? 'Failed to update task.' : 'Failed to create task.'));
  }
};

const deleteTask = (task: Task) => {
  taskToDelete.value = task;
  showDeleteDialog.value = true;
};

const confirmDeleteTask = async () => {
  if (!taskToDelete.value || deleting.value) return;
  deleting.value = true;
  try {
    await taskStore.deleteTask(taskToDelete.value.id);
    showDeleteDialog.value = false;
    await fetchTasks(page.value);
    toast.success('Task deleted successfully.');
  } catch (error: any) {
    toast.error(error.response?.data?.message || 'Failed to delete task.');
  } finally {
    deleting.value = false;
    if (!showDeleteDialog.value) taskToDelete.value = null;
  }
};
</script>
