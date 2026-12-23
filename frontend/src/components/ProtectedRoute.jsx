import { Navigate } from "react-router-dom";
import { getRole, isLoggedIn } from "../auth";

// Hides pages in the UI only. Real security is enforced by the backend.
export default function ProtectedRoute({ role, children }) {
  if (!isLoggedIn()) return <Navigate to="/login" />;
  if (role && role !== getRole()) return <Navigate to="/" />;
  return children;
}
