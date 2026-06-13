/* ═══════════════════════════════════════════════════════════════
   WeatherPulse — App Logic
   ═══════════════════════════════════════════════════════════════ */

const API = "http://localhost:8085/api";

/* ── DOM Refs ──────────────────────────────────────────────── */
const $ = id => document.getElementById(id);
const searchForm      = $("searchForm");
const cityInput       = $("cityInput");
const saveBtn         = $("saveBtn");
const loadingBar      = $("loadingBar");
const toast           = $("toast");

// Hero
const heroCity        = $("hero-city");
const heroCountry     = $("hero-country");
const heroDatetime    = $("hero-datetime");
const heroCached      = $("hero-cached");
const heroEmoji       = $("hero-emoji");
const heroTemp        = $("hero-temp");
const heroCondition   = $("hero-condition");
const statHumidity    = $("stat-humidity");
const statWind        = $("stat-wind");
const statPressure    = $("stat-pressure");
const statFeels       = $("stat-feels");
const hourlyInner     = $("hourlyInner");

// Panels
const dailyForecast   = $("dailyForecast");
const alertsPanel     = $("alertsPanel");
const alertCountMain  = $("alertCountMain");
const weeklyList      = $("weeklyList");

// Sidebar
const locationsList      = $("locationsList");
const sidebarAlertSection= $("sidebarAlertSection");
const sidebarAlerts      = $("sidebarAlerts");
const alertCountBadge    = $("alertCountBadge");

let currentCity  = "";
let clockInterval = null;

/* ═══════════════════════════════════════════════════════════════
   EVENTS
   ═══════════════════════════════════════════════════════════════ */
searchForm.addEventListener("submit", e => {
  e.preventDefault();
  const city = cityInput.value.trim();
  if (city) { currentCity = city; loadCity(city); }
});

saveBtn.addEventListener("click", async () => {
  const city = cityInput.value.trim() || currentCity;
  if (!city) { showToast("Enter or search a city first.", "error"); return; }
  try {
    loadStart();
    await postJSON("/locations", { city });
    await loadLocations();
    showToast(`"${city}" saved to locations.`, "success");
  } catch (err) {
    showToast(err.message, "error");
  } finally {
    loadEnd();
  }
});

/* ═══════════════════════════════════════════════════════════════
   CORE LOADER
   ═══════════════════════════════════════════════════════════════ */
async function loadCity(city) {
  try {
    loadStart();
    cityInput.value = city;

    const [weather, forecast, alerts] = await Promise.all([
      getJSON(`/weather/current?city=${enc(city)}`),
      getJSON(`/forecast?city=${enc(city)}`),
      getJSON(`/alerts?city=${enc(city)}`)
    ]);

    applyWeather(weather);
    const days = aggregateByDay(forecast);
    renderHourly(forecast);
    renderDailyForecast(days);
    renderWeekly(days);
    renderAlerts(alerts);
    highlightLocation(city);
  } catch (err) {
    showToast(err.message, "error");
    resetHero();
  } finally {
    loadEnd();
  }
}

async function loadLocations() {
  try {
    const locs = await getJSON("/locations");
    renderLocations(locs);
  } catch {
    locationsList.innerHTML = `<p class="no-data-hint">Could not load locations.</p>`;
  }
}

/* ═══════════════════════════════════════════════════════════════
   RENDER — HERO
   ═══════════════════════════════════════════════════════════════ */
function applyWeather(w) {
  heroCity.textContent      = w.city;
  heroCountry.textContent   = w.country ? `, ${w.country}` : "";
  heroEmoji.textContent     = conditionEmoji(w.condition);
  heroTemp.textContent      = `${Math.round(w.temperature)}°`;
  heroCondition.textContent = w.condition;
  statHumidity.textContent  = `${w.humidity}%`;
  statWind.textContent      = `${w.windSpeed} m/s`;
  statPressure.textContent  = `${w.pressure} hPa`;
  statFeels.textContent     = `${Math.round(w.temperature)}°C`;   // OWM free doesn't expose feelsLike separately; reuse temp

  heroCached.textContent  = w.cached ? "Cached" : "Live";
  heroCached.className    = "hero-cached-tag " + (w.cached ? "cached" : "fresh");

  // Live clock
  startClock();

  // Theme sky
  applySkyTheme(w.condition);
}

function resetHero() {
  heroCity.textContent      = "— City not found —";
  heroCountry.textContent   = "";
  heroEmoji.textContent     = "❓";
  heroTemp.textContent      = "—";
  heroCondition.textContent = "—";
  [statHumidity, statWind, statPressure, statFeels].forEach(el => el.textContent = "—");
  heroCached.textContent    = "";
}

function startClock() {
  if (clockInterval) clearInterval(clockInterval);
  const tick = () => {
    heroDatetime.textContent = new Date().toLocaleString(undefined, {
      weekday: "short", month: "short", day: "numeric",
      hour: "2-digit", minute: "2-digit"
    });
  };
  tick();
  clockInterval = setInterval(tick, 30_000);
}

/* ═══════════════════════════════════════════════════════════════
   RENDER — HOURLY STRIP
   ═══════════════════════════════════════════════════════════════ */
function renderHourly(slots) {
  if (!slots?.length) {
    hourlyInner.innerHTML = `<div class="hourly-empty">No hourly data available.</div>`;
    return;
  }

  const nowMs    = Date.now();
  const maxSlots = 12; // show next 12 slots (~36 hrs at 3-hr intervals)
  const limited  = slots.slice(0, maxSlots);

  hourlyInner.innerHTML = limited.map((slot, i) => {
    const slotMs = new Date(slot.forecastTime).getTime();
    const isCurrent = i === 0 || Math.abs(slotMs - nowMs) < 2 * 3600_000;
    const time = new Date(slot.forecastTime).toLocaleTimeString(undefined, { hour: "2-digit", minute: "2-digit" });

    return `
      <div class="hourly-slot ${isCurrent && i === 0 ? "current-slot" : ""}" style="animation-delay:${i * 0.04}s">
        <span class="hourly-time">${i === 0 ? "Now" : time}</span>
        <span class="hourly-emoji">${conditionEmoji(slot.condition)}</span>
        <span class="hourly-temp">${Math.round(slot.temperature)}°</span>
        <span class="hourly-wind">💨 ${slot.windSpeed}m/s</span>
      </div>`;
  }).join("");
}

/* ═══════════════════════════════════════════════════════════════
   RENDER — 5-DAY FORECAST
   ═══════════════════════════════════════════════════════════════ */
function renderDailyForecast(days) {
  if (!days.length) {
    dailyForecast.innerHTML = `<div class="daily-empty">No forecast data.</div>`;
    return;
  }
  dailyForecast.innerHTML = days.slice(0, 5).map(day => `
    <div class="daily-card${day.isToday ? " today-card" : ""}">
      <span class="day-label">${day.isToday ? "Today" : day.short}</span>
      <span class="day-emoji">${conditionEmoji(day.condition)}</span>
      <span class="day-condition">${esc(day.condition)}</span>
      <span class="day-high">${day.high}°</span>
      <span class="day-low">${day.low}°</span>
      <div class="day-meta">
        <span>💧${day.avgHumidity}%</span>
        <span>💨${day.avgWind}m/s</span>
      </div>
    </div>
  `).join("");
}

/* ═══════════════════════════════════════════════════════════════
   RENDER — WEEKLY SUMMARY
   ═══════════════════════════════════════════════════════════════ */
function renderWeekly(days) {
  if (!days.length) {
    weeklyList.innerHTML = `<div class="no-data-hint">No data.</div>`;
    return;
  }
  weeklyList.innerHTML = days.slice(0, 7).map(day => `
    <div class="weekly-row${day.isToday ? " today-row" : ""}">
      <span class="weekly-day">${day.isToday ? "Today" : day.label}</span>
      <span class="weekly-icon">${conditionEmoji(day.condition)}</span>
      <span class="weekly-cond">${esc(day.condition)}</span>
      <div class="weekly-temps">
        <span class="w-high">${day.high}°</span>
        <span class="w-low">/${day.low}°</span>
      </div>
    </div>
  `).join("");
}

/* ═══════════════════════════════════════════════════════════════
   RENDER — ALERTS
   ═══════════════════════════════════════════════════════════════ */
function renderAlerts(alerts) {
  if (!alerts?.length) {
    alertsPanel.innerHTML = `<div class="no-data-hint">✅ No active alerts for this location.</div>`;
    alertCountMain.classList.add("hidden");
    sidebarAlertSection.style.display = "none";
    return;
  }

  alertCountMain.textContent = alerts.length;
  alertCountMain.classList.remove("hidden");
  alertCountBadge.textContent = alerts.length;
  sidebarAlertSection.style.display = "block";

  const rows = alerts.map(a => {
    const sev = String(a.severity).toUpperCase();
    return `
      <div class="alert-row sev-${sev}">
        <div class="alert-top-row">
          <span class="alert-sev-tag">${sev}</span>
          <span class="alert-type-text">${alertIcon(sev)} ${esc(a.alertType)}</span>
          <span class="alert-time">${fmtShort(a.createdAt)}</span>
        </div>
        <div class="alert-message">${esc(a.message)}</div>
      </div>`;
  }).join("");
  alertsPanel.innerHTML = rows;

  // Sidebar compact chips (show first 3)
  sidebarAlerts.innerHTML = alerts.slice(0, 3).map(a => {
    const sev = String(a.severity).toUpperCase();
    return `<div class="sidebar-alert-chip sev-${sev}">${alertIcon(sev)} ${esc(a.alertType)}</div>`;
  }).join("");
}

/* ═══════════════════════════════════════════════════════════════
   RENDER — LOCATIONS
   ═══════════════════════════════════════════════════════════════ */
function renderLocations(locs) {
  if (!locs.length) {
    locationsList.innerHTML = `<p class="no-data-hint">No saved locations yet.</p>`;
    return;
  }
  locationsList.innerHTML = locs.map(loc => `
    <div class="location-chip" data-id="${loc.id}" data-city="${esc(loc.city)}">
      <span class="loc-dot"></span>
      <span class="loc-label">${esc(loc.city)}${loc.country ? ", " + esc(loc.country) : ""}</span>
      <button class="loc-delete" data-id="${loc.id}" aria-label="Remove ${esc(loc.city)}">
        <svg viewBox="0 0 12 12" fill="none"><path d="M2 2l8 8M10 2l-8 8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
      </button>
    </div>
  `).join("");

  // Click chip → load city
  locationsList.querySelectorAll(".location-chip").forEach(chip => {
    chip.addEventListener("click", e => {
      if (e.target.closest(".loc-delete")) return;
      const city = chip.dataset.city;
      currentCity = city;
      loadCity(city);
    });
  });

  // Delete
  locationsList.querySelectorAll(".loc-delete").forEach(btn => {
    btn.addEventListener("click", async e => {
      e.stopPropagation();
      const id = btn.dataset.id;
      try {
        loadStart();
        await deleteReq(`/locations/${id}`);
        await loadLocations();
      } catch (err) {
        showToast(err.message, "error");
      } finally {
        loadEnd();
      }
    });
  });

  highlightLocation(currentCity);
}

function highlightLocation(city) {
  locationsList.querySelectorAll(".location-chip").forEach(chip => {
    chip.classList.toggle("active", chip.dataset.city.toLowerCase() === city.toLowerCase());
  });
}

/* ═══════════════════════════════════════════════════════════════
   SKY THEME
   ═══════════════════════════════════════════════════════════════ */
const SKY_THEMES = {
  clear:   "sky-clear",
  sunny:   "sky-clear",
  cloud:   "sky-clouds",
  overcast:"sky-clouds",
  fog:     "sky-clouds",
  mist:    "sky-clouds",
  rain:    "sky-rain",
  drizzle: "sky-rain",
  snow:    "sky-snow",
  blizzard:"sky-snow",
  thunder: "sky-storm",
  storm:   "sky-storm",
  haze:    "sky-clouds",
  wind:    "sky-clear",
};

function applySkyTheme(condition = "") {
  const c = condition.toLowerCase();
  const themeClass = Object.entries(SKY_THEMES).find(([k]) => c.includes(k))?.[1] ?? "sky-clear";
  document.body.className = themeClass;
}

/* ═══════════════════════════════════════════════════════════════
   AGGREGATION
   ═══════════════════════════════════════════════════════════════ */
function aggregateByDay(slots) {
  const todayKey = new Date().toISOString().slice(0, 10);
  const map = new Map();
  for (const s of slots) {
    const key = String(s.forecastTime).slice(0, 10);
    if (!map.has(key)) map.set(key, []);
    map.get(key).push(s);
  }
  return [...map.entries()]
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([key, items]) => {
      const temps  = items.map(i => i.temperature);
      const humid  = items.map(i => i.humidity);
      const winds  = items.map(i => i.windSpeed);
      const cnt = {};
      for (const i of items) cnt[i.condition] = (cnt[i.condition] || 0) + 1;
      const condition = Object.entries(cnt).sort((a,b) => b[1]-a[1])[0][0];
      const date = new Date(key + "T12:00:00");
      return {
        dateKey: key,
        isToday: key === todayKey,
        label:   date.toLocaleDateString(undefined, { weekday:"short", month:"short", day:"numeric" }),
        short:   date.toLocaleDateString(undefined, { weekday:"short" }),
        high:    Math.round(Math.max(...temps) * 10) / 10,
        low:     Math.round(Math.min(...temps) * 10) / 10,
        avgHumidity: Math.round(humid.reduce((a,b)=>a+b,0)/humid.length),
        avgWind:     Math.round(winds.reduce((a,b)=>a+b,0)/winds.length * 10) / 10,
        condition,
      };
    });
}

/* ═══════════════════════════════════════════════════════════════
   HTTP HELPERS
   ═══════════════════════════════════════════════════════════════ */
async function getJSON(path) {
  const res = await fetch(API + path);
  return handleRes(res);
}
async function postJSON(path, body) {
  const res = await fetch(API + path, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  return handleRes(res);
}
async function deleteReq(path) {
  const res = await fetch(API + path, { method: "DELETE" });
  if (!res.ok) {
    const d = await res.json().catch(() => null);
    throw new Error(d?.message || "Delete failed");
  }
}
async function handleRes(res) {
  const data = await res.json().catch(() => null);
  if (!res.ok) throw new Error(data?.message || `HTTP ${res.status}`);
  return data;
}

/* ═══════════════════════════════════════════════════════════════
   UI HELPERS
   ═══════════════════════════════════════════════════════════════ */
function loadStart() {
  loadingBar.classList.remove("hidden");
  loadingBar.classList.add("running");
}
function loadEnd() {
  loadingBar.classList.remove("running");
  setTimeout(() => loadingBar.classList.add("hidden"), 350);
}

let toastTimer = null;
function showToast(msg, type = "info") {
  toast.textContent = msg;
  toast.className = `toast toast-${type}`;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.add("hidden"), 3500);
}

function fmtShort(val) {
  if (!val) return "";
  return new Date(val).toLocaleString(undefined, {
    month: "short", day: "numeric", hour: "2-digit", minute: "2-digit"
  });
}

function enc(s)  { return encodeURIComponent(s); }
function esc(s)  {
  return String(s)
    .replace(/&/g,"&amp;").replace(/</g,"&lt;").replace(/>/g,"&gt;")
    .replace(/"/g,"&quot;").replace(/'/g,"&#039;");
}

/* ═══════════════════════════════════════════════════════════════
   CONDITION HELPERS
   ═══════════════════════════════════════════════════════════════ */
function conditionEmoji(c = "") {
  const s = c.toLowerCase();
  if (s.includes("thunder") || s.includes("storm"))   return "⛈️";
  if (s.includes("snow")    || s.includes("blizzard")) return "❄️";
  if (s.includes("sleet")   || s.includes("ice"))      return "🌨️";
  if (s.includes("rain")    || s.includes("shower"))   return "🌧️";
  if (s.includes("drizzle"))                            return "🌦️";
  if (s.includes("fog")     || s.includes("mist"))     return "🌫️";
  if (s.includes("haze")    || s.includes("smoke"))    return "🌁";
  if (s.includes("dust")    || s.includes("sand"))     return "🌪️";
  if (s.includes("overcast"))                          return "☁️";
  if (s.includes("cloud"))                             return "⛅";
  if (s.includes("partly"))                            return "🌤️";
  if (s.includes("wind"))                              return "💨";
  if (s.includes("clear")   || s.includes("sunny"))   return "☀️";
  return "🌤️";
}

function alertIcon(sev = "") {
  switch (sev.toUpperCase()) {
    case "CRITICAL": return "🔴";
    case "HIGH":     return "🟠";
    case "MEDIUM":   return "🟡";
    case "LOW":      return "🟢";
    default:         return "⚠️";
  }
}

/* ═══════════════════════════════════════════════════════════════
   BOOT
   ═══════════════════════════════════════════════════════════════ */
loadLocations();
startClock();
