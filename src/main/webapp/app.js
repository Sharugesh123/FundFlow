let page = "overview",
  hidden = false,
  pending = null;
const rupees = (n) => money(n / 100, 2);
function waves() {
  const lines = Array.from(
    { length: 30 },
    (_, i) =>
      `<path d="M-30 ${275 + i * 4} C180 ${80 + i * 9} 220 ${430 - i * 8} 390 ${180 - i * 4} S620 ${-50 + i * 12} 750 ${45 + i * 6}"/>`,
  ).join("");
  return `<svg class="waves" viewBox="0 0 660 280" preserveAspectRatio="none" aria-hidden="true"><g fill="none" stroke="currentColor" stroke-width="1.1">${lines}</g></svg>`;
}
function render() {
  if (!state.signedIn) {
    hidden = false;
    pending = null;
    loginView();
    return;
  }
  const a = state.account,
    overview = page === "overview";
  const total = (received) =>
    state.entries
      .slice(0, -1)
      .filter((r) => r.amount > 0 === received)
      .reduce((sum, r) => sum + Math.abs(r.amount), 0);
  const summary = `<section class="card pad quick"><h2>Transfer summary</h2><p>Excludes the opening credit</p><div class="row amount-line"><span>Received</span><strong class="positive">${hidden ? "••••" : rupees(total(true))}</strong></div><div class="row amount-line"><span>Sent</span><strong>${hidden ? "••••" : rupees(total(false))}</strong></div><button class="primary" data-page="statement">${icon("file-text")} Open statement</button></section>`;
  const nav = [
    ["overview", "Overview"],
    ["statement", "Statement"],
  ]
    .map(
      ([key, text]) =>
        `<button class="${key === page ? "active" : ""}" data-page="${key}">${text}</button>`,
    )
    .join("");
  $("#app").innerHTML =
    `<header><div class="container row">${template("brand")}<nav>${nav}</nav>
 <div class="inline profile">${avatar(a.name)}<span>${esc(a.name)}</span><button class="icon" data-logout aria-label="Sign out" title="Sign out">${icon("log-out")}</button></div></div></header>
 <main class="container"><div class="row intro wrap"><div><h1>${overview ? "Welcome, " + esc(a.name.split(" ")[0]) : "Account statement"}</h1>
 <p>${state.role === "Visitor" ? "Read-only demo" : "Practice account"} · Simulated funds only</p></div>
 ${overview ? (state.role === "Visitor" ? '<span class="tag">Sample account</span>' : "") : `<div class="inline"><button class="secondary" data-print>${icon("printer")} Print</button><button class="primary" data-csv>${icon("download")} Export CSV</button></div>`}</div>
 ${
   overview
     ? `<div class="top">
 <section class="balance">${waves()}<div class="row"><div class="inline">Available balance<button class="icon" data-hide aria-label="${hidden ? "Show" : "Hide"} balance">${icon(hidden ? "eye" : "eye-off")}</button></div><span class="currency">INR</span></div>
 <strong>${hidden ? "••••••••" : rupees(a.balance)}</strong>
 <div class="row bottom"><div><small>Account holder</small><b>${esc(a.name)}</b></div><div><small>Payment username</small><b>@${esc(a.username)}</b></div></div></section>
 ${
   state.role === "Visitor"
     ? summary
     : `<section class="card pad quick"><h2>Send money</h2><p>${localDemo ? "Choose a practice recipient or enter a username." : "Enter the username of another practice account."}</p>
 <div class="contacts">${
   localDemo
     ? [
         ["maya", "Maya Sen"],
         ["kabir", "Kabir Shah"],
         ["isha", "Isha Nair"],
         ["arjun", "Arjun Rao"],
       ]
         .filter(([user]) => user !== a.username)
         .slice(0, 3)
         .map(
           ([user, name], idx) =>
             `<button data-to="${user}">${avatar(name, [1, 2, 3][idx])}${esc(name.split(" ")[0])}</button>`,
         )
         .join("")
     : ""
 }
 <button data-to=""><span class="avatar">${icon("plus")}</span>Other</button></div>
 <button class="primary" data-to="">${icon("send")} New transfer</button></section>`
 }</div>`
     : `<div class="summary row wrap"><b>${esc(a.name)} · @${esc(a.username)}</b><b>Balance ${hidden ? "••••" : rupees(a.balance)}</b></div>`
 }
 ${template("statement")}<footer class="row"><span>FundFlow · Practice banking</span></footer></main>`;
  $("#history-title").textContent = overview
    ? "Recent transactions"
    : "All transactions";
  const rows = overview ? state.entries.slice(0, 5) : state.entries;
  $("#history").innerHTML =
    `<div class="scroll"><table><thead><tr><th>Transaction</th><th>Date</th><th>Type</th><th>Amount</th><th>Balance</th></tr></thead><tbody>${rows
      .map((r, i) => {
        const credit = r.amount > 0;
        return `<tr data-record><td><button class="name receipt" data-receipt="${i}">${avatar(r.party, r.party.charCodeAt(0) % 5)}<div>${esc(r.party)}<small>${esc(r.memo)}</small></div></button></td><td>${date(r.created_at)}</td><td><span class="tag ${credit ? "" : "debit"}">${credit ? "Received" : "Sent"}</span></td><td class="amount ${credit ? "positive" : ""}">${credit ? "+" : "−"}${rupees(Math.abs(r.amount))}</td><td>${hidden ? "••••" : rupees(r.running_balance)}</td></tr>`;
      })
      .join("")}</tbody></table></div>`;
  $(".search input").oninput = (e) => filterRows(e.target);
  filterRows($(".search input"));
}
function transferForm(values = {}) {
  show("Send money", template("transfer"));
  const form = modal.querySelector("form");
  for (const name of ["recipient", "amount", "memo"])
    form.elements[name].value = values[name] || "";
  form.elements[values.recipient ? "amount" : "recipient"].focus();
}
function clickAction(b) {
  const { new: key, to } = b.dataset;

  if (key === "register") show("Create demo account", template("register"));
  if (to !== undefined) transferForm({ recipient: to });
  if (b.hasAttribute("data-edit")) transferForm(pending);
  if (b.hasAttribute("data-hide")) {
    hidden = !hidden;
    render();
  }
  if (b.dataset.receipt !== undefined) {
    const r = state.entries[Number(b.dataset.receipt)];
    show(
      "Transaction details",
      `<div class="row amount-line"><span>${r.amount > 0 ? "From" : "To"}</span><b>${esc(r.party)}</b></div><div class="row amount-line"><span>Amount</span><b>${rupees(Math.abs(r.amount))}</b></div><div class="row amount-line"><span>Date</span><b>${date(r.created_at)}</b></div><p class="note">${esc(r.memo)}</p><br><small>Reference</small><p class="note">${esc(r.reference_id)}</p>`,
    );
  }
  if (b.hasAttribute("data-print")) window.print();
  if (b.hasAttribute("data-csv")) exportStatement();
}
function submitForm(action, x) {
  if (action === "transfer") {
    const recipient = x.recipient.trim().toLowerCase();
    if (!/^[a-z][a-z0-9_]{2,23}$/.test(recipient))
      return report(Error("Enter a valid username."));
    if (recipient === state.account.username)
      return report(Error("Choose another account."));
    if (!/^\d{1,8}(\.\d{1,2})?$/.test(x.amount))
      return report(Error("Enter rupees with up to two decimal places."));
    const amount = Math.round(Number(x.amount) * 100);
    if (amount > state.account.balance)
      return report(Error("Insufficient balance."));
    pending = { ...x, recipient, reference: crypto.randomUUID() };
    show(
      "Review transfer",
      `<form data-action="confirm"><div class="row"><p>Recipient</p><b>@${esc(recipient)}</b></div><div class="row"><p>Amount</p><b>${rupees(amount)}</b></div><div class="row"><p>Remaining</p><b>${rupees(state.account.balance - amount)}</b></div><p class="note">${esc(x.memo)}</p><button class="primary">Confirm transfer</button><button type="button" data-edit>Edit details</button></form>`,
    );
  } else if (action === "confirm")
    run("transfer", pending, "Transfer completed");
  else run(action, x, action === "register" ? "Account created" : "Signed in");
}
function exportStatement() {
  const safe = (v) =>
    '"' +
    String(v)
      .replace(/^[\s=+@-]/, "'$&")
      .replaceAll('"', '""') +
    '"';
  const rows = state.entries.map((r) =>
    [
      safe(r.created_at),
      safe(r.party),
      safe(r.memo),
      (r.amount / 100).toFixed(2),
      (r.running_balance / 100).toFixed(2),
      safe(r.reference_id),
    ].join(","),
  );
  const url = URL.createObjectURL(
    new Blob(
      [
        ["Date,Party,Note,Amount INR,Balance INR,Reference", ...rows].join(
          "\r\n",
        ),
      ],
      { type: "text/csv;charset=utf-8" },
    ),
  );
  const link = document.createElement("a");
  link.href = url;
  link.download = "fundflow-statement.csv";
  link.click();
  setTimeout(() => URL.revokeObjectURL(url), 2000);
}
run("session");
