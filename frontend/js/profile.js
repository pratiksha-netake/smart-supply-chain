async function loadProfile() {
  try {
    const me = await API.get('/auth/me');
    document.getElementById('prof_name').value = me.fullName || '';
    document.getElementById('prof_email').value = me.email || '';
    document.getElementById('prof_phone').value = me.phone || '';
    document.getElementById('prof_role').value = me.role || '';
    document.getElementById('prof_email_notif').checked = !!me.emailNotifications;
    document.getElementById('prof_auto_alert').checked = !!me.autoReorderAlerts;
    Auth.setSession(Auth.getToken(), me);

    if (Auth.hasRole('ADMIN')) {
      await loadUsers();
    }
  } catch (err) { UI.toast(err.message, 'error'); }
}

async function loadUsers() {
  const users = await API.get('/users');
  document.getElementById('usersTable').innerHTML = users.map(u => `
    <tr>
      <td class="fw-semibold">${UI.esc(u.fullName)}</td>
      <td>${UI.esc(u.email)}</td>
      <td>${UI.esc(u.phone || '—')}</td>
      <td><span class="pill pill-info">${UI.esc(u.role)}</span></td>
      <td><span class="pill ${u.active ? 'pill-success' : 'pill-neutral'}">${u.active ? 'Active' : 'Disabled'}</span></td>
      <td>
        <button class="btn btn-sm btn-outline-secondary" onclick="toggleUser(${u.id}, ${!u.active})">
          ${u.active ? 'Deactivate' : 'Activate'}
        </button>
      </td>
    </tr>
  `).join('');
}

async function toggleUser(id, active) {
  try {
    await API.put(`/users/${id}`, { active });
    UI.toast('User status updated', 'success');
    loadUsers();
  } catch (err) { UI.toast(err.message, 'error'); }
}

document.addEventListener('DOMContentLoaded', () => {
  loadProfile();

  document.getElementById('profileForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    try {
      const updated = await API.put('/auth/profile', {
        fullName: document.getElementById('prof_name').value.trim(),
        phone: document.getElementById('prof_phone').value.trim(),
        emailNotifications: document.getElementById('prof_email_notif').checked,
        autoReorderAlerts: document.getElementById('prof_auto_alert').checked
      });
      Auth.setSession(Auth.getToken(), updated);
      UI.toast('Profile updated successfully', 'success');
    } catch (err) { UI.toast(err.message, 'error'); }
  });

  document.getElementById('passwordForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const np = document.getElementById('pwd_new').value;
    const cp = document.getElementById('pwd_confirm').value;
    if (np !== cp) { UI.toast('New passwords do not match', 'error'); return; }
    try {
      await API.put('/auth/password', {
        currentPassword: document.getElementById('pwd_curr').value,
        newPassword: np
      });
      UI.toast('Password updated successfully', 'success');
      ev.target.reset();
    } catch (err) { UI.toast(err.message, 'error'); }
  });

  document.getElementById('userForm')?.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    try {
      await API.post('/users', {
        fullName: document.getElementById('u_name').value.trim(),
        email: document.getElementById('u_email').value.trim(),
        phone: document.getElementById('u_phone').value.trim(),
        role: document.getElementById('u_role').value,
        password: document.getElementById('u_pwd').value
      });
      UI.toast('User account created', 'success');
      UI.closeModal('userModal');
      ev.target.reset();
      loadUsers();
    } catch (err) { UI.toast(err.message, 'error'); }
  });
});
