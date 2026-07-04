function showMessage(message, type) {
    console.log('showMessage called:', message, type);
    var toast = document.createElement('div');
    toast.className = 'toast-message ' + (type || 'info');
    toast.innerHTML = message;
    document.body.appendChild(toast);
    console.log('toast added:', toast);
    setTimeout(function() {
        toast.remove();
        console.log('toast removed');
    }, 2500);
}

function showSuccess(msg) {
    showMessage(msg, 'success');
}

function showError(msg) {
    showMessage(msg, 'error');
}

function showWarning(msg) {
    showMessage(msg, 'warning');
}

function getErrorMsg(err, defaultMsg) {
    if (!err) return defaultMsg || '操作失败';
    if (err.response && err.response.data) {
        return err.response.data.message || err.response.data.msg || defaultMsg || '操作失败';
    }
    return err.message || defaultMsg || '操作失败';
}

function handleApiError(err, defaultMsg) {
    showError(getErrorMsg(err, defaultMsg));
}

// ========== 暗色模式：动态注入 style 到 head 末尾 ==========
// 这样保证优先级高于各页面的内联 <style>

var DARK_MODE_CSS = `
/* 页面整体 */
html[data-theme="dark"] body {
    background: #17191f !important;
    color: #e5e7eb !important;
}
html[data-theme="dark"] .content {
    background: #17191f !important;
}

/* 侧边栏 */
html[data-theme="dark"] .sidebar {
    background: #1c1e25 !important;
    color: #e5e7eb !important;
    border-right: 1px solid #2d313e !important;
    box-shadow: 2px 0 10px rgba(0,0,0,0.3) !important;
}
html[data-theme="dark"] .sidebar a {
    color: #d1d5db !important;
    background: transparent !important;
}
html[data-theme="dark"] .sidebar a:hover,
html[data-theme="dark"] .sidebar a.active {
    background: #272a33 !important;
    color: #818cf8 !important;
    border-left-color: #818cf8 !important;
}
html[data-theme="dark"] .sidebar-overlay {
    background: rgba(0,0,0,0.7) !important;
}

/* 所有卡片：welcome-card / stat-card / info-card / card / feature-card / function-card / reminder-card */
html[data-theme="dark"] .card,
html[data-theme="dark"] .welcome-card,
html[data-theme="dark"] .stat-card,
html[data-theme="dark"] .info-card,
html[data-theme="dark"] .feature-card,
html[data-theme="dark"] .function-card,
html[data-theme="dark"] .reader-card,
html[data-theme="dark"] .reminder-card,
html[data-theme="dark"] .card-item,
html[data-theme="dark"] .notice-item,
html[data-theme="dark"] .notice-card,
html[data-theme="dark"] .notification-item,
html[data-theme="dark"] .notification-card,
html[data-theme="dark"] .my-notice-item,
html[data-theme="dark"] .table-wrapper,
html[data-theme="dark"] .modal-content,
html[data-theme="dark"] .book-detail,
html[data-theme="dark"] .book-info,
html[data-theme="dark"] .profile-detail,
html[data-theme="dark"] .login-container,
html[data-theme="dark"] .login-box,
html[data-theme="dark"] .login-card {
    background: #1c1e25 !important;
    border: 1px solid #2d313e !important;
    color: #e5e7eb !important;
    box-shadow: 0 2px 12px rgba(0,0,0,0.3) !important;
}

html[data-theme="dark"] .card:hover,
html[data-theme="dark"] .feature-card:hover,
html[data-theme="dark"] .function-card:hover,
html[data-theme="dark"] .card-item:hover,
html[data-theme="dark"] .reader-card:hover,
html[data-theme="dark"] .stat-card:hover {
    background: #272a33 !important;
    box-shadow: 0 5px 20px rgba(0,0,0,0.4) !important;
}

/* 标题与文字 */
html[data-theme="dark"] h1,
html[data-theme="dark"] h2,
html[data-theme="dark"] h3,
html[data-theme="dark"] h4,
html[data-theme="dark"] h5,
html[data-theme="dark"] h6 {
    color: #ffffff !important;
}
html[data-theme="dark"] p,
html[data-theme="dark"] span,
html[data-theme="dark"] div,
html[data-theme="dark"] li,
html[data-theme="dark"] label,
html[data-theme="dark"] td,
html[data-theme="dark"] .info-label,
html[data-theme="dark"] .text-muted,
html[data-theme="dark"] .subtitle,
html[data-theme="dark"] .label,
html[data-theme="dark"] .author-name,
html[data-theme="dark"] .reminder-item-sub,
html[data-theme="dark"] .empty-reminder,
html[data-theme="dark"] .date,
html[data-theme="dark"] .time {
    color: #d1d5db !important;
}
html[data-theme="dark"] .info-value,
html[data-theme="dark"] .number,
html[data-theme="dark"] .book-name,
html[data-theme="dark"] .reminder-item-title,
html[data-theme="dark"] .notice-title,
html[data-theme="dark"] .notice-item .title,
html[data-theme="dark"] .notice-list .notice-title,
html[data-theme="dark"] .notice-card .title,
html[data-theme="dark"] .system-notice .title {
    color: #ffffff !important;
}
html[data-theme="dark"] .card h1 i,
html[data-theme="dark"] .card h2 i,
html[data-theme="dark"] .card h3 i,
html[data-theme="dark"] .info-card h3 i,
html[data-theme="dark"] .welcome-card i,
html[data-theme="dark"] .feature-card i,
html[data-theme="dark"] .function-card i,
html[data-theme="dark"] .card-item i,
html[data-theme="dark"] .info-row i,
html[data-theme="dark"] .stat-card i {
    color: #818cf8 !important;
}

/* 卡片内标题分隔线 */
html[data-theme="dark"] .info-card h3,
html[data-theme="dark"] .info-row {
    border-bottom-color: #2d313e !important;
}

/* 搜索框 / 输入框 / select */
html[data-theme="dark"] .search-box input,
html[data-theme="dark"] input[type="text"],
html[data-theme="dark"] input[type="number"],
html[data-theme="dark"] input[type="password"],
html[data-theme="dark"] input[type="date"],
html[data-theme="dark"] input[type="email"],
html[data-theme="dark"] select,
html[data-theme="dark"] textarea,
html[data-theme="dark"] .form-group input,
html[data-theme="dark"] .modal-content input,
html[data-theme="dark"] .modal-content select,
html[data-theme="dark"] .pagination input {
    background: #22242b !important;
    color: #ffffff !important;
    border: 1px solid #374151 !important;
}
html[data-theme="dark"] .search-box input:focus,
html[data-theme="dark"] input:focus,
html[data-theme="dark"] select:focus,
html[data-theme="dark"] textarea:focus {
    border-color: #818cf8 !important;
    outline: none !important;
    box-shadow: 0 0 0 3px rgba(129,140,248,0.2) !important;
}
html[data-theme="dark"] .search-box input::placeholder,
html[data-theme="dark"] input::placeholder {
    color: #8b949e !important;
}

/* 表格 */
html[data-theme="dark"] table {
    background: #1c1e25 !important;
    color: #e5e7eb !important;
}
html[data-theme="dark"] th {
    background: #272a33 !important;
    color: #ffffff !important;
    border-bottom: 2px solid #2d313e !important;
}
html[data-theme="dark"] td {
    color: #d1d5db !important;
    border-bottom: 1px solid #2d313e !important;
    background: #1c1e25 !important;
}
html[data-theme="dark"] tr:nth-child(even) td {
    background: #23252c !important;
}
html[data-theme="dark"] tr:hover td {
    background: #272a33 !important;
}

/* 分页控件 */
html[data-theme="dark"] .pagination {
    background: #1c1e25 !important;
    border-top: 1px solid #2d313e !important;
}
html[data-theme="dark"] .pagination button,
html[data-theme="dark"] .pagination .page-item .page-link {
    background: #1c1e25 !important;
    color: #e5e7eb !important;
    border: 1px solid #2d313e !important;
}
html[data-theme="dark"] .pagination button:hover:not(:disabled),
html[data-theme="dark"] .pagination .page-item:not(.disabled):not(.active) .page-link:hover {
    background: #818cf8 !important;
    color: #ffffff !important;
    border-color: #818cf8 !important;
}
html[data-theme="dark"] .pagination button:disabled,
html[data-theme="dark"] .pagination .page-item.disabled .page-link {
    background: #22242b !important;
    color: #6b7280 !important;
    opacity: 0.6 !important;
}
html[data-theme="dark"] .pagination .page-item.active .page-link {
    background: #818cf8 !important;
    color: #ffffff !important;
    border-color: #818cf8 !important;
}
html[data-theme="dark"] .pagination span,
html[data-theme="dark"] .pagination .page-info {
    color: #d1d5db !important;
}

/* 状态徽章 */
html[data-theme="dark"] .status-available {
    background: #34d399 !important;
    color: #17191f !important;
}
html[data-theme="dark"] .status-borrowed {
    background: #f87171 !important;
    color: #17191f !important;
}

/* 借阅提醒 */
html[data-theme="dark"] .reminder-title.overdue {
    background: rgba(248,113,113,0.15) !important;
    color: #f87171 !important;
}
html[data-theme="dark"] .reminder-title.upcoming {
    background: rgba(251,191,36,0.15) !important;
    color: #fbbf24 !important;
}
html[data-theme="dark"] .reminder-title.active {
    background: rgba(129,140,248,0.15) !important;
    color: #818cf8 !important;
}
html[data-theme="dark"] .reminder-item {
    background: #23252c !important;
    border-left-color: #374151 !important;
}
html[data-theme="dark"] .reminder-item.overdue {
    background: rgba(248,113,113,0.08) !important;
    border-left-color: #f87171 !important;
}
html[data-theme="dark"] .reminder-item.upcoming {
    background: rgba(251,191,36,0.08) !important;
    border-left-color: #fbbf24 !important;
}
html[data-theme="dark"] .reminder-item.active {
    background: rgba(129,140,248,0.08) !important;
    border-left-color: #818cf8 !important;
}
html[data-theme="dark"] .tag-overdue {
    background: #f87171 !important;
    color: #17191f !important;
}
html[data-theme="dark"] .tag-upcoming {
    background: #fbbf24 !important;
    color: #17191f !important;
}
html[data-theme="dark"] .tag-active {
    background: #818cf8 !important;
    color: #17191f !important;
}

/* 通知项状态标签 */
html[data-theme="dark"] .notice-item .status,
html[data-theme="dark"] .notice-item .badge,
html[data-theme="dark"] .notice-card .status,
html[data-theme="dark"] .notice-card .badge {
    background: #34d399 !important;
    color: #17191f !important;
}

/* 排行榜 hover */
html[data-theme="dark"] .ranking-item {
    border-bottom: 1px solid #2d313e !important;
    transition: all 0.3s;
}
html[data-theme="dark"] .ranking-item:hover {
    background: #272a33 !important;
    border-radius: 8px;
}

/* 弹窗遮罩 */
html[data-theme="dark"] .modal {
    background: rgba(0,0,0,0.7) !important;
}

/* 按钮图标与图标按钮颜色 */
html[data-theme="dark"] .btn-primary i,
html[data-theme="dark"] .btn-warning i,
html[data-theme="dark"] .btn-success i,
html[data-theme="dark"] .btn-danger i,
html[data-theme="dark"] .btn-secondary i {
    color: #ffffff !important;
}

/* 图书链接颜色 */
html[data-theme="dark"] a,
html[data-theme="dark"] td a,
html[data-theme="dark"] .info-value a,
html[data-theme="dark"] .book-name a {
    color: #818cf8 !important;
}

/* 借阅次数标签 */
html[data-theme="dark"] .ranking-item .borrow-count {
    color: #818cf8 !important;
}

/* 滚动条 */
html[data-theme="dark"]::-webkit-scrollbar-track {
    background: #1a1d24 !important;
}
html[data-theme="dark"]::-webkit-scrollbar-thumb {
    background: #3d4250 !important;
}
html[data-theme="dark"] *::-webkit-scrollbar-track {
    background: #1a1d24 !important;
}
html[data-theme="dark"] *::-webkit-scrollbar-thumb {
    background: #3d4250 !important;
}

/* toast 提示 */
html[data-theme="dark"] .toast-message.success {
    background: #34d399 !important;
    color: #17191f !important;
}
html[data-theme="dark"] .toast-message.error {
    background: #f87171 !important;
    color: #17191f !important;
}
html[data-theme="dark"] .toast-message.warning {
    background: #fbbf24 !important;
    color: #17191f !important;
}
`;

// 注入 / 移除暗黑模式 style 标签
function injectDarkModeStyle() {
    var style = document.getElementById('dark-mode-style');
    if (!style) {
        style = document.createElement('style');
        style.id = 'dark-mode-style';
        style.innerHTML = DARK_MODE_CSS;
        document.head.appendChild(style);
    }
}

function removeDarkModeStyle() {
    var style = document.getElementById('dark-mode-style');
    if (style) {
        style.remove();
    }
}

// 切换暗色模式
function toggleDarkMode() {
    var html = document.documentElement;
    var isDark = html.getAttribute('data-theme') === 'dark';

    if (isDark) {
        html.removeAttribute('data-theme');
        removeDarkModeStyle();
        localStorage.setItem('theme', 'light');
        showSuccess('🌞 已切换到浅色模式');
    } else {
        html.setAttribute('data-theme', 'dark');
        injectDarkModeStyle();
        localStorage.setItem('theme', 'dark');
        showSuccess('🌙 已切换到深色模式');
    }
}

// 加载保存的主题
function loadTheme() {
    var savedTheme = localStorage.getItem('theme');
    if (savedTheme === 'dark') {
        document.documentElement.setAttribute('data-theme', 'dark');
        // 等 DOM 准备好再注入 style
        if (document.head) {
            injectDarkModeStyle();
        } else {
            document.addEventListener('DOMContentLoaded', injectDarkModeStyle);
        }
    }
}

// 初始化时加载主题
loadTheme();

// ========== Token 相关：支持同一浏览器同时登录多个账号 ==========
// 存储结构：
//   localStorage.ls_token = "xxx"   (当前标签页使用)
//   注意：localStorage 是同域名共享的，所以我们支持通过 URL ?token=xxx 来携带 token
//   优先顺序：URL 参数 > Authorization header > localStorage

function setToken(token) {
    if (token) {
        localStorage.setItem('library_token', token);
        // 也存到 sessionStorage 供当前会话使用
        sessionStorage.setItem('library_token', token);
    }
}

function getToken() {
    // 1. 从 URL 参数读取（支持 ?token=xxx）
    var urlParams = new URLSearchParams(window.location.search);
    var urlToken = urlParams.get('token');
    if (urlToken && urlToken.trim() !== '') return urlToken.trim();

    // 2. 从 sessionStorage 读取（当前标签页）
    var sessionToken = sessionStorage.getItem('library_token');
    if (sessionToken) return sessionToken;

    // 3. 从 localStorage 读取（跨标签页）
    return localStorage.getItem('library_token');
}

function clearToken() {
    localStorage.removeItem('library_token');
    sessionStorage.removeItem('library_token');
}

/**
 * 给 URL 拼上 token 参数，跳转到带 token 的页面
 * 示例：buildUrl('/reader/index') → '/reader/index?token=xxx'
 */
function buildAuthUrl(url) {
    var token = getToken();
    if (!token) return url;
    var sep = url.indexOf('?') >= 0 ? '&' : '?';
    return url + sep + 'token=' + encodeURIComponent(token);
}

/**
 * 页面跳转时自动带上 token（解决多标签页问题）
 * 例：redirectWithToken('/reader/index')
 */
function redirectWithToken(url) {
    window.location.href = buildAuthUrl(url);
}

/**
 * 页面加载后：自动给所有站内链接补上 token 参数
 * 解决：在读者端页面之间跳转时，token 跟着走；不同标签页不互相覆盖
 */
function autoAppendTokenToLinks() {
    var token = getToken();
    if (!token) return;

    // 给页面内所有站内链接补上 ?token=xxx（只处理本系统链接，排除 http/https 外链）
    document.querySelectorAll('a[href]').forEach(function(a) {
        var href = a.getAttribute('href');
        if (!href) return;
        // 只处理：/xxx/ 开头或 /xxx 开头的相对路径
        if (href.indexOf('/') !== 0 || href.indexOf('//') === 0) return;
        // 跳过已经有 token 的链接
        if (href.indexOf('token=') >= 0) return;
        // 跳过外链图片、css、js
        if (/\.(png|jpg|jpeg|gif|svg|css|js|ico)(\?|$)/i.test(href)) return;
        var sep = href.indexOf('?') >= 0 ? '&' : '?';
        a.setAttribute('href', href + sep + 'token=' + encodeURIComponent(token));
    });

    // 给所有 onclick="location.href='xxx'" 形式的跳转也补上
    document.querySelectorAll('[onclick]').forEach(function(el) {
        var code = el.getAttribute('onclick') || '';
        var match = code.match(/location\.href\s*=\s*['"]([^'"]+)['"]/);
        if (match && match[1] && match[1].indexOf('/') === 0 && match[1].indexOf('token=') < 0) {
            var sep = match[1].indexOf('?') >= 0 ? '&' : '?';
            var newHref = match[1] + sep + 'token=' + encodeURIComponent(token);
            el.setAttribute('onclick', "location.href='" + newHref + "'");
        }
    });
}

// 页面加载完成后自动执行
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', autoAppendTokenToLinks);
} else {
    autoAppendTokenToLinks();
}
