    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }
    function displayCurrentDate() { const now = new Date(); document.getElementById('currentDate').innerText = `${now.getFullYear()}年${now.getMonth()+1}月${now.getDate()}日 ${['周日','周一','周二','周三','周四','周五','周六'][now.getDay()]}`; }

    function formatDate(d) {
        try {
            if (!d) return '-';
            const date = new Date(d);
            return date.getFullYear() + '-' + String(date.getMonth() + 1).padStart(2, '0') + '-' + String(date.getDate()).padStart(2, '0');
        } catch (e) { return d; }
    }

    function loadBorrowSummary() {
        axios.get('/reader/borrow-summary').then(function(res) {
            const container = document.getElementById('reminderContent');
            if (!res.data || res.data.code !== 200 || !res.data.data) {
                container.innerHTML = '<div class="empty-reminder">暂无借阅提醒</div>';
                return;
            }
            const data = res.data.data;
            const overdueList = data.overdueList || [];
            const upcomingList = data.upcomingList || [];
            const activeList = data.activeList || [];

            if (overdueList.length === 0 && upcomingList.length === 0 && activeList.length === 0) {
                container.innerHTML = '<div class="empty-reminder"><i class="fas fa-book" style="color:#95a5a6; margin-right:8px;"></i> 您目前没有借阅中的书籍</div>';
                return;
            }

            let html = '';

            // 逾期书籍
            if (overdueList.length > 0) {
                html += '<div class="reminder-section">';
                html += '<div class="reminder-title overdue"><i class="fas fa-exclamation-circle"></i> 逾期未还（' + overdueList.length + '本）</div>';
                overdueList.forEach(function(book) {
                    html += '<div class="reminder-item overdue">';
                    html += '<div>';
                    html += '<div class="reminder-item-title">' + (book.bookName || '图书') + '</div>';
                    html += '<div class="reminder-item-sub">应还日期：' + formatDate(book.dueTime) + '</div>';
                    html += '</div>';
                    html += '<span class="reminder-tag tag-overdue">已逾期' + (book.overdueDays || 0) + '天</span>';
                    html += '</div>';
                });
                html += '</div>';
            }

            // 即将到期书籍
            if (upcomingList.length > 0) {
                html += '<div class="reminder-section">';
                html += '<div class="reminder-title upcoming"><i class="fas fa-clock"></i> 即将到期（' + upcomingList.length + '本）</div>';
                upcomingList.forEach(function(book) {
                    html += '<div class="reminder-item upcoming">';
                    html += '<div>';
                    html += '<div class="reminder-item-title">' + (book.bookName || '图书') + '</div>';
                    html += '<div class="reminder-item-sub">应还日期：' + formatDate(book.dueTime) + '</div>';
                    html += '</div>';
                    html += '<span class="reminder-tag tag-upcoming">还剩' + (book.overdueDays || 0) + '天</span>';
                    html += '</div>';
                });
                html += '</div>';
            }

            // 正常借阅中
            if (activeList.length > 0) {
                html += '<div class="reminder-section">';
                html += '<div class="reminder-title active"><i class="fas fa-book-open"></i> 借阅中（' + activeList.length + '本）</div>';
                activeList.forEach(function(book) {
                    html += '<div class="reminder-item active">';
                    html += '<div>';
                    html += '<div class="reminder-item-title">' + (book.bookName || '图书') + '</div>';
                    html += '<div class="reminder-item-sub">应还日期：' + formatDate(book.dueTime) + '</div>';
                    html += '</div>';
                    html += '<span class="reminder-tag tag-active">还剩' + (book.overdueDays || 0) + '天</span>';
                    html += '</div>';
                });
                html += '</div>';
            }

            container.innerHTML = html;
        }).catch(function(err) {
            console.error('加载借阅提醒失败:', err);
            document.getElementById('reminderContent').innerHTML = '<div class="empty-reminder">加载失败，请刷新页面重试</div>';
        });
    }

    displayCurrentDate();
    loadBorrowSummary();