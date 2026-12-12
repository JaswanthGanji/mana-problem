
import { useEffect, useState } from "react";
import {
  UserPlus,
  Users,
  RefreshCw,
  ShieldCheck,
  Pencil,
  X,
  Save,
} from "lucide-react";

const API_URL = "http://localhost:8080/api";

const emptyForm = {
  fullName: "",
  email: "",
  password: "",
  departmentId: "",
};

export default function AdminManagement({ user }) {
  const [admins, setAdmins] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);

  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const token = user?.token;

  async function apiRequest(url, options = {}) {
    const response = await fetch(`${API_URL}${url}`, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
        ...options.headers,
      },
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
      throw new Error(
        data.message || data.error || "Something went wrong."
      );
    }

    return data;
  }

  async function loadPageData() {
    if (!token) return;

    setLoading(true);
    setError("");

    try {
      const [departmentData, adminData] = await Promise.all([
        apiRequest("/departments/active"),
        apiRequest("/users/admin"),
      ]);

      setDepartments(departmentData);
      setAdmins(adminData);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadPageData();
  }, [token]);

  function handleChange(event) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  function resetForm() {
    setForm(emptyForm);
    setEditingId(null);
  }

  function startEdit(admin) {
    setEditingId(admin.id);
    setForm({
      fullName: admin.fullName || "",
      email: admin.email || "",
      password: "",
      departmentId: admin.departmentId
        ? String(admin.departmentId)
        : "",
    });

    setMessage("");
    setError("");

    window.scrollTo({
      top: 0,
      behavior: "smooth",
    });
  }

  async function handleSubmit(event) {
    event.preventDefault();

    setSaving(true);
    setMessage("");
    setError("");

    try {
      if (!form.departmentId) {
        throw new Error("Please select a department.");
      }

      const payload = {
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        departmentId: Number(form.departmentId),
      };

      let url = "/users/admin";
      let method = "POST";

      if (editingId) {
        url = `/users/admin/${editingId}`;
        method = "PUT";
      } else {
        if (!form.password || form.password.length < 8) {
          throw new Error(
            "Password must contain at least 8 characters."
          );
        }

        payload.password = form.password;
      }

      await apiRequest(url, {
        method,
        body: JSON.stringify(payload),
      });

      setMessage(
        editingId
          ? "Admin details updated successfully."
          : "Admin account created successfully."
      );

      resetForm();
      await loadPageData();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="admin-management-page">
      <div className="dashboard-header">
        <div>
          <h1>Admin Management</h1>
          <p>Create, update and assign Department Administrators.</p>
        </div>

        <div className="super-admin-badge">
          <ShieldCheck size={18} />
          SUPER ADMIN
        </div>
      </div>

      <div className="admin-management-form-card">
        <h2>
          {editingId ? <Pencil size={21} /> : <UserPlus size={21} />}
          {editingId ? "Edit Admin" : "Create New Admin"}
        </h2>

        <form onSubmit={handleSubmit}>
          <div className="admin-form-group">
            <label>Full Name</label>
            <input
              type="text"
              name="fullName"
              value={form.fullName}
              onChange={handleChange}
              placeholder="Enter full name"
              maxLength={100}
              required
            />
          </div>

          <div className="admin-form-group">
            <label>Email Address</label>
            <input
              type="email"
              name="email"
              value={form.email}
              onChange={handleChange}
              placeholder="Enter email address"
              maxLength={150}
              required
            />
          </div>

          {!editingId && (
            <div className="admin-form-group">
              <label>Password</label>
              <input
                type="password"
                name="password"
                value={form.password}
                onChange={handleChange}
                placeholder="Minimum 8 characters"
                minLength={8}
                required
              />
            </div>
          )}

          <div className="admin-form-group">
            <label>Assign Department</label>
            <select
              name="departmentId"
              value={form.departmentId}
              onChange={handleChange}
              required
              disabled={departments.length === 0}
            >
              <option value="">Select Department</option>

              {departments.map((department) => (
                <option
                  key={department.id}
                  value={department.id}
                >
                  {department.departmentName}
                </option>
              ))}
            </select>

            {departments.length === 0 && (
              <small>
                No active departments found. Create or activate a
                department first.
              </small>
            )}
          </div>

          <div className="admin-form-actions">
            <button
              type="submit"
              disabled={saving || departments.length === 0}
            >
              {editingId ? <Save size={18} /> : <UserPlus size={18} />}
              {saving
                ? "Saving..."
                : editingId
                  ? "Update Admin"
                  : "Create Admin"}
            </button>

            {editingId && (
              <button
                type="button"
                className="admin-cancel-button"
                onClick={resetForm}
                disabled={saving}
              >
                <X size={18} />
                Cancel
              </button>
            )}
          </div>
        </form>

        {message && <p className="admin-success">{message}</p>}
        {error && <p className="admin-error">{error}</p>}
      </div>

      <div className="admin-management-list-card">
        <div className="admin-list-header">
          <div>
            <h2>
              <Users size={22} />
              Registered Admins
            </h2>
            <p>Total Admins: {admins.length}</p>
          </div>

          <button
            type="button"
            onClick={loadPageData}
            disabled={loading}
            className="admin-refresh-button"
          >
            <RefreshCw size={17} />
            {loading ? "Loading..." : "Refresh"}
          </button>
        </div>

        {loading ? (
          <p>Loading Admin accounts...</p>
        ) : admins.length === 0 ? (
          <p>No Admin accounts found.</p>
        ) : (
          <div className="admin-table-wrapper">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Full Name</th>
                  <th>Email</th>
                  <th>Department</th>
                  <th>Role</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {admins.map((admin) => (
                  <tr key={admin.id}>
                    <td>{admin.id}</td>
                    <td>{admin.fullName}</td>
                    <td>{admin.email}</td>
                    <td>
                      {admin.departmentName || "Not Assigned"}
                    </td>
                    <td>
                      <span className="admin-role-badge">
                        {admin.role}
                      </span>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="admin-edit-button"
                        onClick={() => startEdit(admin)}
                      >
                        <Pencil size={15} />
                        Edit
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
