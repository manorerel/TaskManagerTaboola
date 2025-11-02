import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';

function App() {
  const [tasks, setTasks] = useState([]);
  const [users, setUsers] = useState([
    { id: 1, username: 'admin', role: 'ADMIN' },
    { id: 2, username: 'manager', role: 'USER' },
    { id: 3, username: 'john', role: 'USER' },
    { id: 4, username: 'jane', role: 'USER' }
  ]);
  const [currentUser, setCurrentUser] = useState(users[0]);
  const [statusFilter, setStatusFilter] = useState('');
  const [showTeamTasks, setShowTeamTasks] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [editingTask, setEditingTask] = useState(null);

  // New task form state
  const [newTask, setNewTask] = useState({
    title: '',
    description: '',
    status: 'TODO'
  });

  // Fetch tasks when user or filters change
  useEffect(() => {
    fetchTasks();
  }, [currentUser, statusFilter, showTeamTasks]);

  const fetchTasks = async () => {
    setLoading(true);
    setError('');
    try {
      let url = showTeamTasks ? '/api/tasks/team' : '/api/tasks';
      if (statusFilter) {
        url += `?status=${statusFilter}`;
      }

      const response = await axios.get(url, {
        headers: { 'X-User-Id': currentUser.id }
      });
      setTasks(response.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to fetch tasks');
    } finally {
      setLoading(false);
    }
  };

  const createTask = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await axios.post('/api/tasks', newTask, {
        headers: {
          'X-User-Id': currentUser.id,
          'Content-Type': 'application/json'
        }
      });
      setNewTask({ title: '', description: '', status: 'TODO' });
      setShowCreateForm(false);
      fetchTasks();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create task');
    } finally {
      setLoading(false);
    }
  };

  const updateTask = async (taskId, updates) => {
    setLoading(true);
    setError('');
    try {
      await axios.put(`/api/tasks/${taskId}`, updates, {
        headers: {
          'X-User-Id': currentUser.id,
          'Content-Type': 'application/json'
        }
      });
      setEditingTask(null);
      fetchTasks();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update task');
    } finally {
      setLoading(false);
    }
  };

  const deleteTask = async (taskId) => {
    if (!window.confirm('Are you sure you want to delete this task?')) return;

    setLoading(true);
    setError('');
    try {
      await axios.delete(`/api/tasks/${taskId}`, {
        headers: { 'X-User-Id': currentUser.id }
      });
      fetchTasks();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete task');
    } finally {
      setLoading(false);
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'TODO': return '#ff9800';
      case 'IN_PROGRESS': return '#2196f3';
      case 'DONE': return '#4caf50';
      default: return '#9e9e9e';
    }
  };

  return (
    <div className="App">
      <header className="App-header">
        <h1>📋 Task Manager</h1>
        <div className="user-selector">
          <label>Logged in as: </label>
          <select
            value={currentUser.id}
            onChange={(e) => {
              const user = users.find(u => u.id === parseInt(e.target.value));
              setCurrentUser(user);
              setShowTeamTasks(false);
            }}
          >
            {users.map(user => (
              <option key={user.id} value={user.id}>
                {user.username} ({user.role})
              </option>
            ))}
          </select>
        </div>
      </header>

      <main className="App-main">
        {error && (
          <div className="error-message">
            ⚠️ {error}
            <button onClick={() => setError('')}>×</button>
          </div>
        )}

        <div className="controls">
          <div className="filters">
            <label>Filter by status: </label>
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              <option value="">All</option>
              <option value="TODO">TODO</option>
              <option value="IN_PROGRESS">IN PROGRESS</option>
              <option value="DONE">DONE</option>
            </select>

            {currentUser.id === 2 && (
              <label className="checkbox-label">
                <input
                  type="checkbox"
                  checked={showTeamTasks}
                  onChange={(e) => setShowTeamTasks(e.target.checked)}
                />
                Show team tasks (as manager)
              </label>
            )}
          </div>

          <button
            className="btn btn-primary"
            onClick={() => setShowCreateForm(!showCreateForm)}
          >
            {showCreateForm ? '✕ Cancel' : '+ New Task'}
          </button>
        </div>

        {showCreateForm && (
          <div className="task-form">
            <h3>Create New Task</h3>
            <form onSubmit={createTask}>
              <input
                type="text"
                placeholder="Task title"
                value={newTask.title}
                onChange={(e) => setNewTask({ ...newTask, title: e.target.value })}
                required
              />
              <textarea
                placeholder="Task description"
                value={newTask.description}
                onChange={(e) => setNewTask({ ...newTask, description: e.target.value })}
                rows="3"
              />
              <select
                value={newTask.status}
                onChange={(e) => setNewTask({ ...newTask, status: e.target.value })}
              >
                <option value="TODO">TODO</option>
                <option value="IN_PROGRESS">IN PROGRESS</option>
                <option value="DONE">DONE</option>
              </select>
              <button type="submit" className="btn btn-success" disabled={loading}>
                {loading ? 'Creating...' : 'Create Task'}
              </button>
            </form>
          </div>
        )}

        <div className="tasks-container">
          {loading && <div className="loading">Loading tasks...</div>}

          {!loading && tasks.length === 0 && (
            <div className="no-tasks">
              <p>No tasks found. Create your first task!</p>
            </div>
          )}

          {!loading && tasks.map(task => (
            <div key={task.id} className="task-card">
              {editingTask === task.id ? (
                <div className="task-edit-form">
                  <input
                    type="text"
                    defaultValue={task.title}
                    onBlur={(e) => {
                      if (e.target.value !== task.title) {
                        updateTask(task.id, { title: e.target.value });
                      }
                    }}
                  />
                  <textarea
                    defaultValue={task.description}
                    onBlur={(e) => {
                      if (e.target.value !== task.description) {
                        updateTask(task.id, { description: e.target.value });
                      }
                    }}
                    rows="3"
                  />
                  <button onClick={() => setEditingTask(null)} className="btn btn-secondary">
                    Done Editing
                  </button>
                </div>
              ) : (
                <>
                  <div className="task-header">
                    <h3>{task.title}</h3>
                    <span
                      className="status-badge"
                      style={{ backgroundColor: getStatusColor(task.status) }}
                    >
                      {task.status.replace('_', ' ')}
                    </span>
                  </div>

                  <p className="task-description">{task.description}</p>

                  <div className="task-meta">
                    <span>👤 {task.ownerUsername}</span>
                    <span>📅 {new Date(task.createdAt).toLocaleDateString()}</span>
                  </div>

                  <div className="task-actions">
                    <select
                      value={task.status}
                      onChange={(e) => updateTask(task.id, { status: e.target.value })}
                      className="status-select"
                    >
                      <option value="TODO">TODO</option>
                      <option value="IN_PROGRESS">IN PROGRESS</option>
                      <option value="DONE">DONE</option>
                    </select>

                    <button
                      onClick={() => setEditingTask(task.id)}
                      className="btn btn-edit"
                    >
                      ✏️ Edit
                    </button>

                    <button
                      onClick={() => deleteTask(task.id)}
                      className="btn btn-delete"
                    >
                      🗑️ Delete
                    </button>
                  </div>
                </>
              )}
            </div>
          ))}
        </div>
      </main>

      <footer className="App-footer">
        <p>Total tasks: {tasks.length} | Viewing as: {currentUser.username}</p>
      </footer>
    </div>
  );
}

export default App;

