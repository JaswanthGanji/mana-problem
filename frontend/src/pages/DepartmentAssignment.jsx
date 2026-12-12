
import { useEffect, useState } from "react";
import { UserRoundCog, RefreshCw, Link2, Unlink } from "lucide-react";
import "../css/DepartmentAssignment.css";

export default function DepartmentAssignment({ user }) {
  const [admins, setAdmins] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [adminId, setAdminId] = useState("");
  const [departmentId, setDepartmentId] = useState("");
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const token = user?.token;

  const headers = {
    Authorization: `Bearer ${token}`,
    "Content-Type": "application/json",
  };

  async function loadData() {
    if (!token) return;

    setLoading(true);
    setError("");

    try {
      const [adminResponse, departmentResponse] = await Promise.all([
        fetch("http://localhost:8080/api/users/admin", { headers }),
        fetch("http://localhost:8080/api/departments", { headers }),
      ]);

      if (!adminResponse.ok || !departmentResponse.ok) {
        throw new Error("Unable to load Admins or Departments.");
      }

      const adminData = await adminResponse.json();
      const departmentData = await departmentResponse.json();

      setAdmins(adminData);
      setDepartments(departmentData.filter((d) => d.active));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, [token]);

  async function handleAssign(e) {
    e.preventDefault();

    if (!adminId || !departmentId) {
      setError("Please select an Admin and a Department.");
      return;
    }

    setSaving(true);
    setError("");
    setMessage("");

    try {
      const response = await fetch(
        `http://localhost:8080/api/departments/assignments/${departmentId}/admin/${adminId}`,
        {
          method: "PUT",
          headers,
        }
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || "Assignment failed.");
      }

      setMessage(
        `${data.adminName} assigned to ${data.departmentName} successfully.`
      );
      await loadData();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  async function handleRemove() {
    if (!adminId) {
      setError("Please select an Admin first.");
      return;
    }

    if (!window.confirm("Remove this Admin's department assignment?")) {
      return;
    }

    setSaving(true);
    setError("");
    setMessage("");

    try {
      const response = await fetch(
        `http://localhost:8080/api/departments/assignments/admin/${adminId}`,
        {
          method: "DELETE",
          headers,
        }
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || "Unable to remove assignment.");
      }

      setMessage(data.message);
      await loadData();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="department-assignment-page">
      <div className="dashboard-header">
        <div>
          <h1>Department Admin Assignment</h1>
          <p>Assign an Admin to a government department.</p>
        </div>
        <span className="admin-role-badge">SUPER ADMIN</span>
      </div>

      <div className="assignment-card">
        <div className="assignment-heading">
          <UserRoundCog size={28} />
          <div>
            <h2>Assign Department Admin</h2>
            <p>Select an Admin and the department they will manage.</p>
          </div>
        </div>

        <form onSubmit={handleAssign}>
          <div className="assignment-form-group">
            <label>Select Admin</label>
            <select
              value={adminId}
              onChange={(e) => setAdminId(e.target.value)}
              required
            >
              <option value="">Choose an Admin</option>
              {admins.map((admin) => (
                <option key={admin.id} value={admin.id}>
                  {admin.fullName} — {admin.email}
                </option>
              ))}
            </select>
          </div>

          <div className="assignment-form-group">
            <label>Select Department</label>
            <select
              value={departmentId}
              onChange={(e) => setDepartmentId(e.target.value)}
              required
            >
              <option value="">Choose a Department</option>
              {departments.map((department) => (
                <option key={department.id} value={department.id}>
                  {department.departmentName}
                </option>
              ))}
            </select>
          </div>

          <div className="assignment-actions">
            <button type="submit" disabled={saving || loading}>
              <Link2 size={17} />
              {saving ? "Processing..." : "Assign Admin"}
            </button>

            <button
              type="button"
              className="assignment-remove-button"
              onClick={handleRemove}
              disabled={saving || loading || !adminId}
            >
              <Unlink size={17} />
              Remove Assignment
            </button>

            <button
              type="button"
              className="assignment-refresh-button"
              onClick={loadData}
              disabled={loading}
            >
              <RefreshCw size={17} />
              Refresh
            </button>
          </div>
        </form>

        <div className="assigned-admins-section">
  <h2>Current Department Assignments</h2>

  {admins.map((admin) => {
    const assignedDepartment = departments.find(
      (department) => department.id === admin.departmentId
    );

    return (
      <div className="assigned-admin-row" key={admin.id}>
        <div>
          <strong>{admin.fullName}</strong>
          <p>{admin.email}</p>
        </div>

        <span>
          {assignedDepartment
            ? assignedDepartment.departmentName
            : "Not Assigned"}
        </span>
      </div>
    );
  })}
</div>

        {message && <p className="admin-success">{message}</p>}
        {error && <p className="admin-error">{error}</p>}

        {loading && <p>Loading Admins and Departments...</p>}
      </div>
    </div>
  );
}
