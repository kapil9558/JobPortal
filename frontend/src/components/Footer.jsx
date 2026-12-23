import { Link } from "react-router-dom";

export default function Footer() {
  return (
    <footer className="footer">
      <div className="footer-inner">
        <div>
          <div className="footer-brand">JobPortal</div>
          <p>Find the right job faster. Search by skill, location and salary, and apply in one click.</p>
        </div>
        <div>
          <h4>Candidates</h4>
          <Link to="/">Browse jobs</Link>
          <Link to="/login">Login</Link>
          <Link to="/register">Create account</Link>
        </div>
        <div>
          <h4>Recruiters</h4>
          <Link to="/recruiter/post-job">Post a job</Link>
          <Link to="/login">Recruiter login</Link>
        </div>
        <div>
          <h4>Company</h4>
          <a href="#">About us</a>
          <a href="#">Contact</a>
          <a href="#">Privacy policy</a>
        </div>
      </div>
      <div className="footer-bottom">© {new Date().getFullYear()} JobPortal. All rights reserved.</div>
    </footer>
  );
}