
import { useState, useEffect } from "react";
import {
  FileText,
  Clock,
  Activity,
  CheckCircle2,
  Search,
  RefreshCw,
  AlertCircle,
} from "lucide-react";

import StatCard from "../components/StatCard";

// Centralized configuration
const API_URL = "http://localhost:8080/api/grievances";

const GRIEVANCE_STATUSES = [
  "Submitted",
  "Under Review",
  "In Progress",
  "Resolved",
  "Rejected",
];

export default function AdminDashboard({ user }) {
  const [grievances, setGrievances] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("All");

  // Status update states
  const [statusDrafts, setStatusDrafts] = useState({});
  const [updatingId, setUpdatingId] = useState(null);
  const [updateMessage, setUpdateMessage] = useState("");

  // Load department grievances
  async function loadGrievances() {
    try {
      setLoading(true);
      setError("");
      setUpdateMessage("");

      if (!user?.token) {
        throw new Error("Please login again.");
      }

      const response = await fetch(API_URL, {
        method: "GET",
        headers: {
          Authorization: `Bearer ${user.token}`,
          "Content-Type": "application/json",
        },
      });

      if (response.status === 401) {
        throw new Error("Session expired. Please login again.");
      }

      if (response.status === 403) {
        throw new Error(
          "You do not have permission to view these grievances."
        );
      }

      if (!response.ok) {
        throw new Error("Unable to load department grievances.");
      }

      const data = await response.json();

      setGrievances(Array.isArray(data) ? data : []);
      setStatusDrafts({});
    } catch (err) {
      setGrievances([]);
      setError(err.message || "Backend connection failed.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadGrievances();
  }, [user?.token]);

  // Handle selected status
  function handleStatusChange(id, status) {
    setStatusDrafts((previous) => ({
      ...previous,
      [id]: status,
    }));

    setUpdateMessage("");
    setError("");
  }

  // Update grievance status
  async function updateGrievanceStatus(item) {
    const newStatus = statusDrafts[item.id] ?? item.status;

    if (!item.id) {
      setError("Grievance ID is missing.");
      return;
    }

    if (newStatus === item.status) {
      return;
    }

    try {
      setUpdatingId(item.id);
      setError("");
      setUpdateMessage("");

      const response = await fetch(
        `${API_URL}/${item.id}/status?status=${encodeURIComponent(
          newStatus
        )}`,
        {
          method: "PATCH",
          headers: {
            Authorization: `Bearer ${user.token}`,
            "Content-Type": "application/json",
          },
        }
      );

      if (response.status === 401) {
        throw new Error("Session expired. Please login again.");
      }

      if (response.status === 403) {
        throw new Error(
          "You do not have permission to update this grievance."
        );
      }

      if (!response.ok) {
        const message = await response.text();
        throw new Error(
          message || "Unable to update grievance status."
        );
      }

      const updatedGrievance = await response.json();

      setGrievances((previous) =>
        previous.map((grievance) =>
          grievance.id === item.id
            ? { ...grievance, ...updatedGrievance }
            : grievance
        )
      );

      setStatusDrafts((previous) => {
        const updated = { ...previous };
        delete updated[item.id];
        return updated;
      });

      setUpdateMessage(
        `Status updated successfully for ${item.grievanceId || item.id}.`
      );
    } catch (err) {
      setError(err.message || "Status update failed.");
    } finally {
      setUpdatingId(null);
    }
  }

  // Statistics
  const countStatus = (status) =>
    grievances.filter(
      (item) =>
        (item.status || "").toLowerCase() === status.toLowerCase()
    ).length;

  // Search and filter
  const filteredGrievances = grievances.filter((item) => {
    const searchText = search.trim().toLowerCase();

    const matchesSearch =
      (item.grievanceId || "").toLowerCase().includes(searchText) ||
      (item.citizenName || "").toLowerCase().includes(searchText) ||
      (item.problem || "").toLowerCase().includes(searchText);

    const matchesFilter =
      filter === "All" ||
      (item.status || "").toLowerCase() === filter.toLowerCase();

    return matchesSearch && matchesFilter;
  });

  // Format date
  function formatDate(date) {
    if (!date) return "—";

    return new Date(date).toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric",
    });
  }

  // Status styling
  function getStatusClass(status) {
    switch ((status || "").toLowerCase()) {
      case "resolved":
        return "resolved";
      case "in progress":
        return "progress";
      case "under review":
        return "review";
      case "rejected":
        return "rejected";
      default:
        return "submitted";
    }
  }

  return (
    <div className="admin-dashboard">

      {/* PAGE HEADER */}

      <div className="page-intro">
        <div>
          <h3>Department Administration Dashboard</h3>
          <p>
            Monitor and manage grievances assigned to your department.
          </p>
        </div>
      </div>

      {/* ERROR MESSAGE */}

      {error && (
        <div className="tracking-not-found">
          <AlertCircle size={20} />
          <span>{error}</span>
        </div>
      )}

      {/* SUCCESS MESSAGE */}

      {updateMessage && (
        <div className="success-message">
          <CheckCircle2 size={18} />
          <span>{updateMessage}</span>
        </div>
      )}

      {/* STATISTICS */}

      <section className="stats-grid">

        <StatCard
          title="Total Grievances"
          value={loading ? "..." : grievances.length}
          note="Your department records"
          icon={FileText}
          color="blue"
        />

        <StatCard
          title="Submitted"
          value={loading ? "..." : countStatus("Submitted")}
          note="Awaiting review"
          icon={Clock}
          color="orange"
        />

        <StatCard
          title="In Progress"
          value={loading ? "..." : countStatus("In Progress")}
          note="Currently processing"
          icon={Activity}
          color="purple"
        />

        <StatCard
          title="Resolved"
          value={loading ? "..." : countStatus("Resolved")}
          note="Successfully completed"
          icon={CheckCircle2}
          color="green"
        />

      </section>

      {/* DEPARTMENT GRIEVANCE TABLE */}

      <section className="panel page-panel">

        <div className="panel-heading">
          <div>
            <h3>Department Grievances</h3>
            <p>
              Grievances assigned to your department.
            </p>
          </div>

          <button
            className="primary-button"
            onClick={loadGrievances}
            disabled={loading}
          >
            <RefreshCw size={16} />
            {loading ? "Loading..." : "Refresh"}
          </button>
        </div>

        {/* SEARCH AND FILTER */}

        <div className="table-tools">

          <div className="table-search">
            <Search size={17} />

            <input
              type="text"
              placeholder="Search reference ID, citizen or problem..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
          </div>

          <select
            value={filter}
            onChange={(event) => setFilter(event.target.value)}
          >
            <option value="All">All Statuses</option>

            {GRIEVANCE_STATUSES.map((status) => (
              <option key={status} value={status}>
                {status}
              </option>
            ))}
          </select>

        </div>

        {/* TABLE */}

        {loading ? (
          <p>Loading department grievances...</p>
        ) : (

          <div className="table-scroll">
            <table className="grievance-table">

              <thead>
                <tr>
                  <th>Reference ID</th>
                  <th>Citizen Name</th>
                  <th>Problem</th>
                  <th>Department</th>
                  <th>Date</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>

                {filteredGrievances.map((item, index) => {

                  const selectedStatus =
                    statusDrafts[item.id] ?? item.status ?? "Submitted";

                  const isUpdating = updatingId === item.id;

                  return (
                    <tr key={item.grievanceId || item.id || index}>

                      <td>
                        <strong>
                          {item.grievanceId || item.id || "—"}
                        </strong>
                      </td>

                      <td>{item.citizenName || "—"}</td>

                      <td>{item.problem || "—"}</td>

                      <td>{item.department || "—"}</td>

                      <td>{formatDate(item.createdAt)}</td>

                      <td>
                        <span
                          className={`status ${getStatusClass(item.status)}`}
                        >
                          {item.status || "Unknown"}
                        </span>
                      </td>

                      <td>
                        <div className="status-update-actions">

                          <select
                            value={selectedStatus}
                            onChange={(event) =>
                              handleStatusChange(
                                item.id,
                                event.target.value
                              )
                            }
                            disabled={isUpdating || !item.id}
                          >
                            {GRIEVANCE_STATUSES.map((status) => (
                              <option key={status} value={status}>
                                {status}
                              </option>
                            ))}
                          </select>

                          <button
                            type="button"
                            className="primary-button"
                            onClick={() =>
                              updateGrievanceStatus(item)
                            }
                            disabled={
                              isUpdating ||
                              selectedStatus === item.status
                            }
                          >
                            {isUpdating ? "Updating..." : "Update"}
                          </button>

                        </div>
                      </td>

                    </tr>
                  );
                })}

                {filteredGrievances.length === 0 && (
                  <tr>
                    <td colSpan="7" className="empty-state">
                      No department grievances found.
                    </td>
                  </tr>
                )}

              </tbody>

            </table>
          </div>

        )}

      </section>

    </div>
  );
}
