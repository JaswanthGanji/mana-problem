
import { useState, useRef, useEffect } from "react";
import {
  Bot,
  Send,
  User,
  Trash2,
  Sparkles,
  FileText,
  MapPin,
  Lightbulb,
  Droplets,
  ArrowUp,
} from "lucide-react";

const suggestions = [
  {
    title: "Submit a grievance",
    description: "Learn how to report a public problem.",
    icon: FileText,
  },
  {
    title: "Track my complaint",
    description: "Find the current status of your request.",
    icon: MapPin,
  },
  {
    title: "Water supply issue",
    description: "Get help with water-related problems.",
    icon: Droplets,
  },
  {
    title: "Public services",
    description: "Explore available citizen services.",
    icon: Lightbulb,
  },
];

function getAssistantResponse(message) {
  const text = message.toLowerCase();

  if (text.includes("submit") || text.includes("register")) {
    return "To submit a grievance, open the Submit Grievance page. Enter your problem details, select the relevant department and provide your location. Submit your request to receive a reference ID.";
  }

  if (text.includes("track") || text.includes("status")) {
    return "Open the Track Grievance page and enter your grievance reference ID. You can view the current status of your request.";
  }

  if (text.includes("road") || text.includes("pothole")) {
    return "For road problems, select Road Maintenance under Public Services. Describe the damaged road and provide its location before submitting your grievance.";
  }

  if (text.includes("water")) {
    return "For water supply problems, select Water Supply under Public Services. You can report water shortages, pipeline leaks and other water-related issues.";
  }

  if (text.includes("electricity") || text.includes("light")) {
    return "For street lighting issues, select Street Lighting under Public Services and describe the location and problem.";
  }

  if (text.includes("service") || text.includes("department")) {
    return "MANA PROBLEM includes Water Supply, Road Maintenance, Street Lighting, Sanitation, Public Facilities and Other Services.";
  }

  return "I can help you with grievance submission, complaint tracking and public services. Please tell me more about the issue you are facing.";
}

export default function AIAssistant() {
  const [message, setMessage] = useState("");
  const [messages, setMessages] = useState([]);
  const [loading, setLoading] = useState(false);
  const messagesEndRef = useRef(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({
      behavior: "smooth",
    });
  }, [messages, loading]);

  function sendMessage(text = message) {
    const userMessage = text.trim();

    if (!userMessage || loading) return;

    setMessages((previous) => [
      ...previous,
      { role: "user", text: userMessage },
    ]);

    setMessage("");
    setLoading(true);

    setTimeout(() => {
      const reply = getAssistantResponse(userMessage);

      setMessages((previous) => [
        ...previous,
        { role: "assistant", text: reply },
      ]);

      setLoading(false);
    }, 600);
  }

  function clearChat() {
    setMessages([]);
    setMessage("");
  }

  return (
    <div className="mana-ai-page">

      <div className="mana-ai-top">
        <div className="mana-ai-heading">
          <div className="mana-ai-logo">
            <Bot size={25} />
          </div>

          <div>
            <h2>MANA AI Assistant</h2>
            <p>Your intelligent citizen support assistant</p>
          </div>
        </div>

        <button
          className="mana-ai-clear"
          onClick={clearChat}
          title="Clear chat"
        >
          <Trash2 size={17} />
          <span>New Chat</span>
        </button>
      </div>

      <div className="mana-ai-workspace">

        <div className="mana-ai-conversation">

          {messages.length === 0 ? (

            <div className="mana-ai-welcome">

              <div className="mana-ai-welcome-icon">
                <Sparkles size={32} />
              </div>

              <h1>
                Hello, Citizen! <span>👋</span>
              </h1>

              <h2>How can I help you today?</h2>

              <p>
                Ask me about government services, public issues
                or grievance tracking.
              </p>

              <div className="mana-ai-suggestions">
                {suggestions.map((item) => {
                  const Icon = item.icon;

                  return (
                    <button
                      key={item.title}
                      className="mana-ai-suggestion"
                      onClick={() => sendMessage(item.title)}
                    >
                      <div className="mana-ai-suggestion-icon">
                        <Icon size={21} />
                      </div>

                      <div>
                        <strong>{item.title}</strong>
                        <span>{item.description}</span>
                      </div>
                    </button>
                  );
                })}
              </div>

            </div>

          ) : (

            <div className="mana-ai-messages">
              {messages.map((item, index) => (
                <div
                  key={index}
                  className={`mana-ai-message ${item.role}`}
                >
                  <div className="mana-ai-message-avatar">
                    {item.role === "assistant" ? (
                      <Bot size={19} />
                    ) : (
                      <User size={19} />
                    )}
                  </div>

                  <div className="mana-ai-message-content">
                    <strong>
                      {item.role === "assistant"
                        ? "MANA Assistant"
                        : "You"}
                    </strong>

                    <p>{item.text}</p>
                  </div>
                </div>
              ))}

              {loading && (
                <div className="mana-ai-message assistant">
                  <div className="mana-ai-message-avatar">
                    <Bot size={19} />
                  </div>

                  <div className="mana-ai-message-content">
                    <strong>MANA Assistant</strong>
                    <p className="mana-ai-thinking">
                      Thinking...
                    </p>
                  </div>
                </div>
              )}

              <div ref={messagesEndRef} />
            </div>

          )}

        </div>

        <div className="mana-ai-composer-area">

          <form
            className="mana-ai-composer"
            onSubmit={(event) => {
              event.preventDefault();
              sendMessage();
            }}
          >
            <input
              value={message}
              onChange={(event) => setMessage(event.target.value)}
              placeholder="Message MANA AI Assistant..."
              disabled={loading}
            />

            <button
              type="submit"
              disabled={!message.trim() || loading}
              title="Send message"
            >
              {loading ? (
                <Sparkles size={19} />
              ) : (
                <ArrowUp size={21} />
              )}
            </button>
          </form>

          <p className="mana-ai-note">
            <Sparkles size={13} />
            MANA AI can make mistakes. Verify important information.
          </p>

        </div>

      </div>
    </div>
  );
}
