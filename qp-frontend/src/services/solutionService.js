import axios from '../utils/axios';

export const solutionService = {
  // Add solution
  addSolution: async (formData) => {
    const response = await axios.post('/api/solutions', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  // Get solutions by paper
  getSolutionsByPaper: async (paperId) => {
    const response = await axios.get(`/api/solutions/paper/${paperId}`);
    return response.data.data;
  },

  // Get top solutions
  getTopSolutions: async (paperId) => {
    const response = await axios.get(`/api/solutions/paper/${paperId}/top`);
    return response.data.data;
  },

  // Like solution
  likeSolution: async (solutionId) => {
    const response = await axios.post(`/api/solutions/${solutionId}/like`);
    return response.data;
  },

  // Dislike solution
  dislikeSolution: async (solutionId) => {
    const response = await axios.post(`/api/solutions/${solutionId}/dislike`);
    return response.data;
  },

  // Get user's vote
  getUserVote: async (solutionId) => {
    const response = await axios.get(`/api/solutions/${solutionId}/vote`);
    return response.data.data;
  },

  // Delete solution
  deleteSolution: async (solutionId) => {
    const response = await axios.delete(`/api/solutions/${solutionId}`);
    return response.data;
  },
};