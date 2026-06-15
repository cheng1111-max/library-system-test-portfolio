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

// ========== 暗色模式切换 ==========

// 切换暗色模式
function toggleDarkMode() {
    var html = document.documentElement;
    var isDark = html.getAttribute('data-theme') === 'dark';

    if (isDark) {
        html.removeAttribute('data-theme');
        localStorage.setItem('theme', 'light');
        showSuccess('🌞 已切换到浅色模式');
    } else {
        html.setAttribute('data-theme', 'dark');
        localStorage.setItem('theme', 'dark');
        showSuccess('🌙 已切换到深色模式');
    }
}

// 加载保存的主题
function loadTheme() {
    var savedTheme = localStorage.getItem('theme');
    if (savedTheme === 'dark') {
        document.documentElement.setAttribute('data-theme', 'dark');
    }
}

// 初始化时加载主题
loadTheme();