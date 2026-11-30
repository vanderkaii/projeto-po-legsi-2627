const STORAGE_KEY = "colonias-web-demo-v1";

const icons = {
  overview: '<rect x="3" y="3" width="7" height="8" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="11" width="7" height="10" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/>',
  colony: '<path d="M3 19h18M5 19v-5.5a7 7 0 0 1 14 0V19M9 19v-4a3 3 0 0 1 6 0v4M12 3v2M5 7l1.5 1.5M19 7l-1.5 1.5"/>',
  mission: '<path d="M12 3 4.5 6.5v5c0 4.6 3.2 7.8 7.5 9.5 4.3-1.7 7.5-4.9 7.5-9.5v-5L12 3Z"/><path d="m9 12 2 2 4-4"/>',
  people: '<path d="M16 20v-1.5a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4V20"/><circle cx="9.5" cy="7" r="3.5"/><path d="M17 11a3.5 3.5 0 0 0 0-7M21 20v-1.5a4 4 0 0 0-3-3.9"/>',
  discovery: '<path d="M12 3v2M12 19v2M4.2 4.2l1.4 1.4M18.4 18.4l1.4 1.4M3 12h2M19 12h2M4.2 19.8l1.4-1.4M18.4 5.6l1.4-1.4"/><circle cx="12" cy="12" r="5"/>',
  search: '<circle cx="10.8" cy="10.8" r="6.8"/><path d="m16 16 4.5 4.5"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  arrow: '<path d="M5 12h14M13 6l6 6-6 6"/>',
  close: '<path d="m6 6 12 12M18 6 6 18"/>',
  edit: '<path d="m14 5 5 5M4 20l4.3-.9L19 8.4 15.6 5 4.9 15.7 4 20Z"/>',
  users: '<path d="M16 20v-1.5a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4V20"/><circle cx="9.5" cy="7" r="3.5"/><path d="M17 11a3.5 3.5 0 0 0 0-7M21 20v-1.5a4 4 0 0 0-3-3.9"/>',
  menu: '<path d="M4 6h16M4 12h16M4 18h16"/>',
  spark: '<path d="m12 3 1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8L12 3ZM19 15l1 2.5 2.5 1-2.5 1L19 22l-1-2.5-2.5-1 2.5-1L19 15Z"/>',
  logout: '<path d="M10 17l5-5-5-5M15 12H3M12 3h6a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-6"/>',
};

const seed = {
  colonies: [
    { id: "C-01", name: "Aurora", planet: "Marte", created: "2024-02-12" },
    { id: "C-02", name: "Porto Boreal", planet: "Europa", created: "2024-06-03" },
    { id: "C-03", name: "Horizonte", planet: "Marte", created: "2025-01-19" },
  ],
  people: [
    { id: "U-01", name: "Ana Silva", email: "ana.silva@colonias.pt", role: "Gestor", profession: "Gestora de colónia", colonyId: "C-01", expertise: "Operações" },
    { id: "U-02", name: "Rui Costa", email: "rui.costa@colonias.pt", role: "Gestor", profession: "Gestor de colónia", colonyId: "C-02", expertise: "Exploração" },
    { id: "U-03", name: "Inês Rocha", email: "ines.rocha@colonias.pt", role: "Gestor", profession: "Gestora de colónia", colonyId: "C-03", expertise: "Investigação" },
    { id: "U-04", name: "Marta Ferreira", email: "marta.ferreira@colonias.pt", role: "Habitante", profession: "Cientista", colonyId: "C-01", expertise: "Geologia planetária" },
    { id: "U-05", name: "Tiago Nunes", email: "tiago.nunes@colonias.pt", role: "Habitante", profession: "Engenheiro", colonyId: "C-01", expertise: "Sistemas de suporte de vida" },
    { id: "U-06", name: "Lara Costa", email: "lara.costa@colonias.pt", role: "Habitante", profession: "Exploradora", colonyId: "C-02", expertise: "" },
    { id: "U-07", name: "Diogo Martins", email: "diogo.martins@colonias.pt", role: "Habitante", profession: "Cientista", colonyId: "C-02", expertise: "Astrobiologia" },
    { id: "U-08", name: "Sofia Almeida", email: "sofia.almeida@colonias.pt", role: "Habitante", profession: "Engenheira", colonyId: "C-03", expertise: "Robótica" },
    { id: "U-09", name: "Miguel Santos", email: "miguel.santos@colonias.pt", role: "Habitante", profession: "Explorador", colonyId: "C-03", expertise: "" },
  ],
  missions: [
    { id: "M-024", title: "Levantamento geológico", objective: "Mapear os depósitos minerais da região de Valles Marineris.", colonyId: "C-01", managerId: "U-01", state: "Em curso", participantIds: ["U-04", "U-05"], created: "2026-10-12" },
    { id: "M-021", title: "Estação meteorológica", objective: "Instalar sensores e recolher dados atmosféricos durante o próximo ciclo.", colonyId: "C-02", managerId: "U-02", state: "Planeada", participantIds: ["U-06", "U-07"], created: "2026-11-02" },
    { id: "M-019", title: "Análise de amostras", objective: "Analisar as amostras recolhidas no último percurso de exploração.", colonyId: "C-01", managerId: "U-01", state: "Concluída", participantIds: ["U-04", "U-05"], created: "2026-08-15" },
    { id: "M-026", title: "Inspeção do rover", objective: "Avaliar os sistemas autónomos antes da expedição seguinte.", colonyId: "C-03", managerId: "U-03", state: "Em curso", participantIds: ["U-08", "U-09"], created: "2026-11-16" },
  ],
  discoveries: [
    { id: "D-008", title: "Cristais de silicato", type: "Geologia", missionId: "M-019", personId: "U-04", date: "2026-08-24", description: "Formações cristalinas invulgares encontradas na encosta norte." },
    { id: "D-011", title: "Variação atmosférica", type: "Atmosfera", missionId: "M-024", personId: "U-05", date: "2026-11-18", description: "Registada uma variação de pressão junto ao vale." },
  ],
};

const roleViews = {
  Administrador: { personId: null, label: "Administrador", nav: ["overview", "missions", "colonies", "people", "discoveries"] },
  Gestor: { personId: "U-01", label: "Gestor de colónia", nav: ["overview", "missions", "discoveries", "people", "colonies"] },
  Habitante: { personId: "U-04", label: "Habitante", nav: ["overview", "missions", "discoveries", "profile"] },
};

const navItems = [
  ["overview", "Visão geral", "overview"],
  ["missions", "Missões", "mission"],
  ["colonies", "Colónias", "colony"],
  ["people", "Pessoas", "people"],
  ["discoveries", "Descobertas", "discovery"],
  ["profile", "A minha área", "people"],
];
const titles = {
  overview: ["Visão geral", "Acompanhe o progresso das comunidades e das missões."],
  missions: ["Missões", "Planeie expedições e acompanhe cada etapa."],
  colonies: ["Colónias", "Conheça as comunidades e os seus recursos."],
  people: ["Pessoas", "Habitantes e gestores das comunidades."],
  discoveries: ["Descobertas", "Conhecimento registado durante a exploração."],
  profile: ["A minha área", "O seu percurso e atividade na colónia."],
};

let state = loadState();
let activeView = "overview";
let activeRole = "Administrador";
let activeFilter = "Todas";
let query = "";
let isAuthenticated = false;
let loginMessage = "";

function freshState() {
  return JSON.parse(JSON.stringify(seed));
}

function loadState() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (!saved) return freshState();
    const data = JSON.parse(saved);
    if (!data || !Array.isArray(data.colonies) || !Array.isArray(data.people) || !Array.isArray(data.missions) || !Array.isArray(data.discoveries)) {
      throw new Error("Os dados guardados não têm o formato esperado.");
    }
    return data;
  } catch (error) {
    console.error("Não foi possível carregar os dados de demonstração.", error);
    toast("Os dados guardados estão indisponíveis ou inválidos; foi carregada uma cópia de demonstração.", true);
    return freshState();
  }
}

function saveState() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (error) {
    console.error("Não foi possível guardar os dados neste navegador.", error);
    toast("Não foi possível guardar as alterações neste navegador.", true);
  }
}

function escapeHtml(value = "") {
  return String(value).replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[char]);
}

function icon(name, extraClass = "") {
  return `<svg class="${extraClass}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${icons[name] || ""}</svg>`;
}

function getColony(id) { return state.colonies.find((item) => item.id === id); }
function getPerson(id) { return state.people.find((item) => item.id === id); }
function getMission(id) { return state.missions.find((item) => item.id === id); }
function personName(id) { return getPerson(id)?.name || "Sem responsável"; }
function colonyName(id) { return getColony(id)?.name || "Sem colónia"; }
function currentPerson() { return roleViews[activeRole].personId ? getPerson(roleViews[activeRole].personId) : null; }
function visibleMissions() {
  if (activeRole === "Gestor") return state.missions.filter((mission) => mission.managerId === roleViews.Gestor.personId);
  if (activeRole === "Habitante") return state.missions.filter((mission) => mission.participantIds.includes(roleViews.Habitante.personId));
  return state.missions;
}
function visibleDiscoveries() {
  const missions = visibleMissions().map((mission) => mission.id);
  if (activeRole === "Habitante") return state.discoveries.filter((item) => item.personId === roleViews.Habitante.personId);
  return state.discoveries.filter((item) => missions.includes(item.missionId));
}
function initials(name = "") { return name.split(/\s+/).slice(0, 2).map((part) => part[0] || "").join("").toUpperCase(); }
function matches(...values) { return !query || values.some((value) => String(value || "").toLowerCase().includes(query.toLowerCase())); }
function dateLabel(date) {
  if (!date) return "—";
  return new Intl.DateTimeFormat("pt-PT", { day: "numeric", month: "short", year: "numeric" }).format(new Date(`${date}T12:00:00`));
}
function statusClass(status) { return status.toLowerCase().replaceAll(" ", "-"); }
function progress(stateName) { return stateName === "Concluída" ? 100 : stateName === "Em curso" ? 64 : 0; }
function canManage() { return activeRole === "Gestor"; }
function isAdmin() { return activeRole === "Administrador"; }

function renderLogin() {
  return `
    <main class="login-page">
      <section class="login-brand-panel">
        <a class="brand login-brand" href="#" aria-label="Colónias">
          <img src="./logo.svg" alt="">
          <span><span class="brand-name">Colónias</span><span class="brand-caption">Explorar. Descobrir. Habitar.</span></span>
        </a>
        <div class="login-brand-copy">
          <p class="eyebrow">O futuro começa em comunidade</p>
          <h1>Um lugar para quem olha mais longe.</h1>
          <p>Coordene equipas, acompanhe missões e construa o próximo capítulo da exploração humana.</p>
        </div>
        <div class="login-planet-art" aria-hidden="true"><div class="login-orbit"></div><div class="login-planet"></div><i class="login-star star-a"></i><i class="login-star star-b"></i><i class="login-star star-c"></i></div>
        <p class="login-footer">© 2026 Colónias · Plataforma de gestão de comunidades espaciais</p>
      </section>
      <section class="login-form-panel">
        <div class="login-card">
          <p class="eyebrow">Área reservada</p>
          <h2>Iniciar sessão</h2>
          <p class="login-intro">Introduza as suas credenciais institucionais para continuar.</p>
          <form id="login-form">
            <div class="field"><label for="login-email">Email institucional</label><input id="login-email" name="email" type="email" autocomplete="username" placeholder="nome@colonias.pt" required></div>
            <div class="field"><label for="login-password">Palavra-passe</label><input id="login-password" name="password" type="password" autocomplete="current-password" placeholder="Introduza a sua palavra-passe" required></div>
            <p class="login-error" id="login-error" role="alert">${escapeHtml(loginMessage)}</p>
            <button class="button login-submit" type="submit">Entrar ${icon("arrow")}</button>
          </form>
          <div class="login-demo-note"><strong>Conta inicial do projeto</strong><span>admin@exemplo.pt · senhaAdmin</span><small>Modo de demonstração: a validação é local. Para produção, a autenticação deve ser feita pelo backend.</small></div>
        </div>
      </section>
    </main>`;
}

function render() {
  const app = document.querySelector("#app");
  if (!isAuthenticated) {
    app.innerHTML = renderLogin();
    return;
  }
  if (!roleViews[activeRole].nav.includes(activeView)) activeView = "overview";
  app.innerHTML = `
    <aside class="sidebar" id="sidebar">
      <a class="brand" href="#" data-action="navigate" data-view="overview">
        <img src="./logo.svg" alt="">
        <span><span class="brand-name">Colónias</span><span class="brand-caption">Explorar. Descobrir. Habitar.</span></span>
      </a>
      <p class="nav-section-label">Espaço de trabalho</p>
      <nav class="nav-list" aria-label="Navegação principal">
        ${navItems.filter(([key]) => roleViews[activeRole].nav.includes(key)).map(([key, label, iconName]) => `
          <button class="nav-link ${activeView === key ? "active" : ""}" data-action="navigate" data-view="${key}" ${activeView === key ? 'aria-current="page"' : ""}>
            ${icon(iconName)}<span>${label}</span>
          </button>`).join("")}
      </nav>
      <div class="sidebar-spacer"></div>
      <div class="sidebar-note">
        <strong>Uma nova fronteira</strong>
        <p>Comunidades preparadas para construir o futuro, um passo de cada vez.</p>
      </div>
      <div class="sidebar-foot">© 2026 Colónias · Espaço de demonstração</div>
    </aside>
    <div class="main-area">
      <header class="topbar">
        <button class="mobile-menu" data-action="toggle-menu" aria-label="Abrir menu">${icon("menu")}</button>
        <div class="breadcrumb">Colónias <span aria-hidden="true">/</span> <strong>${titles[activeView][0]}</strong></div>
        <div class="topbar-actions">
          <label class="search-box">${icon("search")}<input id="global-search" type="search" value="${escapeHtml(query)}" placeholder="Pesquisar..." aria-label="Pesquisar nesta página"></label>
          <div class="user-chip"><span class="avatar">AD</span><span><span class="user-name">Administrador</span><span class="user-role">Sessão iniciada</span></span></div>
          <button class="button secondary logout-button" data-action="logout">${icon("logout")}<span>Terminar sessão</span></button>
        </div>
      </header>
      <main class="content" id="main-content">${renderView()}</main>
    </div>
    <div id="modal-root"></div>`;
}

function renderView() {
  if (activeView === "overview") return renderOverview();
  if (activeView === "missions") return renderMissions();
  if (activeView === "colonies") return renderColonies();
  if (activeView === "people") return renderPeople();
  if (activeView === "discoveries") return renderDiscoveries();
  return renderProfile();
}

function pageHeading(view, button = "") {
  return `<div class="page-heading"><div><p class="eyebrow">${activeRole === "Administrador" ? "Centro de operações" : roleViews[activeRole].label}</p><h1>${titles[view][0]}</h1><p class="page-subtitle">${titles[view][1]}</p></div>${button}</div>`;
}

function button(label, action, iconName = "plus", extra = "") {
  return `<button class="button ${extra}" data-action="${action}">${icon(iconName)}<span>${label}</span></button>`;
}

function statCard(label, value, note, iconName, color = "") {
  return `<article class="stat-card"><span class="stat-icon ${color}">${icon(iconName)}</span><div><div class="stat-label">${label}</div><div class="stat-value">${value}</div><div class="stat-note">${note}</div></div></article>`;
}

function renderOverview() {
  const missions = visibleMissions();
  const discoveries = visibleDiscoveries();
  if (activeRole === "Habitante") return renderResidentOverview();
  const activeCount = missions.filter((mission) => mission.state === "Em curso").length;
  const completeCount = missions.filter((mission) => mission.state === "Concluída").length;
  const peopleCount = state.people.filter((person) => person.role === "Habitante").length;
  const title = isAdmin() ? "Um novo capítulo começa aqui." : `Bom dia, ${escapeHtml(currentPerson()?.name.split(" ")[0] || "gestor")}.`;
  const intro = isAdmin()
    ? "Uma visão clara de cada comunidade, de cada equipa e de tudo o que ainda está por descobrir."
    : "Acompanhe as suas expedições e mantenha as equipas prontas para o próximo passo.";
  const stats = isAdmin()
    ? [statCard("Colónias ativas", state.colonies.length, "Comunidades registadas", "colony"), statCard("Habitantes", peopleCount, "Em todas as colónias", "people", "teal"), statCard("Missões em curso", activeCount, "Expedições ativas", "mission", "amber"), statCard("Descobertas", state.discoveries.length, "Registadas até agora", "discovery", "teal")]
    : [statCard("Missões supervisionadas", missions.length, "No seu espaço de trabalho", "mission"), statCard("Em curso", activeCount, "Expedições ativas", "spark", "teal"), statCard("Concluídas", completeCount, "Missões finalizadas", "discovery", "amber"), statCard("Descobertas", discoveries.length, "Nas suas missões", "discovery", "teal")];
  return `
    <section class="hero">
      <div class="hero-copy"><p class="eyebrow">A próxima fronteira é nossa</p><h1>${title}</h1><p>${intro}</p>
        <button class="button" data-action="navigate" data-view="missions">Explorar missões ${icon("arrow")}</button>
      </div>
      <div class="hero-art" aria-hidden="true"><div class="orbit"></div><div class="planet"></div><i class="star one"></i><i class="star two"></i><i class="star three"></i></div>
    </section>
    <section class="stats-grid" aria-label="Indicadores">${stats.join("")}</section>
    <div class="dashboard-grid">
      <section class="panel">
        <div class="panel-header"><div><h2 class="panel-title">${isAdmin() ? "Atividade das missões" : "As suas missões"}</h2><p class="panel-caption">Estado atual das expedições</p></div><button class="text-button" data-action="navigate" data-view="missions">Ver todas ${icon("arrow")}</button></div>
        ${missionTable(missions.filter((mission) => matches(mission.title, colonyName(mission.colonyId), mission.state)).slice(0, 4), true)}
      </section>
      <section class="panel">
        <div class="panel-header"><div><h2 class="panel-title">Descobertas recentes</h2><p class="panel-caption">Registos das equipas de exploração</p></div></div>
        ${discoveryList(discoveries.slice().sort((a, b) => b.date.localeCompare(a.date)).slice(0, 3))}
      </section>
    </div>`;
}

function renderResidentOverview() {
  const person = currentPerson();
  const missions = visibleMissions();
  const discoveries = visibleDiscoveries();
  const completed = missions.filter((mission) => mission.state === "Concluída").length;
  return `${pageHeading("overview")}
    <section class="hero">
      <div class="hero-copy"><p class="eyebrow">A sua jornada</p><h1>Olá, ${escapeHtml(person?.name.split(" ")[0] || "explorador")}.</h1><p>Cada missão aproxima-nos de compreender melhor o lugar a que chamamos casa. Aqui está o seu percurso até agora.</p><button class="button" data-action="navigate" data-view="profile">Ver a minha área ${icon("arrow")}</button></div>
      <div class="hero-art" aria-hidden="true"><div class="orbit"></div><div class="planet"></div><i class="star one"></i><i class="star two"></i><i class="star three"></i></div>
    </section>
    <section class="stats-grid">${statCard("Missões", missions.length, "Nas suas equipas", "mission")}${statCard("Em curso", missions.filter((m) => m.state === "Em curso").length, "Atividade atual", "spark", "teal")}${statCard("Concluídas", completed, "Missões finalizadas", "discovery", "amber")}${statCard("Descobertas", discoveries.length, "Por si registadas", "discovery", "teal")}</section>
    <section class="panel"><div class="panel-header"><div><h2 class="panel-title">As minhas missões</h2><p class="panel-caption">O seu contributo para a exploração</p></div><button class="text-button" data-action="navigate" data-view="missions">Ver missões ${icon("arrow")}</button></div>${missionTable(missions, true)}</section>`;
}

function missionTable(missions, compact = false) {
  if (!missions.length) return '<div class="empty-state">Ainda não há missões para apresentar.</div>';
  return `<div class="table-wrap"><table><thead><tr><th>Missão</th><th>Colónia</th>${compact ? "" : "<th>Gestor</th>"}<th>Estado</th>${compact ? "" : "<th>Progresso</th>"}</tr></thead><tbody>${missions.map((mission) => `
    <tr><td><span class="mission-name">${escapeHtml(mission.title)}</span><span class="mission-id">${escapeHtml(mission.id)}</span></td>
    <td>${escapeHtml(colonyName(mission.colonyId))}</td>${compact ? "" : `<td>${escapeHtml(personName(mission.managerId))}</td>`}
    <td><span class="status ${statusClass(mission.state)}">${escapeHtml(mission.state)}</span></td>
    ${compact ? "" : `<td><div class="progress-track"><div class="progress-value" style="width:${progress(mission.state)}%"></div></div></td>`}
    </tr>`).join("")}</tbody></table></div>`;
}

function renderMissions() {
  const missions = visibleMissions().filter((mission) => {
    const stateMatch = activeFilter === "Todas" || mission.state === activeFilter;
    return stateMatch && matches(mission.title, mission.id, colonyName(mission.colonyId), personName(mission.managerId));
  });
  const addButton = canManage() ? button("Nova missão", "new-mission") : "";
  return `${pageHeading("missions", addButton)}
    <div class="toolbar"><div class="filters" role="group" aria-label="Filtrar missões">${["Todas", "Planeada", "Em curso", "Concluída"].map((filter) => `<button class="filter-chip ${activeFilter === filter ? "active" : ""}" data-action="filter" data-filter="${filter}">${filter}</button>`).join("")}</div><span class="count-label">${missions.length} ${missions.length === 1 ? "missão" : "missões"}</span></div>
    <section class="panel data-panel">${missionManagementTable(missions)}</section>`;
}

function missionManagementTable(missions) {
  if (!missions.length) return '<div class="empty-state">Não encontrámos missões com estes critérios.</div>';
  return `<div class="table-wrap"><table><thead><tr><th>Missão</th><th>Colónia</th><th>Gestor</th><th>Equipa</th><th>Estado</th><th>Progresso</th>${canManage() ? "<th>Ações</th>" : ""}</tr></thead><tbody>${missions.map((mission) => `
    <tr><td><span class="mission-name">${escapeHtml(mission.title)}</span><span class="mission-id">${escapeHtml(mission.id)}</span></td><td>${escapeHtml(colonyName(mission.colonyId))}</td><td>${escapeHtml(personName(mission.managerId))}</td><td>${mission.participantIds.length} ${mission.participantIds.length === 1 ? "pessoa" : "pessoas"}</td><td><span class="status ${statusClass(mission.state)}">${escapeHtml(mission.state)}</span></td><td><div class="progress-track"><div class="progress-value" style="width:${progress(mission.state)}%"></div></div></td>
      ${canManage() ? `<td><button class="table-action" data-action="mission-team" data-id="${mission.id}" ${mission.state !== "Planeada" ? "disabled title='A equipa só pode ser alterada enquanto a missão está planeada'" : ""}>${icon("users")}Equipa</button>${mission.state === "Planeada" ? `<button class="table-action" data-action="start-mission" data-id="${mission.id}">Iniciar</button>` : mission.state === "Em curso" ? `<button class="table-action" data-action="advance-mission" data-id="${mission.id}">Concluir</button>` : ""}${mission.state === "Em curso" ? `<button class="table-action" data-action="new-discovery" data-id="${mission.id}">Descoberta</button>` : ""}</td>` : ""}
    </tr>`).join("")}</tbody></table></div>`;
}

function renderColonies() {
  const colonies = state.colonies.filter((colony) => matches(colony.name, colony.planet, colony.id));
  const addButton = isAdmin() ? button("Nova colónia", "new-colony") : "";
  return `${pageHeading("colonies", addButton)}
    <div class="toolbar"><span class="count-label">${colonies.length} comunidades registadas</span><span class="count-label">Presença em ${new Set(colonies.map((colony) => colony.planet)).size} ${new Set(colonies.map((colony) => colony.planet)).size === 1 ? "mundo" : "mundos"}</span></div>
    <section class="colony-grid">${colonies.length ? colonies.map((colony) => {
      const residents = state.people.filter((person) => person.role === "Habitante" && person.colonyId === colony.id);
      const missions = state.missions.filter((mission) => mission.colonyId === colony.id);
      return `<article class="colony-card"><div class="colony-card-head"><span class="colony-symbol">${icon("colony")}</span><span class="mission-id">${escapeHtml(colony.id)}</span></div><h3>${escapeHtml(colony.name)}</h3><div class="colony-planet">${escapeHtml(colony.planet)}</div><div class="colony-metrics"><div><span>Habitantes</span><strong>${residents.length}</strong></div><div><span>Missões</span><strong>${missions.length}</strong></div><div><span>Em curso</span><strong>${missions.filter((mission) => mission.state === "Em curso").length}</strong></div></div>
        ${isAdmin() ? `<div class="card-actions"><button class="button subtle" data-action="edit-colony" data-id="${colony.id}">${icon("edit")}Editar nome</button><button class="button subtle danger" data-action="delete-colony" data-id="${colony.id}">Remover</button></div>` : ""}</article>`;
    }).join("") : '<div class="panel empty-state">Ainda não existem colónias.</div>'}</section>`;
}

function renderPeople() {
  const people = state.people.filter((person) => (activeFilter === "Todas" || person.role === activeFilter) && matches(person.name, person.email, person.profession, colonyName(person.colonyId)));
  const addButton = isAdmin() ? button("Adicionar pessoa", "new-person") : "";
  return `${pageHeading("people", addButton)}
    <div class="toolbar"><div class="filters" role="group" aria-label="Filtrar pessoas">${["Todas", "Habitante", "Gestor"].map((filter) => `<button class="filter-chip ${activeFilter === filter ? "active" : ""}" data-action="filter" data-filter="${filter}">${filter === "Todas" ? "Todas" : `${filter}${filter === "Habitante" ? "s" : "es"}`}</button>`).join("")}</div><span class="count-label">${people.length} pessoas</span></div>
    <section class="panel data-panel">${people.length ? `<div class="table-wrap"><table><thead><tr><th>Pessoa</th><th>Função</th><th>Colónia</th><th>Área / especialidade</th></tr></thead><tbody>${people.map((person) => `<tr><td><div class="person-cell"><span class="avatar">${escapeHtml(initials(person.name))}</span><span><strong>${escapeHtml(person.name)}</strong><small>${escapeHtml(person.email)}</small></span></div></td><td>${escapeHtml(person.profession)}</td><td>${escapeHtml(colonyName(person.colonyId))}</td><td>${escapeHtml(person.expertise || "—")}</td></tr>`).join("")}</tbody></table></div>` : '<div class="empty-state">Não encontrámos pessoas com estes critérios.</div>'}</section>`;
}

function renderDiscoveries() {
  const discoveries = visibleDiscoveries().filter((item) => matches(item.title, item.type, item.description, getMission(item.missionId)?.title, personName(item.personId)));
  return `${pageHeading("discoveries")}
    <div class="toolbar"><span class="count-label">${discoveries.length} registos de descoberta</span><span class="count-label">Conhecimento partilhado pelas equipas</span></div>
    <section class="panel">${discoveries.length ? discoveries.slice().sort((a, b) => b.date.localeCompare(a.date)).map((item) => {
      const mission = getMission(item.missionId);
      return `<article class="discovery-card"><span class="discovery-mark">${icon("spark")}</span><div><strong>${escapeHtml(item.title)} <span class="status concluida">${escapeHtml(item.type)}</span></strong><p>${escapeHtml(item.description)}</p><div class="discovery-meta">${escapeHtml(mission?.title || "Missão arquivada")} · ${escapeHtml(personName(item.personId))} · ${dateLabel(item.date)}</div></div></article>`;
    }).join("") : '<div class="empty-state">Ainda não existem descobertas registadas.</div>'}</section>`;
}

function renderProfile() {
  const person = currentPerson();
  if (!person) return `${pageHeading("profile")}<section class="panel empty-state">Selecione o perfil de habitante no modo de demonstração.</section>`;
  const missions = visibleMissions();
  const discoveries = visibleDiscoveries();
  const completed = missions.filter((mission) => mission.state === "Concluída").length;
  return `${pageHeading("profile")}
    <div class="profile-grid">
      <section class="panel profile-card"><div class="profile-head"><span class="avatar">${escapeHtml(initials(person.name))}</span><div><h2>${escapeHtml(person.name)}</h2><p>${escapeHtml(person.profession)} · ${escapeHtml(person.id)}</p></div></div>
        <div class="profile-details"><div><div class="detail-label">Email institucional</div><div class="detail-value">${escapeHtml(person.email)}</div></div><div><div class="detail-label">Colónia</div><div class="detail-value">${escapeHtml(colonyName(person.colonyId))}</div></div><div><div class="detail-label">Área / especialidade</div><div class="detail-value">${escapeHtml(person.expertise || "Exploração")}</div></div><div><div class="detail-label">Perfil</div><div class="detail-value">${escapeHtml(person.profession)}</div></div></div>
      </section>
      <section class="panel profile-card"><h2 class="panel-title">O seu percurso</h2><p class="panel-caption">Contributos para a exploração espacial</p><div class="profile-stat-row"><div class="profile-stat"><strong>${missions.length}</strong><span>Missões</span></div><div class="profile-stat"><strong>${completed}</strong><span>Concluídas</span></div><div class="profile-stat"><strong>${discoveries.length}</strong><span>Descobertas</span></div></div>
        <div style="margin-top:22px">${missionTable(missions, true)}</div>
      </section>
    </div>`;
}

function discoveryList(discoveries) {
  if (!discoveries.length) return '<div class="empty-state">Ainda não há descobertas registadas.</div>';
  return discoveries.map((item) => `<article class="discovery-card"><span class="discovery-mark">${icon("spark")}</span><div><strong>${escapeHtml(item.title)}</strong><p>${escapeHtml(item.description)}</p><div class="discovery-meta">${escapeHtml(item.type)} · ${dateLabel(item.date)}</div></div></article>`).join("");
}

function renderModal(title, subtitle, formContents, submitLabel = "Guardar alterações") {
  document.querySelector("#modal-root").innerHTML = `<div class="modal-backdrop" data-action="dismiss-modal"><section class="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title"><header class="modal-header"><div><h2 id="modal-title">${title}</h2><p>${subtitle}</p></div><button class="icon-button" data-action="close-modal" aria-label="Fechar">${icon("close")}</button></header><form class="modal-form" id="modal-form">${formContents}<div class="modal-actions"><button type="button" class="button secondary" data-action="close-modal">Cancelar</button><button class="button" type="submit">${submitLabel}</button></div></form></section></div>`;
  document.querySelector(".modal-backdrop").addEventListener("click", (event) => {
    if (event.target.classList.contains("modal-backdrop")) closeModal();
  });
  document.querySelector("#modal-form").addEventListener("submit", submitModal);
  document.querySelector(".modal input, .modal select, .modal textarea")?.focus();
}

function field(label, name, value = "", type = "text", required = false, hint = "") {
  return `<div class="field"><label for="field-${name}">${label}${required ? " *" : ""}</label><input id="field-${name}" name="${name}" type="${type}" value="${escapeHtml(value)}" ${required ? "required" : ""}>${hint ? `<span class="field-hint">${hint}</span>` : ""}</div>`;
}

function selectField(label, name, options, selected = "", required = true, multiple = false) {
  return `<div class="field ${multiple ? "full" : ""}"><label for="field-${name}">${label}${required ? " *" : ""}</label><select id="field-${name}" name="${name}" ${required ? "required" : ""} ${multiple ? "multiple size='4'" : ""}>${multiple ? "" : '<option value="">Selecione...</option>'}${options.map(([value, text]) => `<option value="${escapeHtml(value)}" ${multiple ? (selected.includes(value) ? "selected" : "") : (selected === value ? "selected" : "")}>${escapeHtml(text)}</option>`).join("")}</select>${multiple ? '<span class="field-hint">Use Ctrl (Windows) ou Command (Mac) para selecionar várias pessoas.</span>' : ""}</div>`;
}

function openColonyForm(colony = null) {
  const editing = Boolean(colony);
  renderModal(editing ? "Editar colónia" : "Nova colónia", editing ? "Atualize o nome desta comunidade." : "Registe uma nova comunidade de exploração.", `
    ${field("Nome da colónia", "name", colony?.name || "", "text", true)}
    ${editing ? "" : field("Planeta", "planet", "", "text", true)}`, editing ? "Guardar" : "Criar colónia");
  document.querySelector("#modal-form").dataset.formType = editing ? "edit-colony" : "new-colony";
  if (editing) document.querySelector("#modal-form").dataset.id = colony.id;
}

function openPersonForm() {
  const colonyOptions = state.colonies.map((colony) => [colony.id, `${colony.name} · ${colony.planet}`]);
  renderModal("Adicionar pessoa", "Crie um perfil de habitante ou gestor.", `
    <div class="form-grid">
      <div class="field full"><label for="field-name">Nome completo *</label><input id="field-name" name="name" required></div>
      <div class="field full"><label for="field-email">Email institucional *</label><input id="field-email" name="email" type="email" required></div>
      ${selectField("Tipo de perfil", "role", [["Habitante", "Habitante"], ["Gestor", "Gestor"]], "Habitante")}
      <div class="field" id="profession-field"><label for="field-profession">Profissão *</label><select id="field-profession" name="profession"><option>Cientista</option><option>Engenheiro</option><option>Explorador</option></select></div>
      <div class="field full" id="expertise-field"><label for="field-expertise">Área / especialidade</label><input id="field-expertise" name="expertise" placeholder="Ex.: Geologia planetária"></div>
      <div class="field full" id="colony-field"><label for="field-colonyId">Colónia *</label><select id="field-colonyId" name="colonyId"><option value="">Selecione...</option>${colonyOptions.map(([value, text]) => `<option value="${escapeHtml(value)}">${escapeHtml(text)}</option>`).join("")}</select></div>
    </div>`, "Adicionar pessoa");
  document.querySelector("#modal-form").dataset.formType = "new-person";
  document.querySelector("#field-role").addEventListener("change", (event) => {
    const isResident = event.target.value === "Habitante";
    document.querySelector("#profession-field").hidden = !isResident;
    document.querySelector("#expertise-field").hidden = !isResident;
    document.querySelector("#colony-field").hidden = !isResident;
    document.querySelector("#field-colonyId").required = isResident;
  });
  if (!state.colonies.length) toast("Crie uma colónia antes de adicionar habitantes.", true);
}

function openMissionForm() {
  const colonyOptions = state.colonies.map((colony) => [colony.id, `${colony.name} · ${colony.planet}`]);
  renderModal("Nova missão", "Defina o objetivo e reúna a equipa de exploração.", `
    <div class="form-grid">
      <div class="field full"><label for="field-title">Designação *</label><input id="field-title" name="title" required></div>
      <div class="field full"><label for="field-objective">Objetivo *</label><textarea id="field-objective" name="objective" required></textarea></div>
      ${selectField("Colónia", "colonyId", colonyOptions)}
      ${selectField("Equipa participante", "participantIds", [], [], true, true)}
    </div>`, "Criar missão");
  const form = document.querySelector("#modal-form");
  form.dataset.formType = "new-mission";
  document.querySelector("#field-colonyId").addEventListener("change", (event) => {
    const teamSelect = document.querySelector("#field-participantIds");
    const selectedIds = [...teamSelect.selectedOptions].map((option) => option.value);
    const residents = state.people.filter((person) => person.role === "Habitante" && person.colonyId === event.target.value);
    teamSelect.innerHTML = residents.map((person) => `<option value="${escapeHtml(person.id)}" ${selectedIds.includes(person.id) ? "selected" : ""}>${escapeHtml(person.name)} · ${escapeHtml(person.profession)}</option>`).join("");
    if (!residents.length) teamSelect.setCustomValidity("Esta colónia ainda não tem habitantes.");
    else teamSelect.setCustomValidity("");
  });
}

function openTeamForm(mission) {
  const residents = state.people.filter((person) => person.role === "Habitante" && person.colonyId === mission.colonyId);
  const options = residents.map((person) => [person.id, `${person.name} · ${person.profession}`]);
  renderModal("Equipa da missão", `${mission.title} · ${colonyName(mission.colonyId)}`, selectField("Participantes", "participantIds", options, mission.participantIds, true, true), "Guardar equipa");
  document.querySelector("#modal-form").dataset.formType = "mission-team";
  document.querySelector("#modal-form").dataset.id = mission.id;
}

function openDiscoveryForm(mission) {
  const participants = mission.participantIds.map((id) => getPerson(id)).filter(Boolean).map((person) => [person.id, person.name]);
  renderModal("Registar descoberta", `${mission.title} · Apenas disponível numa missão em curso.`, `
    <div class="form-grid">
      <div class="field full"><label for="field-title">Nome da descoberta *</label><input id="field-title" name="title" required></div>
      ${selectField("Tipo", "type", [["Geologia", "Geologia"], ["Atmosfera", "Atmosfera"], ["Biologia", "Biologia"], ["Tecnologia", "Tecnologia"], ["Outro", "Outro"]])}
      ${selectField("Habitante responsável", "personId", participants)}
      <div class="field"><label for="field-date">Data *</label><input id="field-date" name="date" type="date" value="${new Date().toISOString().slice(0, 10)}" max="${new Date().toISOString().slice(0, 10)}" required></div>
      <div class="field full"><label for="field-description">Descrição *</label><textarea id="field-description" name="description" required></textarea></div>
    </div>`, "Registar descoberta");
  document.querySelector("#modal-form").dataset.formType = "new-discovery";
  document.querySelector("#modal-form").dataset.id = mission.id;
}

function selectedValues(form, name) {
  return [...form.querySelector(`[name="${name}"]`).selectedOptions].map((option) => option.value);
}

function submitModal(event) {
  event.preventDefault();
  const form = event.currentTarget;
  const data = new FormData(form);
  const type = form.dataset.formType;
  try {
    if (type === "new-colony") {
      state.colonies.push({ id: nextId(state.colonies, "C"), name: data.get("name").trim(), planet: data.get("planet").trim(), created: new Date().toISOString().slice(0, 10) });
      notify("Colónia criada com sucesso.");
    } else if (type === "edit-colony") {
      const colony = getColony(form.dataset.id);
      if (!colony) throw new Error("Esta colónia já não existe.");
      colony.name = data.get("name").trim();
      notify("Nome da colónia atualizado.");
    } else if (type === "new-person") {
      const role = data.get("role");
      const email = data.get("email").trim();
      if (state.people.some((person) => person.email.toLowerCase() === email.toLowerCase())) throw new Error("Este email já está registado.");
      state.people.push({
        id: nextId(state.people, "U"), name: data.get("name").trim(), email,
        role, profession: role === "Gestor" ? "Gestor de colónia" : data.get("profession"),
        colonyId: role === "Habitante" ? data.get("colonyId") : "",
        expertise: role === "Habitante" ? data.get("expertise").trim() : "",
      });
      notify("Pessoa adicionada com sucesso.");
    } else if (type === "new-mission") {
      const selectedColony = getColony(data.get("colonyId"));
      if (!selectedColony) throw new Error("Selecione uma colónia válida.");
      const participantIds = selectedValues(form, "participantIds");
      if (!participantIds.length) throw new Error("Selecione pelo menos uma pessoa para a equipa.");
      if (participantIds.some((id) => getPerson(id)?.colonyId !== selectedColony.id)) throw new Error("Todos os participantes têm de pertencer à colónia selecionada.");
      const manager = getPerson(roleViews.Gestor.personId);
      state.missions.push({
        id: nextId(state.missions, "M"), title: data.get("title").trim(), objective: data.get("objective").trim(),
        colonyId: selectedColony.id, managerId: manager?.id || "", state: "Planeada", participantIds,
        created: new Date().toISOString().slice(0, 10),
      });
      notify("Missão criada e equipa associada.");
    } else if (type === "mission-team") {
      const mission = getMission(form.dataset.id);
      if (!mission || mission.state !== "Planeada") throw new Error("A equipa só pode ser alterada numa missão planeada.");
      const participantIds = selectedValues(form, "participantIds");
      if (!participantIds.length) throw new Error("A missão precisa de pelo menos um participante.");
      if (participantIds.some((id) => getPerson(id)?.colonyId !== mission.colonyId)) throw new Error("Os participantes têm de pertencer à mesma colónia da missão.");
      mission.participantIds = participantIds;
      notify("Equipa da missão atualizada.");
    } else if (type === "new-discovery") {
      const mission = getMission(form.dataset.id);
      const date = data.get("date");
      if (!mission || mission.state !== "Em curso") throw new Error("Só é possível registar descobertas em missões em curso.");
      if (date > new Date().toISOString().slice(0, 10)) throw new Error("A data da descoberta não pode ser futura.");
      const personId = data.get("personId");
      if (!mission.participantIds.includes(personId)) throw new Error("O responsável tem de participar nesta missão.");
      state.discoveries.push({
        id: nextId(state.discoveries, "D"), title: data.get("title").trim(), type: data.get("type"),
        missionId: mission.id, personId, date, description: data.get("description").trim(),
      });
      notify("Descoberta registada.");
    }
    saveState();
    closeModal();
    render();
  } catch (error) {
    toast(error.message || "Não foi possível concluir esta ação.", true);
  }
}

function nextId(items, prefix) {
  const greatest = items.reduce((max, item) => {
    const number = Number((item.id.match(/\d+/) || [0])[0]);
    return Math.max(max, number);
  }, 0);
  return `${prefix}-${String(greatest + 1).padStart(3, "0")}`;
}

function closeModal() { document.querySelector("#modal-root").innerHTML = ""; }

function notify(message) {
  toast(message);
}

function toast(message, error = false) {
  const region = document.querySelector("#toast-region");
  if (!region) return;
  const item = document.createElement("div");
  item.className = `toast${error ? " error" : ""}`;
  item.textContent = message;
  region.append(item);
  window.setTimeout(() => item.remove(), 3500);
}

function deleteColony(id) {
  const colony = getColony(id);
  if (!colony) return;
  const hasResidents = state.people.some((person) => person.role === "Habitante" && person.colonyId === id);
  const hasMissions = state.missions.some((mission) => mission.colonyId === id);
  if (hasResidents || hasMissions) {
    toast("Não é possível remover uma colónia com habitantes ou missões associadas.", true);
    return;
  }
  if (!window.confirm(`Remover a colónia ${colony.name}?`)) return;
  state.colonies = state.colonies.filter((item) => item.id !== id);
  saveState();
  render();
  notify("Colónia removida.");
}

document.querySelector("#app").addEventListener("click", (event) => {
  const target = event.target.closest("[data-action]");
  if (!target) return;
  const { action, view, id, filter } = target.dataset;
  if (action === "logout") {
    isAuthenticated = false;
    activeView = "overview";
    activeFilter = "Todas";
    query = "";
    render();
    return;
  }
  if (!isAuthenticated) return;
  if (action === "navigate") { activeView = view; activeFilter = "Todas"; query = ""; render(); document.querySelector("#sidebar").classList.remove("open"); }
  if (action === "toggle-menu") document.querySelector("#sidebar").classList.toggle("open");
  if (action === "filter") { activeFilter = filter; render(); }
  if (action === "new-colony") openColonyForm();
  if (action === "edit-colony") openColonyForm(getColony(id));
  if (action === "delete-colony") deleteColony(id);
  if (action === "new-person") openPersonForm();
  if (action === "new-mission") openMissionForm();
  if (action === "mission-team") openTeamForm(getMission(id));
  if (action === "new-discovery") openDiscoveryForm(getMission(id));
  if (action === "start-mission" || action === "advance-mission") {
    const mission = getMission(id);
    if (!mission) return;
    if (action === "start-mission" && mission.state === "Planeada" && mission.participantIds.length) {
      mission.state = "Em curso";
      saveState(); render(); notify("Missão iniciada.");
    } else if (action === "advance-mission" && mission.state === "Em curso") {
      mission.state = "Concluída";
      saveState(); render(); notify("Missão concluída.");
    } else {
      toast("Não foi possível atualizar o estado desta missão.", true);
    }
  }
  if (action === "close-modal") closeModal();
});

document.querySelector("#app").addEventListener("submit", (event) => {
  if (event.target.id !== "login-form") return;
  event.preventDefault();
  const email = event.target.elements.email.value.trim().toLowerCase();
  const password = event.target.elements.password.value;
  if (email !== "admin@exemplo.pt" || password !== "senhaAdmin") {
    loginMessage = "Email ou palavra-passe incorretos.";
    document.querySelector("#login-error").textContent = loginMessage;
    return;
  }
  loginMessage = "";
  isAuthenticated = true;
  activeRole = "Administrador";
  render();
});

document.querySelector("#app").addEventListener("input", (event) => {
  if (!isAuthenticated || event.target.id !== "global-search") return;
  const cursor = event.target.selectionStart;
  query = event.target.value;
  const inputValue = query;
  render();
  const search = document.querySelector("#global-search");
  search.focus();
  search.setSelectionRange(cursor, cursor);
  if (search.value !== inputValue) search.value = inputValue;
});

render();
