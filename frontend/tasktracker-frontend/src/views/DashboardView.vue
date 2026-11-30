<template>
  <div class="dashboard">
    <h1 class="text-h4 font-weight-bold mb-4">Dashboard</h1>
    
    <div class="stats-grid">
      <v-card class="stat-card" to="/projects">
        <v-card-text>
          <h3>Projects</h3>
          <p class="count">{{ projectCount }}</p>
        </v-card-text>
      </v-card>
      
      <v-card class="stat-card" to="/tasks">
        <v-card-text>
          <h3>Tasks</h3>
          <p class="count">{{ taskCount }}</p>
        </v-card-text>
      </v-card>
      
      <v-card class="stat-card" to="/users" v-if="authStore.hasRole('admin')">
        <v-card-text>
          <h3>Users</h3>
          <p class="count">{{ userCount }}</p>
        </v-card-text>
      </v-card>
      
      <v-card class="stat-card" to="/members">
        <v-card-text>
          <h3>Memberships</h3>
          <p class="count">{{ memberCount }}</p>
        </v-card-text>
      </v-card>
    </div>
    
    <div class="quick-actions">
      <v-btn color="primary" to="/projects">View Projects</v-btn>
      <v-btn color="secondary" to="/tasks">View Tasks</v-btn>
      <v-btn variant="outlined" to="/members">Manage Members</v-btn>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useAuthStore } from '../stores/authStore';
import { projectService } from '../services/projectService';
import { taskService } from '../services/taskService';
import { userService } from '../services/userService';
import { memberService } from '../services/memberService';

const authStore = useAuthStore();
const projectCount = ref<number>(0);
const taskCount = ref<number>(0);
const userCount = ref<number>(0);
const memberCount = ref<number>(0);

onMounted(async () => {
  try {
    const isAdmin = authStore.hasRole('admin');
    const [projectsRes, tasksRes, usersRes] = await Promise.allSettled([
      projectService.getAll({ page: 0, size: 20 }),
      taskService.getAll({ page: 0, size: 1 }),
      isAdmin ? userService.getAll({ page: 0, size: 1 }) : Promise.resolve({ data: { totalElements: 0 } })
    ]);

    let projects: any[] = [];
    if (projectsRes.status === 'fulfilled') {
      const data = projectsRes.value.data;
      projectCount.value = data?.totalElements ?? (Array.isArray(data) ? data.length : 0);
      projects = data?.content || (Array.isArray(data) ? data : []);
    }
    if (tasksRes.status === 'fulfilled') {
      const data = tasksRes.value.data;
      taskCount.value = data?.totalElements ?? (Array.isArray(data) ? data.length : 0);
    }
    if (usersRes.status === 'fulfilled') {
      userCount.value = usersRes.value.data?.totalElements ?? 0;
    }

    // Safely query memberships across loaded projects
    if (projects.length > 0) {
      const memberReqs = projects.map((p: any) => 
        memberService.getMembersByProject(p.id).catch(() => ({ data: [] }))
      );
      const memberResponses = await Promise.allSettled(memberReqs);
      let totalMemberships = 0;
      memberResponses.forEach((res) => {
        if (res.status === 'fulfilled' && Array.isArray(res.value?.data)) {
          totalMemberships += res.value.data.length;
        }
      });
      memberCount.value = totalMemberships;
    } else {
      memberCount.value = 0;
    }
  } catch (error) {
    console.error('Failed to load dashboard statistics:', error);
  }
});
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin: 2rem 0;
}
.stat-card {
  cursor: pointer;
  transition: transform 0.2s;
}
.stat-card:hover {
  transform: translateY(-4px);
}
.count {
  font-size: 2rem;
  font-weight: bold;
  color: #1976d2;
}
.quick-actions {
  display: flex;
  gap: 1rem;
  margin: 2rem 0;
}
</style>