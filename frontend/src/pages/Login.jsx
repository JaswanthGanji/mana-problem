
import { useState } from "react";
import {
  ShieldCheck,
  Mail,
  Lock,
  Eye,
  EyeOff,
  ArrowRight,
  FileText,
  Search,
  Building2,
  Bot,
} from "lucide-react";

import "../../src/css/Auth.css";

export default function Login({ onLogin, onGoToRegister }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(true);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleLogin(e) {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response = await fetch(
        "http://localhost:8080/api/users/login",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            email: email.trim(),
            password,
          }),
        }
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(
          data.message || data.error || "Invalid email or password"
        );
      }

//       if (!data.token) {
//   throw new Error("Login successful, but JWT token was not received.");
// }

      // if (rememberMe) {
      //   localStorage.setItem("manaUser", JSON.stringify(data));
      // } else {
      //   sessionStorage.setItem("manaUser", JSON.stringify(data));
      // }

      // onLogin(data);

if (!data.token) {
  throw new Error("Login successful, but JWT token was not received.");
}

const userData = {
  id: data.id,
  fullName: data.fullName,
  name: data.name,
  email: data.email,
  role: data.role,
  token: data.token,
};

if (!userData.id || !userData.email || !userData.role) {
  throw new Error("Invalid login response from server.");
}

localStorage.removeItem("manaUser");
sessionStorage.removeItem("manaUser");

if (rememberMe) {
  localStorage.setItem("manaUser", JSON.stringify(userData));
} else {
  sessionStorage.setItem("manaUser", JSON.stringify(userData));
}

onLogin(userData);

if (!userData.id || !userData.email || !userData.role) {
  throw new Error("Invalid login response from server.");
}

if (rememberMe) {
  localStorage.setItem("manaUser", JSON.stringify(userData));
} else {
  sessionStorage.setItem("manaUser", JSON.stringify(userData));
}

onLogin(userData);

    } catch (err) {
      setError(err.message || "Unable to login. Please try again.");
    } finally {
      setLoading(false);
    }
  }

  const features = [
    {
      icon: FileText,
      title: "Report Public Issues",
      text: "Submit civic complaints and service requests.",
    },
    {
      icon: Search,
      title: "Track Your Requests",
      text: "Follow grievance progress with a reference ID.",
    },
    {
      icon: Building2,
      title: "Citizen Services",
      text: "Explore public services and useful information.",
    },
    {
      icon: Bot,
      title: "AI Citizen Assistant",
      text: "Get guidance about using the platform.",
    },
  ];

  return (
    <div className="auth-page">
      <section className="auth-hero">
        <div className="auth-brand">
          <div className="auth-brand-mark">MP</div>
          <div>
            <h2>MANA PROBLEM</h2>
            <span>Citizen Governance Platform</span>
          </div>
        </div>

        <div className="auth-hero-content">
          <span className="auth-eyebrow">
            CITIZEN FIRST · GOVERNANCE FOR ALL
          </span>

          <h1>
            Your Voice.
            <br />
            Your Rights.
            <br />
            <span>Better Governance.</span>
          </h1>

          <p>
            A unified digital platform designed to help citizens
            report public issues, access service information,
            track requests and connect with government departments.
          </p>

          <div className="auth-feature-list">
            {features.map((item) => {
              const Icon = item.icon;

              return (
                <div className="auth-feature" key={item.title}>
                  <div className="auth-feature-icon">
                    <Icon size={19} />
                  </div>
                  <div>
                    <strong>{item.title}</strong>
                    <span>{item.text}</span>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        <div className="auth-hero-footer">
          <span>Built around citizen needs</span>
          <span>© 2026 MANA PROBLEM</span>
        </div>
      </section>

      <main className="auth-main">
        <div className="auth-form-wrap">
          <div className="auth-mobile-brand">
            <div className="auth-brand-mark">MP</div>
            <div>
              <h2>MANA PROBLEM</h2>
              <span>Citizen Governance Platform</span>
            </div>
          </div>

          <div className="auth-form-heading">
            <span className="auth-eyebrow" style={{
              background: "#e8f4f5",
              color: "#176b87",
              border: "none"
            }}>
              CITIZEN PORTAL
            </span>

            <h2>Welcome Back</h2>
            <p>
              Sign in to your account and continue accessing
              citizen services.
            </p>
          </div>

          <form className="auth-form" onSubmit={handleLogin}>
            {error && (
              <div className="auth-error" role="alert">
                {error}
              </div>
            )}

            <div className="auth-field">
              <label htmlFor="login-email">Email Address</label>
              <div className="auth-input-wrap">
                <Mail size={18} />
                <input
                  id="login-email"
                  className="auth-input"
                  type="email"
                  placeholder="you@example.com"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  autoComplete="username"
                  required
                />
              </div>
            </div>

            <div className="auth-field">
              <label htmlFor="login-password">Password</label>
              <div className="auth-input-wrap">
                <Lock size={18} />
                <input
                  id="login-password"
                  className="auth-input"
                  type={showPassword ? "text" : "password"}
                  placeholder="Enter your password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="current-password"
                  required
                />

                <button
                  type="button"
                  className="auth-password-toggle"
                  onClick={() => setShowPassword(!showPassword)}
                  aria-label={showPassword ? "Hide password" : "Show password"}
                >
                  {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
            </div>

            <div className="auth-options">
              <label className="auth-check">
                <input
                  type="checkbox"
                  checked={rememberMe}
                  onChange={(e) => setRememberMe(e.target.checked)}
                />
                Remember me on this browser
              </label>
            </div>

            <button
              className="auth-submit"
              type="submit"
              disabled={loading}
            >
              {loading ? "Signing in..." : "Sign In"}
              {!loading && <ArrowRight size={18} />}
            </button>

            <div className="auth-divider">NEW TO MANA PROBLEM?</div>

            <p className="auth-switch">
              Don't have a citizen account?{" "}
              <button
                type="button"
                className="auth-link"
                onClick={onGoToRegister}
              >
                Create an account
              </button>
            </p>
          </form>

          <div className="auth-privacy-note">
            <ShieldCheck size={19} />
            <span>
              Your account information should be kept private.
              Always sign out when using a shared device.
            </span>
          </div>
        </div>
      </main>
    </div>
  );
}
