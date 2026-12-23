import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../api";

export default function Dashboard() {
  const [jobs, setJobs] = useState([]);
  const [error, setError] = useState("");

  const load = () =>
    api.get("/recruiter/jobs").then((r) => setJobs(r.data)).catch((e) => setError(errorMessage(e)));

  useEffect(() => { load(); }, []);

  const close = async (id) => {
    if (!window.confirm("Close this job? Candidates will no longer be able to apply.")) return;
    try {
      await api.patch(`/recruiter/jobs/${id}/close`);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <>
      <h2>My jobs</h2>
      {error && <p className="error">{error}</p>}
      {jobs.length === 0 && !error && <p className="muted">No jobs posted yet. <Link to="/recruiter/post-job">Post one</Link>.</p>}

      {jobs.map((j) => (
        <div className="card" key={j.id}>
          <h3>{j.title} <span className={`badge ${j.status}`}>{j.status}</span></h3>
          <p className="muted">{j.company} | {j.location} | {j.minSalary} - {j.maxSalary}</p>
          <Link className="btn-link" to={`/recruiter/jobs/${j.id}/applicants`}>View applicants</Link>
          {j.status === "OPEN" && <button className="secondary btn-small" onClick={() => close(j.id)}>Close job</button>}
        </div>
      ))}
    </>
  );
}
