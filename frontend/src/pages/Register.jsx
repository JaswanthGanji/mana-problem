
import { useState } from "react";
import {
  ShieldCheck,
  User,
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

export default function Register({ onRegistered, onGoToLogin }) {
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [acceptedTerms, setAcceptedTerms] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const strength = [
    password.length >= 8,
    /[A-Z]/.test(password),
    /[a-z]/.test(password),
    /[0-9]/.test(password),
    /[^A-Za-z0-9]/.test(password),
  ].filter(Boolean).length;

  async function handleRegister(e) {
    e.preventDefault();
    setError("");

    if (password.length < 8) {
      setError("Password must contain at least 8 characters.");
      return;
    }

    if (password !== confirmPassword) {
      setError("Password and Confirm Password do not match.");
      return;
    }

    if (!acceptedTerms) {
      setError("Please accept the Terms and Privacy Policy.");
      return;
    }

    setLoading(true);

    try {
      const response = await fetch(
        "http://localhost:8080/api/users/register",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            fullName: fullName.trim(),
            email: email.trim(),
            password,
          }),
        }
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(
          data.message || data.error || "Registration failed"
        );
      }

      onRegistered(email.trim());

    } catch (err) {
      setError(err.message || "Unable to register. Please try again.");
    } finally {
      setLoading(false);
    }
  }

  const features = [
    {
      icon: FileText,
      title: "Submit Grievances",
      text: "Report roads, water, sanitation and civic issues.",
    },
    {
      icon: Search,
      title: "Track Applications",
      text: "Check the progress of your submitted requests.",
    },
    {
      icon: Building2,
      title: "Public Services",
      text: "Access information about citizen services.",
    },
    {
      icon: Bot,
      title: "AI Assistance",
      text: "Get help navigating the MANA PROBLEM platform.",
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
            ONE PLATFORM · EVERY CITIZEN
          </span>

          <h1>
            Be Heard.
            <br />
            Stay Informed.
            <br />
            <span>Make A Difference.</span>
          </h1>

          <p>
            Join a citizen-focused digital platform designed
            to make public issue reporting, service information
            and grievance tracking more accessible.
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
          <span>Designed around citizen needs</span>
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
            <span
              className="auth-eyebrow"
              style={{
                background: "#e8f4f5",
                color: "#176b87",
                border: "none",
              }}
            >
              JOIN THE CITIZEN PORTAL
            </span>

            <h2>Create Your Account</h2>
            <p>
              Register to report public issues and access
              citizen services.
            </p>
          </div>

          <form className="auth-form" onSubmit={handleRegister}>
            {error && (
              <div className="auth-error" role="alert">
                {error}
              </div>
            )}

            <div className="auth-field">
              <label htmlFor="register-name">Full Name</label>
              <div className="auth-input-wrap">
                <User size={18} />
                <input
                  id="register-name"
                  className="auth-input"
                  type="text"
                  placeholder="Enter your full name"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  autoComplete="name"
                  maxLength={100}
                  required
                />
              </div>
            </div>

            <div className="auth-field">
              <label htmlFor="register-email">Email Address</label>
              <div className="auth-input-wrap">
                <Mail size={18} />
                <input
                  id="register-email"
                  className="auth-input"
                  type="email"
                  placeholder="you@example.com"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  autoComplete="email"
                  maxLength={150}
                  required
                />
              </div>
            </div>

            <div className="auth-field">
              <label htmlFor="register-password">Create Password</label>
              <div className="auth-input-wrap">
                <Lock size={18} />
                <input
                  id="register-password"
                  className="auth-input"
                  type={showPassword ? "text" : "password"}
                  placeholder="Create a strong password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="new-password"
                  minLength={8}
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

              <div className="auth-password-strength">
                {[1, 2, 3, 4, 5].map((level) => (
                  <div
                    key={level}
                    className={`auth-strength-bar ${
                      strength >= level ? "active" : ""
                    }`}
                  />
                ))}
              </div>

              <span className="auth-strength-label">
                {password.length === 0
                  ? "Use at least 8 characters"
                  : strength <= 2
                  ? "Weak password"
                  : strength <= 4
                  ? "Moderate password"
                  : "Strong password"}
              </span>
            </div>

            <div className="auth-field">
              <label htmlFor="register-confirm">
                Confirm Password
              </label>
              <div className="auth-input-wrap">
                <Lock size={18} />
                <input
                  id="register-confirm"
                  className="auth-input"
                  type={showConfirm ? "text" : "password"}
                  placeholder="Re-enter your password"
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                  autoComplete="new-password"
                  required
                />

                <button
                  type="button"
                  className="auth-password-toggle"
                  onClick={() => setShowConfirm(!showConfirm)}
                  aria-label={showConfirm ? "Hide password" : "Show password"}
                >
                  {showConfirm ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
            </div>

            <label className="auth-check auth-terms">
              <input
                type="checkbox"
                checked={acceptedTerms}
                onChange={(e) => setAcceptedTerms(e.target.checked)}
                required
              />
              <span>
                I agree to the platform's Terms of Use and Privacy Policy.
              </span>
            </label>

            <button
              className="auth-submit"
              type="submit"
              disabled={loading}
            >
              {loading ? "Creating Account..." : "Create Citizen Account"}
              {!loading && <ArrowRight size={18} />}
            </button>

            <p className="auth-switch">
              Already registered?{" "}
              <button
                type="button"
                className="auth-link"
                onClick={onGoToLogin}
              >
                Sign In
              </button>
            </p>
          </form>

          <div className="auth-privacy-note">
            <ShieldCheck size={19} />
            <span>
              Use your own email address and keep your password
              confidential. Your account is created through the
              MANA PROBLEM registration service.
            </span>
          </div>
        </div>
      </main>
    </div>
  );
}
