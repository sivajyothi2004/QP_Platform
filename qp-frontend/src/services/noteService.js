import axios from '../utils/axios';

export const noteService = {
  uploadNote: async (formData) => {
    const response = await axios.post('/api/notes', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  getAllNotes: async () => {
    const response = await axios.get('/api/notes');
    return response.data.data;
  },

  getNotesBySubject: async (subjectId) => {
    const response = await axios.get(`/api/notes/subject/${subjectId}`);
    return response.data.data;
  },

  getNotesByType: async (noteType) => {
    const response = await axios.get(`/api/notes/type/${noteType}`);
    return response.data.data;
  },

  trackDownload: async (noteId) => {
    await axios.post(`/api/notes/${noteId}/download`);
  },
};