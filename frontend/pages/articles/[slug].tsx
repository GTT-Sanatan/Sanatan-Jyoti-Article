import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useRouter } from 'next/router';
import Link from 'next/link';
import { articleService } from '@/lib/articles';
import { commentService } from '@/lib/comments';
import { authService } from '@/lib/auth';
import { userService } from '@/lib/user';
import CommentsList from '@/components/CommentsList';
import dynamic from 'next/dynamic';
import { useState, useEffect } from 'react';

// Dynamically import ChatWidget only on client side
const ChatWidget = dynamic(() => import('@/components/ChatWidget'), {
  ssr: false,
});

export default function ArticlePage() {
  const router = useRouter();
  const { slug } = router.query;
  const queryClient = useQueryClient();
  const [showChat, setShowChat] = useState(false);
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [username, setUsername] = useState<string | null>(null);

  useEffect(() => {
    setIsAuthenticated(authService.isAuthenticated());
    setUsername(userService.getUsernameFromToken());
  }, []);

  const { data: article, isLoading } = useQuery({
    queryKey: ['article', slug],
    queryFn: () => articleService.getArticleBySlug(slug as string),
    enabled: !!slug,
  });

  // Generate UUID with fallback for older browsers
  const generateUUID = () => {
    if (typeof window !== 'undefined' && window.crypto && window.crypto.randomUUID) {
      return window.crypto.randomUUID();
    }
    // Fallback UUID v4 generator
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
      const r = (Math.random() * 16) | 0;
      const v = c === 'x' ? r : (r & 0x3) | 0x8;
      return v.toString(16);
    });
  };

  // Record view on mount
  useEffect(() => {
    if (article?.id && typeof window !== 'undefined') {
      const anonId = localStorage.getItem('anonId') || generateUUID();
      localStorage.setItem('anonId', anonId);
      articleService.recordView(article.id, anonId);
    }
  }, [article?.id]);

  const likeMutation = useMutation({
    mutationFn: () => articleService.likeArticle(article!.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['article', slug] });
    },
  });

  if (isLoading) {
    return <div className="min-h-screen flex items-center justify-center">Loading...</div>;
  }

  if (!article) {
    return <div className="min-h-screen flex items-center justify-center">Article not found</div>;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-md border-b border-gray-200 sticky top-0 z-50">
        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16 items-center">
            <div className="flex items-center space-x-4">
              <button
                onClick={() => router.push('/')}
                className="flex items-center space-x-2 text-primary-600 hover:text-primary-700 font-medium transition-colors"
              >
                <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 19l-7-7m0 0l7-7m-7 7h18" />
                </svg>
                <span>Back to Articles</span>
              </button>
              <Link
                href="/"
                className="flex items-center space-x-2 text-gray-700 hover:text-primary-600 transition-colors"
              >
                <div className="w-8 h-8 bg-gradient-to-br from-primary-500 to-primary-700 rounded-lg flex items-center justify-center">
                  <span className="text-white font-bold text-sm">🕉️</span>
                </div>
                <span className="font-bold text-lg bg-gradient-to-r from-primary-600 to-primary-800 bg-clip-text text-transparent">
                  Sanatan Blog
                </span>
              </Link>
            </div>
            {isAuthenticated && (
              <div className="flex items-center space-x-4">
                {username && (
                  <div className="flex items-center space-x-2 text-sm text-gray-600">
                    <div className="w-7 h-7 rounded-full bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center text-white font-semibold text-xs">
                      {username.charAt(0).toUpperCase()}
                    </div>
                    <span className="hidden md:block">{username}</span>
                  </div>
                )}
                <button
                  onClick={() => setShowChat(!showChat)}
                  className="px-4 py-2 bg-gradient-to-r from-primary-600 to-primary-700 text-white rounded-lg hover:from-primary-700 hover:to-primary-800 transition-all shadow-md hover:shadow-lg font-medium"
                >
                  {showChat ? '💬 Hide Chat' : '💬 Show Chat'}
                </button>
              </div>
            )}
          </div>
        </div>
      </nav>

      <article className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="bg-white rounded-xl shadow-lg overflow-hidden">
          {/* Cover Image */}
          {article.meta?.coverImage && (
            <div className="w-full h-96 overflow-hidden bg-gradient-to-br from-primary-400 to-primary-600">
              <img
                src={article.meta.coverImage}
                alt={article.title}
                className="w-full h-full object-cover"
                onError={(e) => {
                  (e.target as HTMLImageElement).style.display = 'none';
                }}
              />
            </div>
          )}
          
          <div className="p-8 md:p-12">
            <h1 className="text-4xl md:text-5xl font-bold text-gray-900 mb-6 leading-tight">{article.title}</h1>
            
            <div className="flex flex-wrap items-center justify-between mb-8 pb-6 border-b border-gray-200">
              <div className="flex flex-wrap items-center gap-4 text-sm text-gray-600 mb-4 md:mb-0">
                <span className="flex items-center">
                  <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                  {article.meta?.readTimeMinutes} min read
                </span>
                <span>•</span>
                <span>{new Date(article.publishedAt).toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' })}</span>
              </div>
              <div className="flex items-center space-x-4">
                <button
                  onClick={() => likeMutation.mutate()}
                  disabled={!isAuthenticated}
                  className="flex items-center space-x-2 px-4 py-2 bg-red-50 text-red-600 rounded-lg hover:bg-red-100 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M3.172 5.172a4 4 0 015.656 0L10 6.343l1.172-1.171a4 4 0 115.656 5.656L10 17.657l-6.828-6.829a4 4 0 010-5.656z" clipRule="evenodd" />
                  </svg>
                  <span className="font-semibold">{article.likesCount}</span>
                </button>
                <span className="flex items-center space-x-2 text-gray-600">
                  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                  </svg>
                  <span className="font-semibold">{article.viewsCount}</span>
                </span>
              </div>
            </div>

            <div className="flex flex-wrap gap-2 mb-8">
              {article.tags.map((tag) => (
                <span
                  key={tag}
                  className="px-4 py-1.5 bg-gradient-to-r from-primary-100 to-primary-50 text-primary-700 text-sm font-medium rounded-full border border-primary-200"
                >
                  #{tag}
                </span>
              ))}
            </div>

            <div className="prose prose-lg max-w-none mb-8 article-content">
              <div dangerouslySetInnerHTML={{ __html: article.content }} />
            </div>
          </div>
        </div>

        <div className="mt-8">
          <CommentsList articleId={article.id} />
        </div>
      </article>

      {showChat && isAuthenticated && article?.slug && (
        <ChatWidget articleSlug={article.slug} />
      )}
    </div>
  );
}

