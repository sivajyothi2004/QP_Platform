import axios from '../utils/axios';

export const commentService = {
  // Add comment
  addComment: async (content, solutionId, parentCommentId = null) => {
    const response = await axios.post('/api/comments', {
      content,
      solutionId,
      parentCommentId,
    });
    return response.data;
  },

  // Get comments by solution
  getCommentsBySolution: async (solutionId) => {
    const response = await axios.get(`/api/comments/solution/${solutionId}`);
    return response.data.data;
  },

  // Update comment
  updateComment: async (commentId, content) => {
    const response = await axios.put(`/api/comments/${commentId}?content=${encodeURIComponent(content)}`);
    return response.data;
  },

  // Delete comment
  deleteComment: async (commentId) => {
    const response = await axios.delete(`/api/comments/${commentId}`);
    return response.data;
  },
};