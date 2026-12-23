import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api, { errorMessage } from "../api";

export default function PostJob() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    title: "", description: "", company: "", location: "",
    minSalary: "", maxSalary: "", skills: "",
  });
  const [error, setError] = useState("");

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    const body = {
      ...form,
      minSalary: Number(form.minSalary),
      maxSalary: Number(form.maxSalary),
      skills: form.skills.split(",").map((s) => s.trim()).filter(Boolean),
    };
    try {
      await api.post("/recruiter/jobs", body);
      navigate("/recruiter/dashboard");
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Post a job</h2>
      {error && <p className="error">{error}</p>}
      <input name="title" placeholder="Job title" value={form.title} onChange={onChange} required />
      <input name="company" placeholder="Company" value={form.company} onChange={onChange} required />
      <input name="location" placeholder="Location" value={form.location} onChange={onChange} required />
      <input name="minSalary" type="number" min="1" placeholder="Minimum salary" value={form.minSalary} onChange={onChange} required />
      <input name="maxSalary" type="number" min="1" placeholder="Maximum salary" value={form.maxSalary} onChange={onChange} required />
      <input name="skills" placeholder="Skills, comma separated (java, spring boot, mysql)" value={form.skills} onChange={onChange} required />
      <textarea name="description" rows="6" placeholder="Job description" value={form.description} onChange={onChange} required />
      <button type="submit">Publish job</button>
    </form>
  );
}
