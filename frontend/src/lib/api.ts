import axios from 'axios'
import { useAuthStore } from '@/stores/authStore'

const API_BASE_URL = '/api'

// Create axios instance
export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const { accessToken } = useAuthStore.getState()
    if (accessToken) {
      config.headers.Authorization = `Bearer ${accessToken}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor to handle token refresh
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true
      
      const { refreshToken, updateTokens, logout } = useAuthStore.getState()
      
      if (refreshToken) {
        try {
          const response = await axios.post(`${API_BASE_URL}/auth/refresh`, {
            refreshToken,
          })
          
          const { accessToken } = response.data
          updateTokens(accessToken)
          
          // Retry original request with new token
          originalRequest.headers.Authorization = `Bearer ${accessToken}`
          return api(originalRequest)
        } catch (refreshError) {
          logout()
          window.location.href = '/login'
        }
      } else {
        logout()
        window.location.href = '/login'
      }
    }
    
    return Promise.reject(error)
  }
)

// Auth API
export const authApi = {
  login: async (email: string, password: string) => {
    const response = await api.post('/auth/login', { email, password })
    return response.data
  },
  
  register: async (firstName: string, lastName: string, email: string, password: string) => {
    const response = await api.post('/auth/register', {
      firstName,
      lastName,
      email,
      password,
    })
    return response.data
  },
  
  refresh: async (refreshToken: string) => {
    const response = await api.post('/auth/refresh', { refreshToken })
    return response.data
  },
}

// Teams API
export const teamsApi = {
  create: async (name: string, description?: string) => {
    const response = await api.post('/teams', { name, description })
    return response.data
  },
  
  getAll: async () => {
    const response = await api.get('/teams')
    return response.data
  },
  
  getById: async (id: string) => {
    const response = await api.get(`/teams/${id}`)
    return response.data
  },
}

// Projects API
export const projectsApi = {
  create: async (name: string, description: string, teamId: string, deadline?: string) => {
    const response = await api.post('/projects', {
      name,
      description,
      teamId,
      deadline,
    })
    return response.data
  },
  
  getAll: async () => {
    const response = await api.get('/projects')
    return response.data
  },
  
  getById: async (id: string) => {
    const response = await api.get(`/projects/${id}`)
    return response.data
  },
}

// Tasks API
export const tasksApi = {
  create: async (title: string, description: string, projectId: string, priority: string, dueDate?: string) => {
    const response = await api.post('/tasks', {
      title,
      description,
      projectId,
      priority,
      dueDate,
    })
    return response.data
  },

  getAll: async () => {
    const response = await api.get('/tasks')
    return response.data
  },

  getById: async (id: string) => {
    const response = await api.get(`/tasks/${id}`)
    return response.data
  },

  updateStatus: async (id: string, status: string) => {
    const response = await api.patch(`/tasks/${id}/status`, { status })
    return response.data
  },
}

// Export invitation API from separate file
export { invitationApi } from './invitationApi'
