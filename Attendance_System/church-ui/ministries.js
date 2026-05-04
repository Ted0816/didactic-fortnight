
// ── Ministry Data ─────────────────────────────────────────────────────────────
const MINISTRIES = [
  { id: 1, name: 'Simbalay',     leader: 'Ptr. Ramon Santos',  members: 42, gradient: 'linear-gradient(135deg, #2c3e50, #4b79a1)', icon: '⛪' },
  { id: 2, name: 'Bible Study',  leader: 'Ptr. Ana Reyes',     members: 31, gradient: 'linear-gradient(135deg, #cb2d3e, #ef473a)', icon: '📖' },
  { id: 3, name: 'Discipleship', leader: 'Ptr. Luis Cruz',     members: 28, gradient: 'linear-gradient(135deg, #f2994a, #f2c94c)', icon: '🌱' },
  { id: 4, name: 'Music Team',   leader: 'Ptr. Grace Lim',     members: 19, gradient: 'linear-gradient(135deg, #834d9b, #d04ed6)', icon: '🎵' },
  { id: 5, name: 'Ushers',       leader: 'Ptr. Mark Tan',      members: 24, gradient: 'linear-gradient(135deg, #2c3e50, #4b79a1)', icon: '🤝' },
  { id: 6, name: 'FCM',          leader: 'Ptr. Joy Dela Cruz',  members: 36, gradient: 'linear-gradient(135deg, #cb2d3e, #ef473a)', icon: '👨‍👩‍👧' },
];

// ── Roster Data (Music Team) ──────────────────────────────────────────────────
const ROSTER = [
  { id:1, initials:'RP', color:'#6366F1', name:'Rafael Pascual',     birth:'Mar 12, 1992', baptism:'Jun 04, 2015', membership:'Jan 08, 2016' },
  { id:2, initials:'GL', color:'#EC4899', name:'Grace Lim',          birth:'Jul 28, 1988', baptism:'Apr 17, 2010', membership:'Sep 01, 2010' },
  { id:3, initials:'MR', color:'#10B981', name:'Miguel Ramos',       birth:'Nov 05, 1995', baptism:'Dec 25, 2018', membership:'Jan 15, 2019' },
  { id:4, initials:'SC', color:'#F59E0B', name:'Sofia Cruz',         birth:'Feb 20, 1997', baptism:'Mar 30, 2020', membership:'Apr 12, 2020' },
  { id:5, initials:'JB', color:'#3B82F6', name:'Joshua Bautista',    birth:'Aug 14, 1993', baptism:'Aug 14, 2013', membership:'Sep 02, 2013' },
  { id:6, initials:'AT', color:'#EF4444', name:'Aria Torres',        birth:'May 09, 1999', baptism:'May 10, 2022', membership:'Jun 01, 2022' },
  { id:7, initials:'DF', color:'#8B5CF6', name:'Daniel Flores',      birth:'Jan 30, 1991', baptism:'Jul 04, 2014', membership:'Aug 18, 2014' },
];

// ── SVG Icons ─────────────────────────────────────────────────────────────────
const iconEdit = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>`;
const iconTransfer = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round"><polyline points="17 1 21 5 17 9"/><path d="M3 11V9a4 4 0 0 1 4-4h14"/><polyline points="7 23 3 19 7 15"/><path d="M21 13v2a4 4 0 0 1-4 4H3"/></svg>`;
const iconDelete = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>`;

// ── Render Ministry Grid (View A) ─────────────────────────────────────────────
function renderMinistryGrid() {
  const content = document.getElementById('content');
  content.innerHTML = `
    <div class="grid-header">
      <p class="grid-subtitle">Select a ministry to manage members, attendance, and events.</p>
    </div>
    <div class="ministry-grid">
      ${MINISTRIES.map(m => `
        <div class="ministry-card" style="background:${m.gradient}" onclick="renderDrillDown(${m.id})">
          <div class="card-top">
            <span class="card-icon">${m.icon}</span>
            <span class="card-members">${m.members} members</span>
          </div>
          <div class="card-name">${m.name}</div>
          <div class="card-leader">${m.leader}</div>
          <div class="card-arrow">→</div>
        </div>
      `).join('')}
    </div>`;
}

// ── Render Drill-Down (View B: Music Team) ───────────────────────────────────
function renderDrillDown(ministryId) {
  const m = MINISTRIES.find(x => x.id === ministryId);
  if (!m) return;

  // Update header breadcrumb + title
  document.querySelector('.header-breadcrumb').innerHTML = `
    <span style="cursor:pointer;color:#6366F1" onclick="renderMinistryGrid();updateHeader('Ministries','')">Ministries</span>
    <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><polyline points="9 18 15 12 9 6"/></svg>
    <span>${m.name}</span>`;
  document.querySelector('.header-title').textContent = m.name;

  const content = document.getElementById('content');
  content.innerHTML = `
    <!-- Hero Banner -->
    <div class="drill-banner" style="background:${m.gradient}">
      <div class="drill-banner-info">
        <span class="drill-icon">${m.icon}</span>
        <div>
          <div class="drill-ministry-name">${m.name}</div>
          <div class="drill-ministry-meta">${m.members} members · Led by ${m.leader}</div>
        </div>
      </div>
      <button class="btn-outline-light" onclick="renderMinistryGrid();resetHeader()">← Back to Ministries</button>
    </div>

    <!-- Sub-Navigation Tabs -->
    <div class="sub-tabs">
      <button class="sub-tab active" onclick="switchTab(this,'roster')">Roster</button>
      <button class="sub-tab" onclick="switchTab(this,'details')">Details</button>
      <button class="sub-tab" onclick="switchTab(this,'calendar')">Calendar / Events</button>
    </div>

    <!-- Tab Panels -->
    <div id="tab-roster" class="tab-panel">
      <div class="table-card">
        <table class="roster-table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Birthdate</th>
              <th>Baptism Day</th>
              <th>Membership Date</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            ${ROSTER.map(r => `
              <tr class="roster-row" id="row-${r.id}">
                <td>
                  <div class="member-cell">
                    <div class="avatar" style="background:${r.color}">${r.initials}</div>
                    <span class="member-name">${r.name}</span>
                  </div>
                </td>
                <td class="date-cell">${r.birth}</td>
                <td class="date-cell">${r.baptism}</td>
                <td class="date-cell">${r.membership}</td>
                <td>
                  <div class="action-btns">
                    <button class="action-btn edit"   title="Edit">${iconEdit}</button>
                    <button class="action-btn transfer" title="Transfer">${iconTransfer}</button>
                    <button class="action-btn delete"  title="Delete">${iconDelete}</button>
                  </div>
                </td>
              </tr>`).join('')}
          </tbody>
        </table>
      </div>
    </div>

    <div id="tab-details" class="tab-panel hidden">
      <div class="placeholder-area" style="min-height:320px">
        <svg viewBox="0 0 24 24" fill="none" stroke="#D1D5DB" stroke-width="1.5" stroke-linecap="round" width="48" height="48"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="3" y1="9" x2="21" y2="9"/><line x1="9" y1="21" x2="9" y2="9"/></svg>
        <p>Ministry details &amp; settings coming soon.</p>
      </div>
    </div>

    <div id="tab-calendar" class="tab-panel hidden">
      <div class="placeholder-area" style="min-height:320px">
        <svg viewBox="0 0 24 24" fill="none" stroke="#D1D5DB" stroke-width="1.5" stroke-linecap="round" width="48" height="48"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
        <p>Events calendar coming soon.</p>
      </div>
    </div>`;
}

function switchTab(btn, panel) {
  document.querySelectorAll('.sub-tab').forEach(b => b.classList.remove('active'));
  document.querySelectorAll('.tab-panel').forEach(p => p.classList.add('hidden'));
  btn.classList.add('active');
  document.getElementById('tab-' + panel).classList.remove('hidden');
}

function resetHeader() {
  document.querySelector('.header-breadcrumb').innerHTML = `<span>Home</span><svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><polyline points="9 18 15 12 9 6"/></svg><span>Ministries</span>`;
  document.querySelector('.header-title').textContent = 'Ministries';
}

// Boot
document.addEventListener('DOMContentLoaded', () => {
  renderMinistryGrid();
  document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', e => {
      e.preventDefault();
      document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
      item.classList.add('active');
      const view = item.dataset.view;
      if (view === 'ministries') { renderMinistryGrid(); resetHeader(); }
    });
  });
});
