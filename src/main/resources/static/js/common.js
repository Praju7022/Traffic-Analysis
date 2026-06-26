// Shared helpers across all pages.

async function api(path, options = {}) {
    const opts = Object.assign({ headers: { 'Content-Type': 'application/json' } }, options);
    const res = await fetch(path, opts);
    if (!res.ok) {
        let msg = res.statusText;
        try {
            const body = await res.json();
            msg = body.message || msg;
        } catch (e) { /* ignore */ }
        throw new Error(msg);
    }
    if (res.status === 204) return null;
    const text = await res.text();
    return text ? JSON.parse(text) : null;
}

function fmtDateTime(iso) {
    if (!iso) return '';
    const d = new Date(iso);
    if (isNaN(d)) return iso;
    return d.toLocaleString();
}

function badge(value) {
    return `<span class="badge badge-${value}">${value.replace(/_/g, ' ')}</span>`;
}

function escapeHtml(s) {
    if (s == null) return '';
    return String(s)
        .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
}

/* ---------- Modal helpers ---------- */
function openModal(id) { document.getElementById(id).classList.add('open'); }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }

/* ---------- Notifications (topbar) ---------- */
async function loadNotifications() {
    const list = document.getElementById('notifList');
    const badgeEl = document.getElementById('notifBadge');
    if (!list) return;
    try {
        const [notifs, unread] = await Promise.all([
            api('/api/notifications'),
            api('/api/notifications/unread-count')
        ]);
        if (unread.count > 0) {
            badgeEl.style.display = 'inline-block';
            badgeEl.textContent = unread.count;
        } else {
            badgeEl.style.display = 'none';
        }
        if (!notifs.length) {
            list.innerHTML = '<div class="muted">No notifications.</div>';
            return;
        }
        list.innerHTML = notifs.map(n => `
            <div class="feed-item">
                <div class="dot"></div>
                <div>
                    <div>${escapeHtml(n.message)}</div>
                    <div class="time">${escapeHtml(n.type)} · ${fmtDateTime(n.createdAt)}</div>
                </div>
            </div>`).join('');
    } catch (e) {
        list.innerHTML = `<div class="muted">${escapeHtml(e.message)}</div>`;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    const toggle = document.getElementById('notifToggle');
    const panel = document.getElementById('notifPanel');
    if (toggle && panel) {
        toggle.addEventListener('click', (e) => {
            e.stopPropagation();
            panel.classList.toggle('open');
        });
        document.addEventListener('click', (e) => {
            if (!panel.contains(e.target) && e.target !== toggle) panel.classList.remove('open');
        });
        const markRead = document.getElementById('markRead');
        if (markRead) {
            markRead.addEventListener('click', async (e) => {
                e.preventDefault();
                await api('/api/notifications/mark-read', { method: 'POST' });
                loadNotifications();
            });
        }
        loadNotifications();
        setInterval(loadNotifications, 30000);
    }
});
