    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }

    // 存储公告数据
    var currentNotices = [];

    // 加载公告列表
    axios.get('/reader/notices/list').then(res => {
        const container = document.getElementById('noticeList');
        container.innerHTML = '';
        currentNotices = res.data.data || [];

        if (currentNotices.length === 0) {
            container.innerHTML = '<div class="empty"><i class="fas fa-inbox"></i> 暂无公告</div>';
            return;
        }

        currentNotices.forEach(n => {
            container.innerHTML += `
                <div class="notice-item" onclick="showNoticeDetail(${n.id})">
                    <div class="notice-title">
                        <i class="fas ${n.priority === 2 ? 'fa-exclamation-circle' : 'fa-circle'}"></i>
                        ${n.title}
                        <span class="notice-priority priority-${n.priority === 2 ? 'high' : 'normal'}">${n.priority === 2 ? '重要' : '普通'}</span>
                    </div>
                    <div class="notice-time"><i class="far fa-calendar-alt"></i> 发布时间：${new Date(n.createTime).toLocaleDateString()}</div>
                </div>
            `;
        });
    });

    // ========== 公告详情弹窗 ==========
    function showNoticeDetail(noticeId) {
        var notice = currentNotices.find(function(n) { return n.id === noticeId; });

        if (notice) {
            document.getElementById('modalNoticeTitle').textContent = notice.title;
            document.getElementById('modalNoticeTime').textContent = new Date(notice.createTime).toLocaleString();
            document.getElementById('modalNoticeContent').textContent = notice.content || '暂无内容';
            document.getElementById('noticeDetailModal').style.display = 'flex';
        } else {
            // 如果当前列表没有，从后端获取
            axios.get('/reader/notices/list').then(function(res) {
                var allNotices = res.data.data || [];
                var found = allNotices.find(function(n) { return n.id === noticeId; });
                if (found) {
                    currentNotices = allNotices;
                    showNoticeDetail(noticeId);
                } else {
                    alert('未找到公告信息');
                }
            });
        }
    }

    function closeNoticeDetailModal() {
        document.getElementById('noticeDetailModal').style.display = 'none';
    }

    // 点击弹窗外部关闭
    document.getElementById('noticeDetailModal').addEventListener('click', function(e) {
        if (e.target === this) {
            closeNoticeDetailModal();
        }
    });

    // 暗色模式切换（如果 common.js 没有，这里补一个）
    function toggleDarkMode() {
        var html = document.documentElement;
        var current = html.getAttribute('data-theme');
        var newTheme = current === 'dark' ? 'light' : 'dark';
        html.setAttribute('data-theme', newTheme);
        localStorage.setItem('theme', newTheme);
    }

    // 恢复主题
    (function() {
        var saved = localStorage.getItem('theme');
        if (saved) {
            document.documentElement.setAttribute('data-theme', saved);
        }
    })();
