<template>
  <div class="login-container">
    <div class="login-card">
      <h1>Task Tracker</h1>
      <p>Sign in or create an account to manage your projects and tasks.</p>
      <v-alert v-if="error" type="error" class="mb-4">{{ error }}</v-alert>
      <div v-if="loading" class="d-flex justify-center py-4">
        <v-progress-circular indeterminate />
      </div>
      <div v-else class="d-flex flex-column ga-3">
        <v-btn color="primary" @click="authStore.login()">Sign in</v-btn>
        <v-btn variant="outlined" @click="authStore.register()">Create account</v-btn>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '../stores/authStore';

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();
const loading = ref(true);
const error = ref('');

onMounted(async () => {
  try {
    await authStore.initialize();
    if (authStore.isAuthenticated) {
      const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/';
      const target = redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : '/';
      await router.replace(target);
    }
  } catch (err) {
    console.error('Login initialization failed:', err);
    error.value = 'Could not connect to sign in. Please try again.';
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f5f5;
}
.login-card {
  text-align: center;
  padding: 2rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
</style>
