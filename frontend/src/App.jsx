import { Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import Footer from "./components/Footer";
import ProtectedRoute from "./components/ProtectedRoute";

import JobList from "./pages/JobList";
import JobDetail from "./pages/JobDetail";
import Login from "./pages/Login";
import Register from "./pages/Register";
import MyApplications from "./pages/MyApplications";
import Dashboard from "./pages/Dashboard";
import PostJob from "./pages/PostJob";
import Applicants from "./pages/Applicants";

export default function App() {
  return (
    <>
      <Navbar />
      <main>
        <Routes>
          <Route path="/" element={<JobList />} />
          <Route path="/jobs/:id" element={<JobDetail />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route path="/my-applications" element={<ProtectedRoute><MyApplications /></ProtectedRoute>} />
          <Route path="/recruiter" element={<ProtectedRoute><Dashboard /></ProtectedRoute>} />
          <Route path="/recruiter/post-job" element={<ProtectedRoute><PostJob /></ProtectedRoute>} />
          <Route path="/recruiter/jobs/:id/applicants" element={<ProtectedRoute><Applicants /></ProtectedRoute>} />
        </Routes>
      </main>
      <Footer />
    </>
  );
}