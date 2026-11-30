// Shared TypeScript interfaces for the frontend API

export interface PaginationParams {
  page?: number;
  size?: number;
  sort?: string;
}

export interface PaginationMeta {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface PaginatedResponse<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

// --- User ---

export interface User {
  id: string;
  username: string;
  email: string;
  keycloakId: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface UserCreateRequest {
  username: string;
  email: string;
  keycloakId: string;
}

export interface UserUpdateRequest {
  username: string;
  email: string;
  keycloakId: string;
}

export interface UserPatchRequest {
  username?: string;
  email?: string;
}

export interface UserQueryParams extends PaginationParams {
  username?: string;
}

// --- Project ---

export interface Project {
  id: string;
  name: string;
  description?: string;
  createdBy?: string;
  updatedBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProjectCreateRequest {
  name: string;
  description?: string;
}

export interface ProjectUpdateRequest {
  name: string;
  description?: string;
}

export interface ProjectPatchRequest {
  name?: string;
  description?: string;
}

export interface ProjectQueryParams extends PaginationParams {
  name?: string;
}

// --- Task ---

export interface Task {
  id: string;
  title: string;
  description?: string;
  status: string;
  priority: string;
  projectId: string;
  assignedTo?: string;
  createdBy?: string;
  updatedBy?: string;
  dueDate?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface TaskCreateRequest {
  title: string;
  description?: string;
  status?: string;
  priority?: string;
  projectId: string;
  assignedTo?: string;
  dueDate?: string;
}

export interface TaskUpdateRequest {
  title: string;
  description?: string;
  status: string;
  priority: string;
  projectId: string;
  assignedTo?: string;
  dueDate?: string;
}

export interface TaskPatchRequest {
  title?: string;
  description?: string;
  status?: string;
  priority?: string;
  assignedTo?: string;
  dueDate?: string;
}

export interface TaskQueryParams extends PaginationParams {
  projectId?: string;
  status?: string;
  priority?: string;
  title?: string;
}

// --- Project Member ---

export interface ProjectMember {
  projectId: string;
  userId: string;
  joinedAt?: string;
}
