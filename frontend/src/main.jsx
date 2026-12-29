import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  LayoutDashboard, BookOpen, Users, Layers, ChartNoAxesCombined, Settings,
  Bell, Search, Plus, ArrowUpRight, PlayCircle, Clock3, Star, MoreHorizontal,
  GraduationCap, ChevronRight, Menu, X, BookMarked, TrendingUp, Pencil,
  Trash2, UserPlus, RefreshCw, CheckCircle2, AlertCircle, ClipboardList,
  Filter, Mail, Award, CalendarDays
} from 'lucide-react';
import './style.css';

const API = import.meta.env.VITE_API_URL || '/api';
const COLORS = ['lavender', 'peach', 'mint', 'blue'];
const LEVELS = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED'];

async function request(path, options = {}) {
  const response = await fetch(`${API}${path}`, {
    ...options,
    headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(options.headers || {}) }
  });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try { const body = await response.json(); message = body.message || body.error || message; } catch { /* response has no JSON body */ }
    throw new Error(message);
  }
  if (response.status === 204) return null;
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

function App() {
  const [tab, setTab] = useState('Overview');

  const [appLanguage, setAppLanguage] = useState(
    () => localStorage.getItem('learnhub_language') || 'English'
  );
  const [courses, setCourses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [learners, setLearners] = useState([]);
  const [enrollments, setEnrollments] = useState([]);
  const [search, setSearch] = useState('');
  const [menu, setMenu] = useState(false);
  const [modal, setModal] = useState(null);
  const [editing, setEditing] = useState(null);
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [filterLevel, setFilterLevel] = useState('ALL');
  const [form, setForm] = useState({});

  const notify = (message, isError = false) => {
    setNotice(isError ? '' : message);
    setError(isError ? message : '');
    window.clearTimeout(notify.timer);
    notify.timer = window.setTimeout(() => { setNotice(''); setError(''); }, 4500);
  };

  
async function loadAll() {
  setLoading(true);

  try {
    const [c, cats, ls, es] = await Promise.all([
      request('/courses'),
      request('/categories'),
      request('/learners'),
      request('/enrollments')
    ]);

    setCourses(Array.isArray(c) ? c : []);
    setCategories(Array.isArray(cats) ? cats : []);
    setLearners(Array.isArray(ls) ? ls : []);
    setEnrollments(Array.isArray(es) ? es : []);

    setError('');

  } catch (e) {
    setError(
      `${e.message}. تأكدي أن Spring Boot و PostgreSQL خدامين.`
    );
  } finally {
    setLoading(false);
  }
}


  useEffect(() => { loadAll(); }, []);

  const nav = [
    ['Overview', LayoutDashboard], ['My Courses', BookOpen], ['Categories', Layers],
    ['Learners', Users], ['Enrollments', ClipboardList], ['Analytics', ChartNoAxesCombined]
  ];
  const filteredCourses = useMemo(() => courses.filter(c =>
    (c.title || '').toLowerCase().includes(search.toLowerCase()) &&
    (filterLevel === 'ALL' || c.level === filterLevel)
  ), [courses, search, filterLevel]);
  const filteredCategories = useMemo(() => categories.filter(c =>
    `${c.name} ${c.description || ''}`.toLowerCase().includes(search.toLowerCase())
  ), [categories, search]);
  const filteredLearners = useMemo(() => learners.filter(l =>
    `${l.fullName} ${l.email}`.toLowerCase().includes(search.toLowerCase())
  ), [learners, search]);
  const totalCompleted = enrollments.filter(e => e.status === 'COMPLETED' || e.progress === 100).length;
  const averageProgress = enrollments.length ? Math.round(enrollments.reduce((sum, e) => sum + (e.progress || 0), 0) / enrollments.length) : 0;

  function openModal(type, item = null) {
    setEditing(item);
    if (type === 'course') setForm(item ? {
      title: item.title || '', description: item.description || '', level: item.level || 'BEGINNER',
      durationHours: item.durationHours || 1, categoryId: item.category?.id || ''
    } : { title: '', description: '', level: 'BEGINNER', durationHours: 1, categoryId: categories[0]?.id || '' });
    if (type === 'category') setForm(item ? { name: item.name || '', description: item.description || '' } : { name: '', description: '' });
    if (type === 'learner') setForm(item ? { fullName: item.fullName || '', email: item.email || '' } : { fullName: '', email: '' });
    if (type === 'enrollment') setForm({ learnerId: learners[0]?.id || '', courseId: courses[0]?.id || '' });
    setModal(type);
  }

  function changeField(key, value) { setForm(prev => ({ ...prev, [key]: value })); }


  async function submitForm(event) {
    event.preventDefault();

    try {
      if (modal === 'course') {
        if (!form.categoryId) {
          throw new Error('Please choose a category.');
        }

        const payload = {
          title: form.title.trim(),
          description: form.description.trim(),
          level: form.level,
          category: {
            id: Number(form.categoryId)
          }
        };

        const url = editing
          ? `/courses/${editing.id}`
          : '/courses';

        await request(url, {
          method: editing ? 'PUT' : 'POST',
          body: JSON.stringify(payload)
        });

      } else if (modal === 'category') {

        const url = editing
          ? `/categories/${editing.id}`
          : '/categories';

        await request(url, {
          method: editing ? 'PUT' : 'POST',
          body: JSON.stringify({
            name: form.name.trim(),
            description: form.description.trim()
          })
        });

      } else if (modal === 'learner') {

        const url = editing
          ? `/learners/${editing.id}`
          : '/learners';

        await request(url, {
          method: editing ? 'PUT' : 'POST',
          body: JSON.stringify({
            fullName: form.fullName.trim(),
            email: form.email.trim(), points: editing?.points ?? 0
          })
        });

      } else if (modal === 'enrollment') {

        await request(
          `/enrollments?learnerId=${form.learnerId}&courseId=${form.courseId}`,
          { method: 'POST' }
        );
      }

      setModal(null);
      setEditing(null);

      notify(
        editing ? 'Changes saved successfully.' : 'Created successfully.'
      );

      await loadAll();

    } catch (e) {
      notify(e.message, true);
    }
  }


  async function removeItem(type, item) {
    const label = type === 'course' ? item.title : type === 'category' ? item.name : item.fullName;
    if (!window.confirm(`Delete "${label}"?`)) return;
    try {
      await request(`/${type === 'learner' ? 'learners' : type === 'category' ? 'categories' : 'courses'}/${item.id}`, { method: 'DELETE' });
      notify('Item deleted.'); await loadAll();
    } catch (e) { notify(e.message, true); }
  }

  async function updateProgress(enrollment, value) {
    try { await request(`/enrollments/${enrollment.id}/progress?value=${value}`, { method: 'PATCH' }); notify('Progress updated.'); await loadAll(); }
    catch (e) { notify(e.message, true); }
  }

  async function cancelEnrollment(enrollment) {
    if (!window.confirm('Cancel this enrollment?')) return;
    try { await request(`/enrollments/${enrollment.id}`, { method: 'DELETE' }); notify('Enrollment cancelled.'); await loadAll(); }
    catch (e) { notify(e.message, true); }
  }

  const pageTitle = tab === 'Overview' ? 'Welcome back, Hajar' : tab;
  const showSearch = ['My Courses', 'Categories', 'Learners', 'Enrollments'].includes(tab);

return <div className={`app-shell ${localStorage.getItem('learnhub_theme') === 'Dark' ? 'dark-theme' : ''}`}
    dir={appLanguage === 'Arabic' ? 'rtl' : 'ltr'}
    lang={appLanguage === 'Arabic' ? 'ar' : appLanguage === 'French' ? 'fr' : 'en'}>
    <aside className={`sidebar ${menu ? 'open' : ''}`}>
      <div className="brand"><div className="brand-mark"><GraduationCap size={22}/></div><span>learn<span className="brand-accent">hub</span></span><button className="mobile-close" onClick={() => setMenu(false)}><X/></button></div>
      <div className="workspace-label">WORKSPACE</div>
      <nav>{nav.map(([name, Icon]) => <button key={name} className={`nav-item ${tab === name ? 'active' : ''}`} onClick={() => { setTab(name); setSearch(''); setMenu(false); }}><Icon size={18}/><span>{name}</span>{name === 'Overview' && <span className="nav-dot"/>}</button>)}</nav>
      <div className="sidebar-bottom">
        <div className="upgrade-card"><div className="upgrade-icon"><Star size={17}/></div><b>Keep growing</b><p>Small steps every day lead to big results.</p><button onClick={() => setTab('My Courses')}>Explore courses <ArrowUpRight size={14}/></button></div>
        <button className="nav-item" onClick={() => {
  setTab('Settings');
  setSearch('');
  setMenu(false);
}}><Settings size={18}/><span>Settings</span></button>
        <div className="profile"><div className="avatar">HO</div><div><b>Hajar Outichout</b><small>Student account</small></div><MoreHorizontal size={18}/></div>
      </div>
    </aside>

    <main className="main">
      <header className="topbar"><button className="mobile-menu" onClick={() => setMenu(true)}><Menu/></button><div className="crumb">Workspace <ChevronRight size={14}/> <b>{tab}</b></div>
        <div className="top-actions">{showSearch && <div className="searchbox"><Search size={17}/><input value={search} onChange={e => setSearch(e.target.value)} placeholder={`Search ${tab.toLowerCase()}...`}/></div>}<button className="icon-btn" onClick={loadAll} title="Refresh data"><RefreshCw size={17}/></button><button className="icon-btn" onClick={() => notify('You are all caught up!')}><Bell size={18}/></button><div className="avatar top-avatar">HO</div></div>
      </header>

      <div className="content">
        <section className="welcome-row"><div><div className="eyebrow">LEARNHUB WORKSPACE</div><h1>{pageTitle}<span className="wave">✦</span></h1><p className="subheading">{tab === 'Overview' ? 'Your learning journey continues. Keep that momentum going.' : pageDescription(tab)}</p></div>
          {!['Analytics', 'Settings'].includes(tab) && <button className="primary-btn" onClick={() => openModal(tab === 'My Courses' || tab === 'Overview' ? 'course' : tab === 'Categories' ? 'category' : tab === 'Learners' ? 'learner' : 'enrollment')}><Plus size={17}/>{tab === 'Categories' ? 'Add category' : tab === 'Learners' ? 'Add learner' : tab === 'Enrollments' ? 'Enroll learner' : 'Add new course'}</button>}
        </section>

        {error && <div className="notice notice-error"><AlertCircle size={17}/><span>{error}</span><button onClick={() => setError('')}><X size={15}/></button></div>}
        {loading && <div className="loading-line"><span/> Loading your LearnHub data...</div>}

        {tab === 'Overview' && <Overview courses={courses} learners={learners} enrollments={enrollments} averageProgress={averageProgress} completed={totalCompleted} setTab={setTab} openModal={openModal}/>}
        {tab === 'My Courses' && <CoursesPage courses={filteredCourses} onEdit={c => openModal('course', c)} onDelete={c => removeItem('course', c)} onAdd={() => openModal('course')}/>}
        {tab === 'Categories' && <CategoriesPage categories={filteredCategories} courses={courses} onEdit={c => openModal('category', c)} onDelete={c => removeItem('category', c)} onAdd={() => openModal('category')}/>}
        {tab === 'Learners' && <LearnersPage learners={filteredLearners} enrollments={enrollments} onEdit={l => openModal('learner', l)} onDelete={l => removeItem('learner', l)} onAdd={() => openModal('learner')}/>}
        {tab === 'Enrollments' && <EnrollmentsPage enrollments={enrollments} learners={learners} courses={courses} onProgress={updateProgress} onDelete={cancelEnrollment} onAdd={() => openModal('enrollment')}/>}
        {tab === 'Analytics' && <AnalyticsPage courses={courses} learners={learners} enrollments={enrollments} averageProgress={averageProgress} completed={totalCompleted}/>}
        {tab === 'Settings' && (<SettingsPage language={appLanguage} setLanguage={setAppLanguage}/>
)}
        <footer>© 2026 LearnHub <span>Made for curious minds <span className="heart">♥</span></span></footer>
      </div>
    </main>

    {modal && <Modal type={modal} editing={editing} form={form} changeField={changeField} onSubmit={submitForm} onClose={() => { setModal(null); setEditing(null); }} categories={categories} learners={learners} courses={courses}/>}
    {notice && <div className="toast"><CheckCircle2 size={16}/>{notice}</div>}
  </div>;
}

function pageDescription(tab) {
  return ({ 'My Courses': 'Create, organize and manage your learning paths.', Categories: 'Organize courses into clear learning categories.', Learners: 'Manage learner profiles and their learning community.', Enrollments: 'Track course registrations and learning progress.', Analytics: 'A live snapshot of learning activity across LearnHub.' })[tab] || '';
}

function Overview({ courses, learners, enrollments, averageProgress, completed, setTab, openModal }) {
  const recent = enrollments.slice(0, 4);
  return <>
    <section className="hero"><div className="hero-copy"><span className="hero-pill"><span/> YOUR LEARNING SPACE</span><h2>Learn something<br/><em>extraordinary.</em></h2><p>Build skills, unlock your potential, and turn curiosity into progress.</p><button onClick={() => setTab('My Courses')}>Explore learning <ArrowUpRight size={16}/></button></div><div className="hero-art"><div className="orbit orbit-one"/><div className="orbit orbit-two"/><div className="hero-planet">✦</div><div className="float-card float-top"><BookOpen size={16}/><span><b>{courses.length} courses</b><small>In your library</small></span></div><div className="float-card float-bottom"><TrendingUp size={17}/><span><b>{averageProgress}% progress</b><small>Average completion</small></span></div><div className="sparkle s1">✧</div><div className="sparkle s2">✦</div></div></section>
    <section className="stats-grid"><Stat icon={BookMarked} label="Total courses" value={courses.length} change="In your library"/><Stat icon={Users} label="Learners" value={learners.length} change="Registered learners"/><Stat icon={TrendingUp} label="Average progress" value={`${averageProgress}%`} change="Across enrollments"/><Stat icon={Award} label="Completed" value={completed} change="Finished enrollments"/></section>
    <section className="section-head"><div><div className="eyebrow">YOUR PERSONAL LIBRARY</div><h2>Explore courses</h2><p>Learning paths available in LearnHub.</p></div><button className="text-btn" onClick={() => setTab('My Courses')}>View all courses <ArrowUpRight size={15}/></button></section>
    <section className="course-grid">{courses.slice(0, 4).map((c, i) => <CourseCard key={c.id} course={c} index={i}/>) }{courses.length === 0 && <Empty message="No courses yet. Add your first course to get started."/>}</section>
    <section className="bottom-grid"><div className="activity-card"><div className="section-head compact"><div><div className="eyebrow">LEARNING OVERVIEW</div><h2>Enrollment snapshot</h2></div><span className="week-tag">Live data</span></div><div className="snapshot-list"><div><span>Active enrollments</span><b>{enrollments.filter(e => e.status === 'ACTIVE').length}</b></div><div><span>Completed enrollments</span><b>{completed}</b></div><div><span>Available categories</span><b>{new Set(courses.map(c => c.category?.id).filter(Boolean)).size}</b></div></div></div><div className="goal-card"><div className="goal-top"><div><div className="eyebrow">LEARNHUB COMMUNITY</div><h2>Growing together</h2></div><div className="goal-icon"><GraduationCap/></div></div><div className="goal-number">{learners.length}<span> registered learners</span></div><div className="goal-progress"><span style={{ width: `${Math.min(100, learners.length * 10)}%` }}/></div><p>Every learner is another story of curiosity, effort and progress.</p><button className="text-btn" onClick={() => setTab('Learners')}>Meet the learners <ArrowUpRight size={15}/></button></div></section>
  </>;
}

function CoursesPage({ courses, onEdit, onDelete }) {
  const [level, setLevel] = useState('ALL');
  const list = level === 'ALL' ? courses : courses.filter(c => c.level === level);
  return <><div className="page-toolbar"><span className="result-count">{list.length} course{list.length === 1 ? '' : 's'}</span><div className="filter-control"><Filter size={15}/><select value={level} onChange={e => setLevel(e.target.value)}><option value="ALL">All levels</option>{LEVELS.map(l => <option key={l}>{l}</option>)}</select></div></div><section className="course-grid">{list.map((c, i) => <div className="course-wrap" key={c.id}><CourseCard course={c} index={i}/><div className="card-actions"><button onClick={() => onEdit(c)}><Pencil size={14}/> Edit</button><button className="danger-action" onClick={() => onDelete(c)}><Trash2 size={14}/> Delete</button></div></div>)}{list.length === 0 && <Empty message="No courses found. Add a course or change your search."/>}</section></>;
}

function CourseCard({ course, index = 0 }) {
  return <article className="course-card"><div className={`course-visual ${COLORS[index % COLORS.length]}`}><div className="course-symbol">{['✦', '⌘', '◈', '↗'][index % 4]}</div><span className="course-level">{course.level || 'BEGINNER'}</span></div><div className="course-info"><div className="course-category">{course.category?.name || 'Learning'}</div><h3>{course.title}</h3><div className="course-meta"><span><PlayCircle size={14}/> Course</span><span><Clock3 size={14}/> {course.durationHours || 1}h</span></div><div className="progress-caption course-description"><span>{course.description || 'Build knowledge and develop new skills.'}</span></div></div></article>;
}

function CategoriesPage({ categories, courses, onEdit, onDelete }) {
  return <section className="entity-grid">{categories.map((cat, i) => <article className="entity-card" key={cat.id}><div className={`entity-icon ${COLORS[i % COLORS.length]}`}><Layers size={21}/></div><div className="entity-main"><h3>{cat.name}</h3><p>{cat.description || 'No description added yet.'}</p><span>{courses.filter(c => c.category?.id === cat.id).length} courses</span></div><div className="entity-actions"><button title="Edit" onClick={() => onEdit(cat)}><Pencil size={15}/></button><button title="Delete" className="danger-action" onClick={() => onDelete(cat)}><Trash2 size={15}/></button></div></article>)}{categories.length === 0 && <Empty message="No categories yet. Create a category to organize your courses."/>}</section>;
}

function LearnersPage({ learners, enrollments, onEdit, onDelete }) {
  return <div className="table-card"><table><thead><tr><th>Learner</th><th>Email</th><th>Enrollments</th><th>Actions</th></tr></thead><tbody>{learners.map(l => <tr key={l.id}><td><div className="person-cell"><div className="avatar">{(l.fullName || 'L').split(' ').map(x => x[0]).slice(0, 2).join('').toUpperCase()}</div><b>{l.fullName}</b></div></td><td><span className="muted-cell"><Mail size={14}/>{l.email}</span></td><td><span className="count-pill">{enrollments.filter(e => e.learner?.id === l.id).length}</span></td><td><div className="table-actions"><button onClick={() => onEdit(l)} title="Edit"><Pencil size={15}/></button><button className="danger-action" onClick={() => onDelete(l)} title="Delete"><Trash2 size={15}/></button></div></td></tr>)}{learners.length === 0 && <tr><td colSpan="4"><Empty message="No learners registered yet."/></td></tr>}</tbody></table></div>;
}

function EnrollmentsPage({ enrollments, learners, courses, onProgress, onDelete }) {
  return <div className="table-card"><table><thead><tr><th>Learner</th><th>Course</th><th>Progress</th><th>Status</th><th>Enrolled</th><th>Actions</th></tr></thead><tbody>{enrollments.map(e => <tr key={e.id}><td><b>{e.learner?.fullName || 'Learner'}</b></td><td>{e.course?.title || 'Course'}</td><td><div className="progress-cell"><div className="progress-line"><span style={{ width: `${e.progress || 0}%` }}/></div><select aria-label="Update progress" value={e.progress || 0} onChange={event => onProgress(e, Number(event.target.value))}><option value="0">0%</option><option value="25">25%</option><option value="50">50%</option><option value="75">75%</option><option value="100">100%</option></select></div></td><td><span className={`status-pill ${(e.status || 'ACTIVE').toLowerCase()}`}>{e.status || 'ACTIVE'}</span></td><td><span className="muted-cell"><CalendarDays size={14}/>{e.enrolledAt || 'N/A'}</span></td><td><div className="table-actions"><button className="danger-action" onClick={() => onDelete(e)} title="Cancel enrollment"><Trash2 size={15}/></button></div></td></tr>)}{enrollments.length === 0 && <tr><td colSpan="6"><Empty message="No enrollments yet. Enroll a learner in a course to start tracking progress."/></td></tr>}</tbody></table></div>;
}

function AnalyticsPage({ courses, learners, enrollments, averageProgress, completed }) {
  const active = enrollments.filter(e => e.status === 'ACTIVE').length;
  const levels = LEVELS.map(level => ({ level, count: courses.filter(c => c.level === level).length }));
  return <><section className="stats-grid analytics-stats"><Stat icon={BookOpen} label="Courses" value={courses.length} change="Available learning paths"/><Stat icon={Users} label="Learners" value={learners.length} change="Registered accounts"/><Stat icon={ClipboardList} label="Enrollments" value={enrollments.length} change="Total registrations"/><Stat icon={CheckCircle2} label="Completion rate" value={`${enrollments.length ? Math.round(completed / enrollments.length * 100) : 0}%`} change="Completed registrations"/></section><section className="analytics-grid"><div className="activity-card"><div className="eyebrow">COURSE LEVELS</div><h2>Courses by difficulty</h2>{levels.map((item, i) => <div className="metric-row" key={item.level}><div><span>{item.level}</span><b>{item.count}</b></div><div className="metric-track"><span style={{ width: `${courses.length ? item.count / courses.length * 100 : 0}%` }} className={COLORS[i]}/></div></div>)}</div><div className="goal-card analytics-summary"><div className="eyebrow">LEARNING PROGRESS</div><h2>Average progress</h2><div className="analytics-big">{averageProgress}<small>%</small></div><div className="goal-progress"><span style={{ width: `${averageProgress}%` }}/></div><p>{active} active enrollments and {completed} completed enrollments across {learners.length} learners.</p></div></section></>;
}

function Stat({ icon: Icon, label, value, change }) { return <div className="stat-card"><div className="stat-top"><span>{label}</span><div className="stat-icon"><Icon size={17}/></div></div><div className="stat-value">{value}</div><div className="stat-change">↗ &nbsp;{change}</div></div>; }
function Empty({ message }) { return <div className="empty"><GraduationCap size={25}/><span>{message}</span></div>; }

function Modal({ type, editing, form, changeField, onSubmit, onClose, categories, learners, courses }) {
  const title = `${editing ? 'Edit' : 'Add'} ${type === 'course' ? 'course' : type === 'category' ? 'category' : type === 'learner' ? 'learner' : 'enrollment'}`;
  return <div className="modal-backdrop" onMouseDown={onClose}><form className="modal" onSubmit={onSubmit} onMouseDown={e => e.stopPropagation()}><button type="button" className="modal-close" onClick={onClose}><X size={17}/></button><div className="eyebrow">LEARNHUB MANAGEMENT</div><h2>{title}</h2><p>Enter the information below to {editing ? 'save your changes' : 'add it to LearnHub'}.</p>
    {type === 'course' && <><Field label="Course title"><input required maxLength="150" value={form.title || ''} onChange={e => changeField('title', e.target.value)} placeholder="e.g. React for beginners"/></Field><Field label="Description"><textarea value={form.description || ''} maxLength="2000" onChange={e => changeField('description', e.target.value)} placeholder="What will learners discover?"/></Field><div className="form-two"><Field label="Level"><select value={form.level || 'BEGINNER'} onChange={e => changeField('level', e.target.value)}>{LEVELS.map(l => <option key={l}>{l}</option>)}</select></Field><Field label="Duration (hours)"><input required type="number" min="1" value={form.durationHours || 1} onChange={e => changeField('durationHours', e.target.value)}/></Field></div><Field label="Category"><select required value={form.categoryId || ''} onChange={e => changeField('categoryId', e.target.value)}><option value="">Choose a category</option>{categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}</select></Field></>}
    {type === 'category' && <><Field label="Category name"><input required maxLength="100" value={form.name || ''} onChange={e => changeField('name', e.target.value)} placeholder="e.g. Development"/></Field><Field label="Description"><textarea value={form.description || ''} onChange={e => changeField('description', e.target.value)} placeholder="A short description"/></Field></>}
    {type === 'learner' && <><Field label="Full name"><input required maxLength="100" value={form.fullName || ''} onChange={e => changeField('fullName', e.target.value)} placeholder="Learner full name"/></Field><Field label="Email address"><input required type="email" value={form.email || ''} onChange={e => changeField('email', e.target.value)} placeholder="name@example.com"/></Field></>}
    {type === 'enrollment' && <><Field label="Learner"><select required value={form.learnerId || ''} onChange={e => changeField('learnerId', e.target.value)}><option value="">Choose a learner</option>{learners.map(l => <option key={l.id} value={l.id}>{l.fullName} · {l.email}</option>)}</select></Field><Field label="Course"><select required value={form.courseId || ''} onChange={e => changeField('courseId', e.target.value)}><option value="">Choose a course</option>{courses.map(c => <option key={c.id} value={c.id}>{c.title}</option>)}</select></Field></>}
    <button className="primary-btn full" type="submit"><Plus size={16}/>{editing ? 'Save changes' : 'Create'}</button>
  </form></div>;
}
function Field({ label, children }) { return <label className="form-field">{label}{children}</label>; }


function SettingsPage({ language, setLanguage }) {
  const [name, setName] = useState(() => localStorage.getItem('learnhub_name') || 'Hajar Outichout');
  const [email, setEmail] = useState(() => localStorage.getItem('learnhub_email') || 'student@example.org');
  const [theme, setTheme] = useState(() => localStorage.getItem('learnhub_theme') || 'Light');
  const [emailNotifications, setEmailNotifications] = useState(() => localStorage.getItem('learnhub_email_notifications') !== 'false');
  const [courseNotifications, setCourseNotifications] = useState(() => localStorage.getItem('learnhub_course_notifications') !== 'false');
  const [saved, setSaved] = useState(false);
  useEffect(() => {
  const app = document.querySelector('.app-shell');

  if (app) {
    app.classList.toggle('dark-theme', theme === 'Dark');
  }
}, [theme]);

  function saveSettings(e) {
    e.preventDefault();

    localStorage.setItem('learnhub_name', name);
    localStorage.setItem('learnhub_email', email);
    localStorage.setItem('learnhub_language', language);
    localStorage.setItem('learnhub_theme', theme);
    localStorage.setItem('learnhub_email_notifications', String(emailNotifications));
    localStorage.setItem('learnhub_course_notifications', String(courseNotifications));

    setSaved(true);
    setTimeout(() => setSaved(false), 3000);
  }

  return (
    <div className="settings-page">
      <div className="settings-intro">
        <h2>Manage your workspace</h2>
        <p>Personalize your LearnHub experience and account.</p>
      </div>

      <form onSubmit={saveSettings}>
        <section className="settings-card">
          <div className="settings-heading">
            <div className="settings-icon"><Users size={21}/></div>
            <div>
              <h3>Profile information</h3>
              <p>Update your personal account details.</p>
            </div>
          </div>

          <label>Full name</label>
          <input value={name} onChange={e => setName(e.target.value)} />

          <label>Email address</label>
          <input type="email" value={email}
            onChange={e => setEmail(e.target.value)} />
        </section>

        <section className="settings-card">
          <div className="settings-heading">
            <div className="settings-icon"><Settings size={21}/></div>
            <div>
              <h3>Preferences</h3>
              <p>Choose your preferred language and appearance.</p>
            </div>
          </div>

          <label>Language</label>
          <select value={language} onChange={e => setLanguage(e.target.value)}>
            <option>English</option>
            <option>French</option>
            <option>Arabic</option>
          </select>

          <label>Appearance</label>
          <select value={theme} onChange={e => setTheme(e.target.value)}>
            <option>Light</option>
            <option>Dark</option>
          </select>
        </section>

        <section className="settings-card">
          <div className="settings-heading">
            <div className="settings-icon"><Bell size={21}/></div>
            <div>
              <h3>Notifications</h3>
              <p>Control the notifications you receive.</p>
            </div>
          </div>

          <div className="setting-option">
            <div>
              <b>Email notifications</b>
              <p>Receive important updates by email.</p>
            </div>
            <input type="checkbox" checked={emailNotifications}
              onChange={e => setEmailNotifications(e.target.checked)} />
          </div>

          <div className="setting-option">
            <div>
              <b>Course updates</b>
              <p>Get notified about learning progress.</p>
            </div>
            <input type="checkbox" checked={courseNotifications}
              onChange={e => setCourseNotifications(e.target.checked)} />
          </div>
        </section>

        <div className="settings-actions">
          <button className="primary-btn" type="submit">
            Save changes
          </button>
          {saved && <span className="settings-saved">✓ Settings saved successfully!</span>}
        </div>
      </form>
    </div>
  );
}


createRoot(document.getElementById('root')).render(<App/>);

