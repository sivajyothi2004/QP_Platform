import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { subjectService } from '../services/subjectService';
import './HomePage.css';

function HomePage() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const [subjects, setSubjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedSemester, setSelectedSemester] = useState('ALL');

  useEffect(() => {
    loadSubjects();
  }, []);

  const loadSubjects = async () => {
    try {
      const data = await subjectService.getAllSubjects();
      setSubjects(data);
    } catch (error) {
      console.error('Error loading subjects:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    if (searchTerm.trim()) {
      try {
        setLoading(true);
        const data = await subjectService.searchSubjects(searchTerm);
        setSubjects(data);
      } catch (error) {
        console.error('Error searching subjects:', error);
      } finally {
        setLoading(false);
      }
    } else {
      loadSubjects();
    }
  };

  const handleSemesterFilter = async (semester) => {
    setSelectedSemester(semester);
    if (semester === 'ALL') {
      loadSubjects();
    } else {
      try {
        setLoading(true);
        const data = await subjectService.getSubjectsBySemester(parseInt(semester));
        setSubjects(data);
      } catch (error) {
        console.error('Error filtering subjects:', error);
      } finally {
        setLoading(false);
      }
    }
  };

  return (
    <div className="home-container">
      <nav className="navbar">
        <h1>Question Paper Platform - VIT AP</h1>
        <div className="nav-right">
          <span className="welcome-text">Welcome, {user?.name}</span>
          <span className="user-role">{user?.role}</span>
          <button onClick={logout} className="logout-btn">Logout</button>
        </div>
      </nav>

      <div className="content">
        <div className="page-header">
          <div>
            <h2>All Subjects</h2>
            <p className="subtitle">Browse question papers and notes by subject</p>
          </div>
          
          {user?.role === 'ADMIN' && (
            <button className="admin-btn" onClick={() => navigate('/admin')}>
              Admin Panel
            </button>
          )}
        </div>

        {/* Search and Filter Section */}
        <div className="filter-section">
          <div className="search-bar">
            <input
              type="text"
              placeholder="Search subjects by name or course code..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
            />
            <button onClick={handleSearch}>🔍 Search</button>
          </div>

          <div className="semester-filter">
            <label>Filter by Semester:</label>
            <div className="semester-buttons">
              {['ALL', '1', '2', '3', '4', '5', '6', '7', '8'].map(sem => (
                <button
                  key={sem}
                  className={selectedSemester === sem ? 'active' : ''}
                  onClick={() => handleSemesterFilter(sem)}
                >
                  {sem === 'ALL' ? 'All' : `Sem ${sem}`}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Subjects Grid */}
        {loading ? (
          <div className="loading-state">
            <div className="spinner"></div>
            <p>Loading subjects...</p>
          </div>
        ) : subjects.length === 0 ? (
          <div className="empty-state">
            <p>No subjects found</p>
            {searchTerm && (
              <button onClick={() => {
                setSearchTerm('');
                loadSubjects();
              }}>
                Clear Search
              </button>
            )}
          </div>
        ) : (
          <>
            <div className="results-count">
              Showing {subjects.length} subject{subjects.length !== 1 ? 's' : ''}
            </div>
            <div className="subjects-grid">
              {subjects.map((subject) => (
                <div 
                  key={subject.id} 
                  className="subject-card"
                  onClick={() => navigate(`/subject/${subject.id}`)}
                >
                  <div className="subject-card-header">
                    <h3>{subject.name}</h3>
                    <span className="semester-badge">Sem {subject.semester}</span>
                  </div>
                  <p className="course-code">{subject.courseCode}</p>
                  <p className="department">{subject.department}</p>
                  {subject.description && (
                    <p className="subject-description">{subject.description}</p>
                  )}
                  <div className="subject-stats">
                    <span>📄 {subject.questionPaperCount || 0} Papers</span>
                    <span>📝 {subject.noteCount || 0} Notes</span>
                  </div>
                  <div className="card-footer">
                    <span className="view-link">View Details →</span>
                  </div>
                </div>
              ))}
            </div>
          </>
        )}
      </div>
    </div>
  );
}

export default HomePage;