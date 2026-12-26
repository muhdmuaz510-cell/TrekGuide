(() => {
  const D = window.TG_DATA;
  const STORE_KEY = "trekguide_web_state_v1";

  const esc = (s) =>
    String(s ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");

  const hashPwd = (pwd) => {
    let h = 2166136261;
    const str = "tg_salt:" + pwd;
    for (let i = 0; i < str.length; i++) {
      h ^= str.charCodeAt(i);
      h += (h << 1) + (h << 4) + (h << 7) + (h << 8) + (h << 24);
    }
    return "tg_" + (h >>> 0).toString(16);
  };

  const fmtTime = (sec) => {
    const h = Math.floor(sec / 3600);
    const m = Math.floor((sec % 3600) / 60);
    const s = sec % 60;
    return h > 0 ? `${h}h ${String(m).padStart(2, "0")}m` : `${String(m).padStart(2, "0")}m ${String(s).padStart(2, "0")}s`;
  };
  const fmtMins = (mins) => (mins >= 60 ? `${Math.floor(mins / 60)}h ${mins % 60 ? (mins % 60) + "m" : ""}`.trim() : `${mins}m`);
  const fmtDate = (ms) => new Date(ms).toLocaleDateString("en-MY", { day: "2-digit", month: "short", year: "numeric" });
  const levelFor = (pts) => [...D.LEVELS].reverse().find((l) => pts >= l.min) || D.LEVELS[0];

  const PALETTES = {
    kinabalu: ["#1A3A4A", "#3E6E7C", "#D9C6A3", "#123027", "#0A1F19"],
    broga: ["#284D3D", "#6B8E56", "#E7D080", "#2D593D", "#173828"],
    mossy: ["#0E2C23", "#2A5E47", "#8EB889", "#1A4332", "#0C2319"],
    tabur: ["#223640", "#5A746E", "#CFC8B4", "#2F4A3E", "#162820"],
    datuk: ["#163D32", "#3E755B", "#CBE08B", "#234D39", "#0F2B1F"],
    angsi: ["#194235", "#427A58", "#A7CB85", "#1F4E3A", "#102D20"],
    penang: ["#1B4B59", "#4D8A82", "#E8DEB3", "#2B604A", "#123426"],
    ledang: ["#1F3834", "#4C6E58", "#BFD48E", "#224234", "#0E241C"],
    hibiscus: ["#3D1D24", "#8A2E3B", "#F29B7E", "#1B4B35", "#0E2C1F"],
    rafflesia: ["#2B1917", "#6B2D24", "#D9875D", "#174430", "#0D2419"],
    frim: ["#11392B", "#34734E", "#B7D879", "#1B4B35", "#0D291E"],
    rinjani: ["#1A374D", "#406882", "#6998AB", "#144552", "#0B252E"],
    bromo: ["#3B2820", "#8C5332", "#E9B384", "#4A3125", "#211612"],
    ijen: ["#102A38", "#1F6E78", "#7BE3D6", "#133A42", "#0A1E24"],
    inthanon: ["#283C4F", "#608294", "#F1E3CB", "#2B4C41", "#162A24"],
    kradueng: ["#4A2525", "#9C4D3B", "#E8B07C", "#2C4532", "#16241B"],
    krabi: ["#0E4D5C", "#2E8A99", "#BCE6D9", "#1B5B4A", "#0E3328"],
    bukit_timah: ["#124734", "#3E8E63", "#C6E59F", "#1B5139", "#0E2C1F"],
    macritchie: ["#16484E", "#3A837B", "#B5DFCA", "#194B3E", "#0B2922"],
    fansipan: ["#22304A", "#4B6684", "#DCE5EB", "#253C45", "#122126"],
    langbiang: ["#233B34", "#4F7A61", "#D9E3B8", "#264739", "#13261F"],
    pulag: ["#27264D", "#6E5773", "#F2C6A0", "#2A3B47", "#131F26"],
    apo: ["#2D2B24", "#6C6348", "#D5C47C", "#2D3F2A", "#152115"]
  };

  const countryFor = (st) => (D.FOREIGN_COUNTRIES.includes(st) ? st : "Malaysia");
  const flagFor = (c) => ({ Malaysia: "🇲🇾", Indonesia: "🇮🇩", Thailand: "🇹🇭", Singapore: "🇸🇬", Vietnam: "🇻🇳", Philippines: "🇵🇭" }[c] || "🌏");
  const fmtCoords = (lat, lng) => `${Math.abs(lat).toFixed(4)}° ${lat >= 0 ? "N" : "S"}, ${Math.abs(lng).toFixed(4)}° ${lng >= 0 ? "E" : "W"}`;

  function scenicSvg(theme, cls = "") {
    const p = PALETTES[theme] || PALETTES.broga;
    const rid = Math.random().toString(36).slice(2, 7);
    const gid = "g_" + theme + "_" + rid;
    const sid = "s_" + theme + "_" + rid;
    return `<svg class="${cls}" viewBox="0 0 400 220" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
      <defs>
        <linearGradient id="${gid}" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="${p[0]}"/>
          <stop offset="55%" stop-color="${p[1]}"/>
          <stop offset="100%" stop-color="${p[2]}"/>
        </linearGradient>
        <linearGradient id="${sid}" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#000" stop-opacity="0"/>
          <stop offset="50%" stop-color="#000" stop-opacity="0.1"/>
          <stop offset="100%" stop-color="#000" stop-opacity="0.62"/>
        </linearGradient>
      </defs>
      <rect width="400" height="220" fill="url(#${gid})"/>
      <circle cx="298" cy="62" r="24" fill="#FFF8DC" opacity="0.65"/>
      <path d="M0 128 L66 96 L138 118 L216 70 L290 105 L354 84 L400 108 L400 220 L0 220 Z" fill="${p[1]}" opacity="0.65"/>
      <path d="M0 150 L74 118 L152 138 L242 96 L328 132 L400 120 L400 220 L0 220 Z" fill="${p[3]}" opacity="0.9"/>
      <path d="M0 174 Q110 142 215 180 T400 152 L400 220 L0 220 Z" fill="${p[4]}"/>
      <path d="M242 100 C226 126 270 136 218 160 C176 178 242 198 192 220" stroke="#B7D879" stroke-width="3" fill="none" opacity="0.6"/>
      <rect width="400" height="220" fill="url(#${sid})"/>
    </svg>`;
  }

  function logoMark() {
    return `<div class="brand-mark"><svg width="26" height="26" viewBox="0 0 28 28" aria-hidden="true">
      <circle cx="19" cy="8" r="3" fill="#B7D879"/>
      <path d="M11 22 L19 10 L25 22 Z" fill="#4F8B5B"/>
      <path d="M3 22 L12 6 L21 22 Z" fill="#F7F8F2"/>
      <path d="M12 10 C10 14 15 15 11 22" stroke="#174B35" stroke-width="2" fill="none"/>
    </svg></div>`;
  }

  function seedState() {
    const now = Date.now();
    const day = 86400000;
    return {
      dark: false,
      collapsed: false,
      language: "English",
      notifPrefs: { weather: true, reminders: true, bookings: true, achievements: true },
      privacy: { shareLoc: true, publicProfile: true },
      currentUserId: null,
      explicitAuth: false,
      users: [
        { id: "u_demo", name: "Farid Hakim", email: D.DEMO_EMAIL, pwdHash: hashPwd(D.DEMO_PASS), plan: "PREMIUM", ecoPoints: 1320, fitness: "Intermediate", avatar: null, emergencyName: "Aina Hakim", emergencyPhone: "+60 12-345 6789" },
        { id: "u_siti", name: "Siti Zulaikha", email: "siti@demo.my", pwdHash: hashPwd("Demo#1"), plan: "FREE", ecoPoints: 2480, fitness: "Advanced", avatar: null, emergencyName: "-", emergencyPhone: "-" },
        { id: "u_chong", name: "Chong Jun Hao", email: "chong@demo.my", pwdHash: hashPwd("Demo#1"), plan: "FREE", ecoPoints: 1960, fitness: "Advanced", avatar: null, emergencyName: "-", emergencyPhone: "-" },
        { id: "u_pravin", name: "Pravin Nair", email: "pravin@demo.my", pwdHash: hashPwd("Demo#1"), plan: "FREE", ecoPoints: 1640, fitness: "Intermediate", avatar: null, emergencyName: "-", emergencyPhone: "-" }
      ],
      trails: JSON.parse(JSON.stringify(D.TRAILS)),
      guides: JSON.parse(JSON.stringify(D.GUIDES)),
      sessions: [
        { id: "s1", trailId: "gunung_datuk", trailName: "Gunung Datuk", date: now - 2 * day, km: 4.6, sec: 9180, elev: 475, spd: 1.8, diff: "Moderate", cp: "Start → Bamboo Camp → Boulder Ladder → Summit" },
        { id: "s2", trailId: "bukit_gasing", trailName: "Bukit Gasing", date: now - 5 * day, km: 5.4, sec: 6120, elev: 235, spd: 3.2, diff: "Easy", cp: "Arch Gate → Suspension Bridge → Watch Tower" },
        { id: "s3", trailId: "bukit_broga", trailName: "Bukit Broga", date: now - 11 * day, km: 3.8, sec: 5400, elev: 290, spd: 2.5, diff: "Easy", cp: "Trailhead → Peak 1 → Peak 2 → Peak 3" },
        { id: "s4", trailId: "cameron_mossy", trailName: "Cameron Mossy Forest", date: now - 24 * day, km: 6.8, sec: 11400, elev: 580, spd: 2.1, diff: "Moderate", cp: "Boardwalk → Mossy Ridge → Irau Junction" },
        { id: "s5", trailId: "gunung_angsi", trailName: "Gunung Angsi", date: now - 38 * day, km: 9.2, sec: 14760, elev: 640, spd: 2.2, diff: "Moderate", cp: "Ulu Bendul → Sungai Batang → Summit" }
      ],
      bookings: [
        { id: "b1", guideId: "g_fitri", guideName: "Ahmad Fitri", trailName: "Mount Kinabalu", date: now + 18 * day, people: 2, total: 760, status: "Confirmed", notes: "2D1N briefing requested." },
        { id: "b2", guideId: "g_aisyah", guideName: "Nur Aisyah", trailName: "Cameron Mossy Forest", date: now + 6 * day, people: 3, total: 480, status: "Pending", notes: "Flora photography stops." }
      ],
      alerts: [],
      checklist: [],
      wearable: { connected: true, name: "TrekBeacon Mini S2", battery: 84, gps: true, sos: true },
      earnedBadges: ["first_adventure", "trail_explorer", "eco_warrior"],
      savedPlans: [],
      subHistory: [{ id: "sh1", plan: "Premium Trekker", price: 14.99, status: "Active", action: "Plan activation", date: now - 12 * day }],
      notifications: [
        { id: "n1", title: "Upcoming Trek: Mossy Forest", msg: "Your booking with Nur Aisyah is pending confirmation.", cat: "Booking", date: now - 7200000, read: false },
        { id: "n2", title: "Thunderstorm Warning (Sample)", msg: "Selangor ridges expect afternoon rain after 1:00 PM.", cat: "Weather", date: now - 18000000, read: false },
        { id: "n3", title: "Badge Unlocked: Trail Explorer!", msg: "You earned +200 Eco Points for exploring 3 trails.", cat: "Achievement", date: now - 2 * day, read: false },
        { id: "n4", title: "Premium Plan Active", msg: "Preview membership enabled — no real payment was charged.", cat: "Subscription", date: now - 12 * day, read: true }
      ],
      posts: [
        { id: "p1", author: "Siti Zulaikha", initials: "SZ", role: "Summit Champion", trail: "Mount Kinabalu", cat: "Trip Report", text: "Crystal-clear sunrise from Low's Peak! Pace steadily from Laban Rata at 2:30 AM.", km: 17.4, elev: 4095, likes: 84, liked: true, comments: [{ a: "Farid", t: "Amazing shot!" }], date: now - 21600000, photo: null },
        { id: "p2", author: "Chong Jun Hao", initials: "CJ", role: "Eco Warrior", trail: "Bukit Gasing", cat: "Eco Action", text: "Collected 3 bags of plastic bottles around the suspension bridge loop this morning!", km: 5.4, elev: 235, likes: 59, liked: false, comments: [], date: now - day, photo: null }
      ],
      events: [
        { id: "e1", title: "Broga Sunrise & Clean-Up Trek", trail: "Bukit Broga", date: "Sat, 28 Dec • 5:15 AM", org: "TrekGuide KV Crew", diff: "Easy", filled: 14, total: 20, joined: true },
        { id: "e2", title: "New Year Gunung Datuk Summit", trail: "Gunung Datuk", date: "Sun, 5 Jan • 6:30 AM", org: "Rembau Trail Buddies", diff: "Moderate", filled: 11, total: 16, joined: false },
        { id: "e3", title: "FRIM Biodiversity Family Walk", trail: "FRIM Kepong Loop", date: "Sat, 11 Jan • 7:30 AM", org: "Eco Educators MY", diff: "Easy", filled: 18, total: 25, joined: false }
      ]
    };
  }

  let rememberSession = false;
  let state = (() => {
    try {
      const saved = JSON.parse(localStorage.getItem(STORE_KEY));
      if (saved && saved.users && saved.trails) {
        // Merge newly added cross-border trails into existing localStorage saves without losing user favorites/offline flags
        for (const dt of D.TRAILS) {
          if (!saved.trails.some((x) => x.id === dt.id)) {
            saved.trails.push(JSON.parse(JSON.stringify(dt)));
          }
        }
        if (Array.isArray(saved.guides)) {
          for (const dg of D.GUIDES) {
            if (!saved.guides.some((x) => x.id === dg.id)) {
              saved.guides.push(JSON.parse(JSON.stringify(dg)));
            }
          }
        } else {
          saved.guides = JSON.parse(JSON.stringify(D.GUIDES));
        }
        if (!saved.trailChecklists || typeof saved.trailChecklists !== "object") {
          saved.trailChecklists = {};
        }
        // Clear legacy auto-login sessions so the website opens on the Sign In screen
        if (!saved.explicitAuth && saved.currentUserId === "u_demo") {
          saved.currentUserId = null;
          saved.explicitAuth = false;
          localStorage.setItem(STORE_KEY, JSON.stringify(saved));
        }
        rememberSession = !!(saved.explicitAuth && saved.currentUserId);
        return saved;
      }
    } catch (_) {}
    const fresh = seedState();
    fresh.trailChecklists = {};
    return fresh;
  })();

  const save = () => {
    const toStore = rememberSession ? state : { ...state, currentUserId: null, explicitAuth: false };
    localStorage.setItem(STORE_KEY, JSON.stringify(toStore));
  };

  let page = "home";
  let authMode = "login";
  let navTab = "map";
  let navMapMode = "google"; // "google" | "topo"
  let gmapLayer = "p"; // p = terrain, k = satellite, m = road map
  let navCountry = "All Countries";
  let navTrailId = "bukit_broga";
  let navTimer = null;
  let navWatchId = null;
  let navRunning = false;
  let navPaused = false;
  let navSec = 0;
  let navKm = 0;
  let liveCoords = null;
  let liveAccuracy = null;
  let liveTrack = [];
  let hasRealGpsFix = false;
  let exploreFilter = { q: "", country: "All Countries", diff: "All", dist: "Any", fav: false };
  let guideFilter = { tab: "list", q: "", country: "All Countries", loc: "All", maxPrice: 400 };
  let arState = { cat: "All", country: "All Countries", img: null, scanning: false, match: null, seed: 0 };
  let aiResults = [];
  let commTab = "feed";
  let prayerState = { presetId: "kl", lat: 3.0956, lng: 101.6562, label: "🇲🇾 Kuala Lumpur / Bukit Gasing", tz: 8, tzLabel: "MYT", heading: 292, liveGps: false };
  let weatherState = { peakId: D.WEATHER_PEAKS[0].id, loading: false, error: null, cache: {} };

  // PWA Install State
  let deferredInstallPrompt = null;
  let installDismissed = false;
  const isStandalone = () =>
    window.matchMedia?.("(display-mode: standalone)").matches || window.navigator.standalone === true;
  const isIosDevice = () =>
    /iPad|iPhone|iPod/.test(navigator.userAgent) && !window.MSStream;

  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }
  window.addEventListener("beforeinstallprompt", (e) => {
    e.preventDefault();
    deferredInstallPrompt = e;
    installDismissed = false;
    render();
  });
  window.addEventListener("appinstalled", () => {
    deferredInstallPrompt = null;
    toast("TrekGuide installed on your device!");
    render();
  });

  function openInstallGuideModal() {
    const ios = isIosDevice();
    openModal(`<div class="stack" style="gap:14px">
      <div class="row" style="gap:12px">
        <img src="icons/icon-192.png" alt="TrekGuide icon" class="install-banner-icon" />
        <div>
          <h2 style="font-size:20px">Install TrekGuide</h2>
          <div class="small muted">Add to your phone's home screen for fast offline access.</div>
        </div>
      </div>
      ${ios ? `
        <div class="install-steps">
          <div class="install-step"><span class="install-step-num">1</span><span>Open this page in <strong>Safari</strong> and tap the <strong>Share</strong> button (□ with ↑ arrow).</span></div>
          <div class="install-step"><span class="install-step-num">2</span><span>Scroll down and tap <strong>Add to Home Screen</strong>.</span></div>
          <div class="install-step"><span class="install-step-num">3</span><span>Tap <strong>Add</strong> in the top-right corner to install TrekGuide.</span></div>
        </div>
      ` : `
        <div class="install-steps">
          <div class="install-step"><span class="install-step-num">1</span><span>Open the browser menu (<strong>⋮</strong> in Chrome, Edge, or Samsung Internet).</span></div>
          <div class="install-step"><span class="install-step-num">2</span><span>Tap <strong>Install app</strong> or <strong>Add to Home screen</strong>.</span></div>
          <div class="install-step"><span class="install-step-num">3</span><span>Confirm <strong>Install</strong> to launch TrekGuide like a native app.</span></div>
        </div>
      `}
      <button class="btn full" id="ig-close">Got It</button>
    </div>`);
    document.getElementById("ig-close")?.addEventListener("click", closeModal);
  }

  async function triggerInstall() {
    if (deferredInstallPrompt) {
      deferredInstallPrompt.prompt();
      const choice = await deferredInstallPrompt.userChoice;
      if (choice && choice.outcome === "accepted") {
        toast("Installing TrekGuide...");
      }
      deferredInstallPrompt = null;
      render();
      return;
    }
    openInstallGuideModal();
  }

  function renderInstallBanner() {
    if (isStandalone() || installDismissed) return "";
    return `<div class="install-banner">
      <div class="row" style="gap:10px;min-width:0">
        <img src="icons/icon-192.png" alt="TrekGuide" class="install-banner-icon" />
        <div style="min-width:0">
          <strong class="small" style="display:block">Install TrekGuide App</strong>
          <span class="xs muted">Full-screen hiking app & offline access</span>
        </div>
      </div>
      <div class="row" style="gap:6px;flex-shrink:0">
        <button type="button" class="btn sm" data-install-app>Install</button>
        <button type="button" class="btn ghost sm" id="install-dismiss" aria-label="Dismiss install banner">✕</button>
      </div>
    </div>`;
  }

  function wmoInfo(code) {
    if (code === 0) return { label: "Clear Sky", ico: "☀" };
    if (code === 1) return { label: "Mostly Clear", ico: "🌤" };
    if (code === 2) return { label: "Partly Cloudy", ico: "⛅" };
    if (code === 3) return { label: "Overcast", ico: "☁" };
    if (code === 45 || code === 48) return { label: "Fog / Mist", ico: "🌫" };
    if (code >= 51 && code <= 57) return { label: "Light Drizzle", ico: "🌦" };
    if (code === 65 || code === 82) return { label: "Heavy Rain", ico: "🌧" };
    if ((code >= 61 && code <= 67) || (code >= 80 && code <= 81)) return { label: "Rain Showers", ico: "🌧" };
    if ((code >= 71 && code <= 77) || code === 85 || code === 86) return { label: "Mountain Snow", ico: "❄" };
    if (code >= 95) return { label: "Thunderstorm", ico: "⛈" };
    return { label: "Variable Sky", ico: "⛅" };
  }

  function weatherAdvisory(tempC, windKmh, peakRain, code) {
    if (code >= 95) return "Thunderstorm detected near peak. Delay summit push and stay off exposed ridges.";
    if (windKmh >= 35) return `Strong ridge winds (${Math.round(windKmh)} km/h). Pack a windproof shell and obey guide cutoffs.`;
    if (peakRain >= 70 || code === 65 || code === 82) return `High rain risk (${peakRain}% in 6h). Trails may be slick; waterproof gear advised.`;
    if (tempC <= 10) return `Cold summit air (${Math.round(tempC)}°C). Layer with fleece, gloves, and insulated jacket.`;
    if (peakRain >= 40) return `Moderate rain chance (${peakRain}% in 6h). Start early and pack a light rain cover.`;
    return "Conditions look favourable. Keep hydrated and monitor sudden tropical weather shifts.";
  }

  async function fetchMountainWeather(peakId, force = false) {
    const peak = D.WEATHER_PEAKS.find((p) => p.id === peakId) || D.WEATHER_PEAKS[0];
    weatherState.peakId = peak.id;
    if (!force && weatherState.cache[peak.id]) {
      weatherState.loading = false;
      weatherState.error = null;
      return;
    }
    weatherState.loading = true;
    weatherState.error = null;
    if (page === "home" && user()) render();
    try {
      const url = `https://api.open-meteo.com/v1/forecast?latitude=${peak.lat.toFixed(4)}&longitude=${peak.lng.toFixed(4)}&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&hourly=precipitation_probability,temperature_2m&forecast_days=2&timezone=auto`;
      const res = await fetch(url);
      if (!res.ok) throw new Error(`Weather service unavailable (HTTP ${res.status}).`);
      const json = await res.json();
      const cur = json.current || {};
      const times = (json.hourly && json.hourly.time) || [];
      const probs = (json.hourly && json.hourly.precipitation_probability) || [];
      const temps = (json.hourly && json.hourly.temperature_2m) || [];
      const curIso = cur.time || "";
      const prefix = curIso.length >= 13 ? curIso.slice(0, 13) : "";
      let startIdx = times.findIndex((t) => prefix && t.startsWith(prefix));
      if (startIdx < 0) startIdx = 0;
      const nextHours = [];
      for (let i = startIdx; i < Math.min(startIdx + 6, times.length); i++) {
        const hh = (times[i] || "").split("T")[1] || "";
        nextHours.push({
          label: i === startIdx ? "Now" : hh.slice(0, 2) + "h",
          rain: Math.max(0, Math.min(100, Math.round(probs[i] ?? 0))),
          temp: Math.round(temps[i] ?? cur.temperature_2m ?? 0)
        });
      }
      const rainNow = nextHours.length ? nextHours[0].rain : 0;
      const peakRain = nextHours.reduce((m, x) => Math.max(m, x.rain), rainNow);
      const info = wmoInfo(cur.weather_code ?? 0);
      weatherState.cache[peak.id] = {
        tempC: cur.temperature_2m ?? 0,
        windKmh: cur.wind_speed_10m ?? 0,
        humidity: Math.round(cur.relative_humidity_2m ?? 0),
        rainNow,
        peakRain,
        code: cur.weather_code ?? 0,
        label: info.label,
        ico: info.ico,
        updated: curIso.includes("T") ? curIso.split("T")[1] : "Now",
        advisory: weatherAdvisory(cur.temperature_2m ?? 0, cur.wind_speed_10m ?? 0, peakRain, cur.weather_code ?? 0),
        nextHours
      };
      weatherState.error = null;
    } catch (_) {
      weatherState.error = "Unable to load live weather. Check your internet connection and retry.";
    } finally {
      weatherState.loading = false;
      if (page === "home" && user() && weatherState.peakId === peak.id) render();
    }
  }

  function renderWeatherCard() {
    const peak = D.WEATHER_PEAKS.find((p) => p.id === weatherState.peakId) || D.WEATHER_PEAKS[0];
    const data = weatherState.cache[peak.id];
    const chips = D.WEATHER_PEAKS.map((p) => `<button type="button" class="weather-chip ${p.id === peak.id ? "active" : ""}" data-wpeak="${p.id}">${esc(p.flag)} ${esc(p.short)}</button>`).join("");
    let body = "";
    if (weatherState.loading && !data) {
      body = `<div class="small" style="padding:18px 0;text-align:center;opacity:.9">Loading live conditions for ${esc(peak.name)}...</div>`;
    } else if (weatherState.error && !data) {
      body = `<div class="between wrap" style="background:rgba(255,255,255,0.12);padding:12px 14px;border-radius:12px;gap:10px">
        <span class="small">${esc(weatherState.error)}</span>
        <button type="button" class="btn lime sm" id="w-retry">Retry</button>
      </div>`;
    } else if (data) {
      const bars = data.nextHours.map((h) => {
        const bg = h.rain >= 70 ? "#FF8A80" : h.rain >= 40 ? "#FFD54F" : "#B7D879";
        return `<div class="weather-bar-col">
          <span>${h.rain}%</span>
          <div class="weather-bar-track"><div class="weather-bar-fill" style="height:${Math.max(8, h.rain)}%;background:${bg}"></div></div>
          <span style="opacity:.75">${esc(h.label)}</span>
        </div>`;
      }).join("");
      body = `
        <div class="between wrap" style="gap:12px">
          <div>
            <div class="row" style="align-items:baseline;gap:10px">
              <span class="font-display" style="font-size:34px;font-weight:800;line-height:1">${Math.round(data.tempC)}°C</span>
              <span class="font-display" style="font-size:18px;font-weight:600;opacity:.94">${esc(data.label)}</span>
            </div>
            <div class="xs" style="opacity:.75;margin-top:4px">${esc(peak.country)} • ${peak.elev}m • Updated ${esc(data.updated)} local • Open-Meteo</div>
          </div>
          <div style="font-size:38px;line-height:1" aria-label="${esc(data.label)}">${data.ico}</div>
        </div>
        <div class="weather-metrics">
          <div class="weather-metric"><span class="xs" style="opacity:.78">Wind Speed</span><strong class="mono" style="font-size:16px">${Math.round(data.windKmh)} km/h</strong></div>
          <div class="weather-metric"><span class="xs" style="opacity:.78">Rain Prob</span><strong class="mono" style="font-size:16px">${data.rainNow}%</strong></div>
          <div class="weather-metric"><span class="xs" style="opacity:.78">Humidity</span><strong class="mono" style="font-size:16px">${data.humidity}%</strong></div>
        </div>
        <div class="weather-bars-box">
          <div class="between xs"><span style="opacity:.75;font-weight:700">6-HOUR RAIN FORECAST</span><span style="color:var(--lime);font-weight:700">Peak ${data.peakRain}%</span></div>
          <div class="weather-bars">${bars}</div>
        </div>
        <div class="small" style="background:rgba(255,255,255,0.12);padding:9px 12px;border-radius:10px">${esc(data.advisory)}</div>`;
    }
    return `<section class="card dark-forest weather-card stack" style="gap:12px">
      <div class="between">
        <div class="row" style="gap:8px">
          <span class="live-dot" aria-hidden="true"></span>
          <div>
            <div class="xs" style="color:var(--lime);font-weight:700;letter-spacing:.4px">LIVE MOUNTAIN WEATHER</div>
            <div class="small" style="opacity:.9">${esc(peak.flag)} ${esc(peak.name)} • ${peak.elev}m</div>
          </div>
        </div>
        <button type="button" class="btn outline sm" id="w-refresh" style="color:#B7D879;border-color:rgba(183,216,121,0.45)">${weatherState.loading ? "..." : "↻ Refresh"}</button>
      </div>
      <div class="weather-chips">${chips}</div>
      ${body}
    </section>`;
  }

  const KAABA_LAT = 21.422487, KAABA_LNG = 39.826206;
  const toRad = (d) => (d * Math.PI) / 180;
  const toDeg = (r) => (r * 180) / Math.PI;
  const sinD = (d) => Math.sin(toRad(d));
  const cosD = (d) => Math.cos(toRad(d));
  const tanD = (d) => Math.tan(toRad(d));
  const fixA = (a) => a - 360 * Math.floor(a / 360);
  const fixH = (h) => h - 24 * Math.floor(h / 24);
  const qiblaBearing = (lat, lng) => {
    const p1 = toRad(lat), p2 = toRad(KAABA_LAT), dl = toRad(KAABA_LNG - lng);
    return (toDeg(Math.atan2(Math.sin(dl) * Math.cos(p2), Math.cos(p1) * Math.sin(p2) - Math.sin(p1) * Math.cos(p2) * Math.cos(dl))) + 360) % 360;
  };
  const kaabaKm = (lat, lng) => {
    const dLat = toRad(KAABA_LAT - lat), dLng = toRad(KAABA_LNG - lng);
    const a = Math.sin(dLat / 2) ** 2 + Math.cos(toRad(lat)) * Math.cos(toRad(KAABA_LAT)) * Math.sin(dLng / 2) ** 2;
    return Math.round(6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
  };
  const cardinal = (deg) => ["N","NNE","NE","ENE","E","ESE","SE","SSE","S","SSW","SW","WSW","W","WNW","NW","NNW"][Math.round((((deg % 360) + 360) % 360) / 22.5) % 16];
  const shortDelta = (from, to) => { let d = (to - from) % 360; if (d > 180) d -= 360; if (d < -180) d += 360; return d; };
  function calcPrayerSchedule(lat, lng, tzHours = 8) {
    const now = new Date();
    const myt = new Date(now.getTime() + (now.getTimezoneOffset() + tzHours * 60) * 60000);
    let y = myt.getFullYear(), m = myt.getMonth() + 1, day = myt.getDate();
    const curMin = myt.getHours() * 60 + myt.getMinutes();
    if (m <= 2) { y -= 1; m += 12; }
    const A = Math.floor(y / 100), B = 2 - A + Math.floor(A / 4);
    const jd = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + B - 1524.5;
    const d = jd - 2451545.0;
    const g = fixA(357.529 + 0.98560028 * d);
    const q = fixA(280.459 + 0.98564736 * d);
    const L = fixA(q + 1.915 * sinD(g) + 0.02 * sinD(2 * g));
    const e = 23.439 - 0.00000036 * d;
    const ra = toDeg(Math.atan2(cosD(e) * sinD(L), cosD(L))) / 15;
    const eqt = q / 15 - fixH(ra);
    const decl = toDeg(Math.asin(sinD(e) * sinD(L)));
    const noon = 12 + tzHours - lng / 15 - eqt;
    const hA = (ang) => {
      const r = Math.max(-1, Math.min(1, (-sinD(ang) - sinD(decl) * sinD(lat)) / (cosD(decl) * cosD(lat))));
      return toDeg(Math.acos(r)) / 15;
    };
    const fmtClock = (hrs) => {
      const tot = Math.round(fixH(hrs) * 60) % 1440;
      const h24 = Math.floor(tot / 60), min = tot % 60;
      return `${h24 % 12 || 12}:${String(min).padStart(2, "0")} ${h24 >= 12 ? "PM" : "AM"}`;
    };
    const toM = (hrs) => Math.round(fixH(hrs) * 60) % 1440;
    const asrAng = -toDeg(Math.atan(1 / (1 + tanD(Math.abs(lat - decl)))));
    const fajr = noon - hA(20) + 2 / 60;
    const sunrise = noon - hA(0.833);
    const dhuhr = noon + 2 / 60;
    const asr = noon + hA(asrAng) + 2 / 60;
    const maghrib = noon + hA(0.833) + 2 / 60;
    const isha = noon + hA(18) + 2 / 60;
    const entries = [
      { key: "subuh", name: "Subuh", en: "Fajr", min: toM(fajr), time: fmtClock(fajr), solar: false },
      { key: "syuruk", name: "Syuruk", en: "Sunrise", min: toM(sunrise), time: fmtClock(sunrise), solar: true },
      { key: "zohor", name: "Zohor", en: "Dhuhr", min: toM(dhuhr), time: fmtClock(dhuhr), solar: false },
      { key: "asar", name: "Asar", en: "Asr", min: toM(asr), time: fmtClock(asr), solar: false },
      { key: "maghrib", name: "Maghrib", en: "Maghrib", min: toM(maghrib), time: fmtClock(maghrib), solar: false },
      { key: "isyak", name: "Isyak", en: "Isha", min: toM(isha), time: fmtClock(isha), solar: false }
    ];
    const next = entries.find((x) => !x.solar && x.min > curMin);
    const resolved = next || entries[0];
    const minsLeft = next ? next.min - curMin : 1440 - curMin + entries[0].min;
    return { entries, next: resolved, minsLeft, qibla: qiblaBearing(lat, lng), km: kaabaKm(lat, lng) };
  }

  const user = () => state.users.find((u) => u.id === state.currentUserId) || null;

  function toast(msg) {
    const root = document.getElementById("toast-root");
    const el = document.createElement("div");
    el.className = "toast";
    el.textContent = msg;
    root.appendChild(el);
    setTimeout(() => el.remove(), 3200);
  }

  function openModal(html) {
    document.getElementById("modal-root").innerHTML = `<div class="modal-backdrop" id="mb"><div class="modal">${html}</div></div>`;
    document.getElementById("mb").addEventListener("click", (e) => {
      if (e.target.id === "mb") closeModal();
    });
  }
  function closeModal() { document.getElementById("modal-root").innerHTML = ""; }

  function stats() {
    const s = state.sessions;
    const km = s.reduce((a, b) => a + b.km, 0);
    const elev = s.reduce((a, b) => a + b.elev, 0);
    const sec = s.reduce((a, b) => a + b.sec, 0);
    const maxElev = s.reduce((m, b) => Math.max(m, b.elev), 0);
    const spd = s.length ? s.reduce((a, b) => a + b.spd, 0) / s.length : 0;
    return { count: s.length, km, elev, sec, maxElev, spd };
  }

  const NAV_MAIN = [
    { id: "home", label: "Home", ico: "⌂" },
    { id: "explore", label: "Explore", ico: "⛰" },
    { id: "navigation", label: "Navigate", ico: "➤" },
    { id: "community", label: "Community", ico: "👥" },
    { id: "profile", label: "Profile", ico: "◉" }
  ];
  const NAV_MORE = [
    { id: "prayer", label: "Prayer & Qibla (Free)", ico: "☪" },
    { id: "planner", label: "AI Trek Planner", ico: "✦" },
    { id: "ar", label: "AR Explorer", ico: "◎" },
    { id: "safety", label: "Safety Beacon", ico: "⚠" },
    { id: "guides", label: "Local Guides", ico: "🧭" },
    { id: "performance", label: "Performance", ico: "📊" },
    { id: "achievements", label: "Eco Rewards", ico: "🏆" },
    { id: "history", label: "Hiking History", ico: "◷" },
    { id: "subscription", label: "Subscriptions", ico: "★" },
    { id: "notifications", label: "Notifications", ico: "🔔" },
    { id: "settings", label: "Settings", ico: "⚙" }
  ];

  function render() {
    document.body.classList.toggle("dark", !!state.dark);
    const u = user();
    const app = document.getElementById("app");
    if (!u) {
      app.innerHTML = renderAuth();
      bindAuth();
      return;
    }
    const unread = state.notifications.filter((n) => !n.read).length;
    app.innerHTML = `
      <div class="shell">
        <aside class="sidebar ${state.collapsed ? "collapsed" : ""}">
          <div class="sidebar-head">
            <div class="brand-row">${logoMark()}<div class="brand-text"><div class="font-display" style="font-weight:800;font-size:18px;line-height:1.1">TrekGuide</div><div class="xs muted">Explore Smarter</div></div></div>
            <button class="btn ghost sm" id="toggle-sidebar" title="Toggle sidebar">☰</button>
          </div>
          <div class="sidebar-section">Main</div>
          ${NAV_MAIN.map((n) => `<button class="nav-btn ${page === n.id ? "active" : ""}" data-nav="${n.id}"><span class="ico">${n.ico}</span><span class="nav-label">${n.label}</span></button>`).join("")}
          <div class="sidebar-section">Features</div>
          ${NAV_MORE.map((n) => `<button class="nav-btn ${page === n.id ? "active" : ""}" data-nav="${n.id}"><span class="ico">${n.ico}</span><span class="nav-label">${n.label}</span>${n.id === "notifications" && unread ? `<span class="nav-badge">${unread}</span>` : ""}</button>`).join("")}
        </aside>
        <div class="main-col">
          <header class="topbar">
            <div class="row">
              <strong class="font-display" style="font-size:19px">${esc((NAV_MAIN.concat(NAV_MORE).find((x) => x.id === page) || { label: "TrekGuide" }).label)}</strong>
              <span class="badge">${esc(u.plan)}</span>
            </div>
            <div class="row">
              ${isStandalone() ? "" : `<button class="btn lime sm" data-install-app>⬇ Install</button>`}
              <button class="btn outline sm" id="toggle-theme">${state.dark ? "☀ Light" : "☾ Dark"}</button>
              <button class="btn outline sm" data-nav="safety" style="color:var(--danger);border-color:rgba(217,59,48,0.4)">SOS</button>
              <button class="btn ghost sm" data-nav="notifications">🔔 ${unread ? `(${unread})` : ""}</button>
            </div>
          </header>
          <main class="content">${renderPage(u)}</main>
        </div>
        <nav class="bottom-nav">
          ${NAV_MAIN.map((n) => `<button class="bnav-btn ${page === n.id ? "active" : ""}" data-nav="${n.id}"><span>${n.ico}</span><span>${n.label}</span></button>`).join("")}
        </nav>
      </div>`;
    bindShell();
  }

  function renderAuth() {
    return `<div class="auth-wrap">
      <div class="auth-hero">
        ${trailArtHtml("kinabalu", "Mount Kinabalu at sunrise", "bg-art")}
        <div class="auth-hero-inner">
          <div class="brand-row">${logoMark()}<div><div class="font-display" style="font-size:26px;font-weight:800">TrekGuide</div><div class="small" style="color:#B7D879">TrekGuide LLP • Southeast Asia</div></div></div>
        </div>
        <div class="auth-hero-inner stack" style="gap:10px">
          <h1 style="font-size:clamp(32px,4.5vw,50px);line-height:1.08">Know Your Route,<br/>Own the Climb.</h1>
          <p style="margin:0;opacity:.9;max-width:440px">Explore Smarter. Travel Greener. Discover Southeast Asian trails, track GPS routes locally, connect with certified guides, and earn eco-rewards.</p>
        </div>
      </div>
      <div class="auth-form-side">
        <div class="auth-card stack" style="gap:14px">
          <div class="tabs">
            <button class="tab ${authMode === "login" ? "active" : ""}" id="am-login">Sign In</button>
            <button class="tab ${authMode === "reg" ? "active" : ""}" id="am-reg">Create Account</button>
          </div>
          <form id="auth-form" class="stack" style="gap:12px">
            ${authMode === "reg" ? `<div><label class="label">Full Name</label><input class="input" id="af-name" required placeholder="e.g. Aina Sofea" /></div>` : ""}
            <div><label class="label">Email</label><input class="input" type="email" id="af-email" required value="" placeholder="Enter your email" autocomplete="email" /></div>
            <div><label class="label">Password</label><input class="input" type="password" id="af-pass" required value="" placeholder="Enter your password" autocomplete="${authMode === "login" ? "current-password" : "new-password"}" /></div>
            ${authMode === "reg" ? `<div><label class="label">Confirm Password</label><input class="input" type="password" id="af-confirm" required placeholder="Re-enter your password" autocomplete="new-password" /></div>` : `<div class="between small"><label class="row" style="gap:6px"><input type="checkbox" id="af-remember" /> Remember me</label></div>`}
            <button class="btn full" type="submit">${authMode === "login" ? "Sign In to TrekGuide" : "Register Local Account"}</button>
          </form>
          <div class="notice"><span>ℹ</span><div><strong>Local-Only MVP:</strong> Data saves in browser <span class="mono">localStorage</span>. No Firebase or external database.<br/><span class="xs">Create an account to access TrekGuide and save your hikes locally.</span></div></div>
          ${renderInstallBanner()}
        </div>
      </div>
    </div>`;
  }

  function bindAuth() {
    document.getElementById("am-login")?.addEventListener("click", () => { authMode = "login"; render(); });
    document.getElementById("am-reg")?.addEventListener("click", () => { authMode = "reg"; render(); });
    document.querySelectorAll("[data-install-app]").forEach((b) => b.addEventListener("click", triggerInstall));
    document.getElementById("install-dismiss")?.addEventListener("click", () => { installDismissed = true; render(); });
    document.getElementById("auth-form").addEventListener("submit", (e) => {
      e.preventDefault();
      const email = document.getElementById("af-email").value.trim().toLowerCase();
      const pass = document.getElementById("af-pass").value;
      if (authMode === "login") {
        const u = state.users.find((x) => x.email === email && x.pwdHash === hashPwd(pass));
        if (!u) return toast("Invalid email or password.");
        rememberSession = !!document.getElementById("af-remember")?.checked;
        state.currentUserId = u.id;
        state.explicitAuth = rememberSession;
        save(); toast(`Welcome back, ${u.name}!`); render();
      } else {
        const name = document.getElementById("af-name").value.trim();
        const cfm = document.getElementById("af-confirm").value;
        if (pass.length < 6) return toast("Password must be at least 6 characters.");
        if (pass !== cfm) return toast("Passwords do not match.");
        if (state.users.some((x) => x.email === email)) return toast("Email already registered.");
        const nu = { id: "u_" + Date.now(), name, email, pwdHash: hashPwd(pass), plan: "FREE", ecoPoints: 50, fitness: "Beginner", emergencyName: "Emergency Contact", emergencyPhone: "999" };
        rememberSession = false;
        state.users.push(nu); state.currentUserId = nu.id; state.explicitAuth = false; save(); toast("Account created! +50 Eco Points."); render();
      }
    });
  }

  function renderPage(u) {
    switch (page) {
      case "home": return viewHome(u);
      case "explore": return viewExplore();
      case "navigation": return viewNavigation();
      case "prayer": return viewPrayer();
      case "safety": return viewSafety(u);
      case "ar": return viewAr();
      case "planner": return viewPlanner();
      case "guides": return viewGuides();
      case "performance": return viewPerformance();
      case "achievements": return viewAchievements(u);
      case "history": return viewHistory();
      case "community": return viewCommunity(u);
      case "profile": return viewProfile(u);
      case "subscription": return viewSubscription(u);
      case "notifications": return viewNotifications();
      case "settings": return viewSettings(u);
      default: return viewHome(u);
    }
  }

  function viewHome(u) {
    const st = stats();
    const lv = levelFor(u.ecoPoints);
    const up = state.bookings.find((b) => b.status === "Confirmed" || b.status === "Pending");
    const rec = state.trails.slice(0, 4);
    return `<div class="stack" style="gap:20px">
      <div class="between wrap">
        <div>
          <h1 style="font-size:28px">Welcome back, ${esc(u.name.split(" ")[0])}!</h1>
          <div class="muted small">Know Your Route, Own the Climb.</div>
        </div>
        <span class="badge">Eco Rank: ${esc(lv.name)} • ${u.ecoPoints} pts</span>
      </div>

      <section class="card hero">
        ${trailArtHtml("broga", "Bukit Broga hills", "hero-bg")}
        <div class="hero-content"><span class="badge" style="background:#B7D879;color:#0E3323">MALAYSIA ECO-TOURISM TECH</span></div>
        <div class="hero-content stack" style="gap:10px">
          <h2 style="font-size:clamp(26px,3.6vw,38px);line-height:1.1">Your Next Adventure Awaits!</h2>
          <div class="row wrap">
            <button class="btn lime pill" data-nav="planner">PLAN YOUR TREK →</button>
            <button class="btn outline pill" style="color:#fff;border-color:rgba(255,255,255,0.65)" data-nav="navigation">Start Navigation</button>
          </div>
        </div>
      </section>

      <div class="quick-grid">
        ${[
          ["explore", "⛰", "Explore Trails"],
          ["navigation", "➤", "Start Navigation"],
          ["ar", "◎", "AR Explorer"],
          ["safety", "⚠", "Safety Beacon"],
          ["guides", "🧭", "Local Guides"],
          ["history", "◷", "Hiking History"]
        ].map(([id, ico, lbl]) => `<button class="quick-btn" data-nav="${id}"><div class="quick-ico">${ico}</div><span>${lbl}</span></button>`).join("")}
      </div>

      ${(() => {
        const qp = calcPrayerSchedule(prayerState.lat, prayerState.lng, prayerState.tz);
        return `<button class="card between wrap" style="cursor:pointer;text-align:left;background:var(--lime-soft);border-color:rgba(23,75,53,0.25);color:var(--text)" data-nav="prayer">
          <div class="row">
            <div class="quick-ico" style="background:var(--forest);color:#B7D879">☪</div>
            <div>
              <div class="row" style="gap:6px"><strong>Prayer & Qibla</strong><span class="badge" style="background:var(--forest);color:#B7D879">FREE</span></div>
              <div class="small muted">Next: ${esc(qp.next.name)} ${esc(qp.next.time)} • Qibla ${Math.round(qp.qibla)}° ${cardinal(qp.qibla)}</div>
            </div>
          </div>
          <strong style="color:var(--forest)">Open Compass →</strong>
        </button>`;
      })()}

      <div class="card stack">
        <div class="between"><h3>Upcoming Trek</h3><button class="btn ghost sm" data-nav="guides">Guides →</button></div>
        ${up ? `<div class="between wrap"><div><strong>${esc(up.trailName)}</strong><div class="small muted">${fmtDate(up.date)} • Guide: ${esc(up.guideName)}</div><div class="xs muted">${up.people} hikers • Est. RM${up.total}</div></div><span class="badge ${up.status === "Confirmed" ? "easy" : "moderate"}">${esc(up.status)}</span></div>` : `<div class="muted small">No upcoming bookings yet.</div>`}
      </div>

      ${renderWeatherCard()}

      <div class="grid g-4">
        <div class="stat-tile"><div class="stat-val">${st.count}</div><div class="stat-lbl">Total Hikes</div></div>
        <div class="stat-tile"><div class="stat-val">${st.km.toFixed(1)} km</div><div class="stat-lbl">Total Distance</div></div>
        <div class="stat-tile"><div class="stat-val">${st.elev}m</div><div class="stat-lbl">Elevation Gain</div></div>
        <div class="stat-tile"><div class="stat-val">${st.maxElev}m</div><div class="stat-lbl">Highest Climb</div></div>
      </div>

      <div class="stack">
        <div class="between"><h3>Recommended Trails</h3><button class="btn ghost sm" data-nav="explore">See All →</button></div>
        <div class="grid g-auto">${rec.map(trailCardHtml).join("")}</div>
      </div>
    </div>`;
  }

  function trailArtHtml(theme, alt = "Trail scenery", cls = "") {
    const src = (D.TRAIL_PHOTOS && D.TRAIL_PHOTOS[theme]) || "";
    if (!src) return scenicSvg(theme, cls);
    const imgCls = cls ? `${cls} trail-photo` : "trail-photo";
    const scrimCls = cls ? `${cls} trail-scrim` : "trail-scrim";
    return `${scenicSvg(theme, cls)}<img class="${imgCls}" src="${esc(src)}" alt="${esc(alt)}" loading="lazy" decoding="async" onerror="this.remove()" /><div class="${scrimCls}"></div>`;
  }

  function trailCardHtml(t) {
    const c = countryFor(t.state);
    const locTxt = c === t.state ? `${flagFor(c)} ${t.loc}, ${c}` : `${flagFor(c)} ${t.loc}, ${t.state}`;
    return `<div class="card trail-card" data-open-trail="${t.id}">
      <div class="trail-art">
        ${trailArtHtml(t.theme, t.name)}
        <div class="top-left"><span class="badge ${t.diff.toLowerCase()}">${esc(t.diff)}</span>${t.offline ? `<span class="badge" style="background:rgba(0,0,0,0.62);color:#B7D879">Offline</span>` : ""}</div>
        <div class="top-right"><button class="icon-round" data-fav-trail="${t.id}" title="Favourite">${t.fav ? "♥" : "♡"}</button></div>
        <div class="bottom-left"><strong class="font-display" style="font-size:18px;text-shadow:0 1px 4px rgba(0,0,0,0.45)">${esc(t.name)}</strong><div class="xs" style="opacity:.95;text-shadow:0 1px 3px rgba(0,0,0,0.45)">${esc(locTxt)}</div></div>
      </div>
      <div class="stack" style="padding:14px;gap:6px">
        <div class="muted small" style="display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden">${esc(t.desc)}</div>
        <div class="between small"><span><strong>${t.km} km</strong> • ${fmtMins(t.mins)} • ${t.elev}m</span><span class="badge gold">★ ${t.rating}</span></div>
      </div>
    </div>`;
  }

  function viewExplore() {
    const list = state.trails.filter((t) => {
      const c = countryFor(t.state);
      const q = exploreFilter.q.trim().toLowerCase();
      if (q && !(t.name + t.state + t.loc + c).toLowerCase().includes(q)) return false;
      if (exploreFilter.country !== "All Countries" && c !== exploreFilter.country) return false;
      if (exploreFilter.diff !== "All" && t.diff !== exploreFilter.diff) return false;
      if (exploreFilter.dist === "< 5 km" && t.km >= 5) return false;
      if (exploreFilter.dist === "5–10 km" && (t.km < 5 || t.km > 10)) return false;
      if (exploreFilter.dist === "> 10 km" && t.km <= 10) return false;
      if (exploreFilter.fav && !t.fav) return false;
      return true;
    });
    return `<div class="stack" style="gap:14px">
      <div class="notice"><span>ℹ</span><span>Cross-border trail maps across <strong>Malaysia, Indonesia, Thailand, Singapore, Vietnam & the Philippines</strong>. Demonstration details—verify local permits before hiking.</span></div>
      <div class="card stack">
        <div class="grid g-4">
          <input class="input" id="ex-q" placeholder="Search Kinabalu, Rinjani, Fansipan..." value="${esc(exploreFilter.q)}" />
          <select class="select" id="ex-country">${D.COUNTRIES.map((c) => `<option value="${esc(c)}" ${exploreFilter.country === c ? "selected" : ""}>${c === "All Countries" ? "🌏 All Countries" : flagFor(c) + " " + esc(c)}</option>`).join("")}</select>
          <select class="select" id="ex-diff">${D.DIFFICULTIES.map((s) => `<option ${exploreFilter.diff === s ? "selected" : ""}>${esc(s)}</option>`).join("")}</select>
          <select class="select" id="ex-dist">${["Any", "< 5 km", "5–10 km", "> 10 km"].map((s) => `<option ${exploreFilter.dist === s ? "selected" : ""}>${esc(s)}</option>`).join("")}</select>
        </div>
        <div class="row wrap">${D.COUNTRIES.map((c) => `<button class="chip ${exploreFilter.country === c ? "active" : ""}" data-excountry="${esc(c)}">${c === "All Countries" ? "All" : flagFor(c) + " " + esc(c)}</button>`).join("")}</div>
        <div class="between"><span class="small muted">${list.length} hiking trail maps found across Malaysia & ASEAN</span><button class="chip ${exploreFilter.fav ? "active" : ""}" id="ex-fav">♥ Saved Only</button></div>
      </div>
      <div class="grid g-auto">${list.length ? list.map(trailCardHtml).join("") : `<div class="card muted">No trails match your filters.</div>`}</div>
    </div>`;
  }

  function buildTrailMapSvg(t, prog) {
    const W = 600, H = 320;
    const spec = (D.TRAIL_MAPS && D.TRAIL_MAPS[t.id]) || {
      terrain: "forest", scale: "0 — 500 m", interval: 50,
      peaks: [[0.70, 0.28, 5, 0.10]],
      cps: [[0.14, 0.82, "Start", "start"], [0.32, 0.64, "Water", "water"], [0.48, 0.48, "Rest", "rest"], [0.60, 0.36, "Ridge", "cp"], [0.72, 0.26, "Summit", "summit"], [0.86, 0.58, "Exit", "exit"]]
    };
    const BG = {
      forest: ["#D7E6BC", "#BACF98"], highland: ["#CDE1DA", "#93B7AE"], volcanic: ["#E7D8C3", "#C1A682"],
      coastal: ["#D6E6C6", "#A4C59B"], reservoir: ["#D4E6C5", "#9FC093"], grassland: ["#E5E6B8", "#B8C27C"],
      quartz: ["#DFE2D5", "#AEB59F"]
    }[spec.terrain] || ["#D7E6BC", "#BACF98"];
    const contourCol = spec.terrain === "volcanic" ? "#755233" : spec.terrain === "quartz" ? "#565D4D" : spec.terrain === "highland" ? "#3E655D" : "#4F7040";
    const waterCol = spec.terrain === "volcanic" ? "#3FAEB0" : spec.terrain === "coastal" ? "#4B9EB5" : "#5FA3BD";
    const cpColor = (k) => ({ start: "#174B35", water: "#1D7874", rest: "#D18A1F", summit: "#D93B30", exit: "#252B27" }[k] || "#4F8B5B");
    const cps = spec.cps.map(([fx, fy, lbl, kind]) => [fx * W, fy * H, lbl, kind]);

    const gridSvg = [1, 2, 3, 4].map((i) =>
      `<line x1="${(W * i) / 5}" y1="0" x2="${(W * i) / 5}" y2="${H}" stroke="#fff" stroke-opacity="0.26" stroke-width="1"/>` +
      `<line x1="0" y1="${(H * i) / 5}" x2="${W}" y2="${(H * i) / 5}" stroke="#fff" stroke-opacity="0.26" stroke-width="1"/>`
    ).join("");

    const contoursSvg = (spec.peaks || []).map(([px, py, rings, sc, isCrater]) => {
      const cx = px * W, cy = py * H, baseR = Math.min(W, H) * sc;
      return Array.from({ length: rings }, (_, k) => {
        const i = k + 1, r = baseR * i;
        return `<ellipse cx="${cx}" cy="${cy}" rx="${(r * 1.18).toFixed(1)}" ry="${(r * 0.86).toFixed(1)}" fill="none" stroke="${contourCol}" stroke-opacity="${i === 1 && isCrater ? 0.58 : 0.27}" stroke-width="${i % 2 === 0 ? 2 : 1.2}"/>`;
      }).join("") + `<circle cx="${cx}" cy="${cy}" r="3" fill="${contourCol}" fill-opacity="0.4"/>`;
    }).join("");

    const waterSvg = spec.water && spec.water.length >= 3
      ? `<polygon points="${spec.water.map(([x, y]) => `${(x * W).toFixed(1)},${(y * H).toFixed(1)}`).join(" ")}" fill="${waterCol}" fill-opacity="0.72" stroke="#fff" stroke-opacity="0.6" stroke-width="2"/>`
      : "";

    const riverSvg = spec.river && spec.river.length >= 2
      ? `<polyline points="${spec.river.map(([x, y]) => `${(x * W).toFixed(1)},${(y * H).toFixed(1)}`).join(" ")}" fill="none" stroke="#4F9CB8" stroke-opacity="0.72" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>`
      : "";

    let d = `M ${cps[0][0].toFixed(1)} ${cps[0][1].toFixed(1)}`;
    for (let i = 1; i < cps.length; i++) {
      const p0 = cps[i - 1], p1 = cps[i];
      d += ` Q ${p0[0].toFixed(1)} ${p0[1].toFixed(1)} ${((p0[0] + p1[0]) / 2).toFixed(1)} ${((p0[1] + p1[1]) / 2).toFixed(1)}`;
    }
    d += ` L ${cps[cps.length - 1][0].toFixed(1)} ${cps[cps.length - 1][1].toFixed(1)}`;

    const segCount = Math.max(1, cps.length - 1);
    const scaled = Math.min(segCount, Math.max(0, prog * segCount));
    const idx = Math.min(segCount - 1, Math.floor(scaled));
    const lt = scaled - idx;
    const hx = cps[idx][0] + (cps[idx + 1][0] - cps[idx][0]) * lt;
    const hy = cps[idx][1] + (cps[idx + 1][1] - cps[idx][1]) * lt;
    const donePts = prog > 0 ? [...cps.slice(0, idx + 1).map((c) => `${c[0].toFixed(1)},${c[1].toFixed(1)}`), `${hx.toFixed(1)},${hy.toFixed(1)}`].join(" ") : "";

    const cpSvg = cps.map((c, i) => {
      const lx = Math.max(46, Math.min(W - 46, c[0]));
      const ly = i % 2 === 0 ? Math.min(H - 28, c[1] + 20) : Math.max(76, c[1] - 16);
      const tw = Math.max(40, c[2].length * 5.8 + 10);
      return `<circle cx="${c[0]}" cy="${c[1]}" r="8.5" fill="#fff"/><circle cx="${c[0]}" cy="${c[1]}" r="5.5" fill="${cpColor(c[3])}"/>` +
        `<rect x="${(lx - tw / 2).toFixed(1)}" y="${(ly - 10).toFixed(1)}" width="${tw.toFixed(1)}" height="14" rx="5" fill="#fff" fill-opacity="0.86"/>` +
        `<text x="${lx}" y="${ly}" font-size="9.5" text-anchor="middle" font-weight="700" fill="#173828">${esc(c[2])}</text>`;
    }).join("");

    const gid = "tg_map_" + t.id;
    const svg = `<svg viewBox="0 0 ${W} ${H}" preserveAspectRatio="xMidYMid slice">
      <defs><linearGradient id="${gid}" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="${BG[0]}"/><stop offset="100%" stop-color="${BG[1]}"/></linearGradient></defs>
      <rect width="${W}" height="${H}" fill="url(#${gid})"/>
      ${gridSvg}${contoursSvg}${waterSvg}${riverSvg}
      <path d="${d}" fill="none" stroke="#fff" stroke-opacity="0.92" stroke-width="10" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="${d}" fill="none" stroke="#174B35" stroke-width="4.5" stroke-dasharray="10 7" stroke-linecap="round" stroke-linejoin="round"/>
      ${donePts ? `<polyline points="${donePts}" fill="none" stroke="#1F66FF" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>` : ""}
      ${cpSvg}
      <g transform="translate(${W - 28}, 92)">
        <circle r="14" fill="#fff" fill-opacity="0.86"/>
        <polygon points="0,-10 -4,2 4,2" fill="#D93B30"/>
        <text y="10" font-size="8" font-weight="800" text-anchor="middle" fill="#173828">N</text>
      </g>
      <rect x="${W - 118}" y="${H - 28}" width="108" height="19" rx="9" fill="rgba(0,0,0,0.62)"/>
      <text x="${W - 64}" y="${H - 15}" font-size="9.5" text-anchor="middle" font-weight="600" fill="#fff">${esc(spec.scale)} • ${spec.interval}m</text>
      <circle cx="${hx}" cy="${hy}" r="14" fill="#1F66FF" opacity="0.24"/><circle cx="${hx}" cy="${hy}" r="8" fill="#fff"/><circle cx="${hx}" cy="${hy}" r="5.5" fill="#1F66FF"/>
    </svg>`;
    const nextIdx = Math.min(spec.cps.length - 1, Math.floor(prog * (spec.cps.length - 1)) + 1);
    return { svg, nextLabel: spec.cps[nextIdx][2], summary: spec.cps.map((c) => c[2]).join(" → ") };
  }

  function haversineKm(lat1, lng1, lat2, lng2) {
    const R = 6371;
    const toRad = (d) => (d * Math.PI) / 180;
    const dLat = toRad(lat2 - lat1);
    const dLng = toRad(lng2 - lng1);
    const a = Math.sin(dLat / 2) ** 2 + Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
    return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  }

  const MOUNTAIN_TRAIL_IDS = new Set([
    "mount_kinabalu", "gunung_datuk", "cameron_mossy", "gunung_angsi", "gunung_ledang",
    "mount_rinjani", "mount_bromo", "kawah_ijen",
    "doi_inthanon", "phu_kradueng",
    "fansipan", "langbiang",
    "mount_pulag", "mount_apo"
  ]);

  function isMountainTrail(t) {
    if (!t) return false;
    if (MOUNTAIN_TRAIL_IDS.has(t.id)) return true;
    const n = String(t.name || "").toLowerCase();
    if (n.includes("bukit") || n.includes("hill") || n.includes("frim") || n.includes("macritchie")) return false;
    return n.includes("mount") || n.includes("gunung") || n.includes("doi ") || n.includes("fansipan") || n.includes("langbiang") || n.includes("ijen");
  }

  function waHrefForGuide(g, trailHint, customText) {
    const digits = String(g.phone || "").replace(/[^\d]/g, "");
    const part = trailHint ? ` about ${trailHint}` : "";
    const msg = encodeURIComponent(customText || `Hi ${g.name}, I found you on TrekGuide and would like to ask about guided hikes${part}.`);
    return `https://wa.me/${digits}?text=${msg}`;
  }

  function getTrailChecklistItems(t) {
    const base = Array.isArray(t.equip) ? t.equip : [];
    const baseLow = base.map((x) => String(x).toLowerCase());
    const extras = [
      { label: "2L Water & electrolytes", match: "water" },
      { label: "First-aid kit & whistle", match: "first-aid" },
      { label: "Offline map saved", match: "offline map" },
      { label: "Trash bag (Leave No Trace)", match: "trash" }
    ]
      .filter((e) => !baseLow.some((b) => b.includes(e.match)))
      .map((e) => e.label);
    const seen = new Set();
    return [...base, ...extras].filter((item) => {
      const k = String(item).trim().toLowerCase();
      if (!k || seen.has(k)) return false;
      seen.add(k);
      return true;
    });
  }

  function buildElevationChartSvg(t, prog) {
    const mapSpec = (D.TRAIL_MAPS && D.TRAIL_MAPS[t.id]) || null;
    const cps = mapSpec && Array.isArray(mapSpec.cps) && mapSpec.cps.length >= 2
      ? mapSpec.cps
      : [[0.1,0.8,"Start","start"],[0.35,0.6,"CP1","water"],[0.6,0.4,"Rest","rest"],[0.85,0.2,"Summit","summit"]];
    const peak = Math.max(100, Number(t.elev) || 400);
    const base = Math.max(20, Math.round(peak * 0.24));
    const span = Math.max(40, peak - base);
    const summitIdx = Math.max(1, cps.findIndex((c) => c[3] === "summit") >= 0 ? cps.findIndex((c) => c[3] === "summit") : cps.length - 1);
    const samples = cps.map((cp, i) => {
      const f = i / (cps.length - 1);
      let el = base;
      if (i === summitIdx) el = peak;
      else if (i < summitIdx) {
        const cl = i / Math.max(1, summitIdx);
        el = Math.round(base + span * (cl * cl * 0.28 + cl * 0.72 + Math.sin(cl * Math.PI * 2.5) * 0.05));
      } else {
        const ds = (i - summitIdx) / Math.max(1, cps.length - 1 - summitIdx);
        el = Math.round(peak - span * ds * (cp[3] === "exit" ? 0.85 : 0.45));
      }
      el = Math.max(base, Math.min(peak, el));
      return { f, el, label: cp[2], kind: cp[3] };
    });
    const minEl = Math.min(...samples.map((s) => s.el));
    const maxEl = Math.max(...samples.map((s) => s.el));
    const gain = Math.max(0, maxEl - minEl);
    const W = 420, H = 128, px = 18, py = 18;
    const cw = W - px * 2, ch = H - py * 2;
    const pts = samples.map((s) => [
      px + s.f * cw,
      py + ch * (1 - (s.el - minEl) / Math.max(10, maxEl - minEl))
    ]);
    let lineD = `M ${pts[0][0].toFixed(1)} ${pts[0][1].toFixed(1)}`;
    for (let i = 1; i < pts.length; i++) {
      const cx = ((pts[i - 1][0] + pts[i][0]) / 2).toFixed(1);
      lineD += ` C ${cx} ${pts[i - 1][1].toFixed(1)}, ${cx} ${pts[i][1].toFixed(1)}, ${pts[i][0].toFixed(1)} ${pts[i][1].toFixed(1)}`;
    }
    const areaD = `${lineD} L ${pts[pts.length - 1][0].toFixed(1)} ${(H - py).toFixed(1)} L ${pts[0][0].toFixed(1)} ${(H - py).toFixed(1)} Z`;
    const dotColor = (k) => (k === "summit" ? "#D93B30" : k === "water" ? "#2176AE" : k === "rest" ? "#C98520" : k === "start" ? "#174B35" : "#3D8A55");
    let marker = "";
    if (typeof prog === "number" && !Number.isNaN(prog)) {
      const pf = Math.max(0, Math.min(1, prog));
      const sc = pf * (pts.length - 1);
      const idx = Math.min(pts.length - 2, Math.floor(sc));
      const lt = sc - idx;
      const hx = pts[idx][0] + (pts[idx + 1][0] - pts[idx][0]) * lt;
      const hy = pts[idx][1] + (pts[idx + 1][1] - pts[idx][1]) * lt;
      marker = `<line x1="${hx.toFixed(1)}" y1="${py}" x2="${hx.toFixed(1)}" y2="${H - py}" stroke="#1F66FF" stroke-dasharray="4 4" stroke-width="1.5" opacity="0.65"/><circle cx="${hx.toFixed(1)}" cy="${hy.toFixed(1)}" r="6" fill="#1F66FF" stroke="#fff" stroke-width="2"/>`;
    }
    const gid = `eg_${t.id.replace(/[^a-z0-9]/gi, "")}`;
    return `<div class="elev-card">
      <div class="between" style="margin-bottom:6px"><strong class="small">Elevation Profile</strong><span class="badge easy">+${gain}m gain</span></div>
      <svg viewBox="0 0 ${W} ${H}" style="width:100%;height:126px;display:block">
        <defs><linearGradient id="${gid}" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stop-color="#174B35" stop-opacity="0.38"/><stop offset="100%" stop-color="#B7D879" stop-opacity="0.04"/></linearGradient></defs>
        <line x1="${px}" y1="${py}" x2="${W - px}" y2="${py}" stroke="currentColor" opacity="0.12" stroke-dasharray="4 4"/>
        <line x1="${px}" y1="${H / 2}" x2="${W - px}" y2="${H / 2}" stroke="currentColor" opacity="0.12" stroke-dasharray="4 4"/>
        <line x1="${px}" y1="${H - py}" x2="${W - px}" y2="${H - py}" stroke="currentColor" opacity="0.18"/>
        <path d="${areaD}" fill="url(#${gid})"/>
        <path d="${lineD}" fill="none" stroke="#174B35" stroke-width="3" stroke-linecap="round"/>
        ${pts.map((p, i) => `<circle cx="${p[0].toFixed(1)}" cy="${p[1].toFixed(1)}" r="4.2" fill="${dotColor(samples[i].kind)}" stroke="#fff" stroke-width="1.6"><title>${esc(samples[i].label)}: ${samples[i].el}m</title></circle>`).join("")}
        ${marker}
      </svg>
      <div class="between xs mono muted"><span>Start: ${minEl}m</span><span style="color:var(--danger);font-weight:700">Peak: ${maxEl}m</span><span>Dist: ${t.km} km</span></div>
    </div>`;
  }

  function viewNavigation() {
    const countryTrails = navCountry === "All Countries" ? state.trails : state.trails.filter((x) => countryFor(x.state) === navCountry);
    const t = countryTrails.find((x) => x.id === navTrailId) || state.trails.find((x) => x.id === navTrailId) || countryTrails[0] || state.trails[0];
    const tc = countryFor(t.state);
    const prog = Math.min(1, navKm / Math.max(0.5, t.km));
    const spd = navSec > 0 ? (navKm / (navSec / 3600)).toFixed(1) : "0.0";
    const elev = Math.round(t.elev * (0.25 + 0.75 * prog));
    const coord = liveCoords ? fmtCoords(liveCoords.lat, liveCoords.lng) : fmtCoords(t.lat + prog * 0.01, t.lng + prog * 0.008);
    const gpsLabel = hasRealGpsFix
      ? `Live GPS (±${Math.round(liveAccuracy || 0)}m • ${liveTrack.length} pts)`
      : navRunning
      ? "Preview Mode (Waiting for outdoor GPS fix)"
      : liveCoords
      ? `GPS Ready (±${Math.round(liveAccuracy || 0)}m)`
      : "Trailhead Preview • Tap Request GPS";
    const mapArt = buildTrailMapSvg(t, prog);

    return `<div class="stack" style="gap:16px">
      <div class="tabs">
        <button class="tab ${navTab === "map" ? "active" : ""}" data-navtab="map">Live GPS Map</button>
        <button class="tab ${navTab === "offline" ? "active" : ""}" data-navtab="offline">Offline Maps</button>
        <button class="tab ${navTab === "terrain" ? "active" : ""}" data-navtab="terrain">Terrain Guide</button>
      </div>
      <div class="row wrap">${D.COUNTRIES.map((c) => `<button class="chip ${navCountry === c ? "active" : ""}" data-navcountry="${esc(c)}">${c === "All Countries" ? "🌏 All" : flagFor(c) + " " + esc(c)}</button>`).join("")}</div>
      ${navTab === "map" ? `
        <div class="between wrap">
          <select class="select" id="nav-trail" style="max-width:340px" ${navRunning ? "disabled" : ""}>${countryTrails.map((x) => { const xc = countryFor(x.state); return `<option value="${x.id}" ${x.id === t.id ? "selected" : ""}>${flagFor(xc)} ${esc(x.name)}</option>`; }).join("")}</select>
          <div class="row wrap">
            <span class="gps-badge ${hasRealGpsFix ? "live" : ""}" id="nav-gps-badge">${esc(gpsLabel)}</span>
            <a class="btn outline sm" style="text-decoration:none" href="https://www.google.com/maps/dir/?api=1&destination=${encodeURIComponent(t.lat + "," + t.lng)}" target="_blank" rel="noopener noreferrer">🧭 Directions ↗</a>
            <button class="btn outline sm" data-nav="prayer">☪ Qibla & Prayer (Free)</button>
            <button class="btn outline sm" id="req-gps">◎ Request Browser GPS</button>
          </div>
        </div>
        <div class="between wrap" style="gap:8px">
          <div class="row wrap" style="gap:6px">
            <button class="chip ${navMapMode === "google" ? "active" : ""}" data-mapmode="google">🗺 Google Maps</button>
            <button class="chip ${navMapMode === "topo" ? "active" : ""}" data-mapmode="topo">⛰ Topo Route</button>
          </div>
          ${navMapMode === "google" ? `<div class="row wrap" style="gap:6px">
            ${[["p","Terrain"],["k","Satellite"],["m","Map"]].map(([k,lbl]) => `<button class="chip ${gmapLayer === k ? "active" : ""}" data-gmaplayer="${k}">${lbl}</button>`).join("")}
          </div>` : ""}
        </div>
        <div class="map-wrap ${navMapMode === "google" ? "gmap-wrap" : ""}">
          ${navMapMode === "google" ? `
            <iframe
              class="gmap-iframe"
              title="Google Maps — ${esc(t.name)}"
              src="https://maps.google.com/maps?q=${encodeURIComponent(t.lat + "," + t.lng)}&z=13&t=${encodeURIComponent(gmapLayer)}&output=embed"
              loading="lazy"
              referrerpolicy="no-referrer-when-downgrade"
              allowfullscreen
            ></iframe>
          ` : `
            ${mapArt.svg}
            <div class="map-banner"><div class="badge lime">↗</div><div><strong class="small">${flagFor(tc)} ${esc(t.name)} • Next: ${esc(mapArt.nextLabel)}</strong><div class="xs mono" style="color:#B7D879">${coord} ${hasRealGpsFix ? "(Live GPS)" : "(Trailhead GPS)"}</div></div></div>
          `}
        </div>
        ${navMapMode === "google" ? `
          <div class="card between wrap" style="padding:10px 14px;gap:8px">
            <div class="xs"><strong>${flagFor(tc)} ${esc(t.name)}</strong> • <span class="mono muted">${coord}</span>${D.TRAIL_MAPS && D.TRAIL_MAPS[t.id] ? `<div class="xs muted" style="margin-top:3px">Route: ${esc(D.TRAIL_MAPS[t.id].cps.map((c) => c[2]).join(" → "))}</div>` : ""}</div>
            <a class="btn sm outline" style="text-decoration:none" href="https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(t.lat + "," + t.lng)}" target="_blank" rel="noopener noreferrer">Open in Google Maps ↗</a>
          </div>
        ` : ""}
        <div class="grid g-4">
          <div class="stat-tile"><div class="stat-val" id="nav-stat-km">${navKm.toFixed(2)} km</div><div class="stat-lbl">Distance</div></div>
          <div class="stat-tile"><div class="stat-val" id="nav-stat-sec">${fmtTime(navSec)}</div><div class="stat-lbl">Duration</div></div>
          <div class="stat-tile"><div class="stat-val" id="nav-stat-elev">${elev}m</div><div class="stat-lbl">Elevation</div></div>
          <div class="stat-tile"><div class="stat-val" id="nav-stat-spd">${spd} km/h</div><div class="stat-lbl">Avg Speed</div></div>
        </div>
        ${buildElevationChartSvg(t, prog)}
        <div class="row wrap">
          ${!navRunning ? `<button class="btn" id="nav-start">▶ Start Hiking Session</button>` : `<button class="btn outline" id="nav-pause">${navPaused ? "▶ Resume" : "⏸ Pause"}</button><button class="btn danger" id="nav-stop">■ Finish & Save Summary</button>`}
        </div>
      ` : navTab === "offline" ? `
        <div class="notice"><span>ℹ</span><span>Locally saved sample route bundles across Malaysia & ASEAN persist in <span class="mono">localStorage</span> (${state.trails.filter((x) => x.offline).length} of ${state.trails.length} saved).</span></div>
        <div class="stack">${countryTrails.map((x) => { const xc = countryFor(x.state); return `<div class="card between"><div><strong>${flagFor(xc)} ${esc(x.name)}</strong><div class="xs muted">${esc(x.state)} • ${x.sizeMb} MB • ${x.offline ? "Available offline" : "Not downloaded"}</div></div><button class="btn ${x.offline ? "outline" : ""} sm" data-offline="${x.id}">${x.offline ? "Remove" : "Save Locally"}</button></div>`; }).join("")}</div>
      ` : `
        <div class="grid g-2">
          ${[
            ["Easy", "Gentle marked routes under 400m. Pack 1.5L water and trail shoes."],
            ["Moderate", "Rooted climbs (400–900m). Pack 2.0L water, gloves, and first-aid kit."],
            ["Difficult", "Exposed ridges or scrambles. Bring poles, headlamp, whistle & guide."],
            ["Extreme", "High-altitude alpine routes. Mandatory permit, guide & thermal gear."]
          ].map(([lvl, txt]) => `<div class="card stack"><div><span class="badge ${lvl.toLowerCase()}">${lvl}</span></div><p class="small" style="margin:0">${txt}</p></div>`).join("")}
        </div>
      `}
    </div>`;
  }

  function viewPrayer() {
    const qp = calcPrayerSchedule(prayerState.lat, prayerState.lng, prayerState.tz);
    const hrsLeft = Math.floor(qp.minsLeft / 60);
    const mLeft = qp.minsLeft % 60;
    const countdown = hrsLeft > 0 ? `${hrsLeft}h ${mLeft}m` : `${mLeft}m`;
    const diff = shortDelta(prayerState.heading, qp.qibla);
    const aligned = Math.abs(diff) <= 5;
    const statusText = aligned
      ? "Facing Qibla — Ready to pray"
      : diff > 0
      ? `Turn right ${Math.round(diff)}°`
      : `Turn left ${Math.round(Math.abs(diff))}°`;
    const ticks = Array.from({ length: 36 }, (_, i) => {
      const a = i * 10;
      const major = a % 30 === 0;
      const y1 = major ? 18 : 22;
      const y2 = 30;
      return `<line x1="130" y1="${y1}" x2="130" y2="${y2}" stroke="${a === 0 ? "#D93B30" : "currentColor"}" stroke-width="${major ? 2.2 : 1}" opacity="${a === 0 ? 1 : major ? 0.65 : 0.3}" transform="rotate(${a} 130 130)"/>`;
    }).join("");
    return `<div class="stack" style="gap:16px">
      <div class="card dark-forest stack" style="gap:12px">
        <div class="between wrap">
          <div>
            <div class="row" style="gap:8px">
              <span class="badge lime">ALWAYS FREE</span>
              <span class="xs" style="color:var(--lime);font-weight:700">OFFLINE ASTRONOMICAL CALC</span>
            </div>
            <h2 style="margin-top:6px">Prayer Times & Qibla</h2>
            <div class="small" style="opacity:.82">📍 ${esc(prayerState.label)} (${fmtCoords(prayerState.lat, prayerState.lng)})</div>
          </div>
          <div style="text-align:right">
            <div class="xs" style="opacity:.75">NEXT PRAYER</div>
            <div class="font-display" style="font-size:26px;font-weight:800;color:var(--lime)">${esc(qp.next.name)}</div>
            <div class="small mono">${esc(qp.next.time)} • in ${countdown}</div>
          </div>
        </div>
        <div class="grid g-3">
          <div class="stat-tile" style="background:rgba(255,255,255,0.1);border:none;color:#fff">
            <div class="stat-val">${Math.round(qp.qibla)}° ${cardinal(qp.qibla)}</div>
            <div class="xs" style="opacity:.8">Qibla Bearing</div>
          </div>
          <div class="stat-tile" style="background:rgba(255,255,255,0.1);border:none;color:#fff">
            <div class="stat-val">${qp.km.toLocaleString()} km</div>
            <div class="xs" style="opacity:.8">Distance to Makkah</div>
          </div>
          <div class="stat-tile" style="background:rgba(255,255,255,0.1);border:none;color:#fff">
            <div class="stat-val">${prayerState.liveGps ? "Live GPS" : "Preset"}</div>
            <div class="xs" style="opacity:.8">Coordinate Source</div>
          </div>
        </div>
      </div>

      <div class="card between wrap" style="gap:12px">
        <div style="flex:1;min-width:220px">
          <label class="label" for="pq-preset">Trail / Region Coordinates</label>
          <select class="select" id="pq-preset">
            ${D.PRAYER_PRESETS.map((p) => `<option value="${esc(p.id)}" ${!prayerState.liveGps && prayerState.presetId === p.id ? "selected" : ""}>${esc(p.label)}</option>`).join("")}
          </select>
        </div>
        <button class="btn outline" id="pq-gps" style="align-self:flex-end">◎ Use Current GPS</button>
      </div>

      <div class="grid g-2">
        <div class="card stack" style="align-items:center;text-align:center;gap:12px">
          <div class="between" style="width:100%">
            <h3>Qibla Compass</h3>
            <span class="badge ${aligned ? "easy" : ""}" id="pq-status">${esc(statusText)}</span>
          </div>
          <svg viewBox="0 0 260 260" style="width:100%;max-width:260px;height:auto" role="img" aria-label="Qibla compass dial showing ${Math.round(qp.qibla)} degrees ${cardinal(qp.qibla)}">
            <circle cx="130" cy="130" r="118" fill="var(--surface-alt)" stroke="var(--border)" stroke-width="2"/>
            <polygon points="130,6 122,18 138,18" fill="#174B35"/>
            <g id="pq-dial-rot" transform="rotate(${-prayerState.heading} 130 130)">
              ${ticks}
              <text x="130" y="48" font-size="14" font-weight="800" text-anchor="middle" fill="#D93B30">N</text>
              <text x="212" y="135" font-size="13" font-weight="700" text-anchor="middle" fill="var(--muted)">E</text>
              <text x="130" y="222" font-size="13" font-weight="700" text-anchor="middle" fill="var(--muted)">S</text>
              <text x="48" y="135" font-size="13" font-weight="700" text-anchor="middle" fill="var(--muted)">W</text>
              <g transform="rotate(${qp.qibla} 130 130)">
                <line x1="130" y1="130" x2="130" y2="38" stroke="#174B35" stroke-width="5" stroke-linecap="round"/>
                <polygon points="130,26 121,44 139,44" fill="#174B35"/>
                <rect x="121" y="54" width="18" height="18" rx="3" fill="#0E3323" stroke="#B7D879" stroke-width="2"/>
                <line x1="121" y1="60" x2="139" y2="60" stroke="#B7D879" stroke-width="1.5"/>
              </g>
            </g>
            <circle cx="130" cy="130" r="10" fill="#B7D879" stroke="#174B35" stroke-width="3"/>
          </svg>
          <div style="width:100%">
            <div class="between small" style="margin-bottom:4px">
              <span class="muted">Simulated Heading (Compass Fallback)</span>
              <strong class="mono" id="pq-h-val">${Math.round(prayerState.heading)}° ${cardinal(prayerState.heading)}</strong>
            </div>
            <input type="range" id="pq-heading" min="0" max="360" value="${Math.round(prayerState.heading)}" style="width:100%" aria-label="Adjust phone heading" />
            <div class="xs muted" style="margin-top:4px">Align the green Kaaba pointer with the top marker. Use the TrekGuide Android app for live magnetometer compass & haptic lock.</div>
          </div>
        </div>

        <div class="card stack" style="gap:10px">
          <div class="between">
            <h3>Today's Schedule (${esc(prayerState.tzLabel)})</h3>
            <span class="badge">Shafi'i • +2m ihtiyat</span>
          </div>
          ${qp.entries.map((e) => {
            const isNext = e.key === qp.next.key;
            return `<div class="between" style="padding:11px 14px;border-radius:12px;border:1px solid ${isNext ? "var(--forest)" : "var(--border)"};background:${isNext ? "var(--lime-soft)" : "var(--surface-alt)"}">
              <div>
                <div class="row" style="gap:6px">
                  <strong>${esc(e.name)}</strong>
                  <span class="xs muted">${esc(e.en)}</span>
                  ${isNext ? `<span class="badge" style="background:var(--forest);color:#B7D879">NEXT</span>` : e.solar ? `<span class="badge gold">Solar</span>` : ""}
                </div>
              </div>
              <strong class="mono" style="font-size:15px">${esc(e.time)}</strong>
            </div>`;
          }).join("")}
          <div class="notice" style="margin-top:4px">
            <span>ℹ</span>
            <span>Times are computed offline (Fajr 20°, Isha 18°, UTC+8) for trail use without signal. Verify official zone times via <strong>JAKIM / e-Solat</strong> when back online.</span>
          </div>
        </div>
      </div>

      <div class="card stack">
        <h3>Trail Prayer Tips for Muslim Hikers</h3>
        <div class="grid g-3 small">
          <div style="padding:10px;border-radius:12px;background:var(--surface-alt)"><strong>Portable Mat & Water</strong><div class="muted">Pack a lightweight pocket sejadah and an extra 500 ml bottle or spray bottle for wuduk.</div></div>
          <div style="padding:10px;border-radius:12px;background:var(--surface-alt)"><strong>Safe Flat Ground</strong><div class="muted">Step off narrow ridges or slippery roots before praying; choose shaded rest stops or checkpoints.</div></div>
          <div style="padding:10px;border-radius:12px;background:var(--surface-alt)"><strong>Check Magnetic Interference</strong><div class="muted">Keep phones away from trekking poles, headlamps, or steel summit markers when calibrating compasses.</div></div>
        </div>
      </div>
    </div>`;
  }

  function viewSafety(u) {
    const coord = liveCoords ? `${liveCoords.lat.toFixed(5)}, ${liveCoords.lng.toFixed(5)}` : `3.13900, 101.68690`;
    return `<div class="stack" style="gap:16px">
      <div class="notice warn"><span>⚠</span><span><strong>SIMULATED ALERT SYSTEM:</strong> Pressing SOS records a local emergency log only. No real emergency responders are contacted.</span></div>
      <div class="card sos-card stack" style="gap:14px">
        <button class="sos-orb" id="sos-trigger">SOS</button>
        <h2>Emergency Safety Beacon (Simulated)</h2>
        <div class="small" style="opacity:.9">Emergency Contact: ${esc(u.emergencyName)} • ${esc(u.emergencyPhone)}</div>
        <div class="row wrap" style="justify-content:center">
          <button class="btn" style="background:#fff;color:#8F1F18" id="sos-copy">Copy GPS (${coord})</button>
          <button class="btn outline" style="color:#fff;border-color:#fff" id="sos-share">Share Location</button>
        </div>
      </div>
      <div class="card dark-forest stack">
        <div class="between"><div><div class="xs" style="color:var(--lime);font-weight:700">WEARABLE SAFETY BEACON (SIMULATED)</div><h3>${esc(state.wearable.name)}</h3></div><label class="row small"><input type="checkbox" id="wear-toggle" ${state.wearable.connected ? "checked" : ""}/> Linked</label></div>
        <div class="grid g-4">
          <div class="stat-tile" style="background:rgba(255,255,255,0.1);border:none;color:#fff"><div class="stat-val">${state.wearable.connected ? state.wearable.battery + "%" : "--"}</div><div class="xs">Battery</div></div>
          <div class="stat-tile" style="background:rgba(255,255,255,0.1);border:none;color:#fff"><div class="stat-val">${state.wearable.connected ? "OK" : "OFF"}</div><div class="xs">Bluetooth</div></div>
          <div class="stat-tile" style="background:rgba(255,255,255,0.1);border:none;color:#fff"><div class="stat-val">${state.wearable.connected ? "LOCK" : "IDLE"}</div><div class="xs">GPS</div></div>
          <div class="stat-tile" style="background:rgba(255,255,255,0.1);border:none;color:#fff"><div class="stat-val">${state.wearable.connected ? "ARM" : "OFF"}</div><div class="xs">SOS</div></div>
        </div>
      </div>
      <div class="grid g-2">
        <div class="card stack"><h3>Weather Alerts (Sample)</h3>${D.WEATHER_ALERTS.map((w) => `<div style="border-left:3px solid ${w.sev === "High" ? "#D93B30" : "#D18A1F"};padding-left:10px"><strong>${esc(w.title)}</strong><div class="xs muted">${esc(w.region)}</div><div class="small">${esc(w.rec)}</div></div>`).join("")}</div>
        <div class="card stack"><h3>Safety Checklist (+Eco Points)</h3>${D.CHECKLIST.map((c) => { const on = state.checklist.includes(c.id); return `<label class="between small" style="padding:8px 10px;border-radius:10px;background:var(--surface-alt);cursor:pointer"><span class="row"><input type="checkbox" data-chk="${c.id}" ${on ? "checked" : ""}/> ${esc(c.label)}</span><strong style="color:var(--forest)">+${c.pts} pts</strong></label>`; }).join("")}</div>
      </div>
      ${state.alerts.length ? `<div class="card stack"><h3>Simulated Alert Log</h3>${state.alerts.map((a) => `<div class="small"><strong>${esc(a.status)}</strong> • <span class="mono">${esc(a.coord)}</span> • ${fmtDate(a.date)}</div>`).join("")}</div>` : ""}
    </div>`;
  }

  function viewAr() {
    const list = D.AR_CATALOG.filter((x) =>
      (arState.cat === "All" || x.category === arState.cat || x.cat === arState.cat) &&
      (arState.country === "All Countries" || (x.country || "Malaysia") === arState.country)
    );
    const m = arState.match;
    return `<div class="stack" style="gap:16px">
      <div class="notice"><span>ℹ</span><span><strong>Web Field Guide Mode:</strong> Matches locally against <strong>${D.AR_CATALOG.length} Southeast Asian</strong> flora, fauna, and landmarks (live Gemini camera AI runs in the TrekGuide Android app).</span></div>
      <div class="ar-box">
        ${arState.img ? `<img src="${arState.img}" alt="Uploaded nature photo" />` : scenicSvg(m ? m.theme : "mossy")}
        <div class="ar-frame">${arState.scanning ? `<div class="scan-line"></div>` : ""}</div>
      </div>
      <div class="row wrap">
        <label class="btn">📷 Camera / Upload Photo<input type="file" accept="image/*" capture="environment" id="ar-file" hidden /></label>
        <button class="btn outline" id="ar-demo">✦ Run Simulated Scan</button>
      </div>
      ${m && !arState.scanning ? `<div class="card stack">
        <div class="between"><div><div class="xs muted">${esc(m.cat.toUpperCase())} • ${flagFor(m.country || "Malaysia")} ${esc((m.country || "Malaysia").toUpperCase())}</div><h3>${esc(m.name)}</h3><em class="small muted">${esc(m.sci)}</em></div><span class="badge">Simulated</span></div>
        <p class="small" style="margin:0">${esc(m.desc)}</p>
        <div class="small"><strong>Habitat:</strong> ${esc(m.habitat)}</div>
        <div class="small"><strong>Interesting Facts:</strong> ${esc(m.facts)}</div>
        <div class="small"><strong>Environmental Importance:</strong> ${esc(m.eco)}</div>
      </div>` : ""}
      <div class="stack" style="gap:8px">
        <div class="row wrap">${["All", "Plants", "Animals", "Landmarks"].map((c) => `<button class="chip ${arState.cat === c ? "active" : ""}" data-arcat="${c}">${c}</button>`).join("")}</div>
        <div class="row wrap">${D.COUNTRIES.map((c) => `<button class="chip ${arState.country === c ? "active" : ""}" data-arcountry="${esc(c)}">${c === "All Countries" ? "All Countries" : flagFor(c) + " " + esc(c)}</button>`).join("")}</div>
      </div>
      <div class="grid g-auto">${list.map((x) => {
        const xc = x.country || "Malaysia";
        return `<div class="card stack" style="cursor:pointer" data-arpick="${x.id}">
          <div class="between"><strong>${esc(x.name)}</strong><span class="xs" style="white-space:nowrap">${flagFor(xc)}</span></div>
          <div class="xs muted">${esc(x.cat)} • ${esc(xc)} • ${esc(x.sci)}</div>
          <div class="small">${esc(x.desc)}</div>
        </div>`;
      }).join("")}</div>
    </div>`;
  }

  function viewPlanner() {
    return `<div class="stack" style="gap:16px">
      <div class="notice"><span>ℹ</span><span><strong>Smart Web Planner:</strong> Transparent local scoring across all 22 Southeast Asian trails (live Gemini AI trek planning runs in the TrekGuide Android app).</span></div>
      <form id="ai-form" class="card grid g-3">
        <div><label class="label">Fitness Level</label><select class="select" name="fit"><option>Beginner</option><option selected>Intermediate</option><option>Advanced</option></select></div>
        <div><label class="label">Experience</label><select class="select" name="exp"><option>First-time hiker</option><option selected>Occasional hiker</option><option>Regular hiker</option><option>Experienced climber</option></select></div>
        <div><label class="label">Preferred Difficulty</label><select class="select" name="diff">${D.DIFFICULTIES.map((d) => `<option>${d}</option>`).join("")}</select></div>
        <div><label class="label">Available Hours</label><input class="input" type="number" name="hrs" min="1" max="20" value="3" /></div>
        <div><label class="label">Preferred State / Country</label><select class="select" name="state">${D.ALL_REGIONS.map((s) => `<option>${esc(s)}</option>`).join("")}</select></div>
        <div><label class="label">Preferred Distance (km)</label><input class="input" type="number" name="km" min="2" max="28" value="5" /></div>
        <div style="grid-column:1/-1"><label class="label">Objective</label><select class="select" name="obj"><option>Sunrise Views</option><option>Nature & Eco</option><option>Fitness Climb</option><option>Summit Challenge</option></select></div>
        <div class="row" style="grid-column:1/-1">
          <button class="btn" type="submit">✦ Generate Recommendations</button>
          <button class="btn outline" type="button" id="save-plan" ${aiResults.length ? "" : "disabled"}>Save Plan</button>
        </div>
      </form>
      ${aiResults.length ? `<div class="stack" style="gap:10px">
        <div class="between wrap">
          <h3 style="margin:0">Recommended Trails</h3>
          <span class="xs muted">Guide booking shortcut appears for mountains only</span>
        </div>
        <div class="grid g-3">${aiResults.map((r) => {
          const isMtn = isMountainTrail(r.trail);
          const tc = countryFor(r.trail.state);
          return `<div class="card stack">
            <div class="between"><strong>${esc(r.trail.name)}</strong><span class="badge">${r.score}% Match</span></div>
            <div class="row wrap" style="gap:6px">
              <span class="xs muted">${flagFor(tc)} ${esc(r.trail.diff)} • ${r.trail.km} km • ${fmtMins(r.trail.mins)}</span>
              ${isMtn ? `<span class="badge mtn-badge">Guide Required</span>` : `<span class="badge hill-badge">Hill • Self-guided</span>`}
            </div>
            <p class="small" style="margin:0">${esc(r.reason)}</p>
            <div class="xs muted"><strong>Gear:</strong> ${esc(r.trail.equip.slice(0,3).join(", "))}</div>
            <div class="stack" style="gap:6px;margin-top:auto">
              ${isMtn ? `<button class="btn sm full" type="button" data-book-mountain="${r.trail.id}">🧭 Book Mountain Guide</button>` : ""}
              <button class="btn outline sm full" type="button" data-open-trail="${r.trail.id}">View Trail</button>
            </div>
          </div>`;
        }).join("")}</div>
      </div>` : ""}
      ${state.savedPlans.length ? `<div class="card stack"><h3>Saved Plans</h3>${state.savedPlans.map((p) => `<div class="between small"><div><strong>${esc(p.obj)} • ${esc(p.fit)}</strong><div class="muted">${esc(p.summary)}</div></div><button class="btn ghost sm" data-del-plan="${p.id}">✕</button></div>`).join("")}</div>` : ""}
    </div>`;
  }

  function viewGuides() {
    const inCountry = guideFilter.country === "All Countries" ? state.guides : state.guides.filter((g) => countryFor(g.loc) === guideFilter.country);
    const locs = ["All", ...new Set(inCountry.map((g) => g.loc))];
    const list = inCountry.filter((g) => {
      const q = guideFilter.q.trim().toLowerCase();
      const c = countryFor(g.loc);
      if (q && !(g.name + " " + g.spec + " " + g.loc + " " + c).toLowerCase().includes(q)) return false;
      if (guideFilter.loc !== "All" && g.loc !== guideFilter.loc) return false;
      if (g.price > guideFilter.maxPrice) return false;
      return true;
    });
    return `<div class="stack" style="gap:16px">
      <div class="notice"><span>ℹ</span><span>Fictional sample guide listings across <strong>Malaysia, Indonesia, Thailand, Singapore, Vietnam & the Philippines</strong> for TrekGuide MVP demonstration.</span></div>
      <div class="tabs">
        <button class="tab ${guideFilter.tab === "list" ? "active" : ""}" id="gt-list">Browse Guides (${state.guides.length})</button>
        <button class="tab ${guideFilter.tab === "book" ? "active" : ""}" id="gt-book">My Bookings (${state.bookings.length})</button>
      </div>
      ${guideFilter.tab === "list" ? `
        <div class="row wrap" style="gap:8px">
          ${D.COUNTRIES.map((c) => `<button type="button" class="chip ${guideFilter.country === c ? "active" : ""}" data-gcountry="${esc(c)}">${c === "All Countries" ? "All Countries" : flagFor(c) + " " + esc(c)}</button>`).join("")}
        </div>
        <div class="card grid g-3">
          <input class="input" id="g-q" placeholder="Search guide, country, or specialty..." value="${esc(guideFilter.q)}" />
          <select class="select" id="g-loc">${locs.map((l) => `<option ${guideFilter.loc === l ? "selected" : ""}>${esc(l)}</option>`).join("")}</select>
          <div><label class="label">Max RM${guideFilter.maxPrice}/day</label><input type="range" id="g-price" min="100" max="400" value="${guideFilter.maxPrice}" style="width:100%" /></div>
        </div>
        <div class="grid g-auto">${list.map((g) => {
          const gc = countryFor(g.loc);
          const locTxt = gc === g.loc ? `${flagFor(gc)} ${g.loc}` : `${flagFor(gc)} ${g.loc}, ${gc}`;
          const photo = (D.GUIDE_PHOTOS && D.GUIDE_PHOTOS[g.id]) || "";
          const telHref = `tel:${String(g.phone || "").replace(/[^+\d]/g, "")}`;
          const waHref = waHrefForGuide(g);
          return `<div class="card stack">
          <div class="between"><div class="row"><div class="avatar avatar-photo" style="background:${g.color}">${esc(g.initials)}${photo ? `<img src="${esc(photo)}" alt="${esc(g.name)}" loading="lazy" decoding="async" onerror="this.remove()" />` : ""}</div><div><strong>${esc(g.name)}</strong><div class="xs" style="color:var(--nature)">${esc(g.cert)}</div><div class="xs muted">${esc(locTxt)} • ${g.exp} yrs</div></div></div><button class="btn ghost sm" data-fav-guide="${g.id}">${g.fav ? "♥" : "♡"}</button></div>
          <p class="small muted" style="margin:0">${esc(g.bio)}</p>
          <div class="between"><span class="badge gold">★ ${g.rating} (${g.reviews})</span><strong class="font-display" style="font-size:18px;color:var(--forest)">RM${g.price}/hiker</strong></div>
          <div class="xs muted">${esc(g.spec)} • ${esc(g.langs)}</div>
          <div class="guide-contact wrap">
            <a class="guide-phone-link" href="${esc(telHref)}">📞 <span>${esc(g.phone)}</span></a>
            <div class="row" style="gap:6px">
              <a class="btn outline sm" style="min-height:30px;padding:4px 10px;font-size:12px" href="${esc(telHref)}">Call</a>
              <a class="wa-btn" href="${esc(waHref)}" target="_blank" rel="noopener noreferrer">WhatsApp</a>
            </div>
          </div>
          <button class="btn sm full" data-book-guide="${g.id}">Request Booking</button>
        </div>`;
        }).join("")}</div>
      ` : `
        <div class="stack">${state.bookings.length ? state.bookings.map((b) => `<div class="card stack" style="gap:8px">
          <div class="between wrap">
            <div>
              <strong>${esc(b.trailName)}</strong>
              <div class="small muted">Guide: ${esc(b.guideName)}${b.guidePhone ? ` • ${esc(b.guidePhone)}` : ""} • ${fmtDate(b.date)} • ${b.people} hiker${b.people === 1 ? "" : "s"}</div>
              <div class="small"><strong>RM${b.total}</strong></div>
            </div>
            <div class="row wrap">
              <span class="badge ${b.status === "Confirmed" ? "easy" : b.status === "Cancelled" ? "difficult" : "moderate"}">${esc(b.status)}</span>
              ${b.status === "Pending" ? `<button class="btn outline sm" data-bstat="${b.id}|Confirmed">Confirm</button>` : ""}
              ${b.status !== "Cancelled" ? `<button class="btn ghost sm" data-bstat="${b.id}|Cancelled" style="color:var(--danger)">Cancel</button>` : ""}
            </div>
          </div>
          ${b.lead ? `<div class="booking-meta xs">
            <div><strong>Lead Hiker:</strong> ${esc(b.lead.name)} (${esc(b.lead.nationalityType)}${b.lead.country ? ` • ${esc(b.lead.country)}` : ""}) • Age ${esc(b.lead.age)}</div>
            <div><strong>IC/Passport:</strong> ${esc(b.lead.icPassport)} • <strong>Phone:</strong> ${esc(b.lead.phone)} • <strong>Emergency:</strong> ${esc(b.lead.emergencyPhone)}</div>
            ${Array.isArray(b.members) && b.members.length ? `<div style="margin-top:4px"><strong>Party Members (${b.members.length}):</strong> ${b.members.map((m, i) => `${i + 1}. ${esc(m.name)} (IC: ${esc(m.ic)}, ${esc(m.phone)})`).join(" • ")}</div>` : ""}
          </div>` : ""}
        </div>`).join("") : `<div class="card muted">No bookings yet.</div>`}</div>
      `}
    </div>`;
  }

  function viewPerformance() {
    const st = stats();
    const rec = [...state.sessions].sort((a, b) => a.date - b.date).slice(-6);
    const maxKm = Math.max(1, ...rec.map((x) => x.km));
    const maxEl = Math.max(1, ...rec.map((x) => x.elev));
    return `<div class="stack" style="gap:16px">
      <div class="grid g-4">
        <div class="stat-tile"><div class="stat-val">${st.count}</div><div class="stat-lbl">Sessions</div></div>
        <div class="stat-tile"><div class="stat-val">${st.km.toFixed(1)} km</div><div class="stat-lbl">Total Distance</div></div>
        <div class="stat-tile"><div class="stat-val">${st.elev}m</div><div class="stat-lbl">Elevation Gain</div></div>
        <div class="stat-tile"><div class="stat-val">${st.spd.toFixed(1)} km/h</div><div class="stat-lbl">Avg Speed</div></div>
      </div>
      <div class="grid g-2">
        <div class="card stack"><h3>Session Distance (km)</h3>
          <svg viewBox="0 0 360 170" style="width:100%;height:170px">${rec.map((s, i) => { const bh = (s.km / maxKm) * 120; const x = 20 + i * 56; return `<rect x="${x}" y="${140 - bh}" width="34" height="${bh}" rx="7" fill="#174B35"/><text x="${x + 17}" y="${134 - bh}" font-size="10" text-anchor="middle" fill="currentColor">${s.km}</text><text x="${x + 17}" y="158" font-size="9.5" text-anchor="middle" fill="#6b756d">${esc(s.trailName.slice(0,6))}</text>`; }).join("")}</svg>
        </div>
        <div class="card stack"><h3>Elevation Progress (m)</h3>
          <svg viewBox="0 0 360 170" style="width:100%;height:170px">${(() => { if (!rec.length) return ""; const pts = rec.map((s, i) => [20 + (i / Math.max(1, rec.length - 1)) * 320, 140 - (s.elev / maxEl) * 110]); const line = pts.map((p) => p.join(",")).join(" "); return `<polygon points="20,145 ${line} 340,145" fill="#B7D879" opacity="0.35"/><polyline points="${line}" fill="none" stroke="#174B35" stroke-width="3"/>${pts.map((p) => `<circle cx="${p[0]}" cy="${p[1]}" r="5" fill="#174B35" stroke="#fff" stroke-width="2"/>`).join("")}`; })()}</svg>
        </div>
      </div>
    </div>`;
  }

  function viewAchievements(u) {
    const lv = levelFor(u.ecoPoints);
    const pct = Math.min(100, Math.round(((u.ecoPoints - lv.min) / Math.max(1, lv.max - lv.min)) * 100));
    return `<div class="stack" style="gap:16px">
      <div class="card dark-forest stack">
        <div class="between"><div><div class="xs" style="color:var(--lime)">CURRENT EXPLORER LEVEL</div><h2>${esc(lv.name)}</h2></div><span class="badge" style="background:var(--lime);color:#0E3323">🌿 ${u.ecoPoints} Eco Points</span></div>
        <div class="progress"><div style="width:${pct}%"></div></div>
        <div class="small" style="opacity:.85">${Math.max(0, lv.max - u.ecoPoints)} pts to next tier</div>
      </div>
      <div class="grid g-3">${D.BADGES.map((b) => { const on = state.earnedBadges.includes(b.key); return `<div class="card stack" style="opacity:${on ? 1 : 0.65}"><div class="between"><span style="font-size:26px">${on ? "🏅" : "🔒"}</span><span class="badge ${on ? "" : "moderate"}">+${b.pts} pts</span></div><strong>${esc(b.title)}</strong><div class="small muted">${esc(b.desc)}</div><div class="xs">${on ? "Unlocked" : esc(b.req)}</div></div>`; }).join("")}</div>
    </div>`;
  }

  function viewHistory() {
    return `<div class="stack" style="gap:12px">${state.sessions.map((s) => `<div class="card between wrap"><div><strong>${esc(s.trailName)}</strong><div class="xs muted">${fmtDate(s.date)} • ${esc(s.cp)}</div></div><div class="row"><span class="badge ${s.diff.toLowerCase()}">${esc(s.diff)}</span><strong>${s.km.toFixed(1)} km</strong><span class="small muted">${fmtTime(s.sec)}</span><span class="small">+${s.elev}m</span></div></div>`).join("")}</div>`;
  }

  function viewCommunity(u) {
    const board = [...state.users].sort((a, b) => b.ecoPoints - a.ecoPoints);
    return `<div class="stack" style="gap:16px">
      <div class="tabs">
        <button class="tab ${commTab === "feed" ? "active" : ""}" data-ctab="feed">Feed</button>
        <button class="tab ${commTab === "events" ? "active" : ""}" data-ctab="events">Group Hikes</button>
        <button class="tab ${commTab === "board" ? "active" : ""}" data-ctab="board">Leaderboard</button>
      </div>
      ${commTab === "feed" ? `
        <form id="post-form" class="card stack">
          <strong>Share a Hiking Moment</strong>
          <div class="grid g-2"><input class="input" name="trail" placeholder="Trail name (e.g. Bukit Broga)" required /><select class="select" name="cat"><option>Trip Report</option><option>Eco Action</option><option>Conditions</option></select></div>
          <textarea class="textarea" name="text" rows="2" placeholder="Share conditions, wildlife sightings, or tips..." required></textarea>
          <div class="between wrap"><input type="file" id="post-photo" accept="image/*" class="small" /><button class="btn sm" type="submit">Post Update</button></div>
        </form>
        <div class="stack">${state.posts.map((p) => `<div class="card stack">
          <div class="between"><div class="row"><div class="avatar" style="width:40px;height:40px;background:#174B35">${esc(p.initials)}</div><div><strong>${esc(p.author)}</strong><div class="xs muted">${esc(p.role)} • ${esc(p.trail)}</div></div></div><span class="badge">${esc(p.cat)}</span></div>
          <p class="small" style="margin:0">${esc(p.text)}</p>
          ${p.photo ? `<img src="${p.photo}" alt="Hike photo" style="width:100%;max-height:260px;object-fit:cover;border-radius:14px"/>` : ""}
          <div class="row"><button class="btn ghost sm" data-like="${p.id}">${p.liked ? "♥" : "♡"} ${p.likes}</button><span class="xs muted">${p.comments.length} comments</span></div>
          <form class="row" data-comment-form="${p.id}"><input class="input" placeholder="Add a comment..." required /><button class="btn outline sm" type="submit">Reply</button></form>
          ${p.comments.map((c) => `<div class="xs" style="padding-left:8px;border-left:2px solid var(--border)"><strong>${esc(c.a)}:</strong> ${esc(c.t)}</div>`).join("")}
        </div>`).join("")}</div>
      ` : commTab === "events" ? `
        <div class="grid g-2">${state.events.map((e) => `<div class="card stack"><div class="between"><strong>${esc(e.title)}</strong><span class="badge ${e.diff.toLowerCase()}">${esc(e.diff)}</span></div><div class="small muted">${esc(e.trail)} • ${esc(e.date)}</div><div class="progress"><div style="width:${Math.round((e.filled / e.total) * 100)}%"></div></div><div class="between small"><span>${e.filled}/${e.total} joined</span><button class="btn ${e.joined ? "outline" : ""} sm" data-join="${e.id}">${e.joined ? "Leave" : "Join Event"}</button></div></div>`).join("")}</div>
      ` : `
        <div class="stack">${board.map((m, i) => `<div class="card between"><div class="row"><strong class="font-display" style="font-size:20px;width:34px;color:${i === 0 ? "#D4A024" : "var(--forest)"}">#${i + 1}</strong><div><strong>${esc(m.name)} ${m.id === u.id ? "(You)" : ""}</strong><div class="xs muted">${esc(levelFor(m.ecoPoints).name)}</div></div></div><strong style="color:var(--forest)">${m.ecoPoints} pts</strong></div>`).join("")}</div>
      `}
    </div>`;
  }

  function viewProfile(u) {
    const st = stats();
    return `<div class="stack" style="gap:16px">
      <div class="card dark-forest between wrap">
        <div class="row"><div class="avatar" style="width:62px;height:62px;background:#4F8B5B;font-size:22px">${esc(u.name.split(" ").map((w) => w[0]).join("").slice(0,2))}</div><div><h2>${esc(u.name)}</h2><div class="small" style="opacity:.8">${esc(u.email)}</div><span class="badge" style="background:var(--lime);color:#0E3323;margin-top:6px">${esc(u.plan)} • ${u.ecoPoints} pts</span></div></div>
        <button class="btn danger sm" id="logout-btn">Log Out</button>
      </div>
      <div class="grid g-4">
        <div class="stat-tile"><div class="stat-val">${st.count}</div><div class="stat-lbl">Hikes</div></div>
        <div class="stat-tile"><div class="stat-val">${st.km.toFixed(1)} km</div><div class="stat-lbl">Distance</div></div>
        <div class="stat-tile"><div class="stat-val">${st.elev}m</div><div class="stat-lbl">Elevation</div></div>
        <div class="stat-tile"><div class="stat-val">${state.earnedBadges.length}/${D.BADGES.length}</div><div class="stat-lbl">Badges</div></div>
      </div>
      <div class="grid g-2">${NAV_MORE.map((n) => `<button class="card between" style="cursor:pointer;text-align:left;color:var(--text)" data-nav="${n.id}"><span class="row"><span>${n.ico}</span><strong>${n.label}</strong></span><span class="muted">→</span></button>`).join("")}</div>
    </div>`;
  }

  function viewSubscription(u) {
    return `<div class="stack" style="gap:16px">
      <div class="notice"><span>ℹ</span><span><strong>Billing Preview:</strong> Upgrade or cancel plans freely to test membership tiers. No real payment is processed.</span></div>
      <div class="grid g-3">${D.PLANS.map((p) => { const cur = u.plan === p.key; return `<div class="card stack" style="${cur ? "border:2px solid var(--forest);background:var(--lime-soft)" : ""}"><div class="between"><h3>${esc(p.name)}</h3>${cur ? `<span class="badge">CURRENT</span>` : ""}</div><div class="font-display" style="font-size:28px;font-weight:800;color:var(--forest)">${p.price === 0 ? "RM0" : "RM" + p.price.toFixed(2)}<span class="small muted">/mo</span></div><div class="small muted">${esc(p.tag)}</div><ul class="small" style="margin:0;padding-left:18px">${p.features.map((f) => `<li>${esc(f)}</li>`).join("")}</ul><button class="btn ${cur ? "outline" : ""} full" data-plan="${p.key}">${cur ? "Active Plan" : "Activate Plan"}</button></div>`; }).join("")}</div>
      <div class="card stack"><h3>History</h3>${state.subHistory.map((h) => `<div class="between small"><span><strong>${esc(h.plan)}</strong> — ${esc(h.action)}</span><span class="muted">${fmtDate(h.date)}</span></div>`).join("")}</div>
    </div>`;
  }

  function viewNotifications() {
    return `<div class="stack" style="gap:12px">
      <div class="between"><h3>Notification Centre</h3><button class="btn outline sm" id="mark-all-read">Mark All Read</button></div>
      ${state.notifications.map((n) => `<div class="card between" style="cursor:pointer;${n.read ? "" : "background:var(--lime-soft)"}" data-read-n="${n.id}"><div><strong>${esc(n.title)}</strong><div class="small muted">${esc(n.msg)}</div><div class="xs muted">${esc(n.cat)} • ${fmtDate(n.date)}</div></div>${n.read ? "" : `<span class="badge">NEW</span>`}</div>`).join("")}
    </div>`;
  }

  function viewSettings(u) {
    return `<div class="grid g-2">
      <form id="prof-form" class="card stack">
        <h3>Edit Profile</h3>
        <div><label class="label">Full Name</label><input class="input" name="name" value="${esc(u.name)}" required /></div>
        <div><label class="label">Fitness Level</label><select class="select" name="fit">${["Beginner","Intermediate","Advanced"].map((f) => `<option ${u.fitness === f ? "selected" : ""}>${f}</option>`).join("")}</select></div>
        <div><label class="label">Emergency Contact</label><input class="input" name="ename" value="${esc(u.emergencyName)}" /></div>
        <div><label class="label">Emergency Phone</label><input class="input" name="ephone" value="${esc(u.emergencyPhone)}" /></div>
        <button class="btn" type="submit">Save Profile</button>
      </form>
      <div class="card stack">
        <h3>Preferences</h3>
        <label class="between small"><span>Dark Mode</span><input type="checkbox" id="set-dark" ${state.dark ? "checked" : ""}/></label>
        <label class="between small"><span>Weather Alerts</span><input type="checkbox" id="set-nw" ${state.notifPrefs.weather ? "checked" : ""}/></label>
        <label class="between small"><span>Share GPS Location</span><input type="checkbox" id="set-loc" ${state.privacy.shareLoc ? "checked" : ""}/></label>
        <select class="select" id="set-lang"><option ${state.language === "English" ? "selected" : ""}>English</option><option ${state.language === "Bahasa Malaysia" ? "selected" : ""}>Bahasa Malaysia</option></select>
        <div class="between" style="padding:10px 12px;border-radius:12px;background:var(--lime-soft)">
          <div class="row" style="gap:10px">
            <img src="icons/icon-192.png" alt="TrekGuide" style="width:34px;height:34px;border-radius:8px" />
            <div><strong class="small" style="display:block">Phone App Install</strong><span class="xs muted">${isStandalone() ? "Installed on this device" : "Add TrekGuide to your home screen"}</span></div>
          </div>
          ${isStandalone() ? `<span class="badge">✓ Installed</span>` : `<button type="button" class="btn sm" data-install-app>Install App</button>`}
        </div>
        <button class="btn outline sm" id="reset-demo">Reset Demo Data</button>
        <button class="btn danger sm" id="logout-btn2">Log Out</button>
      </div>
    </div>`;
  }

  function bindShell() {
    document.querySelectorAll("[data-nav]").forEach((b) => b.addEventListener("click", () => { page = b.dataset.nav; render(); window.scrollTo(0, 0); }));
    document.getElementById("toggle-sidebar")?.addEventListener("click", () => { state.collapsed = !state.collapsed; save(); render(); });
    document.getElementById("toggle-theme")?.addEventListener("click", () => { state.dark = !state.dark; save(); render(); });
    document.querySelectorAll("[data-install-app]").forEach((b) => b.addEventListener("click", triggerInstall));
    document.getElementById("install-dismiss")?.addEventListener("click", () => { installDismissed = true; render(); });
    // Live Southeast Asian Mountain Weather bindings
    document.querySelectorAll("[data-wpeak]").forEach((b) => b.addEventListener("click", () => {
      const id = b.dataset.wpeak;
      weatherState.peakId = id;
      if (weatherState.cache[id]) { weatherState.error = null; weatherState.loading = false; render(); }
      else fetchMountainWeather(id, true);
    }));
    document.getElementById("w-refresh")?.addEventListener("click", () => fetchMountainWeather(weatherState.peakId, true));
    document.getElementById("w-retry")?.addEventListener("click", () => fetchMountainWeather(weatherState.peakId, true));
    if (page === "home" && !weatherState.cache[weatherState.peakId] && !weatherState.loading && !weatherState.error) {
      fetchMountainWeather(weatherState.peakId, false);
    }
    document.querySelectorAll("[data-fav-trail]").forEach((b) => b.addEventListener("click", (e) => {
      e.stopPropagation();
      const t = state.trails.find((x) => x.id === b.dataset.favTrail);
      if (t) { t.fav = !t.fav; save(); toast(t.fav ? `Saved ${t.name}` : "Removed from favourites"); render(); }
    }));
    document.querySelectorAll("[data-open-trail]").forEach((c) => c.addEventListener("click", () => {
      const t = state.trails.find((x) => x.id === c.dataset.openTrail);
      if (!t) return;
      const tc = countryFor(t.state);
      const tloc = tc === t.state ? `${flagFor(tc)} ${t.loc}, ${tc}` : `${flagFor(tc)} ${t.loc}, ${t.state}`;
      const renderTrailModal = () => {
        const items = getTrailChecklistItems(t);
        state.trailChecklists = state.trailChecklists || {};
        const checked = Array.isArray(state.trailChecklists[t.id]) ? state.trailChecklists[t.id] : [];
        const packed = items.filter((it) => checked.includes(it)).length;
        const pct = items.length ? Math.round((packed / items.length) * 100) : 0;
        openModal(`<div class="stack" style="gap:12px">
          <div class="trail-art" style="border-radius:16px;height:186px">${trailArtHtml(t.theme, t.name)}<div class="bottom-left"><h2 style="font-size:22px;text-shadow:0 1px 4px rgba(0,0,0,0.5)">${esc(t.name)}</h2><div class="xs" style="text-shadow:0 1px 3px rgba(0,0,0,0.5)">${esc(tloc)} • ${fmtCoords(t.lat, t.lng)}</div></div></div>
          <div class="row wrap"><span class="badge ${t.diff.toLowerCase()}">${esc(t.diff)}</span><span class="badge gold">★ ${t.rating}</span><span class="small">${t.km} km • ${fmtMins(t.mins)} • ${t.elev}m</span></div>
          ${buildElevationChartSvg(t, null)}
          <p class="small" style="margin:0">${esc(t.desc)}</p>
          <div class="checklist-card stack" style="gap:8px">
            <div class="between"><strong class="small">🎒 Packing Checklist</strong><span class="xs mono muted">${packed} / ${items.length} packed</span></div>
            <div class="progress-bar"><div class="progress-fill" style="width:${pct}%"></div></div>
            <div class="stack" style="gap:6px">
              ${items.map((it) => {
                const isOn = checked.includes(it);
                return `<label class="check-item ${isOn ? "checked" : ""}"><input type="checkbox" data-tchk="${esc(it)}" ${isOn ? "checked" : ""} /><span>${esc(it)}</span></label>`;
              }).join("")}
            </div>
          </div>
          <div class="small"><strong>Permits:</strong> ${esc(t.permit)}</div>
          <div class="small"><strong>Safety:</strong> ${esc(t.safety)}</div>
          <div class="small"><strong>Best Season:</strong> ${esc(t.best)}</div>
          <div class="row wrap">
            <button class="btn" id="m-nav">Navigate Here</button>
            ${isMountainTrail(t) ? `<button class="btn lime" id="m-book-mtn">🧭 Book Guide</button>` : ""}
            <a class="btn outline" style="text-decoration:none" href="https://www.google.com/maps/dir/?api=1&destination=${encodeURIComponent(t.lat + "," + t.lng)}" target="_blank" rel="noopener noreferrer">Google Maps ↗</a>
            <button class="btn outline" id="m-close">Close</button>
          </div>
        </div>`);
        document.getElementById("m-close").onclick = closeModal;
        document.getElementById("m-nav").onclick = () => { navTrailId = t.id; page = "navigation"; navTab = "map"; closeModal(); render(); };
        document.getElementById("m-book-mtn")?.addEventListener("click", () => openMountainBookingModal(t));
        document.querySelectorAll("[data-tchk]").forEach((cb) => cb.addEventListener("change", () => {
          const item = cb.dataset.tchk;
          const cur = Array.isArray(state.trailChecklists[t.id]) ? state.trailChecklists[t.id] : [];
          state.trailChecklists[t.id] = cb.checked ? [...new Set([...cur, item])] : cur.filter((x) => x !== item);
          save();
          renderTrailModal();
        }));
      };
      renderTrailModal();
    }));

    function openMountainBookingModal(trail) {
      const tc = countryFor(trail.state);
      const localGuides = state.guides.filter((g) => countryFor(g.loc) === tc);
      const otherGuides = state.guides.filter((g) => countryFor(g.loc) !== tc);
      const u = user();
      const defaultDate = new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10);

      let step = 1; // 1 = select guide, 2 = individual & party details, 3 = confirmation
      let selectedGuide = null;
      let errMsg = "";
      let completedBooking = null;
      const form = {
        date: defaultDate,
        name: (u && u.name) || "",
        nationalityType: "Malaysian (Local)",
        country: "",
        icPassport: "",
        age: "",
        phone: "",
        emergencyPhone: "",
        extraMembersCount: 0,
        members: []
      };

      const ensureMembers = (count) => {
        const n = Math.max(0, Math.min(10, Number(count) || 0));
        form.extraMembersCount = n;
        while (form.members.length < n) form.members.push({ name: "", ic: "", phone: "" });
        if (form.members.length > n) form.members.length = n;
      };

      const renderGuideRow = (g) => {
        const photo = (D.GUIDE_PHOTOS && D.GUIDE_PHOTOS[g.id]) || "";
        const gc = countryFor(g.loc);
        const locTxt = gc === g.loc ? `${flagFor(gc)} ${g.loc}` : `${flagFor(gc)} ${g.loc}, ${gc}`;
        const telHref = `tel:${String(g.phone || "").replace(/[^+\d]/g, "")}`;
        return `<div class="bk-guide-card" data-pick-guide="${esc(g.id)}">
          <div class="row" style="align-items:flex-start;flex:1;min-width:210px">
            <div class="avatar avatar-photo" style="background:${g.color}">${esc(g.initials)}${photo ? `<img src="${esc(photo)}" alt="${esc(g.name)}" onerror="this.remove()" />` : ""}</div>
            <div class="stack" style="gap:2px;flex:1">
              <div class="between wrap" style="gap:6px">
                <strong>${esc(g.name)}</strong>
                <span class="font-display" style="font-weight:700;color:var(--forest)">RM${g.price}/hiker</span>
              </div>
              <div class="xs" style="color:var(--nature)">${esc(g.cert)} • ${esc(locTxt)}</div>
              <div class="xs muted">★ ${g.rating} (${g.reviews}) • ${esc(g.spec)}</div>
              <div class="xs">📞 <a class="guide-phone-link" href="${esc(telHref)}" data-stop-prop="1">${esc(g.phone)}</a></div>
            </div>
          </div>
          <button type="button" class="btn sm" data-pick-guide-btn="${esc(g.id)}">Choose →</button>
        </div>`;
      };

      const renderStep = () => {
        const stepper = `<div class="bk-stepper">
          <span class="bk-step ${step === 1 ? "active" : step > 1 ? "done" : ""}">${step > 1 ? "✓" : "1"} Select Guide</span>
          <span class="bk-sep">→</span>
          <span class="bk-step ${step === 2 ? "active" : step > 2 ? "done" : ""}">${step > 2 ? "✓" : "2"} Your Details</span>
          <span class="bk-sep">→</span>
          <span class="bk-step ${step === 3 ? "active done" : ""}">3 Complete</span>
        </div>`;

        if (step === 1) {
          openModal(`<div class="stack" style="gap:12px">
            <div class="between"><h2 style="margin:0;font-size:20px">Book Guide • ${esc(trail.name)}</h2><button class="btn ghost sm" type="button" id="mbk-close">✕</button></div>
            ${stepper}
            <div class="notice"><span>🧭</span><span><strong>Mountain Guide Required:</strong> Choose an available guide below to continue to your hiker details.</span></div>
            <div class="stack" style="gap:8px;max-height:54vh;overflow:auto;padding-right:2px">
              ${localGuides.length ? `<div class="xs muted" style="font-weight:700;text-transform:uppercase;letter-spacing:0.4px">${flagFor(tc)} Available in ${esc(tc)} (${localGuides.length})</div>${localGuides.map(renderGuideRow).join("")}` : ""}
              ${otherGuides.length ? `<div class="xs muted" style="font-weight:700;text-transform:uppercase;letter-spacing:0.4px;margin-top:6px">Other Regional Guides (${otherGuides.length})</div>${otherGuides.map(renderGuideRow).join("")}` : ""}
            </div>
            <div class="row" style="justify-content:flex-end"><button class="btn outline" type="button" id="mbk-cancel">Cancel</button></div>
          </div>`);
          document.getElementById("mbk-close").onclick = closeModal;
          document.getElementById("mbk-cancel").onclick = closeModal;
          document.querySelectorAll("[data-stop-prop]").forEach((a) => a.addEventListener("click", (ev) => ev.stopPropagation()));
          const selectGuide = (gid) => {
            selectedGuide = state.guides.find((x) => x.id === gid);
            if (!selectedGuide) return;
            errMsg = "";
            step = 2;
            renderStep();
          };
          document.querySelectorAll("[data-pick-guide]").forEach((el) => el.addEventListener("click", () => selectGuide(el.dataset.pickGuide)));
          document.querySelectorAll("[data-pick-guide-btn]").forEach((el) => el.addEventListener("click", (ev) => { ev.stopPropagation(); selectGuide(el.dataset.pickGuideBtn); }));
          return;
        }

        if (step === 2 && selectedGuide) {
          const g = selectedGuide;
          const isForeigner = form.nationalityType === "Foreigner";
          const totalHikers = 1 + form.extraMembersCount;
          const totalCost = g.price * totalHikers;
          const photo = (D.GUIDE_PHOTOS && D.GUIDE_PHOTOS[g.id]) || "";
          openModal(`<form id="mbk-details-form" class="stack" style="gap:12px">
            <div class="between"><h2 style="margin:0;font-size:20px">Individual & Party Details</h2><button class="btn ghost sm" type="button" id="mbk-close">✕</button></div>
            ${stepper}
            <div class="bk-selected-guide between wrap">
              <div class="row">
                <div class="avatar avatar-photo" style="width:40px;height:40px;font-size:13px;background:${g.color}">${esc(g.initials)}${photo ? `<img src="${esc(photo)}" alt="${esc(g.name)}" onerror="this.remove()" />` : ""}</div>
                <div>
                  <strong class="small">${esc(g.name)}</strong>
                  <div class="xs muted">RM${g.price}/hiker • ${esc(g.phone)}</div>
                </div>
              </div>
              <button type="button" class="btn outline sm" id="mbk-change-guide">Change Guide</button>
            </div>
            ${errMsg ? `<div class="notice warn"><span>⚠</span><span>${esc(errMsg)}</span></div>` : ""}
            <div class="stack" style="gap:10px;max-height:52vh;overflow:auto;padding-right:2px">
              <div class="grid g-2">
                <div><label class="label">Full Name *</label><input class="input" id="mbk-name" value="${esc(form.name)}" placeholder="e.g. Ahmad Bin Ali" required /></div>
                <div><label class="label">Trek Date *</label><input class="input" id="mbk-date" type="date" value="${esc(form.date)}" required /></div>
              </div>
              <div class="grid g-2">
                <div>
                  <label class="label">Nationality / Status *</label>
                  <select class="select" id="mbk-nat">
                    <option value="Malaysian (Local)" ${!isForeigner ? "selected" : ""}>Malaysian (Local)</option>
                    <option value="Foreigner" ${isForeigner ? "selected" : ""}>Foreigner</option>
                  </select>
                </div>
                ${isForeigner ? `<div><label class="label">Country / Nationality *</label><input class="input" id="mbk-country" value="${esc(form.country)}" placeholder="e.g. Singapore, Japan" required /></div>` : `<div><label class="label">Age *</label><input class="input" id="mbk-age" type="number" min="10" max="90" value="${esc(form.age)}" placeholder="e.g. 26" required /></div>`}
              </div>
              <div class="grid g-2">
                <div><label class="label">${isForeigner ? "Passport Number *" : "IC Number (MyKad) *"}</label><input class="input" id="mbk-ic" value="${esc(form.icPassport)}" placeholder="${isForeigner ? "e.g. A12345678" : "e.g. 980512-14-5432"}" required /></div>
                ${isForeigner ? `<div><label class="label">Age *</label><input class="input" id="mbk-age" type="number" min="10" max="90" value="${esc(form.age)}" placeholder="e.g. 26" required /></div>` : `<div><label class="label">Phone Number *</label><input class="input" id="mbk-phone" type="tel" value="${esc(form.phone)}" placeholder="e.g. +60 12-345 6789" required /></div>`}
              </div>
              <div class="grid g-2">
                ${isForeigner ? `<div><label class="label">Phone Number *</label><input class="input" id="mbk-phone" type="tel" value="${esc(form.phone)}" placeholder="e.g. +65 9123 4567" required /></div>` : ""}
                <div ${!isForeigner ? 'style="grid-column:1/-1"' : ""}><label class="label">Emergency Phone Number *</label><input class="input" id="mbk-emg" type="tel" value="${esc(form.emergencyPhone)}" placeholder="Family / friend contact in case of emergency" required /></div>
              </div>
              <div class="bk-party-box stack" style="gap:10px">
                <div class="between wrap">
                  <div>
                    <strong class="small">Party Members</strong>
                    <div class="xs muted">Add extra hikers joining you (excluding yourself)</div>
                  </div>
                  <div class="row" style="gap:8px">
                    <button type="button" class="btn outline sm" id="mbk-m-dec" ${form.extraMembersCount <= 0 ? "disabled" : ""}>−</button>
                    <strong id="mbk-m-cnt" style="min-width:20px;text-align:center">${form.extraMembersCount}</strong>
                    <button type="button" class="btn outline sm" id="mbk-m-inc" ${form.extraMembersCount >= 10 ? "disabled" : ""}>+</button>
                  </div>
                </div>
                ${form.members.map((m, idx) => `<div class="bk-member-row stack" style="gap:6px">
                  <div class="xs" style="font-weight:700;color:var(--forest)">Member ${idx + 1}</div>
                  <div class="grid g-3" style="gap:8px">
                    <input class="input" data-mem-idx="${idx}" data-mem-field="name" value="${esc(m.name)}" placeholder="Full Name *" required />
                    <input class="input" data-mem-idx="${idx}" data-mem-field="ic" value="${esc(m.ic)}" placeholder="IC / Passport *" required />
                    <input class="input" data-mem-idx="${idx}" data-mem-field="phone" type="tel" value="${esc(m.phone)}" placeholder="Phone Number *" required />
                  </div>
                </div>`).join("")}
              </div>
            </div>
            <div class="bk-total-bar between wrap">
              <span class="small">Total: <strong>${totalHikers} hiker${totalHikers === 1 ? "" : "s"}</strong> × RM${g.price}</span>
              <strong class="font-display" style="font-size:18px;color:var(--forest)">RM${totalCost}</strong>
            </div>
            <div class="row wrap" style="justify-content:space-between">
              <button class="btn outline" type="button" id="mbk-back">← Back</button>
              <button class="btn" type="submit">Complete Booking</button>
            </div>
          </form>`);

          const syncInputs = () => {
            form.name = document.getElementById("mbk-name")?.value.trim() ?? form.name;
            form.date = document.getElementById("mbk-date")?.value ?? form.date;
            form.nationalityType = document.getElementById("mbk-nat")?.value ?? form.nationalityType;
            form.country = document.getElementById("mbk-country")?.value.trim() ?? form.country;
            form.icPassport = document.getElementById("mbk-ic")?.value.trim() ?? form.icPassport;
            form.age = document.getElementById("mbk-age")?.value.trim() ?? form.age;
            form.phone = document.getElementById("mbk-phone")?.value.trim() ?? form.phone;
            form.emergencyPhone = document.getElementById("mbk-emg")?.value.trim() ?? form.emergencyPhone;
            document.querySelectorAll("[data-mem-idx]").forEach((el) => {
              const i = Number(el.dataset.memIdx);
              if (form.members[i]) form.members[i][el.dataset.memField] = el.value;
            });
          };

          document.getElementById("mbk-close").onclick = closeModal;
          document.getElementById("mbk-back").onclick = () => { syncInputs(); step = 1; renderStep(); };
          document.getElementById("mbk-change-guide").onclick = () => { syncInputs(); step = 1; renderStep(); };
          document.getElementById("mbk-nat").onchange = () => { syncInputs(); renderStep(); };
          document.getElementById("mbk-m-dec").onclick = () => { syncInputs(); ensureMembers(form.extraMembersCount - 1); renderStep(); };
          document.getElementById("mbk-m-inc").onclick = () => { syncInputs(); ensureMembers(form.extraMembersCount + 1); renderStep(); };

          document.getElementById("mbk-details-form").onsubmit = (ev) => {
            ev.preventDefault();
            syncInputs();
            if (!form.name || !form.icPassport || !form.age || !form.phone || !form.emergencyPhone || (form.nationalityType === "Foreigner" && !form.country)) {
              errMsg = "Please complete all required individual hiker fields.";
              renderStep();
              return;
            }
            const missingMember = form.members.findIndex((m) => !m.name.trim() || !m.ic.trim() || !m.phone.trim());
            if (missingMember >= 0) {
              errMsg = `Please fill in Name, IC/Passport, and Phone Number for Member ${missingMember + 1}.`;
              renderStep();
              return;
            }
            const hikers = 1 + form.members.length;
            const bk = {
              id: "b_" + Date.now(),
              guideId: g.id,
              guideName: g.name,
              guidePhone: g.phone,
              trailId: trail.id,
              trailName: trail.name,
              date: new Date(form.date).getTime() || Date.now(),
              people: hikers,
              total: hikers * g.price,
              status: "Pending",
              lead: {
                name: form.name,
                nationalityType: form.nationalityType,
                country: form.nationalityType === "Foreigner" ? form.country : "Malaysia",
                icPassport: form.icPassport,
                age: form.age,
                phone: form.phone,
                emergencyPhone: form.emergencyPhone
              },
              members: form.members.map((m) => ({ name: m.name.trim(), ic: m.ic.trim(), phone: m.phone.trim() }))
            };
            state.bookings.unshift(bk);
            save();
            completedBooking = bk;
            step = 3;
            toast(`Booking completed for ${trail.name}!`);
            renderStep();
          };
          return;
        }

        if (step === 3 && completedBooking && selectedGuide) {
          const bk = completedBooking;
          const g = selectedGuide;
          const memberLines = bk.members.map((m, i) => `  ${i + 1}. ${m.name} (IC: ${m.ic}, Phone: ${m.phone})`).join("\n");
          const waSummary = [
            `Hi ${g.name}, I would like to confirm my mountain guide booking on TrekGuide:`,
            `Trail: ${bk.trailName}`,
            `Date: ${fmtDate(bk.date)}`,
            `Lead Hiker: ${bk.lead.name} (${bk.lead.nationalityType}${bk.lead.nationalityType === "Foreigner" ? " - " + bk.lead.country : ""})`,
            `IC/Passport: ${bk.lead.icPassport} | Age: ${bk.lead.age}`,
            `Phone: ${bk.lead.phone} | Emergency: ${bk.lead.emergencyPhone}`,
            bk.members.length ? `Party Members (${bk.members.length}):\n${memberLines}` : "Party Members: Solo",
            `Total Hikers: ${bk.people} | Est. Total: RM${bk.total}`
          ].join("\n");
          const waUrl = waHrefForGuide(g, bk.trailName, waSummary);
          const telHref = `tel:${String(g.phone || "").replace(/[^+\d]/g, "")}`;

          openModal(`<div class="stack" style="gap:12px">
            ${stepper}
            <div style="text-align:center;padding:8px 0">
              <div style="width:52px;height:52px;border-radius:999px;background:var(--lime-soft);color:var(--forest);display:grid;place-items:center;font-size:26px;margin:0 auto 8px">✓</div>
              <h2 style="margin:0;font-size:22px">Booking Complete!</h2>
              <p class="small muted" style="margin:4px 0 0">Saved locally in My Bookings. You can also send this summary to your guide.</p>
            </div>
            <div class="booking-meta stack" style="gap:6px;font-size:13px">
              <div><strong>Trail:</strong> ${esc(bk.trailName)} • ${fmtDate(bk.date)}</div>
              <div><strong>Guide:</strong> ${esc(bk.guideName)} • ${esc(bk.guidePhone)} (RM${g.price}/hiker)</div>
              <div><strong>Lead Hiker:</strong> ${esc(bk.lead.name)} (${esc(bk.lead.nationalityType)}${bk.lead.nationalityType === "Foreigner" ? ` - ${esc(bk.lead.country)}` : ""}), Age ${esc(bk.lead.age)}</div>
              <div><strong>IC / Passport:</strong> ${esc(bk.lead.icPassport)}</div>
              <div><strong>Phone:</strong> ${esc(bk.lead.phone)} • <strong>Emergency:</strong> ${esc(bk.lead.emergencyPhone)}</div>
              ${bk.members.length ? `<div><strong>Party Members (${bk.members.length}):</strong><br/>${bk.members.map((m, i) => `${i + 1}. ${esc(m.name)} — IC: ${esc(m.ic)}, ${esc(m.phone)}`).join("<br/>")}</div>` : `<div><strong>Party Members:</strong> Solo hiker</div>`}
              <div class="between" style="padding-top:6px;border-top:1px solid var(--border)"><strong>Total (${bk.people} hiker${bk.people === 1 ? "" : "s"})</strong><strong style="color:var(--forest)">RM${bk.total}</strong></div>
            </div>
            <div class="row wrap">
              <a class="wa-btn" style="flex:1;min-height:42px;font-size:13px" href="${esc(waUrl)}" target="_blank" rel="noopener noreferrer">Send to Guide on WhatsApp</a>
              <a class="btn outline" style="text-decoration:none" href="${esc(telHref)}">Call Guide</a>
            </div>
            <div class="row wrap" style="justify-content:flex-end">
              <button class="btn outline" type="button" id="mbk-view-bookings">View My Bookings</button>
              <button class="btn" type="button" id="mbk-done">Done</button>
            </div>
          </div>`);
          document.getElementById("mbk-done").onclick = closeModal;
          document.getElementById("mbk-view-bookings").onclick = () => { closeModal(); guideFilter.tab = "book"; page = "guides"; render(); };
        }
      };

      renderStep();
    }

    document.querySelectorAll("[data-book-mountain]").forEach((b) => b.addEventListener("click", (ev) => {
      ev.stopPropagation();
      const t = state.trails.find((x) => x.id === b.dataset.bookMountain);
      if (t) openMountainBookingModal(t);
    }));

    // Explore bindings
    document.getElementById("ex-q")?.addEventListener("input", (e) => {
      const pos = e.target.selectionStart;
      exploreFilter.q = e.target.value;
      render();
      const el = document.getElementById("ex-q");
      if (el) { el.focus(); el.setSelectionRange(pos, pos); }
    });
    document.getElementById("ex-country")?.addEventListener("change", (e) => { exploreFilter.country = e.target.value; render(); });
    document.querySelectorAll("[data-excountry]").forEach((b) => b.addEventListener("click", () => { exploreFilter.country = b.dataset.excountry; render(); }));
    document.getElementById("ex-diff")?.addEventListener("change", (e) => { exploreFilter.diff = e.target.value; render(); });
    document.getElementById("ex-dist")?.addEventListener("change", (e) => { exploreFilter.dist = e.target.value; render(); });
    document.getElementById("ex-fav")?.addEventListener("click", () => { exploreFilter.fav = !exploreFilter.fav; render(); });

    // Navigation bindings
    document.querySelectorAll("[data-navtab]").forEach((b) => b.addEventListener("click", () => { navTab = b.dataset.navtab; render(); }));
    document.querySelectorAll("[data-mapmode]").forEach((b) => b.addEventListener("click", () => { navMapMode = b.dataset.mapmode; render(); }));
    document.querySelectorAll("[data-gmaplayer]").forEach((b) => b.addEventListener("click", () => { gmapLayer = b.dataset.gmaplayer; render(); }));
    document.querySelectorAll("[data-navcountry]").forEach((b) => b.addEventListener("click", () => {
      navCountry = b.dataset.navcountry;
      const list = navCountry === "All Countries" ? state.trails : state.trails.filter((x) => countryFor(x.state) === navCountry);
      if (!navRunning && list.length && !list.some((x) => x.id === navTrailId)) {
        navTrailId = list[0].id; navKm = 0; navSec = 0;
      }
      render();
    }));
    document.getElementById("nav-trail")?.addEventListener("change", (e) => { navTrailId = e.target.value; navKm = 0; navSec = 0; render(); });
    document.getElementById("req-gps")?.addEventListener("click", () => {
      if (!navigator.geolocation) return toast("Browser GPS not supported; using preview coordinates.");
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          liveCoords = { lat: pos.coords.latitude, lng: pos.coords.longitude };
          liveAccuracy = pos.coords.accuracy;
          hasRealGpsFix = true;
          toast(`Browser GPS locked (±${Math.round(pos.coords.accuracy || 0)}m)!`);
          render();
        },
        () => toast("GPS permission denied; using preview coordinates.")
      );
    });
    const stopGpsWatch = () => {
      if (navWatchId !== null && navigator.geolocation) {
        try { navigator.geolocation.clearWatch(navWatchId); } catch (_) {}
        navWatchId = null;
      }
    };
    document.getElementById("nav-start")?.addEventListener("click", () => {
      navRunning = true; navPaused = false; navSec = 0; navKm = 0;
      liveTrack = []; hasRealGpsFix = false;
      clearInterval(navTimer);
      stopGpsWatch();

      if (navigator.geolocation) {
        navWatchId = navigator.geolocation.watchPosition(
          (pos) => {
            if (!navRunning || navPaused) return;
            const pt = { lat: pos.coords.latitude, lng: pos.coords.longitude };
            const prev = liveTrack[liveTrack.length - 1];
            liveCoords = pt;
            liveAccuracy = pos.coords.accuracy;
            hasRealGpsFix = true;
            if (prev) {
              const d = haversineKm(prev.lat, prev.lng, pt.lat, pt.lng);
              if (d >= 0.003 && d <= 0.5) {
                navKm += d;
                liveTrack.push(pt);
              }
            } else {
              liveTrack.push(pt);
            }
            const badge = document.getElementById("nav-gps-badge");
            if (badge) {
              badge.textContent = `Live GPS (±${Math.round(pos.coords.accuracy || 0)}m • ${liveTrack.length} pts)`;
              badge.classList.add("live");
            }
          },
          () => {},
          { enableHighAccuracy: true, maximumAge: 2000, timeout: 10000 }
        );
      }

      navTimer = setInterval(() => {
        if (!navRunning || navPaused) return;
        const tr = state.trails.find((x) => x.id === navTrailId) || state.trails[0];
        navSec += 1;
        if (!hasRealGpsFix) {
          navKm = Math.min(tr.km, navKm + 0.012);
        }
        if (page === "navigation" && navTab === "map") {
          if (navMapMode === "google") {
            const p = Math.min(1, navKm / Math.max(0.5, tr.km));
            const elKm = document.getElementById("nav-stat-km");
            const elSec = document.getElementById("nav-stat-sec");
            const elElev = document.getElementById("nav-stat-elev");
            const elSpd = document.getElementById("nav-stat-spd");
            if (elKm) elKm.textContent = `${navKm.toFixed(2)} km`;
            if (elSec) elSec.textContent = fmtTime(navSec);
            if (elElev) elElev.textContent = `${Math.round(tr.elev * (0.25 + 0.75 * p))}m`;
            if (elSpd) elSpd.textContent = `${(navKm / (navSec / 3600)).toFixed(1)} km/h`;
          } else {
            render();
          }
        }
      }, 1000);
      render();
    });
    document.getElementById("nav-pause")?.addEventListener("click", () => { navPaused = !navPaused; render(); });
    document.getElementById("nav-stop")?.addEventListener("click", () => {
      clearInterval(navTimer); stopGpsWatch(); navRunning = false; navPaused = false;
      const tr = state.trails.find((x) => x.id === navTrailId) || state.trails[0];
      const km = Math.max(0.4, +navKm.toFixed(2));
      const sec = Math.max(60, navSec);
      const gain = Math.round(tr.elev * 0.6);
      const cpSummary = ((D.TRAIL_MAPS && D.TRAIL_MAPS[tr.id]) ? D.TRAIL_MAPS[tr.id].cps.map((c) => c[2]).join(" → ") : "Start → Water Point → Rest Stop → Summit");
      state.sessions.unshift({ id: "s_" + Date.now(), trailId: tr.id, trailName: tr.name, date: Date.now(), km, sec, elev: gain, spd: +(km / (sec / 3600)).toFixed(1), diff: tr.diff, cp: cpSummary });
      const u = user(); u.ecoPoints += Math.round(km * 25 + 60);
      navKm = 0; navSec = 0; liveTrack = []; hasRealGpsFix = false; save(); toast(`Hike saved! ${tr.name} added to history.`); render();
    });
    document.querySelectorAll("[data-offline]").forEach((b) => b.addEventListener("click", () => {
      const tr = state.trails.find((x) => x.id === b.dataset.offline);
      if (tr) { tr.offline = !tr.offline; save(); toast(tr.offline ? `${tr.name} saved locally.` : `Removed offline map.`); render(); }
    }));

    // Safety bindings
    document.getElementById("sos-trigger")?.addEventListener("click", () => {
      const coord = liveCoords ? `${liveCoords.lat.toFixed(5)}, ${liveCoords.lng.toFixed(5)}` : "3.13900, 101.68690";
      openModal(`<div class="stack"><h2 style="color:var(--danger)">Send Simulated SOS Alert?</h2><p class="small">This demo logs an alert locally with GPS <span class="mono">${coord}</span>. <strong>No real emergency responders will be contacted.</strong></p><div class="row"><button class="btn danger" id="sos-ok">Log Simulated Alert</button><button class="btn outline" id="sos-no">Cancel</button></div></div>`);
      document.getElementById("sos-no").onclick = closeModal;
      document.getElementById("sos-ok").onclick = () => {
        state.alerts.unshift({ id: "al_" + Date.now(), coord, date: Date.now(), status: "Simulated Sent" });
        state.notifications.unshift({ id: "n_" + Date.now(), title: "SIMULATED SOS Logged", msg: `Saved ${coord} locally. No responders contacted.`, cat: "Safety", date: Date.now(), read: false });
        save(); closeModal(); toast("SIMULATED SOS alert saved locally."); render();
      };
    });
    document.getElementById("sos-copy")?.addEventListener("click", () => {
      const coord = liveCoords ? `${liveCoords.lat.toFixed(5)}, ${liveCoords.lng.toFixed(5)}` : "3.13900, 101.68690";
      navigator.clipboard?.writeText(`${coord} https://maps.google.com/?q=${coord}`);
      toast("GPS coordinates copied!");
    });
    document.getElementById("sos-share")?.addEventListener("click", () => {
      const coord = liveCoords ? `${liveCoords.lat.toFixed(5)}, ${liveCoords.lng.toFixed(5)}` : "3.13900, 101.68690";
      if (navigator.share) navigator.share({ title: "TrekGuide Location (DEMO)", text: `Coords: ${coord}`, url: `https://maps.google.com/?q=${coord}` }).catch(() => {});
      else toast(`Share link ready: maps.google.com/?q=${coord}`);
    });
    document.getElementById("wear-toggle")?.addEventListener("change", (e) => { state.wearable.connected = e.target.checked; save(); render(); });
    document.querySelectorAll("[data-chk]").forEach((cb) => cb.addEventListener("change", () => {
      const id = cb.dataset.chk;
      const item = D.CHECKLIST.find((x) => x.id === id);
      if (cb.checked && !state.checklist.includes(id)) {
        state.checklist.push(id); user().ecoPoints += item.pts; toast(`+${item.pts} Eco Points!`);
        if (state.checklist.length >= D.CHECKLIST.length && !state.earnedBadges.includes("eco_warrior")) state.earnedBadges.push("eco_warrior");
      } else {
        state.checklist = state.checklist.filter((x) => x !== id);
      }
      save(); render();
    }));

    // Prayer & Qibla bindings
    document.getElementById("pq-preset")?.addEventListener("change", (e) => {
      const p = D.PRAYER_PRESETS.find((x) => x.id === e.target.value);
      if (p) { prayerState.presetId = p.id; prayerState.lat = p.lat; prayerState.lng = p.lng; prayerState.label = p.label; prayerState.tz = p.tz || 8; prayerState.tzLabel = p.tzLabel || "MYT"; prayerState.liveGps = false; render(); }
    });
    document.getElementById("pq-gps")?.addEventListener("click", () => {
      if (!navigator.geolocation) return toast("GPS not supported; using trail preset.");
      navigator.geolocation.getCurrentPosition(
        (pos) => { prayerState.lat = pos.coords.latitude; prayerState.lng = pos.coords.longitude; prayerState.label = "Current Trail GPS"; prayerState.liveGps = true; toast("Updated for live GPS!"); render(); },
        () => toast("Location denied; using selected preset.")
      );
    });
    document.getElementById("pq-heading")?.addEventListener("input", (e) => {
      prayerState.heading = +e.target.value;
      const needle = document.getElementById("pq-dial-rot");
      const hTxt = document.getElementById("pq-h-val");
      const statusTxt = document.getElementById("pq-status");
      const qb = qiblaBearing(prayerState.lat, prayerState.lng);
      const diff = shortDelta(prayerState.heading, qb);
      const aligned = Math.abs(diff) <= 5;
      if (needle) needle.setAttribute("transform", `rotate(${-prayerState.heading} 130 130)`);
      if (hTxt) hTxt.textContent = `${Math.round(prayerState.heading)}° ${cardinal(prayerState.heading)}`;
      if (statusTxt) statusTxt.textContent = aligned ? "Facing Qibla — Ready to pray" : diff > 0 ? `Turn right ${Math.round(diff)}°` : `Turn left ${Math.round(Math.abs(diff))}°`;
    });

    // AR bindings
    const runAr = () => {
      arState.scanning = true; arState.seed += 1; render();
      setTimeout(() => {
        const pool = D.AR_CATALOG.filter((x) =>
          (arState.cat === "All" || x.cat === arState.cat) &&
          (arState.country === "All Countries" || (x.country || "Malaysia") === arState.country)
        );
        arState.match = pool[arState.seed % pool.length] || D.AR_CATALOG[0];
        arState.scanning = false; render();
      }, 1200);
    };
    document.getElementById("ar-file")?.addEventListener("change", (e) => {
      const f = e.target.files?.[0];
      if (!f) return;
      const rd = new FileReader();
      rd.onload = () => { arState.img = rd.result; runAr(); };
      rd.readAsDataURL(f);
    });
    document.getElementById("ar-demo")?.addEventListener("click", runAr);
    document.querySelectorAll("[data-arcat]").forEach((b) => b.addEventListener("click", () => { arState.cat = b.dataset.arcat; render(); }));
    document.querySelectorAll("[data-arcountry]").forEach((b) => b.addEventListener("click", () => { arState.country = b.dataset.arcountry; render(); }));
    document.querySelectorAll("[data-arpick]").forEach((b) => b.addEventListener("click", () => { arState.match = D.AR_CATALOG.find((x) => x.id === b.dataset.arpick); arState.img = null; render(); }));

    // AI Planner bindings
    document.getElementById("ai-form")?.addEventListener("submit", (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      const fit = fd.get("fit"), diff = fd.get("diff"), hrs = +fd.get("hrs"), st = fd.get("state"), km = +fd.get("km"), obj = fd.get("obj");
      aiResults = state.trails.map((tr) => {
        let score = 50; const reasons = [];
        const target = diff !== "All" ? diff : fit === "Beginner" ? "Easy" : fit === "Intermediate" ? "Moderate" : "Difficult";
        if (tr.diff === target) { score += 22; reasons.push(`matches ${target} comfort`); }
        if (tr.mins <= hrs * 60) { score += 16; reasons.push(`fits inside ${hrs}h`); } else score -= 12;
        const tc = countryFor(tr.state);
        if (st !== "All States" && st !== "All Regions" && (tr.state === st || tc === st)) { score += 14; reasons.push(`in ${st}`); }
        if (Math.abs(tr.km - km) <= 2.5) { score += 10; reasons.push(`near ${km} km goal`); }
        if (obj === "Sunrise Views" && ["bukit_broga", "mount_kinabalu", "gunung_datuk", "mount_bromo", "mount_pulag", "mount_rinjani", "kawah_ijen"].includes(tr.id)) { score += 10; reasons.push("famous sunrise view"); }
        if (obj === "Nature & Eco" && ["cameron_mossy", "frim_kepong", "penang_hill", "doi_inthanon", "macritchie_treetop", "bukit_timah", "langbiang"].includes(tr.id)) { score += 10; reasons.push("rich biodiversity"); }
        return { trail: tr, score: Math.min(99, Math.max(35, score)), reason: reasons.length ? `Recommended because it ${reasons.join(", ")}.` : "Balanced scenic Southeast Asian trail.", fit, obj };
      }).sort((a, b) => b.score - a.score).slice(0, 3);
      render();
    });
    document.getElementById("save-plan")?.addEventListener("click", () => {
      if (!aiResults.length) return;
      state.savedPlans.unshift({ id: "pl_" + Date.now(), fit: aiResults[0].fit, obj: aiResults[0].obj, summary: aiResults.map((r) => `${r.trail.name} (${r.score}%)`).join(" • ") });
      save(); toast("Trek plan saved locally."); render();
    });
    document.querySelectorAll("[data-del-plan]").forEach((b) => b.addEventListener("click", () => { state.savedPlans = state.savedPlans.filter((p) => p.id !== b.dataset.delPlan); save(); render(); }));

    // Guides bindings
    document.getElementById("gt-list")?.addEventListener("click", () => { guideFilter.tab = "list"; render(); });
    document.getElementById("gt-book")?.addEventListener("click", () => { guideFilter.tab = "book"; render(); });
    document.getElementById("g-q")?.addEventListener("input", (e) => {
      const pos = e.target.selectionStart;
      guideFilter.q = e.target.value;
      render();
      const el = document.getElementById("g-q");
      if (el) { el.focus(); el.setSelectionRange(pos, pos); }
    });
    document.querySelectorAll("[data-gcountry]").forEach((b) => b.addEventListener("click", () => {
      guideFilter.country = b.dataset.gcountry;
      guideFilter.loc = "All";
      render();
    }));
    document.getElementById("g-loc")?.addEventListener("change", (e) => { guideFilter.loc = e.target.value; render(); });
    document.getElementById("g-price")?.addEventListener("input", (e) => { guideFilter.maxPrice = +e.target.value; render(); });
    document.querySelectorAll("[data-fav-guide]").forEach((b) => b.addEventListener("click", () => {
      const g = state.guides.find((x) => x.id === b.dataset.favGuide); if (g) { g.fav = !g.fav; save(); render(); }
    }));
    document.querySelectorAll("[data-book-guide]").forEach((b) => b.addEventListener("click", () => {
      const g = state.guides.find((x) => x.id === b.dataset.bookGuide); if (!g) return;
      const photo = (D.GUIDE_PHOTOS && D.GUIDE_PHOTOS[g.id]) || "";
      const telHref = `tel:${String(g.phone || "").replace(/[^+\d]/g, "")}`;
      const waHref = waHrefForGuide(g);
      openModal(`<form id="bk-form" class="stack">
        <div class="row"><div class="avatar avatar-photo" style="background:${g.color}">${esc(g.initials)}${photo ? `<img src="${esc(photo)}" alt="${esc(g.name)}" onerror="this.remove()" />` : ""}</div><div><h3 style="margin:0">Book ${esc(g.name)}</h3><div class="xs muted">📞 <a class="guide-phone-link" href="${esc(telHref)}">${esc(g.phone)}</a> • ${esc(g.email)}</div></div></div>
        <div><label class="label">Trail</label><select class="select" name="trail">${state.trails.map((t) => `<option>${esc(t.name)}</option>`).join("")}</select></div>
        <div class="grid g-2"><div><label class="label">Date</label><input class="input" type="date" name="date" required /></div><div><label class="label">Participants</label><input class="input" type="number" name="people" min="1" max="12" value="2" /></div></div>
        <div class="small muted">Rate: RM${g.price}/hiker</div>
        <div class="row wrap"><button class="btn" type="submit">Send Request</button><a class="wa-btn" href="${esc(waHref)}" target="_blank" rel="noopener noreferrer">Chat on WhatsApp</a><button class="btn outline" type="button" id="bk-x">Cancel</button></div>
      </form>`);
      document.getElementById("bk-x").onclick = closeModal;
      document.getElementById("bk-form").onsubmit = (e) => {
        e.preventDefault(); const fd = new FormData(e.target); const ppl = +fd.get("people");
        state.bookings.unshift({ id: "b_" + Date.now(), guideId: g.id, guideName: g.name, trailName: fd.get("trail"), date: new Date(fd.get("date")).getTime() || Date.now(), people: ppl, total: ppl * g.price, status: "Pending" });
        save(); closeModal(); guideFilter.tab = "book"; toast("Booking request saved."); render();
      };
    }));
    document.querySelectorAll("[data-bstat]").forEach((b) => b.addEventListener("click", () => {
      const [id, st] = b.dataset.bstat.split("|");
      const bk = state.bookings.find((x) => x.id === id); if (bk) { bk.status = st; save(); toast(`Booking ${st}.`); render(); }
    }));

    // Community bindings
    document.querySelectorAll("[data-ctab]").forEach((b) => b.addEventListener("click", () => { commTab = b.dataset.ctab; render(); }));
    document.getElementById("post-form")?.addEventListener("submit", (e) => {
      e.preventDefault(); const fd = new FormData(e.target); const u = user();
      const file = document.getElementById("post-photo").files?.[0];
      const finish = (photo) => {
        state.posts.unshift({ id: "p_" + Date.now(), author: u.name, initials: u.name.split(" ").map((w) => w[0]).join("").slice(0,2), role: levelFor(u.ecoPoints).name, trail: fd.get("trail"), cat: fd.get("cat"), text: fd.get("text"), likes: 0, liked: false, comments: [], date: Date.now(), photo });
        save(); toast("Post shared!"); render();
      };
      if (file) { const r = new FileReader(); r.onload = () => finish(r.result); r.readAsDataURL(file); } else finish(null);
    });
    document.querySelectorAll("[data-like]").forEach((b) => b.addEventListener("click", () => {
      const p = state.posts.find((x) => x.id === b.dataset.like); if (p) { p.liked = !p.liked; p.likes += p.liked ? 1 : -1; save(); render(); }
    }));
    document.querySelectorAll("[data-comment-form]").forEach((f) => f.addEventListener("submit", (e) => {
      e.preventDefault(); const val = f.querySelector("input").value.trim();
      const p = state.posts.find((x) => x.id === f.dataset.commentForm); if (p && val) { p.comments.push({ a: user().name.split(" ")[0], t: val }); save(); render(); }
    }));
    document.querySelectorAll("[data-join]").forEach((b) => b.addEventListener("click", () => {
      const ev = state.events.find((x) => x.id === b.dataset.join); if (ev) { ev.joined = !ev.joined; ev.filled += ev.joined ? 1 : -1; save(); toast(ev.joined ? "Joined event!" : "Left event."); render(); }
    }));

    // Subscription, notifications, settings
    document.querySelectorAll("[data-plan]").forEach((b) => b.addEventListener("click", () => {
      const p = D.PLANS.find((x) => x.key === b.dataset.plan); if (!p) return;
      user().plan = p.key;
      state.subHistory.unshift({ id: "sh_" + Date.now(), plan: p.name, price: p.price, status: p.key === "FREE" ? "Free" : "Active", action: p.key === "FREE" ? "Switched to Free" : "Plan activated", date: Date.now() });
      save(); toast(`Switched to ${p.name}.`); render();
    }));
    document.getElementById("mark-all-read")?.addEventListener("click", () => { state.notifications.forEach((n) => n.read = true); save(); render(); });
    document.querySelectorAll("[data-read-n]").forEach((b) => b.addEventListener("click", () => {
      const n = state.notifications.find((x) => x.id === b.dataset.readN); if (n) { n.read = true; save(); render(); }
    }));
    document.getElementById("prof-form")?.addEventListener("submit", (e) => {
      e.preventDefault(); const fd = new FormData(e.target); const u = user();
      u.name = fd.get("name"); u.fitness = fd.get("fit"); u.emergencyName = fd.get("ename"); u.emergencyPhone = fd.get("ephone");
      save(); toast("Profile updated!"); render();
    });
    document.getElementById("set-dark")?.addEventListener("change", (e) => { state.dark = e.target.checked; save(); render(); });
    document.getElementById("set-nw")?.addEventListener("change", (e) => { state.notifPrefs.weather = e.target.checked; save(); });
    document.getElementById("set-loc")?.addEventListener("change", (e) => { state.privacy.shareLoc = e.target.checked; save(); });
    document.getElementById("set-lang")?.addEventListener("change", (e) => { state.language = e.target.value; save(); toast("Language updated."); });
    document.getElementById("reset-demo")?.addEventListener("click", () => { localStorage.removeItem(STORE_KEY); rememberSession = false; state = seedState(); save(); toast("Demo data reset."); render(); });
    const doLogout = () => { rememberSession = false; state.currentUserId = null; state.explicitAuth = false; save(); render(); };
    document.getElementById("logout-btn")?.addEventListener("click", doLogout);
    document.getElementById("logout-btn2")?.addEventListener("click", doLogout);
  }

  render();
})();
