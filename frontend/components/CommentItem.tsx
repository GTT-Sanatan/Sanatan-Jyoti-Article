import { useMutation, useQueryClient } from '@tanstack/react-query';
import { commentService } from '@/lib/comments';
import { authService } from '@/lib/auth';
import { userService } from '@/lib/user';
import { Comment } from '@/lib/api';
import { formatDistanceToNow } from 'date-fns';
import { useState, useEffect } from 'react';

interface CommentItemProps {
  comment: Comment;
  articleId: string;
}

export default function CommentItem({ comment, articleId }: CommentItemProps) {
  const [isReplying, setIsReplying] = useState(false);
  const [replyText, setReplyText] = useState('');
  const [isEditing, setIsEditing] = useState(false);
  const [editText, setEditText] = useState(comment.text);
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [currentUserId, setCurrentUserId] = useState<string | null>(null);
  const queryClient = useQueryClient();

  useEffect(() => {
    setIsAuthenticated(authService.isAuthenticated());
    setCurrentUserId(userService.getUserIdFromToken());
  }, []);
  
  const isOwner = currentUserId === comment.userId;
  const hasLiked = currentUserId ? comment.likes?.includes(currentUserId) : false;

  // Get replies from comment object
  const replies = comment.replies || [];

  const createReplyMutation = useMutation({
    mutationFn: (text: string) => commentService.createComment(articleId, text, comment.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['comments', articleId] });
      setIsReplying(false);
      setReplyText('');
    },
  });

  const updateCommentMutation = useMutation({
    mutationFn: (text: string) => commentService.updateComment(comment.id, text),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['comments', articleId] });
      setIsEditing(false);
    },
  });

  const deleteCommentMutation = useMutation({
    mutationFn: () => commentService.deleteComment(comment.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['comments', articleId] });
    },
  });

  const likeCommentMutation = useMutation({
    mutationFn: () => {
      if (!comment.id) {
        throw new Error('Comment ID is missing');
      }
      return commentService.likeComment(comment.id);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['comments', articleId] });
    },
    onError: (error: any) => {
      console.error('Error liking comment:', error);
      if (error.response?.status === 401) {
        alert('Please login to like comments');
      } else if (error.response?.status === 404) {
        console.error('Comment not found:', comment.id);
      } else {
        console.error('Failed to like comment:', error.response?.data || error.message);
      }
    },
  });

  if (comment.isHidden) {
    return (
      <div className="p-4 bg-gray-100 rounded-md text-gray-500 italic">
        Comment removed by moderator
      </div>
    );
  }

  return (
    <div className="border-l-3 border-primary-200 pl-6 py-3 bg-gray-50 rounded-r-lg mb-3">
      <div className="flex items-start justify-between mb-2">
        <div className="flex items-center">
          <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center text-white font-semibold text-sm mr-3">
            {comment.username?.charAt(0).toUpperCase() || 'U'}
          </div>
          <div>
            <span className="font-semibold text-gray-900 block">{comment.username || 'Unknown User'}</span>
            <span className="text-xs text-gray-500">
              {formatDistanceToNow(new Date(comment.createdAt), { addSuffix: true })}
              {comment.editedAt && ' • edited'}
            </span>
          </div>
        </div>
        <div className="flex items-center space-x-2">
          <button
            onClick={async (e) => {
              e.preventDefault();
              e.stopPropagation();
              if (!isAuthenticated) {
                console.log('User not authenticated, cannot like comment');
                return;
              }
              if (likeCommentMutation.isPending) {
                console.log('Like request already in progress');
                return;
              }
              if (!comment.id) {
                console.error('Cannot like: comment ID is missing', comment);
                return;
              }
              console.log('Liking comment:', comment.id);
              try {
                likeCommentMutation.mutate();
              } catch (error) {
                console.error('Error in like button click:', error);
              }
            }}
            disabled={!isAuthenticated || likeCommentMutation.isPending}
            className={`flex items-center space-x-1.5 px-2 py-1 rounded-md transition-all ${
              hasLiked
                ? 'text-red-600 bg-red-50 hover:bg-red-100'
                : 'text-gray-600 hover:text-red-600 hover:bg-gray-100'
            } ${!isAuthenticated ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'}`}
            title={!isAuthenticated ? 'Login to like comments' : hasLiked ? 'Unlike' : 'Like'}
          >
            {hasLiked ? (
              <svg className="w-5 h-5 fill-current" viewBox="0 0 20 20" fill="currentColor">
                <path fillRule="evenodd" d="M3.172 5.172a4 4 0 015.656 0L10 6.343l1.172-1.171a4 4 0 115.656 5.656L10 17.657l-6.828-6.829a4 4 0 010-5.656z" clipRule="evenodd" />
              </svg>
            ) : (
              <svg className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth={2} viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
              </svg>
            )}
            <span className="font-semibold text-sm">{comment.likes?.length || 0}</span>
          </button>
        </div>
      </div>

      {isEditing ? (
        <div className="mb-2">
          <textarea
            value={editText}
            onChange={(e) => setEditText(e.target.value)}
            className="w-full px-3 py-2 border rounded-md"
            rows={2}
          />
          <div className="mt-2 space-x-2">
            <button
              onClick={() => updateCommentMutation.mutate(editText)}
              className="px-3 py-1 bg-primary-600 text-white text-sm rounded-md"
            >
              Save
            </button>
            <button
              onClick={() => setIsEditing(false)}
              className="px-3 py-1 bg-gray-200 text-sm rounded-md"
            >
              Cancel
            </button>
          </div>
        </div>
      ) : (
        <p className="text-gray-800 mb-3 leading-relaxed">{comment.text}</p>
      )}

      <div className="flex items-center space-x-4 text-sm">
        {isAuthenticated && !isEditing && (
          <>
            <button
              onClick={() => setIsReplying(!isReplying)}
              className="text-primary-600 hover:text-primary-700 font-medium hover:underline transition-colors"
            >
              Reply
            </button>
            {isOwner && (
              <>
                <button
                  onClick={() => setIsEditing(true)}
                  className="text-gray-600 hover:text-gray-700 font-medium hover:underline transition-colors"
                >
                  Edit
                </button>
                <button
                  onClick={() => {
                    if (confirm('Are you sure you want to delete this comment?')) {
                      deleteCommentMutation.mutate();
                    }
                  }}
                  className="text-red-600 hover:text-red-700 font-medium hover:underline transition-colors"
                >
                  Delete
                </button>
              </>
            )}
          </>
        )}
      </div>

      {isReplying && (
        <div className="mt-4">
          <textarea
            value={replyText}
            onChange={(e) => setReplyText(e.target.value)}
            placeholder="Write a reply..."
            className="w-full px-3 py-2 border rounded-md"
            rows={2}
          />
          <div className="mt-2 space-x-2">
            <button
              onClick={() => createReplyMutation.mutate(replyText)}
              className="px-3 py-1 bg-primary-600 text-white text-sm rounded-md"
            >
              Post Reply
            </button>
            <button
              onClick={() => setIsReplying(false)}
              className="px-3 py-1 bg-gray-200 text-sm rounded-md"
            >
              Cancel
            </button>
          </div>
        </div>
      )}

      {replies && replies.length > 0 && (
        <div className="mt-4 ml-2 space-y-2">
          {replies.map((reply) => (
            <CommentItem key={reply.id} comment={reply} articleId={articleId} />
          ))}
        </div>
      )}
    </div>
  );
}

