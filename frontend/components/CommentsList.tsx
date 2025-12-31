import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { commentService } from '@/lib/comments';
import { authService } from '@/lib/auth';
import CommentItem from './CommentItem';
import { useState, useEffect } from 'react';

interface CommentsListProps {
  articleId: string;
}

export default function CommentsList({ articleId }: CommentsListProps) {
  const [newComment, setNewComment] = useState('');
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const queryClient = useQueryClient();

  useEffect(() => {
    setIsAuthenticated(authService.isAuthenticated());
  }, []);

  const { data: comments, isLoading } = useQuery({
    queryKey: ['comments', articleId],
    queryFn: () => commentService.getComments(articleId),
  });

  const createCommentMutation = useMutation({
    mutationFn: (text: string) => commentService.createComment(articleId, text),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['comments', articleId] });
      setNewComment('');
    },
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (newComment.trim() && isAuthenticated) {
      createCommentMutation.mutate(newComment.trim());
    }
  };

  if (isLoading) {
    return <div className="text-center py-8">Loading comments...</div>;
  }

  return (
    <div className="bg-white rounded-xl shadow-lg p-8">
      <h2 className="text-3xl font-bold text-gray-900 mb-8 flex items-center">
        <svg className="w-8 h-8 mr-3 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
        </svg>
        Comments
        {comments && comments.length > 0 && (
          <span className="ml-3 text-lg font-normal text-gray-500">({comments.length})</span>
        )}
      </h2>

      {isAuthenticated ? (
        <form onSubmit={handleSubmit} className="mb-8 bg-gray-50 rounded-lg p-6">
          <textarea
            value={newComment}
            onChange={(e) => setNewComment(e.target.value)}
            placeholder="Share your thoughts..."
            className="w-full px-4 py-3 border-2 border-gray-200 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition-all resize-none"
            rows={4}
          />
          <button
            type="submit"
            className="mt-4 px-8 py-3 bg-gradient-to-r from-primary-600 to-primary-700 text-white font-semibold rounded-lg hover:from-primary-700 hover:to-primary-800 transition-all shadow-md hover:shadow-lg"
          >
            Post Comment
          </button>
        </form>
      ) : (
        <div className="mb-8 p-6 bg-blue-50 border border-blue-200 rounded-lg">
          <p className="text-gray-700">
            Please <a href="/login" className="text-primary-600 font-semibold hover:underline">login</a> to join the conversation.
          </p>
        </div>
      )}

      <div className="space-y-4">
        {comments && comments.length > 0 ? (
          comments.map((comment) => (
            <CommentItem key={comment.id} comment={comment} articleId={articleId} />
          ))
        ) : (
          <p className="text-gray-500 text-center py-8">No comments yet. Be the first to comment!</p>
        )}
      </div>
    </div>
  );
}

