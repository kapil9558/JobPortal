import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../api";

const emptyFilters = { keyword: "", skill: "", location: "", minSalary: "" };

const popularSkills = ["Java", "Python", "React", "Spring", "SQL", "Testing"];

const stats = [
  { icon: "👥", value: "10K+", label: "Active candidates" },
  { icon: "💼", value: "2K+", label: "Jobs posted" },
  { icon: "⏱️", value: "48 Hrs", label: "Average first response" },
];

const companies = ["Amazon", "Infosys", "TCS", "Wipro", "Zomato", "Flipkart", "Accenture", "Capgemini"];

const benefits = [
  { icon: "📞", title: "Apply and get calls fast", text: "Recruiters see your profile right after you apply and contact you directly." },
  { icon: "📍", title: "Jobs near you", text: "Filter by city and find openings in your locality that match your skills." },
  { icon: "🛡️", title: "Verified recruiters", text: "Every company is checked, so you only talk to genuine employers." },
];

const categories = [
  { icon: "💻", name: "Software", text: "Developers, testers and DevOps engineers", keyword: "developer" },
  { icon: "🧪", name: "QA Testing", text: "Manual and automation testing roles", keyword: "testing" },
  { icon: "📈", name: "Sales", text: "Field sales and business development", keyword: "sales" },
  { icon: "🚚", name: "Delivery", text: "Last-mile and logistics partners", keyword: "delivery" },
  { icon: "🎨", name: "Design", text: "UI/UX and graphic designers", keyword: "design" },
];

const cities = [
  { name: "Pune", count: "Software hub", img: "https://images.unsplash.com/photo-1715678710159-ee67d5bdba85?q=80&w=1935&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D", color: "linear-gradient(160deg,#1e3a8a,#3b4bc8)" },
  { name: "Mumbai", count: "Finance & media", img: "", color: "linear-gradient(160deg,#0f4c75,#1b8fd1)" },
  { name: "Bengaluru", count: "Tech capital", img: "https://images.unsplash.com/photo-1698332137428-3c4296198e8f?q=80&w=1974&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D", color: "linear-gradient(160deg,#312e81,#6366f1)" },
  { name: "Hyderabad", count: "IT & pharma", img: "https://images.unsplash.com/photo-1696941515998-d83f24967aca?q=80&w=1936&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D", color: "linear-gradient(160deg,#134e4a,#0d9488)" },
  { name: "Delhi NCR", count: "All industries", img: "https://images.unsplash.com/photo-1713729991304-d0b6c328560e?q=80&w=1986&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D", color: "linear-gradient(160deg,#1f2a44,#475a8a)" },
  { name: "Kolkata", count: "Culture & commerce", img: "https://images.unsplash.com/photo-1773555671444-1e89df83e672?q=80&w=1974&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D", color: "linear-gradient(160deg,#075985,#38bdf8)" },
];

const reviews = [
  { name: "Rohan Mehta", role: "HR Manager", text: "We closed several developer positions within a week. The candidates were relevant and quick to respond.", stars: 5 },
  { name: "Sneha Kulkarni", role: "Talent Lead", text: "Clean platform and very easy to post jobs. The applicant list helps us shortlist faster.", stars: 5 },
  { name: "Aman Verma", role: "Software Engineer", text: "I found my job here in two weeks. Searching by skill and salary saved a lot of time.", stars: 4 },
];

const faqs = [
  { q: "How do I apply for a job?", a: "Create a free account, open any job and click Apply. You can track the status in My Applications." },
  { q: "Is JobPortal free for candidates?", a: "Yes. Searching and applying for jobs is completely free for candidates." },
  { q: "How can recruiters post a job?", a: "Register as a recruiter, open Post a job, fill in the details and publish. You can close the job anytime from your dashboard." },
  { q: "Can I search by skill and salary?", a: "Yes. Use the search box to filter by title, skill, location and minimum salary." },
  { q: "How do I know the status of my application?", a: "Open My Applications after logging in. Every application shows its current status." },
];

export default function JobList() {
  const [filters, setFilters] = useState(emptyFilters);
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [error, setError] = useState("");
  const [openFaq, setOpenFaq] = useState(0);

  const load = async (f = filters, p = page) => {
    setError("");
    try {
      const params = { page: p, size: 10 };
      Object.entries(f).forEach(([k, v]) => { if (v !== "") params[k] = v; });
      const res = await api.get("/jobs", { params });
      setData(res.data);
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  // reload whenever the page number changes
  useEffect(() => { load(filters, page); /* eslint-disable-next-line */ }, [page]);

  const onChange = (e) => setFilters({ ...filters, [e.target.name]: e.target.value });

  const goJobs = () =>
    setTimeout(() => document.getElementById("jobs")?.scrollIntoView({ behavior: "smooth" }), 60);

  const run = (f) => {
    setFilters(f);
    if (page === 0) load(f, 0);
    else setPage(0);
    goJobs();
  };

  const search = (e) => {
    e.preventDefault();
    run(filters);
  };

  const reset = () => {
    setFilters(emptyFilters);
    if (page === 0) load(emptyFilters, 0);
    else setPage(0);
  };

  const formatMoney = (n) => "₹" + Number(n).toLocaleString("en-IN");

  return (
    <>
      {/* ---------- HERO ---------- */}
      <section className="bleed hero2">
        <span className="pill">👥 Thousands of candidates are looking for jobs right now</span>
        <h1>Find a job that matches your skills</h1>
        <p>Search by title, skill, location and salary. Apply in one click.</p>

        <form className="filters search-card" onSubmit={search}>
          <label className="field">
            <span>Job title</span>
            <input name="keyword" placeholder="e.g. Software developer" value={filters.keyword} onChange={onChange} />
          </label>
          <label className="field">
            <span>Skill</span>
            <input name="skill" placeholder="e.g. java" value={filters.skill} onChange={onChange} />
          </label>
          <label className="field">
            <span>Location</span>
            <input name="location" placeholder="e.g. Pune" value={filters.location} onChange={onChange} />
          </label>
          <label className="field">
            <span>Min salary</span>
            <input name="minSalary" type="number" min="0" placeholder="e.g. 300000" value={filters.minSalary} onChange={onChange} />
          </label>
          <div className="actions">
            <button type="submit">Search jobs</button>
            <button type="button" className="secondary" onClick={reset}>Reset</button>
          </div>
        </form>

        <div className="quick">
          <span className="quick-label">Popular:</span>
          {popularSkills.map((s) => (
            <button type="button" key={s} onClick={() => run({ ...emptyFilters, skill: s.toLowerCase() })}>{s}</button>
          ))}
        </div>
      </section>

      {/* ---------- STATS ---------- */}
      <section className="bleed band band-blue">
        <div className="stats">
          {stats.map((s) => (
            <div className="stat" key={s.label}>
              <div className="stat-icon">{s.icon}</div>
              <div>
                <div className="stat-value">{s.value}</div>
                <div className="stat-label">{s.label}</div>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* ---------- COMPANIES ---------- */}
      <section className="bleed band band-sky">
        <div className="logos">
          {companies.map((c) => <div className="logo-tile" key={c}>{c}</div>)}
        </div>
      </section>

      {/* ---------- JOB LIST ---------- */}
      <section id="jobs" className="block">
        <div className="section-title">
          <h2>Latest jobs</h2>
          <p className="muted">Fresh openings from verified companies</p>
        </div>

        {error && <p className="error">{error}</p>}
        {data.content.length === 0 && !error && <p className="muted center">No jobs found.</p>}

        {data.content.map((j) => (
          <div className="card job-card" key={j.id}>
            <div className="job-main">
              <h3><Link to={`/jobs/${j.id}`}>{j.title}</Link></h3>
              <p className="muted">
                <span className="job-company">{j.company}</span> · 📍 {j.location} ·{" "}
                <span className="job-salary">{formatMoney(j.minSalary)} – {formatMoney(j.maxSalary)}</span>
              </p>
              <div className="chips">
                {(j.skills || []).map((s) => <span className="chip" key={s}>{s}</span>)}
              </div>
            </div>
            <Link to={`/jobs/${j.id}`} className="view-btn">View details →</Link>
          </div>
        ))}

        {data.totalPages > 1 && (
          <div className="pager">
            <button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
            <span>Page {page + 1} of {data.totalPages}</span>
            <button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
          </div>
        )}
      </section>

      {/* ---------- BENEFITS ---------- */}
      <section className="bleed band band-soft">
        <div className="section-title">
          <h2>Get hired faster with JobPortal</h2>
          <p className="muted">Simple steps to find your next job.</p>
        </div>
        <div className="showcase">
          <div className="benefit-list">
            {benefits.map((b) => (
              <div className="benefit" key={b.title}>
                <div className="benefit-icon">{b.icon}</div>
                <div>
                  <h3>{b.title}</h3>
                  <p className="muted">{b.text}</p>
                </div>
              </div>
            ))}
          </div>
          <div className="showcase-visual">
            <div className="window">
              <div className="bar"><i /><i /><i /></div>
              <div className="win-title">Jobs matching your skills</div>
              {[["Java Developer", "Pune"], ["QA Engineer", "Goa"], ["Spring Boot Developer", "Mumbai"]].map(([t, l]) => (
                <div className="win-row" key={t}>
                  <div>
                    <b>{t}</b>
                    <span>📍 {l}</span>
                  </div>
                  <em>Apply</em>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* ---------- CATEGORIES ---------- */}
      <section className="block">
        <div className="section-title">
          <h2>Explore jobs by category</h2>
          <p className="muted">Access a wide range of roles in one place</p>
        </div>
        <div className="cat-grid">
          {categories.map((c) => (
            <div
              className="cat"
              key={c.name}
              role="button"
              tabIndex={0}
              onClick={() => run({ ...emptyFilters, keyword: c.keyword })}
              onKeyDown={(e) => e.key === "Enter" && run({ ...emptyFilters, keyword: c.keyword })}
            >
              <div className="cat-icon">{c.icon}</div>
              <h3>{c.name}</h3>
              <p className="muted">{c.text}</p>
              <div className="cat-line" />
            </div>
          ))}
        </div>
      </section>

      {/* ---------- CITIES ---------- */}
      <section className="bleed band band-white">
        <div className="section-title">
          <h2>Find jobs in top cities</h2>
          <p className="muted">Expand your search across India</p>
        </div>
        <div className="city-grid">
          {cities.map((c) => (
            <div
              className="city"
              key={c.name}
             style={{
  backgroundImage: `linear-gradient(180deg, rgba(15,23,42,0.05) 35%, rgba(15,23,42,0.88) 100%), url(${c.img}), ${c.color}`,
}}
              role="button"
              tabIndex={0}
              onClick={() => run({ ...emptyFilters, location: c.name })}
              onKeyDown={(e) => e.key === "Enter" && run({ ...emptyFilters, location: c.name })}
            >
              <h3>{c.name}</h3>
              <span>{c.count}</span>
            </div>
          ))}
        </div>
      </section>

      {/* ---------- REVIEWS ---------- */}
      <section className="block">
        <div className="section-title">
          <h2>What our users say</h2>
          <p className="muted">Recruiters and candidates who trust JobPortal</p>
        </div>
        <div className="review-grid">
          {reviews.map((r) => (
            <div className="review" key={r.name}>
              <div className="review-head">
                <div className="avatar">{r.name[0]}</div>
                <div>
                  <b>{r.name}</b>
                  <span>{r.role}</span>
                </div>
              </div>
              <p>{r.text}</p>
              <div className="stars">{"★".repeat(r.stars)}{"☆".repeat(5 - r.stars)}</div>
            </div>
          ))}
        </div>
      </section>

      {/* ---------- FAQ ---------- */}
      <section className="block faq-wrap">
        <div className="section-title">
          <h2>Frequently asked questions</h2>
          <p className="muted">Quick answers to common questions</p>
        </div>
        <div className="faq">
          {faqs.map((f, i) => (
            <div className={"faq-item" + (openFaq === i ? " open" : "")} key={f.q}>
              <button type="button" className="faq-q" onClick={() => setOpenFaq(openFaq === i ? -1 : i)}>
                <span>{f.q}</span>
                <span className="chev">⌄</span>
              </button>
              {openFaq === i && <p className="faq-a">{f.a}</p>}
            </div>
          ))}
        </div>
      </section>

      {/* ---------- CTA ---------- */}
      <section className="cta">
        <h2>Ready to take the next step?</h2>
        <p>Join JobPortal today, whether you are looking for a job or for talent.</p>
        <Link to="/register" className="light">Create free account</Link>
        <Link to="/recruiter/post-job" className="outline">Post a job</Link>
      </section>
    </>
  );
}