const API = "http://localhost:8080";

let token = localStorage.getItem("token") || "";
let user = JSON.parse(localStorage.getItem("user")) || null;

// Switch between login and register tabs
function switchTab(tab) {
    document.getElementById("login_form").classList.remove("active");
    document.getElementById("register_form").classList.remove("active");
    document.querySelectorAll(".tab-btn").forEach(btn => btn.classList.remove("active"));

    if (tab === "login") {
        document.getElementById("login_form").classList.add("active");
        document.querySelectorAll(".tab-btn")[0].classList.add("active");
    } else {
        document.getElementById("register_form").classList.add("active");
        document.querySelectorAll(".tab-btn")[1].classList.add("active");
    }
}

// Load user data on page load
window.addEventListener("DOMContentLoaded", () => {
    if (token && user) {
        document.getElementById("auth").style.display = "none";
        document.getElementById("logout_btn").style.display = "block";
        if (user.role === "TEACHER") {
            document.getElementById("teacher").style.display = "block";
            loadCourses();
            loadTeacherOfferings();
        } else {
            document.getElementById("parent").style.display = "block";
            loadOfferings();
        }
    }
});

// Utility function to show messages
function showMessage(msg, type = "success") {
    const msgDiv = document.createElement("div");
    msgDiv.className = `message ${type}`;
    msgDiv.textContent = msg;
    document.body.insertBefore(msgDiv, document.body.firstChild);
    setTimeout(() => msgDiv.remove(), 4000);
}

// Logout function
function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    token = "";
    user = null;
    document.getElementById("auth").style.display = "block";
    document.getElementById("logout_btn").style.display = "none";
    document.getElementById("teacher").style.display = "none";
    document.getElementById("parent").style.display = "none";
    switchTab("login");
    showMessage("Logged out successfully");
}

// ---------------- REGISTER ----------------
async function register() {
    try {
        if (!r_name.value || !r_email.value || !r_password.value) {
            showMessage("Please fill all fields", "error");
            return;
        }

        const res = await fetch(API + "/auth/register", {
            method: "POST",
            headers: {"Content-Type":"application/json"},
            body: JSON.stringify({
                name: r_name.value,
                email: r_email.value,
                password: r_password.value,
                role: r_role.value,
                timezone: document.getElementById("r_timezone").value
            })
        });

        if (!res.ok) throw new Error("Registration failed");

        const data = await res.json();
        showMessage("Registered! Now login");
        r_name.value = "";
        r_email.value = "";
        r_password.value = "";
        switchTab("login");
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// ---------------- LOGIN ----------------
async function login() {
    try {
        if (!l_email.value || !l_password.value) {
            showMessage("Please fill email and password", "error");
            return;
        }

        const res = await fetch(API + "/auth/login", {
            method: "POST",
            headers: {"Content-Type":"application/json"},
            body: JSON.stringify({
                email: l_email.value,
                password: l_password.value
            })
        });

        if (!res.ok) throw new Error("Login failed");

        const data = await res.json();
        token = data.token;
        user = data;

        // Store in localStorage
        localStorage.setItem("token", token);
        localStorage.setItem("user", JSON.stringify(user));

        l_email.value = "";
        l_password.value = "";

        document.getElementById("auth").style.display = "none";
        document.getElementById("logout_btn").style.display = "block";

        if (user.role === "TEACHER") {
            document.getElementById("teacher").style.display = "block";
            loadCourses();
            loadTeacherOfferings();
        } else {
            document.getElementById("parent").style.display = "block";
            loadOfferings();
        }

        showMessage("Login successful!");
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// ---------------- CREATE COURSE ----------------
async function createCourse() {
    try {
        if (!course_title.value.trim()) {
            showMessage("Please enter course title", "error");
            return;
        }

        const res = await fetch(API + "/courses", {
            method: "POST",
            headers: {
                "Content-Type":"application/json",
                "Authorization":"Bearer " + token
            },
            body: JSON.stringify({
                title: course_title.value,
                description: "demo"
            })
        });

        if (!res.ok) throw new Error("Failed to create course");

        course_title.value = "";
        showMessage("Course created successfully!");
        loadCourses();
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// ---------------- LOAD COURSES ----------------
async function loadCourses() {
    try {
        const res = await fetch(API + "/courses", {
            headers: {Authorization:"Bearer " + token}
        });

        if (!res.ok) throw new Error("Failed to load courses");

        const data = await res.json();

        // dropdown
        course_dropdown.innerHTML = '<option value="">-- Select Course --</option>';

        // list
        let html = "";

        data.forEach(c => {
            course_dropdown.innerHTML += `
                <option value="${c.id}">
                    ${c.title}
                </option>
            `;

            html += `<div class="card">${c.id} - ${c.title}</div>`;
        });

        if (data.length === 0) {
            html = "<p>No courses yet. Create one!</p>";
        }

        course_list.innerHTML = html;
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// ---------------- CREATE OFFERING ----------------
async function createOffering() {
    try {
        if (!course_dropdown.value) {
            showMessage("Please select a course", "error");
            return;
        }
        if (!offering_name.value.trim()) {
            showMessage("Please enter offering name", "error");
            return;
        }

        const res = await fetch(API + "/offerings", {
            method: "POST",
            headers: {
                "Content-Type":"application/json",
                "Authorization":"Bearer " + token
            },
            body: JSON.stringify({
                courseId: course_dropdown.value,
                teacherId: user.userId,
                name: offering_name.value,
                timezone: timezone.value
            })
        });

        if (!res.ok) throw new Error("Failed to create offering");

        const data = await res.json();

        offering_name.value = "";
        showMessage("Offering created! ID: " + data.id);
        loadTeacherOfferings();
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// Load offerings dropdown for session creation
async function loadOfferingsDropdown() {
    try {
        const res = await fetch(API + "/offerings/teacher/" + user.userId, {
            headers: {Authorization:"Bearer " + token}
        });

        if (!res.ok) throw new Error("Failed to load offerings");

        const data = await res.json();
        const dropdown = document.getElementById("offering_dropdown");
        dropdown.innerHTML = '<option value="">-- Select Offering --</option>';

        data.forEach(o => {
            dropdown.innerHTML += `<option value="${o.id}">${o.name}</option>`;
        });
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// ---------------- ADD SESSION ----------------
async function addSession() {
    try {
        const offeringId = document.getElementById("offering_dropdown").value;
        const startVal = start.value;
        const endVal = end.value;

        if (!offeringId) {
            showMessage("Please select an offering", "error");
            return;
        }
        if (!startVal || !endVal) {
            showMessage("Please enter start and end times", "error");
            return;
        }

        const startTime = new Date(startVal);
        const endTime = new Date(endVal);

        if (startTime >= endTime) {
            showMessage("End time must be after start time", "error");
            return;
        }

        const res = await fetch(API + "/sessions", {
            method: "POST",
            headers: {
                "Content-Type":"application/json",
                "Authorization":"Bearer " + token
            },
            body: JSON.stringify({
                offeringId: offeringId,
                startTime: startTime.toISOString(),
                endTime: endTime.toISOString()
            })
        });

        if (!res.ok) throw new Error("Failed to add session");

        start.value = "";
        end.value = "";
        document.getElementById("offering_dropdown").value = "";
        showMessage("Session added successfully!");
        loadTeacherOfferings();
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// Load teacher offerings
async function loadTeacherOfferings() {
    try {
        const res = await fetch(API + "/offerings/teacher/" + user.userId, {
            headers: {Authorization:"Bearer " + token}
        });

        if (!res.ok) throw new Error("Failed to load offerings");

        const data = await res.json();

        let html = "";

        data.forEach(o => {
            html += `<div class="card">
                <strong>${o.name}</strong> <br> ID: ${o.id}
            </div>`;
        });

        if (data.length === 0) {
            html = "<p>No offerings yet. Create one!</p>";
        }

        offerings.innerHTML = html;
        loadOfferingsDropdown();
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// Load available offerings for parent
async function loadOfferings() {
    try {
        const parentTz = document.getElementById("parent_timezone").value;

        const res = await fetch(API + "/offerings/available?parentTimezone=" + encodeURIComponent(parentTz) + "&parentId=" + user.userId, {
            headers: {Authorization:"Bearer " + token}
        });

        if (!res.ok) throw new Error("Failed to load offerings");

        const data = await res.json();

        let html = "";

        data.forEach(o => {
            html += `<div class="card">
                <h3>${o.name}</h3>
                <button class="btn-book" onclick="book(${o.id})">Book Now</button>
            </div>`;
        });

        if (data.length === 0) {
            html = "<p>No offerings available for your timezone.</p>";
        }

        available.innerHTML = html;
    } catch (error) {
        showMessage(error.message, "error");
    }
}

// Book an offering
async function book(id) {
    try {
        const res = await fetch(API + "/bookings", {
            method: "POST",
            headers: {
                "Content-Type":"application/json",
                "Authorization":"Bearer " + token
            },
            body: JSON.stringify({
                parentId: user.userId,
                offeringId: id
            })
        });

        if (!res.ok) throw new Error("Booking failed");

        showMessage("Booked successfully!");
        loadOfferings();
    } catch (error) {
        showMessage(error.message, "error");
    }
}