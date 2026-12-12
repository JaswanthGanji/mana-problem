const BASE_URL = "http://localhost:8080";

function getAuthToken() {
  const savedUser =
    localStorage.getItem("manaUser") ||
    sessionStorage.getItem("manaUser");

  if (!savedUser) return null;

  try {
    const user = JSON.parse(savedUser);
    return user?.token || null;
  } catch {
    return null;
  }
}

async function request(endpoint, options = {}) {
  const isFormData = options.body instanceof FormData;
  const token = getAuthToken();

  const headers = {
    ...(isFormData ? {} : { "Content-Type": "application/json" }),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  };

  const response = await fetch(`${BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  const contentType = response.headers.get("content-type");

  const data = contentType?.includes("application/json")
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    throw new Error(
      typeof data === "string"
        ? data || `Request failed: ${response.status}`
        : data?.message || `Request failed: ${response.status}`
    );
  }

  return data;
}

const api = {
  get: (url) => request(url),

  post: (url, body) =>
    request(url, {
      method: "POST",
      body: body instanceof FormData ? body : JSON.stringify(body),
    }),

  put: (url, body) =>
    request(url, {
      method: "PUT",
      body: JSON.stringify(body),
    }),

  patch: (url, body) =>
    request(url, {
      method: "PATCH",
      body: JSON.stringify(body),
    }),

  delete: (url) =>
    request(url, {
      method: "DELETE",
    }),

  upload: (url, formData) =>
    request(url, {
      method: "POST",
      body: formData,
    }),
};

export default api;