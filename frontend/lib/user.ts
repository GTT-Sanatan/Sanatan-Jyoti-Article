import api from './api';

export interface UserInfo {
  id: string;
  username: string;
  email: string;
  profile: {
    displayName: string;
    avatarUrl: string;
    bio: string;
  };
}

export const userService = {
  async getCurrentUser(): Promise<UserInfo | null> {
    try {
      const token = localStorage.getItem('accessToken');
      if (!token) return null;
      
      // Extract user info from JWT token (simplified - in real app, call /api/user/me)
      // For now, we'll get it from comments
      return null;
    } catch {
      return null;
    }
  },
  
  getUserIdFromToken(): string | null {
    if (typeof window === 'undefined') return null;
    const token = localStorage.getItem('accessToken');
    if (!token) return null;
    
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return null;
      const payload = JSON.parse(atob(parts[1]));
      // JWT contains userId in claims
      return payload.userId || null;
    } catch {
      return null;
    }
  },
  
  getUsernameFromToken(): string | null {
    if (typeof window === 'undefined') return null;
    const token = localStorage.getItem('accessToken');
    if (!token) return null;
    
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return null;
      const payload = JSON.parse(atob(parts[1]));
      return payload.username || null;
    } catch {
      return null;
    }
  },
};

