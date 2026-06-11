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