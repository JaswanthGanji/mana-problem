
import { useState, useEffect } from "react";
import {
  FileText,
  Search,
  RefreshCw,
  AlertCircle,
  Plus,
} from "lucide-react";

import '../css/AdminManagement.css'

const API_URL = "http://localhost:8080/api/grievances";

export default function MyGrievances({ user }) {
  const [grievances, setGrievances] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("All");

  async function loadGrievances() {
  try {
    setLoading(true);
    setError("");

    if (!user || !user.id || !user.token) {
      throw new Error("Please login again.");
    }

    const response = await fetch(
      `${API_URL}/user/${user.id}`,
      {
        method: "GET",
        headers: {
          "Authorization": `Bearer ${user.token}`,
          "Content-Type": "application/json",
        },
      }
    );

    if (response.status === 401) {
      throw new Error("Session expired. Please login again.");
    }

    if (!response.ok) {
      throw new Error("Unable to load your grievances.");
    }

    const data = await response.json();
    setGrievances(Array.isArray(data) ? data : [data]);

  } catch (err) {
    setError(err.message || "Backend connection failed.");
  } finally {
    setLoading(false);
  }
}

useEffect(() => {
  loadGrievances();
}, [user]);

  const filteredGrievances = grievances.filter((item) => {
    const searchText = search.toLowerCase();

    const matchesSearch =
      (item.grievanceId || "").toLowerCase().includes(searchText) ||
      (item.problem || "").toLowerCase().includes(searchText) ||
      (item.department || "").toLowerCase().includes(searchText);

    const matchesFilter =
      filter === "All" ||
      (item.status || "").toLowerCase() === filter.toLowerCase();

    return matchesSearch && matchesFilter;
  });

  function formatDate(date) {
    if (!date) return "—";
    return new Date(date).toLocaleDateString("en-IN");
  }

  return (
    <div className="my-grievances-page">

      <div className="page-intro">
        <h3>My Grievances</h3>
        <p>
          View and track the grievances submitted through MANA PROBLEM.
        </p>
      </div>

      <div className="panel page-panel">

        <div className="panel-heading">
          <div>
            <h3>
              <FileText size={20} />
              My Submitted Grievances
            </h3>
            <p>
              Total records: {grievances.length}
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

        <div className="table-tools">

          <div className="table-search">
            <Search size={17} />
            <input
              type="text"
              placeholder="Search reference ID or problem..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
          </div>

          <select
            value={filter}
            onChange={(event) => setFilter(event.target.value)}
          >
            <option value="All">All Statuses</option>
            <option value="Submitted">Submitted</option>
            <option value="Under Review">Under Review</option>
            <option value="In Progress">In Progress</option>
            <option value="Resolved">Resolved</option>
            <option value="Rejected">Rejected</option>
          </select>

        </div>

        {error && (
          <div className="tracking-not-found">
            <AlertCircle size={20} />
            {error}
          </div>
        )}

        {loading ? (
          <p>Loading your grievances...</p>
        ) : (

          <div className="table-scroll">
            <table className="grievance-table">

              <thead>
                <tr>
                  <th>Reference ID</th>
                  <th>Problem</th>
                  <th>Department</th>
                  <th>Submitted Date</th>
                  <th>Status</th>
                </tr>
              </thead>

              <tbody>

                {filteredGrievances.map((item, index) => (
                  <tr key={item.grievanceId || item.id || index}>

                    <td>
                      <strong>
                        {item.grievanceId || item.id || "—"}
                      </strong>
                    </td>

                    <td>{item.problem || "—"}</td>

                    <td>{item.department || "Not assigned"}</td>

                    <td>{formatDate(item.createdAt)}</td>

                    <td>
                      <span
                        className={`status ${
                          item.status === "Resolved"
                            ? "resolved"
                            : item.status === "In Progress"
                            ? "progress"
                            : "submitted"
                        }`}
                      >
                        {item.status || "Unknown"}
                      </span>
                    </td>

                  </tr>
                ))}

                {filteredGrievances.length === 0 && (
                  <tr>
                    <td colSpan="5" className="empty-state">
                      No grievances found.
                    </td>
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
