<template>
  <div class="members-view">
    <div class="d-flex flex-wrap justify-space-between align-center mb-6 gap-4">
      <div>
        <h1 class="text-h4 font-weight-bold">Project Members</h1>
        <p class="text-medium-emphasis">View and manage team members assigned to projects</p>
      </div>

      <div class="d-flex align-center gap-3">
        <v-select
          v-if="projects.length > 0"
          v-model="selectedProjectId"
          :items="projects"
          item-title="name"
          item-value="id"
          label="Select Project"
          density="compact"
          variant="outlined"
          style="min-width: 260px;"
          hide-details
          prepend-inner-icon="mdi-folder-outline"
          @update:model-value="onProjectChange"
        />

        <v-btn
          color="primary"
          prepend-icon="mdi-account-plus"
          :disabled="projects.length === 0"
          @click="openAddDialog"
        >
          Add Member
        </v-btn>
      </div>
    </div>

    <!-- No Projects Alert -->
    <v-alert
      v-if="!loadingProjects && projects.length === 0"
      type="warning"
      variant="tonal"
      class="mb-4"
    >
      No projects found. Please create a project first before adding members.
      <template #append>
        <v-btn to="/projects" color="warning" variant="text">Go to Projects</v-btn>
      </template>
    </v-alert>

    <!-- No Project Selected Alert -->
    <v-alert
      v-else-if="!selectedProjectId && !loadingProjects"
      type="info"
      variant="tonal"
      class="mb-4"
    >
      Please select a project from the dropdown above to view its team members.
    </v-alert>

    <!-- Project Members Table -->
    <v-card v-else variant="outlined">
      <v-card-title class="d-flex justify-space-between align-center px-4 py-3 bg-grey-lighten-4">
        <div class="d-flex align-center gap-2">
          <v-icon color="primary">mdi-account-group</v-icon>
          <span class="text-subtitle-1 font-weight-bold">
            {{ currentProjectName }} Members ({{ members.length }})
          </span>
        </div>
      </v-card-title>

      <v-data-table
        :headers="headers"
        :items="members"
        :loading="loadingMembers"
        :items-per-page="10"
        no-data-text="No members assigned to this project yet."
      >
        <template #[`item.user`]="{ item }">
          <div class="d-flex align-center py-2">
            <v-avatar color="primary" variant="tonal" size="36" class="mr-3 font-weight-bold">
              {{ getUserInitial(item.userId) }}
            </v-avatar>
            <div>
              <div class="font-weight-medium">{{ getUserName(item.userId) }}</div>
              <div class="text-caption text-medium-emphasis">{{ getUserEmail(item.userId) }}</div>
            </div>
          </div>
        </template>

        <template #[`item.joinedAt`]="{ item }">
          <span>{{ item.joinedAt ? new Date(item.joinedAt).toLocaleDateString() : '—' }}</span>
        </template>

        <template #[`item.actions`]="{ item }">
          <v-btn
            icon
            size="small"
            color="error"
            variant="text"
            title="Remove Member"
            aria-label="Remove member"
            @click="removeMember(item.projectId, item.userId)"
          >
            <ActionIcon name="delete" />
          </v-btn>
        </template>
      </v-data-table>
    </v-card>

    <!-- Add Member Dialog -->
    <v-dialog v-model="showCreateDialog" max-width="520">
      <v-card>
        <v-card-title class="text-h6 font-weight-bold pt-4 px-6">
          Add Project Member
        </v-card-title>
        <v-divider />
        
        <v-card-text class="px-6 py-4">
          <v-alert
            v-if="dialogError"
            type="error"
            variant="tonal"
            density="compact"
            class="mb-4"
            closable
            @click:close="dialogError = ''"
          >
            {{ dialogError }}
          </v-alert>

          <v-select
            v-model="form.projectId"
            :items="projects"
            item-title="name"
            item-value="id"
            label="Project"
            density="comfortable"
            variant="outlined"
            required
            class="mb-3"
          />

          <v-autocomplete
            v-if="users.length > 0"
            v-model="form.userId"
            :items="users"
            :item-title="userDisplayTitle"
            item-value="id"
            label="Select User"
            density="comfortable"
            variant="outlined"
            placeholder="Search user by username or email..."
            required
          />

          <v-text-field
            v-else
            v-model="form.userId"
            label="User ID (UUID)"
            placeholder="Enter user UUID"
            density="comfortable"
            variant="outlined"
            required
            hint="Enter the user's UUID"
            persistent-hint
          />
        </v-card-text>

        <v-divider />
        <v-card-actions class="px-6 py-3">
          <v-spacer />
          <v-btn variant="text" @click="showCreateDialog = false">Cancel</v-btn>
          <v-btn
            color="primary"
            variant="elevated"
            :loading="submitting"
            :disabled="!form.projectId || !form.userId"
            @click="addMember"
          >
            Add Member
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <ConfirmDeleteDialog
      v-model="showDeleteDialog"
      title="Remove project member?"
      :message="`Are you sure you want to remove ${memberToRemove?.userName ?? 'this member'} from ${memberToRemove?.projectName ?? 'this project'}?`"
      confirm-text="Remove"
      :loading="removing"
      @confirm="confirmRemoveMember"
    />

    <!-- Snackbar for notifications -->
    <v-snackbar v-model="snackbar.show" :color="snackbar.color" timeout="3500">
      {{ snackbar.text }}
      <template #actions>
        <v-btn variant="text" @click="snackbar.show = false">Close</v-btn>
      </template>
    </v-snackbar>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useMemberStore } from '../stores/memberStore';
import { projectService } from '../services/projectService';
import { memberService } from '../services/memberService';
import { userService } from '../services/userService';
import ActionIcon from '../components/ActionIcon.vue';
import ConfirmDeleteDialog from '../components/ConfirmDeleteDialog.vue';
import type { Project, User, ProjectMember } from '../types';

const route = useRoute();
const memberStore = useMemberStore();

const projects = ref<Project[]>([]);
const users = ref<User[]>([]);
const members = ref<ProjectMember[]>([]);
const selectedProjectId = ref<string>('');

const loadingProjects = ref(false);
const loadingMembers = ref(false);
const submitting = ref(false);
const removing = ref(false);
const showCreateDialog = ref(false);
const showDeleteDialog = ref(false);
const dialogError = ref('');
const memberToRemove = ref<{ projectId: string; userId: string; userName: string; projectName: string } | null>(null);

const form = ref<{ projectId: string; userId: string }>({ projectId: '', userId: '' });

const snackbar = ref({
  show: false,
  text: '',
  color: 'success'
});

const showNotification = (text: string, color: string = 'success') => {
  snackbar.value = { show: true, text, color };
};

const headers = [
  { title: 'User', key: 'user' },
  { title: 'Joined At', key: 'joinedAt' },
  { title: 'Actions', key: 'actions', sortable: false, align: 'end' as const }
];

const currentProjectName = computed(() => {
  const p = projects.value.find(item => item.id === selectedProjectId.value);
  return p ? p.name : 'Project';
});

const userDisplayTitle = (u: User) => {
  return `${u.username} (${u.email})`;
};

const getUserName = (userId: string) => {
  const u = users.value.find(user => user.id === userId);
  return u ? u.username : userId;
};

const getUserEmail = (userId: string) => {
  const u = users.value.find(user => user.id === userId);
  return u ? u.email : '';
};

const getUserInitial = (userId: string) => {
  const u = users.value.find(user => user.id === userId);
  if (u && u.username) return u.username.charAt(0).toUpperCase();
  return 'U';
};

onMounted(async () => {
  loadingProjects.value = true;
  try {
    const [projectsRes, usersRes] = await Promise.allSettled([
      projectService.getAll({ page: 0, size: 100 }),
      userService.getAll({ page: 0, size: 100 })
    ]);

    if (projectsRes.status === 'fulfilled') {
      const data = projectsRes.value.data;
      projects.value = data?.content || (Array.isArray(data) ? data : []);
    }

    if (usersRes.status === 'fulfilled') {
      const data = usersRes.value.data;
      users.value = data?.content || (Array.isArray(data) ? data : []);
    }

    // Honor an explicitly requested project; otherwise open a project that
    // already has members so the page reflects the dashboard's membership count.
    const queryProjId = route.query.projectId as string;
    if (queryProjId && projects.value.some(p => p.id === queryProjId)) {
      selectedProjectId.value = queryProjId;
    } else if (projects.value.length > 0) {
      const memberships = await Promise.all(
        projects.value.map(async project => {
          try {
            const response = await memberService.getMembersByProject(project.id);
            return { projectId: project.id, members: response.data || [] };
          } catch {
            return { projectId: project.id, members: [] };
          }
        })
      );
      const projectWithMembers = memberships.find(result => result.members.length > 0);
      selectedProjectId.value = projectWithMembers?.projectId || projects.value[0].id;
    }

    if (selectedProjectId.value) {
      await loadMembers(selectedProjectId.value);
    }
  } catch (error) {
    console.error('Failed to initialize members view:', error);
  } finally {
    loadingProjects.value = false;
  }
});

const onProjectChange = async (projectId: string) => {
  if (projectId) {
    await loadMembers(projectId);
  } else {
    members.value = [];
  }
};

const loadMembers = async (projectId: string) => {
  if (!projectId) return;
  loadingMembers.value = true;
  try {
    await memberStore.fetchMembersByProject(projectId);
    members.value = memberStore.members;
  } catch (err: any) {
    showNotification(err.response?.data?.message || 'Failed to load project members', 'error');
  } finally {
    loadingMembers.value = false;
  }
};

const openAddDialog = () => {
  dialogError.value = '';
  form.value = {
    projectId: selectedProjectId.value || (projects.value.length > 0 ? projects.value[0].id : ''),
    userId: ''
  };
  showCreateDialog.value = true;
};

const addMember = async () => {
  if (!form.value.projectId || !form.value.userId) return;
  submitting.value = true;
  dialogError.value = '';
  const projectId = form.value.projectId;
  try {
    await memberStore.addMember(projectId, form.value.userId);
    showCreateDialog.value = false;
    showNotification('Member added successfully!');
    if (projectId === selectedProjectId.value) {
      await loadMembers(projectId);
    } else {
      selectedProjectId.value = projectId;
      await loadMembers(selectedProjectId.value);
    }
  } catch (err: any) {
    dialogError.value = err.response?.data?.message || 'Failed to add member to project.';
  } finally {
    submitting.value = false;
  }
};

const removeMember = (projectId: string, userId: string) => {
  memberToRemove.value = { projectId, userId, userName: getUserName(userId), projectName: currentProjectName.value };
  showDeleteDialog.value = true;
};

const confirmRemoveMember = async () => {
  if (!memberToRemove.value || removing.value) return;
  const { projectId, userId } = memberToRemove.value;
  removing.value = true;
  try {
    await memberStore.removeMember(projectId, userId);
    showDeleteDialog.value = false;
    await loadMembers(projectId);
    showNotification('Member removed successfully');
  } catch (err: any) {
    showNotification(err.response?.data?.message || 'Failed to remove member', 'error');
  } finally {
    removing.value = false;
    if (!showDeleteDialog.value) memberToRemove.value = null;
  }
};
</script>

<style scoped>
.gap-2 {
  gap: 0.5rem;
}
.gap-3 {
  gap: 0.75rem;
}
.gap-4 {
  gap: 1rem;
}
</style>
