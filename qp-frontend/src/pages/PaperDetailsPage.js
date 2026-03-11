import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { paperService } from '../services/paperService';
import { solutionService } from '../services/solutionService';
import { commentService } from '../services/commentService';
import { useAuth } from '../context/AuthContext';
import './PaperDetailsPage.css';

function PaperDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, logout } = useAuth();

  const [paper, setPaper] = useState(null);
  const [solutions, setSolutions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAddSolution, setShowAddSolution] = useState(false);

  // Add solution form
  const [solutionForm, setSolutionForm] = useState({
    solutionType: 'TEXT',
    textContent: '',
    videoUrl: '',
  });
  const [imageFile, setImageFile] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  // Comments
  const [expandedComments, setExpandedComments] = useState({});
  const [commentTexts, setCommentTexts] = useState({});

  useEffect(() => {
    loadData();
  }, [id]);

  const loadData = async () => {
    try {
      const [paperData, solutionsData] = await Promise.all([
        paperService.getPaperById(id),
        solutionService.getSolutionsByPaper(id)
      ]);

      setPaper(paperData);
      setSolutions(solutionsData);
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

  const handleAddSolution = async (e) => {
    e.preventDefault();
    setSubmitting(true);

    try {
      const formData = new FormData();
      formData.append('solutionType', solutionForm.solutionType);
      formData.append('questionPaperId', id);

      if (solutionForm.textContent) {
        formData.append('textContent', solutionForm.textContent);
      }
      if (solutionForm.videoUrl) {
        formData.append('videoUrl', solutionForm.videoUrl);
      }
      if (imageFile) {
        formData.append('image', imageFile);
      }

      await solutionService.addSolution(formData);
      
      alert('Solution added successfully!');
      setShowAddSolution(false);
      setSolutionForm({ solutionType: 'TEXT', textContent: '', videoUrl: '' });
      setImageFile(null);
      loadData();
    } catch (error) {
      alert('Failed to add solution: ' + (error.response?.data?.message || error.message));
    } finally {
      setSubmitting(false);
    }
  };

  const handleLike = async (solutionId) => {
    try {
      await solutionService.likeSolution(solutionId);
      loadData();
    } catch (error) {
      console.error('Error liking solution:', error);
    }
  };

  const handleDislike = async (solutionId) => {
    try {
      await solutionService.dislikeSolution(solutionId);
      loadData();
    } catch (error) {
      console.error('Error disliking solution:', error);
    }
  };

  const toggleComments = async (solutionId) => {
    if (expandedComments[solutionId]) {
      setExpandedComments({ ...expandedComments, [solutionId]: null });
    } else {
      try {
        const comments = await commentService.getCommentsBySolution(solutionId);
        setExpandedComments({ ...expandedComments, [solutionId]: comments });
      } catch (error) {
        console.error('Error loading comments:', error);
      }
    }
  };

  const handleAddComment = async (solutionId) => {
    const content = commentTexts[solutionId];
    if (!content || !content.trim()) return;

    try {
      await commentService.addComment(content, solutionId);
      setCommentTexts({ ...commentTexts, [solutionId]: '' });
      toggleComments(solutionId);
    } catch (error) {
      alert('Failed to add comment');
    }
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  if (!paper) {
    return <div className="error">Paper not found</div>;
  }

  return (
    <div className="paper-details-container">
      {/* Navbar */}
      <nav className="navbar">
        <div className="nav-left">
          <button onClick={() => navigate(`/subject/${paper.subjectId}`)} className="back-btn">
            ← Back to Subject
          </button>
          <h1>Question Paper Details</h1>
        </div>
        <div className="nav-right">
          <span>Welcome, {user?.name}</span>
          <button onClick={logout} className="logout-btn">Logout</button>
        </div>
      </nav>

      {/* Paper Header */}
      <div className="paper-header-section">
        <div className="paper-info">
          <h2>{paper.title}</h2>
          <div className="paper-meta-row">
            <span className={`exam-badge ${paper.examType}`}>
              {paper.examType.replace('_', '-')}
            </span>
            <span>📅 {paper.academicYear}</span>
            <span>📚 {paper.subjectName}</span>
            <span>👁️ {paper.viewCount} views</span>
          </div>
          <p className="uploaded-info">Uploaded by {paper.uploaderName}</p>
        </div>
        <div className="paper-actions">
          <button
            className="btn-download"
            onClick={() => handleDownload(paper.fileUrl, paper.title)}
          >
            📥 Download Paper
          </button>
          <button 
            className="btn-add-solution"
            onClick={() => setShowAddSolution(!showAddSolution)}
          >
            {showAddSolution ? '✕ Cancel' : '+ Add Solution'}
          </button>
        </div>
      </div>

      {/* Add Solution Form */}
      {showAddSolution && (
        <div className="add-solution-section">
          <h3>Add Your Solution</h3>
          <form onSubmit={handleAddSolution}>
            <div className="form-group">
              <label>Solution Type</label>
              <select
                value={solutionForm.solutionType}
                onChange={(e) => setSolutionForm({ ...solutionForm, solutionType: e.target.value })}
              >
                <option value="TEXT">Text Explanation</option>
                <option value="IMAGE">Image (Handwritten/Diagram)</option>
                <option value="VIDEO">Video Link</option>
                <option value="MIXED">Mixed (Text + Image/Video)</option>
              </select>
            </div>

            {(solutionForm.solutionType === 'TEXT' || solutionForm.solutionType === 'MIXED') && (
              <div className="form-group">
                <label>Text Explanation</label>
                <textarea
                  value={solutionForm.textContent}
                  onChange={(e) => setSolutionForm({ ...solutionForm, textContent: e.target.value })}
                  rows="6"
                  placeholder="Explain your solution step by step..."
                  required={solutionForm.solutionType === 'TEXT'}
                />
              </div>
            )}

            {(solutionForm.solutionType === 'IMAGE' || solutionForm.solutionType === 'MIXED') && (
              <div className="form-group">
                <label>Upload Image</label>
                <input
                  type="file"
                  accept="image/*"
                  onChange={(e) => setImageFile(e.target.files[0])}
                  required={solutionForm.solutionType === 'IMAGE'}
                />
              </div>
            )}

            {(solutionForm.solutionType === 'VIDEO' || solutionForm.solutionType === 'MIXED') && (
              <div className="form-group">
                <label>Video URL (YouTube/Drive)</label>
                <input
                  type="url"
                  value={solutionForm.videoUrl}
                  onChange={(e) => setSolutionForm({ ...solutionForm, videoUrl: e.target.value })}
                  placeholder="https://www.youtube.com/watch?v=..."
                  required={solutionForm.solutionType === 'VIDEO'}
                />
              </div>
            )}

            <button type="submit" disabled={submitting} className="btn-submit-solution">
              {submitting ? 'Submitting...' : 'Submit Solution'}
            </button>
          </form>
        </div>
      )}

      {/* Solutions List */}
      <div className="solutions-section">
        <h3>Solutions ({solutions.length})</h3>

        {solutions.length === 0 ? (
          <div className="empty-state">
            <p>No solutions yet. Be the first to add one!</p>
          </div>
        ) : (
          <div className="solutions-list">
            {solutions.map((solution) => (
              <div key={solution.id} className="solution-card">
                <div className="solution-header">
                  <div className="author-info">
                    <strong>{solution.authorName}</strong>
                    <span className="solution-type-badge">{solution.solutionType}</span>
                  </div>
                  <span className="solution-date">
                    {new Date(solution.createdAt).toLocaleDateString()}
                  </span>
                </div>

                <div className="solution-content">
                  {solution.textContent && (
                    <div className="text-content">
                      <p>{solution.textContent}</p>
                    </div>
                  )}

                  {solution.imageUrl && (
                    <div className="image-content">
                      <img src={solution.imageUrl} alt="Solution" />
                    </div>
                  )}

                  {solution.videoUrl && (
                    <div className="video-content">
                      <a href={solution.videoUrl} target="_blank" rel="noopener noreferrer">
                        🎥 Watch Video Solution
                      </a>
                    </div>
                  )}
                </div>

                <div className="solution-actions">
                  <div className="vote-buttons">
                    <button
                      className={`vote-btn ${solution.userVote === 'LIKE' ? 'active' : ''}`}
                      onClick={() => handleLike(solution.id)}
                    >
                      👍 {solution.likeCount}
                    </button>
                    <button
                      className={`vote-btn ${solution.userVote === 'DISLIKE' ? 'active' : ''}`}
                      onClick={() => handleDislike(solution.id)}
                    >
                      👎 {solution.dislikeCount}
                    </button>
                  </div>

                  <button
                    className="comment-btn"
                    onClick={() => toggleComments(solution.id)}
                  >
                    💬 {solution.commentCount} Comments
                  </button>
                </div>

                {/* Comments Section */}
                {expandedComments[solution.id] && (
                  <div className="comments-section">
                    <div className="add-comment">
                      <input
                        type="text"
                        placeholder="Add a comment..."
                        value={commentTexts[solution.id] || ''}
                        onChange={(e) => setCommentTexts({ ...commentTexts, [solution.id]: e.target.value })}
                        onKeyPress={(e) => e.key === 'Enter' && handleAddComment(solution.id)}
                      />
                      <button onClick={() => handleAddComment(solution.id)}>Post</button>
                    </div>

                    <div className="comments-list">
                      {expandedComments[solution.id]?.map((comment) => (
                        <div key={comment.id} className="comment">
                          <strong>{comment.userName}</strong>
                          <p>{comment.content}</p>
                          <span className="comment-date">
                            {new Date(comment.createdAt).toLocaleDateString()}
                          </span>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default PaperDetailsPage;