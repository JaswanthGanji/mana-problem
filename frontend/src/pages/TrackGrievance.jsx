
import { useState } from "react";
import {
  Search,
  FileText,
  CheckCircle2,
  Clock,
  UserCheck,
  AlertCircle,
} from "lucide-react";

export default function TrackGrievance() {
  const [reference, setReference] = useState("");
  const [result, setResult] = useState(null);
  const [searched, setSearched] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function handleSearch(event) {
    event.preventDefault();

    const trackingId = reference.trim();

    if (!trackingId) return;

    setLoading(true);
    setError("");
    setResult(null);
    setSearched(false);

    try {
      const response = await fetch(
        `http://localhost:8080/api/grievances/tracking/${encodeURIComponent(trackingId)}`
      );

      if (response.status === 404) {
        setResult(null);
        setSearched(true);
        return;
      }

      if (!response.ok) {
        throw new Error("Unable to track grievance. Please try again.");
      }

      const data = await response.json();

      setResult(data);
      setSearched(true);
    } catch (err) {
      setError(
        err.message || "Backend connection failed. Please try again."
      );
    } finally {
      setLoading(false);
    }
  }

  const formatDate = (date) => {
    if (!date) return "Date not available";

    return new Date(date).toLocaleString();
  };

  return (
    <div className="tracking-page">
      <div className="page-intro">
        <h3>Track Your Grievance</h3>
        <p>
          Enter your grievance reference number to view its current status.
        </p>
      </div>

      <div className="tracking-search panel">
        <form onSubmit={handleSearch}>
          <label>Grievance Reference Number</label>

          <div className="tracking-input">
            <input
              value={reference}
              onChange={(event) => setReference(event.target.value)}
              placeholder="Example: MP-12345678"
              required
            />

            <button
              className="primary-button"
              type="submit"
              disabled={loading}
            >
              <Search size={17} />
              {loading ? "Searching..." : "Track"}
            </button>
          </div>
        </form>
      </div>

      {error && (
        <div className="tracking-not-found">
          <AlertCircle size={22} />
          <div>
            <strong>Something went wrong</strong>
            <p>{error}</p>
          </div>
        </div>
      )}

      {searched && !result && !error && (
        <div className="tracking-not-found">
          <AlertCircle size={22} />
          <div>
            <strong>Grievance not found</strong>
            <p>
              Please check your reference number and try again.
            </p>
          </div>
        </div>
      )}

      {result && (
        <div className="tracking-result panel">
          <div className="tracking-result-header">
            <div>
              <span className="tracking-label">
                GRIEVANCE DETAILS
              </span>

              <h3>{result.problem}</h3>

              <p>Reference: {result.grievanceId}</p>
            </div>

            <span
              className={`status ${(result.status || "submitted").toLowerCase()}`}
            >
              {result.status}
            </span>
          </div>

          <div className="tracking-details-grid">
            <div>
              <span>Citizen Name</span>
              <strong>{result.citizenName}</strong>
            </div>

            <div>
              <span>Category</span>
              <strong>{result.category || "Not specified"}</strong>
            </div>

            <div>
              <span>Priority</span>
              <strong>{result.priority || "Medium"}</strong>
            </div>

            <div>
              <span>Department</span>
              <strong>{result.department || "Not assigned"}</strong>
            </div>

            <div>
              <span>Location</span>
              <strong>
                {[
                  result.village,
                  result.mandal,
                  result.district,
                ]
                  .filter(Boolean)
                  .join(", ") || result.address || "Not specified"}
              </strong>
            </div>

            <div>
              <span>Submitted Date</span>
              <strong>{formatDate(result.createdAt)}</strong>
            </div>
          </div>

          <div className="form-divider" />

          <h3 className="timeline-heading">
            Application Timeline
          </h3>

          <div className="timeline">
            <div className="timeline-item completed">
              <div className="timeline-marker">
                <CheckCircle2 size={19} />
              </div>

              <div>
                <strong>Grievance Submitted</strong>
                <p>
                  Your grievance has been saved successfully.
                </p>
                <small>{formatDate(result.createdAt)}</small>
              </div>
            </div>

            <div className="timeline-item">
              <div className="timeline-marker">
                <UserCheck size={19} />
              </div>

              <div>
                <strong>Department Review</strong>
                <p>
                  {result.status === "Under Review"
                    ? "Your grievance is under department review."
                    : "Waiting for department review."}
                </p>
                <small>
                  {result.status === "Under Review"
                    ? "Status updated"
                    : "Pending"}
                </small>
              </div>
            </div>

            <div className="timeline-item">
              <div className="timeline-marker">
                <Clock size={19} />
              </div>

              <div>
                <strong>Action in Progress</strong>
                <p>
                  Department action details will appear here.
                </p>
                <small>Awaiting update</small>
              </div>
            </div>

            <div className="timeline-item">
              <div className="timeline-marker">
                <FileText size={19} />
              </div>

              <div>
                <strong>Resolution</strong>
                <p>
                  Resolution information will appear here.
                </p>
                <small>Awaiting resolution</small>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
