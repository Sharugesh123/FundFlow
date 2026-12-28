const $ = (s) => document.querySelector(s);
const icon = (name) =>
  `<svg class="ico" aria-hidden="true"><use href="#i-${name}"></use></svg>`;
const esc = (value) =>
  String(value ?? "").replace(
    /[&<>"']/g,
    (c) =>
      ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[
        c
      ],
  );
const initials = (name) =>
  esc(
    name
      .split(/\s+/)
      .slice(0, 2)
      .map((s) => s[0])
      .join("")
      .toUpperCase(),
  );
const avatar = (name, idx = 0) =>
  `<span class="avatar c${idx % 5}">${initials(name)}</span>`;
const money = (value, places = 0) =>
  "₹" +
  Number(value).toLocaleString("en-IN", {
    minimumFractionDigits: places,
    maximumFractionDigits: 2,
  });
const day = (n = 0) =>
  new Date(Date.now() + 19800000 + n * 86400000).toISOString().slice(0, 10);
const date = (s) =>
  new Date(s.slice(0, 10) + "T12:00:00").toLocaleDateString("en-GB", {
    day: "numeric",
    month: "short",
    year: "numeric",
  });
const template = (id) => $("#tpl-" + id).innerHTML;
const modal = $("dialog");

const localDemo = document.body.dataset.mode !== "false";
let state,
  busy = false,
  timer;
let csrf = document.querySelector('meta[name="csrf"]')?.content;
async function api(action, values = {}) {
  const res = await fetch("api", {
    method: "POST",
    headers: { "X-CSRF-Token": csrf },
    body: new URLSearchParams({ ...values, action }),
  });
  csrf = res.headers.get("X-CSRF-Token") || csrf;
  const data = await res.json();
  if (
    res.status === 401 ||
    (res.status === 403 && data.error?.includes("Session changed"))
  ) {
    if (action !== "session") {
      location.reload();
      throw Error("Session expired.");
    }
    modal.close();
    state = { signedIn: false };
    render();
  }
  if (!res.ok) throw Error(data.error || "Please refresh and try again.");
  return data;
}
function notify(msg) {
  clearTimeout(timer);
  $("#toast").textContent = msg;
  $("#toast").hidden = false;
  timer = setTimeout(() => ($("#toast").hidden = true), 3700);
}
function show(title, html) {
  modal.innerHTML = `<div class="row"><h2>${esc(title)}</h2><button type="button" class="icon" data-close aria-label="Close">${icon("x")}</button></div>${html}<div class="error" role="alert"></div>`;
  if (!modal.open) modal.showModal();
}
function report(e) {
  const el = modal.open ? modal.querySelector(".error") : $("#app .error");
  if (el) el.textContent = e.message;
  else notify(e.message);
}
async function run(action, fields = {}, message = "") {
  if (busy) return;
  busy = true;
  try {
    state = await api(action, fields);
    modal.close();
    if (["login", "register", "logout", "visitor"].includes(action))
      page = "overview";
    render();
    if (message) notify(message);
  } catch (e) {
    if (!state) {
      $("#app").innerHTML =
        '<p class="empty">Unable to load the workspace. Refresh and check your connection or database.</p>';
    }
    report(e);
  } finally {
    busy = false;
  }
}
document.addEventListener("click", (e) => {
  const b = e.target.closest("button");
  if (!b || busy) return;
  if (b.hasAttribute("data-visitor")) run("visitor");
  else if (b.hasAttribute("data-close")) modal.close();
  else if (b.dataset.page) {
    page = b.dataset.page;
    modal.close();
    render();
    window.scrollTo(0, 0);
  } else if (b.hasAttribute("data-logout")) run("logout");
  else clickAction(b);
});
document.addEventListener("submit", (e) => {
  e.preventDefault();
  if (!busy)
    submitForm(
      e.target.dataset.action,
      Object.fromEntries(new FormData(e.target)),
      e.target,
    );
});
function loginView() {
  $("#app").innerHTML = template("login");
}
function filterRows(input) {
  const query = input.value.toLowerCase().trim();
  let count = 0;
  document.querySelectorAll("tbody tr[data-record]").forEach((row) => {
    row.hidden = !row.textContent.toLowerCase().includes(query);
    if (!row.hidden) count++;
  });
  $("#no-results").hidden = count > 0;
}

window.addEventListener("pageshow", (event) => {
  if (event.persisted) location.reload();
});
