
import { useState, useEffect } from "react";
import {
  FileText,
  Clock,
  Activity,
  CheckCircle2,
  Plus,
  Building2,
  ArrowUpRight,
} from "lucide-react";

import StatCard from "../components/StatCard";
import api from "../services/api";

export default function Dashboard({ setActivePage, user }) {
  const [grievances, setGrievances] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let isMounted = true;

    async function loadGrievances() {
      try {
        setLoading(true);
        setError("");

        if (!user?.id) {
          throw new Error("Please login again.");
        }

        const data = await api.get(
          `/api/grievances/user/${user.id}`
        );

        if (isMounted) {
          setGrievances(
            Array.isArray(data) ? data : data ? [data] : []
          );
        }
      } catch (err) {
        if (isMounted) {
          setError(
            err.message || "Failed to load your grievances."
          );
        }
      } finally {
        if (isMounted) {
          setLoading(false);
        }
      }
    }

    loadGrievances();

    return () => {
      isMounted = false;
    };
  }, [user?.id]);

  const countStatus = (status) =>
    grievances.filter(
      (item) =>
        (item.status || "").toLowerCase() === status.toLowerCase()
    ).length;

  return (
    <>
      <section className="welcome-banner">
        <div>
          <span className="banner-tag">CITIZEN SERVICE PORTAL</span>
          <h1>Welcome to MANA PROBLEM</h1>
          <p>
            Your voice matters. Report public issues, access services
            and track your requests in one place.
          </p>

          <button
            className="banner-button"
            onClick={() => setActivePage("Submit Grievance")}
          >
            <Plus size={18} />
            Submit a Grievance
          </button>
        </div>

        <div className="banner-art">
          <Building2 size={100} strokeWidth={1.1} />
        </div>
      </section>

      {error && (
        <p className="tracking-not-found">{error}</p>
      )}

      <section className="stats-grid">
        <StatCard
          title="Total Grievances"
          value={loading ? "..." : grievances.length}
          note="Your submitted requests"
          icon={FileText}
          color="blue"
        />

        <StatCard
          title="Pending"
          value={loading ? "..." : countStatus("Submitted")}
          note="Awaiting action"
          icon={Clock}
          color="orange"
        />

        <StatCard
          title="In Progress"
          value={loading ? "..." : countStatus("In Progress")}
          note="Currently being addressed"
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

      <section className="panel">
        <div className="panel-heading">
          <div>
            <h3>Recent Grievances</h3>
            <p>Your latest database records.</p>
          </div>

          <button
            className="text-button"
            onClick={() => setActivePage("My Grievances")}
          >
            View All <ArrowUpRight size={16} />
          </button>
        </div>

        {loading ? (
          <p>Loading grievances...</p>
        ) : (
          <div className="table-scroll">
            <table className="grievance-table">
              <thead>
                <tr>
                  <th>Grievance</th>
                  <th>Department</th>
                  <th>Date</th>
                  <th>Status</th>
                </tr>
              </thead>

              <tbody>
                {[...grievances]
                  .sort(
                    (a, b) =>
                      new Date(b.createdAt) - new Date(a.createdAt)
                  )
                  .slice(0, 3)
                  .map((item) => (
                    <tr key={item.grievanceId || item.id}>
                      <td>
                        <strong>{item.problem}</strong>
                        <small>{item.grievanceId}</small>
                      </td>

                      <td>{item.department || "Not assigned"}</td>

                      <td>
                        {item.createdAt
                          ? new Date(item.createdAt).toLocaleDateString()
                          : "—"}
                      </td>

                      <td>{item.status}</td>
                    </tr>
                  ))}

                {grievances.length === 0 && (
                  <tr>
                    <td colSpan="4" className="empty-state">
                      No grievances found.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
