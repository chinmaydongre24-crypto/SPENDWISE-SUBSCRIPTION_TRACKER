"use strict";

const icons = {
    grid: '<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/>',
    layers: '<path d="m12 3 9 5-9 5-9-5 9-5Z"/><path d="m3 12 9 5 9-5M3 16l9 5 9-5"/>',
    calendar: '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M16 3v4M8 3v4M3 11h18"/>',
    chart: '<path d="M3 3v18h18"/><path d="m19 9-5 5-4-4-5 5"/>',
    bell: '<path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9"/><path d="M10 21h4"/>',
    sparkles: '<path d="m12 3 1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8L12 3Z"/><path d="m19 14 .9 2.1L22 17l-2.1.9L19 20l-.9-2.1L16 17l2.1-.9L19 14ZM5 3l.7 1.3L7 5l-1.3.7L5 7l-.7-1.3L3 5l1.3-.7L5 3Z"/>',
    settings: '<circle cx="12" cy="12" r="3"/><path d="m19.4 15 .1.1 1.1.9-1 1.8-1.4-.5a8 8 0 0 1-1.7 1l-.2 1.5h-2.1l-.3-1.4a8 8 0 0 1-1.9 0l-.3 1.4H9.6l-.2-1.5a8 8 0 0 1-1.7-1l-1.4.5-1-1.8 1.1-.9a7 7 0 0 1 0-2l-1.1-.9 1-1.8 1.4.5a8 8 0 0 1 1.7-1l.2-1.5h2.1l.3 1.4a8 8 0 0 1 1.9 0l.3-1.4h2.1l.2 1.5a8 8 0 0 1 1.7 1l1.4-.5 1 1.8-1.1.9a7 7 0 0 1 0 2Z"/>',
    user: '<circle cx="12" cy="8" r="4"/><path d="M5 21a7 7 0 0 1 14 0"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/>',
    arrow: '<path d="M5 12h14m-7-7 7 7-7 7"/>',
    up: '<path d="m7 14 5-5 5 5"/>',
    down: '<path d="m7 10 5 5 5-5"/>',
    chevron: '<path d="m9 18 6-6-6-6"/>',
    dots: '<circle cx="12" cy="5" r="1"/><circle cx="12" cy="12" r="1"/><circle cx="12" cy="19" r="1"/>',
    close: '<path d="m18 6-12 12M6 6l12 12"/>',
    check: '<path d="m5 12 4 4L19 6"/>',
    clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
    wallet: '<rect x="3" y="5" width="18" height="15" rx="2"/><path d="M3 9h18M16 15h.01"/>',
    receipt: '<path d="M4 3v18l4-2 4 2 4-2 4 2V3l-4 2-4-2-4 2-4-2Z"/><path d="M9 10h6M9 14h6"/>',
    target: '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="5"/><circle cx="12" cy="12" r="1"/>',
    menu: '<path d="M4 6h16M4 12h16M4 18h16"/>',
    external: '<path d="M14 3h7v7M10 14 21 3"/><path d="M19 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h6"/>',
    mail: '<rect x="3" y="5" width="18" height="14" rx="2"/><path d="m3 7 9 6 9-6"/>',
    lock: '<rect x="4" y="10" width="16" height="11" rx="2"/><path d="M8 10V7a4 4 0 1 1 8 0v3"/>',
    globe: '<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3a15 15 0 0 1 0 18M12 3a15 15 0 0 0 0 18"/>'
};

const icon = (name, className = "") =>
    `<svg class="${className}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${icons[name] || icons.grid}</svg>`;

const offsetDate = (days) => {
    const date = new Date();
    date.setHours(12, 0, 0, 0);
    date.setDate(date.getDate() + days);
    return date.toISOString().slice(0, 10);
};
const today = new Date();
const money = (amount, currency = state.authUser?.defaultCurrency || "USD") => {
    try {
        return new Intl.NumberFormat("en-US", { style: "currency", currency }).format(amount);
    } catch (error) {
        return `${currency} ${Number(amount).toFixed(2)}`;
    }
};
const formatDate = (iso, options = { month: "short", day: "numeric" }) =>
    new Intl.DateTimeFormat("en-US", options).format(new Date(`${iso}T12:00:00`));
const monthlyCost = (item) => item.cycle === "Yearly" ? item.amount / 12
    : item.cycle === "Quarterly" ? item.amount / 3
        : item.cycle === "Weekly" ? item.amount * 52 / 12 : item.amount;

const demoSubscriptions = [
    { id: 1, name: "Netflix", category: "Entertainment", amount: 15.49, cycle: "Monthly", renewal: offsetDate(2), status: "Active", color: "#e34c58", initials: "N", note: "Standard plan" },
    { id: 2, name: "Spotify", category: "Entertainment", amount: 10.99, cycle: "Monthly", renewal: offsetDate(5), status: "Active", color: "#43be82", initials: "S", note: "Premium individual" },
    { id: 3, name: "Adobe Creative Cloud", category: "Productivity", amount: 59.99, cycle: "Monthly", renewal: offsetDate(8), status: "Active", color: "#fa6464", initials: "A", note: "All apps" },
    { id: 4, name: "iCloud+", category: "Utilities", amount: 2.99, cycle: "Monthly", renewal: offsetDate(11), status: "Active", color: "#78aaff", initials: "i", note: "200 GB storage" },
    { id: 5, name: "Figma", category: "Productivity", amount: 144, cycle: "Yearly", renewal: offsetDate(16), status: "Active", color: "#a77aff", initials: "F", note: "Professional plan" },
    { id: 6, name: "YouTube Premium", category: "Entertainment", amount: 13.99, cycle: "Monthly", renewal: offsetDate(19), status: "Active", color: "#f15e62", initials: "▶", note: "Individual plan" },
    { id: 7, name: "Notion", category: "Productivity", amount: 96, cycle: "Yearly", renewal: offsetDate(25), status: "Active", color: "#d4d7e0", initials: "N", note: "Plus plan" },
    { id: 8, name: "Headspace", category: "Health", amount: 69.99, cycle: "Yearly", renewal: offsetDate(30), status: "Paused", color: "#f3a965", initials: "H", note: "Annual membership" },
    { id: 9, name: "Dropbox", category: "Utilities", amount: 11.99, cycle: "Monthly", renewal: offsetDate(38), status: "Active", color: "#5b9cff", initials: "D", note: "Plus plan" }
];
let subscriptions = demoSubscriptions.map((subscription) => ({ ...subscription }));

const navItems = [
    { id: "dashboard", label: "Overview", icon: "grid" },
    { id: "subscriptions", label: "Subscriptions", icon: "layers" },
    { id: "trials", label: "Free trials", icon: "clock" },
    { id: "calendar", label: "Calendar", icon: "calendar" },
    { id: "analytics", label: "Analytics", icon: "chart" },
    { id: "assistant", label: "Money assistant", icon: "sparkles" },
    { id: "notifications", label: "Notifications", icon: "bell", badge: "3" },
    { id: "cancellation", label: "Cancel assistant", icon: "sparkles" }
];
const state = {
    route: "dashboard",
    search: "",
    category: "All categories",
    status: "All statuses",
    calendarOffset: 0,
    settingsTab: "Profile",
    unread: 3,
    authUser: null,
    profileLoading: false,
    profileError: "",
    categories: [],
    subscriptionLoading: false,
    subscriptionError: "",
    subscriptionTotal: 0,
    dashboardData: null,
    dashboardLoading: false,
    dashboardError: "",
    analyticsData: null,
    analyticsLoading: false,
    analyticsError: "",
    assistantData: null,
    assistantLoading: false,
    assistantError: "",
    assistantCurrency: "",
    assistantMessages: [],
    assistantSending: false,
    trials: [],
    trialsLoading: false,
    trialsError: "",
    notifications: [],
    notificationsLoading: false,
    notificationsError: "",
    reportingCurrency: "",
    sortBy: "nextBillingDate",
    sortDirection: "asc"
};
let chartInstances = [];
let toastTimer;
let searchTimer;
let subscriptionRequestId = 0;
const API_BASE_URL = String(window.SPENDWISE_CONFIG?.apiBaseUrl || "http://localhost:8080").replace(/\/+$/, "");

class ApiError extends Error {
    constructor(message, status) {
        super(message);
        this.name = "ApiError";
        this.status = status;
    }
}

async function fetchCsrfToken() {
    const response = await fetch(`${API_BASE_URL}/api/auth/csrf`, {
        method: "GET",
        credentials: "include",
        cache: "no-store",
        headers: { Accept: "application/json" }
    });
    if (!response.ok) throw new ApiError("Could not start a secure session. Check that the SpendWise API is running.", response.status);
    return response.json();
}

async function apiRequest(path, options = {}) {
    const method = (options.method || "GET").toUpperCase();
    const headers = new Headers(options.headers || {});
    headers.set("Accept", "application/json");
    const init = { ...options, method, headers, credentials: "include", cache: "no-store" };
    if (options.body !== undefined) {
        headers.set("Content-Type", "application/json");
        init.body = JSON.stringify(options.body);
    }
    if (!["GET", "HEAD", "OPTIONS", "TRACE"].includes(method)) {
        let csrf;
        try {
            csrf = await fetchCsrfToken();
        } catch (error) {
            throw error instanceof ApiError
                ? error
                : new ApiError("Could not start a secure session. Check that the SpendWise API is running.", 0);
        }
        headers.set(csrf.headerName, csrf.token);
    }

    let response;
    try {
        response = await fetch(`${API_BASE_URL}${path}`, init);
    } catch (error) {
        throw new ApiError("SpendWise couldn't reach the API. Start the backend and try again.", 0);
    }
    if (response.status === 204) return null;
    const contentType = response.headers.get("content-type") || "";
    const payload = contentType.includes("json") ? await response.json() : null;
    if (!response.ok) {
        throw new ApiError(payload?.detail || "The request could not be completed.", response.status);
    }
    return payload;
}

async function initializeSession() {
    try {
        state.authUser = await apiRequest("/api/users/me");
        await loadRouteData();
        if (state.route !== "notifications") await loadNotificationData();
        render();
    } catch (error) {
        if (error.status !== 401 && error.status !== 0) console.error("Could not restore the SpendWise session.", error);
    }
}

async function loadRouteData() {
    if (!state.authUser) return;
    if (state.route === "dashboard") return loadDashboardData();
    if (state.route === "analytics") return loadAnalyticsData();
    if (state.route === "assistant") return loadAssistantData();
    if (state.route === "trials") {
        await Promise.all([loadSubscriptionData(), loadTrialData()]);
        return;
    }
    if (state.route === "notifications") return loadNotificationData();
    if (["subscriptions", "calendar", "cancellation"].includes(state.route)) return loadSubscriptionData();
}

async function loadDashboardData() {
    if (!state.authUser) return;
    state.dashboardLoading = true;
    state.dashboardError = "";
    if (state.route === "dashboard") render();
    try {
        state.dashboardData = await apiRequest("/api/dashboard");
    } catch (error) {
        state.dashboardData = null;
        state.dashboardError = error.message || "Dashboard data could not be loaded.";
    } finally {
        state.dashboardLoading = false;
        if (state.route === "dashboard") render();
    }
}

async function loadAnalyticsData() {
    if (!state.authUser) return;
    state.analyticsLoading = true;
    state.analyticsError = "";
    if (state.route === "analytics") render();
    try {
        state.analyticsData = await apiRequest("/api/analytics");
    } catch (error) {
        state.analyticsData = null;
        state.analyticsError = error.message || "Analytics data could not be loaded.";
    } finally {
        state.analyticsLoading = false;
        if (state.route === "analytics") render();
    }
}

async function loadAssistantData() {
    if (!state.authUser) return;
    state.assistantLoading = true;
    state.assistantError = "";
    if (state.route === "assistant") render();
    try {
        const params = new URLSearchParams();
        if (state.assistantCurrency) params.set("currency", state.assistantCurrency);
        const query = params.toString();
        state.assistantData = await apiRequest(`/api/assistant/insights${query ? `?${query}` : ""}`);
        state.assistantCurrency = state.assistantData.currency;
    } catch (error) {
        state.assistantData = null;
        state.assistantError = error.message || "Financial insights could not be loaded.";
    } finally {
        state.assistantLoading = false;
        if (state.route === "assistant") render();
    }
}

async function askFinancialAssistant(question) {
    if (!state.authUser || state.assistantSending) return;
    const history = state.assistantMessages.slice(-8).map((item) => ({
        role: item.role,
        content: item.content
    }));
    state.assistantMessages.push({ role: "USER", content: question });
    state.assistantSending = true;
    render();
    try {
        const response = await apiRequest("/api/assistant/chat", {
            method: "POST",
            body: {
                question,
                currency: state.assistantData?.currency || state.assistantCurrency || state.authUser.defaultCurrency,
                history
            }
        });
        state.assistantMessages.push({
            role: "ASSISTANT",
            content: response.answer,
            source: response.source
        });
    } catch (error) {
        state.assistantMessages.push({
            role: "ASSISTANT",
            content: error.message || "I couldn't retrieve your financial data. Please try again.",
            source: "ERROR"
        });
    } finally {
        state.assistantSending = false;
        if (state.route === "assistant") render();
        document.getElementById("assistant-question")?.focus();
    }
}

async function loadTrialData() {
    if (!state.authUser) return;
    state.trialsLoading = true;
    state.trialsError = "";
    if (state.route === "trials") render();
    try {
        state.trials = await apiRequest("/api/trials");
    } catch (error) {
        state.trials = [];
        state.trialsError = error.message || "Free trials could not be loaded.";
    } finally {
        state.trialsLoading = false;
        if (state.route === "trials") render();
    }
}

async function loadNotificationData() {
    if (!state.authUser) return;
    state.notificationsLoading = true;
    state.notificationsError = "";
    if (state.route === "notifications") render();
    try {
        state.notifications = await apiRequest("/api/notifications");
        state.unread = state.notifications.filter((item) => !item.read).length;
    } catch (error) {
        state.notifications = [];
        state.notificationsError = error.message || "Notifications could not be loaded.";
    } finally {
        state.notificationsLoading = false;
        if (state.route === "notifications") render();
    }
}

async function refreshAccountData() {
    await Promise.all([
        loadSubscriptionData(),
        loadDashboardData(),
        loadAnalyticsData()
    ]);
}

function mapSubscription(item) {
    const categoryName = item.categoryName || "Uncategorized";
    return {
        ...item,
        amount: Number(item.amount),
        category: categoryName,
        cycle: ({ WEEKLY: "Weekly", MONTHLY: "Monthly", QUARTERLY: "Quarterly", YEARLY: "Yearly" })[item.billingCycle] || item.billingCycle,
        renewal: item.nextBillingDate || "",
        status: item.status ? item.status[0] + item.status.slice(1).toLowerCase() : "Active",
        note: item.description || item.notes || "",
        color: categoryColors[categoryName] || "#947bff",
        initials: initials(item.name)
    };
}

async function loadSubscriptionData() {
    if (!state.authUser) return;
    const requestId = ++subscriptionRequestId;
    state.subscriptionLoading = true;
    state.subscriptionError = "";
    updateSubscriptionGrid();
    try {
        const params = new URLSearchParams({
            sortBy: state.sortBy,
            direction: state.sortDirection,
            page: "0",
            size: "100"
        });
        const applyFilters = state.route === "subscriptions";
        if (applyFilters && state.search.trim()) params.set("search", state.search.trim());
        if (applyFilters && state.category !== "All categories") {
            const selected = state.categories.find((category) => category.name === state.category);
            if (selected) params.set("categoryId", selected.id);
        }
        if (applyFilters && state.status !== "All statuses") params.set("status", state.status.toUpperCase());
        const [categoryList, subscriptionPage] = await Promise.all([
            apiRequest("/api/categories"),
            apiRequest(`/api/subscriptions?${params.toString()}`)
        ]);
        if (requestId !== subscriptionRequestId) return;
        state.categories = categoryList;
        subscriptions = subscriptionPage.content.map(mapSubscription);
        state.subscriptionTotal = subscriptionPage.totalElements;
    } catch (error) {
        if (requestId !== subscriptionRequestId) return;
        state.subscriptionError = error.message || "Subscriptions could not be loaded.";
        subscriptions = [];
        state.subscriptionTotal = 0;
    } finally {
        if (requestId === subscriptionRequestId) {
            state.subscriptionLoading = false;
            updateSubscriptionGrid();
            if (["subscriptions", "trials", "calendar", "cancellation"].includes(state.route)) render();
        }
    }
}

function updateAuthenticatedChrome() {
    const avatar = document.querySelector(".topbar .avatar");
    if (avatar && state.authUser) avatar.textContent = initials(state.authUser.fullName);
    const profileName = document.querySelector(".sidebar-profile .profile-meta strong");
    const profileEmail = document.querySelector(".sidebar-profile .profile-meta small");
    if (profileName && state.authUser) profileName.textContent = state.authUser.fullName;
    if (profileEmail && state.authUser) profileEmail.textContent = state.authUser.email;
}

function initials(name) {
    return String(name || "SW").trim().split(/\s+/).slice(0, 2).map((part) => part[0]).join("").toUpperCase();
}

function showFormMessage(form, message) {
    let notice = form.querySelector(".form-message");
    if (!notice) {
        notice = document.createElement("p");
        notice.className = "form-message";
        notice.setAttribute("role", "alert");
        form.prepend(notice);
    }
    notice.textContent = message;
    notice.hidden = false;
}

async function loadProfile() {
    state.profileLoading = true;
    state.profileError = "";
    render();
    try {
        state.authUser = await apiRequest("/api/users/me");
    } catch (error) {
        state.authUser = null;
        state.profileError = error.status === 401
            ? "Sign in to view your account profile."
            : error.message;
    } finally {
        state.profileLoading = false;
        if (state.route === "profile") render();
    }
}

async function logoutUser() {
    try {
        await apiRequest("/api/auth/logout", { method: "POST" });
        state.authUser = null;
        subscriptions = demoSubscriptions.map((subscription) => ({ ...subscription }));
        state.categories = [];
        state.dashboardData = null;
        state.analyticsData = null;
        state.trials = [];
        state.notifications = [];
        state.subscriptionTotal = 0;
        state.unread = 0;
        state.reportingCurrency = "";
        state.route = "landing";
        render();
        window.scrollTo(0, 0);
        showToast("You have been securely signed out.");
    } catch (error) {
        showToast(error.message || "Sign out failed. Please try again.");
    }
}

function brand() {
    return `<a class="brand" href="#" data-action="navigate" data-route="dashboard" aria-label="SpendWise dashboard">
        <span class="brand-mark"><svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M5 15.5 9.2 11l3.2 3.2L19 7" stroke="currentColor" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round"/><path d="M14.8 7H19v4.2" stroke="currentColor" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round"/></svg></span>
        <span class="brand-name">spend<span>wise</span></span></a>`;
}

function sidebar() {
    return `<aside class="sidebar">
        ${brand()}
        <div class="workspace-label">Workspace</div>
        <nav class="nav-list" aria-label="Main navigation">
            ${navItems.map((item) => `<button class="nav-link ${state.route === item.id ? "active" : ""}" data-action="navigate" data-route="${item.id}">
                ${icon(item.icon)}<span>${item.label}</span>${item.id === "notifications" && state.unread ? `<span class="nav-badge">${state.unread}</span>` : ""}</button>`).join("")}
        </nav>
        <div class="sidebar-bottom">
            <div class="sidebar-promo"><div class="promo-icon">${icon("sparkles")}</div><strong>Find your hidden savings</strong>
                <p>Take a closer look at your recurring spend and make room for what matters.</p>
                <button class="text-button" data-action="navigate" data-route="analytics">Explore insights ${icon("arrow")}</button>
            </div>
            <button class="sidebar-website-link" data-action="navigate" data-route="landing">Visit SpendWise home ${icon("external")}</button>
            <div class="sidebar-profile" data-action="navigate" data-route="profile" role="button" tabindex="0">
                <div class="avatar">${state.authUser ? initials(state.authUser.fullName) : "JD"}</div><div class="profile-meta"><strong>${escapeHtml(state.authUser?.fullName || "Jordan Davis")}</strong><small>${escapeHtml(state.authUser?.email || "Demo workspace")}</small></div>${icon("chevron", "profile-chevron")}
            </div>
        </div>
    </aside>`;
}

function topbar() {
    const title = pageTitle(state.route);
    return `<header class="topbar"><div style="display:flex;align-items:center;gap:12px">
        <button class="icon-button mobile-menu" aria-label="Open dashboard" data-action="navigate" data-route="dashboard">${icon("menu")}</button>
        <div class="breadcrumbs">Workspace <span style="padding:0 6px;color:#444b60">/</span> <strong>${title}</strong></div></div>
        <div class="topbar-actions"><span class="demo-pill">${state.authUser ? "LIVE DATA" : "DEMO DATA"}</span>
        <button class="icon-button" aria-label="View notifications" data-action="navigate" data-route="notifications">${icon("bell")}${state.unread ? '<i class="notification-dot"></i>' : ""}</button>
        ${state.authUser ? '<button class="button button-small" data-action="logout">Log out</button>' : ""}
        <button class="avatar" style="border:0;cursor:pointer" aria-label="Open profile" data-action="navigate" data-route="profile">${state.authUser ? initials(state.authUser.fullName) : "JD"}</button></div></header>`;
}

function pageTitle(route) {
    return ({
        dashboard: "Overview", subscriptions: "Subscriptions", trials: "Free trials", calendar: "Calendar",
        analytics: "Analytics", assistant: "Money assistant", notifications: "Notifications", cancellation: "Cancel assistant",
        profile: "Profile", settings: "Settings"
    })[route] || "Overview";
}

function heading(title, description, actions = "") {
    return `<div class="page-heading"><div><h1>${title}</h1><p>${description}</p></div>${actions ? `<div class="heading-actions">${actions}</div>` : ""}</div>`;
}

function statCard(label, value, foot, iconName, trendClass = "neutral", progress = "") {
    return `<article class="card stat-card"><div class="stat-top"><span>${label}</span><span class="stat-icon">${icon(iconName)}</span></div>
        <div class="stat-value">${value}</div><div class="stat-foot"><span class="${trendClass}">${foot}</span></div>${progress ? `<div class="stat-progress"><span style="width:${progress}%"></span></div>` : ""}</article>`;
}

function statusBadge(status) {
    return `<span class="status status-${status.toLowerCase()}">${status}</span>`;
}

function mark(item) {
    return `<span class="provider-mark" style="background:${item.color}1a;color:${item.color}">${item.initials}</span>`;
}

function activeSubscriptions() {
    return subscriptions.filter((item) => item.status === "Active");
}

function monthlyTotal(items = activeSubscriptions()) {
    const currency = state.authUser?.defaultCurrency || "USD";
    return items
        .filter((item) => !state.authUser || item.currency === currency)
        .reduce((total, item) => total + monthlyCost(item), 0);
}

function reportingCurrencyOptions(data) {
    return [...new Set([
        ...(data?.currencies || []).map((item) => item.currency),
        ...(data?.spendingTrends || []).map((item) => item.currency)
    ])].sort();
}

function reportingCurrency(data) {
    const options = reportingCurrencyOptions(data);
    if (options.includes(state.reportingCurrency)) return state.reportingCurrency;
    if (options.includes(state.authUser?.defaultCurrency)) return state.authUser.defaultCurrency;
    return options[0] || state.authUser?.defaultCurrency || "USD";
}

function currencyMetrics(data, currency) {
    return (data?.currencies || []).find((item) => item.currency === currency) || {
        currency,
        activeSubscriptions: 0,
        monthlyRecurringExpenditure: 0,
        yearlyProjectedExpenditure: 0,
        upcomingRenewalCount: 0,
        cancelledSubscriptions: 0,
        estimatedMonthlySavings: 0,
        estimatedYearlySavings: 0
    };
}

function currencyPicker(data) {
    const currencies = reportingCurrencyOptions(data);
    if (currencies.length < 2) return "";
    const selected = reportingCurrency(data);
    return `<label class="currency-picker"><span>Currency</span><select data-action="reporting-currency" aria-label="Reporting currency">${currencies.map((currency) => `<option ${currency === selected ? "selected" : ""}>${currency}</option>`).join("")}</select></label>`;
}

function dashboardPage() {
    if (!state.authUser) return demoDashboardPage();
    if (state.dashboardLoading) {
        return `${heading("Your overview", "Loading your subscription activity and spending.")}<div class="empty-state"><strong>Loading dashboard</strong>Your data is being calculated from your account records.</div>`;
    }
    if (state.dashboardError || !state.dashboardData) {
        return `${heading("Your overview", "Your private subscription dashboard.")}<div class="form-message" role="alert">${escapeHtml(state.dashboardError || "Dashboard data is unavailable.")} <button class="text-button" data-action="reload-dashboard">Try again</button></div>`;
    }

    const data = state.dashboardData;
    const currency = reportingCurrency(data);
    const metrics = currencyMetrics(data, currency);
    const monthlySpending = data.monthlySpending.filter((item) => item.currency === currency);
    const categorySpending = data.categorySpending.filter((item) => item.currency === currency);
    const upcoming = data.upcomingPayments.filter((item) => item.currency === currency).slice(0, 5);
    const activity = data.recentActivity.filter((item) => !item.currency || item.currency === currency);
    const mostExpensive = data.mostExpensiveSubscriptions.find((item) => item.currency === currency);
    const trialSummary = data.freeTrialSummary || { upcomingExpirationCount: 0, upcomingTrials: [] };
    const firstName = state.authUser.fullName.split(/\s+/)[0];
    return `${heading(`Good morning, ${escapeHtml(firstName)}`, `Your subscription snapshot for ${new Intl.DateTimeFormat("en-US", { month: "long" }).format(today)}.`, `${currencyPicker(data)}<button class="button" data-action="navigate" data-route="subscriptions">${icon("layers")} View subscriptions</button><button class="button button-primary" data-action="add-subscription">${icon("plus")} Add subscription</button>`)}
        ${reportingCurrencyOptions(data).length > 1 ? `<p class="currency-note">Spending is shown in ${escapeHtml(currency)} only. Other currencies are kept separate; no exchange rates are applied.</p>` : ""}
        <section class="grid stats-grid stats-grid-dashboard">
            ${statCard("Monthly recurring", money(metrics.monthlyRecurringExpenditure, currency), "Normalized monthly equivalent", "wallet")}
            ${statCard("Yearly projection", money(metrics.yearlyProjectedExpenditure, currency), "Based on current active plans", "chart")}
            ${statCard("Active subscriptions", String(metrics.activeSubscriptions), "Currently active", "layers", "positive")}
            ${statCard("Upcoming renewals", String(metrics.upcomingRenewalCount), "Next 30 days", "calendar")}
            ${statCard("Cancelled subscriptions", String(metrics.cancelledSubscriptions), "Across this currency", "close")}
            ${statCard("Estimated savings", money(metrics.estimatedMonthlySavings, currency), `${money(metrics.estimatedYearlySavings, currency)} annualized`, "sparkles", "positive")}
        </section>
        <section class="grid dashboard-grid">
            <article class="card panel"><div class="panel-heading"><div><h2>Monthly spend by subscription</h2><p>Normalized monthly equivalent · active plans</p></div></div>
                <div class="chart-total">${money(metrics.monthlyRecurringExpenditure, currency)} <span style="color:#7d859a;font:400 10px 'DM Sans',sans-serif;letter-spacing:0">/ month</span></div>
                ${monthlySpending.length ? `<div class="chart-wrap"><canvas id="spending-chart" aria-label="Monthly subscription spending"></canvas></div>` : `<div class="empty-state chart-empty"><strong>No active subscriptions in ${escapeHtml(currency)}</strong>Add an active plan in this currency to see monthly spend.</div>`}
            </article>
            <article class="card panel"><div class="panel-heading"><div><h2>Category-wise spending</h2><p>Monthly equivalent · active subscriptions</p></div><button class="button button-quiet button-small" data-action="navigate" data-route="analytics">Details ${icon("arrow")}</button></div>
                ${categorySpending.length ? `<div class="donut-wrap"><canvas id="category-chart" aria-label="Subscription spending by category"></canvas><div class="donut-center"><strong>${money(metrics.monthlyRecurringExpenditure, currency)}</strong><small>monthly total</small></div></div><div class="legend" id="category-legend"></div>` : `<div class="empty-state chart-empty">No category spending yet.</div>`}
            </article>
        </section>
        <section class="grid lower-grid">
            <article class="card panel"><div class="panel-heading"><div><h2>Upcoming payments</h2><p>${metrics.upcomingRenewalCount} renewals in the next 30 days</p></div><button class="button button-small" data-action="navigate" data-route="calendar">View calendar ${icon("arrow")}</button></div>
                <div class="renewal-list">${upcoming.length ? upcoming.map((item) => `<div class="renewal-item"><span class="provider-mark">${escapeHtml(item.provider.slice(0, 1).toUpperCase())}</span><div class="provider-meta"><strong>${escapeHtml(item.name)}</strong><small>${formatDate(item.billingDate, { weekday: "short", month: "short", day: "numeric" })} · ${item.billingCycle.toLowerCase()}</small></div><div class="renewal-amount"><strong>${money(item.billedAmount, currency)}</strong><small>${escapeHtml(item.category)}</small></div></div>`).join("") : `<div class="empty-state">No renewals due in the next 30 days.</div>`}</div>
            </article>
            <article class="card panel"><div class="panel-heading"><div><h2>Recent activity</h2><p>Recorded payment and cancellation activity</p></div></div>
                <div class="activity-list">${activity.length ? activity.slice(0, 6).map((item) => `<div class="activity-item"><div class="activity-bullet">${icon(item.type === "PAYMENT" ? "receipt" : "close")}</div><div class="activity-copy"><strong>${escapeHtml(item.title)}</strong> · ${escapeHtml(item.description)}<small>${item.occurredAt ? formatDate(item.occurredAt.slice(0, 10), { month: "short", day: "numeric", year: "numeric" }) : ""}</small></div><div class="activity-amount">${item.amount == null ? "" : money(item.amount, item.currency)}</div></div>`).join("") : `<div class="empty-state">No payment or cancellation activity has been recorded yet.</div>`}</div>
            </article>
        </section>
        <section class="grid dashboard-highlights">
            <article class="card panel"><div class="panel-heading"><div><h2>Most expensive subscription</h2><p>Highest monthly equivalent in ${escapeHtml(currency)}</p></div></div>
                ${mostExpensive ? `<div class="highlight-subscription"><strong>${escapeHtml(mostExpensive.name)}</strong><span>${escapeHtml(mostExpensive.provider)} · ${escapeHtml(mostExpensive.billingCycle.toLowerCase())}</span><b>${money(mostExpensive.monthlyEquivalent, currency)}<small> / month</small></b></div>` : `<div class="empty-state">No active subscriptions to compare.</div>`}
            </article>
        </section>
        <section class="card panel trial-dashboard-panel"><div class="panel-heading"><div><h2>Free-trial countdowns</h2><p>${trialSummary.upcomingExpirationCount} trial${trialSummary.upcomingExpirationCount === 1 ? "" : "s"} ending in the next 30 days</p></div><button class="button button-small" data-action="navigate" data-route="trials">Manage trials ${icon("arrow")}</button></div>
            <div class="trial-countdown-list">${trialSummary.upcomingTrials.length ? trialSummary.upcomingTrials.map((trial) => trialCountdown(trial)).join("") : `<div class="empty-state">No upcoming trial expirations. Add a trial to keep its end date in view.</div>`}</div>
        </section>`;
}

function demoDashboardPage() {
    const active = activeSubscriptions();
    const total = monthlyTotal();
    const upcoming = [...active].filter((item) => item.renewal).sort((a, b) => a.renewal.localeCompare(b.renewal)).slice(0, 4);
    const pausedCount = subscriptions.filter((item) => item.status === "Paused").length;
    const renewalsThisMonth = active.filter((item) => {
        if (!item.renewal || (state.authUser && item.currency !== state.authUser.defaultCurrency)) return false;
        const date = new Date(`${item.renewal}T12:00:00`);
        return date.getMonth() === today.getMonth() && date.getFullYear() === today.getFullYear();
    });
    const dueTotal = renewalsThisMonth.reduce((sum, item) => sum + item.amount, 0);
    const recent = state.authUser ? [] : [
        { name: "Netflix", text: "renewed successfully", date: offsetDate(-1), amount: "$15.49", color: "#e34c58", initials: "N" },
        { name: "Spotify", text: "payment confirmed", date: offsetDate(-4), amount: "$10.99", color: "#43be82", initials: "S" },
        { name: "Figma", text: "annual plan renewed", date: offsetDate(-9), amount: "$144.00", color: "#a77aff", initials: "F" }
    ];
    const firstName = state.authUser?.fullName?.split(/\s+/)[0] || "Jordan";
    return `${heading(`Good morning, ${escapeHtml(firstName)}`, `Here's your subscription snapshot for ${new Intl.DateTimeFormat("en-US", { month: "long" }).format(today)}.`, `<button class="button" data-action="navigate" data-route="subscriptions">${icon("layers")} View subscriptions</button><button class="button button-primary" data-action="add-subscription">${icon("plus")} Add subscription</button>`)}
        <section class="grid stats-grid">
            ${statCard("Monthly spend", money(total), "Across active subscriptions", "wallet", "neutral")}
            ${statCard("Annual projection", money(total * 12), "Based on current plans", "chart", "neutral")}
            ${statCard("Active subscriptions", String(active.length).padStart(2, "0"), `${pausedCount} paused`, "layers", "positive")}
            ${statCard("Renewing this month", money(dueTotal), `${renewalsThisMonth.length} upcoming payments`, "calendar", "neutral")}
        </section>
        <section class="grid dashboard-grid">
            <article class="card panel"><div class="panel-heading"><div><h2>Monthly spend by subscription</h2><p>Monthly equivalent · active plans</p></div></div>
                <div class="chart-total">${money(total)} <span style="color:#7d859a;font:400 10px 'DM Sans',sans-serif;letter-spacing:0">/ month</span></div>
                <div class="chart-wrap"><canvas id="spending-chart" aria-label="Monthly subscription spending chart"></canvas></div>
            </article>
            <article class="card panel"><div class="panel-heading"><div><h2>Spending by category</h2><p>Where your money goes</p></div><button class="button button-quiet button-small" data-action="navigate" data-route="analytics">Details ${icon("arrow")}</button></div>
                <div class="donut-wrap"><canvas id="category-chart" aria-label="Subscription spending by category"></canvas><div class="donut-center"><strong>${money(total)}</strong><small>monthly total</small></div></div>
                <div class="legend" id="category-legend"></div>
            </article>
        </section>
        <section class="grid lower-grid">
            <article class="card panel"><div class="panel-heading"><div><h2>Upcoming renewals</h2><p>Your next payments at a glance</p></div><button class="button button-small" data-action="navigate" data-route="calendar">View calendar ${icon("arrow")}</button></div>
                <div class="renewal-list">${upcoming.map((item) => `<div class="renewal-item">${mark(item)}<div class="provider-meta"><strong>${escapeHtml(item.name)}</strong><small>${formatDate(item.renewal, { weekday: "short", month: "short", day: "numeric" })} · ${item.cycle.toLowerCase()}</small></div><div class="renewal-amount"><strong>${money(item.amount, item.currency)}</strong><small>${escapeHtml(item.category)}</small></div></div>`).join("")}</div>
                <button class="view-all" data-action="navigate" data-route="subscriptions">See all subscriptions ${icon("arrow")}</button>
            </article>
            <article class="card panel"><div class="panel-heading"><div><h2>Recent activity</h2><p>Latest subscription updates</p></div><span style="color:#778095;font-size:10px">This month</span></div>
                <div class="activity-list">${recent.length ? recent.map((item) => `<div class="activity-item"><div class="activity-bullet" style="background:${item.color}20;color:${item.color}">${icon("receipt")}</div><div class="activity-copy"><strong>${item.name}</strong> ${item.text}<small>${formatDate(item.date, { month: "short", day: "numeric" })}</small></div><div class="activity-amount">−${item.amount}</div></div>`).join("") : `<div class="empty-state">Payment activity will appear here when payment history is connected.</div>`}</div>
                ${state.authUser ? "" : `<button class="view-all" data-action="toast" data-message="You're all caught up on recent activity.">Activity history ${icon("arrow")}</button>`}
            </article>
        </section>`;
}

function subscriptionCard(item) {
    return `<article class="card subscription-card">
        <div class="subscription-card-top">${mark(item)}<div class="card-actions"><button class="icon-button" aria-label="Edit ${escapeHtml(item.name)}" data-action="edit-subscription" data-id="${item.id}">${icon("settings")}</button><button class="icon-button danger-icon" aria-label="Delete ${escapeHtml(item.name)}" data-action="delete-subscription" data-id="${item.id}">${icon("close")}</button></div></div>
        <div class="subscription-name">${escapeHtml(item.name)}</div><div class="subscription-type">${escapeHtml(item.provider)} · ${escapeHtml(item.category)}</div>
        ${item.description ? `<p class="subscription-description">${escapeHtml(item.description)}</p>` : ""}
        <div class="subscription-price-row"><span class="subscription-price">${money(item.amount, item.currency)}</span><span class="subscription-cycle">/ ${item.cycle.toLowerCase()}</span></div>
        <div class="subscription-divider"></div>
        <div class="subscription-meta-row"><span>Next billing</span><strong>${item.renewal ? formatDate(item.renewal, { month: "short", day: "numeric", year: "numeric" }) : "Not scheduled"}</strong></div>
        <div class="subscription-meta-row"><span>Auto-renewal</span><strong>${item.autoRenewal ? "On" : "Off"}</strong></div>
        <div class="subscription-meta-row"><span>Status</span>${statusBadge(item.status)}</div>
    </article>`;
}

function subscriptionsPage() {
    if (!state.authUser) {
        return `${heading("Subscriptions", "Sign in to manage subscriptions saved to your account.")}<section class="card panel"><h2 class="section-title">Your subscriptions are private</h2><p style="color:var(--muted);font-size:12px;line-height:1.6">Create an account or sign in to add and manage your own subscription records.</p><button class="button button-primary" data-action="navigate" data-route="login">Sign in ${icon("arrow")}</button></section>`;
    }
    const categories = ["All categories", ...state.categories.map((category) => category.name)];
    return `${heading("Subscriptions", "Manage all your recurring payments in one place.", `<button class="button button-primary" data-action="add-subscription">${icon("plus")} Add subscription</button>`)}
        <div class="toolbar">
            <label class="search-box">${icon("search")}<input class="input" type="search" placeholder="Search subscriptions..." value="${escapeHtml(state.search)}" aria-label="Search subscriptions" data-action="search-subscriptions"></label>
            <select class="select" aria-label="Filter by category" data-action="filter-category">${categories.map((category) => `<option ${state.category === category ? "selected" : ""}>${category}</option>`).join("")}</select>
            <select class="select" aria-label="Filter by status" data-action="filter-status">${["All statuses", "Active", "Paused", "Cancelled", "Expired"].map((status) => `<option ${state.status === status ? "selected" : ""}>${status}</option>`).join("")}</select>
            <select class="select" aria-label="Sort subscriptions" data-action="sort-subscriptions"><option value="nextBillingDate:asc" ${state.sortBy === "nextBillingDate" && state.sortDirection === "asc" ? "selected" : ""}>Renewal date · earliest</option><option value="nextBillingDate:desc" ${state.sortBy === "nextBillingDate" && state.sortDirection === "desc" ? "selected" : ""}>Renewal date · latest</option><option value="amount:asc" ${state.sortBy === "amount" && state.sortDirection === "asc" ? "selected" : ""}>Amount · lowest</option><option value="amount:desc" ${state.sortBy === "amount" && state.sortDirection === "desc" ? "selected" : ""}>Amount · highest</option><option value="name:asc" ${state.sortBy === "name" && state.sortDirection === "asc" ? "selected" : ""}>Name · A to Z</option></select>
            <button class="button button-small" data-action="create-category">${icon("plus")} Category</button>
            <span class="filter-count" id="subscription-count">${state.subscriptionTotal} subscriptions</span>
        </div>
        <div id="subscription-error"></div><section class="grid subscription-grid" id="subscription-grid" aria-live="polite"></section>`;
}

function trialStatusLabel(status) {
    return ({
        ACTIVE_TRIAL: "Active trial",
        CONVERTED: "Converted",
        CANCELLED: "Cancelled",
        EXPIRED: "Expired"
    })[status] || status;
}

function trialStatusBadge(status) {
    return `<span class="status status-${String(status).toLowerCase()}">${escapeHtml(trialStatusLabel(status))}</span>`;
}

function trialCountdown(trial) {
    const countdown = trial.remainingDays === 0 ? "Ends today"
        : `${trial.remainingDays} day${trial.remainingDays === 1 ? "" : "s"} left`;
    return `<div class="trial-countdown-row"><span class="trial-mark">${icon("clock")}</span><div class="provider-meta"><strong>${escapeHtml(trial.subscriptionName)}</strong><small>${escapeHtml(trial.provider)} · ends ${formatDate(trial.endDate, { month: "short", day: "numeric" })}</small></div><div class="trial-countdown-meta"><strong>${countdown}</strong><small>${money(Number(trial.expectedPostTrialPrice), trial.currency)} after trial</small></div></div>`;
}

function freeTrialCard(trial) {
    const active = trial.status === "ACTIVE_TRIAL";
    return `<article class="card subscription-card trial-card">
        <div class="subscription-card-top"><span class="trial-mark">${icon("clock")}</span>${trialStatusBadge(trial.status)}</div>
        <div class="subscription-name">${escapeHtml(trial.subscriptionName)}</div><div class="subscription-type">${escapeHtml(trial.provider)} · ${money(Number(trial.expectedPostTrialPrice), trial.currency)} after trial</div>
        <div class="trial-days ${trial.remainingDays <= 3 ? "trial-days-urgent" : ""}">${active ? (trial.remainingDays === 0 ? "Ends today" : `${trial.remainingDays} day${trial.remainingDays === 1 ? "" : "s"} left`) : trialStatusLabel(trial.status)}</div>
        <div class="subscription-divider"></div>
        <div class="subscription-meta-row"><span>Trial period</span><strong>${formatDate(trial.startDate)} – ${formatDate(trial.endDate)}</strong></div>
        <div class="subscription-meta-row"><span>Payment details</span><strong>${trial.paymentDetailsProvided ? "Provided" : "Not provided"}</strong></div>
        <div class="subscription-meta-row"><span>Auto-renewal after trial</span><strong>${trial.autoRenewal ? "On" : "Off"}</strong></div>
        ${active ? `<div class="trial-actions"><button class="button button-small" data-action="convert-trial" data-id="${trial.id}">Convert to subscription</button><button class="button button-small button-danger" data-action="cancel-trial" data-id="${trial.id}">Cancel trial</button></div>` : ""}
    </article>`;
}

function freeTrialsPage() {
    if (!state.authUser) {
        return `${heading("Free trials", "Track trial end dates before a paid plan begins.")}<section class="card panel"><h2 class="section-title">Sign in to manage free trials</h2><p class="helper-text">Your private trial countdowns are available after you sign in.</p><button class="button button-primary" data-action="navigate" data-route="login">Sign in ${icon("arrow")}</button></section>`;
    }
    return `${heading("Free-trial countdowns", "Keep trial end dates, payment details, and post-trial pricing in view.", `<button class="button button-primary" data-action="add-trial">${icon("plus")} Add free trial</button>`)}
        ${state.trialsError ? `<div class="form-message" role="alert">${escapeHtml(state.trialsError)} <button class="text-button" data-action="reload-trials">Try again</button></div>` : ""}
        ${state.trialsLoading ? `<div class="empty-state"><strong>Loading free trials</strong>Your trial dates are being retrieved securely.</div>` : state.trials.length ? `<section class="grid subscription-grid">${state.trials.map(freeTrialCard).join("")}</section>` : `<section class="card panel"><div class="empty-state"><strong>No free trials yet</strong>Add a trial and SpendWise will track its end date without assuming it automatically converts.</div></section>`}`;
}

function escapeHtml(text) {
    return String(text).replace(/[&<>"']/g, (character) => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[character]);
}

function updateSubscriptionGrid() {
    const grid = document.getElementById("subscription-grid");
    if (!grid) return;
    const error = document.getElementById("subscription-error");
    if (error) error.innerHTML = state.subscriptionError
        ? `<div class="form-message" role="alert" style="margin-bottom:14px">${escapeHtml(state.subscriptionError)} <button class="text-button" data-action="reload-subscriptions">Try again</button></div>`
        : "";
    if (state.subscriptionLoading) {
        grid.innerHTML = `<div class="empty-state"><strong>Loading subscriptions…</strong>Your account data is being retrieved securely.</div>`;
        return;
    }
    grid.innerHTML = subscriptions.length ? subscriptions.map(subscriptionCard).join("") :
        `<div class="empty-state"><strong>${state.subscriptionError ? "Subscriptions unavailable" : "No subscriptions yet"}</strong>${state.subscriptionError ? "Check your connection and retry." : "Add your first subscription to start organizing your recurring payments."}</div>`;
    const count = document.getElementById("subscription-count");
    if (count) count.textContent = `${state.subscriptionTotal} ${state.subscriptionTotal === 1 ? "subscription" : "subscriptions"}`;
}

function calendarPage() {
    const monthDate = new Date(today.getFullYear(), today.getMonth() + state.calendarOffset, 1);
    const year = monthDate.getFullYear();
    const month = monthDate.getMonth();
    const firstDay = new Date(year, month, 1).getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const daysPrev = new Date(year, month, 0).getDate();
    const active = activeSubscriptions();
    const eventMap = new Map(active.filter((item) => item.renewal).map((item) => [item.renewal, item]));
    let cells = "";
    for (let index = 0; index < 42; index++) {
        const dayNumber = index - firstDay + 1;
        const isCurrent = dayNumber >= 1 && dayNumber <= daysInMonth;
        const actualDate = isCurrent
            ? new Date(year, month, dayNumber)
            : dayNumber < 1 ? new Date(year, month - 1, daysPrev + dayNumber) : new Date(year, month + 1, dayNumber - daysInMonth);
        const iso = `${actualDate.getFullYear()}-${String(actualDate.getMonth() + 1).padStart(2, "0")}-${String(actualDate.getDate()).padStart(2, "0")}`;
        const event = eventMap.get(iso);
        const isToday = actualDate.toDateString() === today.toDateString();
        const classes = ["calendar-day", isCurrent ? "" : "muted", isToday ? "today" : "", event ? "has-event" : "", event?.category === "Productivity" ? "event-blue" : event?.category === "Utilities" ? "event-green" : ""].filter(Boolean).join(" ");
        cells += `<div class="${classes}" ${event ? `title="${escapeHtml(event.name)} · ${money(event.amount)}"` : ""}>${actualDate.getDate()}</div>`;
    }
    const monthEvents = active.filter((item) => {
        const date = new Date(`${item.renewal}T12:00:00`);
        return item.renewal && date.getMonth() === month && date.getFullYear() === year;
    }).sort((a, b) => a.renewal.localeCompare(b.renewal));
    const agenda = monthEvents.length ? monthEvents.map((item) => `<div class="agenda-event"><span class="agenda-bar ${item.category === "Productivity" ? "blue" : item.category === "Utilities" ? "green" : ""}"></span><div class="agenda-info"><strong>${item.name}</strong><small>${formatDate(item.renewal, { weekday: "short", month: "short", day: "numeric" })} · ${item.cycle}</small></div><span class="agenda-amount">${money(item.amount)}</span></div>`).join("") : `<div class="empty-state" style="margin-top:15px;padding:24px 12px">No renewals this month.</div>`;
    return `${heading("Renewal calendar", "Stay ahead of every upcoming charge.", `<button class="button" data-action="navigate" data-route="subscriptions">${icon("layers")} Subscriptions</button>`)}
        <section class="grid calendar-layout"><article class="card calendar-card">
            <div class="calendar-head"><h2>${new Intl.DateTimeFormat("en-US", { month: "long", year: "numeric" }).format(monthDate)}</h2>
                <div class="calendar-arrows"><button class="icon-button previous" aria-label="Previous month" data-action="calendar-prev">${icon("chevron")}</button><button class="icon-button" aria-label="Next month" data-action="calendar-next">${icon("chevron")}</button></div></div>
            <div class="calendar-grid">${["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"].map((day) => `<div class="calendar-day-name">${day}</div>`).join("")}${cells}</div>
        </article><aside class="card calendar-agenda"><div class="panel-heading"><div><h2>Renewals this month</h2><p>${monthEvents.length} scheduled payments</p></div></div><div class="agenda-date">${new Intl.DateTimeFormat("en-US", { month: "long" }).format(monthDate)} schedule</div>${agenda}</aside></section>`;
}

const categoryColors = {
    Entertainment: "#977bff", Productivity: "#70a7ff", Utilities: "#56cfaa",
    Health: "#f0b760", Lifestyle: "#ec82aa", Other: "#7f899f"
};
function categoryTotals(items = activeSubscriptions()) {
    const result = {};
    const selected = state.authUser
        ? items.filter((item) => item.currency === state.authUser.defaultCurrency)
        : items;
    selected.forEach((item) => { result[item.category] = (result[item.category] || 0) + monthlyCost(item); });
    return Object.entries(result).sort((a, b) => b[1] - a[1]);
}
function legendRows(totals, currency) {
    return totals.map(([category, value]) => `<div class="legend-row"><i class="legend-dot" style="background:${categoryColors[category] || categoryColors.Other}"></i><span>${escapeHtml(category)}</span><strong>${money(value, currency)}</strong></div>`).join("");
}
function analyticsPage() {
    if (!state.authUser) return demoAnalyticsPage();
    if (state.analyticsLoading) {
        return `${heading("Analytics", "Your spending patterns across active subscriptions.")}<div class="empty-state"><strong>Loading analytics</strong>Preparing your account spending breakdown.</div>`;
    }
    if (state.analyticsError || !state.analyticsData) {
        return `${heading("Analytics", "Your private spending and subscription trends.")}<div class="form-message" role="alert">${escapeHtml(state.analyticsError || "Analytics data is unavailable.")} <button class="text-button" data-action="reload-analytics">Try again</button></div>`;
    }

    const data = state.analyticsData;
    const currency = reportingCurrency(data);
    const metrics = currencyMetrics(data, currency);
    const categories = data.categoryComparison.filter((item) => item.currency === currency);
    const statuses = data.statusDistribution.filter((item) => item.currency === currency);
    const mostExpensive = data.mostExpensiveSubscriptions.find((item) => item.currency === currency);
    const trends = data.spendingTrends.filter((item) => item.currency === currency);
    const hasCurrencyData = metrics.activeSubscriptions > 0 || trends.some((item) => Number(item.amount) > 0);
    return `${heading("Your spending, in focus", "Understand your recurring spend and compare costs over time.", currencyPicker(data))}
        ${reportingCurrencyOptions(data).length > 1 ? `<p class="currency-note">Charts are filtered to ${escapeHtml(currency)}. No currency conversion is applied.</p>` : ""}
        <section class="grid analytics-stats analytics-stats-wide">
            ${statCard("Monthly recurring", money(metrics.monthlyRecurringExpenditure, currency), `${metrics.activeSubscriptions} active plans`, "wallet")}
            ${statCard("Yearly projection", money(metrics.yearlyProjectedExpenditure, currency), "Normalized from each billing cycle", "chart")}
            ${statCard("Upcoming renewals", String(metrics.upcomingRenewalCount), "Next 30 days", "calendar")}
            ${statCard("Cancelled plans", String(metrics.cancelledSubscriptions), "Tracked in this currency", "close")}
            ${statCard("Estimated monthly savings", money(metrics.estimatedMonthlySavings, currency), `${money(metrics.estimatedYearlySavings, currency)} annualized`, "sparkles", "positive")}
            ${statCard("Most expensive", mostExpensive ? money(mostExpensive.monthlyEquivalent, currency) : money(0, currency), mostExpensive ? `${escapeHtml(mostExpensive.name)} · monthly equivalent` : "No active plans", "target")}
        </section>
        <section class="grid analytics-wide">
            <article class="card panel"><div class="panel-heading"><div><h2>Spending trends</h2><p>Recorded successful payments · past six months</p></div></div>
                ${trends.length && trends.some((item) => Number(item.amount) > 0) ? `<div class="chart-wrap"><canvas id="spending-trend-chart" aria-label="Monthly spending trend"></canvas></div>` : `<div class="empty-state chart-empty">No successful payment history is recorded for ${escapeHtml(currency)} yet.</div>`}
            </article>
            <article class="card panel"><div class="panel-heading"><div><h2>Status distribution</h2><p>Subscription counts in ${escapeHtml(currency)}</p></div></div>
                ${statuses.length ? `<div class="donut-wrap"><canvas id="status-distribution-chart" aria-label="Subscription status distribution"></canvas></div><div class="legend">${statuses.map((item) => `<div class="legend-row"><i class="legend-dot status-dot-${item.status.toLowerCase()}"></i><span>${item.status[0]}${item.status.slice(1).toLowerCase()}</span><strong>${item.count}</strong></div>`).join("")}</div>` : `<div class="empty-state chart-empty">No subscriptions in this currency.</div>`}
            </article>
            <article class="card panel"><div class="panel-heading"><div><h2>Category comparison</h2><p>Monthly equivalent · active plans</p></div></div>
                ${categories.length ? `<div class="chart-wrap"><canvas id="category-comparison-chart" aria-label="Monthly spending by category"></canvas></div>` : `<div class="empty-state chart-empty">No category spending to compare.</div>`}
            </article>
            <article class="card panel"><div class="panel-heading"><div><h2>Monthly vs yearly costs</h2><p>Yearly projection is normalized across active billing cycles</p></div></div>
                ${metrics.activeSubscriptions ? `<div class="chart-wrap"><canvas id="cost-comparison-chart" aria-label="Monthly recurring spend versus yearly projection"></canvas></div>` : `<div class="empty-state chart-empty">Add an active subscription to compare monthly and yearly costs.</div>`}
            </article>
        </section>
        <section class="card panel analytics-table-panel"><div class="panel-heading"><div><h2>Category breakdown</h2><p>Monthly and annualized spend for ${escapeHtml(currency)}</p></div></div>
            ${categories.length ? `<table class="category-table"><thead><tr><th>Category</th><th>Subscriptions</th><th>Monthly equivalent</th><th>Yearly projection</th></tr></thead><tbody>${categories.map((item) => `<tr><td><i class="legend-dot" style="display:inline-block;margin-right:8px;background:${categoryColors[item.category] || categoryColors.Other}"></i><strong>${escapeHtml(item.category)}</strong></td><td>${item.subscriptionCount}</td><td>${money(item.monthlyEquivalent, currency)}</td><td>${money(item.yearlyProjectedExpenditure, currency)}</td></tr>`).join("")}</tbody></table>` : `<div class="empty-state chart-empty">No category totals are available yet.</div>`}
        </section>
        ${!hasCurrencyData ? `<p class="currency-note">No active subscriptions or payment history are recorded in ${escapeHtml(currency)}. Other currencies remain available in the currency selector when present.</p>` : ""}`;
}

function demoAnalyticsPage() {
    const active = activeSubscriptions();
    const total = monthlyTotal();
    const selectedCurrency = state.authUser?.defaultCurrency || "USD";
    const currencyActive = active.filter((item) => !state.authUser || item.currency === selectedCurrency);
    const annual = currencyActive.filter((item) => item.cycle === "Yearly").reduce((sum, item) => sum + item.amount, 0);
    const totals = categoryTotals();
    const mostExpensive = [...currencyActive].sort((a, b) => monthlyCost(b) - monthlyCost(a))[0];
    return `${heading("Your spending, in focus", "Understand your recurring spend and spot opportunities to save.", `<button class="button" data-action="toast" data-message="Report export is not available yet.">${icon("receipt")} Export report</button>`)}
        <section class="grid analytics-stats">
            ${statCard("Monthly recurring", money(total), `${active.length} active services`, "wallet", "neutral")}
            ${statCard("Annual commitments", money(annual), "Charged yearly", "calendar", "neutral")}
            ${statCard("Largest monthly plan", money(monthlyCost(mostExpensive || { amount: 0, cycle: "Monthly" })), mostExpensive?.name || "No subscriptions", "target", "neutral")}
        </section>
        <section class="grid analytics-wide">
            <article class="card panel"><div class="panel-heading"><div><h2>Monthly spend by subscription</h2><p>Monthly equivalent · active plans</p></div></div><div class="chart-wrap"><canvas id="analytics-chart" aria-label="Monthly subscription spending"></canvas></div></article>
            <article class="card panel"><div class="panel-heading"><div><h2>Category breakdown</h2><p>Monthly equivalent by category</p></div></div><div class="donut-wrap" style="height:195px"><canvas id="analytics-category-chart" aria-label="Monthly spending by category"></canvas></div><div class="legend">${legendRows(totals)}</div></article>
        </section>
        <section class="card panel"><div class="panel-heading"><div><h2>Category details</h2><p>A closer look at your recurring costs</p></div></div>
            <table class="category-table"><thead><tr><th>Category</th><th>Services</th><th>Monthly spend</th><th>Annualized</th></tr></thead><tbody>${totals.map(([category, value]) => {
        const count = active.filter((item) =>
            item.category === category && (!state.authUser || item.currency === selectedCurrency)).length;
        return `<tr><td><i class="legend-dot" style="display:inline-block;margin-right:8px;background:${categoryColors[category] || categoryColors.Other}"></i><strong>${category}</strong></td><td>${count}</td><td>${money(value)}</td><td>${money(value * 12)}</td></tr>`;
    }).join("")}</tbody></table>
        </section><div class="insight-card" style="margin-top:16px"><span class="insight-label">${icon("sparkles")} SPENDWISE INSIGHT</span><p>Your largest monthly equivalent is <strong>${escapeHtml(mostExpensive?.name || "—")}</strong> at ${money(monthlyCost(mostExpensive || { amount: 0, cycle: "Monthly" }))} per month. Review plans you no longer use to keep your recurring spend intentional. This is a simple observation from ${state.authUser ? "your current subscriptions" : "the demo data"}, not an automated recommendation.</p></div>`;
}

function financialAssistantPage() {
    if (!state.authUser) {
        return `${heading("Money assistant", "Ask about your real subscription records and spending.")}<section class="card panel"><h2 class="section-title">Sign in to use your financial assistant</h2><p class="helper-text">Your account data is never shared with the browser's AI code; assistant requests are handled by the authenticated backend.</p><button class="button button-primary" data-action="navigate" data-route="login">Sign in ${icon("arrow")}</button></section>`;
    }
    if (state.assistantLoading) {
        return `${heading("Your money, with more clarity", "Personalized summaries and review suggestions from your account records.")}<div class="empty-state"><strong>Preparing your financial overview</strong>Loading only your account's subscription and payment data.</div>`;
    }
    if (state.assistantError || !state.assistantData) {
        return `${heading("Your money, with more clarity", "Personalized summaries and review suggestions from your account records.")}<div class="form-message" role="alert">${escapeHtml(state.assistantError || "Financial insights are unavailable.")} <button class="text-button" data-action="reload-assistant">Try again</button></div>`;
    }
    const data = state.assistantData;
    const metrics = data.spendingSummary;
    const recentTrend = data.sixMonthSpendingTrend;
    const currencySelect = data.availableCurrencies.length > 1
        ? `<label class="currency-picker"><span>Currency</span><select data-action="assistant-currency" aria-label="Assistant currency">${data.availableCurrencies.map((currency) => `<option ${currency === data.currency ? "selected" : ""}>${currency}</option>`).join("")}</select></label>`
        : "";
    const messages = state.assistantMessages.length
        ? state.assistantMessages.map((message) => `<article class="assistant-message assistant-message-${message.role.toLowerCase()}"><span class="assistant-message-label">${message.role === "USER" ? "YOU" : message.source === "AI" ? "SPENDWISE AI" : message.source === "ERROR" ? "NOTICE" : "SPENDWISE · VERIFIED DATA"}</span><p>${escapeHtml(message.content).replace(/\n/g, "<br>")}</p></article>`).join("")
        : `<div class="assistant-welcome"><span class="stat-icon">${icon("sparkles")}</span><strong>Ask about your subscriptions</strong><p>Get answers grounded in your current records. Try a question below or ask your own.</p></div>`;
    const quickQuestions = [
        "How much am I spending each month?",
        "Which renewals are coming up?",
        "What does my six-month spending trend show?",
        "Which subscriptions should I review?"
    ];
    return `${heading("Your money, with more clarity", "Ask about spending, renewals, savings, trends, and plans worth reviewing.", currencySelect)}
        <div class="assistant-status ${data.aiAvailable ? "assistant-status-ai" : ""}"><span></span>${data.aiAvailable ? `AI responses enabled · account summary scoped to ${escapeHtml(data.currency)}` : `AI provider not configured · answers use verified account data in ${escapeHtml(data.currency)}`}</div>
        <section class="grid assistant-overview">
            <article class="card panel"><div class="panel-heading"><div><h2>Spending summary</h2><p>Active plans in ${escapeHtml(data.currency)}</p></div></div><div class="assistant-metric">${money(Number(metrics.monthlyRecurringExpenditure), data.currency)}<small>monthly recurring</small></div><div class="assistant-secondary-metric">${money(Number(metrics.yearlyProjectedExpenditure), data.currency)} projected annual expenditure</div></article>
            <article class="card panel"><div class="panel-heading"><div><h2>Upcoming renewals</h2><p>Next 30 days · same currency</p></div></div><div class="assistant-metric">${metrics.upcomingRenewalCount}<small>renewals</small></div><div class="assistant-secondary-metric">${data.upcomingRenewals.length ? `${escapeHtml(data.upcomingRenewals[0].name)} next on ${formatDate(data.upcomingRenewals[0].billingDate, { month: "short", day: "numeric" })}` : "No recorded renewals soon"}</div></article>
            <article class="card panel"><div class="panel-heading"><div><h2>Cancelled-plan savings</h2><p>Estimated from listed fees</p></div></div><div class="assistant-metric">${money(Number(metrics.estimatedMonthlySavings), data.currency)}<small>per month</small></div><div class="assistant-secondary-metric">${money(Number(metrics.estimatedYearlySavings), data.currency)} annualized · no plans were changed</div></article>
            <article class="card panel"><div class="panel-heading"><div><h2>Recorded-payment forecast</h2><p>Recent successful payments only</p></div></div><div class="assistant-metric">${money(Number(data.forecast.projectedNextMonthRecordedSpend), data.currency)}<small>next month</small></div><div class="assistant-secondary-metric">${money(Number(data.forecast.projectedNextSixMonthsRecordedSpend), data.currency)} over six months · ${escapeHtml(data.forecast.basis)}</div></article>
        </section>
        <section class="grid assistant-content">
            <div class="assistant-column">
                <article class="card panel"><div class="panel-heading"><div><h2>Personalized insights</h2><p>Computed from your saved records, kept separate by currency</p></div></div><div class="assistant-insight-list">${data.insights.map((item) => `<div class="assistant-insight"><span class="insight-kind">${escapeHtml(item.kind)}</span><div><strong>${escapeHtml(item.title)}</strong><p>${escapeHtml(item.detail)}</p></div></div>`).join("")}</div></article>
                <article class="card panel"><div class="panel-heading"><div><h2>Subscriptions to review</h2><p>Informational only · no edits or cancellations are performed</p></div></div><div class="assistant-recommendations">${data.savingsRecommendations.length ? data.savingsRecommendations.map((item) => `<div class="assistant-recommendation"><strong>${escapeHtml(item.title)}</strong><p>${escapeHtml(item.detail)}</p><small>${escapeHtml(item.subscriptionNames.join(" · "))}</small><button class="text-button" data-action="navigate" data-route="subscriptions">Review subscriptions ${icon("arrow")}</button></div>`).join("") : `<div class="empty-state">No review suggestions based on the records available.</div>`}</div></article>
                <article class="card panel"><div class="panel-heading"><div><h2>Potential duplicate or similar plans</h2><p>Names and providers are matched within ${escapeHtml(data.currency)}; suggestions need your review.</p></div></div><div class="assistant-recommendations">${data.similarSubscriptions.length ? data.similarSubscriptions.map((item) => `<div class="assistant-recommendation"><strong>${escapeHtml(item.title)}</strong><p>${escapeHtml(item.detail)}</p><small>${escapeHtml(item.subscriptionNames.join(" · "))}</small></div>`).join("") : `<div class="empty-state">No obvious similar active plans found in this currency.</div>`}</div></article>
            </div>
            <div class="assistant-column">
                <article class="card panel"><div class="panel-heading"><div><h2>Six-month spending trend</h2><p>Successful recorded payments · ${escapeHtml(data.currency)}</p></div></div>
                    ${recentTrend.some((item) => Number(item.amount) > 0) ? `<div class="assistant-trend-list">${recentTrend.map((item) => `<div class="assistant-trend-row"><span>${formatDate(`${item.month}-01`, { month: "short", year: "numeric" })}</span><div><i style="width:${Math.max(3, Math.min(100, Number(item.amount) / Math.max(...recentTrend.map((trend) => Number(trend.amount)), 1) * 100))}%"></i></div><strong>${money(Number(item.amount), data.currency)}</strong></div>`).join("")}</div>` : `<div class="empty-state">No successful payment history is recorded for this currency.</div>`}
                    <p class="helper-text">Payment history is distinct from your recurring subscription projections.</p>
                </article>
                <article class="card panel assistant-chat-panel"><div class="panel-heading"><div><h2>Ask SpendWise</h2><p>Questions use only the selected currency and your account records.</p></div></div>
                    <div class="assistant-chat-log" aria-live="polite">${messages}${state.assistantSending ? `<article class="assistant-message assistant-message-assistant"><span class="assistant-message-label">SPENDWISE</span><p>Checking your account summary…</p></article>` : ""}</div>
                    ${!state.assistantMessages.length ? `<div class="assistant-quick-prompts">${quickQuestions.map((question) => `<button class="button button-small" data-action="assistant-prompt" data-question="${escapeHtml(question)}">${escapeHtml(question)}</button>`).join("")}</div>` : ""}
                    <form class="assistant-chat-form" data-form="assistant-chat"><textarea class="input" id="assistant-question" name="question" maxlength="1000" rows="2" placeholder="Ask about your spending, renewals, savings…" required ${state.assistantSending ? "disabled" : ""}></textarea><button class="button button-primary" type="submit" ${state.assistantSending ? "disabled" : ""}>${state.assistantSending ? "Thinking…" : "Ask"} ${icon("arrow")}</button></form>
                    <p class="helper-text">Suggestions are informational, not financial advice. The assistant cannot modify or cancel subscriptions.</p>
                </article>
            </div>
        </section>`;
}

function notificationsPage() {
    if (state.authUser) {
        if (state.notificationsLoading) {
            return `${heading("Notifications", "A quiet place to keep up with your subscriptions.")}<div class="empty-state"><strong>Loading notifications</strong>Checking your account reminders.</div>`;
        }
        if (state.notificationsError) {
            return `${heading("Notifications", "A quiet place to keep up with your subscriptions.")}<div class="form-message" role="alert">${escapeHtml(state.notificationsError)} <button class="text-button" data-action="reload-notifications">Try again</button></div>`;
        }
        const rows = state.notifications;
        const groups = [...new Set(rows.map((item) => {
            const date = new Date(item.createdAt);
            return date.toDateString() === new Date().toDateString() ? "Today"
                : date.toDateString() === new Date(Date.now() - 86400000).toDateString() ? "Yesterday" : "Earlier";
        }))];
        return `<div class="notifications-layout">${heading("Notifications", "A quiet place to keep up with your subscriptions.", `<button class="button" data-action="mark-read">${icon("check")} Mark all as read</button>`)}
            <section class="card panel" style="padding:5px 16px">${rows.length ? groups.map((group) => `<div class="notification-group">${group}</div>${rows.filter((item) => {
                const date = new Date(item.createdAt);
                return (date.toDateString() === new Date().toDateString() ? "Today"
                    : date.toDateString() === new Date(Date.now() - 86400000).toDateString() ? "Yesterday" : "Earlier") === group;
            }).map((item) => `<article class="notification-row ${item.read ? "" : "unread"}"><span class="notification-icon">${icon(item.type === "FREE_TRIAL_EXPIRING" ? "clock" : "bell")}</span><div class="notification-copy"><strong>${escapeHtml(item.title)}</strong><br>${escapeHtml(item.message || "")}<small>${formatDate(item.createdAt.slice(0, 10), { month: "short", day: "numeric", year: "numeric" })}</small></div>${item.read ? "" : `<button class="text-button" data-action="mark-notification-read" data-id="${item.id}">Mark read</button><i class="unread-dot"></i>`}</article>`).join("")}`).join("") : `<div class="empty-state">No notifications yet. Trial expiration reminders will appear here.</div>`}</section></div>`;
    }
    const rows = [
        { group: "Today", title: "Netflix renews in 2 days", text: "Your Standard plan is scheduled to renew. Make sure your payment method is up to date.", time: "2 hours ago", amount: "$15.49", icon: "calendar", unread: true },
        { group: "Today", title: "Spotify payment confirmed", text: "Your Premium Individual subscription was renewed successfully.", time: "5 hours ago", amount: "$10.99", icon: "check", unread: true },
        { group: "Yesterday", title: "Monthly spending is looking steady", text: "Your subscription total is on track with last month.", time: "Yesterday", icon: "chart", unread: true },
        { group: "Earlier", title: "Figma annual renewal coming up", text: "Your Professional plan renews soon. Review your plan details before the renewal date.", time: "3 days ago", amount: "$144.00", icon: "clock", unread: false },
        { group: "Earlier", title: "Welcome to SpendWise", text: "Your subscription overview is ready. Add a service to personalize your dashboard.", time: "1 week ago", icon: "sparkles", unread: false }
    ];
    const groups = [...new Set(rows.map((item) => item.group))];
    return `<div class="notifications-layout">${heading("Notifications", "A quiet place to keep up with your subscriptions.", `<button class="button" data-action="mark-read">${icon("check")} Mark all as read</button>`)}
        <section class="card panel" style="padding:5px 16px">${groups.map((group) => `<div class="notification-group">${group}</div>${rows.filter((item) => item.group === group).map((item) => `<article class="notification-row ${item.unread && state.unread ? "unread" : ""}"><span class="notification-icon">${icon(item.icon)}</span><div class="notification-copy"><strong>${item.title}</strong><br>${item.text}<small>${item.time}</small></div>${item.amount ? `<span style="color:#cdd1dd;font-size:10px">${item.amount}</span>` : ""}${item.unread && state.unread ? '<i class="unread-dot"></i>' : ""}</article>`).join("")}`).join("")}</section></div>`;
}

function cancellationPage() {
    const active = activeSubscriptions();
    return `${heading("Make confident choices", "A little clarity before you decide what stays.", `<span class="demo-pill">NO ACCOUNTS CONNECTED</span>`)}
        <section class="cancel-hero"><h2>Know what to check before you cancel.</h2><p>SpendWise doesn't contact providers or cancel subscriptions for you. Use this checklist to prepare, then manage cancellation directly with the service.</p><button class="button button-primary" data-action="scroll-checklist">${icon("check")} View cancellation checklist</button></section>
        <section class="grid cancel-layout">
            <article class="card panel" id="cancel-checklist"><div class="panel-heading"><div><h2>Before you cancel</h2><p>A quick checklist to avoid surprises</p></div></div>
                <ul class="checklist"><li><span class="checkmark">${icon("check")}</span><span>Check your renewal date and cancel before the next billing cycle starts.</span></li><li><span class="checkmark">${icon("check")}</span><span>Review the provider's cancellation and refund policy on its official website.</span></li><li><span class="checkmark">${icon("check")}</span><span>Save or export anything you may lose access to after cancellation.</span></li><li><span class="checkmark">${icon("check")}</span><span>Confirm cancellation with the provider and keep their confirmation email.</span></li><li><span class="checkmark">${icon("check")}</span><span>Update your subscription status in SpendWise yourself after you've cancelled.</span></li></ul>
                <div class="warning-box">SpendWise is a tracking tool only. We don't have access to provider accounts, payment details, or cancellation controls.</div>
            </article>
            <article class="card panel"><div class="panel-heading"><div><h2>Review a subscription</h2><p>Choose one of your saved plans before taking action</p></div></div>
                <form class="assistant-form" data-form="cancellation"><div class="field"><label for="cancel-service">Subscription</label><select id="cancel-service" name="service" required>${active.map((item) => `<option value="${item.id}">${item.name} · ${money(item.amount)} / ${item.cycle.toLowerCase()}</option>`).join("") || "<option>No active subscriptions</option>"}</select></div>
                    <div class="field"><label for="cancel-reason">What are you considering?</label><select id="cancel-reason" name="reason"><option>I'm not using it enough</option><option>Looking to reduce spending</option><option>Found an alternative</option><option>Just reviewing my subscriptions</option></select></div>
                    <p class="helper-text">This form doesn't contact a provider or process a cancellation. It only opens the local checklist for your reference.</p>
                    <button class="button button-primary" type="submit">${icon("check")} Open checklist</button></form>
            </article>
        </section>`;
}

const settingsTabs = ["Profile", "Preferences", "Notifications", "Privacy"];
function profilePage() {
    if (state.profileLoading) {
        return `${heading("Your profile", "Personal details for your SpendWise account.")}<section class="card settings-panel"><p>Loading your profile…</p></section>`;
    }
    if (!state.authUser) {
        return `${heading("Your profile", "Sign in to view and update your account profile.")}<section class="card settings-panel"><h2>Sign in required</h2><p>${escapeHtml(state.profileError || "Your account profile is available after you sign in.")}</p><button class="button button-primary" data-action="navigate" data-route="login">Go to login ${icon("arrow")}</button></section>`;
    }
    const user = state.authUser;
    return `${heading("Your profile", "Personal details for your SpendWise account.", `<button class="button" data-action="navigate" data-route="settings">${icon("settings")} Settings</button>`)}
        <form class="card settings-panel" data-form="profile"><div style="display:flex;align-items:center;gap:15px;margin-bottom:24px"><div class="avatar" style="width:54px;height:54px;font-size:15px">${initials(user.fullName)}</div><div><h2 style="margin:0;font:700 15px Manrope,sans-serif">${escapeHtml(user.fullName)}</h2><p style="margin:5px 0 0;color:var(--muted);font-size:10px">SpendWise account</p></div></div>
            <div class="form-grid"><div class="field"><label for="profile-name">Full name</label><input id="profile-name" name="fullName" class="input" maxlength="200" value="${escapeHtml(user.fullName)}" required></div><div class="field"><label for="profile-email">Email address</label><input id="profile-email" class="input" type="email" value="${escapeHtml(user.email)}" readonly><span class="helper-text">Email changes require verification and aren't available here.</span></div><div class="field"><label for="profile-currency">Default currency</label><select id="profile-currency" name="defaultCurrency">${["USD", "INR", "EUR", "GBP", "CAD", "AUD"].map((currency) => `<option ${user.defaultCurrency === currency ? "selected" : ""}>${currency}</option>`).join("")}</select></div><div class="field"><label for="profile-timezone">Timezone</label><input id="profile-timezone" name="timezone" class="input" maxlength="64" value="${escapeHtml(user.timezone)}" required></div></div>
            <div class="settings-save"><button type="submit" class="button button-primary">Save profile</button></div>
        </form>`;
}

function settingsPage() {
    const content = state.settingsTab === "Profile"
        ? `<div class="insight-card"><span class="insight-label">ACCOUNT PROFILE</span><p>Your name, registered email, currency, and timezone are managed in your account profile.</p></div><div style="margin-top:15px"><button class="button button-primary" data-action="navigate" data-route="profile">Open profile ${icon("arrow")}</button></div>`
        : state.settingsTab === "Preferences"
            ? `<div class="field" style="max-width:300px"><label for="week-start">Week starts on</label><select id="week-start"><option>Sunday</option><option>Monday</option></select></div><div class="toggle-row"><div class="toggle-copy"><strong>Compact dashboard cards</strong><small>Use a denser layout for your overview.</small></div><label class="switch"><input type="checkbox"><span></span></label></div>`
            : state.settingsTab === "Notifications"
                ? ["Renewal reminders", "Payment updates", "Monthly spending summary"].map((item, index) => `<div class="toggle-row"><div class="toggle-copy"><strong>${item}</strong><small>${index === 0 ? "Get a heads-up before a renewal date." : index === 1 ? "Stay informed about subscription payment activity." : "A monthly recap of your recurring spend."}</small></div><label class="switch"><input type="checkbox" ${index < 2 ? "checked" : ""}><span></span></label></div>`).join("")
                : `<div class="toggle-row"><div class="toggle-copy"><strong>Account data</strong><small>Authentication, profile, and subscription records are stored by the SpendWise backend.</small></div><span class="status status-active">CONNECTED</span></div><div class="warning-box">SpendWise uses the subscription and payment records you enter. No payment providers or external accounts are connected.</div>`;
    return `${heading("Settings", "Tune your SpendWise experience.", "")}
        <div class="grid settings-layout"><nav class="settings-tabs" aria-label="Settings sections">${settingsTabs.map((tab) => `<button class="settings-tab ${tab === state.settingsTab ? "active" : ""}" data-action="settings-tab" data-tab="${tab}">${tab}</button>`).join("")}</nav>
        <section class="card settings-panel"><h2>${state.settingsTab}</h2><p>${state.settingsTab === "Profile" ? "Manage the details associated with your profile." : `Manage your ${state.settingsTab.toLowerCase()} preferences.`}</p>${content}${state.settingsTab === "Profile" ? "" : `<div class="settings-save"><button class="button button-primary" data-action="save-local-settings">Save changes</button></div>`}</section></div>`;
}

function landingPage() {
    return `<main class="public-shell"><nav class="public-nav">${brand()}<div class="public-links"><a href="#features">Features</a><button class="button button-small" data-action="navigate" data-route="login">Log in</button><button class="button button-primary button-small" data-action="navigate" data-route="register">Get started ${icon("arrow")}</button></div></nav>
        <section class="landing-hero"><span class="hero-chip"><span></span> A calmer way to manage recurring spend</span>
            <h1>Subscriptions, <span class="gradient-text">under control.</span></h1>
            <p>One clear view of what you pay for, when it renews, and where your money goes. Make space for the subscriptions you actually love.</p>
            <div class="hero-actions"><button class="button button-primary" data-action="navigate" data-route="register">Get started for free ${icon("arrow")}</button><button class="button" data-action="navigate" data-route="dashboard">Explore the demo</button></div>
            <div class="hero-proof"><span class="proof-avatars"><span>J</span><span>A</span><span>M</span><span>K</span></span> A simple demo built around your subscriptions</div>
            <div class="hero-preview"><div class="preview-top"><span class="preview-dots"><i></i><i></i><i></i></span><span>spendwise.app / overview</span><span>⋯</span></div>
                <div class="preview-body"><aside class="preview-side">${brand()}<div class="preview-nav active"></div><div class="preview-nav"></div><div class="preview-nav"></div><div class="preview-nav"></div></aside>
                    <div class="preview-main"><div class="preview-heading"><strong>Your overview</strong><span style="font-size:8px;color:#858da1">This month</span></div>
                        <div class="preview-mini-stats"><div class="preview-stat"><small>Monthly spend</small><strong>$184.32</strong></div><div class="preview-stat"><small>Annual projection</small><strong>$2,211</strong></div><div class="preview-stat"><small>Subscriptions</small><strong>08</strong></div></div>
                        <div class="preview-chart"><svg viewBox="0 0 500 100" preserveAspectRatio="none" aria-hidden="true"><defs><linearGradient id="preview-fill" x1="0" x2="0" y1="0" y2="1"><stop offset="0" stop-color="#9479ff" stop-opacity=".3"/><stop offset="1" stop-color="#9479ff" stop-opacity="0"/></linearGradient></defs><path d="M0 74 C35 69 44 53 83 59 S130 51 164 57 S210 33 248 46 S291 42 330 48 S377 24 415 35 S464 18 500 20 L500 100 L0 100Z" fill="url(#preview-fill)"/><path d="M0 74 C35 69 44 53 83 59 S130 51 164 57 S210 33 248 46 S291 42 330 48 S377 24 415 35 S464 18 500 20" fill="none" stroke="#a58dff" stroke-width="2"/></svg></div>
                    </div></div></div>
        </section>
        <section class="feature-section" id="features"><span class="eyebrow">THE CLARITY YOU NEED</span><h2>Less mental math. More peace of mind.</h2><p>A thoughtful overview of all the little charges that add up.</p>
            <div class="feature-grid"><article class="feature-card"><span class="stat-icon">${icon("layers")}</span><h3>Everything in one view</h3><p>Keep a clear, organized list of your subscriptions, billing cycles, and upcoming renewals.</p></article><article class="feature-card"><span class="stat-icon">${icon("chart")}</span><h3>See the bigger picture</h3><p>Understand your monthly and annual commitments with easy-to-read spending insights.</p></article><article class="feature-card"><span class="stat-icon">${icon("calendar")}</span><h3>Know what's coming</h3><p>Plan ahead with a renewal calendar and timely reminders for upcoming payments.</p></article></div>
        </section><footer class="public-footer">SpendWise · Subscription dashboards use sample data. No payment providers or external accounts are connected.</footer></main>`;
}

function authPage(type) {
    const isRegister = type === "register";
    return `<main class="auth-wrap"><section class="auth-card">${brand()}<h1>${isRegister ? "Create your account" : "Welcome back"}</h1><p class="auth-subtitle">${isRegister ? "Start seeing your subscriptions clearly." : "Sign in to your SpendWise workspace."}</p>
        <form class="auth-form" data-form="auth" data-mode="${type}">${isRegister ? `<div class="field"><label for="auth-name">Your name</label><input class="input" id="auth-name" name="name" autocomplete="name" maxlength="200" placeholder="Jordan Davis" required></div>` : ""}
            <div class="field"><label for="auth-email">Email address</label><input class="input" id="auth-email" name="email" type="email" autocomplete="email" placeholder="you@example.com" required></div>
            <div class="field"><label for="auth-password">Password</label><input class="input" id="auth-password" name="password" type="password" autocomplete="${isRegister ? "new-password" : "current-password"}" minlength="12" maxlength="72" placeholder="${isRegister ? "At least 12 characters" : "Your password"}" required>${isRegister ? '<span class="helper-text">Use at least 12 characters (maximum 72 UTF-8 bytes).</span>' : ""}</div>
            ${isRegister ? `<label class="helper-text" style="display:flex;align-items:flex-start;gap:8px"><input type="checkbox" required style="margin:1px 0 0"> I agree to the terms and privacy notice.</label>` : ""}
            <button type="submit" class="button button-primary">${isRegister ? "Create account" : "Continue"} ${icon("arrow")}</button></form>
        <p class="auth-foot">${isRegister ? "Already have an account?" : "New to SpendWise?"} <button data-action="navigate" data-route="${isRegister ? "login" : "register"}">${isRegister ? "Log in" : "Create an account"}</button></p>
        <button class="auth-back" data-action="navigate" data-route="landing">← Back to SpendWise</button>
        </section></main>`;
}

function render() {
    chartInstances.forEach((chart) => chart.destroy());
    chartInstances = [];
    const app = document.getElementById("app");
    if (state.route === "landing") {
        app.innerHTML = landingPage();
        return;
    }
    if (state.route === "login" || state.route === "register") {
        app.innerHTML = authPage(state.route);
        return;
    }
    const pages = {
        dashboard: dashboardPage,
        subscriptions: subscriptionsPage,
        trials: freeTrialsPage,
        calendar: calendarPage,
        analytics: analyticsPage,
        assistant: financialAssistantPage,
        notifications: notificationsPage,
        cancellation: cancellationPage,
        profile: profilePage,
        settings: settingsPage
    };
    app.innerHTML = `<div class="app-shell">${sidebar()}<div class="main-area">${topbar()}<main class="content" id="page-content">${(pages[state.route] || dashboardPage)()}</main></div></div>`;
    if (state.route === "subscriptions") updateSubscriptionGrid();
    if (state.route === "dashboard" || state.route === "analytics") requestAnimationFrame(renderCharts);
    if (state.route === "profile" && !state.authUser && !state.profileLoading) loadProfile();
}

function drawSubscriptionChart(canvasId, items) {
    const canvas = document.getElementById(canvasId);
    if (!canvas || !window.Chart) return;
    const currency = state.authUser?.defaultCurrency || "USD";
    const selected = items
        .filter((item) => !state.authUser || item.currency === currency)
        .sort((a, b) => monthlyCost(b) - monthlyCost(a))
        .slice(0, 8);
    const labels = selected.length ? selected.map((item) => item.name) : ["No active plans"];
    const values = selected.length ? selected.map(monthlyCost) : [0];
    chartInstances.push(new Chart(canvas.getContext("2d"), {
        type: "bar",
        data: { labels, datasets: [{ data: values, backgroundColor: "rgba(145,119,255,.78)", hoverBackgroundColor: "#b3a0ff", borderRadius: 5, maxBarThickness: 38 }] },
        options: {
            maintainAspectRatio: false,
            plugins: { legend: { display: false }, tooltip: { backgroundColor: "#202335", titleColor: "#f3f4fb", bodyColor: "#d3d6e2", padding: 10, displayColors: false, callbacks: { label: (context) => money(context.parsed.y, currency) } } },
            scales: {
                x: { grid: { display: false }, border: { display: false }, ticks: { color: "#737b90", font: { size: 9 }, maxRotation: 45, minRotation: 0 } },
                y: { beginAtZero: true, border: { display: false, dash: [3, 5] }, grid: { color: "rgba(168,177,205,.08)" }, ticks: { color: "#737b90", font: { size: 9 }, callback: (value) => money(value, currency) } }
            }
        }
    }));
}

function drawMonthlySpendingChart(canvasId, items, currency) {
    const canvas = document.getElementById(canvasId);
    if (!canvas || !window.Chart || !items.length) return;
    chartInstances.push(new Chart(canvas.getContext("2d"), {
        type: "bar",
        data: {
            labels: items.map((item) => item.name),
            datasets: [{
                data: items.map((item) => Number(item.monthlyEquivalent)),
                backgroundColor: items.map((item) => categoryColors[item.category] || categoryColors.Other),
                borderRadius: 5,
                maxBarThickness: 36
            }]
        },
        options: chartOptions(currency, (context) => money(context.parsed.y, currency))
    }));
}

function drawSpendingTrend(canvasId, trends, currency) {
    const canvas = document.getElementById(canvasId);
    if (!canvas || !window.Chart || !trends.length) return;
    const context = canvas.getContext("2d");
    const gradient = context.createLinearGradient(0, 0, 0, 230);
    gradient.addColorStop(0, "rgba(145,119,255,.25)");
    gradient.addColorStop(1, "rgba(145,119,255,0)");
    chartInstances.push(new Chart(context, {
        type: "line",
        data: {
            labels: trends.map((item) => new Intl.DateTimeFormat("en-US", { month: "short", year: "2-digit" })
                .format(new Date(`${item.month}-01T12:00:00`))),
            datasets: [{
                data: trends.map((item) => Number(item.amount)),
                borderColor: "#9b82ff",
                backgroundColor: gradient,
                fill: true,
                tension: .35,
                borderWidth: 2,
                pointRadius: 3,
                pointBackgroundColor: "#b3a0ff"
            }]
        },
        options: chartOptions(currency, (context) => money(context.parsed.y, currency))
    }));
}

function drawCategoryComparisonChart(canvasId, categories, currency) {
    const canvas = document.getElementById(canvasId);
    if (!canvas || !window.Chart || !categories.length) return;
    chartInstances.push(new Chart(canvas.getContext("2d"), {
        type: "bar",
        data: {
            labels: categories.map((item) => item.category),
            datasets: [{
                data: categories.map((item) => Number(item.monthlyEquivalent)),
                backgroundColor: categories.map((item) => categoryColors[item.category] || categoryColors.Other),
                borderRadius: 5,
                maxBarThickness: 42
            }]
        },
        options: chartOptions(currency, (context) => money(context.parsed.y, currency))
    }));
}

function drawCostComparisonChart(canvasId, metrics, currency) {
    const canvas = document.getElementById(canvasId);
    if (!canvas || !window.Chart) return;
    chartInstances.push(new Chart(canvas.getContext("2d"), {
        type: "bar",
        data: {
            labels: ["Monthly recurring", "Yearly projection"],
            datasets: [{
                data: [
                    Number(metrics.monthlyRecurringExpenditure),
                    Number(metrics.yearlyProjectedExpenditure)
                ],
                backgroundColor: ["#70a7ff", "#9177ff"],
                borderRadius: 5,
                maxBarThickness: 58
            }]
        },
        options: chartOptions(currency, (context) => money(context.parsed.y, currency))
    }));
}

function chartOptions(currency, labelFormatter) {
    return {
        maintainAspectRatio: false,
        plugins: {
            legend: { display: false },
            tooltip: {
                backgroundColor: "#202335",
                titleColor: "#f3f4fb",
                bodyColor: "#d3d6e2",
                padding: 10,
                displayColors: false,
                callbacks: { label: labelFormatter }
            }
        },
        scales: {
            x: {
                grid: { display: false },
                border: { display: false },
                ticks: { color: "#858da1", font: { size: 10 }, maxRotation: 35, minRotation: 0 }
            },
            y: {
                beginAtZero: true,
                border: { display: false },
                grid: { color: "rgba(168,177,205,.08)" },
                ticks: {
                    color: "#737b90",
                    font: { size: 9 },
                    callback: (value) => money(value, currency)
                }
            }
        }
    };
}

function drawDoughnut(canvasId, totals, colors = null, labelFormatter = (context) => money(context.parsed)) {
    const canvas = document.getElementById(canvasId);
    if (!canvas || !window.Chart) return;
    chartInstances.push(new Chart(canvas.getContext("2d"), {
        type: "doughnut",
        data: {
            labels: totals.map(([name]) => name),
            datasets: [{
                data: totals.map(([, value]) => value),
                backgroundColor: colors || totals.map(([name]) => categoryColors[name] || categoryColors.Other),
                borderWidth: 0,
                hoverOffset: 5,
                spacing: 3,
                borderRadius: 5
            }]
        },
        options: { maintainAspectRatio: false, cutout: "76%", plugins: { legend: { display: false }, tooltip: { backgroundColor: "#202335", titleColor: "#f3f4fb", bodyColor: "#d3d6e2", padding: 9, callbacks: { label: labelFormatter } } } }
    }));
}

function renderCharts() {
    if (state.route === "dashboard") {
        if (state.authUser && state.dashboardData) {
            const currency = reportingCurrency(state.dashboardData);
            const spending = state.dashboardData.monthlySpending.filter((item) => item.currency === currency);
            drawMonthlySpendingChart("spending-chart", spending, currency);
            const categories = state.dashboardData.categorySpending.filter((item) => item.currency === currency);
            const totals = categories.map((item) => [item.category, Number(item.monthlyEquivalent)]);
            drawDoughnut("category-chart", totals, null, (context) => money(context.parsed, currency));
            const legend = document.getElementById("category-legend");
            if (legend) legend.innerHTML = legendRows(totals);
        } else if (!state.authUser) {
            drawSubscriptionChart("spending-chart", activeSubscriptions());
            const totals = categoryTotals();
            drawDoughnut("category-chart", totals);
            const legend = document.getElementById("category-legend");
            if (legend) legend.innerHTML = legendRows(totals);
        }
    }
    if (state.route === "analytics") {
        if (state.authUser && state.analyticsData) {
            const currency = reportingCurrency(state.analyticsData);
            const metrics = currencyMetrics(state.analyticsData, currency);
            const trends = state.analyticsData.spendingTrends
                .filter((item) => item.currency === currency)
                .sort((a, b) => a.month.localeCompare(b.month));
            const categories = state.analyticsData.categoryComparison
                .filter((item) => item.currency === currency);
            const statuses = state.analyticsData.statusDistribution
                .filter((item) => item.currency === currency);
            if (trends.length) drawSpendingTrend("spending-trend-chart", trends, currency);
            if (categories.length) drawCategoryComparisonChart("category-comparison-chart", categories, currency);
            if (statuses.length) drawDoughnut(
                "status-distribution-chart",
                statuses.map((item) => [item.status, Number(item.count)]),
                ["#64d9a1", "#f2bf70", "#ff7b88", "#70a7ff"],
                (context) => `${context.label}: ${context.parsed}`);
            if (metrics.activeSubscriptions > 0) drawCostComparisonChart("cost-comparison-chart", metrics, currency);
        } else if (!state.authUser) {
            drawSubscriptionChart("analytics-chart", activeSubscriptions());
            drawDoughnut("analytics-category-chart", categoryTotals());
        }
    }
}

function showToast(message) {
    const root = document.getElementById("toast-root");
    root.innerHTML = `<div class="toast">${icon("check")}<span>${escapeHtml(message)}</span></div>`;
    window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(() => { root.innerHTML = ""; }, 3200);
}

function openSubscriptionModal(item = null) {
    const root = document.getElementById("modal-root");
    const editing = Boolean(item);
    const field = (label, name, value, type = "text", required = false, extra = "") => `<div class="field"><label for="sub-${name}">${label}</label><input class="input" id="sub-${name}" name="${name}" type="${type}" value="${escapeHtml(value ?? "")}" ${type === "number" ? 'min="0.0001" step="0.0001"' : ""} ${required ? "required" : ""} ${extra}></div>`;
    const categories = state.categories;
    if (!categories.length) {
        showToast("Create a category before adding a subscription.");
        void createCategory(true);
        return;
    }
    root.innerHTML = `<div class="modal-backdrop" data-action="close-modal"><section class="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title">
        <form data-form="subscription" data-id="${item?.id || ""}"><header class="modal-header"><div><h2 id="modal-title">${editing ? "Edit subscription" : "Add a subscription"}</h2><p>Subscription details are saved to your account.</p></div><button class="icon-button" type="button" aria-label="Close dialog" data-action="close-modal">${icon("close")}</button></header>
        <div class="modal-body">
            <div class="form-grid">${field("Subscription name", "name", item?.name || "", "text", true, 'maxlength="120"')}${field("Provider", "provider", item?.provider || "", "text", true, 'maxlength="120"')}</div>
            <div class="field"><label for="sub-description">Description</label><textarea id="sub-description" name="description" maxlength="1000" placeholder="Plan details">${escapeHtml(item?.description || "")}</textarea></div>
            <div class="form-grid">${field("Amount", "amount", item?.amount ?? "", "number", true)}<div class="field"><label for="sub-currency">Currency</label><select id="sub-currency" name="currency">${["USD", "INR", "EUR", "GBP", "CAD", "AUD"].map((currency) => `<option ${item?.currency === currency ? "selected" : ""}>${currency}</option>`).join("")}</select></div></div>
            <div class="form-grid"><div class="field"><label for="sub-billing-cycle">Billing cycle</label><select id="sub-billing-cycle" name="billingCycle">${[["WEEKLY", "Weekly"], ["MONTHLY", "Monthly"], ["QUARTERLY", "Quarterly"], ["YEARLY", "Yearly"]].map(([value, label]) => `<option value="${value}" ${item?.billingCycle === value || item?.cycle === label ? "selected" : ""}>${label}</option>`).join("")}</select></div><div class="field"><label for="sub-category">Category</label><select id="sub-category" name="categoryId" required>${categories.map((category) => `<option value="${category.id}" ${item?.categoryId === category.id ? "selected" : ""}>${escapeHtml(category.name)}</option>`).join("")}</select></div></div>
            <div class="form-grid">${field("Start date", "startDate", item?.startDate || "", "date")}${field("Next billing date", "nextBillingDate", item?.nextBillingDate || item?.renewal || "", "date")}</div>
            <div class="form-grid"><div class="field"><label for="sub-status">Status</label><select id="sub-status" name="status">${["ACTIVE", "PAUSED", "CANCELLED", "EXPIRED"].map((status) => `<option value="${status}" ${item?.status?.toUpperCase() === status ? "selected" : ""}>${status[0]}${status.slice(1).toLowerCase()}</option>`).join("")}</select></div><label class="toggle-row modal-toggle"><span class="toggle-copy"><strong>Auto-renewal</strong><small>Provider is set to renew this plan automatically.</small></span><span class="switch"><input type="checkbox" name="autoRenewal" ${item?.autoRenewal !== false ? "checked" : ""}><span></span></span></label></div>
            ${field("Payment method description (optional)", "paymentMethodDescription", item?.paymentMethodDescription || "", "text", false, 'maxlength="160" placeholder="e.g. Personal Visa ending 1234"')}
            ${field("Cancellation URL (optional)", "cancellationUrl", item?.cancellationUrl || "", "url", false, 'maxlength="500" placeholder="https://provider.com/cancel"')}
            <div class="field"><label for="sub-notes">Notes (optional)</label><textarea id="sub-notes" name="notes" maxlength="2000" placeholder="Private notes">${escapeHtml(item?.notes || "")}</textarea></div>
            <button class="button button-small" type="button" data-action="create-category">${icon("plus")} Add a category</button>
        </div><footer class="modal-footer"><button class="button" type="button" data-action="close-modal">Cancel</button><button class="button button-primary" type="submit">${editing ? "Save changes" : "Add subscription"}</button></footer></form></section></div>`;
    document.getElementById("sub-name").focus();
}

function openFreeTrialModal() {
    if (!state.authUser) {
        state.route = "login";
        render();
        showToast("Sign in to save a free trial.");
        return;
    }
    const linkedIds = new Set(state.trials.map((trial) => trial.subscriptionId));
    const eligible = subscriptions.filter((item) =>
        ["Active", "Paused"].includes(item.status) && !linkedIds.has(item.id));
    if (!eligible.length) {
        showToast("Add a subscription first, or choose one without a trial.");
        return;
    }
    const first = eligible[0];
    document.getElementById("modal-root").innerHTML = `<div class="modal-backdrop" data-action="close-modal"><section class="modal" role="dialog" aria-modal="true" aria-labelledby="trial-modal-title">
        <form data-form="trial"><header class="modal-header"><div><h2 id="trial-modal-title">Add a free trial</h2><p>Track the trial without assuming it automatically converts.</p></div><button class="icon-button" type="button" aria-label="Close dialog" data-action="close-modal">${icon("close")}</button></header>
        <div class="modal-body">
            <div class="field"><label for="trial-subscription">Linked subscription</label><select class="input" id="trial-subscription" name="subscriptionId" required>${eligible.map((item) => `<option value="${item.id}" data-amount="${item.amount}" data-currency="${item.currency}">${escapeHtml(item.name)} · ${escapeHtml(item.provider)}</option>`).join("")}</select></div>
            <div class="form-grid"><div class="field"><label for="trial-start">Start date</label><input class="input" id="trial-start" name="startDate" type="date" max="${offsetDate(0)}" value="${offsetDate(0)}" required></div><div class="field"><label for="trial-end">End date</label><input class="input" id="trial-end" name="endDate" type="date" value="${offsetDate(14)}" required></div></div>
            <div class="field"><label for="trial-price">Expected post-trial price (${escapeHtml(first.currency)})</label><input class="input" id="trial-price" name="expectedPostTrialPrice" type="number" min="0.0001" step="0.0001" value="${first.amount}" required></div>
            <label class="toggle-row modal-toggle"><span class="toggle-copy"><strong>Payment details provided</strong><small>Record whether the provider already has payment details.</small></span><span class="switch"><input type="checkbox" name="paymentDetailsProvided"><span></span></span></label>
            <label class="toggle-row modal-toggle"><span class="toggle-copy"><strong>Auto-renewal after trial</strong><small>This is recorded for conversion; trials never convert automatically.</small></span><span class="switch"><input type="checkbox" name="autoRenewal"><span></span></span></label>
        </div><footer class="modal-footer"><button class="button" type="button" data-action="close-modal">Cancel</button><button class="button button-primary" type="submit">Save free trial</button></footer></form></section></div>`;
}

async function refreshTrialRelatedData() {
    await Promise.all([
        loadTrialData(),
        loadSubscriptionData(),
        loadDashboardData(),
        loadAnalyticsData()
    ]);
}

async function updateTrialStatus(trialId, action) {
    const trial = state.trials.find((item) => item.id === trialId);
    if (!trial) return;
    const verb = action === "convert" ? "convert" : "cancel";
    const confirmation = action === "convert"
        ? `Convert ${trial.subscriptionName} to a paid subscription at ${money(Number(trial.expectedPostTrialPrice), trial.currency)}? This is a manual action; SpendWise will not convert trials automatically.`
        : `Cancel the ${trial.subscriptionName} trial? Its linked subscription will be marked cancelled.`;
    if (!window.confirm(confirmation)) return;
    try {
        await apiRequest(`/api/trials/${encodeURIComponent(trialId)}/${action}`, { method: "POST" });
        await refreshTrialRelatedData();
        showToast(action === "convert" ? "Trial converted to an active subscription." : "Trial cancelled.");
    } catch (error) {
        showToast(error.message || `The trial could not be ${verb}ed.`);
    }
}

function openDeleteConfirmation(item) {
    document.getElementById("modal-root").innerHTML = `<div class="modal-backdrop" data-action="close-modal"><section class="modal confirm-modal" role="alertdialog" aria-modal="true" aria-labelledby="delete-title" aria-describedby="delete-description">
        <header class="modal-header"><div><h2 id="delete-title">Delete ${escapeHtml(item.name)}?</h2><p id="delete-description">This permanently removes the subscription from your account. This cannot be undone.</p></div><button class="icon-button" aria-label="Close dialog" data-action="close-modal">${icon("close")}</button></header>
        <footer class="modal-footer"><button class="button" data-action="close-modal">Keep subscription</button><button class="button button-danger" data-action="confirm-delete" data-id="${item.id}">Delete subscription</button></footer></section></div>`;
}

async function createCategory(openSubscriptionAfter = false) {
    const name = window.prompt("Category name");
    if (!name || !name.trim()) return;
    try {
        const category = await apiRequest("/api/categories", {
            method: "POST",
            body: { name: name.trim(), color: categoryColors.Other }
        });
        state.categories.push(category);
        state.categories.sort((a, b) => a.name.localeCompare(b.name));
        const select = document.getElementById("sub-category");
        if (select) {
            select.add(new Option(category.name, category.id, true, true));
        }
        showToast("Category created.");
        if (openSubscriptionAfter) openSubscriptionModal();
    } catch (error) {
        showToast(error.message || "Category could not be created.");
    }
}

async function deleteSubscription(id) {
    try {
        await apiRequest(`/api/subscriptions/${encodeURIComponent(id)}`, { method: "DELETE" });
        document.getElementById("modal-root").innerHTML = "";
        await refreshAccountData();
        showToast("Subscription deleted.");
    } catch (error) {
        document.getElementById("modal-root").innerHTML = "";
        showToast(error.message || "Subscription could not be deleted.");
    }
}

function handleClick(event) {
    const button = event.target.closest("[data-action]");
    if (!button) return;
    const action = button.dataset.action;
    if (action === "navigate") {
        state.route = button.dataset.route;
        if (state.route === "profile") state.settingsTab = "Profile";
        if (state.route === "profile") state.profileError = "";
        void loadRouteData();
        render();
        window.scrollTo(0, 0);
    } else if (action === "logout") {
        void logoutUser();
    } else if (action === "add-subscription") {
        if (!state.authUser) {
            state.route = "login";
            render();
            showToast("Sign in to save subscriptions to your account.");
            return;
        }
        openSubscriptionModal();
    } else if (action === "add-trial") {
        openFreeTrialModal();
    } else if (action === "reload-trials") {
        void loadTrialData();
    } else if (action === "convert-trial" || action === "cancel-trial") {
        void updateTrialStatus(button.dataset.id, action === "convert-trial" ? "convert" : "cancel");
    } else if (action === "reload-notifications") {
        void loadNotificationData();
    } else if (action === "reload-assistant") {
        void loadAssistantData();
    } else if (action === "assistant-prompt") {
        void askFinancialAssistant(button.dataset.question || "");
    } else if (action === "edit-subscription") {
        const item = subscriptions.find((subscription) => subscription.id === button.dataset.id);
        if (item) openSubscriptionModal(item);
    } else if (action === "delete-subscription") {
        const item = subscriptions.find((subscription) => subscription.id === button.dataset.id);
        if (item) openDeleteConfirmation(item);
    } else if (action === "confirm-delete") {
        void deleteSubscription(button.dataset.id);
    } else if (action === "reload-subscriptions") {
        void loadSubscriptionData();
    } else if (action === "reload-dashboard") {
        void loadDashboardData();
    } else if (action === "reload-analytics") {
        void loadAnalyticsData();
    } else if (action === "create-category") {
        void createCategory();
    } else if (action === "close-modal") {
        if (event.target === button || button.closest(".modal-header")) document.getElementById("modal-root").innerHTML = "";
    } else if (action === "settings-tab") {
        state.settingsTab = button.dataset.tab;
        render();
    } else if (action === "calendar-prev" || action === "calendar-next") {
        state.calendarOffset += action === "calendar-prev" ? -1 : 1;
        render();
    } else if (action === "mark-read") {
        if (state.authUser) {
            void apiRequest("/api/notifications/read-all", { method: "POST" })
                .then(loadNotificationData)
                .catch((error) => showToast(error.message || "Notifications could not be updated."));
        } else {
            state.unread = 0;
            render();
            showToast("All notifications marked as read.");
        }
    } else if (action === "mark-notification-read") {
        void apiRequest(`/api/notifications/${encodeURIComponent(button.dataset.id)}/read`, { method: "PATCH" })
            .then(loadNotificationData)
            .catch((error) => showToast(error.message || "Notification could not be updated."));
    } else if (action === "toast") {
        showToast(button.dataset.message || "This action is not available in the demo.");
    } else if (action === "scroll-checklist") {
        document.getElementById("cancel-checklist")?.scrollIntoView({ behavior: "smooth", block: "start" });
    } else if (action === "save-local-settings") {
        showToast("Settings are for preview only and aren't persisted.");
    }
}

async function handleSubmit(event) {
    const form = event.target;
    if (!(form instanceof HTMLFormElement)) return;
    const type = form.dataset.form;
    if (!type) return;
    event.preventDefault();
    if (type === "subscription") {
        const submitButton = form.querySelector('button[type="submit"]');
        submitButton.disabled = true;
        const data = new FormData(form);
        const id = form.dataset.id;
        const body = {
            name: String(data.get("name")).trim(),
            provider: String(data.get("provider")).trim(),
            description: String(data.get("description") || "").trim() || null,
            categoryId: String(data.get("categoryId")),
            amount: String(data.get("amount")),
            currency: String(data.get("currency")),
            billingCycle: String(data.get("billingCycle")),
            startDate: String(data.get("startDate") || "") || null,
            nextBillingDate: String(data.get("nextBillingDate") || "") || null,
            autoRenewal: data.get("autoRenewal") === "on",
            paymentMethodDescription: String(data.get("paymentMethodDescription") || "").trim() || null,
            cancellationUrl: String(data.get("cancellationUrl") || "").trim() || null,
            notes: String(data.get("notes") || "").trim() || null,
            status: String(data.get("status"))
        };
        try {
            await apiRequest(id ? `/api/subscriptions/${encodeURIComponent(id)}` : "/api/subscriptions", {
                method: id ? "PUT" : "POST",
                body
            });
            document.getElementById("modal-root").innerHTML = "";
            await refreshAccountData();
            showToast(id ? "Subscription updated." : "Subscription added.");
        } catch (error) {
            showFormMessage(form, error.message || "Subscription could not be saved.");
        } finally {
            if (submitButton.isConnected) submitButton.disabled = false;
        }
    } else if (type === "trial") {
        const submitButton = form.querySelector('button[type="submit"]');
        submitButton.disabled = true;
        const values = new FormData(form);
        try {
            await apiRequest("/api/trials", {
                method: "POST",
                body: {
                    subscriptionId: String(values.get("subscriptionId")),
                    startDate: String(values.get("startDate")),
                    endDate: String(values.get("endDate")),
                    paymentDetailsProvided: values.get("paymentDetailsProvided") === "on",
                    expectedPostTrialPrice: String(values.get("expectedPostTrialPrice")),
                    autoRenewal: values.get("autoRenewal") === "on"
                }
            });
            document.getElementById("modal-root").innerHTML = "";
            await refreshTrialRelatedData();
            showToast("Free trial added. Conversion remains a manual choice.");
        } catch (error) {
            showFormMessage(form, error.message || "Free trial could not be saved.");
        } finally {
            if (submitButton.isConnected) submitButton.disabled = false;
        }
    } else if (type === "assistant-chat") {
        const values = new FormData(form);
        const question = String(values.get("question") || "").trim();
        if (question) await askFinancialAssistant(question);
    } else if (type === "auth") {
        const submitButton = form.querySelector('button[type="submit"]');
        submitButton.disabled = true;
        try {
            const values = new FormData(form);
            if (form.dataset.mode === "register") {
                await apiRequest("/api/auth/register", {
                    method: "POST",
                    body: {
                        email: String(values.get("email")).trim(),
                        password: String(values.get("password")),
                        fullName: String(values.get("name")).trim()
                    }
                });
                state.route = "login";
                render();
                const loginEmail = document.getElementById("auth-email");
                if (loginEmail) loginEmail.value = String(values.get("email")).trim();
                const loginForm = document.querySelector('[data-form="auth"]');
                if (loginForm) showFormMessage(loginForm, "Account created. Sign in with your new credentials.");
            } else {
                state.authUser = await apiRequest("/api/auth/login", {
                    method: "POST",
                    body: {
                        email: String(values.get("email")).trim(),
                        password: String(values.get("password"))
                    }
                });
                state.profileError = "";
                state.route = "dashboard";
                await Promise.all([loadDashboardData(), loadNotificationData()]);
                render();
                window.scrollTo(0, 0);
                showToast(`Welcome back, ${state.authUser.fullName}.`);
            }
        } catch (error) {
            showFormMessage(form, error.message || "Authentication failed. Please try again.");
        } finally {
            if (submitButton.isConnected) submitButton.disabled = false;
        }
    } else if (type === "cancellation") {
        document.getElementById("cancel-checklist")?.scrollIntoView({ behavior: "smooth", block: "start" });
        showToast("Review the checklist, then contact the provider directly.");
    } else if (type === "profile") {
        const submitButton = form.querySelector('button[type="submit"]');
        submitButton.disabled = true;
        const values = new FormData(form);
        try {
            state.authUser = await apiRequest("/api/users/me", {
                method: "PATCH",
                body: {
                    fullName: String(values.get("fullName")).trim(),
                    defaultCurrency: String(values.get("defaultCurrency")),
                    timezone: String(values.get("timezone")).trim()
                }
            });
            state.reportingCurrency = "";
            render();
            showToast("Your profile has been updated.");
        } catch (error) {
            showFormMessage(form, error.message || "Your profile could not be updated.");
        } finally {
            if (submitButton.isConnected) submitButton.disabled = false;
        }
    }
}

document.addEventListener("click", handleClick);
document.addEventListener("submit", handleSubmit);
document.addEventListener("input", (event) => {
    if (event.target.matches('[data-action="search-subscriptions"]')) {
        state.search = event.target.value;
        window.clearTimeout(searchTimer);
        searchTimer = window.setTimeout(() => { void loadSubscriptionData(); }, 280);
    }
});
document.addEventListener("change", (event) => {
    if (event.target.matches('[data-action="reporting-currency"]')) {
        state.reportingCurrency = event.target.value;
        render();
    } else if (event.target.matches('[data-action="assistant-currency"]')) {
        state.assistantCurrency = event.target.value;
        void loadAssistantData();
    } else if (event.target.matches('[data-action="filter-category"]')) {
        state.category = event.target.value;
        void loadSubscriptionData();
    } else if (event.target.matches('[data-action="filter-status"]')) {
        state.status = event.target.value;
        void loadSubscriptionData();
    } else if (event.target.matches('[data-action="sort-subscriptions"]')) {
        [state.sortBy, state.sortDirection] = event.target.value.split(":");
        void loadSubscriptionData();
    }
});
document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") document.getElementById("modal-root").innerHTML = "";
    if ((event.key === "Enter" || event.key === " ") && event.target.matches(".sidebar-profile")) {
        state.route = "profile";
        render();
        void initializeSession();
    }
});

render();
