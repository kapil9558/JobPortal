import { useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../api";
import { saveAuth } from "../auth";

export default function Login() {
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const { data } = await api.post("/auth/login", form);
      saveAuth(data);
      // full reload so the navbar re-reads the saved role
      window.location.href = data.role === "RECRUITER" ? "/recruiter/dashboard" : "/";
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Login</h2>
      {error && <p className="error">{error}</p>}
      <input name="email" type="email" placeholder="Email" value={form.email} onChange={onChange} required />
      <input name="password" type="password" placeholder="Password" value={form.password} onChange={onChange} required />
      <button type="submit">Login</button>
      <p className="muted">No account? <Link to="/register">Register</Link></p>
    </form>
  );
}
