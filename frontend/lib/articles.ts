import api, { Article } from './api';

export const articleService = {
  async getAllArticles(page = 0, size = 10, status?: string, tag?: string) {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
    });
    if (status) params.append('status', status);
    if (tag) params.append('tag', tag);
    
    const response = await api.get<{ content: Article[]; totalElements: number; totalPages: number }>(
      `/articles?${params.toString()}`
    );
    return response.data;
  },

  async getArticleBySlug(slug: string): Promise<Article> {
    const response = await api.get<Article>(`/articles/${slug}`);
    return response.data;
  },

  async recordView(articleId: string, anonId?: string) {
    try {
      await api.post(`/articles/${articleId}/view`, { anonId });
    } catch (error) {
      // Silently fail - view tracking is not critical
      console.error('Failed to record view:', error);
    }
  },

  async likeArticle(articleId: string) {
    const response = await api.post<{ liked: boolean }>(`/articles/${articleId}/like`);
    return response.data;
  },
};

