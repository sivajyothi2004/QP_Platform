import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { subjectService } from '../services/subjectService';
import { paperService } from '../services/paperService';
import { useAuth } from '../context/AuthContext';
import './UploadPage.css';

function UploadPaperPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, logout } = useAuth();

  const [subject, setSubject] = useState(null);
  const [formData, setFormData] = useState({
    title: '',
    academicYear: '2023-2024',
    examType: 'CAT_1'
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
      // Validate file type
      if (selectedFile.type !== 'application/pdf') {
        setError('Only PDF files are allowed');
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
      setError('Please select a PDF file');
      return;
    }

    setLoading(true);

    try {
      const uploadData = new FormData();
      uploadData.append('title', formData.title);
      uploadData.append('academicYear', formData.academicYear);
      uploadData.append('examType', formData.examType);
      uploadData.append('subjectId', id);
      uploadData.append('file', file);

      const response = await paperService.uploadPaper(uploadData);
      
      if (response.success) {
        alert('Question paper uploaded successfully! It will be visible after admin approval.');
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
          <h1>Upload Question Paper</h1>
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
              <label>Paper Title *</label>
              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={handleChange}
                required
                placeholder="e.g., Data Structures CAT-1 2023"
              />
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Academic Year *</label>
                <input
                  type="text"
                  name="academicYear"
                  value={formData.academicYear}
                  onChange={handleChange}
                  required
                  placeholder="e.g., 2023-2024"
                />
              </div>

              <div className="form-group">
                <label>Exam Type *</label>
                <select
                  name="examType"
                  value={formData.examType}
                  onChange={handleChange}
                  required
                >
                  <option value="CAT_1">CAT-1</option>
                  <option value="CAT_2">CAT-2</option>
                  <option value="FAT">FAT</option>
                </select>
              </div>
            </div>

            <div className="form-group">
              <label>Upload PDF File *</label>
              <div className="file-input-wrapper">
                <input
                  type="file"
                  accept=".pdf"
                  onChange={handleFileChange}
                  required
                  id="file-input"
                />
                <label htmlFor="file-input" className="file-input-label">
                  {file ? (
                    <span>✓ {file.name}</span>
                  ) : (
                    <span>📄 Choose PDF file (max 10MB)</span>
                  )}
                </label>
              </div>
              {file && (
                <div className="file-info">
                  <p>File size: {(file.size / 1024 / 1024).toFixed(2)} MB</p>
                </div>
              )}
            </div>

            <div className="guidelines">
              <h4>📋 Upload Guidelines:</h4>
              <ul>
                <li>Only PDF files are accepted</li>
                <li>Maximum file size: 10 MB</li>
                <li>Ensure the paper is clearly readable</li>
                <li>Papers will be reviewed by admin before publishing</li>
                <li>Do not upload copyrighted material</li>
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
                {loading ? 'Uploading...' : 'Upload Question Paper'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}

export default UploadPaperPage;