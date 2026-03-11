import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { subjectService } from '../services/subjectService';
import { noteService } from '../services/noteService';
import { useAuth } from '../context/AuthContext';
import './UploadPage.css';

function UploadNotePage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, logout } = useAuth();

  const [subject, setSubject] = useState(null);
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    noteType: 'HANDWRITTEN'
  });
  const [file, setFile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    loadSubject();
  }, [id]);

  const loadSubject = async () => {
    try {
      const data = await subjectService.getSubjectById(id);
      setSubject(data);
    } catch (error) {
      console.error('Error loading subject:', error);
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleFileChange = (e) => {
    const selectedFile = e.target.files[0];
    if (selectedFile) {
      // Validate file type (PDF, images, ZIP)
      const allowedTypes = [
        'application/pdf',
        'image/jpeg',
        'image/jpg',
        'image/png',
        'application/zip',
        'application/x-zip-compressed'
      ];

      if (!allowedTypes.includes(selectedFile.type)) {
        setError('Only PDF, Images (JPG, PNG), and ZIP files are allowed');
        setFile(null);
        return;
      }

      // Validate file size (max 10MB)
      if (selectedFile.size > 10 * 1024 * 1024) {
        setError('File size must be less than 10MB');
        setFile(null);
        return;
      }

      setFile(selectedFile);
      setError('');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (!file) {
      setError('Please select a file');
      return;
    }

    setLoading(true);

    try {
      const uploadData = new FormData();
      uploadData.append('title', formData.title);
      uploadData.append('description', formData.description);
      uploadData.append('noteType', formData.noteType);
      uploadData.append('subjectId', id);
      uploadData.append('file', file);

      const response = await noteService.uploadNote(uploadData);
      
      if (response.success) {
        alert('Notes uploaded successfully! It will be visible after admin approval.');
        navigate(`/subject/${id}`);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Upload failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  if (!subject) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="upload-container">
      {/* Navbar */}
      <nav className="navbar">
        <div className="nav-left">
          <button onClick={() => navigate(`/subject/${id}`)} className="back-btn">
            ← Back to Subject
          </button>
          <h1>Upload Notes</h1>
        </div>
        <div className="nav-right">
          <span>Welcome, {user?.name}</span>
          <button onClick={logout} className="logout-btn">Logout</button>
        </div>
      </nav>

      {/* Upload Form */}
      <div className="upload-content">
        <div className="upload-box">
          <div className="subject-info-banner">
            <h2>{subject.name}</h2>
            <p>{subject.courseCode} • Semester {subject.semester}</p>
          </div>

          {error && <div className="error-message">{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Note Title *</label>
              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={handleChange}
                required
                placeholder="e.g., Chapter 1-5 Complete Notes"
              />
            </div>

            <div className="form-group">
              <label>Description (Optional)</label>
              <textarea
                name="description"
                value={formData.description}
                onChange={handleChange}
                rows="3"
                placeholder="Brief description of the notes (optional)"
              />
            </div>

            <div className="form-group">
              <label>Note Type *</label>
              <select
                name="noteType"
                value={formData.noteType}
                onChange={handleChange}
                required
              >
                <option value="HANDWRITTEN">Handwritten Notes</option>
                <option value="TYPED">Typed Notes</option>
                <option value="SUMMARY">Chapter Summary</option>
                <option value="FORMULA_SHEET">Formula Sheet</option>
                <option value="PREVIOUS_YEAR_SOLUTIONS">Previous Year Solutions</option>
                <option value="REFERENCE_MATERIAL">Reference Material</option>
                <option value="LAB_MANUAL">Lab Manual</option>
                <option value="PROJECT_REPORT">Project Report</option>
              </select>
            </div>

            <div className="form-group">
              <label>Upload File *</label>
              <div className="file-input-wrapper">
                <input
                  type="file"
                  accept=".pdf,.jpg,.jpeg,.png,.zip"
                  onChange={handleFileChange}
                  required
                  id="file-input"
                />
                <label htmlFor="file-input" className="file-input-label">
                  {file ? (
                    <span>✓ {file.name}</span>
                  ) : (
                    <span>📎 Choose file (PDF, Image, or ZIP - max 10MB)</span>
                  )}
                </label>
              </div>
              {file && (
                <div className="file-info">
                  <p>File size: {(file.size / 1024 / 1024).toFixed(2)} MB</p>
                  <p>File type: {file.type}</p>
                </div>
              )}
            </div>

            <div className="guidelines">
              <h4>📋 Upload Guidelines:</h4>
              <ul>
                <li>Accepted formats: PDF, Images (JPG, PNG), ZIP files</li>
                <li>Maximum file size: 10 MB</li>
                <li>Ensure notes are clearly readable</li>
                <li>Notes will be reviewed by admin before publishing</li>
                <li>Do not upload copyrighted material without permission</li>
                <li>For multiple images, upload as a ZIP file</li>
              </ul>
            </div>

            <div className="form-actions">
              <button
                type="button"
                onClick={() => navigate(`/subject/${id}`)}
                className="btn-cancel"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={loading || !file}
                className="btn-submit"
              >
                {loading ? 'Uploading...' : 'Upload Notes'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}

export default UploadNotePage;