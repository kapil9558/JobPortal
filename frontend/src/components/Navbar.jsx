import { Link } from "react-router-dom";
import { clearAuth, getName, getRole, isLoggedIn } from "../auth";

export default function Navbar() {
  const role = getRole();

  const logout = () => {
    clearAuth();
    window.location.href = "/login";
  };

  return (
    <nav className="navbar">
      <Link to="/" className="brand">JobPortal</Link>
      <div className="nav-links">
        <Link to="/">Jobs</Link>
        {role === "CANDIDATE" && <Link to="/candidate/applications">My applications</Link>}
        {role === "RECRUITER" && <Link to="/recruiter/dashboard">Dashboard</Link>}
        {role === "RECRUITER" && <Link to="/recruiter/post-job">Post job</Link>}
        {isLoggedIn() ? (
          <>
            <span className="muted">Hi, {getName()}</span>
            <button className="btn-small" onClick={logout}>Logout</button>
          </>
        ) : (
          <>
            <Link to="/login">Login</Link>
            <Link to="/register">Register</Link>
          </>
        )}
      </div>
    </nav>
  );
}
