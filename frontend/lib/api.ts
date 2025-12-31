import axios from 'axios';

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: `${API_URL}/api`,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests
api.interceptors.request.use((config) => {
  if (typeof window !== 'undefined') {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
});

// Handle token refresh on 401
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      if (typeof window !== 'undefined') {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default api;

export interface Article {
  id: string;
  slug: string;
  title: string;
  content: string;
  tags: string[];
  authorId: string;
  publishedAt: string;
  status: string;
  meta: {
    readTimeMinutes: number;
    coverImage: string;
  };
  likesCount: number;
  viewsCount: number;
}

export interface Comment {
  id: string;
  articleId: string;
  userId: string;
  username: string;
  parentId: string | null;
  text: string;
  likes: string[];
  createdAt: string;
  editedAt: string | null;
  isHidden: boolean;
  replies?: Comment[];
}

export interface User {
  id: string;
  username: string;
  email: string;
  profile: {
    displayName: string;
    avatarUrl: string;
    bio: string;
  };
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
}

