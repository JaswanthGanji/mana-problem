
import { useEffect, useState } from "react";

import {
  Menu,
  Search,
  Bell,
  ChevronDown,
  LogOut,
  Check,
  CheckCheck,
  Trash2,
  Inbox,
  RefreshCw,
} from "lucide-react";

import api from "../services/api";

export default function Navbar({
  activePage,
  setOpen,
  user,
  onLogout,
}) {
  const [notificationOpen, setNotificationOpen] = useState(false);
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [loadingNotifications, setLoadingNotifications] = useState(false);
  const [notificationError, setNotificationError] = useState("");
  const [updatingId, setUpdatingId] = useState(null);
  const [markingAll, setMarkingAll] = useState(false);

  const isCitizen = user?.role === "CITIZEN";

  async function loadUnreadCount() {
    if (!isCitizen || !user?.token) return;

    try {
      const count = await api.get("/api/notifications/unread-count");
      setUnreadCount(Number(count) || 0);
    } catch (error) {
      console.error("Unable to load unread count:", error);
    }
  }

  async function loadNotifications() {
    if (!isCitizen) return;

    try {
      setLoadingNotifications(true);
      setNotificationError("");

      const data = await api.get("/api/notifications");

      setNotifications(Array.isArray(data) ? data : []);
    } catch (error) {
      setNotificationError(
        error.message || "Unable to load notifications."
      );
    } finally {
      setLoadingNotifications(false);
    }
  }

  useEffect(() => {
    if (!isCitizen || !user?.token) {
      setUnreadCount(0);
      setNotifications([]);
      return;
    }

    loadUnreadCount();

    const intervalId = setInterval(loadUnreadCount, 30000);

    return () => clearInterval(intervalId);
  }, [user?.token, user?.role]);

  async function toggleNotifications() {
    const willOpen = !notificationOpen;

    setNotificationOpen(willOpen);

    if (willOpen) {
      await loadNotifications();
    }
  }

  async function markAsRead(id) {
    try {
      setUpdatingId(id);

      const updated = await api.put(`/api/notifications/${id}/read`);

      setNotifications((previous) =>
        previous.map((item) =>
          item.id === id
            ? { ...item, ...updated, readStatus: true }
            : item
        )
      );

      setUnreadCount((previous) => Math.max(0, previous - 1));
    } catch (error) {
      setNotificationError(error.message || "Unable to mark as read.");
    } finally {
      setUpdatingId(null);
    }
  }

  async function markAllAsRead() {
    if (unreadCount === 0) return;

    try {
      setMarkingAll(true);
      setNotificationError("");

      await api.put("/api/notifications/read-all");

      setNotifications((previous) =>
        previous.map((item) => ({
          ...item,
          readStatus: true,
        }))
      );

      setUnreadCount(0);
    } catch (error) {
      setNotificationError(error.message || "Unable to update notifications.");
    } finally {
      setMarkingAll(false);
    }
  }

  async function deleteNotification(id) {
    try {
      setUpdatingId(id);

      const selected = notifications.find((item) => item.id === id);

      await api.delete(`/api/notifications/${id}`);

      setNotifications((previous) =>
        previous.filter((item) => item.id !== id)
      );

      if (selected && !selected.readStatus) {
        setUnreadCount((previous) => Math.max(0, previous - 1));
      }
    } catch (error) {
      setNotificationError(error.message || "Unable to delete notification.");
    } finally {
      setUpdatingId(null);
    }
  }

  function formatDate(date) {
    if (!date) return "";

    return new Date(date).toLocaleString("en-IN", {
      day: "2-digit",
      month: "short",
      hour: "2-digit",
      minute: "2-digit",
    });
  }

  return (
    <header className="topbar">
      <div className="topbar-left">
        <button
          className="menu-toggle"
          onClick={() => setOpen(true)}
          type="button"
        >
          <Menu size={22} />
        </button>

        <div>
          <div className="breadcrumb">
            Citizen Portal / {activePage}
          </div>
          <h2>{activePage}</h2>
        </div>
      </div>

      <div className="topbar-actions">
        <div className="search-box">
          <Search size={17} />
          <input placeholder="Search anything..." />
          <span>⌘ K</span>
        </div>

        {isCitizen && (
          <div className="notification-wrapper">
            <button
              className={`icon-button notification-button ${
                notificationOpen ? "notification-active" : ""
              }`}
              onClick={toggleNotifications}
              type="button"
              title="Notifications"
            >
              <Bell size={20} />

              {unreadCount > 0 && (
                <span className="notification-count">
                  {unreadCount > 99 ? "99+" : unreadCount}
                </span>
              )}
            </button>

            {notificationOpen && (
              <>
                <div
                  className="notification-backdrop"
                  onClick={() => setNotificationOpen(false)}
                />

                <div className="notification-dropdown">

                  <div className="notification-dropdown-header">
                    <div>
                      <h3>Notifications</h3>
                      <p>
                        {unreadCount} unread notification(s)
                      </p>
                    </div>

                    <button
                      type="button"
                      className="notification-refresh"
                      onClick={() => {
                        loadNotifications();
                        loadUnreadCount();
                      }}
                      title="Refresh"
                    >
                      <RefreshCw size={17} />
                    </button>
                  </div>

                  <div className="notification-toolbar">
                    <span>Recent updates</span>

                    <button
                      type="button"
                      onClick={markAllAsRead}
                      disabled={markingAll || unreadCount === 0}
                    >
                      <CheckCheck size={15} />
                      {markingAll ? "Updating..." : "Mark all read"}
                    </button>
                  </div>

                  {notificationError && (
                    <div className="notification-error">
                      {notificationError}
                    </div>
                  )}

                  <div className="notification-dropdown-list">

                    {loadingNotifications ? (
                      <div className="notification-empty">
                        <RefreshCw size={23} />
                        <p>Loading notifications...</p>
                      </div>
                    ) : notifications.length === 0 ? (
                      <div className="notification-empty">
                        <Inbox size={30} />
                        <h4>No notifications yet</h4>
                        <p>You're all caught up!</p>
                      </div>
                    ) : (
                      notifications.map((item) => (
                        <div
                          key={item.id}
                          className={`notification-card ${
                            item.readStatus ? "is-read" : "is-unread"
                          }`}
                        >
                          <div className="notification-card-icon">
                            <Bell size={18} />
                          </div>

                          <div className="notification-card-content">
                            <div className="notification-card-title">
                              <strong>
                                {item.title || "Notification"}
                              </strong>

                              {!item.readStatus && (
                                <span className="unread-dot" />
                              )}
                            </div>

                            <p>{item.message}</p>

                            <div className="notification-card-footer">
                              <span>{formatDate(item.createdAt)}</span>

                              {item.referenceId && (
                                <span>
                                  Ref: {item.referenceId}
                                </span>
                              )}
                            </div>

                            <div className="notification-card-actions">
                              {!item.readStatus && (
                                <button
                                  type="button"
                                  disabled={updatingId === item.id}
                                  onClick={() => markAsRead(item.id)}
                                >
                                  <Check size={14} />
                                  Mark as read
                                </button>
                              )}

                              <button
                                type="button"
                                className="delete-notification"
                                disabled={updatingId === item.id}
                                onClick={() => deleteNotification(item.id)}
                              >
                                <Trash2 size={14} />
                                Delete
                              </button>
                            </div>
                          </div>
                        </div>
                      ))
                    )}

                  </div>

                  <div className="notification-dropdown-footer">
                    MANA PROBLEM · Citizen Updates
                  </div>

                </div>
              </>
            )}
          </div>
        )}

        <div className="profile">
          <div className="avatar">
            {user?.fullName?.charAt(0)?.toUpperCase() || "C"}
          </div>

          <div className="profile-info">
            <strong>{user?.fullName || "Citizen User"}</strong>
            <span>{user?.role || "Citizen Account"}</span>
          </div>

          <ChevronDown size={16} />
        </div>

        <button
          className="icon-button"
          onClick={onLogout}
          title="Logout"
          type="button"
        >
          <LogOut size={20} />
        </button>
      </div>
    </header>
  );
}
