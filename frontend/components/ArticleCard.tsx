import Link from 'next/link';
import { Article } from '@/lib/api';
import { formatDistanceToNow } from 'date-fns';

interface ArticleCardProps {
  article: Article;
}

export default function ArticleCard({ article }: ArticleCardProps) {
  // Extract text preview from HTML content
  const getPreview = (html: string) => {
    // Remove HTML tags and get plain text
    const text = html.replace(/<[^>]*>/g, '').replace(/\s+/g, ' ').trim();
    return text.length > 120 ? text.substring(0, 120) + '...' : text;
  };
  
  const preview = getPreview(article.content);

  return (
    <Link href={`/articles/${article.slug}`}>
      <div className="bg-white rounded-xl shadow-lg overflow-hidden hover:shadow-2xl transition-all duration-300 cursor-pointer transform hover:-translate-y-1 border border-gray-100">
        {article.meta?.coverImage ? (
          <div className="w-full h-56 overflow-hidden bg-gradient-to-br from-primary-300 to-primary-500">
            <img
              src={article.meta.coverImage}
              alt={article.title}
              className="w-full h-full object-cover transition-transform duration-300 hover:scale-110"
              onError={(e) => {
                (e.target as HTMLImageElement).style.display = 'none';
              }}
            />
          </div>
        ) : (
          <div className="w-full h-56 bg-gradient-to-br from-primary-400 via-primary-500 to-primary-600 flex items-center justify-center">
            <span className="text-6xl text-white opacity-50">🕉️</span>
          </div>
        )}
        <div className="p-6">
          <div className="flex items-center justify-between mb-3 text-xs text-gray-500">
            <span className="flex items-center">
              <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
              {formatDistanceToNow(new Date(article.publishedAt), { addSuffix: true })}
            </span>
            <span className="flex items-center">
              <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              {article.meta?.readTimeMinutes} min
            </span>
          </div>
          <h3 className="text-xl font-bold text-gray-900 mb-3 line-clamp-2 leading-tight">{article.title}</h3>
          <p className="text-gray-600 text-sm mb-4 line-clamp-2">{preview}</p>
          <div className="flex flex-wrap gap-2 mb-4">
            {article.tags.slice(0, 2).map((tag) => (
              <span
                key={tag}
                className="px-3 py-1 bg-primary-50 text-primary-700 text-xs font-medium rounded-full border border-primary-200"
              >
                #{tag}
              </span>
            ))}
          </div>
          <div className="flex items-center justify-between pt-4 border-t border-gray-100">
            <div className="flex items-center space-x-4 text-sm">
              <span className="flex items-center text-red-600 font-medium">
                <svg className="w-4 h-4 mr-1" fill="currentColor" viewBox="0 0 20 20">
                  <path fillRule="evenodd" d="M3.172 5.172a4 4 0 015.656 0L10 6.343l1.172-1.171a4 4 0 115.656 5.656L10 17.657l-6.828-6.829a4 4 0 010-5.656z" clipRule="evenodd" />
                </svg>
                {article.likesCount}
              </span>
              <span className="flex items-center text-gray-600">
                <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
                {article.viewsCount}
              </span>
            </div>
            <span className="text-primary-600 font-semibold text-sm hover:text-primary-700">
              Read more →
            </span>
          </div>
        </div>
      </div>
    </Link>
  );
}

