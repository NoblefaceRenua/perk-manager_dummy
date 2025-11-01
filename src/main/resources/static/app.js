const apiBase = '/api/perks';
let perks = [];
let memberships = [];
let products = [];

async function fetchLookups() {
    const res = await fetch(apiBase + '/lookups');
    const data = await res.json();
    memberships = data.memberships || [];
    products = data.products || [];
    document.getElementById('membershipSelect').innerHTML =
        '<option value="">-- none --</option>' +
        memberships.map(m => `<option value="${m.id}">${m.name}</option>`).join('');
    document.getElementById('productSelect').innerHTML =
        '<option value="">-- none --</option>' +
        products.map(p => `<option value="${p.id}">${p.name}</option>`).join('');
}

async function fetchPerks() {
    const res = await fetch(apiBase);
    perks = await res.json();
    renderPerks();
}

function renderPerks() {
    const sort = document.getElementById('sortSelect').value;
    const tbody = document.querySelector('#perkTable tbody');
    let list = [...perks];
    if (sort === 'votes') list.sort((a, b) => (b.voteScore ?? 0) - (a.voteScore ?? 0));
    else if (sort === 'expiry') list.sort((a, b) => (a.expiryDate || '').localeCompare(b.expiryDate || ''));
    else if (sort === 'title') list.sort((a, b) => (a.title || '').localeCompare(b.title || ''));
    tbody.innerHTML = '';
    list.forEach(p => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${p.title || ''}</td>
            <td>${p.membership ? p.membership.name : ''}</td>
            <td>${p.product ? p.product.name : ''}</td>
            <td>${p.expiryDate || ''}</td>
            <td>${p.region || ''}</td>
            <td>${p.voteScore ?? 0}</td>
            <td>
                <button data-id="${p.id}" data-type="up">▲</button>
                <button data-id="${p.id}" data-type="down">▼</button>
            </td>`;
        tbody.appendChild(tr);
    });
}

async function createPerk(e) {
    e.preventDefault();
    const form = e.target;
    const fd = new FormData(form);
    const payload = {};
    fd.forEach((v, k) => { if (v) payload[k] = v; });
    const res = await fetch(apiBase, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(payload)
    });
    if (res.ok) {
        form.reset();
        await fetchPerks();
    } else {
        alert('Failed to create perk');
    }
}

async function vote(id, type) {
    const res = await fetch(`${apiBase}/${id}/vote?type=${type}`, {method: 'POST'});
    if (res.ok) {
        const data = await res.json();
        const p = perks.find(x => x.id === data.id);
        if (p) {
            p.voteScore = data.voteScore;
            renderPerks();
        }
    }
}

async function seed() {
    await fetch(apiBase + '/seed', {method: 'POST'});
    await fetchLookups();
    await fetchPerks();
}

document.addEventListener('DOMContentLoaded', async () => {
    document.getElementById('perkForm').addEventListener('submit', createPerk);
    document.getElementById('sortSelect').addEventListener('change', renderPerks);
    document.getElementById('seedBtn').addEventListener('click', seed);
    document.querySelector('#perkTable tbody').addEventListener('click', (e) => {
        if (e.target.tagName === 'BUTTON') {
            vote(e.target.dataset.id, e.target.dataset.type);
        }
    });
    await fetchLookups();
    await fetchPerks();
});
