
import {
  Droplets,
  Construction,
  Lightbulb,
  Recycle,
  Building2,
  Users,
  ArrowUpRight,
  FileText,
} from "lucide-react";

const services = [
  {
    title: "Water Supply",
    description:
      "Report water shortages, pipeline leaks and drinking water problems.",
    icon: Droplets,
    category: "Water Department",
    color: "blue",
  },
  {
    title: "Road Maintenance",
    description:
      "Report damaged roads, potholes and public infrastructure issues.",
    icon: Construction,
    category: "Municipal Corporation",
    color: "orange",
  },
  {
    title: "Street Lighting",
    description:
      "Report street lights that are not working or need repair.",
    icon: Lightbulb,
    category: "Electricity Department",
    color: "purple",
  },
  {
    title: "Sanitation",
    description:
      "Report garbage collection delays and public cleanliness issues.",
    icon: Recycle,
    category: "Sanitation Department",
    color: "green",
  },
  {
    title: "Public Facilities",
    description:
      "Report problems with parks, public toilets and other facilities.",
    icon: Building2,
    category: "Public Works Department",
    color: "blue",
  },
  {
    title: "Other Services",
    description:
      "Submit requests related to other public services and facilities.",
    icon: Users,
    category: "General Department",
    color: "orange",
  },
];

export default function PublicServices({ setActivePage }) {
  return (
    <div className="public-services-page">
      <div className="page-intro">
        <p>
          Explore public service categories and report problems in your area.
        </p>
      </div>

      <div className="services-grid">
        {services.map((service) => {
          const Icon = service.icon;

          return (
            <div className="service-card" key={service.title}>
              <div className={`service-icon ${service.color}`}>
                <Icon size={25} />
              </div>

              <h3>{service.title}</h3>

              <p>{service.description}</p>

              <span className="service-category">
                {service.category}
              </span>

              <button
                className="text-button"
                onClick={() => setActivePage("Submit Grievance")}
              >
                <FileText size={16} />
                Submit Request
                <ArrowUpRight size={16} />
              </button>
            </div>
          );
        })}
      </div>
    </div>
  );
}
