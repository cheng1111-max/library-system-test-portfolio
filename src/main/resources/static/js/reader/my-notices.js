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

    function getTypeClass(type) {
        if (type === '还书通知') return 'type-return';
        if (type === '逾期提醒') return 'type-overdue';
         if (type === 'REMINDER') return 'type-overdue';
       if (type === 'SUCCESS') return 'type-success';  // 改为 type-success
       if (type === 'INFO') return 'type-info';
       if (type === 'WARNING') return 'type-warning';
        return 'type-remind';
    }

    function getTypeIcon(type) {
        if (type === '还书通知') return 'fa-check-circle';
        if (type === '逾期提醒') return 'fa-exclamation-circle';
        return 'fa-clock';
    }

    function loadMyNotices() {
        axios.get('/reader/my-notices/list').then(function(res) {
            var container = document.getElementById('noticeList');
            container.innerHTML = '';
            
            if (res.data.code !== 200 || !res.data.data || res.data.data.length === 0) {
                container.innerHTML = '<div class="empty"><i class="fas fa-bell-slash"></i><div>暂无通知</div></div>';
                return;
            }

            var unreadCount = 0;
            var notices = res.data.data;
            
            notices.forEach(function(n) {
                var isUnread = n.isRead === 0 || n.isRead === null;
                if (isUnread) unreadCount++;

                var typeClass = getTypeClass(n.noticeType);
                var typeIcon = getTypeIcon(n.noticeType);

                container.innerHTML += '<div class="notice-item ' + (isUnread ? 'unread' : '') + '" id="notice-' + n.noticeId + '">' +
                    '<div class="notice-header">' +
                    '<span class="notice-type ' + typeClass + '">' +
                    '<i class="fas ' + typeIcon + '"></i> ' + n.noticeType +
                    '</span>' +
                    (isUnread ? '<span style="color:#667eea;font-size:12px;">未读</span>' : '<span style="color:#999;font-size:12px;">已读</span>') +
                    '</div>' +
                    '<div class="notice-content">' + n.content + '</div>' +
                    '<div class="notice-time"><i class="far fa-clock"></i> ' + formatDate(n.sendTime) + '</div>' +
                    '<div class="notice-actions">' +
                    (isUnread ? '<button class="btn-know" onclick="markAsRead(' + n.noticeId + ')">已知晓</button>' : '') +
                    '</div>' +
                    '</div>';
            });

            if (unreadCount > 0) {
                var badge = document.getElementById('unreadBadge');
                badge.textContent = unreadCount;
                badge.style.display = 'inline-flex';
            }
        }).catch(function(err) {
            console.error('加载通知失败:', err);
            document.getElementById('noticeList').innerHTML = '<div class="empty"><i class="fas fa-exclamation-triangle"></i><div>加载失败</div></div>';
        });
    }

    function markAsRead(noticeId) {
        axios.put('/reader/my-notices/read/' + noticeId).then(function(res) {
            if (res.data.code === 200) {
                var noticeItem = document.getElementById('notice-' + noticeId);
                if (noticeItem) {
                    noticeItem.classList.remove('unread');
                    noticeItem.querySelector('.notice-actions').innerHTML = '';
                    var statusSpan = noticeItem.querySelector('.notice-header span:last-child');
                    if (statusSpan) {
                        statusSpan.textContent = '已读';
                        statusSpan.style.color = '#999';
                    }
                    var badge = document.getElementById('unreadBadge');
                    if (badge && badge.style.display !== 'none') {
                        var count = parseInt(badge.textContent);
                        if (count > 0) {
                            count--;
                            if (count === 0) {
                                badge.style.display = 'none';
                            } else {
                                badge.textContent = count;
                            }
                        }
                    }
                    showSuccess('已标记为已读');
                }
            } else {
                showError(res.data.message || '操作失败');
            }
        }).catch(function(err) {
            showError('操作失败');
        });
    }

    loadMyNotices();
