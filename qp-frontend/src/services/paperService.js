import axios from '../utils/axios';

export const paperService = {
  uploadPaper: async (formData) => {
    const response = await axios.post('/api/papers', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  getAllPapers: async () => {
    const response = await axios.get('/api/papers');
    return response.data.data;
  },

  getPapersBySubject: async (subjectId) => {
    const response = await axios.get(`/api/papers/subject/${subjectId}`);
    return response.data.data;
  },

  getPapersByType: async (examType) => {
    const response = await axios.get(`/api/papers/type/${examType}`);
    return response.data.data;
  },

  getPaperById: async (id) => {
    const response = await axios.get(`/api/papers/${id}`);
    return response.data.data;
  },
};