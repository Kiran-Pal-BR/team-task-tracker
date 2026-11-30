<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { projectService } from '../services/projectService';
import { taskService } from '../services/taskService';
import { userService } from '../services/userService';
import type { Project, Task, User } from '../types';

const route = useRoute();
const router = useRouter();
const project = ref<Project | null>(null);
const tasks = ref<Task[]>([]);
const users = ref<User[]>([]);
const loading = ref(true);

onMounted(async () => {
  try {
    const [projectRes, tasksRes] = await Promise.all([
      projectService.getById(route.params.id as string),
      taskService.getAll({ projectId: route.params.id as string, page: 0, size: 100 })
    ]);
    project.value = projectRes.data;
    tasks.value = tasksRes.data?.content || [];
    try {
      const usersRes = await userService.getAll({ page: 0, size: 100 });
      users.value = usersRes.data?.content || [];
    } catch (error) {
      console.warn('Could not load creator names:', error);
    }
  } finally {
    loading.value = false;
  }
});

const getCreatedByName = (keycloakId?: string) => {
  if (!keycloakId) return '—';
  return users.value.find((user) => user.keycloakId === keycloakId)?.username || 'Unknown user';
};

const goBack = () => {
  router.push({ name: 'Projects' });
};
</script>

<template>
  <div class="project-detail">
    <v-btn @click="goBack" prepend-icon="mdi-arrow-left" class="mb-4">
      Back to Projects
    </v-btn>

    <v-progress-linear v-if="loading" indeterminate />

    <v-card v-else-if="project">
      <v-card-item>
        <v-card-title>{{ project.name }}</v-card-title>
        <v-card-subtitle>{{ project.description }}</v-card-subtitle>
      </v-card-item>

      <v-card-text>
        <div class="d-flex align-center gap-4 mb-4">
          <v-chip color="primary">Created: {{ new Date(project.createdAt || '').toLocaleDateString() }}</v-chip>
          <v-chip color="secondary">Created by: {{ getCreatedByName(project.createdBy) }}</v-chip>
          <v-btn
            size="small"
            variant="outlined"
            prepend-icon="mdi-account-group"
            @click="router.push({ name: 'Members', query: { projectId: project.id } })"
          >
            Manage Members
          </v-btn>
        </div>

        <h2 class="text-h5 mb-4">Tasks ({{ tasks.length }})</h2>

        <v-table v-if="tasks.length > 0">
          <thead>
            <tr>
              <th>Title</th>
              <th>Created By</th>
              <th>Status</th>
              <th>Priority</th>
              <th>Due Date</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="task in tasks"
              :key="task.id"
              style="cursor: pointer;"
              @click="router.push({ name: 'TaskDetail', params: { id: task.id } })"
            >
              <td>
                <span class="text-primary font-weight-medium">📋 {{ task.title }}</span>
              </td>
              <td>{{ getCreatedByName(task.createdBy) }}</td>
              <td>
                <v-chip size="small" :color="task.status === 'COMPLETED' ? 'success' : task.status === 'IN_PROGRESS' ? 'warning' : 'info'">
                  {{ task.status }}
                </v-chip>
              </td>
              <td>
                <v-chip size="small" :color="task.priority === 'HIGH' ? 'error' : task.priority === 'MEDIUM' ? 'warning' : 'grey'" variant="tonal">
                  {{ task.priority }}
                </v-chip>
              </td>
              <td>{{ task.dueDate ? new Date(task.dueDate).toLocaleString() : '—' }}</td>
            </tr>
          </tbody>
        </v-table>

        <v-alert v-else type="info" variant="tonal">
          No tasks in this project yet.
        </v-alert>
      </v-card-text>
    </v-card>

    <v-alert v-else type="error">Project not found.</v-alert>
  </div>
</template>

<style scoped>
.gap-4 {
  gap: 1rem;
}
</style>
