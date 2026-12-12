
import { useEffect, useState } from "react";
import {
  Bell,
  CheckCheck,
  Check,
  Trash2,
  RefreshCw,
  AlertCircle,
  Inbox,
} from "lucide-react";

import api from "../services/api";

const API_URL = "/api/notifications";

export default function Notifications({ user }) {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [updatingId, setUpdatingId] = useState(null);
  const [markingAll, setMarkingAll] = useState(false);
  const [filter, setFilter] = useState("All");

  const unreadCount = notifications.filter(
    (item) => !item.readStatus
  ).length;

  async function loadNotifications() {
    try {
      setLoading(true);
      setError("");

      if (!user?.token) {
        throw new Error("Please login again.");
      }

      const data = await api.get(API_URL);

      setNotifications(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message || "Unable to load notifications.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadNotifications();
  }, [user?.token]);

  async function markAsRead(notificationId) {
    try {
      setUpdatingId(notificationId);
      setError("");

      const updatedNotification = await api.put(
        `${API_URL}/${notificationId}/read`
      );

      setNotifications((previous) =>
        previous.map((item) =>
          item.id === notificationId
            ? { ...item, ...updatedNotification, readStatus: true }
            : item
        )
      );
    } catch (err) {
      setError(err.message || "Unable to mark notification as read.");
    } finally {
      setUpdatingId(null);
    }
  }

  async function markAllAsRead() {
    if (unreadCount === 0) return;

    try {
      setMarkingAll(true);
      setError("");

      await api.put(`${API_URL}/read-all`);

      setNotifications((previous) =>
        previous.map((item) => ({
          ...item,
          readStatus: true,
        }))
      );
    } catch (err) {
      setError(err.message || "Unable to update notifications.");
    } finally {
      setMarkingAll(false);
    }
  }

  async function deleteNotification(notificationId) {
    const confirmed = window.confirm(
      "Are you sure you want to delete this notification?"
    );

    if (!confirmed) return;

    try {
      setUpdatingId(notificationId);
      setError("");

      await api.delete(`${API_URL}/${notificationId}`);

      setNotifications((previous) =>
        previous.filter((item) => item.id !== notificationId)
      );
    } catch (err) {
      setError(err.message || "Unable to delete notification.");
    } finally {
      setUpdatingId(null);
    }
  }

  function formatDate(date) {
    if (!date) return "—";

    return new Date(date).toLocaleString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  }

  const filteredNotifications = notifications.filter((item) => {
    if (filter === "Unread") return !item.readStatus;
    if (filter === "Read") return item.readStatus;
    return true;
  });

  return (
    <div className="notifications-page">

      {/* PAGE HEADER */}

      <div className="page-intro">
        <div>
          <h3>Notifications</h3>
          <p>
            Stay updated about your grievances and service requests.
          </p>
        </div>
      </div>

      {/* SUMMARY */}

      <section className="stats-grid">
        <div className="panel">
          <Bell size={25} />
          <h2>{notifications.length}</h2>
          <p>Total Notifications</p>
        </div>

        <div className="panel">
          <Inbox size={25} />
          <h2>{unreadCount}</h2>
          <p>Unread Notifications</p>
        </div>

        <div className="panel">
          <CheckCheck size={25} />
          <h2>{notifications.length - unreadCount}</h2>
          <p>Read Notifications</p>
        </div>
      </section>

      {/* NOTIFICATION LIST */}

      <section className="panel page-panel">

        <div className="panel-heading">
          <div>
            <h3>
              <Bell size={20} />
              Your Notifications
            </h3>
            <p>
              {unreadCount} unread notification(s)
            </p>
          </div>

          <div className="notification-header-actions">

            <button
              className="primary-button"
              onClick={loadNotifications}
              disabled={loading}
            >
              <RefreshCw size={16} />
              Refresh
            </button>

            <button
              className="secondary-button"
              onClick={markAllAsRead}
              disabled={markingAll || unreadCount === 0}
            >
              <CheckCheck size={16} />
              {markingAll ? "Updating..." : "Mark All as Read"}
            </button>

          </div>
        </div>

        {/* FILTER */}

        <div className="table-tools">
          <select
            value={filter}
            onChange={(event) => setFilter(event.target.value)}
          >
            <option value="All">All Notifications</option>
            <option value="Unread">Unread</option>
            <option value="Read">Read</option>
          </select>
        </div>

        {/* ERROR */}

        {error && (
          <div className="tracking-not-found">
            <AlertCircle size={20} />
            <span>{error}</span>
          </div>
        )}

        {/* CONTENT */}

        {loading ? (
          <p>Loading notifications...</p>
        ) : filteredNotifications.length === 0 ? (

          <div className="empty-state">
            <Inbox size={35} />
            <h3>No Notifications Found</h3>
            <p>You are all caught up!</p>
          </div>

        ) : (

          <div className="notification-list">

            {filteredNotifications.map((item) => (

              <div
                key={item.id}
                className={`notification-item ${
                  item.readStatus ? "read" : "unread"
                }`}
              >

                <div className="notification-icon">
                  <Bell size={22} />
                </div>

                <div className="notification-content">

                  <div className="notification-title-row">
                    <h4>{item.title || "Notification"}</h4>

                    {!item.readStatus && (
                      <span className="notification-unread-badge">
                        New
                      </span>
                    )}
                  </div>

                  <p>{item.message}</p>

                  <div className="notification-meta">
                    <span>
                      {item.notificationType || "General"}
                    </span>

                    <span>
                      {formatDate(item.createdAt)}
                    </span>
                  </div>

                  {item.referenceId && (
                    <small>
                      Reference ID: {item.referenceId}
                    </small>
                  )}

                </div>

                <div className="notification-actions">

                  {!item.readStatus && (
                    <button
                      type="button"
                      title="Mark as read"
                      disabled={updatingId === item.id}
                      onClick={() => markAsRead(item.id)}
                    >
                      <Check size={17} />
                    </button>
                  )}

                  <button
                    type="button"
                    title="Delete notification"
                    disabled={updatingId === item.id}
                    onClick={() => deleteNotification(item.id)}
                  >
                    <Trash2 size={17} />
                  </button>

                </div>

              </div>

            ))}

          </div>

        )}

      </section>

    </div>
  );
}
