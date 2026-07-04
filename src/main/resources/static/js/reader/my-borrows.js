    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }

    function formatDate(dateStr) {
        if (!dateStr) return '-';
        try {
            var date = new Date(dateStr);
            if (isNaN(date.getTime())) return '-';
            return date.getFullYear() + '-' + (date.getMonth() + 1) + '-' + date.getDate();
        } catch(e) {
            return '-';
        }
    }

    function isOverdue(dueTime) {
        return new Date(dueTime) < new Date();
    }

    function loadMyBorrows() {
        axios.get('/reader/my-borrows/list').then(function(res) {
            if (res.data.code === 200) {
                var records = res.data.data;
                var tbody = document.getElementById('borrowTableBody');
                tbody.innerHTML = '';
              if (records.length === 0) {
    tbody.innerHTML = '<tr><td colspan="4" style="text-align: center; padding: 40px; color: #999;"><i class="fas fa-inbox"></i> 暂无借阅记录</td></tr>';
    return;
}
                for (var i = 0; i < records.length; i++) {
                    var r = records[i];
                    var row = tbody.insertRow();
                    row.insertCell(0).innerHTML = '<i class="fas fa-book"></i> ' + r.bookName;
                    row.insertCell(1).innerText = formatDate(r.borrowTime);

                    var overdue = r.status === '借出中' && isOverdue(r.dueTime);
                    if (overdue) {
                        row.insertCell(2).innerHTML = '<span style="color:#f44336;"><i class="fas fa-exclamation-triangle"></i> ' + formatDate(r.dueTime) + '</span>';
                    } else {
                        row.insertCell(2).innerText = formatDate(r.dueTime);
                    }

                    var statusClass = 'status-borrowed';
                    var statusText = r.status;
                    if (r.status === '已归还') {
                        statusClass = 'status-returned';
                    } else if (overdue) {
                        statusClass = 'status-overdue';
                        statusText = '逾期';
                    }
                    row.insertCell(3).innerHTML = '<span class="status-badge ' + statusClass + '"><i class="fas ' + (r.status === '已归还' ? 'fa-check-circle' : 'fa-clock') + '"></i> ' + statusText + '</span>';
                }
            }
        }).catch(function(err) {
            console.error('加载借阅记录失败:', err);
        });
    }

    loadMyBorrows();
