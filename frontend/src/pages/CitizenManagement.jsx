
import { useEffect, useState } from "react";
import { Users, RefreshCw, Search } from "lucide-react";
import '../css/CitizenManagement.css'

export default function CitizenManagement({ user }) {
  const [citizens, setCitizens] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  const token = user?.token;

  async function loadCitizens() {
    if (!token) return;

    setLoading(true);
    setError("");

    try {
      const response = await fetch(
        "http://localhost:8080/api/users/citizens",
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      if (!response.ok) {
        throw new Error("Unable to load citizens.");
      }

      const data = await response.json();
      setCitizens(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCitizens();
  }, [token]);

  const filteredCitizens = citizens.filter((citizen) =>
    `${citizen.fullName} ${citizen.email}`
      .toLowerCase()
      .includes(search.toLowerCase())
  );

  return (
    <div className="citizen-management-page">
      <div className="dashboard-header">
        <div>
          <h1>Citizen Management</h1>
          <p>View and manage registered citizen accounts.</p>
        </div>
        <span className="admin-role-badge">SUPER ADMIN</span>
      </div>

      <div className="citizen-summary-card">
        <Users size={28} />
        <div>
          <h2>{citizens.length}</h2>
          <p>Total Registered Citizens</p>
        </div>
      </div>

      <div className="citizen-list-card">
        <div className="citizen-list-header">
          <div>
            <h2>Registered Citizens</h2>
            <p>Citizen accounts registered in the platform</p>
          </div>

          <button onClick={loadCitizens} disabled={loading}>
            <RefreshCw size={16} />
            Refresh
          </button>
        </div>

        <div className="citizen-search">
          <Search size={18} />
          <input
            type="text"
            placeholder="Search by name or email..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>

        {error && <p className="admin-error">{error}</p>}

        {loading ? (
          <p>Loading citizens...</p>
        ) : (
          <div className="citizen-table-wrapper">
            <table className="citizen-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Full Name</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Registered Date</th>
                </tr>
              </thead>

              <tbody>
                {filteredCitizens.map((citizen) => (
                  <tr key={citizen.id}>
                    <td>{citizen.id}</td>
                    <td>{citizen.fullName}</td>
                    <td>{citizen.email}</td>
                    <td>
                      <span className="citizen-role">
                        {citizen.role}
                      </span>
                    </td>
                    <td>
                      {citizen.createdAt
                        ? new Date(citizen.createdAt).toLocaleDateString()
                        : "—"}
                    </td>
                  </tr>
                ))}

                {filteredCitizens.length === 0 && (
                  <tr>
                    <td colSpan="5">No citizens found.</td>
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
