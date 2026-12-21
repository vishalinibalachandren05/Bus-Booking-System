// js/api.js
const API_BASE = 'http://localhost:8080/api';

function getToken() {
  return localStorage.getItem('token');
}

function getUser() {
  const u = localStorage.getItem('user');
  return u ? JSON.parse(u) : null;
}

function setAuth(token, user) {
  localStorage.setItem('token', token);
  localStorage.setItem('user', JSON.stringify(user));
}

function clearAuth() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
}

function isAdmin() {
  const user = getUser();
  return user && user.role === 'ADMIN';
}

async function apiCall(endpoint, method = 'GET', body = null, auth = true) {
  const headers = { 'Content-Type': 'application/json' };
  if (auth && getToken()) headers['Authorization'] = 'Bearer ' + getToken();

  const opts = { method, headers };
  if (body) opts.body = JSON.stringify(body);

  const res = await fetch(API_BASE + endpoint, opts);
  const data = await res.json();
  if (!res.ok) throw new Error(data.error || 'Request failed');
  return data;
}

function showAlert(container, msg, type = 'info') {
  const el = document.getElementById(container);
  if (!el) return;
  el.innerHTML = `<div class="alert alert-${type}">${msg}</div>`;
  setTimeout(() => el.innerHTML = '', 4000);
}

function formatDate(d) {
  return new Date(d).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

function formatTime(d) {
  return new Date(d).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' });
}

function requireAuth() {
  if (!getToken()) { window.location.href = 'login.html'; return false; }
  return true;
}

function requireAdmin() {
  if (!getToken() || !isAdmin()) { window.location.href = 'admin/admin-login.html'; return false; }
  return true;
}

// Navbar user info
function initNav() {
  const user = getUser();
  const nameEl = document.getElementById('nav-user-name');
  const logoutEl = document.getElementById('nav-logout');
  if (nameEl && user) nameEl.textContent = user.name;
  if (logoutEl) logoutEl.addEventListener('click', () => {
    clearAuth();
    window.location.href = '../index.html';
  });
}