import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../api";

export default function MyApplications() {
  const [apps, setApps] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    api.get("/candidate/applications").then((r) => setApps(r.data)).catch((e) => setError(errorMessage(e)));
  }, []);

  const fmt = (d) => new Date(d).toLocaleString();

  return (
    <>
      <h2>My applications</h2>
      {error && <p className="error">{error}</p>}
      {apps.length === 0 && !error && <p className="muted">You have not applied to any job yet.</p>}

      {apps.map((a) => (
        <div className="card" key={a.id}>
          <h3><Link to={`/jobs/${a.jobId}`}>{a.jobTitle}</Link></h3>
          <p className="muted">{a.company} | Applied {fmt(a.appliedAt)}</p>
          <span className={`badge ${a.status}`}>{a.status.replace("_", " ")}</span>

          <ul className="timeline">
            {a.history.map((h, i) => (
              <li key={i}>
                <strong>{h.toStatus.replace("_", " ")}</strong>
                <span className="muted"> - {fmt(h.changedAt)}</span>
              </li>
            ))}
          </ul>
        </div>
      ))}
    </>
  );
}
