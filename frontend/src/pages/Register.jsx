import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import api, { errorMessage } from "../api";

export default function Register() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "", role: "CANDIDATE" });
  const [error, setError] = useState("");

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      await api.post("/auth/register", form);
      navigate("/login");
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Register</h2>
      {error && <p className="error">{error}</p>}
      <input name="name" placeholder="Full name" value={form.name} onChange={onChange} required />
      <input name="email" type="email" placeholder="Email" value={form.email} onChange={onChange} required />
      <input name="password" type="password" placeholder="Password (min 8 characters)" value={form.password} onChange={onChange} required minLength={8} />
      <select name="role" value={form.role} onChange={onChange}>
        <option value="CANDIDATE">I am looking for a job</option>
        <option value="RECRUITER">I want to hire</option>
      </select>
      <button type="submit">Create account</button>
      <p className="muted">Already registered? <Link to="/login">Login</Link></p>
    </form>
  );
}
