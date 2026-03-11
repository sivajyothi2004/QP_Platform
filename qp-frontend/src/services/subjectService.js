import axios from '../utils/axios';

export const subjectService = {
  getAllSubjects: async () => {
    const response = await axios.get('/api/subjects');
    return response.data.data;
  },

  getSubjectById: async (id) => {
    const response = await axios.get(`/api/subjects/${id}`);
    return response.data.data;
  },

  searchSubjects: async (keyword) => {
    const response = await axios.get(`/api/subjects/search?keyword=${keyword}`);
    return response.data.data;
  },

  getSubjectsBySemester: async (semester) => {
    const response = await axios.get(`/api/subjects/semester/${semester}`);
    return response.data.data;
  },
};