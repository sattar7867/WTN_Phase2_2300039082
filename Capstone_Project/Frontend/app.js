const API_BASE = "http://localhost:8888";

const state = {
  token: localStorage.getItem("upms_token") || null,
  user: JSON.parse(localStorage.getItem("upms_user") || "null"),
  currentSection: "dashboard",
  students: [],
  companies: [],
  drives: [],
  applications: []
};

const SECTION_META = {
  dashboard: ["Placement Analytics Dashboard", "Real-time overview across all campus placement microservices"],
  students: ["Student Management", "Profiles, academic CGPA, branch, active backlogs, and placement status"],
  companies: ["Company Management", "Corporate recruiter registration, HR contacts, and verification workflow"],
  drives: ["Placement Drives", "Open drives, eligibility criteria, packages, and applicant notifications"],
  eligibility: ["Eligibility Verification", "CGPA, branch, and active backlog checks powered by OpenFeign"],
  applications: ["Application Tracking", "Student drive applications with duplicate prevention and status lifecycle"],
  assessments: ["Tests, Interviews & Selections", "Aptitude/technical results, interview schedules, and final offers"],
  notifications: ["Notifications Center", "Drive broadcasts, application alerts, interviews, and selection updates"]
};

// ---------------- HTTP Helper ----------------
async function api(path, options = {}) {
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  if (state.token) headers["Authorization"] = `Bearer ${state.token}`;
  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  let payload = null;
  try { payload = await res.json(); } catch (_) {}
  if (!res.ok) {
    const msg = (payload && (payload.message || payload.error)) || `Request failed (${res.status})`;
    if (res.status === 401 && path !== "/api/auth/login" && path !== "/api/auth/register") {
      toast("Session expired. Please sign in again.", "error");
      logout();
    }
    throw new Error(msg);
  }
  return payload;
}

function toast(message, type = "info") {
  const el = document.createElement("div");
  el.className = `toast ${type}`;
  el.textContent = message;
  document.getElementById("toast-container").appendChild(el);
  setTimeout(() => el.remove(), 4200);
}

function esc(val) {
  return String(val ?? "").replace(/[&<>"']/g, c => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[c]));
}

function pill(status) {
  const s = String(status || "").toUpperCase();
  return `<span class="status-pill status-${s.toLowerCase()}">${esc(s.replaceAll("_", " "))}</span>`;
}

function openModal(title, html) {
  document.getElementById("modal-title").textContent = title;
  document.getElementById("modal-body").innerHTML = html;
  document.getElementById("modal-overlay").classList.remove("hidden");
}

function closeModal() {
  document.getElementById("modal-overlay").classList.add("hidden");
}

// ---------------- Auth ----------------
async function checkGateway() {
  const el = document.getElementById("gateway-status");
  try {
    const res = await fetch(`${API_BASE}/actuator/health`);
    if (res.ok) {
      el.textContent = "API Gateway Online (localhost:8888)";
      el.className = "status-pill status-approved";
    } else {
      throw new Error();
    }
  } catch {
    el.textContent = "API Gateway Offline — start services first";
    el.className = "status-pill status-pending";
  }
}

document.querySelectorAll(".auth-tab").forEach(btn => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".auth-tab").forEach(b => b.classList.remove("active"));
    btn.classList.add("active");
    const mode = btn.dataset.authTab;
    document.getElementById("login-form").classList.toggle("hidden", mode !== "login");
    document.getElementById("register-form").classList.toggle("hidden", mode !== "register");
  });
});

document.getElementById("login-form").addEventListener("submit", async e => {
  e.preventDefault();
  try {
    const res = await api("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({
        email: document.getElementById("login-email").value.trim(),
        password: document.getElementById("login-password").value
      })
    });
    setSession(res.data);
    toast(`Welcome back, ${state.user.fullName}!`, "success");
  } catch (err) {
    toast(err.message, "error");
  }
});

document.getElementById("register-form").addEventListener("submit", async e => {
  e.preventDefault();
  try {
    const res = await api("/api/auth/register", {
      method: "POST",
      body: JSON.stringify({
        fullName: document.getElementById("reg-name").value.trim(),
        email: document.getElementById("reg-email").value.trim(),
        password: document.getElementById("reg-password").value,
        role: document.getElementById("reg-role").value
      })
    });
    setSession(res.data);
    toast("Account created successfully!", "success");
  } catch (err) {
    toast(err.message, "error");
  }
});

function setSession(authData) {
  state.token = authData.token;
  state.user = authData.user;
  localStorage.setItem("upms_token", state.token);
  localStorage.setItem("upms_user", JSON.stringify(state.user));
  showApp();
}

function logout() {
  state.token = null;
  state.user = null;
  localStorage.removeItem("upms_token");
  localStorage.removeItem("upms_user");
  document.getElementById("app-view").classList.add("hidden");
  document.getElementById("auth-view").classList.remove("hidden");
  checkGateway();
}

document.getElementById("logout-btn").addEventListener("click", logout);

function showApp() {
  document.getElementById("auth-view").classList.add("hidden");
  document.getElementById("app-view").classList.remove("hidden");
  document.getElementById("user-name").textContent = state.user.fullName;
  document.getElementById("user-role").textContent = state.user.role;
  document.getElementById("user-avatar").textContent = (state.user.fullName || "U").charAt(0).toUpperCase();
  switchSection(state.currentSection || "dashboard");
}

// ---------------- Navigation ----------------
document.querySelectorAll(".nav-item").forEach(btn => {
  btn.addEventListener("click", () => switchSection(btn.dataset.section));
});

document.querySelectorAll(".subtab").forEach(btn => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".subtab").forEach(b => b.classList.remove("active"));
    document.querySelectorAll(".subtab-panel").forEach(p => p.classList.add("hidden"));
    btn.classList.add("active");
    document.getElementById(`subtab-${btn.dataset.subtab}`).classList.remove("hidden");
    if (btn.dataset.subtab === "tests") loadTestResults();
    if (btn.dataset.subtab === "interviews") loadInterviews();
    if (btn.dataset.subtab === "selections") loadSelections();
  });
});

document.getElementById("refresh-btn").addEventListener("click", () => switchSection(state.currentSection));

async function switchSection(section) {
  state.currentSection = section;
  document.querySelectorAll(".nav-item").forEach(b => b.classList.toggle("active", b.dataset.section === section));
  document.querySelectorAll(".section-panel").forEach(p => p.classList.add("hidden"));
  document.getElementById(`section-${section}`).classList.remove("hidden");
  const [title, sub] = SECTION_META[section];
  document.getElementById("page-title").textContent = title;
  document.getElementById("page-subtitle").textContent = sub;

  try {
    if (section === "dashboard") await loadDashboard();
    else if (section === "students") await loadStudents();
    else if (section === "companies") await loadCompanies();
    else if (section === "drives") await loadDrives();
    else if (section === "eligibility") await loadEligibilitySection();
    else if (section === "applications") await loadApplications();
    else if (section === "assessments") await loadAssessmentsSection();
    else if (section === "notifications") await loadNotificationsSection();
  } catch (err) {
    toast(err.message, "error");
  }
}

// ---------------- Dashboard ----------------
async function loadDashboard() {
  const kpiGrid = document.getElementById("kpi-grid");
  if (state.user.role === "STUDENT") {
    const drivesRes = await api("/api/drives?status=OPEN");
    const openDrives = drivesRes.data || [];
    kpiGrid.innerHTML = `
      <div class="kpi-card"><div class="kpi-label">Open Drives</div><div class="kpi-value">${openDrives.length}</div><div class="kpi-sub">Active opportunities</div></div>
      <div class="kpi-card"><div class="kpi-label">Role</div><div class="kpi-value">Student</div><div class="kpi-sub">${esc(state.user.email)}</div></div>
    `;
    document.getElementById("branch-chart").innerHTML = `<div class="empty-state">Switch to Placement Drives to browse and apply.</div>`;
    document.getElementById("application-funnel").innerHTML = `<div class="empty-state">Check Eligibility and Applications tabs for your progress.</div>`;
    document.getElementById("company-selections-body").innerHTML = `<tr><td colspan="4" class="empty-state">Analytics breakdown is available to Admin &amp; Company roles.</td></tr>`;
    return;
  }

  const res = await api("/api/analytics/dashboard");
  const d = res.data;

  kpiGrid.innerHTML = `
    <div class="kpi-card"><div class="kpi-label">Total Students</div><div class="kpi-value">${d.totalStudents}</div><div class="kpi-sub">${d.placedStudents} placed &middot; ${d.unplacedStudents} unplaced</div></div>
    <div class="kpi-card"><div class="kpi-label">Placement Rate</div><div class="kpi-value">${d.placementPercentage}%</div><div class="kpi-sub">Avg CGPA: ${d.averageCgpa}</div></div>
    <div class="kpi-card"><div class="kpi-label">Highest Package</div><div class="kpi-value">${d.highestPackageLpa} LPA</div><div class="kpi-sub">Avg: ${d.averagePackageLpa} LPA</div></div>
    <div class="kpi-card"><div class="kpi-label">Companies</div><div class="kpi-value">${d.approvedCompanies} / ${d.totalCompanies}</div><div class="kpi-sub">Approved recruiters</div></div>
    <div class="kpi-card"><div class="kpi-label">Open Drives</div><div class="kpi-value">${d.openDrives}</div><div class="kpi-sub">${d.totalDrives} total drives</div></div>
    <div class="kpi-card"><div class="kpi-label">Applications</div><div class="kpi-value">${d.totalApplications}</div><div class="kpi-sub">${d.testsPassed}/${d.totalTestsEvaluated} tests passed</div></div>
    <div class="kpi-card"><div class="kpi-label">Interviews</div><div class="kpi-value">${d.totalInterviewsScheduled}</div><div class="kpi-sub">${d.interviewsCompleted} completed</div></div>
    <div class="kpi-card"><div class="kpi-label">Final Selections</div><div class="kpi-value">${d.totalFinalSelections}</div><div class="kpi-sub">${d.totalWaitlisted} waitlisted</div></div>
  `;

  const branches = d.branchWiseStats || [];
  document.getElementById("branch-chart").innerHTML = branches.length
    ? branches.map(b => `
        <div class="chart-row">
          <div class="chart-label-row">
            <span>${esc(b.branch)}</span>
            <span>${b.placed}/${b.total} (${b.placementPercentage}%)</span>
          </div>
          <div class="progress-track"><div class="progress-fill" style="width:${Math.max(b.placementPercentage, 2)}%"></div></div>
        </div>`).join("")
    : `<div class="empty-state">No student records yet.</div>`;

  const funnel = d.applicationStatusBreakdown || {};
  const maxVal = Math.max(1, ...Object.values(funnel));
  document.getElementById("application-funnel").innerHTML = Object.keys(funnel).length
    ? Object.entries(funnel).map(([k, v]) => `
        <div class="chart-row">
          <div class="chart-label-row"><span>${esc(k.replaceAll("_", " "))}</span><span>${v}</span></div>
          <div class="progress-track"><div class="progress-fill" style="width:${(v / maxVal) * 100}%"></div></div>
        </div>`).join("")
    : `<div class="empty-state">No applications submitted yet.</div>`;

  const compRows = d.companyWiseSelections || [];
  document.getElementById("company-selections-body").innerHTML = compRows.length
    ? compRows.map(c => `
        <tr>
          <td><strong>${esc(c.companyName)}</strong></td>
          <td>${c.selectedCount}</td>
          <td>${c.averagePackageLpa} LPA</td>
          <td>${c.highestPackageLpa} LPA</td>
        </tr>`).join("")
    : `<tr><td colspan="4" class="empty-state">No final selections recorded yet.</td></tr>`;
}

// ---------------- Students ----------------
async function loadStudents() {
  const branch = document.getElementById("filter-student-branch").value.trim();
  const minCgpa = document.getElementById("filter-student-cgpa").value.trim();
  const status = document.getElementById("filter-student-status").value;
  const params = new URLSearchParams();
  if (branch) params.set("branch", branch);
  if (minCgpa) params.set("minCgpa", minCgpa);
  if (status) params.set("placementStatus", status);

  const query = params.toString() ? `?${params.toString()}` : "";
  const res = await api(`/api/students${query}`);
  state.students = res.data || [];

  const body = document.getElementById("students-body");
  body.innerHTML = state.students.length
    ? state.students.map(s => `
        <tr>
          <td><strong>${esc(s.rollNumber)}</strong></td>
          <td>${esc(s.fullName)}<br><small style="color:var(--muted)">${esc(s.email)}</small></td>
          <td><span class="branch-chip">${esc(s.branch)}</span></td>
          <td>${s.semester}</td>
          <td><strong>${Number(s.cgpa).toFixed(2)}</strong></td>
          <td>${s.activeBacklogs}</td>
          <td>${pill(s.placementStatus)}</td>
          <td>${s.placedCompany ? `${esc(s.placedCompany)} (${s.offeredPackageLpa} LPA)` : "—"}</td>
          <td>
            <button class="btn btn-outline btn-sm" onclick="openEditAcademics(${s.id}, ${s.semester}, ${s.cgpa}, ${s.activeBacklogs})">Academics</button>
          </td>
        </tr>`).join("")
    : `<tr><td colspan="9" class="empty-state">No students found.</td></tr>`;
}

document.getElementById("btn-add-student").addEventListener("click", () => {
  openModal("Add Student Profile", `
    <form id="modal-student-form" class="form-stack" style="padding:0">
      <div class="form-grid-2">
        <div class="form-group"><label>Roll Number</label><input name="rollNumber" required placeholder="CSE2027-105" /></div>
        <div class="form-group"><label>Full Name</label><input name="fullName" required placeholder="Full Name" /></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Email</label><input type="email" name="email" required placeholder="student@university.edu" /></div>
        <div class="form-group"><label>Phone</label><input name="phone" placeholder="9876543210" /></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Branch</label><input name="branch" required placeholder="CSE / IT / ECE" /></div>
        <div class="form-group"><label>Semester</label><input type="number" name="semester" min="1" max="8" value="7" required /></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Graduation Year</label><input type="number" name="graduationYear" value="2027" required /></div>
        <div class="form-group"><label>CGPA (0-10)</label><input type="number" step="0.01" min="0" max="10" name="cgpa" required value="8.00" /></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>10th %</label><input type="number" step="0.1" name="tenthPercentage" value="88" /></div>
        <div class="form-group"><label>12th %</label><input type="number" step="0.1" name="twelfthPercentage" value="86" /></div>
      </div>
      <div class="form-group"><label>Active Backlogs</label><input type="number" min="0" name="activeBacklogs" value="0" required /></div>
      <div class="form-group"><label>Skills</label><input name="skills" placeholder="Java, Spring Boot, MySQL, DSA" /></div>
      <button type="submit" class="btn btn-primary btn-block">Save Student</button>
    </form>`);
  document.getElementById("modal-student-form").addEventListener("submit", async e => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target).entries());
    data.semester = +data.semester; data.graduationYear = +data.graduationYear;
    data.cgpa = +data.cgpa; data.activeBacklogs = +data.activeBacklogs;
    data.tenthPercentage = data.tenthPercentage ? +data.tenthPercentage : null;
    data.twelfthPercentage = data.twelfthPercentage ? +data.twelfthPercentage : null;
    try {
      await api("/api/students", { method: "POST", body: JSON.stringify(data) });
      toast("Student profile created!", "success");
      closeModal(); loadStudents();
    } catch (err) { toast(err.message, "error"); }
  });
});

window.openEditAcademics = (id, sem, cgpa, backlogs) => {
  openModal("Update Academic Details", `
    <form id="modal-acad-form" class="form-stack" style="padding:0">
      <div class="form-group"><label>Semester</label><input type="number" name="semester" min="1" max="8" value="${sem}" required /></div>
      <div class="form-group"><label>CGPA</label><input type="number" step="0.01" min="0" max="10" name="cgpa" value="${cgpa}" required /></div>
      <div class="form-group"><label>Active Backlogs</label><input type="number" min="0" name="activeBacklogs" value="${backlogs}" required /></div>
      <button type="submit" class="btn btn-primary btn-block">Update Academics</button>
    </form>`);
  document.getElementById("modal-acad-form").addEventListener("submit", async e => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target).entries());
    data.semester = +data.semester; data.cgpa = +data.cgpa; data.activeBacklogs = +data.activeBacklogs;
    try {
      await api(`/api/students/${id}/academics`, { method: "PATCH", body: JSON.stringify(data) });
      toast("Academics updated!", "success");
      closeModal(); loadStudents();
    } catch (err) { toast(err.message, "error"); }
  });
};

// ---------------- Companies ----------------
async function loadCompanies() {
  const industry = document.getElementById("filter-company-industry").value.trim();
  const status = document.getElementById("filter-company-status").value;
  const params = new URLSearchParams();
  if (industry) params.set("industry", industry);
  if (status) params.set("status", status);
  const query = params.toString() ? `?${params.toString()}` : "";
  const res = await api(`/api/companies${query}`);
  state.companies = res.data || [];

  document.getElementById("companies-body").innerHTML = state.companies.length
    ? state.companies.map(c => `
        <tr>
          <td><strong>${esc(c.companyName)}</strong></td>
          <td>${esc(c.industry)}</td>
          <td>${esc(c.headquarters || "—")}</td>
          <td>${esc(c.hrName)}</td>
          <td>${esc(c.hrEmail)}</td>
          <td>${pill(c.verificationStatus)}</td>
          <td>
            ${state.user.role === "ADMIN" ? `
              <button class="btn btn-success btn-sm" onclick="verifyCompany(${c.id}, 'APPROVED')">Approve</button>
              <button class="btn btn-danger btn-sm" onclick="verifyCompany(${c.id}, 'REJECTED')">Reject</button>
            ` : "—"}
          </td>
        </tr>`).join("")
    : `<tr><td colspan="7" class="empty-state">No companies found.</td></tr>`;
}

window.verifyCompany = async (id, status) => {
  try {
    await api(`/api/companies/${id}/verification-status?status=${status}`, { method: "PATCH" });
    toast(`Company marked as ${status}`, "success");
    loadCompanies();
  } catch (err) { toast(err.message, "error"); }
};

document.getElementById("btn-add-company").addEventListener("click", () => {
  openModal("Register Company", `
    <form id="modal-company-form" class="form-stack" style="padding:0">
      <div class="form-grid-2">
        <div class="form-group"><label>Company Name</label><input name="companyName" required placeholder="e.g. CloudPeak Systems" /></div>
        <div class="form-group"><label>Industry</label><input name="industry" required placeholder="Software & Cloud" /></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Headquarters</label><input name="headquarters" placeholder="Bengaluru" /></div>
        <div class="form-group"><label>Website</label><input name="website" placeholder="https://..." /></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>HR Name</label><input name="hrName" required placeholder="HR Contact Name" /></div>
        <div class="form-group"><label>HR Email</label><input type="email" name="hrEmail" required placeholder="hr@company.com" /></div>
      </div>
      <div class="form-group"><label>HR Phone</label><input name="hrPhone" placeholder="9876543210" /></div>
      <div class="form-group"><label>Description</label><textarea name="description" rows="2"></textarea></div>
      <button type="submit" class="btn btn-primary btn-block">Register Company</button>
    </form>`);
  document.getElementById("modal-company-form").addEventListener("submit", async e => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target).entries());
    try {
      await api("/api/companies", { method: "POST", body: JSON.stringify(data) });
      toast("Company registered!", "success");
      closeModal(); loadCompanies();
    } catch (err) { toast(err.message, "error"); }
  });
});

// ---------------- Drives ----------------
async function loadDrives() {
  const status = document.getElementById("filter-drive-status").value;
  const res = await api(`/api/drives${status ? `?status=${status}` : ""}`);
  state.drives = res.data || [];

  document.getElementById("drives-grid").innerHTML = state.drives.length
    ? state.drives.map(d => `
        <div class="drive-card">
          <div class="drive-head">
            <div>
              <div class="drive-company">${esc(d.companyName)}</div>
              <div class="drive-title">${esc(d.title)}</div>
              <div style="font-size:13px;color:var(--muted)">${esc(d.jobRole)} &middot; ${esc(d.location)}</div>
            </div>
            ${pill(d.status)}
          </div>
          <div class="drive-meta">
            <div>Package: <strong>${d.packageLpa} LPA</strong></div>
            <div>Min CGPA: <strong>${Number(d.minCgpa).toFixed(2)}</strong></div>
            <div>Max Backlogs: <strong>${d.maxBacklogs}</strong></div>
            <div>Openings: <strong>${d.openings}</strong></div>
            <div>Deadline: <strong>${d.applicationDeadline}</strong></div>
            <div>Drive Date: <strong>${d.driveDate}</strong></div>
          </div>
          <div class="drive-branches">
            ${(d.allowedBranches || []).map(b => `<span class="branch-chip">${esc(b)}</span>`).join("")}
          </div>
          <div class="drive-actions">
            ${state.user.role !== "STUDENT" ? `
              <button class="btn btn-outline btn-sm" onclick="viewEligibleForDrive(${d.id}, '${esc(d.companyName)}')">Eligible Students</button>
              <button class="btn btn-outline btn-sm" onclick="notifyEligibleForDrive(${d.id})">Notify Eligible</button>
            ` : `
              <button class="btn btn-primary btn-sm" onclick="openApplyModal(${d.id})">Apply Now</button>
            `}
          </div>
        </div>`).join("")
    : `<div class="card"><div class="empty-state">No placement drives created yet. Click <strong>+ Create Placement Drive</strong> to launch one!</div></div>`;
}

document.getElementById("btn-add-drive").addEventListener("click", async () => {
  try {
    const cRes = await api("/api/companies?status=APPROVED");
    const companies = cRes.data || [];
    if (!companies.length) {
      toast("Please approve at least one company before creating a drive.", "error");
      return;
    }
    openModal("Create Placement Drive", `
      <form id="modal-drive-form" class="form-stack" style="padding:0">
        <div class="form-group">
          <label>Approved Company</label>
          <select name="companyId" required>
            ${companies.map(c => `<option value="${c.id}">${esc(c.companyName)} (${esc(c.industry)})</option>`).join("")}
          </select>
        </div>
        <div class="form-group"><label>Drive Title</label><input name="title" required value="Campus Hiring 2027 - Software Engineer" /></div>
        <div class="form-grid-2">
          <div class="form-group"><label>Job Role</label><input name="jobRole" required value="Software Engineer" /></div>
          <div class="form-group"><label>Location</label><input name="location" required value="Bengaluru / Hybrid" /></div>
        </div>
        <div class="form-grid-2">
          <div class="form-group"><label>Package (LPA)</label><input type="number" step="0.1" name="packageLpa" required value="9.5" /></div>
          <div class="form-group"><label>Openings</label><input type="number" min="1" name="openings" required value="10" /></div>
        </div>
        <div class="form-grid-2">
          <div class="form-group"><label>Minimum CGPA</label><input type="number" step="0.1" min="0" max="10" name="minCgpa" required value="7.0" /></div>
          <div class="form-group"><label>Max Active Backlogs</label><input type="number" min="0" name="maxBacklogs" required value="0" /></div>
        </div>
        <div class="form-group"><label>Allowed Branches (comma-separated)</label><input name="allowedBranches" required value="CSE,IT,ECE" /></div>
        <div class="form-grid-2">
          <div class="form-group"><label>Application Deadline</label><input type="date" name="applicationDeadline" required value="2027-03-31" /></div>
          <div class="form-group"><label>Drive Date</label><input type="date" name="driveDate" required value="2027-04-15" /></div>
        </div>
        <button type="submit" class="btn btn-primary btn-block">Create Drive &amp; Notify Eligible Students</button>
      </form>`);
    document.getElementById("modal-drive-form").addEventListener("submit", async e => {
      e.preventDefault();
      const data = Object.fromEntries(new FormData(e.target).entries());
      data.companyId = +data.companyId; data.packageLpa = +data.packageLpa;
      data.openings = +data.openings; data.minCgpa = +data.minCgpa; data.maxBacklogs = +data.maxBacklogs;
      try {
        await api("/api/drives", { method: "POST", body: JSON.stringify(data) });
        toast("Placement drive created & eligible students notified!", "success");
        closeModal(); loadDrives();
      } catch (err) { toast(err.message, "error"); }
    });
  } catch (err) { toast(err.message, "error"); }
});

window.viewEligibleForDrive = async (driveId, name) => {
  try {
    const res = await api(`/api/eligibility/drive/${driveId}/eligible-students`);
    const list = res.data || [];
    openModal(`Eligible Students — ${name}`, list.length
      ? `<div class="table-wrap"><table><thead><tr><th>Roll</th><th>Name</th><th>Branch</th><th>CGPA</th><th>Backlogs</th></tr></thead><tbody>
          ${list.map(s => `<tr><td>${esc(s.rollNumber)}</td><td>${esc(s.fullName)}</td><td>${esc(s.branch)}</td><td><strong>${Number(s.cgpa).toFixed(2)}</strong></td><td>${s.activeBacklogs}</td></tr>`).join("")}
         </tbody></table></div>`
      : `<div class="empty-state">No students currently meet this drive's criteria.</div>`);
  } catch (err) { toast(err.message, "error"); }
};

window.notifyEligibleForDrive = async driveId => {
  try {
    const res = await api(`/api/drives/${driveId}/notify-eligible`, { method: "POST" });
    toast(`Notified ${res.data.notifiedCount} eligible student(s)!`, "success");
  } catch (err) { toast(err.message, "error"); }
};

// ---------------- Eligibility ----------------
async function loadEligibilitySection() {
  const [sRes, dRes, lRes] = await Promise.all([
    api("/api/students").catch(() => ({ data: [] })),
    api("/api/drives").catch(() => ({ data: [] })),
    api("/api/eligibility/logs").catch(() => ({ data: [] }))
  ]);
  state.students = sRes.data || [];
  state.drives = dRes.data || [];
  document.getElementById("elig-student").innerHTML = state.students.map(s =>
    `<option value="${s.id}">${esc(s.rollNumber)} — ${esc(s.fullName)} (${esc(s.branch)}, CGPA ${s.cgpa}, ${s.activeBacklogs} backlogs)</option>`).join("");
  document.getElementById("elig-drive").innerHTML = state.drives.map(d =>
    `<option value="${d.id}">#${d.id} ${esc(d.companyName)} — ${esc(d.jobRole)} (Min ${d.minCgpa} CGPA)</option>`).join("");

  const logs = lRes.data || [];
  document.getElementById("eligibility-logs-body").innerHTML = logs.length
    ? logs.slice(0, 20).map(l => `
        <tr>
          <td>#${l.studentId}</td>
          <td>#${l.driveId}</td>
          <td>${l.studentCgpa} / ${l.requiredMinCgpa}</td>
          <td>${esc(l.studentBranch)} / ${esc(l.allowedBranches)}</td>
          <td>${l.studentBacklogs} / ${l.maxAllowedBacklogs}</td>
          <td>${pill(l.eligible ? "ELIGIBLE" : "INELIGIBLE")}</td>
          <td><small>${esc(l.reasons)}</small></td>
        </tr>`).join("")
    : `<tr><td colspan="7" class="empty-state">No eligibility checks logged yet.</td></tr>`;
}

document.getElementById("eligibility-form").addEventListener("submit", async e => {
  e.preventDefault();
  const studentId = document.getElementById("elig-student").value;
  const driveId = document.getElementById("elig-drive").value;
  if (!studentId || !driveId) return toast("Create at least one student and drive first.", "error");
  try {
    const res = await api(`/api/eligibility/check?studentId=${studentId}&driveId=${driveId}`);
    const r = res.data;
    document.getElementById("eligibility-result").innerHTML = `
      <div class="elig-box">
        <div class="elig-verdict ${r.eligible ? "ok" : "no"}">
          ${r.eligible ? "ELIGIBLE" : "NOT ELIGIBLE"} — ${esc(r.studentName)} for ${esc(r.companyName)}
        </div>
        <div class="elig-checks">
          <div class="elig-item"><span>CGPA (${r.studentCgpa} / ${r.requiredMinCgpa})</span>${pill(r.cgpaMet ? "PASSED" : "FAILED")}</div>
          <div class="elig-item"><span>Branch (${esc(r.studentBranch)})</span>${pill(r.branchMet ? "PASSED" : "FAILED")}</div>
          <div class="elig-item"><span>Backlogs (${r.studentBacklogs} / ${r.maxAllowedBacklogs})</span>${pill(r.backlogsMet ? "PASSED" : "FAILED")}</div>
          <div class="elig-item"><span>Drive Status</span>${pill(r.driveOpen ? "OPEN" : "CLOSED")}</div>
        </div>
        <div style="font-size:13px;color:var(--muted)"><strong>Reasons:</strong> ${(r.reasons || []).map(esc).join(" &bull; ")}</div>
      </div>`;
    loadEligibilitySection();
  } catch (err) { toast(err.message, "error"); }
});

// ---------------- Applications ----------------
async function loadApplications() {
  const res = await api("/api/applications");
  state.applications = res.data || [];
  const statuses = ["APPLIED", "SHORTLISTED", "TEST_CLEARED", "INTERVIEW_SCHEDULED", "SELECTED", "REJECTED", "WITHDRAWN"];
  document.getElementById("applications-body").innerHTML = state.applications.length
    ? state.applications.map(a => `
        <tr>
          <td>#${a.id}</td>
          <td><strong>${esc(a.studentName)}</strong><br><small style="color:var(--muted)">${esc(a.studentRollNumber)}</small></td>
          <td>${esc(a.studentBranch)} &middot; ${Number(a.studentCgpa).toFixed(2)}</td>
          <td><strong>${esc(a.companyName)}</strong><br><small style="color:var(--muted)">${esc(a.jobRole)}</small></td>
          <td>${pill(a.status)}</td>
          <td><small>${esc(a.remarks || "—")}</small></td>
          <td>
            <select class="input-sm" onchange="updateAppStatus(${a.id}, this.value)">
              ${statuses.map(st => `<option value="${st}" ${st === a.status ? "selected" : ""}>${st}</option>`).join("")}
            </select>
          </td>
        </tr>`).join("")
    : `<tr><td colspan="7" class="empty-state">No applications yet. Click <strong>+ Apply Student to Drive</strong>.</td></tr>`;
}

window.updateAppStatus = async (id, status) => {
  try {
    await api(`/api/applications/${id}/status`, { method: "PATCH", body: JSON.stringify({ status, remarks: `Updated to ${status}` }) });
    toast(`Application #${id} updated to ${status}`, "success");
    loadApplications();
  } catch (err) { toast(err.message, "error"); }
};

async function openApplyModal(preselectedDriveId = "") {
  const [sRes, dRes] = await Promise.all([api("/api/students"), api("/api/drives?status=OPEN")]);
  const students = sRes.data || [], drives = dRes.data || [];
  openModal("Apply Student to Placement Drive", `
    <form id="modal-apply-form" class="form-stack" style="padding:0">
      <div class="form-group">
        <label>Student</label>
        <select name="studentId" required>${students.map(s => `<option value="${s.id}">${esc(s.rollNumber)} — ${esc(s.fullName)} (CGPA ${s.cgpa})</option>`).join("")}</select>
      </div>
      <div class="form-group">
        <label>Open Placement Drive</label>
        <select name="driveId" required>${drives.map(d => `<option value="${d.id}" ${d.id == preselectedDriveId ? "selected" : ""}>${esc(d.companyName)} — ${esc(d.jobRole)} (Min ${d.minCgpa})</option>`).join("")}</select>
      </div>
      <div class="form-group"><label>Cover Note</label><textarea name="coverNote" rows="2" placeholder="Optional note..."></textarea></div>
      <button type="submit" class="btn btn-primary btn-block">Submit Application</button>
    </form>`);
  document.getElementById("modal-apply-form").addEventListener("submit", async e => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target).entries());
    data.studentId = +data.studentId; data.driveId = +data.driveId;
    try {
      await api("/api/applications", { method: "POST", body: JSON.stringify(data) });
      toast("Application submitted successfully!", "success");
      closeModal(); loadApplications();
    } catch (err) { toast(err.message, "error"); }
  });
}
window.openApplyModal = openApplyModal;
document.getElementById("btn-apply-drive").addEventListener("click", () => openApplyModal());

// ---------------- Tests, Interviews & Selections ----------------
async function loadAssessmentsSection() {
  const dRes = await api("/api/drives");
  state.drives = dRes.data || [];
  const opts = state.drives.map(d => `<option value="${d.id}">#${d.id} ${esc(d.companyName)} — ${esc(d.jobRole)}</option>`).join("");
  document.getElementById("test-filter-drive").innerHTML = opts || `<option value="">No drives</option>`;
  document.getElementById("interview-filter-drive").innerHTML = opts || `<option value="">No drives</option>`;
  await loadTestResults();
}

async function loadTestResults() {
  const driveId = document.getElementById("test-filter-drive").value;
  if (!driveId) { document.getElementById("tests-body").innerHTML = `<tr><td colspan="7" class="empty-state">Create a drive first.</td></tr>`; return; }
  const res = await api(`/api/tests/results/drive/${driveId}`);
  const list = res.data || [];
  document.getElementById("tests-body").innerHTML = list.length
    ? list.map(t => `
        <tr>
          <td>#${t.driveId}</td><td>#${t.studentId}</td><td><strong>${esc(t.testType)}</strong></td>
          <td>${t.score} / ${t.maxScore}</td><td>${t.passingScore}</td>
          <td>${pill(t.passed ? "PASSED" : "FAILED")}</td><td><small>${esc(t.remarks || "—")}</small></td>
        </tr>`).join("")
    : `<tr><td colspan="7" class="empty-state">No test results recorded for this drive.</td></tr>`;
}

document.getElementById("btn-record-test").addEventListener("click", async () => {
  const [dRes, sRes] = await Promise.all([api("/api/drives"), api("/api/students")]);
  openModal("Record Aptitude / Technical Test Result", `
    <form id="modal-test-form" class="form-stack" style="padding:0">
      <div class="form-grid-2">
        <div class="form-group"><label>Drive</label><select name="driveId" required>${(dRes.data || []).map(d => `<option value="${d.id}">#${d.id} ${esc(d.companyName)}</option>`).join("")}</select></div>
        <div class="form-group"><label>Student</label><select name="studentId" required>${(sRes.data || []).map(s => `<option value="${s.id}">#${s.id} ${esc(s.fullName)}</option>`).join("")}</select></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Test Type</label><select name="testType"><option>APTITUDE</option><option>TECHNICAL</option><option>CODING</option><option>GROUP_DISCUSSION</option></select></div>
        <div class="form-group"><label>Application ID (optional)</label><input type="number" name="applicationId" placeholder="e.g. 1" /></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Score</label><input type="number" step="0.5" name="score" required value="82" /></div>
        <div class="form-group"><label>Max Score</label><input type="number" name="maxScore" required value="100" /></div>
      </div>
      <div class="form-group"><label>Passing Score</label><input type="number" name="passingScore" required value="60" /></div>
      <div class="form-group"><label>Remarks</label><input name="remarks" placeholder="Strong problem solving" /></div>
      <button type="submit" class="btn btn-primary btn-block">Save Test Result</button>
    </form>`);
  document.getElementById("modal-test-form").addEventListener("submit", async e => {
    e.preventDefault();
    const d = Object.fromEntries(new FormData(e.target).entries());
    d.driveId = +d.driveId; d.studentId = +d.studentId;
    d.applicationId = d.applicationId ? +d.applicationId : null;
    d.score = +d.score; d.maxScore = +d.maxScore; d.passingScore = +d.passingScore;
    try {
      await api("/api/tests/results", { method: "POST", body: JSON.stringify(d) });
      toast("Test result saved & student notified!", "success");
      closeModal(); loadTestResults();
    } catch (err) { toast(err.message, "error"); }
  });
});

async function loadInterviews() {
  const driveId = document.getElementById("interview-filter-drive").value;
  if (!driveId) { document.getElementById("interviews-body").innerHTML = `<tr><td colspan="8" class="empty-state">Create a drive first.</td></tr>`; return; }
  const res = await api(`/api/interviews/drive/${driveId}`);
  const list = res.data || [];
  document.getElementById("interviews-body").innerHTML = list.length
    ? list.map(i => `
        <tr>
          <td><strong>${esc(i.roundName)}</strong></td><td>#${i.studentId}</td>
          <td>${esc(i.interviewType)} / ${esc(i.mode)}</td>
          <td><small>${esc(String(i.scheduledAt).replace("T", " ").slice(0, 16))}</small></td>
          <td><small>${esc(i.meetingLinkOrVenue)}</small></td>
          <td>${pill(i.status)}</td><td>${pill(i.result)}</td>
          <td><button class="btn btn-outline btn-sm" onclick="openInterviewResult(${i.id})">Update</button></td>
        </tr>`).join("")
    : `<tr><td colspan="8" class="empty-state">No interviews scheduled for this drive.</td></tr>`;
}

document.getElementById("btn-schedule-interview").addEventListener("click", async () => {
  const [dRes, sRes] = await Promise.all([api("/api/drives"), api("/api/students")]);
  openModal("Schedule Interview", `
    <form id="modal-int-form" class="form-stack" style="padding:0">
      <div class="form-grid-2">
        <div class="form-group"><label>Drive</label><select name="driveId" required>${(dRes.data || []).map(d => `<option value="${d.id}">#${d.id} ${esc(d.companyName)}</option>`).join("")}</select></div>
        <div class="form-group"><label>Student</label><select name="studentId" required>${(sRes.data || []).map(s => `<option value="${s.id}">#${s.id} ${esc(s.fullName)}</option>`).join("")}</select></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Round Name</label><input name="roundName" required value="Round 1 - Technical" /></div>
        <div class="form-group"><label>Type</label><select name="interviewType"><option>TECHNICAL</option><option>HR</option><option>MANAGERIAL</option></select></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Scheduled At</label><input type="datetime-local" name="scheduledAt" required value="2027-04-16T10:30" /></div>
        <div class="form-group"><label>Mode</label><select name="mode"><option>ONLINE</option><option>OFFLINE</option></select></div>
      </div>
      <div class="form-group"><label>Meeting Link / Venue</label><input name="meetingLinkOrVenue" required value="https://meet.example.com/interview" /></div>
      <div class="form-group"><label>Interviewer Name</label><input name="interviewerName" placeholder="Panel Lead" /></div>
      <div class="form-group"><label>Application ID (optional)</label><input type="number" name="applicationId" /></div>
      <button type="submit" class="btn btn-primary btn-block">Schedule Interview</button>
    </form>`);
  document.getElementById("modal-int-form").addEventListener("submit", async e => {
    e.preventDefault();
    const d = Object.fromEntries(new FormData(e.target).entries());
    d.driveId = +d.driveId; d.studentId = +d.studentId;
    d.applicationId = d.applicationId ? +d.applicationId : null;
    if (d.scheduledAt.length === 16) d.scheduledAt += ":00";
    try {
      await api("/api/interviews", { method: "POST", body: JSON.stringify(d) });
      toast("Interview scheduled & student notified!", "success");
      closeModal(); loadInterviews();
    } catch (err) { toast(err.message, "error"); }
  });
});

window.openInterviewResult = id => {
  openModal("Update Interview Result", `
    <form id="modal-int-res" class="form-stack" style="padding:0">
      <div class="form-group"><label>Status</label><select name="status"><option>COMPLETED</option><option>CANCELLED</option><option>NO_SHOW</option></select></div>
      <div class="form-group"><label>Result</label><select name="result"><option>PASSED</option><option>FAILED</option><option>ON_HOLD</option></select></div>
      <div class="form-group"><label>Feedback</label><textarea name="feedback" rows="2"></textarea></div>
      <button type="submit" class="btn btn-primary btn-block">Save Result</button>
    </form>`);
  document.getElementById("modal-int-res").addEventListener("submit", async e => {
    e.preventDefault();
    const d = Object.fromEntries(new FormData(e.target).entries());
    try {
      await api(`/api/interviews/${id}/result`, { method: "PATCH", body: JSON.stringify(d) });
      toast("Interview result updated!", "success");
      closeModal(); loadInterviews();
    } catch (err) { toast(err.message, "error"); }
  });
};

async function loadSelections() {
  const res = await api("/api/selections");
  const list = res.data || [];
  document.getElementById("selections-body").innerHTML = list.length
    ? list.map(s => `
        <tr>
          <td><strong>${esc(s.companyName)}</strong></td><td>${esc(s.jobRole)}</td>
          <td>#${s.studentId}</td><td>${s.offeredPackageLpa} LPA</td>
          <td>${pill(s.status)}</td><td><small>${esc(s.remarks || "—")}</small></td>
        </tr>`).join("")
    : `<tr><td colspan="6" class="empty-state">No final selections recorded yet.</td></tr>`;
}

document.getElementById("btn-record-selection").addEventListener("click", async () => {
  const [dRes, sRes] = await Promise.all([api("/api/drives"), api("/api/students")]);
  openModal("Record Final Selection", `
    <form id="modal-sel-form" class="form-stack" style="padding:0">
      <div class="form-grid-2">
        <div class="form-group"><label>Drive</label><select name="driveId" required>${(dRes.data || []).map(d => `<option value="${d.id}">#${d.id} ${esc(d.companyName)} (${d.packageLpa} LPA)</option>`).join("")}</select></div>
        <div class="form-group"><label>Student</label><select name="studentId" required>${(sRes.data || []).map(s => `<option value="${s.id}">#${s.id} ${esc(s.fullName)}</option>`).join("")}</select></div>
      </div>
      <div class="form-grid-2">
        <div class="form-group"><label>Decision</label><select name="status"><option>SELECTED</option><option>WAITLISTED</option><option>REJECTED</option></select></div>
        <div class="form-group"><label>Offered Package (LPA)</label><input type="number" step="0.1" name="offeredPackageLpa" placeholder="Defaults to drive package" /></div>
      </div>
      <div class="form-group"><label>Application ID (optional)</label><input type="number" name="applicationId" /></div>
      <div class="form-group"><label>Remarks</label><input name="remarks" placeholder="Congratulations! Joining July 2027" /></div>
      <button type="submit" class="btn btn-primary btn-block">Save Final Selection</button>
    </form>`);
  document.getElementById("modal-sel-form").addEventListener("submit", async e => {
    e.preventDefault();
    const d = Object.fromEntries(new FormData(e.target).entries());
    d.driveId = +d.driveId; d.studentId = +d.studentId;
    d.applicationId = d.applicationId ? +d.applicationId : null;
    d.offeredPackageLpa = d.offeredPackageLpa ? +d.offeredPackageLpa : null;
    try {
      await api("/api/selections", { method: "POST", body: JSON.stringify(d) });
      toast("Final selection recorded! Student marked PLACED & notified.", "success");
      closeModal(); loadSelections();
    } catch (err) { toast(err.message, "error"); }
  });
});

// ---------------- Notifications ----------------
async function loadNotificationsSection() {
  const sRes = await api("/api/students").catch(() => ({ data: [] }));
  const students = sRes.data || [];
  document.getElementById("notif-filter-student").innerHTML =
    `<option value="">All Notifications (Admin)</option>` +
    students.map(s => `<option value="${s.id}">Student #${s.id}: ${esc(s.fullName)}</option>`).join("");
  await loadNotifications();
}

async function loadNotifications() {
  const studentId = document.getElementById("notif-filter-student").value;
  const path = studentId ? `/api/notifications/student/${studentId}` : "/api/notifications";
  const res = await api(path);
  const list = res.data || [];
  const unread = list.filter(n => !n.readStatus).length;
  const badge = document.getElementById("notif-badge");
  badge.textContent = unread;
  badge.classList.toggle("hidden", unread === 0);

  document.getElementById("notifications-list").innerHTML = list.length
    ? list.map(n => `
        <div class="notif-item ${n.readStatus ? "" : "unread"}">
          <div>
            <div class="notif-title">${esc(n.title)} ${pill(n.type)}</div>
            <div class="notif-msg">${esc(n.message)}</div>
            <div class="notif-meta">To: ${esc(n.recipientEmail)} &middot; ${esc(String(n.createdAt).replace("T", " ").slice(0, 19))}</div>
          </div>
          ${!n.readStatus ? `<button class="btn btn-outline btn-sm" onclick="markRead(${n.id})">Mark Read</button>` : `<small style="color:var(--muted)">Read</small>`}
        </div>`).join("")
    : `<div class="empty-state">No notifications yet.</div>`;
}

window.markRead = async id => {
  await api(`/api/notifications/${id}/read`, { method: "PATCH" });
  loadNotifications();
};

window.markAllNotificationsRead = async () => {
  const studentId = document.getElementById("notif-filter-student").value;
  if (!studentId) return toast("Select a student first to mark all read.", "info");
  await api(`/api/notifications/student/${studentId}/read-all`, { method: "PATCH" });
  toast("All notifications marked as read.", "success");
  loadNotifications();
};

document.getElementById("btn-send-notification").addEventListener("click", async () => {
  const sRes = await api("/api/students");
  const students = sRes.data || [];
  openModal("Send Custom Notification", `
    <form id="modal-notif-form" class="form-stack" style="padding:0">
      <div class="form-group">
        <label>Recipient Student</label>
        <select name="studentSelect" id="notif-student-select">
          ${students.map(s => `<option value="${s.id}|${esc(s.email)}">${esc(s.fullName)} (${esc(s.email)})</option>`).join("")}
        </select>
      </div>
      <div class="form-group"><label>Type</label><select name="type"><option>GENERAL</option><option>DRIVE_CREATED</option><option>INTERVIEW_SCHEDULED</option><option>FINAL_SELECTION</option></select></div>
      <div class="form-group"><label>Title</label><input name="title" required value="Placement Cell Announcement" /></div>
      <div class="form-group"><label>Message</label><textarea name="message" rows="3" required></textarea></div>
      <button type="submit" class="btn btn-primary btn-block">Send Notification</button>
    </form>`);
  document.getElementById("modal-notif-form").addEventListener("submit", async e => {
    e.preventDefault();
    const d = Object.fromEntries(new FormData(e.target).entries());
    const [sid, email] = d.studentSelect.split("|");
    try {
      await api("/api/notifications", {
        method: "POST",
        body: JSON.stringify({ studentId: +sid, recipientEmail: email, type: d.type, title: d.title, message: d.message })
      });
      toast("Notification sent!", "success");
      closeModal(); loadNotifications();
    } catch (err) { toast(err.message, "error"); }
  });
});

// ---------------- Init ----------------
if (state.token && state.user) {
  showApp();
} else {
  checkGateway();
}
