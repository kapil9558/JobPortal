import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import api, { errorMessage } from "../api";
import { getRole, isLoggedIn } from "../auth";

export default function JobDetail() {
  const { id } = useParams();
  const [job, setJob] = useState(null);
  const [file, setFile] = useState(null);
  const [note, setNote] = useState("");
  const [msg, setMsg] = useState({ text: "", ok: false });
  const [loadError, setLoadError] = useState("");

  useEffect(() => {
    api.get(`/jobs/${id}`).then((r) => setJob(r.data)).catch((e) => setLoadError(errorMessage(e)));
  }, [id]);

  const apply = async (e) => {
    e.preventDefault();
    if (!file) return setMsg({ text: "Please choose a PDF resume", ok: false });
    if (file.size > 2 * 1024 * 1024) return setMsg({ text: "File must be under 2 MB", ok: false });

    const fd = new FormData();
    fd.append("resume", file);
    fd.append("coverNote", note);
    try {
      // do NOT set Content-Type manually, the browser adds the multipart boundary
      await api.post(`/candidate/jobs/${id}/apply`, fd);
      setMsg({ text: "Applied successfully! Track it under My applications.", ok: true });
    } catch (err) {
      setMsg({ text: errorMessage(err), ok: false });
    }
  };

  if (loadError) return <p className="error">{loadError}</p>;
  if (!job) return <p>Loading...</p>;

  return (
    <div className="card">
      <h2>{job.title}</h2>
      <p className="muted">{job.company} | {job.location} | {job.minSalary} - {job.maxSalary} | {job.status}</p>
      <div>{job.skills.map((s) => <span className="chip" key={s}>{s}</span>)}</div>
      <p className="pre">{job.description}</p>

      {job.status === "OPEN" && getRole() === "CANDIDATE" && (
        <form onSubmit={apply} className="apply-box">
          <h3>Apply</h3>
          {msg.text && <p className={msg.ok ? "success" : "error"}>{msg.text}</p>}
          <input type="file" accept="application/pdf" onChange={(e) => setFile(e.target.files[0])} />
          <textarea rows="3" maxLength={1000} placeholder="Cover note (optional)" value={note} onChange={(e) => setNote(e.target.value)} />
          <button type="submit">Submit application</button>
        </form>
      )}
      {job.status === "OPEN" && !isLoggedIn() && (
        <p><Link to="/login">Login</Link> as a candidate to apply.</p>
      )}
      {job.status !== "OPEN" && <p className="error">This job is closed.</p>}
    </div>
  );
}
