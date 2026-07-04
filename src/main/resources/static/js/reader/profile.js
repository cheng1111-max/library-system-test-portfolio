    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }

    function showTab(tabName) {
        document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
        document.getElementById(tabName + 'Pane').classList.add('active');
        (tabName === 'info' ? document.querySelector('.tab:first-child') : document.querySelector('.tab:last-child')).classList.add('active');
        document.getElementById('infoMessage').style.display = 'none';
        document.getElementById('pwdMessage').style.display = 'none';
    }

 function loadProfile() {
    axios.get('/reader/profile/info').then(res => {
        if(res.data.code === 200) {
            const r = res.data.data;
            document.getElementById('readerNo').value = r.readerNo || '';
            document.getElementById('readerName').value = r.readerName || '';
            document.getElementById('phone').value = r.phone || '';
            // 新增三个字段
            document.getElementById('gender').value = r.gender || '';
            document.getElementById('college').value = r.college || '';
            document.getElementById('major').value = r.major || '';
            document.getElementById('className').value = r.className || '';
            if(r.createTime) document.getElementById('createTime').value = new Date(r.createTime).toLocaleDateString();
        }
    }).catch(err => { console.error('加载个人信息失败:', err); });
}

    document.getElementById('profileForm').addEventListener('submit', async function(e) {
        e.preventDefault();
        const data = {
            phone: document.getElementById('phone').value
        };
        try {
            const res = await axios.put('/reader/profile/update', data);
            if(res.data.code === 200) {
                showMessage('infoMessage', '修改成功', 'success');
                loadProfile();
            } else {
                showMessage('infoMessage', res.data.message, 'error');
            }
        } catch(err) {
            showMessage('infoMessage', '网络错误', 'error');
        }
    });

    document.getElementById('passwordForm').addEventListener('submit', async function(e) {
        e.preventDefault();
        const oldPwd = document.getElementById('oldPassword').value,
              newPwd = document.getElementById('newPassword').value,
              confirmPwd = document.getElementById('confirmPassword').value;
        if(!oldPwd) return showMessage('pwdMessage', '请输入原密码', 'error');
        if(!newPwd) return showMessage('pwdMessage', '请输入新密码', 'error');
        if(newPwd.length < 6) return showMessage('pwdMessage', '新密码长度不能少于6位', 'error');
        if(newPwd !== confirmPwd) return showMessage('pwdMessage', '两次输入的新密码不一致', 'error');
        const formData = new URLSearchParams();
        formData.append('oldPassword', oldPwd);
        formData.append('newPassword', newPwd);
        try {
            const res = await axios.put('/reader/profile/change-password', formData, {
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
            });
            if(res.data.code === 200) {
                showMessage('pwdMessage', '密码修改成功', 'success');
                document.getElementById('passwordForm').reset();
            } else {
                showMessage('pwdMessage', res.data.message, 'error');
            }
        } catch(err) {
            showMessage('pwdMessage', '网络错误', 'error');
        }
    });

    function showMessage(elementId, message, type) {
        const msgDiv = document.getElementById(elementId);
        msgDiv.textContent = message;
        msgDiv.className = 'message message-' + type;
        msgDiv.style.display = 'block';
        setTimeout(() => msgDiv.style.display = 'none', 3000);
    }

    loadProfile();
