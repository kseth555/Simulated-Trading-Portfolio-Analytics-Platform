const state = {
  token: localStorage.getItem("tp_token") || "",
  email: localStorage.getItem("tp_email") || "",
  userId: localStorage.getItem("tp_user_id") || "",
  chart: null,
  priceTimer: null,
};

const watchlist = ["AAPL", "MSFT", "GOOG", "TSLA", "AMZN", "NVDA"];

const el = {
  authScreen: document.getElementById("authScreen"),
  appShell: document.getElementById("appShell"),
  authHint: document.getElementById("authHint"),
  authState: document.getElementById("authState"),
  emailInput: document.getElementById("emailInput"),
  passwordInput: document.getElementById("passwordInput"),
  portfolioIdInput: document.getElementById("portfolioIdInput"),
  symbolInput: document.getElementById("symbolInput"),
  quantityInput: document.getElementById("quantityInput"),
  priceInput: document.getElementById("priceInput"),
  quoteBadge: document.getElementById("quoteBadge"),
  watchlist: document.getElementById("watchlist"),
  stockName: document.getElementById("stockName"),
  stockExchange: document.getElementById("stockExchange"),
  stockHigh: document.getElementById("stockHigh"),
  stockLow: document.getElementById("stockLow"),
  stockPrevClose: document.getElementById("stockPrevClose"),
  totalValue: document.getElementById("totalValue"),
  totalPnl: document.getElementById("totalPnl"),
  holdingsCount: document.getElementById("holdingsCount"),
  holdingsBody: document.getElementById("holdingsBody"),
  volatility: document.getElementById("volatility"),
  drawdown: document.getElementById("drawdown"),
  sharpe: document.getElementById("sharpe"),
  riskLevel: document.getElementById("riskLevel"),
  strategySuggestion: document.getElementById("strategySuggestion"),
  newsList: document.getElementById("newsList"),
  aiInsight: document.getElementById("aiInsight"),
  aiQuestionInput: document.getElementById("aiQuestionInput"),
  aiAnswer: document.getElementById("aiAnswer"),
  decisionBox: document.getElementById("decisionBox"),
  fullNameInput: document.getElementById("fullNameInput"),
  phoneInput: document.getElementById("phoneInput"),
  panInput: document.getElementById("panInput"),
  aadhaarInput: document.getElementById("aadhaarInput"),
  fundsInput: document.getElementById("fundsInput"),
  virtualBalance: document.getElementById("virtualBalance"),
  accountEmail: document.getElementById("accountEmail"),
  accountUserId: document.getElementById("accountUserId"),
  logBox: document.getElementById("logBox"),
};

function authHeaders() {
  return state.token ? { Authorization: `Bearer ${state.token}` } : {};
}

function persistAuth() {
  localStorage.setItem("tp_token", state.token || "");
  localStorage.setItem("tp_email", state.email || "");
  localStorage.setItem("tp_user_id", String(state.userId || ""));
}

function log(msg, data) {
  const t = new Date().toLocaleTimeString();
  const line = data ? `[${t}] ${msg}\n${JSON.stringify(data, null, 2)}\n` : `[${t}] ${msg}\n`;
  el.logBox.textContent = `${line}${el.logBox.textContent}`;
}

async function api(path, options = {}) {
  const res = await fetch(path, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...authHeaders(),
      ...(options.headers || {}),
    },
  });

  let body = null;
  try {
    body = await res.json();
  } catch {
    body = null;
  }

  if (!res.ok) {
    throw new Error(body?.error || `${res.status} ${res.statusText}`);
  }
  return body;
}

function readTradeInputs() {
  return {
    portfolioId: Number(el.portfolioIdInput.value || 1),
    symbol: el.symbolInput.value.trim().toUpperCase(),
    quantity: Number(el.quantityInput.value || 1),
  };
}

function switchShell(loggedIn) {
  el.authScreen.classList.toggle("hidden", loggedIn);
  el.appShell.classList.toggle("hidden", !loggedIn);
  el.authState.textContent = loggedIn ? `Signed in: ${state.email}` : "Not signed in";
}

function switchTab(id) {
  document.querySelectorAll(".tab-btn").forEach((b) => b.classList.toggle("active", b.dataset.tab === id));
  document.querySelectorAll(".tab-panel").forEach((p) => p.classList.toggle("active", p.id === id));
}

function renderWatchlist() {
  el.watchlist.innerHTML = "";
  watchlist.forEach((s) => {
    const pill = document.createElement("button");
    pill.className = "watch-pill";
    pill.textContent = s;
    pill.onclick = () => {
      el.symbolInput.value = s;
      run(loadStock);
    };
    el.watchlist.appendChild(pill);
  });
}

async function signup() {
  const payload = { email: el.emailInput.value.trim(), password: el.passwordInput.value };
  const data = await api("/api/auth/signup", { method: "POST", body: JSON.stringify(payload) });
  Object.assign(state, { token: data.token, email: data.email, userId: data.userId });
  persistAuth();
  switchShell(true);
  await postLoginBootstrap();
  log("Signup successful", { email: data.email, userId: data.userId });
}

async function login() {
  const payload = { email: el.emailInput.value.trim(), password: el.passwordInput.value };
  const data = await api("/api/auth/login", { method: "POST", body: JSON.stringify(payload) });
  Object.assign(state, { token: data.token, email: data.email, userId: data.userId });
  persistAuth();
  switchShell(true);
  await postLoginBootstrap();
  log("Login successful", { email: data.email, userId: data.userId });
}

function logout() {
  Object.assign(state, { token: "", email: "", userId: "" });
  persistAuth();
  if (state.priceTimer) clearInterval(state.priceTimer);
  switchShell(false);
  log("Logged out");
}

async function loadStock() {
  const { symbol } = readTradeInputs();
  const [quote, details, history] = await Promise.all([
    api(`/api/market-data/price?symbol=${encodeURIComponent(symbol)}`),
    api(`/api/market-data/details?symbol=${encodeURIComponent(symbol)}`),
    api(`/api/market-data/history?symbol=${encodeURIComponent(symbol)}`),
  ]);

  el.priceInput.value = quote.price;
  el.quoteBadge.textContent = `${quote.symbol}: ${quote.price} (${details.source})`;
  el.stockName.textContent = details.name;
  el.stockExchange.textContent = details.exchange;
  el.stockHigh.textContent = details.dayHigh;
  el.stockLow.textContent = details.dayLow;
  el.stockPrevClose.textContent = details.previousClose;

  renderChart(history, symbol);
  log("Stock loaded", { symbol, quote: quote.price, points: history.length });
}

function renderChart(points, symbol) {
  const ctx = document.getElementById("stockChart");
  const labels = points.map((p) => p.index);
  const values = points.map((p) => Number(p.close));

  if (state.chart) {
    state.chart.destroy();
  }

  state.chart = new Chart(ctx, {
    type: "line",
    data: {
      labels,
      datasets: [{
        label: `${symbol} Price`,
        data: values,
        borderColor: "#57d6ff",
        backgroundColor: "rgba(87,214,255,.15)",
        borderWidth: 2,
        fill: true,
        tension: .25,
        pointRadius: 0,
      }],
    },
    options: {
      responsive: true,
      plugins: { legend: { labels: { color: "#dce9fa" } } },
      scales: {
        x: { ticks: { color: "#9fb7d1" }, grid: { color: "rgba(100,130,160,.14)" } },
        y: { ticks: { color: "#9fb7d1" }, grid: { color: "rgba(100,130,160,.14)" } },
      },
    },
  });
}

async function placeTrade(type) {
  const payload = readTradeInputs();
  const tx = await api(`/api/portfolio/${type}`, { method: "POST", body: JSON.stringify(payload) });
  log(`${type.toUpperCase()} successful`, tx);
  await Promise.all([refreshPortfolio(), refreshAccount(), loadStock()]);
}

function renderSummary(summary) {
  el.totalValue.textContent = summary.totalValue;
  el.totalPnl.textContent = summary.totalPnl;
  el.holdingsCount.textContent = summary.holdings.length;
  el.holdingsBody.innerHTML = "";
  summary.holdings.forEach((h) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `<td>${h.symbol}</td><td>${h.quantity}</td><td>${h.avgPrice}</td><td>${h.currentPrice}</td><td>${h.marketValue}</td><td>${h.unrealizedPnl}</td>`;
    el.holdingsBody.appendChild(tr);
  });
}

async function refreshPortfolio() {
  const { portfolioId, symbol } = readTradeInputs();
  const [summary, analytics, strategy] = await Promise.all([
    api(`/api/portfolio/${portfolioId}/summary`),
    api(`/api/analytics/${encodeURIComponent(symbol)}`),
    api(`/api/strategy/${portfolioId}/evaluate?symbol=${encodeURIComponent(symbol)}`),
  ]);

  renderSummary(summary);
  el.volatility.textContent = analytics.volatility;
  el.drawdown.textContent = analytics.maxDrawdown;
  el.sharpe.textContent = analytics.sharpeRatio;
  el.riskLevel.textContent = strategy.riskLevel;
  el.strategySuggestion.textContent = strategy.suggestion;
  log("Portfolio analytics refreshed", { totalValue: summary.totalValue, risk: strategy.riskLevel });
}

function renderNews(news) {
  el.newsList.innerHTML = "";
  news.headlines.forEach((h) => {
    const li = document.createElement("li");
    const sev = /war|sanction|crash|sell-off|volatility/i.test(h) ? "High" : "Medium";
    li.innerHTML = `<strong>[${sev}]</strong> ${h}`;
    el.newsList.appendChild(li);
  });
  el.aiInsight.textContent = news.aiInterpretation;
}

async function refreshNews() {
  const { symbol } = readTradeInputs();
  const news = await api(`/api/news-ai/insights?symbol=${encodeURIComponent(symbol)}`);
  renderNews(news);
  log("News refreshed", { symbol, headlines: news.headlines.length });
}

async function refreshDecision() {
  const { portfolioId, symbol } = readTradeInputs();
  const decision = await api(`/api/decision-support/${portfolioId}?symbol=${encodeURIComponent(symbol)}`);
  el.decisionBox.textContent = JSON.stringify(decision, null, 2);
  renderSummary(decision.portfolio);
  renderNews(decision.newsAi);
  el.riskLevel.textContent = decision.strategy.riskLevel;
  el.strategySuggestion.textContent = decision.strategy.suggestion;
  log("Decision support snapshot generated", { risk: decision.strategy.riskLevel });
}

async function askAi() {
  const { portfolioId, symbol } = readTradeInputs();
  const payload = {
    question: el.aiQuestionInput.value.trim(),
    portfolioId,
    symbol,
  };
  const answer = await api("/api/ai-ask", { method: "POST", body: JSON.stringify(payload) });
  el.aiAnswer.textContent = answer.answer;
  log("AI ask answered", { source: answer.source });
}

async function refreshAccount() {
  const profile = await api("/api/account/me");
  el.accountEmail.textContent = profile.email;
  el.accountUserId.textContent = profile.userId;
  el.virtualBalance.textContent = profile.virtualBalance;
  el.fullNameInput.value = profile.fullName || "";
  el.phoneInput.value = profile.phone || "";
  el.panInput.value = profile.pan || "";
  el.aadhaarInput.value = profile.aadhaar || "";
  log("Account loaded", { balance: profile.virtualBalance });
}

async function saveProfile() {
  const payload = {
    fullName: el.fullNameInput.value.trim(),
    phone: el.phoneInput.value.trim(),
    pan: el.panInput.value.trim(),
    aadhaar: el.aadhaarInput.value.trim(),
  };
  const profile = await api("/api/account/me", { method: "PUT", body: JSON.stringify(payload) });
  el.virtualBalance.textContent = profile.virtualBalance;
  log("Profile updated", { fullName: profile.fullName });
}

async function addFunds() {
  const amount = Number(el.fundsInput.value || 0);
  const profile = await api("/api/account/add-funds", {
    method: "POST",
    body: JSON.stringify({ amount }),
  });
  el.virtualBalance.textContent = profile.virtualBalance;
  log("Simulation money loaded", { amount, balance: profile.virtualBalance });
}

function bindTabs() {
  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => switchTab(btn.dataset.tab));
  });
}

function bindActions() {
  document.getElementById("signupBtn").onclick = () => run(signup);
  document.getElementById("loginBtn").onclick = () => run(login);
  document.getElementById("logoutBtn").onclick = logout;
  document.getElementById("loadStockBtn").onclick = () => run(loadStock);
  document.getElementById("buyBtn").onclick = () => run(() => placeTrade("buy"));
  document.getElementById("sellBtn").onclick = () => run(() => placeTrade("sell"));
  document.getElementById("summaryBtn").onclick = () => run(refreshPortfolio);
  document.getElementById("analyticsBtn").onclick = () => run(refreshPortfolio);
  document.getElementById("strategyBtn").onclick = () => run(refreshPortfolio);
  document.getElementById("newsBtn").onclick = () => run(refreshNews);
  document.getElementById("decisionBtn").onclick = () => run(refreshDecision);
  document.getElementById("askAiBtn").onclick = () => run(askAi);
  document.getElementById("saveProfileBtn").onclick = () => run(saveProfile);
  document.getElementById("addFundsBtn").onclick = () => run(addFunds);
  document.getElementById("clearLogBtn").onclick = () => { el.logBox.textContent = "Console cleared."; };
}

async function postLoginBootstrap() {
  switchTab("tradeTab");
  renderWatchlist();
  await Promise.all([loadStock(), refreshPortfolio(), refreshNews(), refreshAccount()]);
  if (state.priceTimer) clearInterval(state.priceTimer);
  state.priceTimer = setInterval(() => run(loadStock, true), 60000);
}

async function run(fn, silent = false) {
  try {
    await fn();
    if (el.authHint) el.authHint.textContent = "";
  } catch (err) {
    log("Request failed", { message: err.message });
    if (!silent) {
      if (el.authHint && !state.token) {
        el.authHint.textContent = err.message;
      } else {
        alert(err.message);
      }
    }
  }
}

(async function init() {
  bindTabs();
  bindActions();
  switchShell(Boolean(state.token));

  try {
    const health = await api("/actuator/health", { headers: {} });
    log("Backend status", health);
  } catch {
    log("Backend unavailable");
  }

  if (state.token) {
    await run(postLoginBootstrap, true);
  }
})();
