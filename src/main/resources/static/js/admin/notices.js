    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }

    function loadNotices() {
        axios.get('/admin/notices/list').then(res => {
            const tbody = document.getElementById('noticeTableBody');
            tbody.innerHTML = '';
               const notices = res.data.data;

           if (notices.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" style="text-align: center; padding: 40px; color: #999;"><i class="fas fa-inbox"></i> 暂无公告数据</td></tr>';
            return;
            }
             notices.forEach(n => {
                const row = tbody.insertRow();
                row.insertCell(0).innerText = n.id;
                row.insertCell(1).innerHTML = `<a href="javascript:void(0)" onclick="viewNotice(${n.id})" style="color:#667eea;text-decoration:none;"><i class="fas fa-file-alt"></i> ${n.title}</a>`;
                row.insertCell(2).innerHTML = n.priority === 2 ? '<span class="priority-high"><i class="fas fa-exclamation-circle"></i> 重要</span>' : '<span class="priority-normal"><i class="fas fa-circle"></i> 普通</span>';
                row.insertCell(3).innerHTML = n.status === 1 ? '<span style="color:#4caf50;"><i class="fas fa-check-circle"></i> 已发布</span>' : '<span style="color:#999;"><i class="fas fa-pause-circle"></i> 草稿</span>';
                row.insertCell(4).innerText = new Date(n.createTime).toLocaleDateString();
                row.insertCell(5).innerHTML = `<button class="btn btn-warning" onclick="editNotice(${n.id})"><i class="fas fa-edit"></i> 编辑</button> <button class="btn btn-danger" onclick="deleteNotice(${n.id})"><i class="fas fa-trash"></i> 删除</button>`;
            });
        });
    }
     // 查看公告详情
function viewNotice(id) {
    axios.get('/admin/notices/list').then(res => {
        const notice = res.data.data.find(n => n.id === id);
        if (notice) {
            const content = `
                <div style="margin-bottom: 15px;">
                    <div style="font-weight: bold; font-size: 18px; margin-bottom: 10px; color: #333;">${notice.title}</div>
                    <div style="color: #666; font-size: 13px; margin-bottom: 15px; padding-bottom: 10px; border-bottom: 1px solid #eee;">
                        <span>优先级：${notice.priority === 2 ? '重要' : '普通'}</span>
                        <span style="margin-left: 15px;">状态：${notice.status === 1 ? '已发布' : '草稿'}</span>
                        <span style="margin-left: 15px;">创建时间：${new Date(notice.createTime).toLocaleString()}</span>
                    </div>
                    <div style="line-height: 1.6; color: #555;">${notice.content}</div>
                </div>
            `;
            document.getElementById('noticeDetailContent').innerHTML = content;
            document.getElementById('noticeDetailModal').style.display = 'flex';
        } else {
            showWarning('未找到图书信息');
        }
    }).catch(err => {
        showError('获取图书详情失败');
    });
}

function closeNoticeDetailModal() {
    document.getElementById('noticeDetailModal').style.display = 'none';
}
    function showAddModal() { document.getElementById('modalTitle').innerHTML = '<i class="fas fa-plus-circle"></i> 发布公告'; document.getElementById('noticeId').value = ''; document.getElementById('title').value = ''; document.getElementById('content').value = ''; document.getElementById('priority').value = '1'; document.getElementById('status').value = '1'; document.getElementById('modal').style.display = 'flex'; }
    function editNotice(id) {
        axios.get('/admin/notices/list').then(res => {
            const n = res.data.data.find(x => x.id === id);
            if(n){
                document.getElementById('modalTitle').innerHTML = '<i class="fas fa-edit"></i> 编辑公告';
                document.getElementById('noticeId').value = n.id;
                document.getElementById('title').value = n.title;
                document.getElementById('content').value = n.content;
                document.getElementById('priority').value = n.priority;
                document.getElementById('status').value = n.status;
                document.getElementById('modal').style.display = 'flex';
            }
        }).catch(err => {
            showError('获取公告详情失败：' + (err.response?.data?.message || err.message));
        });
    }

    function saveNotice() {
        let notice = {
            id: document.getElementById('noticeId').value || null,
            title: document.getElementById('title').value,
            content: document.getElementById('content').value,
            priority: parseInt(document.getElementById('priority').value),
            status: parseInt(document.getElementById('status').value)
        };
        if(!notice.title) return showWarning('请填写公告标题');
        let url = notice.id ? '/admin/notices/update' : '/admin/notices/add';
        let method = notice.id ? 'put' : 'post';
        axios[method](url, notice).then(res => {
            if (res.data.code === 200) {
                closeModal();
                loadNotices();
                showSuccess(notice.id ? '修改成功' : '发布成功');
            } else {
                showError(res.data.message || '操作失败');
            }
        }).catch(err => {
            showError('操作失败：' + (err.response?.data?.message || err.message));
        });
    }

    function deleteNotice(id) {
        if(confirm('确定删除此公告？')) {
            axios.delete('/admin/notices/delete/' + id).then(res => {
                if (res.data.code === 200) {
                    loadNotices();
                    showSuccess('删除成功');
                } else {
                    showError(res.data.message || '删除失败');
                }
            }).catch(err => {
                showError('删除失败：' + (err.response?.data?.message || err.message));
            });
        }
    }
    function closeModal() { document.getElementById('modal').style.display = 'none'; }

    loadNotices();