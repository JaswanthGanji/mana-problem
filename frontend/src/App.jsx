
import { useState } from "react";
import "./App.css";

import Sidebar from "./components/Sidebar";
import Navbar from "./components/Navbar";

import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import AdminDashboard from "./pages/AdminDashboard";
import MyGrievances from "./pages/MyGrievances";
import PublicServices from "./pages/PublicServices";
import AIAssistant from "./pages/AIAssistant";
import SubmitGrievance from "./pages/SubmitGrievance";
import TrackGrievance from "./pages/TrackGrievance";
import Register from "./pages/Register";

import SuperAdminDashboard from "./pages/SuperAdminDashboard";
import AdminManagement from "./pages/AdminManagement";
import CitizenManagement from "./pages/CitizenManagement";
import DepartmentManagement from "./pages/DepartmentManagement";
import DepartmentAssignment from "./pages/DepartmentAssignment";
import GrievanceOverview from "./pages/GrievanceOverview";
import Notifications from "./pages/Notifications";

function App() {
  const [user, setUser] = useState(() => {
    const savedUser =
      localStorage.getItem("manaUser") ||
      sessionStorage.getItem("manaUser");

    try {
      return savedUser ? JSON.parse(savedUser) : null;
    } catch {
      localStorage.removeItem("manaUser");
      sessionStorage.removeItem("manaUser");
      return null;
    }
  });

  const [activePage, setActivePage] = useState("Dashboard");
  const [menuOpen, setMenuOpen] = useState(false);
  const [authPage, setAuthPage] = useState("login");

  // Login
  function handleLogin(loggedInUser) {
    console.log("Logged in user role:", loggedInUser?.role);

    setUser(loggedInUser);

    if (loggedInUser?.role === "SUPER_ADMIN") {
      setActivePage("Super Admin Dashboard");
    } else if (loggedInUser?.role === "ADMIN") {
      setActivePage("Admin Dashboard");
    } else {
      setActivePage("Dashboard");
    }
  }

  // Logout
  function handleLogout() {
    localStorage.removeItem("manaUser");
    sessionStorage.removeItem("manaUser");

    setUser(null);
    setActivePage("Dashboard");
    setAuthPage("login");
  }

  // Access restricted page
  function renderAccessDenied() {
    return (
      <section className="panel">
        <h2>Access Restricted</h2>
        <p>
          You do not have permission to access this page
          with your current account.
        </p>
      </section>
    );
  }

  // Role-based page rendering
  function renderPage() {
    switch (activePage) {

      // Citizen / Admin / Super Admin landing page
      case "Dashboard":

        if (user?.role === "SUPER_ADMIN") {
          return (
            <SuperAdminDashboard
              user={user}
              setActivePage={setActivePage}
            />
          );
        }

        if (user?.role === "ADMIN") {
          return <AdminDashboard user={user} />;
        }

        return (
          <Dashboard
            setActivePage={setActivePage}
            user={user}
          />
        );

      // Super Admin Dashboard
      case "Super Admin Dashboard":

        return user?.role === "SUPER_ADMIN"
          ? (
              <SuperAdminDashboard
                user={user}
                setActivePage={setActivePage}
              />
            )
          : renderAccessDenied();

      // Admin Dashboard
      case "Admin Dashboard":

        return user?.role === "ADMIN"
          ? <AdminDashboard user={user} />
          : renderAccessDenied();

      // Admin Management
      case "Admin Management":

        return user?.role === "SUPER_ADMIN"
          ? <AdminManagement user={user} />
          : renderAccessDenied();

      // Citizen Management
      case "Citizen Management":

        return user?.role === "SUPER_ADMIN"
          ? <CitizenManagement user={user} />
          : renderAccessDenied();

      // Department Management
      case "Department Management":

        return user?.role === "SUPER_ADMIN"
          ? <DepartmentManagement user={user} />
          : renderAccessDenied();

      // Department Assignment
      case "Department Assignment":

        return user?.role === "SUPER_ADMIN"
          ? <DepartmentAssignment user={user} />
          : renderAccessDenied();

      // Grievance Overview
      case "Grievance Overview":

        return user?.role === "SUPER_ADMIN"
          ? <GrievanceOverview user={user} />
          : renderAccessDenied();

      // Notifications
      case "Notifications":

        return user?.role === "CITIZEN"
          ? <Notifications user={user} />
          : renderAccessDenied();

      // Citizen Pages
      case "My Grievances":

        return user?.role === "CITIZEN"
          ? <MyGrievances user={user} />
          : renderAccessDenied();

      case "Submit Grievance":

        return user?.role === "CITIZEN"
          ? <SubmitGrievance user={user} />
          : renderAccessDenied();

      case "Track Grievance":

        return user?.role === "CITIZEN"
          ? <TrackGrievance />
          : renderAccessDenied();

    case "Public Services":
  return user?.role === "CITIZEN"
    ? <PublicServices setActivePage={setActivePage} />
    : renderAccessDenied();

      case "AI Assistant":

        return user?.role === "CITIZEN"
          ? <AIAssistant />
          : renderAccessDenied();

      default:

        if (user?.role === "SUPER_ADMIN") {
          return (
            <SuperAdminDashboard
              user={user}
              setActivePage={setActivePage}
            />
          );
        }

        if (user?.role === "ADMIN") {
          return <AdminDashboard user={user} />;
        }

        return (
          <Dashboard
            setActivePage={setActivePage}
            user={user}
          />
        );
    }
  }

  // Authentication
  if (!user) {

    if (authPage === "register") {
      return (
        <Register
          onRegistered={() => setAuthPage("login")}
          onGoToLogin={() => setAuthPage("login")}
        />
      );
    }

    return (
      <Login
        onLogin={handleLogin}
        onGoToRegister={() => setAuthPage("register")}
      />
    );
  }

  // Main Application
  return (
    <div className="app-shell">

      <Sidebar
        activePage={activePage}
        setActivePage={setActivePage}
        open={menuOpen}
        setOpen={setMenuOpen}
        user={user}
      />

      <main className="main-content">

        <Navbar
          activePage={activePage}
          setOpen={setMenuOpen}
          user={user}
          onLogout={handleLogout}
        />

        <div className="page-content">
          {renderPage()}
        </div>

        <footer className="main-footer">
          <span>© 2026 MANA PROBLEM</span>

          <span>
            Citizen Governance & Public Service Platform
          </span>
        </footer>

      </main>
    </div>
  );
}

export default App;
