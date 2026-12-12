
import { useCallback, useEffect, useMemo, useState } from "react";
import {
  ClipboardList,
  Search,
  RefreshCw,
  AlertCircle,
  CheckCircle2,
  Clock,
  XCircle,
  Filter,
  MapPin,
  CalendarDays,
  FileText,
} from "lucide-react";

import "../css/GrievanceOverview.css";

const API_URL = "http://localhost:8080/api/grievances";

export default function GrievanceOverview({ user }) {
  const [grievances, setGrievances] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [priorityFilter, setPriorityFilter] = useState("ALL");
  const [categoryFilter, setCategoryFilter] = useState("ALL");
  const [departmentFilter, setDepartmentFilter] = useState("ALL");
  const [districtFilter, setDistrictFilter] = useState("ALL");

  const fetchGrievances = useCallback(async () => {
    try {
      setLoading(true);
      setError("");

      if (!user?.token) {
        throw new Error("Authentication token not found. Please log in again.");
      }

      const response = await fetch(API_URL, {
        method: "GET",
        headers: {
          Authorization: `Bearer ${user.token}`,
          "Content-Type": "application/json",
        },
      });

      if (!response.ok) {
        if (response.status === 401 || response.status === 403) {
          throw new Error("Access denied. Please log in again with your Super Admin account.");
        }

        throw new Error(`Unable to load grievances. Server error: ${response.status}`);
      }

      const data = await response.json();

      if (!Array.isArray(data)) {
        throw new Error("Invalid grievance data received from server.");
      }

      setGrievances(data);
    } catch (err) {
      setError(err.message || "Unable to load grievances.");
    } finally {
      setLoading(false);
    }
  }, [user?.token]);

  useEffect(() => {
    fetchGrievances();
  }, [fetchGrievances]);

  const getUniqueValues = (field) => [
    ...new Set(
      grievances
        .map((item) => item[field])
        .filter((value) => value && String(value).trim())
    ),
  ].sort((a, b) => String(a).localeCompare(String(b)));

  const filteredGrievances = useMemo(() => {
    const query = search.trim().toLowerCase();

    return grievances.filter((item) => {
      const searchableText = [
        item.grievanceId,
        item.citizenName,
        item.problem,
        item.description,
        item.category,
        item.department,
        item.priority,
        item.status,
        item.district,
        item.mandal,
        item.village,
        item.address,
      ]
        .filter(Boolean)
        .join(" ")
        .toLowerCase();

      const matchesSearch = !query || searchableText.includes(query);
      const matchesStatus =
        statusFilter === "ALL" || item.status === statusFilter;
      const matchesPriority =
        priorityFilter === "ALL" || item.priority === priorityFilter;
      const matchesCategory =
        categoryFilter === "ALL" || item.category === categoryFilter;
      const matchesDepartment =
        departmentFilter === "ALL" || item.department === departmentFilter;
      const matchesDistrict =
        districtFilter === "ALL" || item.district === districtFilter;

      return (
        matchesSearch &&
        matchesStatus &&
        matchesPriority &&
        matchesCategory &&
        matchesDepartment &&
        matchesDistrict
      );
    });
  }, [
    grievances,
    search,
    statusFilter,
    priorityFilter,
    categoryFilter,
    departmentFilter,
    districtFilter,
  ]);

  const counts = useMemo(() => {
    return {
      total: grievances.length,
      submitted: grievances.filter((item) => item.status?.toLowerCase() === "submitted").length,
      inProgress: grievances.filter((item) => item.status?.toLowerCase() === "in progress").length,
      resolved: grievances.filter((item) => item.status?.toLowerCase() === "resolved").length,
      rejected: grievances.filter((item) => item.status?.toLowerCase() === "rejected").length,
    };
  }, [grievances]);

  const resetFilters = () => {
    setSearch("");
    setStatusFilter("ALL");
    setPriorityFilter("ALL");
    setCategoryFilter("ALL");
    setDepartmentFilter("ALL");
    setDistrictFilter("ALL");
  };

  const formatDate = (dateValue) => {
    if (!dateValue) return "—";

    const date = new Date(dateValue);

    if (Number.isNaN(date.getTime())) return "—";

    return date.toLocaleString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const getStatusClass = (status) => {
    const value = status?.toLowerCase().replace(/\s+/g, "-");

    if (value === "resolved") return "go-status-resolved";
    if (value === "rejected") return "go-status-rejected";
    if (value === "in-progress") return "go-status-progress";
    if (value === "submitted") return "go-status-submitted";

    return "go-status-default";
  };

  const getPriorityClass = (priority) => {
    const value = priority?.toLowerCase();

    if (value === "high" || value === "urgent" || value === "critical") {
      return "go-priority-high";
    }

    if (value === "medium") return "go-priority-medium";
    if (value === "low") return "go-priority-low";

    return "go-priority-default";
  };

  return (
    <main className="grievance-overview">
      <header className="go-header">
        <div>
          <div className="go-breadcrumb">
            <ClipboardList size={16} />
            <span>Administration</span>
            <span>/</span>
            <strong>Grievance Overview</strong>
          </div>

          <h1>Grievance Overview</h1>
          <p>Monitor and review grievances submitted across the platform.</p>
        </div>

        <button
          type="button"
          className="go-refresh-button"
          onClick={fetchGrievances}
          disabled={loading}
        >
          <RefreshCw size={16} className={loading ? "go-spinning" : ""} />
          Refresh
        </button>
      </header>

      {error && (
        <div className="go-error">
          <AlertCircle size={19} />
          <span>{error}</span>
          <button type="button" onClick={fetchGrievances}>
            Retry
          </button>
        </div>
      )}

      <section className="go-stats-grid">
        <article className="go-stat-card go-stat-total">
          <div className="go-stat-icon"><ClipboardList size={22} /></div>
          <div>
            <span>Total Grievances</span>
            <h2>{loading ? "..." : counts.total.toLocaleString("en-IN")}</h2>
          </div>
        </article>

        <article className="go-stat-card go-stat-submitted">
          <div className="go-stat-icon"><FileText size={22} /></div>
          <div>
            <span>Submitted</span>
            <h2>{loading ? "..." : counts.submitted.toLocaleString("en-IN")}</h2>
          </div>
        </article>

        <article className="go-stat-card go-stat-progress">
          <div className="go-stat-icon"><Clock size={22} /></div>
          <div>
            <span>In Progress</span>
            <h2>{loading ? "..." : counts.inProgress.toLocaleString("en-IN")}</h2>
          </div>
        </article>

        <article className="go-stat-card go-stat-resolved">
          <div className="go-stat-icon"><CheckCircle2 size={22} /></div>
          <div>
            <span>Resolved</span>
            <h2>{loading ? "..." : counts.resolved.toLocaleString("en-IN")}</h2>
          </div>
        </article>

        <article className="go-stat-card go-stat-rejected">
          <div className="go-stat-icon"><XCircle size={22} /></div>
          <div>
            <span>Rejected</span>
            <h2>{loading ? "..." : counts.rejected.toLocaleString("en-IN")}</h2>
          </div>
        </article>
      </section>

      <section className="go-content-card">
        <div className="go-table-heading">
          <div>
            <h2>All Grievances</h2>
            <p>Search, filter and review citizen grievance records.</p>
          </div>

          <span className="go-record-count">
            {filteredGrievances.length} of {grievances.length} records
          </span>
        </div>

        <div className="go-search-row">
          <div className="go-search-box">
            <Search size={18} />
            <input
              type="text"
              placeholder="Search ID, citizen, problem, department..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
          </div>

          <button
            type="button"
            className="go-reset-button"
            onClick={resetFilters}
          >
            <Filter size={16} />
            Clear Filters
          </button>
        </div>

        <div className="go-filters">
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="ALL">All Statuses</option>
            {getUniqueValues("status").map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>

          <select value={priorityFilter} onChange={(e) => setPriorityFilter(e.target.value)}>
            <option value="ALL">All Priorities</option>
            {getUniqueValues("priority").map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>

          <select value={categoryFilter} onChange={(e) => setCategoryFilter(e.target.value)}>
            <option value="ALL">All Categories</option>
            {getUniqueValues("category").map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>

          <select value={departmentFilter} onChange={(e) => setDepartmentFilter(e.target.value)}>
            <option value="ALL">All Departments</option>
            {getUniqueValues("department").map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>

          <select value={districtFilter} onChange={(e) => setDistrictFilter(e.target.value)}>
            <option value="ALL">All Districts</option>
            {getUniqueValues("district").map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>
        </div>

        <div className="go-table-wrapper">
          <table className="go-table">
            <thead>
              <tr>
                <th>Reference ID</th>
                <th>Citizen / Problem</th>
                <th>Category</th>
                <th>Department</th>
                <th>Priority</th>
                <th>Status</th>
                <th>Location</th>
                <th>Submitted On</th>
              </tr>
            </thead>

            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="8" className="go-empty">
                    <RefreshCw size={22} className="go-spinning" />
                    <span>Loading grievances...</span>
                  </td>
                </tr>
              ) : filteredGrievances.length === 0 ? (
                <tr>
                  <td colSpan="8" className="go-empty">
                    <ClipboardList size={30} />
                    <strong>No grievances found</strong>
                    <span>Try changing your search or filters.</span>
                  </td>
                </tr>
              ) : (
                filteredGrievances.map((item) => (
                  <tr key={item.id}>
                    <td>
                      <strong className="go-reference">
                        {item.grievanceId || `#${item.id}`}
                      </strong>
                    </td>

                    <td>
                      <div className="go-citizen-cell">
                        <strong>{item.citizenName || "Unknown Citizen"}</strong>
                        <span>{item.problem || item.description || "No description"}</span>
                      </div>
                    </td>

                    <td>{item.category || "—"}</td>
                    <td>{item.department || "—"}</td>

                    <td>
                      <span className={`go-priority ${getPriorityClass(item.priority)}`}>
                        {item.priority || "Not Set"}
                      </span>
                    </td>

                    <td>
                      <span className={`go-status ${getStatusClass(item.status)}`}>
                        {item.status || "Unknown"}
                      </span>
                    </td>

                    <td>
                      <div className="go-location-cell">
                        <MapPin size={14} />
                        <span>
                          {[item.village, item.mandal, item.district]
                            .filter(Boolean)
                            .join(", ") || item.address || "—"}
                        </span>
                      </div>
                    </td>

                    <td>
                      <div className="go-date-cell">
                        <CalendarDays size={14} />
                        {formatDate(item.createdAt)}
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </section>
    </main>
  );
}
