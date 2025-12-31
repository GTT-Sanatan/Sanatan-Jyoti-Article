import api, { Comment } from './api';

export const commentService = {
  async getComments(articleId: string): Promise<Comment[]> {
    const response = await api.get<Comment[]>(`/articles/${articleId}/comments`);
    return response.data;
  },

  async createComment(articleId: string, text: string, parentId?: string): Promise<Comment> {
    const response = await api.post<Comment>(`/articles/${articleId}/comments`, {
      text,
      parentId,
    });
    return response.data;
  },

  async updateComment(commentId: string, text: string): Promise<Comment> {
    const response = await api.put<Comment>(`/articles/comments/${commentId}`, { text });
    return response.data;
  },

  async deleteComment(commentId: string): Promise<void> {
    await api.delete(`/articles/comments/${commentId}`);
  },

  async likeComment(commentId: string) {
    const response = await api.post<{ liked: boolean }>(`/comments/${commentId}/like`);
    return response.data;
  },
};

