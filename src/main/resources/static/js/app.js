// Global state
let currentUser = null;
let currentUserTimezone = null;
let token = null;

const API_BASE = 'http://localhost:8080';

// Initialize
document.addEventListener('DOMContentLoaded', function() {
    const stored = localStorage.getItem('userToken');
    if (stored) {
        token = stored;
        const userData = JSON.parse(localStorage.getItem('userData'));
        currentUser = userData;
        currentUserTimezone = userData.timezone;
        showDashboard();
    }
});

// Tab switching
function showTab(tabName) {
    document.querySelectorAll('.tab-content').forEach(el => el.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(el => el.classList.remove('active'));
    
    document.getElementById(tabName).classList.add('active');
    event.target.classList.add('active');
}

// Auth Functions
async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;
    
    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({email, password})
        });
        
        if (!response.ok) throw new Error('Login failed');
        
        const data = await response.json();
        token = data.token;
        currentUser = data;
        currentUserTimezone = data.timezone;
        
        localStorage.setItem('userToken', token);
        localStorage.setItem('userData', JSON.stringify(data));
        
        showDashboard();
    } catch (error) {
        document.getElementById('loginError').textContent = error.message;
    }
}

async function handleRegister(e) {
    e.preventDefault();
    const name = document.getElementById('registerName').value;
    const email = document.getElementById('registerEmail').value;
    const password = document.getElementById('registerPassword').value;
    const role = document.getElementById('registerRole').value;
    const timezone = document.getElementById('registerTimezone').value;
    
    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({name, email, password, role, timezone})
        });
        
        if (!response.ok) throw new Error('Registration failed');
        
        const data = await response.json();
        token = data.token;
        currentUser = data;
        currentUserTimezone = data.timezone;
        
        localStorage.setItem('userToken', token);
        localStorage.setItem('userData', JSON.stringify(data));
        
        showDashboard();
    } catch (error) {
        document.getElementById('registerError').textContent = error.message;
    }
}

function logout() {
    token = null;
    currentUser = null;
    localStorage.removeItem('userToken');
    localStorage.removeItem('userData');
    
    document.getElementById('authSection').style.display = 'block';
    document.getElementById('teacherDashboard').style.display = 'none';
    document.getElementById('parentDashboard').style.display = 'none';
    document.getElementById('userDisplay').textContent = '';
    document.getElementById('logoutBtn').style.display = 'none';
}

function showDashboard() {
    document.getElementById('authSection').style.display = 'none';
    document.getElementById('logoutBtn').style.display = 'inline-block';
    document.getElementById('userDisplay').textContent = `${currentUser.name} (${currentUser.role})`;
    
    if (currentUser.role === 'TEACHER') {
        document.getElementById('teacherDashboard').style.display = 'block';
        document.getElementById('parentDashboard').style.display = 'none';
        loadTeacherOfferings();
    } else {
        document.getElementById('teacherDashboard').style.display = 'none';
        document.getElementById('parentDashboard').style.display = 'block';
        loadAvailableOfferings();
        loadUserBookings();
    }
}

// Teacher Functions
async function handleCreateOffering(e) {
    e.preventDefault();
    const courseId = parseInt(document.getElementById('courseId').value);
    const teacherId = currentUser.userId;
    const name = document.getElementById('offeringName').value;
    const timezone = document.getElementById('offeringTimezone').value;
    
    try {
        const response = await fetch(`${API_BASE}/offerings`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({courseId, teacherId, name, timezone})
        });
        
        if (!response.ok) throw new Error('Failed to create offering');
        
        const data = await response.json();
        alert(`Offering created! ID: ${data.id}`);
        document.getElementById('courseId').value = '';
        document.getElementById('offeringName').value = '';
        loadTeacherOfferings();
    } catch (error) {
        alert(error.message);
    }
}

async function handleAddSession(e) {
    e.preventDefault();
    const offeringId = parseInt(document.getElementById('sessionOfferingId').value);
    const startTime = new Date(document.getElementById('sessionStart').value).toISOString();
    const endTime = new Date(document.getElementById('sessionEnd').value).toISOString();
    
    try {
        const response = await fetch(`${API_BASE}/sessions`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({offeringId, startTime, endTime})
        });
        
        if (!response.ok) throw new Error('Failed to add session');
        
        alert('Session added successfully!');
        document.getElementById('sessionOfferingId').value = '';
        document.getElementById('sessionStart').value = '';
        document.getElementById('sessionEnd').value = '';
    } catch (error) {
        alert(error.message);
    }
}

async function loadTeacherOfferings() {
    try {
        const response = await fetch(`${API_BASE}/offerings/teacher/${currentUser.userId}`, {
            headers: {'Authorization': `Bearer ${token}`}
        });
        const offerings = await response.json();
        
        let html = '';
        if (offerings.length === 0) {
            html = '<p>No offerings created yet</p>';
        } else {
            offerings.forEach(offering => {
                html += `<div class="offering-card">
                    <h4>${offering.name}</h4>
                    <p><strong>ID:</strong> ${offering.id}</p>
                    <p><strong>Timezone:</strong> ${offering.timezone}</p>
                    <p><strong>Course ID:</strong> ${offering.courseId}</p>
                </div>`;
            });
        }
        document.getElementById('teacherOfferingslist').innerHTML = html;
    } catch (error) {
        console.error('Error loading offerings:', error);
    }
}

// Parent Functions
async function loadAvailableOfferings() {
    try {
        const response = await fetch(
            `${API_BASE}/offerings/available?parentTimezone=${encodeURIComponent(currentUserTimezone)}&parentId=${currentUser.userId}`,
            {headers: {'Authorization': `Bearer ${token}`}}
        );
        const offerings = await response.json();
        
        let html = '<div class="offerings-container">';
        if (offerings.length === 0) {
            html += '<p>No offerings available</p>';
        } else {
            offerings.forEach(offering => {
                const isBooked = offering.isBooked ? ' booked' : '';
                html += `<div class="offering-card">
                    <h4>${offering.name}</h4>
                    <span class="badge${isBooked}">${offering.isBooked ? 'BOOKED' : 'AVAILABLE'}</span>
                    <p><strong>Teacher TZ:</strong> ${offering.timezone}</p>
                    <p><strong>Your TZ:</strong> ${currentUserTimezone}</p>
                    <div class="session-list">
                        <strong>Sessions (in your timezone):</strong>
                        ${offering.sessions.map(s => `
                            <div class="session-item">
                                ${s.startTimeInTimezone} - ${s.endTimeInTimezone}
                            </div>
                        `).join('')}
                    </div>
                    <button class="btn-book" onclick="bookOffering(${offering.id})" 
                        ${offering.isBooked ? 'disabled' : ''}>
                        ${offering.isBooked ? 'Already Booked' : 'Book Now'}
                    </button>
                </div>`;
            });
        }
        html += '</div>';
        document.getElementById('offeringsList').innerHTML = html;
    } catch (error) {
        console.error('Error loading offerings:', error);
    }
}

async function bookOffering(offeringId) {
    try {
        const response = await fetch(`${API_BASE}/bookings`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({parentId: currentUser.userId, offeringId})
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Booking failed');
        }
        
        alert('Booking successful!');
        loadAvailableOfferings();
        loadUserBookings();
    } catch (error) {
        alert(error.message);
    }
}

async function loadUserBookings() {
    try {
        const response = await fetch(`${API_BASE}/bookings/parent/${currentUser.userId}`, {
            headers: {'Authorization': `Bearer ${token}`}
        });
        const bookings = await response.json();
        
        let html = '';
        if (bookings.length === 0) {
            html = '<p>No bookings yet</p>';
        } else {
            html = '<div class="offerings-container">';
            bookings.forEach(booking => {
                html += `<div class="offering-card">
                    <h4>Booking #${booking.id}</h4>
                    <p><strong>Offering ID:</strong> ${booking.offeringId}</p>
                    <p><strong>Booked at:</strong> ${new Date(booking.bookedAt).toLocaleString()}</p>
                    <p class="badge">BOOKED</p>
                </div>`;
            });
            html += '</div>';
        }
        document.getElementById('bookingsList').innerHTML = html;
    } catch (error) {
        console.error('Error loading bookings:', error);
    }
}
