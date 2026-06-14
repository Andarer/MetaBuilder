import React, { useState, useEffect } from 'react';
import './Dashboard.css';

// Initial Mock Projects covering states: "Генерация" (Generation), "Компиляция" (Compilation), "Готово" (Ready)
const INITIAL_PROJECTS = [
  {
    id: 1,
    title: 'FocusFlow Meditation App',
    description: 'Offline-first audio synthesizer guiding deep diaphragmatic loops with Material 3 assets.',
    category: 'Android',
    status: 'Готово', // Ready
    progress: 100,
    repositoryUrl: 'https://github.com/andarer/focusflow',
    createdAt: '2026-06-11 04:30',
    logs: ['Gradle Build successfully executed.', 'Created Release APK FocusFlow-v1.0.0-release.apk (14.2 MB).']
  },
  {
    id: 2,
    title: 'MetaBuilder Core Client',
    description: 'Android Gradle localized compiler and actions scheduler pipeline connecting securely to GitHub API.',
    category: 'Backend',
    status: 'Компиляция', // Compilation
    progress: 45,
    repositoryUrl: 'https://github.com/andarer/metabuilder-core',
    createdAt: '2026-06-11 05:15',
    logs: [
      'Init compilation pipeline task :compiler:assembleRelease...',
      'Downloading dependencies from MavenCentral...',
      'Analyzing abstract syntax tree (AST)...',
      'Running Kotlin Symbol Processor (KSP2)...'
    ]
  },
  {
    id: 3,
    title: 'Portfolio Showcase Website',
    description: 'Glow-accented React website highlighting software factory specifications with glassmorphism layout.',
    category: 'Website',
    status: 'Генерация', // Generation
    progress: 10,
    repositoryUrl: '',
    createdAt: '2026-06-11 06:12',
    logs: ['Initialized prompt specification...', 'Awaiting architectural structure details...']
  }
];

export default function Dashboard() {
  const [projects, setProjects] = useState(INITIAL_PROJECTS);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [isDarkMode, setIsDarkMode] = useState(true);
  
  // Create New Project State
  const [showModal, setShowModal] = useState(false);
  const [newTitle, setNewTitle] = useState('');
  const [newDesc, setNewDesc] = useState('');
  const [newCategory, setNewCategory] = useState('Android');
  const [newStatus, setNewStatus] = useState('Генерация');

  // Live Compilation Log simulation
  const [activeLogProject, setActiveLogProject] = useState(null);

  // Simulate progress of any "Компиляция" project
  useEffect(() => {
    const interval = setInterval(() => {
      setProjects((prevProjects) =>
        prevProjects.map((p) => {
          if (p.status === 'Компиляция') {
            const nextProgress = p.progress + Math.floor(Math.random() * 15) + 5;
            if (nextProgress >= 100) {
              return {
                ...p,
                progress: 100,
                status: 'Готово',
                logs: [...p.logs, 'Compilation completed successfully!', 'Built bundle target ready.']
              };
            }
            // Add a mock compiler log periodically during compilation
            let newLog = '';
            if (nextProgress > 20 && nextProgress < 40 && p.logs.length === 4) {
              newLog = `Resolved dependencies at ${nextProgress}%...`;
            } else if (nextProgress >= 50 && nextProgress < 75 && p.logs.length <= 5) {
              newLog = `Pre-processing obfuscation mapping at ${nextProgress}%...`;
            } else if (nextProgress >= 80 && p.logs.length <= 6) {
              newLog = `Packaging resources into compiled release target...`;
            }
            return {
              ...p,
              progress: nextProgress,
              logs: newLog ? [...p.logs, newLog] : p.logs
            };
          }
          return p;
        })
      );
    }, 3000);

    return () => clearInterval(interval);
  }, []);

  // Handler to trigger Compilation on a project in 'Генерация' status
  const startCompilation = (id) => {
    setProjects((prev) =>
      prev.map((p) => {
        if (p.id === id && p.status === 'Генерация') {
          return {
            ...p,
            status: 'Компиляция',
            progress: 15,
            logs: [...p.logs, 'Triggered compiler task manually...', 'Resolving Gradle plugin cache...']
          };
        }
        return p;
      })
    );
  };

  // Handler to create new project
  const handleCreateProject = (e) => {
    e.preventDefault();
    if (!newTitle.trim()) return;

    const newProj = {
      id: Date.now(),
      title: newTitle,
      description: newDesc,
      category: newCategory,
      status: newStatus,
      progress: newStatus === 'Готово' ? 100 : newStatus === 'Компиляция' ? 25 : 0,
      repositoryUrl: '',
      createdAt: new Date().toISOString().split('T')[0] + ' ' + new Date().toTimeString().split(' ')[0].slice(0, 5),
      logs: [`Project registered with status: ${newStatus}`]
    };

    setProjects([newProj, ...projects]);
    setNewTitle('');
    setNewDesc('');
    setShowModal(false);
  };

  // Calculate stats overhead dynamically
  const stats = {
    total: projects.length,
    generation: projects.filter((p) => p.status === 'Генерация').length,
    compilation: projects.filter((p) => p.status === 'Компиляция').length,
    ready: projects.filter((p) => p.status === 'Готово').length
  };

  // Filter projects by Search Query & Category select
  const filteredProjects = projects.filter((p) => {
    const matchesSearch = p.title.toLowerCase().includes(searchQuery.toLowerCase()) || 
                          p.description.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesCategory = selectedCategory === 'All' || p.category === selectedCategory;
    return matchesSearch && matchesCategory;
  });

  return (
    <div className={`meta-dashboard ${isDarkMode ? 'dark-theme' : 'light-theme'}`}>
      
      {/* HEADER BAR */}
      <header className="dashboard-header">
        <div className="brand">
          <div className="logo-spark">⚙️</div>
          <div>
            <h1>MetaBuilder Web</h1>
            <p className="subtitle">Software Factory Dashboard &amp; Controller</p>
          </div>
        </div>
        
        <div className="header-actions">
          <button 
            className="theme-toggle-btn" 
            onClick={() => setIsDarkMode(!isDarkMode)}
            title="Toggle theme mode"
          >
            {isDarkMode ? '☀️ Light' : '🌙 Dark'}
          </button>
          <button className="add-btn" onClick={() => setShowModal(true)}>
            + Create Project
          </button>
        </div>
      </header>

      {/* STATS COUNT OVERHEAD */}
      <section className="stats-grid">
        <div className="stat-card total">
          <div className="icon">📁</div>
          <div className="details">
            <h3>{stats.total}</h3>
            <span>Total Projects</span>
          </div>
        </div>
        <div className="stat-card active-gen">
          <div className="icon pulsating">🔮</div>
          <div className="details">
            <h3>{stats.generation}</h3>
            <span>Генерация (Generating)</span>
          </div>
        </div>
        <div className="stat-card active-comp">
          <div className="icon spinning">⚙️</div>
          <div className="details">
            <h3>{stats.compilation}</h3>
            <span>Компиляция (Compiling)</span>
          </div>
        </div>
        <div className="stat-card active-ready">
          <div className="icon">✅</div>
          <div className="details">
            <h3>{stats.ready}</h3>
            <span>Готово (Ready Targets)</span>
          </div>
        </div>
      </section>

      {/* FILTER & SEARCH */}
      <section className="control-bar">
        <div className="search-box">
          <span className="search-icon">🔍</span>
          <input 
            type="text" 
            placeholder="Search active factory pipelines..." 
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>

        <div className="category-chips">
          {['All', 'Android', 'Website', 'Backend', 'Telegram Bot'].map((cat) => (
            <button
              key={cat}
              className={`chip ${selectedCategory === cat ? 'active' : ''}`}
              onClick={() => setSelectedCategory(cat)}
            >
              {cat}
            </button>
          ))}
        </div>
      </section>

      {/* CORE PIPELINE LIST */}
      <main className="pipeline-container">
        <h2>Active Software Factory Projects</h2>
        
        {filteredProjects.length === 0 ? (
          <div className="empty-state">
            <p>No active pipelines matching criteria. Create a new software build!</p>
          </div>
        ) : (
          <div className="project-grid">
            {filteredProjects.map((proj) => {
              const hasTerminalActive = activeLogProject === proj.id;
              
              return (
                <div key={proj.id} className={`project-card border-${proj.status}`}>
                  <div className="card-top">
                    <span className={`category-tag tag-${proj.category.toLowerCase().replace(' ', '-')}`}>
                      {proj.category}
                    </span>
                    <span className="timestamp">{proj.createdAt}</span>
                  </div>

                  <h3 className="project-title">{proj.title}</h3>
                  <p className="project-desc">{proj.description}</p>

                  {/* Dynamic Progress Engine */}
                  <div className="progress-engine">
                    <div className="progress-labels">
                      <span className="status-badge" data-status={proj.status}>
                        {proj.status === 'Генерация' && <span className="indicator pulsate" />}
                        {proj.status === 'Компиляция' && <span className="indicator rotate" />}
                        {proj.status === 'Готово' && <span className="indicator static-check" />}
                        {proj.status}
                      </span>
                      <span className="percent-text">{proj.progress}%</span>
                    </div>
                    <div className="progress-track">
                      <div 
                        className={`progress-fill bg-${proj.status}`} 
                        style={{ width: `${proj.progress}%` }}
                      />
                    </div>
                  </div>

                  {/* Actions Bar */}
                  <div className="card-footer">
                    <div className="left-actions">
                      {proj.status === 'Генерация' && (
                        <button 
                          className="action-btn compile-btn"
                          onClick={() => startCompilation(proj.id)}
                        >
                          ⚙️ Run Compile
                        </button>
                      )}
                      
                      {proj.status === 'Готово' && (
                        <button 
                          className="action-btn dl-btn"
                          onClick={() => alert(`Simulating package download for ${proj.title} release APK!`)}
                        >
                          📦 Download APK
                        </button>
                      )}
                    </div>

                    <button 
                      className={`log-trigger-btn ${hasTerminalActive ? 'active' : ''}`}
                      onClick={() => setActiveLogProject(hasTerminalActive ? null : proj.id)}
                    >
                      📟 {hasTerminalActive ? 'Hide Logs' : 'View Logs'}
                    </button>
                  </div>

                  {/* Simulated Output Console (Log Stream) */}
                  {hasTerminalActive && (
                    <div className="terminal-console">
                      <div className="terminal-header">
                        <span className="dot red" />
                        <span className="dot yellow" />
                        <span className="dot green" />
                        <span className="console-title">{proj.title} - compilation.log</span>
                      </div>
                      <div className="terminal-body">
                        {proj.logs.map((log, index) => (
                          <div key={index} className="terminal-line">
                            <span className="symbol">&gt;</span> {log}
                          </div>
                        ))}
                        {proj.status === 'Компиляция' && (
                          <div className="terminal-line typing">
                            <span className="symbol">&gt;</span> Compiling source files...
                          </div>
                        )}
                      </div>
                    </div>
                  )}

                </div>
              );
            })}
          </div>
        )}
      </main>

      {/* CREATE NEW PROJECT DIALOG (MODAL) */}
      {showModal && (
        <div className="modal-overlay">
          <div className="modal-card">
            <div className="modal-header">
              <h2>New Factory Pipeline</h2>
              <button className="close-btn" onClick={() => setShowModal(false)}>&times;</button>
            </div>
            
            <form onSubmit={handleCreateProject}>
              <div className="form-group">
                <label>Project Title</label>
                <input 
                  type="text" 
                  placeholder="e.g. My Next-gen CMS" 
                  value={newTitle}
                  onChange={(e) => setNewTitle(e.target.value)}
                  required
                />
              </div>

              <div className="form-group">
                <label>Description</label>
                <textarea 
                  placeholder="Describe your visual architecture, local stack, and key modules..."
                  value={newDesc}
                  onChange={(e) => setNewDesc(e.target.value)}
                  rows="3"
                />
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>Category</label>
                  <select value={newCategory} onChange={(e) => setNewCategory(e.target.value)}>
                    <option value="Android">Android App</option>
                    <option value="Website">Website SinglePage</option>
                    <option value="Backend">Backend Node/JVM</option>
                    <option value="Telegram Bot">Telegram Bot Handler</option>
                  </select>
                </div>

                <div className="form-group">
                  <label>Initial Pipeline State</label>
                  <select value={newStatus} onChange={(e) => setNewStatus(e.target.value)}>
                    <option value="Генерация">Генерация (Generation)</option>
                    <option value="Компиляция">Компиляция (Compiling)</option>
                    <option value="Готово">Готово (Ready)</option>
                  </select>
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="cancel-btn" onClick={() => setShowModal(false)}>
                  Cancel
                </button>
                <button type="submit" className="submit-btn">
                  Inject Pipeline
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* BOTTOM DISCLAIMER */}
      <footer className="footer-disclaimer">
        <p>Offline-first React software factory dashboard design crafted for smartphone-first workflows.</p>
      </footer>

    </div>
  );
}
