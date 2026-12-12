
import { useEffect, useState } from "react";import {
  FileText,
  MapPin,
  Camera,
  Upload,
  CheckCircle2,
  AlertCircle,
} from "lucide-react";

export default function SubmitGrievance({ user }) {
    const [form, setForm] = useState({
    citizenName: "",
    title: "",
    category: "",
    department: "",
    description: "",
    priority: "Medium",
    district: "",
    mandal: "",
    village: "",
    address: "",
    });

  const [photo, setPhoto] = useState(null);
  const [preview, setPreview] = useState("");
  const [successId, setSuccessId] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [departments, setDepartments] = useState([]);
const [departmentLoading, setDepartmentLoading] = useState(true);
const [departmentError, setDepartmentError] = useState("");


useEffect(() => {
  async function loadDepartments() {
    if (!user?.token) {
      setDepartmentError("Please login to load departments.");
      setDepartmentLoading(false);
      return;
    }

    try {
      setDepartmentLoading(true);
      setDepartmentError("");

      const response = await fetch(
        "http://localhost:8080/api/departments/active",
        {
          method: "GET",
          headers: {
            Authorization: `Bearer ${user.token}`,
          },
        }
      );

if (!response.ok) {
  const errorText = await response.text();

  console.error("Department API Error:", {
    status: response.status,
    response: errorText,
  });

  throw new Error(
    `Department API failed: ${response.status} - ${errorText}`
  );
}


      const data = await response.json();
      setDepartments(data);
    } catch (err) {
      setDepartmentError(
        err.message || "Failed to load departments."
      );
    } finally {
      setDepartmentLoading(false);
    }
  }

  loadDepartments();
}, [user?.token]);


  function handleChange(event) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  function handlePhoto(event) {
    const file = event.target.files?.[0];

    if (!file) return;

    if (!file.type.startsWith("image/")) {
      alert("Please select an image file.");
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      alert("Image size must be below 5 MB.");
      return;
    }

    setPhoto(file);
    setPreview(URL.createObjectURL(file));
  }

  async function handleSubmit(event) {
  event.preventDefault();
  setError("");

  if (
    !form.citizenName.trim() ||
    !form.title.trim() ||
    !form.category ||
    !form.department ||
    !form.description.trim() ||
    !form.address.trim()
  ) {
    setError("Please complete all required fields.");
    return;
  }

if (!user || !user.id || !user.token) {
  setError("Please login again to submit a grievance.");
  return;
}

  const payload = {
    userId: user.id,
    citizenName: form.citizenName.trim(),
    problem: form.title.trim(),
    description: form.description.trim(),
    category: form.category,
    department: form.department,
    priority: form.priority,
    district: form.district,
    mandal: form.mandal,
    village: form.village,
    address: form.address,
};

  try {
    setLoading(true);

    const response = await fetch(
      "http://localhost:8080/api/grievances",
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${user.token}`,
        },
        body: JSON.stringify(payload),
      }
    );

    if (!response.ok) {
      const message = await response.text();
      throw new Error(message || "Unable to submit grievance.");
    }

    const result = await response.json();

    setSuccessId(result.grievanceId);
  } catch (err) {
    setError(err.message || "Backend connection failed.");
  } finally {
    setLoading(false);
  }
}

  if (successId) {
    return (
      <div className="submission-success">
        <div className="success-icon">
          <CheckCircle2 size={42} />
        </div>

        <h2>Grievance Submitted Successfully!</h2>

        <p>Your grievance has been successfully saved in the government service database.</p>

        <div className="reference-number">
          <span>Grievance Reference Number</span>
          <strong>{successId}</strong>
        </div>

        <p className="success-note">
          Keep this reference number to track your grievance.
        </p>

        <button
          className="primary-button"
          onClick={() => window.location.reload()}
        >
          Back to Dashboard
        </button>
      </div>
    );
  }

  return (
    <div className="grievance-form-page">
      <div className="page-intro">
        <h3>Submit a New Grievance</h3>
        <p>
          Provide accurate information so the concerned
          department can review your request.
        </p>
      </div>

      <form className="grievance-form" onSubmit={handleSubmit}>
        {error && (
        <div className="form-notice">
       <AlertCircle size={18} />
       <p>{error}</p>
         </div>
        )}
        <div className="form-section-heading">
          <FileText size={20} />
          <div>
            <h3>Problem Information</h3>
            <p>Tell us about the issue you are facing.</p>
          </div>
        </div>

        <div className="form-grid">
        <div className="field full-width">
            <label>Citizen Name *</label>
            <input
                name="citizenName"
                value={form.citizenName}
                onChange={handleChange}
                placeholder="Enter your full name"
                required
                maxLength={100}
            />
            </div>
          <div className="field">
            <label>Grievance Title *</label>
            <input
              name="title"
              value={form.title}
              onChange={handleChange}
              placeholder="Example: Road damage near main road"
              required
              maxLength={120}
            />
          </div>

          <div className="field">
            <label>Problem Category *</label>
            <select
              name="category"
              value={form.category}
              onChange={handleChange}
              required
            >
              <option value="">Select category</option>
              <option>Roads and Infrastructure</option>
              <option>Water Supply</option>
              <option>Electricity</option>
              <option>Sanitation</option>
              <option>Public Health</option>
              <option>Education</option>
              <option>Other</option>
            </select>
          </div>

          
<div className="field">
  <label>Concerned Department *</label>

  <select
    name="department"
    value={form.department}
    onChange={handleChange}
    required
    disabled={departmentLoading || departments.length === 0}
  >
    <option value="">
      {departmentLoading
        ? "Loading departments..."
        : "Select department"}
    </option>

    {departments.map((department) => (
      <option
        key={department.id}
        value={department.departmentName}
      >
        {department.departmentName}
      </option>
    ))}
  </select>

  {departmentError && (
    <small className="error-text">
      {departmentError}
    </small>
  )}

  {!departmentLoading &&
    !departmentError &&
    departments.length === 0 && (
      <small>No active departments available.</small>
    )}
</div>


          <div className="field">
            <label>Priority</label>
            <select
              name="priority"
              value={form.priority}
              onChange={handleChange}
            >
              <option>Low</option>
              <option>Medium</option>
              <option>High</option>
            </select>
          </div>

          <div className="field full-width">
            <label>Detailed Description *</label>
            <textarea
              name="description"
              value={form.description}
              onChange={handleChange}
              placeholder="Explain the problem, when it started and how it affects people..."
              rows={5}
              maxLength={2000}
              required
            />
            <small>{form.description.length}/2000 characters</small>
          </div>
        </div>

        <div className="form-divider" />

        <div className="form-section-heading">
          <MapPin size={20} />
          <div>
            <h3>Problem Location</h3>
            <p>Enter where this problem is occurring.</p>
          </div>
        </div>

        <div className="form-grid">
          <div className="field">
            <label>District</label>
            <input
              name="district"
              value={form.district}
              onChange={handleChange}
              placeholder="Enter district"
            />
          </div>

          <div className="field">
            <label>Mandal</label>
            <input
              name="mandal"
              value={form.mandal}
              onChange={handleChange}
              placeholder="Enter mandal"
            />
          </div>

          <div className="field">
            <label>Village / City</label>
            <input
              name="village"
              value={form.village}
              onChange={handleChange}
              placeholder="Enter village or city"
            />
          </div>

          <div className="field">
            <label>Landmark / Full Address *</label>
            <input
              name="address"
              value={form.address}
              onChange={handleChange}
              placeholder="Enter location details"
              required
            />
          </div>
        </div>

        <div className="form-divider" />

        <div className="form-section-heading">
          <Camera size={20} />
          <div>
            <h3>Supporting Evidence</h3>
            <p>Attach an image of the problem (optional).</p>
          </div>
        </div>

        <label className="upload-area">
          <Upload size={27} />
          <strong>Click to upload a photograph</strong>
          <span>Image files only, maximum 5 MB</span>
          <input
            type="file"
            accept="image/*"
            onChange={handlePhoto}
            hidden
          />
        </label>

        {preview && (
          <div className="photo-preview">
            <img src={preview} alt="Grievance evidence preview" />
            <span>{photo?.name}</span>
          </div>
        )}

        <div className="form-notice">
          <AlertCircle size={18} />
          <p>
            Please provide accurate information. Do not upload
            sensitive personal documents unless specifically required.
          </p>
        </div>

        <div className="form-actions">
          <button type="reset" className="secondary-button"
            onClick={() => {
             setForm({
  citizenName: "",
  title: "",
  category: "",
  department: "",
  description: "",
  priority: "Medium",
  district: "",
  mandal: "",
  village: "",
  address: "",
});
              setPhoto(null);
              setPreview("");
            }}
          >
            Clear Form
          </button>

        <button
            type="submit"
            className="primary-button"
            disabled={loading}
            >
            <Upload size={17} />
            {loading ? "Submitting..." : "Submit Grievance"}
        </button>
        </div>
      </form>
    </div>
  );
}
