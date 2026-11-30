import { createRouter, createWebHistory } from 'vue-router';
import { useAuthStore } from '../stores/authStore';

declare module 'vue-router' {
  interface RouteMeta {
    requiresAuth?: boolean;
    requiresRole?: string;
  }
}

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginView.vue')
  },
  {
    path: '/',
    component: () => import('../layouts/DefaultLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('../views/DashboardView.vue')
      },
      {
        path: 'projects',
        name: 'Projects',
        component: () => import('../views/ProjectsView.vue')
      },
      {
        path: 'projects/:id',
        name: 'ProjectDetail',
        component: () => import('../views/ProjectDetailView.vue')
      },
      {
        path: 'tasks',
        name: 'Tasks',
        component: () => import('../views/TasksView.vue')
      },
      {
        path: 'tasks/:id',
        name: 'TaskDetail',
        component: () => import('../views/TaskDetailView.vue')
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/UsersView.vue'),
        meta: { requiresRole: 'admin' }
      },
      {
        path: 'members',
        name: 'Members',
        component: () => import('../views/MembersView.vue')
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// Navigation guard — check authentication
router.beforeEach((to) => {
  const authStore = useAuthStore();
  
  // If already authenticated and on login page, redirect to dashboard
  if (to.name === 'Login' && authStore.isAuthenticated) {
    const redirect = typeof to.query.redirect === 'string' ? to.query.redirect : '/';
    return redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : { name: 'Dashboard' };
  }
  
  // If not authenticated and route requires auth, redirect to login
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return { name: 'Login', query: { redirect: to.fullPath } };
  }
  
  // If route requires specific role and user doesn't have it, redirect to dashboard
  if (to.meta.requiresRole && !authStore.hasRole(to.meta.requiresRole)) {
    return { name: 'Dashboard' };
  }
  
  // Allow navigation
  return true;
});

export default router;
