<template>
  <div class="projects-view">
    <div class="header">
      <h1>Projects</h1>
      <v-btn color="primary" prepend-icon="mdi-plus" @click="showCreateDialog = true">
        New Project
      </v-btn>
    </div>
    
    <!-- Search and Filter Bar -->
    <v-card class="pa-4 mb-4" variant="outlined">
      <v-row dense align="center">
        <v-col cols="12" sm="8">
          <v-text-field
            v-model="search"
            label="Search projects by name..."
            prepend-inner-icon="mdi-magnify"
            density="compact"
            variant="outlined"
            hide-details
            clearable
            @update:modelValue="debounceSearch"
          />
        </v-col>
        <v-col cols="12" sm="4">
          <v-select
            v-model="selectedSort"
            :items="sortOptions"
            item-title="title"
            item-value="value"
            label="Sort By"
            density="compact"
            variant="outlined"
            hide-details
            @update:modelValue="onSortChange"
          />
        </v-col>
      </v-row>
    </v-card>
    
    <!-- Projects Table -->
    <v-data-table
      :headers="headers"
      :items="projects"
      :loading="loading"
      :items-per-page="-1"
      hide-default-footer
    >
      <template #[`item.name`]="{ item }">
        <a href="#" @click.prevent="goToProject(item.id)" class="d-inline-flex align-center ga-2 text-primary font-weight-bold text-decoration-none">
          <v-icon size="small">mdi-folder-outline</v-icon>{{ item.name }}
        </a>
      </template>
      <template #[`item.createdAt`]="{ item }">
        <span>{{ item.createdAt ? new Date(item.createdAt).toLocaleDateString() : '—' }}</span>
      </template>
      <template #[`item.createdBy`]="{ item }">
        <span>{{ getCreatedByName(item.createdBy) }}</span>
      </template>
      <template #[`item.actions`]="{ item }">
        <v-btn icon size="small" variant="text" color="primary" @click="goToProject(item.id)" title="View project details" aria-label="View project details">
          <ActionIcon name="view" />
        </v-btn>
        <v-btn icon size="small" variant="text" color="secondary" @click="editProject(item)" title="Edit project" aria-label="Edit project">
          <ActionIcon name="edit" />
        </v-btn>
        <v-btn icon size="small" variant="text" color="error" @click="deleteProject(item)" title="Delete project" aria-label="Delete project">
          <ActionIcon name="delete" />
        </v-btn>
      </template>
    </v-data-table>
    
    <!-- Pagination -->
    <v-pagination
      v-model="page"
      :length="totalPages"
      @update:modelValue="fetchProjects"
    />
    
    <!-- Create/Edit Dialog -->
    <v-dialog v-model="showCreateDialog" max-width="500">
      <v-card>
        <v-card-title>{{ isEdit ? 'Edit' : 'Create' }} Project</v-card-title>
        <v-card-text>
          <v-text-field v-model="form.name" label="Name" required />
          <v-textarea v-model="form.description" label="Description" />
        </v-card-text>
        <v-card-actions>
          <v-btn @click="showCreateDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveProject">Save</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <ConfirmDeleteDialog
      v-model="showDeleteDialog"
      title="Delete project?"
      :message="`Are you sure you want to delete ${projectToDelete?.name ?? 'this project'}? This action cannot be undone.`"
      :loading="deleting"
      @confirm="confirmDeleteProject"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useProjectStore } from '../stores/projectStore';
import { useToastStore } from '../stores/toastStore';
import { userService } from '../services/userService';
import ActionIcon from '../components/ActionIcon.vue';
import ConfirmDeleteDialog from '../components/ConfirmDeleteDialog.vue';
import type { Project, ProjectCreateRequest, User } from '../types';

const router = useRouter();
const projectStore = useProjectStore();
const toast = useToastStore();
const projects = ref<Project[]>([]);
const users = ref<User[]>([]);
const loading = ref(false);
const search = ref('');
const page = ref(1);
const totalPages = ref(1);
const selectedSort = ref('name,asc');
const showCreateDialog = ref(false);
const showDeleteDialog = ref(false);
const deleting = ref(false);
const projectToDelete = ref<Project | null>(null);
const isEdit = ref(false);
const currentId = ref('');
const form = ref<ProjectCreateRequest>({ name: '', description: '' });

const sortOptions = [
  { title: 'Name (A-Z)', value: 'name,asc' },
  { title: 'Name (Z-A)', value: 'name,desc' },
  { title: 'Newest First', value: 'createdAt,desc' },
  { title: 'Oldest First', value: 'createdAt,asc' }
];

const headers = [
  { title: 'Name', key: 'name' },
  { title: 'Description', key: 'description' },
  { title: 'Created By', key: 'createdBy' },
  { title: 'Created', key: 'createdAt' },
  { title: 'Actions', key: 'actions', sortable: false, align: 'end' as const }
];

onMounted(() => {
  fetchProjects();
  loadUsers();
});

const loadUsers = async () => {
  try {
    const response = await userService.getAll({ page: 0, size: 100 });
    users.value = response.data.content;
  } catch (error) {
    console.error('Failed to load users for creator names:', error);
  }
};

const getCreatedByName = (keycloakId?: string) => {
  if (!keycloakId) return '—';
  return users.value.find((user) => user.keycloakId === keycloakId)?.username || 'Unknown user';
};

let debounceTimer: any = null;
const debounceSearch = () => {
  clearTimeout(debounceTimer);
  debounceTimer = setTimeout(() => {
    page.value = 1;
    fetchProjects();
  }, 300);
};

const onSortChange = () => {
  page.value = 1;
  fetchProjects();
};

const goToProject = (id: string) => {
  router.push({ name: 'ProjectDetail', params: { id } });
};

const fetchProjects = async (newPage?: number) => {
  loading.value = true;
  const targetPage = typeof newPage === 'number' ? newPage : page.value;
  await projectStore.fetchProjects({
    page: Math.max(0, targetPage - 1),
    size: 5,
    sort: selectedSort.value,
    name: search.value
  });
  projects.value = projectStore.projects;
  totalPages.value = projectStore.pagination.totalPages;
  loading.value = false;
};

const editProject = (project: Project) => {
  isEdit.value = true;
  currentId.value = project.id;
  form.value = { name: project.name, description: project.description || '' };
  showCreateDialog.value = true;
};

const saveProject = async () => {
  const wasEditing = isEdit.value;
  try {
    if (wasEditing) {
      await projectStore.updateProject(currentId.value, form.value);
    } else {
      await projectStore.createProject(form.value);
    }
    await fetchProjects(page.value);
    showCreateDialog.value = false;
    isEdit.value = false;
    currentId.value = '';
    form.value = { name: '', description: '' };
    toast.success(wasEditing ? 'Project updated successfully.' : 'Project created successfully.');
  } catch (error: any) {
    toast.error(error.response?.data?.message || (wasEditing ? 'Failed to update project.' : 'Failed to create project.'));
  }
};

const deleteProject = (project: Project) => {
  projectToDelete.value = project;
  showDeleteDialog.value = true;
};

const confirmDeleteProject = async () => {
  if (!projectToDelete.value || deleting.value) return;
  deleting.value = true;
  try {
    await projectStore.deleteProject(projectToDelete.value.id);
    showDeleteDialog.value = false;
    await fetchProjects(page.value);
    toast.success('Project deleted successfully.');
  } catch (error: any) {
    toast.error(error.response?.data?.message || 'Failed to delete project.');
  } finally {
    deleting.value = false;
    if (!showDeleteDialog.value) projectToDelete.value = null;
  }
};
</script>
