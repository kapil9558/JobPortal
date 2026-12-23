import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import api, { errorMessage } from "../api";

// Same rules as ApplicationStatus.canMoveTo() in the backend (backend is the real check)
const NEXT = {
  APPLIED: ["UNDER_REVIEW", "REJECTED"],
  UNDER_REVIEW: ["SHORTLISTED", "REJECTED"],
  SHORTLISTED: ["INTERVIEW", "REJECTED"],
  INTERVIEW: ["SELECTED", "REJECTED"],
  SELECTED: [],
  REJECTED: [],
};

export default function Applicants() {
  const { jobId } = useParams();
  const [list, setList] = useState([]);
  const [error, setError] = useState("");

  const load = () =>
    api.get(`/recruiter/jobs/${jobId}/applications`)
      .then((r) => setList(r.data))
      .catch((e) => setError(errorMessage(e)));

  useEffect(() => { load(); /* eslint-disable-next-line */ }, [jobId]);

  const changeStatus = async (appId, status) => {
    if (!status) return;
    setError("");
    try {
      await api.patch(`/recruiter/applications/${appId}/status`, { status });
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  // A plain <a href> cannot send the JWT, so download the file as a blob
  const downloadResume = async (appId) => {
    try {
      const res = await api.get(`/recruiter/applications/${appId}/resume`, { responseType: "blob" });
      const url = URL.createObjectURL(res.data);
      const a = document.createElement("a");
      a.href = url;
      a.download = `resume-${appId}.pdf`;
      a.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError("Could not download the resume");
    }
  };

  return (
    <>
      <p><Link to="/recruiter/dashboard">&larr; Back to my jobs</Link></p>
      <h2>Applicants</h2>
      {error && <p className="error">{error}</p>}
      {list.length === 0 && !error && <p className="muted">No applications yet.</p>}

      {list.map((a) => (
        <div className="card" key={a.applicationId}>
          <h3>{a.candidateName} <span className={`badge ${a.status}`}>{a.status.replace("_", " ")}</span></h3>
          <p className="muted">{a.candidateEmail} | Applied {new Date(a.appliedAt).toLocaleString()}</p>
          {a.coverNote && <p className="pre">{a.coverNote}</p>}

          <button className="btn-small" onClick={() => downloadResume(a.applicationId)}>Download resume</button>

          {NEXT[a.status].length > 0 ? (
            <select defaultValue="" onChange={(e) => changeStatus(a.applicationId, e.target.value)}>
              <option value="">Move to...</option>
              {NEXT[a.status].map((s) => <option key={s} value={s}>{s.replace("_", " ")}</option>)}
            </select>
          ) : (
            <span className="muted"> Final status</span>
          )}
        </div>
      ))}
    </>
  );
}
