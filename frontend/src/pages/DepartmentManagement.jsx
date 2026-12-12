
import { useEffect, useState } from "react";
import {
  Building2,
  Plus,
  RefreshCw,
  Pencil,
  Trash2,
  X,
} from "lucide-react";
import "../css/DepartmentManagement.css";

export default function DepartmentManagement({ user }) {
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [editingId, setEditingId] = useState(null);

  const [form, setForm] = useState({
    departmentName: "",
    description: "",
  });

  const token = user?.token;
  const API = "http://localhost:8080/api/departments";

  async function loadDepartments() {
    if (!token) return;

    setLoading(true);
    setError("");

    try {
      const response = await fetch(API, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!response.ok) {
        throw new Error("Unable to load departments.");
      }

      setDepartments(await response.json());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadDepartments();
  }, [token]);

  function handleChange(e) {
    setForm({
      ...form,
      [e.target.name]: e.target.value,
    });
  }

  function resetForm() {
    setForm({
      departmentName: "",
      description: "",
    });
    setEditingId(null);
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setError("");
    setMessage("");

    try {
      const response = await fetch(
        editingId ? `${API}/${editingId}` : API,
        {
          method: editingId ? "PUT" : "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
          body: JSON.stringify({
            ...form,
            active: true,
          }),
        }
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || "Unable to save department.");
      }

      setMessage(
        editingId
          ? "Department updated successfully."
          : "Department created successfully."
      );

      resetForm();
      await loadDepartments();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  function handleEdit(department) {
    setEditingId(department.id);
    setForm({
      departmentName: department.departmentName,
      description: department.description || "",
    });
    setMessage("");
    setError("");
  }

  async function handleDelete(id) {
    if (!window.confirm("Are you sure you want to delete this department?")) {
      return;
    }

    setError("");
    setMessage("");

    try {
      const response = await fetch(`${API}/${id}`, {
        method: "DELETE",
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || "Unable to delete department.");
      }

      setMessage("Department deleted successfully.");
      await loadDepartments();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="department-management-page">
      <div className="dashboard-header">
        <div>
          <h1>Department Management</h1>
          <p>Create and manage government departments.</p>
        </div>
        <span className="admin-role-badge">SUPER ADMIN</span>
      </div>

      <div className="department-summary-card">
        <Building2 size={28} />
        <div>
          <h2>{departments.length}</h2>
          <p>Total Departments</p>
        </div>
      </div>

      <div className="department-form-card">
        <h2>{editingId ? "Edit Department" : "Add New Department"}</h2>

        <form onSubmit={handleSubmit}>
          <div className="department-form-group">
            <label>Department Name</label>
            <input
              type="text"
              name="departmentName"
              value={form.departmentName}
              onChange={handleChange}
              placeholder="Enter department name"
              required
            />
          </div>

          <div className="department-form-group">
            <label>Description</label>
            <textarea
              name="description"
              value={form.description}
              onChange={handleChange}
              placeholder="Enter department description"
              rows="3"
            />
          </div>

          <div className="department-form-actions">
            <button type="submit" disabled={saving}>
              <Plus size={17} />
              {saving
                ? "Saving..."
                : editingId
                ? "Update Department"
                : "Add Department"}
            </button>

            {editingId && (
              <button
                type="button"
                className="department-cancel-button"
                onClick={resetForm}
              >
                <X size={17} />
                Cancel
              </button>
            )}
          </div>
        </form>

        {message && <p className="admin-success">{message}</p>}
        {error && <p className="admin-error">{error}</p>}
      </div>

      <div className="department-list-card">
        <div className="department-list-header">
          <div>
            <h2>Government Departments</h2>
            <p>Manage departments registered in the platform.</p>
          </div>

          <button onClick={loadDepartments} disabled={loading}>
            <RefreshCw size={16} />
            Refresh
          </button>
        </div>

        {loading ? (
          <p>Loading departments...</p>
        ) : (
          <div className="department-table-wrapper">
            <table className="department-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Department Name</th>
                  <th>Description</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {departments.map((department) => (
                  <tr key={department.id}>
                    <td>{department.id}</td>
                    <td>{department.departmentName}</td>
                    <td>{department.description || "—"}</td>
                    <td>
                      <span className="department-active">
                        {department.active ? "Active" : "Inactive"}
                      </span>
                    </td>
                    <td>
                      <div className="department-actions">
                        <button
                          type="button"
                          title="Edit"
                          onClick={() => handleEdit(department)}
                        >
                          <Pencil size={16} />
                        </button>

                        <button
                          type="button"
                          title="Delete"
                          className="department-delete-button"
                          onClick={() => handleDelete(department.id)}
                        >
                          <Trash2 size={16} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}

                {departments.length === 0 && (
                  <tr>
                    <td colSpan="5">No departments added yet.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
