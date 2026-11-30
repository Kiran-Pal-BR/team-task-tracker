<template>
  <div class="users-view">
    <div class="header">
      <h1>Users</h1>
      <v-btn color="primary" prepend-icon="mdi-account-plus-outline" @click="showCreateDialog = true">
        New User
      </v-btn>
    </div>
    
    <!-- Search and Filter -->
    <v-text-field
      v-model="search"
      label="Search users..."
      prepend-inner-icon="mdi-magnify"
      density="compact"
      variant="outlined"
      hide-details
      clearable
      @update:modelValue="debounceSearch"
    />
    
    <!-- Users Table -->
    <v-data-table
      :headers="headers"
      :items="users"
      :loading="loading"
      :items-per-page="-1"
      hide-default-footer
    >
      <template #[`item.actions`]="{ item }">
        <v-btn icon size="small" variant="text" color="secondary" title="Edit user" aria-label="Edit user" @click="editUser(item)">
          <ActionIcon name="edit" />
        </v-btn>
        <v-btn icon size="small" variant="text" color="error" title="Delete user" aria-label="Delete user" @click="deleteUser(item)">
          <ActionIcon name="delete" />
        </v-btn>
      </template>
    </v-data-table>
    
    <!-- Pagination -->
    <v-pagination
      v-model="page"
      :length="totalPages"
      @update:modelValue="fetchUsers"
    />
    
    <!-- Create/Edit Dialog -->
    <v-dialog v-model="showCreateDialog" max-width="500">
      <v-card>
        <v-card-title>{{ isEdit ? 'Edit' : 'Create' }} User</v-card-title>
        <v-card-text>
          <v-text-field v-model="form.username" label="Username" required />
          <v-text-field v-model="form.email" label="Email" required />
          <v-text-field v-model="form.keycloakId" label="Keycloak ID" />
        </v-card-text>
        <v-card-actions>
          <v-btn @click="showCreateDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveUser">Save</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <ConfirmDeleteDialog
      v-model="showDeleteDialog"
      title="Delete user?"
      :message="`Are you sure you want to delete ${userToDelete?.username ?? 'this user'}? This action cannot be undone.`"
      :loading="deleting"
      @confirm="confirmDeleteUser"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useUserStore } from '../stores/userStore';
import { useToastStore } from '../stores/toastStore';
import ActionIcon from '../components/ActionIcon.vue';
import ConfirmDeleteDialog from '../components/ConfirmDeleteDialog.vue';
import type { User, UserCreateRequest } from '../types';

const userStore = useUserStore();
const toast = useToastStore();
const users = ref<User[]>([]);
const loading = ref(false);
const search = ref('');
const page = ref(1);
const totalPages = ref(1);
const showCreateDialog = ref(false);
const showDeleteDialog = ref(false);
const deleting = ref(false);
const userToDelete = ref<User | null>(null);
const isEdit = ref(false);
const currentId = ref('');
const form = ref<UserCreateRequest>({ username: '', email: '', keycloakId: '' });

const headers = [
  { title: 'Username', key: 'username' },
  { title: 'Email', key: 'email' },
  { title: 'Actions', key: 'actions', sortable: false, align: 'end' as const }
];

onMounted(() => fetchUsers());

let debounceTimer: any = null;
const debounceSearch = () => {
  clearTimeout(debounceTimer);
  debounceTimer = setTimeout(() => {
    page.value = 1;
    fetchUsers();
  }, 300);
};

const fetchUsers = async (newPage?: number) => {
  loading.value = true;
  const targetPage = typeof newPage === 'number' ? newPage : page.value;
  await userStore.fetchUsers({
    page: Math.max(0, targetPage - 1),
    size: 5,
    username: search.value
  });
  users.value = userStore.users;
  totalPages.value = userStore.pagination.totalPages;
  loading.value = false;
};

const editUser = (user: User) => {
  isEdit.value = true;
  currentId.value = user.id;
  form.value = { username: user.username, email: user.email, keycloakId: user.keycloakId };
  showCreateDialog.value = true;
};

const saveUser = async () => {
  const wasEditing = isEdit.value;
  try {
    if (wasEditing) {
      await userStore.updateUser(currentId.value, form.value);
    } else {
      await userStore.createUser(form.value);
    }
    showCreateDialog.value = false;
    isEdit.value = false;
    currentId.value = '';
    form.value = { username: '', email: '', keycloakId: '' };
    toast.success(wasEditing ? 'User updated successfully.' : 'User created successfully.');
  } catch (error: any) {
    toast.error(error.response?.data?.message || (wasEditing ? 'Failed to update user.' : 'Failed to create user.'));
  }
};

const deleteUser = (user: User) => {
  userToDelete.value = user;
  showDeleteDialog.value = true;
};

const confirmDeleteUser = async () => {
  if (!userToDelete.value || deleting.value) return;
  const id = userToDelete.value.id;
  deleting.value = true;
  try {
    await userStore.deleteUser(id);
    showDeleteDialog.value = false;
    // Remove the row immediately, then sync the current page and search.
    users.value = users.value.filter((user) => user.id !== id);
    await fetchUsers(page.value);
    // Keep the deleted row out of the view if the list endpoint is briefly stale.
    users.value = users.value.filter((user) => user.id !== id);
    toast.success('User deleted successfully.');
  } catch (error: any) {
    toast.error(error.response?.data?.message || 'Failed to delete user.');
  } finally {
    deleting.value = false;
    if (!showDeleteDialog.value) userToDelete.value = null;
  }
};
</script>
