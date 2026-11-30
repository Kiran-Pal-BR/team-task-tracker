<script setup lang="ts">
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/authStore';

const router = useRouter();
const authStore = useAuthStore();
const drawer = ref(true);

const navItems = [
  { title: 'Dashboard', to: '/', icon: 'mdi-view-dashboard' },
  { title: 'Projects', to: '/projects', icon: 'mdi-folder' },
  { title: 'Tasks', to: '/tasks', icon: 'mdi-checkbox-marked' },
  { title: 'Members', to: '/members', icon: 'mdi-account-group' }
];

const isAdmin = authStore.hasRole('admin');
const userLabel = computed(() => {
  const roles = authStore.roles.map((role) => role.toLowerCase().replace(/[_\s]/g, '-'));
  const labels: string[] = [];

  if (roles.includes('admin')) labels.push('Admin');
  if (roles.some((role) => ['tl', 'team-lead', 'teamlead'].includes(role))) labels.push('TL');

  return [authStore.user, ...labels].filter(Boolean).join(' · ');
});

const handleLogout = () => {
  authStore.logout();
  router.push({ name: 'Login' });
};
</script>

<template>
  <v-app>
    <v-navigation-drawer v-model="drawer" app elevation="1">
      <v-list-item prepend-icon="mdi-calendar-check-outline" title="Task Tracker" class="py-3 mb-2 font-weight-bold" />
      <v-divider />
      <v-list density="compact" nav>
        <v-list-item
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          :value="item.to"
          :prepend-icon="item.icon"
        >
          <v-list-item-title>{{ item.title }}</v-list-item-title>
        </v-list-item>
        <v-list-item
          v-if="isAdmin"
          to="/users"
          value="/users"
          prepend-icon="mdi-account-multiple"
        >
          <v-list-item-title>Users</v-list-item-title>
        </v-list-item>
      </v-list>
    </v-navigation-drawer>

    <v-app-bar app elevation="0" border>
      <v-app-bar-nav-icon @click.stop="drawer = !drawer" />
      <v-toolbar-title>Task Tracker</v-toolbar-title>
      <v-spacer />
      <span v-if="userLabel" class="text-body-2 mr-3">{{ userLabel }}</span>
      <v-btn variant="text" @click="handleLogout" prepend-icon="mdi-logout">
        Logout
      </v-btn>
    </v-app-bar>

    <v-main>
      <v-container fluid>
        <RouterView />
      </v-container>
    </v-main>
  </v-app>
</template>
