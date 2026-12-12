
import {
  LayoutDashboard,
  FileText,
  Building2,
  Bot,
  MapPin,
  Plus,
  Settings,
  LogOut,
  ShieldCheck,
  X,
  Users,
  UserRoundCog,
  ClipboardList,
} from "lucide-react";

const menuItems = [
  {
    name: "Dashboard",
    icon: LayoutDashboard,
    roles: ["CITIZEN", "ADMIN"],
  },
  {
    name: "Super Admin Dashboard",
    icon: ShieldCheck,
    roles: ["SUPER_ADMIN"],
  },
  {
    name: "Admin Dashboard",
    icon: LayoutDashboard,
    roles: ["ADMIN"],
  },
  {
    name: "My Grievances",
    icon: FileText,
    roles: ["CITIZEN"],
  },
  {
    name: "Submit Grievance",
    icon: Plus,
    roles: ["CITIZEN"],
  },
  {
    name: "Track Grievance",
    icon: MapPin,
    roles: ["CITIZEN"],
  },
  {
    name: "Public Services",
    icon: Building2,
    roles: ["CITIZEN"],
  },
  {
    name: "AI Assistant",
    icon: Bot,
    roles: ["CITIZEN"],
  },
  {
    name: "Admin Management",
    icon: UserRoundCog,
    roles: ["SUPER_ADMIN"],
  },
  {
    name: "Citizen Management",
    icon: Users,
    roles: ["SUPER_ADMIN"],
  },
  {
    name: "Department Management",
    icon: Building2,
    roles: ["SUPER_ADMIN"],
  },
  {
    name: "Department Assignment",
    icon: UserRoundCog,
    roles: ["SUPER_ADMIN"],
  },
  {
    name: "Grievance Overview",
    icon: ClipboardList,
    roles: ["SUPER_ADMIN"],
  },
];

export default function Sidebar({
  activePage,
  setActivePage,
  open,
  setOpen,
  user,
}) {
  const isCitizen = user?.role === "CITIZEN";

  return (
    <>
      {open && (
        <div
          className="mobile-overlay"
          onClick={() => setOpen(false)}
        />
      )}

      <aside className={`sidebar ${open ? "sidebar-open" : ""}`}>
        <div className="brand">
          <div className="brand-logo">MP</div>

          <div>
            <h2>MANA PROBLEM</h2>
            <span>Citizen Portal</span>
          </div>

          <button
            className="close-menu"
            onClick={() => setOpen(false)}
          >
            <X size={20} />
          </button>
        </div>

        <div className="menu-label">MAIN MENU</div>

        <nav className="sidebar-nav">
          {menuItems
            .filter((item) => item.roles.includes(user?.role))
            .map((item) => {
              const Icon = item.icon;

              return (
                <button
                  key={item.name}
                  className={`nav-item ${
                    activePage === item.name ? "active" : ""
                  }`}
                  onClick={() => {
                    setActivePage(item.name);
                    setOpen(false);
                  }}
                >
                  <Icon size={19} />
                  <span>{item.name}</span>
                </button>
              );
            })}
        </nav>

        <div className="sidebar-bottom">
          {isCitizen && (
            <div className="help-card">
              <div className="help-icon">
                <ShieldCheck size={20} />
              </div>

              <h4>Need assistance?</h4>
              <p>
                Our citizen support team is here to help.
              </p>

              <button
                onClick={() => setActivePage("AI Assistant")}
              >
                Get Help
              </button>
            </div>
          )}

          <button className="nav-item">
            <Settings size={19} />
            <span>Settings</span>
          </button>

          <button className="nav-item">
            <LogOut size={19} />
            <span>Sign Out</span>
          </button>

          <div className="sidebar-footer">
            MANA PROBLEM © 2026
          </div>
        </div>
      </aside>
    </>
  );
}
