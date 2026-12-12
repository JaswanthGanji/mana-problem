
import { useEffect, useState } from "react";
import {
  Users,
  ShieldCheck,
  FileText,
  Building2,
  UserPlus,
  Settings,
  Activity,
  ArrowUpRight,
  LayoutDashboard,
  ClipboardList,
  UserRoundCog,
  RefreshCw,
  TrendingUp,
} from "lucide-react";

import "../css/SuperAdmin.css";

const modules = [
  {
    title: "Admin Management",
    description: "Create and manage platform administrators.",
    icon: UserPlus,
    page: "Admin Management",
    color: "purple",
  },
  {
    title: "Citizen Management",
    description: "View and manage registered citizen accounts.",
    icon: Users,
    page: "Citizen Management",
    color: "blue",
  },
  {
    title: "Department Management",
    description: "Manage government departments and services.",
    icon: Building2,
    page: "Department Management",
    color: "green",
  },
  {
    title: "Grievance Overview",
    description: "Monitor grievances across the platform.",
    icon: ClipboardList,
    page: "Grievance Overview",
    color: "orange",
  },
  {
    title: "System Activity",
    description: "Review platform activity and operations.",
    icon: Activity,
    page: "System Activity",
    color: "cyan",
  },
  {
    title: "System Settings",
    description: "Manage platform configuration.",
    icon: Settings,
    page: "System Settings",
    color: "gray",
  },
];

export default function SuperAdminDashboard({ user, setActivePage }) {
  const [stats, setStats] = useState({
    totalCitizens: 0,
    totalAdmins: 0,
    totalGrievances: 0,
    totalDepartments: 0,
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const fetchStats = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await fetch(
        "http://localhost:8080/api/super-admin/dashboard/stats",
        {
          method: "GET",
          headers: {
            Authorization: `Bearer ${user?.token}`,
            "Content-Type": "application/json",
          },
        }
      );

      if (!response.ok) {
        throw new Error(
          response.status === 401 || response.status === 403
            ? "Access denied. Please log in again with Super Admin account."
            : "Unable to load dashboard statistics."
        );
      }

      const data = await response.json();

      setStats({
        totalCitizens: data.totalCitizens ?? 0,
        totalAdmins: data.totalAdmins ?? 0,
        totalGrievances: data.totalGrievances ?? 0,
        totalDepartments: data.totalDepartments ?? 0,
      });
    } catch (err) {
      setError(err.message || "Something went wrong.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchStats();
  }, [user?.token]);

  const statCards = [
    {
      title: "Total Citizens",
      value: stats.totalCitizens,
      description: "Registered citizen accounts",
      icon: Users,
      color: "blue",
    },
    {
      title: "Total Admins",
      value: stats.totalAdmins,
      description: "Platform administrators",
      icon: ShieldCheck,
      color: "purple",
    },
    {
      title: "Total Grievances",
      value: stats.totalGrievances,
      description: "All submitted grievances",
      icon: FileText,
      color: "orange",
    },
    {
      title: "Departments",
      value: stats.totalDepartments,
      description: "Departments in submitted grievances",
      icon: Building2,
      color: "green",
    },
  ];

  return (
    <main className="super-admin-dashboard">

      <header className="sa-header">
        <div>
          <div className="sa-breadcrumb">
            <LayoutDashboard size={15} />
            <span>Administration</span>
            <span>/</span>
            <strong>Overview</strong>
          </div>
          <h1>Super Admin Dashboard</h1>
          <p>Central control and monitoring for MANA PROBLEM.</p>
        </div>

        <button
          className="sa-refresh-button"
          onClick={fetchStats}
          disabled={loading}
        >
          <RefreshCw size={16} className={loading ? "sa-spinning" : ""} />
          Refresh
        </button>
      </header>

      <section className="sa-hero">
        <div className="sa-hero-text">
          <span className="sa-hero-label">
            <ShieldCheck size={15} />
            SUPER ADMINISTRATOR
          </span>

          <h2>
            Welcome back, {user?.fullName || "Super Admin"}
          </h2>

          <p>
            Manage citizens, administrators, departments and public
            grievances from your central administration workspace.
          </p>
        </div>

        <div className="sa-hero-visual">
          <div className="sa-hero-circle sa-circle-one"></div>
          <div className="sa-hero-circle sa-circle-two"></div>
          <ShieldCheck size={82} strokeWidth={1.2} />
        </div>
      </section>

      <section className="sa-section">
        <div className="sa-section-title">
          <div>
            <span className="sa-section-kicker">PLATFORM INSIGHTS</span>
            <h2>Platform Statistics</h2>
            <p>Live overview of registered platform records.</p>
          </div>

          <span className="sa-live-status">
            <span></span>
            Live data
          </span>
        </div>

        {error && (
          <div className="sa-error">
            {error}
          </div>
        )}

        <div className="sa-stats-grid">
          {statCards.map((stat) => {
            const Icon = stat.icon;

            return (
              <article className="sa-stat-card" key={stat.title}>
                <div className={`sa-stat-icon ${stat.color}`}>
                  <Icon size={23} />
                </div>

                <div className="sa-stat-content">
                  <span>{stat.title}</span>
                  <h3>
                    {loading ? "..." : stat.value.toLocaleString("en-IN")}
                  </h3>
                  <p>{stat.description}</p>
                </div>

                <TrendingUp className="sa-stat-trend" size={18} />
              </article>
            );
          })}
        </div>
      </section>

      <section className="sa-section sa-management-section">
        <div className="sa-section-title">
          <div>
            <span className="sa-section-kicker">CONTROL CENTER</span>
            <h2>Platform Management</h2>
            <p>Choose a module to manage platform operations.</p>
          </div>
        </div>

        <div className="sa-management-grid">
          {modules.map((module) => {
            const Icon = module.icon;

            return (
              <button
                type="button"
                className="sa-module-card"
                key={module.title}
                onClick={() => setActivePage(module.page)}
              >
                <div className={`sa-module-icon ${module.color}`}>
                  <Icon size={23} />
                </div>

                <div className="sa-module-content">
                  <h3>{module.title}</h3>
                  <p>{module.description}</p>
                </div>

                <ArrowUpRight
                  className="sa-module-arrow"
                  size={19}
                />
              </button>
            );
          })}
        </div>
      </section>

      <footer className="sa-footer">
        <div className="sa-footer-icon">
          <UserRoundCog size={21} />
        </div>
        <div>
          <strong>Secure Administration Workspace</strong>
          <p>
            You are signed in with Super Admin privileges.
            All administrative access is protected.
          </p>
        </div>
        <ShieldCheck className="sa-footer-shield" size={25} />
      </footer>

    </main>
  );
}
