<script setup lang="ts">
import { RouterView } from 'vue-router';
import { useToastStore } from './stores/toastStore';

const toast = useToastStore();
</script>

<template>
  <v-app>
    <RouterView />
    <v-snackbar v-model="toast.visible" :color="toast.color" timeout="3500">
      {{ toast.message }}
      <template #actions>
        <v-btn variant="text" @click="toast.visible = false">Close</v-btn>
      </template>
    </v-snackbar>
  </v-app>
</template>
