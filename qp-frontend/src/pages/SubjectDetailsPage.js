import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { subjectService } from '../services/subjectService';
import { paperService } from '../services/paperService';
import { noteService } from '../services/noteService';
import { useAuth } from '../context/AuthContext';
import './SubjectDetailsPage.css';

function SubjectDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  
  const [subject, setSubject] = useState(null);
  const [papers, setPapers] = useState([]);
  const [notes, setNotes] = useState([]);
  const [activeTab, setActiveTab] = useState('papers');
  const [loading, setLoading] = useState(true);
  const [filterType, setFilterType] = useState('ALL');

  useEffect(() => {
    loadData();
  }, [id]);

  const loadData = async () => {
    try {
      const [subjectData, papersData, notesData] = await Promise.all([
        subjectService.getSubjectById(id),
        paperService.getPapersBySubject(id),
        noteService.getNotesBySubject(id)
      ]);

      setSubject(subjectData);
      setPapers(papersData);
      setNotes(notesData);
    } catch (error) {
      console.error('Error loading data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleDownload = (fileUrl, title) => {
  // Fix: replace image/upload with raw/upload for PDFs, and add fl_attachment
  const downloadUrl = fileUrl
    .replace('/image/upload/', '/raw/upload/fl_attachment/')
    .replace('/raw/upload/fl_attachment/fl_attachment/', '/raw/upload/fl_attachment/'); // prevent doubling
  
  const a = document.createElement('a');
  a.href = downloadUrl;
  a.download = title || 'download';
  a.target = '_blank';
  document.body.appendChild(a);
  a.click();
  a.remove();
};

  const filteredPapers = filterType === 'ALL' 
    ? papers 
    : papers.filter(p => p.examType === filterType);

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  if (!subject) {
    return <div className="error">Subject not found</div>;
  }

  return (
    <div className="subject-details-container">
      {/* Navbar */}
      <nav className="navbar">
        <div className="nav-left">
          <button onClick={() => navigate('/')} className="back-btn">
            ← Back
          </button>
          <h1>Question Paper Platform</h1>
        </div>
        <div className="nav-right">
          <span>Welcome, {user?.name}</span>
          <button onClick={logout} className="logout-btn">Logout</button>
        </div>
      </nav>

      {/* Subject Header */}
      <div className="subject-header">
        <div className="subject-info">
          <h2>{subject.name}</h2>
          <p className="course-code">{subject.courseCode}</p>
          <p className="meta">Semester {subject.semester} • {subject.department}</p>
          {subject.description && <p className="description">{subject.description}</p>}
        </div>
        <div className="action-buttons">
          <button 
            className="upload-btn"
            onClick={() => navigate(`/upload-paper/${id}`)}
          >
            + Upload Question Paper
          </button>
          <button 
            className="upload-btn secondary"
            onClick={() => navigate(`/upload-note/${id}`)}
          >
            + Upload Notes
          </button>
        </div>
      </div>

      {/* Tabs */}
      <div className="tabs">
        <button 
          className={activeTab === 'papers' ? 'active' : ''}
          onClick={() => setActiveTab('papers')}
        >
          Question Papers ({papers.length})
        </button>
        <button 
          className={activeTab === 'notes' ? 'active' : ''}
          onClick={() => setActiveTab('notes')}
        >
          Notes ({notes.length})
        </button>
      </div>

      {/* Content */}
      <div className="content">
        {activeTab === 'papers' && (
          <div className="papers-section">
            {/* Filter */}
            <div className="filter-bar">
              <label>Filter by Exam Type:</label>
              <select value={filterType} onChange={(e) => setFilterType(e.target.value)}>
                <option value="ALL">All Papers</option>
                <option value="CAT_1">CAT-1</option>
                <option value="CAT_2">CAT-2</option>
                <option value="FAT">FAT</option>
              </select>
            </div>

            {/* Papers List */}
            {filteredPapers.length === 0 ? (
              <div className="empty-state">
                <p>No question papers uploaded yet.</p>
                <button onClick={() => navigate(`/upload-paper/${id}`)}>
                  Upload First Paper
                </button>
              </div>
            ) : (
              <div className="papers-grid">
                {filteredPapers.map(paper => (
                  <div key={paper.id} className="paper-card">
                    <div className="paper-header">
                      <h3>{paper.title}</h3>
                      <span className={`exam-badge ${paper.examType}`}>
                        {paper.examType.replace('_', '-')}
                      </span>
                    </div>
                    <div className="paper-meta">
                      <p>📅 {paper.academicYear}</p>
                      <p>👁️ {paper.viewCount} views</p>
                      <p>💬 {paper.solutionCount} solutions</p>
                    </div>
                    <div className="paper-footer">
                      <button 
                        className="btn-primary"
                        onClick={() => navigate(`/paper/${paper.id}`)}
                      >
                        View & Add Solution
                      </button>
                      <button 
                        className="btn-secondary"
                        onClick={() => handleDownload(paper.fileUrl, paper.title)}
                      >
                        📥 Download
                      </button>
                    </div>
                    <p className="uploaded-by">Uploaded by {paper.uploaderName}</p>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {activeTab === 'notes' && (
          <div className="notes-section">
            {notes.length === 0 ? (
              <div className="empty-state">
                <p>No notes uploaded yet.</p>
                <button onClick={() => navigate(`/upload-note/${id}`)}>
                  Upload First Note
                </button>
              </div>
            ) : (
              <div className="notes-grid">
                {notes.map(note => (
                  <div key={note.id} className="note-card">
                    <div className="note-header">
                      <h3>{note.title}</h3>
                      <span className="note-badge">{note.noteType}</span>
                    </div>
                    {note.description && (
                      <p className="note-description">{note.description}</p>
                    )}
                    <div className="note-meta">
                      <p>📥 {note.downloadCount} downloads</p>
                      <p>👁️ {note.viewCount} views</p>
                      <p>📄 {note.fileType}</p>
                    </div>
                    <button 
                      className="btn-download"
                      onClick={() => handleDownload(note.fileUrl, note.title, note.id)}
                    >
                      📥 Download
                    </button>
                    <p className="uploaded-by">Uploaded by {note.uploaderName}</p>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

export default SubjectDetailsPage;