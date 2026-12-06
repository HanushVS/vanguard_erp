// =============================================
// STATE MANAGEMENT
// =============================================
let currentToken = localStorage.getItem('vanguard_token') || null;
let currentRole = localStorage.getItem('vanguard_role') || null;
let currentTenantId = localStorage.getItem('vanguard_tenantId') || null;

// =============================================
// SCREEN NAVIGATION
// =============================================
function showScreen(screenId) {
    document.querySelectorAll('.screen').forEach(s => s.classList.remove('active'));
    document.getElementById(screenId).classList.add('active');
}

// Auto-login if token exists
if (currentToken) {
    showScreen('screen-dashboard');
    loadDashboard();
}

// Navigation links
document.getElementById('goToLogin').addEventListener('click', (e) => { e.preventDefault(); showScreen('screen-login'); });
document.getElementById('goToOnboard').addEventListener('click', (e) => { e.preventDefault(); showScreen('screen-onboard'); });

// =============================================
// HELPER: Toggle button loading state
// =============================================
function setLoading(btn, loading) {
    const text = btn.querySelector('.btn-text');
    const loader = btn.querySelector('.loader');
    if (loading) {
        if (text) text.style.display = 'none';
        if (loader) loader.style.display = 'block';
        btn.disabled = true;
    } else {
        if (text) text.style.display = 'block';
        if (loader) loader.style.display = 'none';
        btn.disabled = false;
    }
}

// =============================================
// API HELPERS
// =============================================
async function fetchApi(url, options = {}) {
    if (!options.headers) options.headers = {};
    options.headers['Authorization'] = 'Bearer ' + currentToken;
    options.headers['Content-Type'] = 'application/json';
    
    const res = await fetch(url, options);
    if (res.status === 401 || res.status === 403) {
        // Token expired or invalid permissions
        logout();
        throw new Error('Unauthorized');
    }
    return res;
}

// =============================================
// SCREEN 1: ONBOARDING
// =============================================
document.getElementById('onboardForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = document.getElementById('onboardBtn');
    const resultDiv = document.getElementById('onboardResult');
    const errorDiv = document.getElementById('onboardError');
    resultDiv.style.display = 'none';
    errorDiv.style.display = 'none';
    setLoading(btn, true);

    try {
        const response = await fetch('/api/public/onboard', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                companyName: document.getElementById('companyName').value,
                adminName: document.getElementById('adminName').value,
                adminEmail: document.getElementById('adminEmail').value,
                adminPassword: document.getElementById('adminPassword').value
            })
        });

        const data = await response.json();

        if (response.ok) {
            currentToken = data.token;
            currentTenantId = data.tenantId;
            currentRole = 'ADMIN';
            localStorage.setItem('vanguard_token', currentToken);
            localStorage.setItem('vanguard_role', currentRole);
            localStorage.setItem('vanguard_tenantId', currentTenantId);

            resultDiv.innerHTML = '<h3>✅ Company Created!</h3><p>Tenant ID: <strong>' + data.tenantId + '</strong><br>Redirecting to dashboard...</p>';
            resultDiv.style.display = 'block';

            setTimeout(() => {
                showScreen('screen-dashboard');
                loadDashboard();
            }, 1500);
        } else {
            errorDiv.innerHTML = '<h3>❌ Error</h3><p>' + (data.message || data.error || 'Onboarding failed.') + '</p>';
            errorDiv.style.display = 'block';
        }
    } catch (err) {
        errorDiv.innerHTML = '<h3>❌ Error</h3><p>Failed to connect to server.</p>';
        errorDiv.style.display = 'block';
    } finally {
        setLoading(btn, false);
    }
});

// =============================================
// SCREEN 2: LOGIN
// =============================================
document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = document.getElementById('loginBtn');
    const errorDiv = document.getElementById('loginError');
    errorDiv.style.display = 'none';
    setLoading(btn, true);

    const tenantId = document.getElementById('loginTenantId').value;
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const response = await fetch('/api/public/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password, tenantId })
        });

        const data = await response.json();

        if (response.ok) {
            currentToken = data.token;
            currentTenantId = tenantId;

            const payload = JSON.parse(atob(currentToken.split('.')[1]));
            currentRole = payload.role || 'USER';

            localStorage.setItem('vanguard_token', currentToken);
            localStorage.setItem('vanguard_role', currentRole);
            localStorage.setItem('vanguard_tenantId', currentTenantId);

            showScreen('screen-dashboard');
            loadDashboard();
        } else {
            errorDiv.innerHTML = '<h3>❌ Error</h3><p>' + (data.message || data.error || 'Login failed.') + '</p>';
            errorDiv.style.display = 'block';
        }
    } catch (err) {
        errorDiv.innerHTML = '<h3>❌ Error</h3><p>Failed to connect to server.</p>';
        errorDiv.style.display = 'block';
    } finally {
        setLoading(btn, false);
    }
});

// =============================================
// SCREEN 3: DASHBOARD & TABS
// =============================================

// Tab Switching Logic
document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        // Update active tab buttons
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');

        // Show targeted content
        const targetId = btn.getAttribute('data-target');
        document.querySelectorAll('.tab-content').forEach(c => c.style.display = 'none');
        document.getElementById(targetId).style.display = 'block';

        // Load specific data depending on tab
        if (targetId === 'usersTab' && currentRole === 'ADMIN') loadUsers();
        if (targetId === 'productsTab') loadProducts();
        if (targetId === 'inventoryTab') loadInventory();
        if (targetId === 'salesTab') loadSales();
    });
});

async function loadDashboard() {
    // 1. Enforce Role UI permissions
    if (currentRole === 'ADMIN') {
        document.getElementById('adminPanel').style.display = 'block';
        document.getElementById('userOnlyPanel').style.display = 'none';
        
        // Show all admin-only buttons
        document.querySelectorAll('.admin-only-ui').forEach(el => el.style.display = 'block');
    } else {
        document.getElementById('adminPanel').style.display = 'none';
        document.getElementById('userOnlyPanel').style.display = 'block';
        
        // Hide all admin-only buttons/forms
        document.querySelectorAll('.admin-only-ui').forEach(el => el.style.display = 'none');
        document.querySelectorAll('.add-form').forEach(el => el.style.display = 'none');
    }

    // 2. Load basic profile info
    try {
        const res = await fetchApi('/api/users/me');
        const profile = await res.json();

        document.getElementById('navUser').textContent = profile.fullName;
        const badge = document.getElementById('navRole');
        badge.textContent = currentRole;
        badge.className = 'role-badge ' + currentRole.toLowerCase();

        document.getElementById('profileInfo').innerHTML =
            '<div class="profile-field"><label>Full Name</label><span>' + profile.fullName + '</span></div>' +
            '<div class="profile-field"><label>Email</label><span>' + profile.email + '</span></div>' +
            '<div class="profile-field"><label>Role</label><span>' + profile.role + '</span></div>' +
            '<div class="profile-field"><label>Tenant ID</label><span>' + currentTenantId + '</span></div>';
    } catch (err) {
        console.error('Failed to load profile', err);
    }
}

// =============================================
// MODULE: USERS
// =============================================
async function loadUsers() {
    try {
        const res = await fetchApi('/api/admin/users');
        const users = await res.json();
        const tbody = document.getElementById('usersTableBody');
        tbody.innerHTML = '';

        users.forEach(user => {
            const roleClass = user.role.toLowerCase();
            const row = document.createElement('tr');
            row.innerHTML =
                '<td>' + user.fullName + '</td>' +
                '<td>' + user.email + '</td>' +
                '<td><span class="role-tag ' + roleClass + '">' + user.role + '</span></td>' +
                '<td style="color: var(--text-muted); font-size: 0.85rem;">' + new Date(user.createdAt).toLocaleDateString() + '</td>';
            tbody.appendChild(row);
        });
    } catch (err) {
        console.error('Failed to load users', err);
    }
}

document.getElementById('showAddUserBtn').addEventListener('click', () => {
    const form = document.getElementById('addUserForm');
    form.style.display = form.style.display === 'none' ? 'block' : 'none';
});

document.getElementById('createUserBtn').addEventListener('click', async () => {
    const fullName = document.getElementById('newUserName').value;
    const email = document.getElementById('newUserEmail').value;
    const password = document.getElementById('newUserPassword').value;
    const role = document.getElementById('newUserRole').value;

    if (!fullName || !email || !password) return alert('All fields are required.');

    try {
        const res = await fetchApi('/api/admin/users', {
            method: 'POST',
            body: JSON.stringify({ fullName, email, password, role })
        });
        if (res.ok) {
            document.getElementById('newUserName').value = '';
            document.getElementById('newUserEmail').value = '';
            document.getElementById('newUserPassword').value = '';
            document.getElementById('addUserForm').style.display = 'none';
            loadUsers();
        } else {
            const err = await res.json();
            alert(err.message || 'Failed to create user');
        }
    } catch (err) {
        alert('Server error');
    }
});

// =============================================
// MODULE: PRODUCTS
// =============================================
async function loadProducts() {
    try {
        const res = await fetchApi('/api/products');
        const products = await res.json();
        const tbody = document.getElementById('productsTableBody');
        tbody.innerHTML = '';

        products.forEach(p => {
            const row = document.createElement('tr');
            row.innerHTML =
                '<td>' + p.productId + '</td>' +
                '<td>' + p.sku + '</td>' +
                '<td>' + p.name + '</td>' +
                '<td>$' + p.price.toFixed(2) + '</td>' +
                '<td style="color: var(--text-muted); font-size: 0.85rem;">' + new Date(p.createdAt).toLocaleDateString() + '</td>';
            tbody.appendChild(row);
        });
        populateProductDropdowns(products);
    } catch (err) {
        console.error('Failed to load products', err);
    }
}

document.getElementById('showAddProductBtn').addEventListener('click', () => {
    const form = document.getElementById('addProductForm');
    form.style.display = form.style.display === 'none' ? 'block' : 'none';
});

document.getElementById('createProductBtn').addEventListener('click', async () => {
    const sku = document.getElementById('prodSku').value;
    const name = document.getElementById('prodName').value;
    const description = document.getElementById('prodDesc').value;
    const price = document.getElementById('prodPrice').value;

    if (!sku || !name || !price) return alert('SKU, Name, and Price are required.');

    try {
        const res = await fetchApi('/api/admin/products', {
            method: 'POST',
            body: JSON.stringify({ sku, name, description, price: parseFloat(price) })
        });
        if (res.ok) {
            document.getElementById('prodSku').value = '';
            document.getElementById('prodName').value = '';
            document.getElementById('prodDesc').value = '';
            document.getElementById('prodPrice').value = '';
            document.getElementById('addProductForm').style.display = 'none';
            loadProducts();
        } else {
            const err = await res.json();
            alert(err.message || 'Failed to create product');
        }
    } catch (err) {
        alert('Server error');
    }
});

function populateProductDropdowns(products) {
    const stockSelect = document.getElementById('stockProductId');
    const saleSelect = document.getElementById('saleProductId');
    stockSelect.innerHTML = '<option value="">Select Product...</option>';
    saleSelect.innerHTML = '<option value="">Select Product to Sell...</option>';
    
    products.forEach(p => {
        const opt = `<option value="${p.productId}">${p.sku} - ${p.name}</option>`;
        stockSelect.innerHTML += opt;
        saleSelect.innerHTML += opt;
    });
}

// =============================================
// MODULE: INVENTORY
// =============================================
async function loadInventory() {
    try {
        const res = await fetchApi('/api/inventory');
        const inventory = await res.json();
        const tbody = document.getElementById('inventoryTableBody');
        tbody.innerHTML = '';

        inventory.forEach(inv => {
            const row = document.createElement('tr');
            row.innerHTML =
                '<td>' + inv.product.name + '</td>' +
                '<td>' + inv.product.sku + '</td>' +
                '<td><strong>' + inv.quantity + '</strong></td>' +
                '<td style="color: var(--text-muted); font-size: 0.85rem;">' + new Date(inv.lastUpdated || Date.now()).toLocaleString() + '</td>';
            tbody.appendChild(row);
        });
    } catch (err) {
        console.error('Failed to load inventory', err);
    }
}

document.getElementById('showAdjustStockBtn').addEventListener('click', () => {
    const form = document.getElementById('adjustStockForm');
    form.style.display = form.style.display === 'none' ? 'block' : 'none';
});

document.getElementById('updateStockBtn').addEventListener('click', async () => {
    const productId = document.getElementById('stockProductId').value;
    const quantity = document.getElementById('stockQty').value;

    if (!productId || !quantity) return alert('Please select a product and enter a quantity.');

    try {
        const res = await fetchApi('/api/admin/inventory', {
            method: 'PUT',
            body: JSON.stringify({ productId: parseInt(productId), quantity: parseInt(quantity) })
        });
        if (res.ok) {
            document.getElementById('stockProductId').value = '';
            document.getElementById('stockQty').value = '';
            document.getElementById('adjustStockForm').style.display = 'none';
            loadInventory();
        } else {
            const err = await res.json();
            alert(err.message || 'Failed to update stock');
        }
    } catch (err) {
        alert('Server error');
    }
});

// =============================================
// MODULE: SALES
// =============================================
async function loadSales() {
    try {
        const res = await fetchApi('/api/sales');
        const sales = await res.json();
        const tbody = document.getElementById('salesTableBody');
        tbody.innerHTML = '';

        sales.forEach(s => {
            const row = document.createElement('tr');
            row.innerHTML =
                '<td>#' + s.saleId + '</td>' +
                '<td>' + s.product.name + '</td>' +
                '<td>' + s.quantity + '</td>' +
                '<td>$' + s.totalPrice.toFixed(2) + '</td>' +
                '<td style="color: var(--text-muted); font-size: 0.85rem;">' + new Date(s.saleDate).toLocaleString() + '</td>' +
                '<td>' + s.salespersonEmail + '</td>';
            tbody.appendChild(row);
        });
    } catch (err) {
        console.error('Failed to load sales', err);
    }
}

document.getElementById('showLogSaleBtn').addEventListener('click', () => {
    const form = document.getElementById('logSaleForm');
    form.style.display = form.style.display === 'none' ? 'block' : 'none';
});

document.getElementById('createSaleBtn').addEventListener('click', async () => {
    const productId = document.getElementById('saleProductId').value;
    const quantity = document.getElementById('saleQty').value;

    if (!productId || !quantity) return alert('Please select a product and enter a quantity.');

    try {
        const res = await fetchApi('/api/admin/sales', {
            method: 'POST',
            body: JSON.stringify({ productId: parseInt(productId), quantity: parseInt(quantity) })
        });
        if (res.ok) {
            document.getElementById('saleProductId').value = '';
            document.getElementById('saleQty').value = '';
            document.getElementById('logSaleForm').style.display = 'none';
            loadSales();
        } else {
            const err = await res.json();
            alert(err.message || 'Failed to log sale');
        }
    } catch (err) {
        alert('Server error');
    }
});

// =============================================
// LOGOUT
// =============================================
function logout() {
    currentToken = null;
    currentRole = null;
    currentTenantId = null;
    localStorage.removeItem('vanguard_token');
    localStorage.removeItem('vanguard_role');
    localStorage.removeItem('vanguard_tenantId');
    showScreen('screen-login');
}
document.getElementById('logoutBtn').addEventListener('click', logout);
