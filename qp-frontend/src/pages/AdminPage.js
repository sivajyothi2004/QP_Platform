import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './AdminPage.css';

const API_BASE = 'http://localhost:8070/api';

// Google Docs viewer works around Cloudinary CORS/format issues for PDFs
const getViewerUrl = (fileUrl) => {
  if (!fileUrl) return null;
  const lower = fileUrl.toLowerCase();
  if (lower.includes('.pdf') || lower.includes('raw/upload')) {
    return `https://docs.google.com/viewer?url=${encodeURIComponent(fileUrl)}&embedded=true`;
  }
  // Images can be shown directly
  return fileUrl;
};

const isImage = (url) => {
  if (!url) return false;
  return /\.(jpg|jpeg|png|gif|webp|svg)(\?|$)/i.test(url) || url.includes('image/upload');
};

function AdminPage() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const [activeTab, setActiveTab] = useState('dashboard');

  // Pending
  const [pendingPapers, setPendingPapers] = useState([]);
  const [pendingSolutions, setPendingSolutions] = useState([]);
  const [pendingNotes, setPendingNotes] = useState([]);

  // All
  const [allPapers, setAllPapers] = useState([]);
  const [allSolutions, setAllSolutions] = useState([]);
  const [allNotes, setAllNotes] = useState([]);
  const [subjects, setSubjects] = useState([]);

  const [stats, setStats] = useState({ papers: 0, solutions: 0, notes: 0, subjects: 0 });
  const [loading, setLoading] = useState(false);
  const [toast, setToast] = useState(null);
  const [previewFile, setPreviewFile] = useState(null); // { url, title }

  // Subject modal
  const [showSubjectModal, setShowSubjectModal] = useState(false);
  const [editingSubject, setEditingSubject] = useState(null);
  const [subjectForm, setSubjectForm] = useState({
    name: '', courseCode: '', semester: '', department: '', description: ''
  });

  const token = localStorage.getItem('token');
  const authHeaders = {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  };

  const showToast = (message, type = 'success') => {
    setToast({ message, type });
    setTimeout(() => setToast(null), 3500);
  };

  const openPreview = (url, title) => {
    setPreviewFile({ url, title });
  };

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const [ppRes, psRes, pnRes, apRes, asRes, anRes, subsRes] = await Promise.all([
        fetch(`${API_BASE}/papers/admin/pending`, { headers: authHeaders }),
        fetch(`${API_BASE}/solutions/admin/pending`, { headers: authHeaders }),
        fetch(`${API_BASE}/notes/admin/pending`, { headers: authHeaders }),
        fetch(`${API_BASE}/papers`, { headers: authHeaders }),
        fetch(`${API_BASE}/solutions`, { headers: authHeaders }),
        fetch(`${API_BASE}/notes`, { headers: authHeaders }),
        fetch(`${API_BASE}/subjects`, { headers: authHeaders }),
      ]);

      const pp   = (await ppRes.json()).data   || [];
      const ps   = (await psRes.json()).data   || [];
      const pn   = (await pnRes.json()).data   || [];
      const ap   = (await apRes.json()).data   || [];
      const as_  = (await asRes.json()).data   || [];
      const an   = (await anRes.json()).data   || [];
      const subs = (await subsRes.json()).data || [];

      setPendingPapers(pp);
      setPendingSolutions(ps);
      setPendingNotes(pn);
      setAllPapers(ap);
      setAllSolutions(as_);
      setAllNotes(an);
      setSubjects(subs);
      setStats({ papers: pp.length, solutions: ps.length, notes: pn.length, subjects: subs.length });
    } catch (err) {
      showToast('Failed to load data. Check your connection.', 'error');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (!user || user.role !== 'ADMIN') { navigate('/home'); return; }
    fetchData();
  }, [user, navigate, fetchData]);

  // ── Papers ──
  const approvePaper = async (id) => {
    try {
      const res = await fetch(`${API_BASE}/papers/admin/${id}/approve`, { method: 'PUT', headers: authHeaders });
      if (res.ok) { showToast('Paper approved!'); fetchData(); }
      else showToast('Failed to approve paper.', 'error');
    } catch { showToast('Network error.', 'error'); }
  };

  const deletePaper = async (id) => {
    if (!window.confirm('Delete this paper permanently?')) return;
    try {
      const res = await fetch(`${API_BASE}/papers/${id}`, { method: 'DELETE', headers: authHeaders });
      if (res.ok) {
        setPendingPapers(prev => prev.filter(p => p.id !== id));
        setAllPapers(prev => prev.filter(p => p.id !== id));
        showToast('Paper deleted.', 'warning');
      } else showToast('Failed to delete paper.', 'error');
    } catch { showToast('Network error.', 'error'); }
  };

  // ── Solutions ──
  const approveSolution = async (id) => {
    try {
      const res = await fetch(`${API_BASE}/solutions/admin/${id}/approve`, { method: 'PUT', headers: authHeaders });
      if (res.ok) { showToast('Solution approved!'); fetchData(); }
      else showToast('Failed to approve solution.', 'error');
    } catch { showToast('Network error.', 'error'); }
  };

  const deleteSolution = async (id) => {
    if (!window.confirm('Delete this solution permanently?')) return;
    try {
      const res = await fetch(`${API_BASE}/solutions/${id}`, { method: 'DELETE', headers: authHeaders });
      if (res.ok) {
        setPendingSolutions(prev => prev.filter(s => s.id !== id));
        setAllSolutions(prev => prev.filter(s => s.id !== id));
        showToast('Solution deleted.', 'warning');
      } else showToast('Failed to delete solution.', 'error');
    } catch { showToast('Network error.', 'error'); }
  };

  // ── Notes ──
  const approveNote = async (id) => {
    try {
      const res = await fetch(`${API_BASE}/notes/admin/${id}/approve`, { method: 'PUT', headers: authHeaders });
      if (res.ok) { showToast('Note approved!'); fetchData(); }
      else showToast('Failed to approve note.', 'error');
    } catch { showToast('Network error.', 'error'); }
  };

  const deleteNote = async (id) => {
    if (!window.confirm('Delete this note permanently?')) return;
    try {
      const res = await fetch(`${API_BASE}/notes/${id}`, { method: 'DELETE', headers: authHeaders });
      if (res.ok) {
        setPendingNotes(prev => prev.filter(n => n.id !== id));
        setAllNotes(prev => prev.filter(n => n.id !== id));
        showToast('Note deleted.', 'warning');
      } else showToast('Failed to delete note.', 'error');
    } catch { showToast('Network error.', 'error'); }
  };

  // ── Subjects ──
  const openSubjectModal = (subject = null) => {
    if (subject) {
      setEditingSubject(subject);
      setSubjectForm({ name: subject.name, courseCode: subject.courseCode, semester: subject.semester, department: subject.department, description: subject.description || '' });
    } else {
      setEditingSubject(null);
      setSubjectForm({ name: '', courseCode: '', semester: '', department: '', description: '' });
    }
    setShowSubjectModal(true);
  };

  const saveSubject = async () => {
    const { name, courseCode, semester, department } = subjectForm;
    if (!name || !courseCode || !semester || !department) { showToast('Please fill all required fields.', 'error'); return; }
    try {
      const url = editingSubject ? `${API_BASE}/subjects/${editingSubject.id}` : `${API_BASE}/subjects`;
      const method = editingSubject ? 'PUT' : 'POST';
      const res = await fetch(url, { method, headers: authHeaders, body: JSON.stringify({ ...subjectForm, semester: parseInt(subjectForm.semester) }) });
      if (res.ok) { showToast(editingSubject ? 'Subject updated!' : 'Subject created!'); setShowSubjectModal(false); fetchData(); }
      else { const err = await res.json(); showToast(err.message || 'Failed to save subject.', 'error'); }
    } catch { showToast('Network error.', 'error'); }
  };

  const deleteSubject = async (id) => {
    if (!window.confirm('Delete this subject? All related papers and notes will also be deleted.')) return;
    try {
      const res = await fetch(`${API_BASE}/subjects/${id}`, { method: 'DELETE', headers: authHeaders });
      if (res.ok) { setSubjects(prev => prev.filter(s => s.id !== id)); showToast('Subject deleted.', 'warning'); }
      else showToast('Failed to delete subject.', 'error');
    } catch { showToast('Network error.', 'error'); }
  };

  // ── Helpers ──
  const formatDate = (d) => d ? new Date(d).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }) : '—';

  const examTypeBadge = (type) => {
    const map = { CAT_1: 'cat1', CAT_2: 'cat2', FAT: 'fat' };
    return <span className={`exam-badge ${map[type] || ''}`}>{type?.replace('_', ' ')}</span>;
  };

  const solutionTypeBadge = (type) => <span className={`sol-badge sol-${type?.toLowerCase()}`}>{type}</span>;

  const totalPending = stats.papers + stats.solutions + stats.notes;

  const navItems = [
    { id: 'dashboard',         icon: '◈',  label: 'Dashboard' },
    { id: 'papers',            icon: '📄', label: 'Pending Papers',    badge: stats.papers },
    { id: 'solutions',         icon: '💡', label: 'Pending Solutions', badge: stats.solutions },
    { id: 'notes',             icon: '📝', label: 'Pending Notes',     badge: stats.notes },
    { id: 'manage-papers',     icon: '🗂️', label: 'All Papers' },
    { id: 'manage-solutions',  icon: '🗃️', label: 'All Solutions' },
    { id: 'manage-notes',      icon: '📋', label: 'All Notes' },
    { id: 'subjects',          icon: '📚', label: 'Manage Subjects' },
  ];

  // ── View File Button ──
  const ViewFileBtn = ({ url, title }) => (
    <button className="view-file-btn" onClick={() => openPreview(url, title)}>
      {isImage(url) ? '🖼 View Image' : '👁 View File'}
    </button>
  );

  return (
    <div className="admin-root">

      {/* ── Sidebar ── */}
      <aside className="admin-sidebar">
        <div className="sidebar-brand">
          <div className="brand-icon">⚡</div>
          <div>
            <div className="brand-title">VIT AP</div>
            <div className="brand-sub">Admin Panel</div>
          </div>
        </div>
        <nav className="sidebar-nav">
          {navItems.map(item => (
            <button key={item.id} className={`nav-item ${activeTab === item.id ? 'active' : ''}`} onClick={() => setActiveTab(item.id)}>
              <span className="nav-icon">{item.icon}</span>
              <span className="nav-label">{item.label}</span>
              {item.badge > 0 && <span className="nav-badge">{item.badge}</span>}
            </button>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div className="admin-info">
            <div className="admin-avatar">{user?.name?.[0]?.toUpperCase() || 'A'}</div>
            <div>
              <div className="admin-name">{user?.name || 'Admin'}</div>
              <div className="admin-role">Administrator</div>
            </div>
          </div>
          <div className="sidebar-actions">
            <button className="go-home-btn" onClick={() => navigate('/')}>← Home</button>
            <button className="logout-btn" onClick={logout}>Logout</button>
          </div>
        </div>
      </aside>

      {/* ── Main ── */}
      <main className="admin-main">
        <header className="admin-header">
          <div>
            <h1 className="page-title">
              {activeTab === 'dashboard'        && 'Dashboard'}
              {activeTab === 'papers'           && 'Pending Question Papers'}
              {activeTab === 'solutions'        && 'Pending Solutions'}
              {activeTab === 'notes'            && 'Pending Notes'}
              {activeTab === 'manage-papers'    && 'All Question Papers'}
              {activeTab === 'manage-solutions' && 'All Solutions'}
              {activeTab === 'manage-notes'     && 'All Notes'}
              {activeTab === 'subjects'         && 'Manage Subjects'}
            </h1>
            <p className="page-subtitle">
              {activeTab === 'dashboard'        && `${totalPending} item${totalPending !== 1 ? 's' : ''} pending review`}
              {activeTab === 'papers'           && `${stats.papers} paper${stats.papers !== 1 ? 's' : ''} awaiting approval`}
              {activeTab === 'solutions'        && `${stats.solutions} solution${stats.solutions !== 1 ? 's' : ''} awaiting approval`}
              {activeTab === 'notes'            && `${stats.notes} note${stats.notes !== 1 ? 's' : ''} awaiting approval`}
              {activeTab === 'manage-papers'    && `${allPapers.length} approved papers total`}
              {activeTab === 'manage-solutions' && `${allSolutions.length} approved solutions total`}
              {activeTab === 'manage-notes'     && `${allNotes.length} approved notes total`}
              {activeTab === 'subjects'         && `${subjects.length} subjects in the system`}
            </p>
          </div>
          <button className="refresh-btn" onClick={fetchData} disabled={loading}>
            <span className={loading ? 'spin' : ''}>↻</span> Refresh
          </button>
        </header>

        <div className="admin-content">

          {/* ════ DASHBOARD ════ */}
          {activeTab === 'dashboard' && (
            <div className="dashboard-view">
              <div className="stats-grid">
                <div className="stat-card stat-papers" onClick={() => setActiveTab('papers')}>
                  <div className="stat-icon">📄</div>
                  <div className="stat-info"><div className="stat-value">{stats.papers}</div><div className="stat-label">Pending Papers</div></div>
                  <div className="stat-arrow">→</div>
                </div>
                <div className="stat-card stat-solutions" onClick={() => setActiveTab('solutions')}>
                  <div className="stat-icon">💡</div>
                  <div className="stat-info"><div className="stat-value">{stats.solutions}</div><div className="stat-label">Pending Solutions</div></div>
                  <div className="stat-arrow">→</div>
                </div>
                <div className="stat-card stat-notes" onClick={() => setActiveTab('notes')}>
                  <div className="stat-icon">📝</div>
                  <div className="stat-info"><div className="stat-value">{stats.notes}</div><div className="stat-label">Pending Notes</div></div>
                  <div className="stat-arrow">→</div>
                </div>
                <div className="stat-card stat-subjects" onClick={() => setActiveTab('subjects')}>
                  <div className="stat-icon">📚</div>
                  <div className="stat-info"><div className="stat-value">{stats.subjects}</div><div className="stat-label">Total Subjects</div></div>
                  <div className="stat-arrow">→</div>
                </div>
              </div>

              <div className="dashboard-panels">
                <div className="dash-panel">
                  <div className="dash-panel-header">
                    <h3>Pending Papers</h3>
                    {stats.papers > 0 && <button className="view-all-btn" onClick={() => setActiveTab('papers')}>View all {stats.papers} →</button>}
                  </div>
                  {pendingPapers.length === 0 ? <div className="empty-panel"><span className="empty-icon">✅</span><p>All caught up!</p></div> : (
                    <div className="dash-list">
                      {pendingPapers.slice(0, 4).map(paper => (
                        <div key={paper.id} className="dash-list-item">
                          <div className="dli-info">
                            <div className="dli-title">{paper.title}</div>
                            <div className="dli-meta">{paper.subjectName} · {paper.academicYear} · {examTypeBadge(paper.examType)}</div>
                          </div>
                          <div className="dli-actions">
                            <button className="approve-sm" onClick={() => approvePaper(paper.id)}>✓</button>
                            <button className="reject-sm" onClick={() => deletePaper(paper.id)}>✕</button>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>

                <div className="dash-panel">
                  <div className="dash-panel-header">
                    <h3>Pending Notes</h3>
                    {stats.notes > 0 && <button className="view-all-btn" onClick={() => setActiveTab('notes')}>View all {stats.notes} →</button>}
                  </div>
                  {pendingNotes.length === 0 ? <div className="empty-panel"><span className="empty-icon">✅</span><p>All caught up!</p></div> : (
                    <div className="dash-list">
                      {pendingNotes.slice(0, 4).map(note => (
                        <div key={note.id} className="dash-list-item">
                          <div className="dli-info">
                            <div className="dli-title">{note.title}</div>
                            <div className="dli-meta">{note.subjectName} · {note.noteType} · {formatDate(note.createdAt)}</div>
                          </div>
                          <div className="dli-actions">
                            <button className="approve-sm" onClick={() => approveNote(note.id)}>✓</button>
                            <button className="reject-sm" onClick={() => deleteNote(note.id)}>✕</button>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>

                <div className="dash-panel">
                  <div className="dash-panel-header">
                    <h3>Pending Solutions</h3>
                    {stats.solutions > 0 && <button className="view-all-btn" onClick={() => setActiveTab('solutions')}>View all {stats.solutions} →</button>}
                  </div>
                  {pendingSolutions.length === 0 ? <div className="empty-panel"><span className="empty-icon">✅</span><p>All caught up!</p></div> : (
                    <div className="dash-list">
                      {pendingSolutions.slice(0, 4).map(sol => (
                        <div key={sol.id} className="dash-list-item">
                          <div className="dli-info">
                            <div className="dli-title">For: {sol.questionPaperTitle || `Paper #${sol.questionPaperId}`}</div>
                            <div className="dli-meta">By {sol.authorName} · {solutionTypeBadge(sol.solutionType)}</div>
                          </div>
                          <div className="dli-actions">
                            <button className="approve-sm" onClick={() => approveSolution(sol.id)}>✓</button>
                            <button className="reject-sm" onClick={() => deleteSolution(sol.id)}>✕</button>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>

                <div className="dash-panel">
                  <div className="dash-panel-header"><h3>Content Overview</h3></div>
                  <div className="dash-list">
                    {[
                      { label: '📄 Approved Papers',    value: allPapers.length,    tab: 'manage-papers' },
                      { label: '📝 Approved Notes',     value: allNotes.length,     tab: 'manage-notes' },
                      { label: '💡 Approved Solutions', value: allSolutions.length, tab: 'manage-solutions' },
                      { label: '📚 Subjects',           value: subjects.length,     tab: 'subjects' },
                    ].map(row => (
                      <div key={row.tab} className="dash-list-item" style={{cursor:'pointer'}} onClick={() => setActiveTab(row.tab)}>
                        <div className="dli-info"><div className="dli-title">{row.label}</div></div>
                        <strong style={{color:'#e8e8f0'}}>{row.value} →</strong>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* ════ PENDING PAPERS ════ */}
          {activeTab === 'papers' && (
            <div className="tab-view">
              {loading ? <div className="loading-state"><div className="loader"></div><p>Loading...</p></div>
              : pendingPapers.length === 0 ? <div className="empty-state"><div className="empty-big-icon">✅</div><h3>No Pending Papers</h3><p>All caught up!</p></div>
              : (
                <div className="cards-grid">
                  {pendingPapers.map(paper => (
                    <div key={paper.id} className="review-card">
                      <div className="review-card-header">
                        <div className="review-type-badge paper-badge">PAPER</div>
                        {examTypeBadge(paper.examType)}
                      </div>
                      <h3 className="review-title">{paper.title}</h3>
                      <div className="review-meta-grid">
                        <div className="meta-item"><span className="meta-key">Subject</span><span className="meta-val">{paper.subjectName || '—'}</span></div>
                        <div className="meta-item"><span className="meta-key">Year</span><span className="meta-val">{paper.academicYear}</span></div>
                        <div className="meta-item"><span className="meta-key">Uploader</span><span className="meta-val">{paper.uploaderName || '—'}</span></div>
                        <div className="meta-item"><span className="meta-key">Submitted</span><span className="meta-val">{formatDate(paper.createdAt)}</span></div>
                      </div>
                      {paper.fileUrl && <ViewFileBtn url={paper.fileUrl} title={paper.title} />}
                      <div className="review-actions">
                        <button className="approve-btn" onClick={() => approvePaper(paper.id)}>✓ Approve</button>
                        <button className="reject-btn" onClick={() => deletePaper(paper.id)}>✕ Reject</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* ════ PENDING SOLUTIONS ════ */}
          {activeTab === 'solutions' && (
            <div className="tab-view">
              {loading ? <div className="loading-state"><div className="loader"></div><p>Loading...</p></div>
              : pendingSolutions.length === 0 ? <div className="empty-state"><div className="empty-big-icon">✅</div><h3>No Pending Solutions</h3><p>All caught up!</p></div>
              : (
                <div className="cards-grid">
                  {pendingSolutions.map(sol => (
                    <div key={sol.id} className="review-card">
                      <div className="review-card-header">
                        <div className="review-type-badge sol-badge-header">SOLUTION</div>
                        {solutionTypeBadge(sol.solutionType)}
                      </div>
                      <h3 className="review-title">For: {sol.questionPaperTitle || `Paper #${sol.questionPaperId}`}</h3>
                      <div className="review-meta-grid">
                        <div className="meta-item"><span className="meta-key">Author</span><span className="meta-val">{sol.authorName || '—'}</span></div>
                        <div className="meta-item"><span className="meta-key">Submitted</span><span className="meta-val">{formatDate(sol.createdAt)}</span></div>
                        <div className="meta-item"><span className="meta-key">Likes</span><span className="meta-val">👍 {sol.likeCount || 0}</span></div>
                        <div className="meta-item"><span className="meta-key">Type</span><span className="meta-val">{sol.solutionType}</span></div>
                      </div>
                      {sol.textContent && (
                        <div className="solution-preview">
                          <div className="preview-label">Preview</div>
                          <p>{sol.textContent.slice(0, 150)}{sol.textContent.length > 150 ? '…' : ''}</p>
                        </div>
                      )}
                      {sol.videoUrl && <a href={sol.videoUrl} target="_blank" rel="noopener noreferrer" className="view-file-btn">▶ View Video</a>}
                      {sol.imageUrl && <ViewFileBtn url={sol.imageUrl} title="Solution Image" />}
                      <div className="review-actions">
                        <button className="approve-btn" onClick={() => approveSolution(sol.id)}>✓ Approve</button>
                        <button className="reject-btn" onClick={() => deleteSolution(sol.id)}>✕ Reject</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* ════ PENDING NOTES ════ */}
          {activeTab === 'notes' && (
            <div className="tab-view">
              {loading ? <div className="loading-state"><div className="loader"></div><p>Loading...</p></div>
              : pendingNotes.length === 0 ? <div className="empty-state"><div className="empty-big-icon">✅</div><h3>No Pending Notes</h3><p>All caught up!</p></div>
              : (
                <div className="cards-grid">
                  {pendingNotes.map(note => (
                    <div key={note.id} className="review-card">
                      <div className="review-card-header">
                        <div className="review-type-badge note-badge">NOTE</div>
                        <span className="sol-badge sol-text">{note.noteType}</span>
                      </div>
                      <h3 className="review-title">{note.title}</h3>
                      <div className="review-meta-grid">
                        <div className="meta-item"><span className="meta-key">Subject</span><span className="meta-val">{note.subjectName || '—'}</span></div>
                        <div className="meta-item"><span className="meta-key">Uploader</span><span className="meta-val">{note.uploaderName || '—'}</span></div>
                        <div className="meta-item"><span className="meta-key">File Type</span><span className="meta-val">{note.fileType || '—'}</span></div>
                        <div className="meta-item"><span className="meta-key">Submitted</span><span className="meta-val">{formatDate(note.createdAt)}</span></div>
                      </div>
                      {note.description && (
                        <div className="solution-preview">
                          <div className="preview-label">Description</div>
                          <p>{note.description}</p>
                        </div>
                      )}
                      {note.fileUrl && <ViewFileBtn url={note.fileUrl} title={note.title} />}
                      <div className="review-actions">
                        <button className="approve-btn" onClick={() => approveNote(note.id)}>✓ Approve</button>
                        <button className="reject-btn" onClick={() => deleteNote(note.id)}>✕ Reject</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* ════ ALL PAPERS ════ */}
          {activeTab === 'manage-papers' && (
            <div className="tab-view">
              {loading ? <div className="loading-state"><div className="loader"></div><p>Loading...</p></div>
              : allPapers.length === 0 ? <div className="empty-state"><div className="empty-big-icon">📄</div><h3>No Approved Papers Yet</h3></div>
              : (
                <div className="subjects-table-wrap">
                  <table className="subjects-table">
                    <thead><tr><th>Title</th><th>Subject</th><th>Exam</th><th>Year</th><th>Uploader</th><th>Views</th><th>Actions</th></tr></thead>
                    <tbody>
                      {allPapers.map(paper => (
                        <tr key={paper.id}>
                          <td><div className="sub-name">{paper.title}</div></td>
                          <td>{paper.subjectName || '—'}</td>
                          <td>{examTypeBadge(paper.examType)}</td>
                          <td>{paper.academicYear}</td>
                          <td>{paper.uploaderName || '—'}</td>
                          <td>👁 {paper.viewCount || 0}</td>
                          <td>
                            <div className="table-actions">
                              {paper.fileUrl && <button className="edit-btn" onClick={() => openPreview(paper.fileUrl, paper.title)}>View</button>}
                              <button className="del-btn" onClick={() => deletePaper(paper.id)}>Delete</button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

          {/* ════ ALL SOLUTIONS ════ */}
          {activeTab === 'manage-solutions' && (
            <div className="tab-view">
              {loading ? <div className="loading-state"><div className="loader"></div><p>Loading...</p></div>
              : allSolutions.length === 0 ? <div className="empty-state"><div className="empty-big-icon">💡</div><h3>No Approved Solutions Yet</h3></div>
              : (
                <div className="subjects-table-wrap">
                  <table className="subjects-table">
                    <thead><tr><th>For Paper</th><th>Author</th><th>Type</th><th>Likes</th><th>Date</th><th>Actions</th></tr></thead>
                    <tbody>
                      {allSolutions.map(sol => (
                        <tr key={sol.id}>
                          <td><div className="sub-name">{sol.questionPaperTitle || `Paper #${sol.questionPaperId}`}</div></td>
                          <td>{sol.authorName || '—'}</td>
                          <td>{solutionTypeBadge(sol.solutionType)}</td>
                          <td>👍 {sol.likeCount || 0}</td>
                          <td>{formatDate(sol.createdAt)}</td>
                          <td>
                            <div className="table-actions">
                              {sol.imageUrl && <button className="edit-btn" onClick={() => openPreview(sol.imageUrl, 'Solution Image')}>View</button>}
                              <button className="del-btn" onClick={() => deleteSolution(sol.id)}>Delete</button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

          {/* ════ ALL NOTES ════ */}
          {activeTab === 'manage-notes' && (
            <div className="tab-view">
              {loading ? <div className="loading-state"><div className="loader"></div><p>Loading...</p></div>
              : allNotes.length === 0 ? <div className="empty-state"><div className="empty-big-icon">📝</div><h3>No Approved Notes Yet</h3></div>
              : (
                <div className="subjects-table-wrap">
                  <table className="subjects-table">
                    <thead><tr><th>Title</th><th>Subject</th><th>Type</th><th>Uploader</th><th>Downloads</th><th>Date</th><th>Actions</th></tr></thead>
                    <tbody>
                      {allNotes.map(note => (
                        <tr key={note.id}>
                          <td><div className="sub-name">{note.title}</div></td>
                          <td>{note.subjectName || '—'}</td>
                          <td><span className="sem-pill">{note.noteType}</span></td>
                          <td>{note.uploaderName || '—'}</td>
                          <td>📥 {note.downloadCount || 0}</td>
                          <td>{formatDate(note.createdAt)}</td>
                          <td>
                            <div className="table-actions">
                              {note.fileUrl && <button className="edit-btn" onClick={() => openPreview(note.fileUrl, note.title)}>View</button>}
                              <button className="del-btn" onClick={() => deleteNote(note.id)}>Delete</button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

          {/* ════ SUBJECTS ════ */}
          {activeTab === 'subjects' && (
            <div className="tab-view">
              <div className="subjects-toolbar">
                <span className="subject-count">{subjects.length} subjects total</span>
                <button className="create-subject-btn" onClick={() => openSubjectModal()}>+ Add Subject</button>
              </div>
              {loading ? <div className="loading-state"><div className="loader"></div><p>Loading...</p></div>
              : subjects.length === 0 ? (
                <div className="empty-state">
                  <div className="empty-big-icon">📚</div>
                  <h3>No Subjects Yet</h3>
                  <button className="create-subject-btn" onClick={() => openSubjectModal()}>+ Create First Subject</button>
                </div>
              ) : (
                <div className="subjects-table-wrap">
                  <table className="subjects-table">
                    <thead><tr><th>Subject Name</th><th>Course Code</th><th>Semester</th><th>Department</th><th>Papers</th><th>Created</th><th>Actions</th></tr></thead>
                    <tbody>
                      {subjects.map(sub => (
                        <tr key={sub.id}>
                          <td>
                            <div className="sub-name">{sub.name}</div>
                            {sub.description && <div className="sub-desc">{sub.description.slice(0, 60)}…</div>}
                          </td>
                          <td><code className="code-badge">{sub.courseCode}</code></td>
                          <td><span className="sem-pill">Sem {sub.semester}</span></td>
                          <td>{sub.department}</td>
                          <td>{sub.questionPaperCount ?? '—'}</td>
                          <td>{formatDate(sub.createdAt)}</td>
                          <td>
                            <div className="table-actions">
                              <button className="edit-btn" onClick={() => openSubjectModal(sub)}>Edit</button>
                              <button className="del-btn" onClick={() => deleteSubject(sub.id)}>Delete</button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

        </div>
      </main>

      {/* ════ FILE PREVIEW MODAL ════ */}
      {previewFile && (
        <div className="admin-modal-overlay" onClick={(e) => e.target === e.currentTarget && setPreviewFile(null)}>
          <div className="adm-modal adm-preview-modal">
            <div className="adm-modal-header">
              <h2>📄 {previewFile.title}</h2>
              <button className="adm-modal-close" onClick={() => setPreviewFile(null)}>✕</button>
            </div>
            <div className="adm-preview-body">
              {isImage(previewFile.url) ? (
                <img
                  src={previewFile.url}
                  alt={previewFile.title}
                  style={{ maxWidth: '100%', maxHeight: '75vh', objectFit: 'contain', borderRadius: '8px' }}
                />
              ) : (
                <>
                  <iframe
                    src={getViewerUrl(previewFile.url)}
                    title={previewFile.title}
                    width="100%"
                    height="600px"
                    style={{ border: 'none', borderRadius: '8px' }}
                  />
                  <p className="preview-note">
                    ⚠️ If the preview doesn't load, <a href={previewFile.url} target="_blank" rel="noopener noreferrer">open directly ↗</a>
                  </p>
                </>
              )}
            </div>
          </div>
        </div>
      )}

      {/* ════ SUBJECT MODAL ════ */}
      {showSubjectModal && (
        <div className="admin-modal-overlay" onClick={(e) => e.target === e.currentTarget && setShowSubjectModal(false)}>
          <div className="adm-modal">
            <div className="adm-modal-header">
              <h2>{editingSubject ? 'Edit Subject' : 'Add New Subject'}</h2>
              <button className="adm-modal-close" onClick={() => setShowSubjectModal(false)}>✕</button>
            </div>
            <div className="adm-modal-body">
              <div className="adm-form-row">
                <div className="adm-form-group">
                  <label>Subject Name <span className="adm-req">*</span></label>
                  <input type="text" placeholder="e.g. Data Structures and Algorithms" value={subjectForm.name} onChange={e => setSubjectForm(p => ({ ...p, name: e.target.value }))} />
                </div>
                <div className="adm-form-group">
                  <label>Course Code <span className="adm-req">*</span></label>
                  <input type="text" placeholder="e.g. CSE2001" value={subjectForm.courseCode} onChange={e => setSubjectForm(p => ({ ...p, courseCode: e.target.value }))} />
                </div>
              </div>
              <div className="adm-form-row">
                <div className="adm-form-group">
                  <label>Semester <span className="adm-req">*</span></label>
                  <select value={subjectForm.semester} onChange={e => setSubjectForm(p => ({ ...p, semester: e.target.value }))}>
                    <option value="">Select semester</option>
                    {[1,2,3,4,5,6,7,8].map(s => <option key={s} value={s}>Semester {s}</option>)}
                  </select>
                </div>
                <div className="adm-form-group">
                  <label>Department <span className="adm-req">*</span></label>
                  <input type="text" placeholder="e.g. CSE, ECE, MECH" value={subjectForm.department} onChange={e => setSubjectForm(p => ({ ...p, department: e.target.value }))} />
                </div>
              </div>
              <div className="adm-form-group full-width">
                <label>Description</label>
                <textarea placeholder="Optional description..." rows={3} value={subjectForm.description} onChange={e => setSubjectForm(p => ({ ...p, description: e.target.value }))} />
              </div>
            </div>
            <div className="adm-modal-footer">
              <button className="adm-cancel-btn" onClick={() => setShowSubjectModal(false)}>Cancel</button>
              <button className="adm-save-btn" onClick={saveSubject}>{editingSubject ? 'Update Subject' : 'Create Subject'}</button>
            </div>
          </div>
        </div>
      )}

      {/* ── Toast ── */}
      {toast && (
        <div className={`admin-toast toast-${toast.type}`}>
          <span className="toast-icon">{toast.type === 'success' ? '✓' : toast.type === 'warning' ? '⚠' : '✕'}</span>
          {toast.message}
        </div>
      )}
    </div>
  );
}

export default AdminPage;