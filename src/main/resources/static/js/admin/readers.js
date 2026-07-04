    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }

var readerCurrentPage = 1;
var readerTotalPages = 1;
var collegeMajorList = [];

function loadCollegeMajorList() {
    axios.get('/reader/college-major').then(res => {
        collegeMajorList = res.data.data || [];
        var collegeSel = document.getElementById('college');
        collegeSel.innerHTML = '<option value="">请选择学院</option>';
        collegeMajorList.forEach(function(item) {
            var opt = document.createElement('option');
            opt.value = item.college;
            opt.text = item.college;
            collegeSel.appendChild(opt);
        });
    });
}

document.getElementById('college').addEventListener('change', function() {
    var majorSel = document.getElementById('major');
    var selectedCollege = this.value;
    majorSel.innerHTML = '<option value="">请选择专业</option>';
    if (!selectedCollege) return;
    for (var i = 0; i < collegeMajorList.length; i++) {
        if (collegeMajorList[i].college === selectedCollege && collegeMajorList[i].majors) {
            collegeMajorList[i].majors.forEach(function(m) {
                var opt = document.createElement('option');
                opt.value = m;
                opt.text = m;
                majorSel.appendChild(opt);
            });
            break;
        }
    }
});

document.getElementById('identityType').addEventListener('change', function() {
    var isTeacher = this.value === '教师';
    document.getElementById('groupYear').style.display = isTeacher ? 'none' : '';
    document.getElementById('groupClass').style.display = isTeacher ? 'none' : '';
});

function showAddModal() {
    document.getElementById('modalTitle').innerText = '新增读者';
    document.getElementById('readerId').value = '';
    document.getElementById('groupYear').style.display = '';
    document.getElementById('groupAccount').style.display = 'none';
    document.getElementById('registerYear').value = String(new Date().getFullYear());
    document.getElementById('readerName').value = '';
    document.getElementById('gender').value = '';
    document.getElementById('college').value = '';
    document.getElementById('major').innerHTML = '<option value="">请先选择学院</option>';
    document.getElementById('className').value = '';
    document.getElementById('identityType').value = '学生';
    document.getElementById('phone').value = '';
    document.getElementById('status').value = '1';
    document.getElementById('modal').style.display = 'flex';
}

function loadReaders(keyword, pageNum) {
    if (typeof keyword === 'undefined') keyword = '';
    if (typeof pageNum === 'undefined') pageNum = 1;
    let url = `/reader/page?pageNum=${pageNum}&pageSize=10`;
    if (keyword) {
        url += '&keyword=' + encodeURIComponent(keyword);
    }
    axios.get(url).then(res => {
        const data = res.data.data;
        const tbody = document.getElementById('readerTableBody');
        tbody.innerHTML = '';
        const readers = data.list;

        readerCurrentPage = data.pageNum;
        readerTotalPages = data.totalPages;

        if (readers.length === 0 && pageNum > 1) {
            loadReaders(keyword, pageNum - 1);
            return;
        }

        if (readers.length === 0) {
            tbody.innerHTML = '<tr><td colspan="12" style="text-align: center; padding: 40px; color: #999;"><i class="fas fa-inbox"></i> 暂无读者数据</td></tr>';
            renderReaderPagination(keyword);
            return;
        }

        const startNum = (pageNum - 1) * 10 + 1;
        readers.forEach((r, index) => {
            const row = tbody.insertRow();
            row.insertCell(0).innerText = startNum + index;
            row.insertCell(1).innerText = r.readerNo || '-';
            row.insertCell(2).innerText = r.readerName || '-';
            row.insertCell(3).innerText = r.gender || '-';
            row.insertCell(4).innerText = r.college || '-';
            row.insertCell(5).innerText = r.major || '-';
            row.insertCell(6).innerText = r.className || '-';
            row.insertCell(7).innerText = r.identityType || '-';
            row.insertCell(8).innerText = r.phone || '-';
            row.insertCell(9).innerHTML = `<span class="status-badge ${r.status === 1 ? 'status-active' : 'status-disabled'}">${r.status === 1 ? '启用' : '禁用'}</span>`;
            row.insertCell(10).innerText = r.createTime ? new Date(r.createTime).toLocaleDateString() : '-';
            row.insertCell(11).innerHTML = `<button class="btn btn-warning" onclick="editReader(${r.readerId})"><i class="fas fa-edit"></i> 编辑</button> <button class="btn btn-success" onclick="resetPassword(${r.readerId})"><i class="fas fa-key"></i> 重置密码</button> <button class="btn btn-danger" onclick="deleteReader(${r.readerId})"><i class="fas fa-trash"></i> 删除</button>`;
        });

        renderReaderPagination(keyword);
    });
}

function renderReaderPagination(keyword) {
    const pagination = document.getElementById('readerPagination');
    if (readerTotalPages <= 1) {
        pagination.innerHTML = '';
        return;
    }

    let html = `
        <button onclick="loadReaders(document.getElementById('keyword').value, readerCurrentPage - 1)" ${readerCurrentPage === 1 ? 'disabled' : ''}>上一页</button>
        <span>第 ${readerCurrentPage} 页 | 当前共有 ${readerTotalPages} 页</span>
        <button onclick="loadReaders(document.getElementById('keyword').value, readerCurrentPage + 1)" ${readerCurrentPage === readerTotalPages ? 'disabled' : ''}>下一页</button>
        <span>跳转到</span>
        <input type="number" id="readerPageInput" min="1" max="${readerTotalPages}" value="${readerCurrentPage}" onkeypress="if(event.key === 'Enter') jumpToReaderPage(document.getElementById('keyword').value)">
        <button onclick="jumpToReaderPage(document.getElementById('keyword').value)">跳转</button>
    `;
    pagination.innerHTML = html;
}

function jumpToReaderPage(keyword) {
    const input = document.getElementById('readerPageInput');
    let pageNum = parseInt(input.value);
    if (pageNum < 1) pageNum = 1;
    if (pageNum > readerTotalPages) pageNum = readerTotalPages;
    loadReaders(keyword, pageNum);
}

    function searchReaders() { loadReaders(document.getElementById('keyword').value); }

    function editReader(id) {
        axios.get('/reader/list').then(res => {
            const r = res.data.data.find(x => x.readerId === id);
            if(r) {
                document.getElementById('modalTitle').innerText = '编辑读者';
                document.getElementById('readerId').value = r.readerId;
                document.getElementById('groupYear').style.display = 'none';
                document.getElementById('groupAccount').style.display = '';
                document.getElementById('readerAccount').value = r.readerNo || '';
                document.getElementById('readerName').value = r.readerName || '';
                document.getElementById('gender').value = r.gender || '';
                var collegeSel = document.getElementById('college');
                collegeSel.innerHTML = '<option value="">请选择学院</option>';
                collegeMajorList.forEach(function(item) {
                    var opt = document.createElement('option');
                    opt.value = item.college;
                    opt.text = item.college;
                    if (item.college === r.college) opt.selected = true;
                    collegeSel.appendChild(opt);
                });
                var majorSel = document.getElementById('major');
                majorSel.innerHTML = '<option value="">请选择专业</option>';
                if (r.college) {
                    for (var i = 0; i < collegeMajorList.length; i++) {
                        if (collegeMajorList[i].college === r.college && collegeMajorList[i].majors) {
                            collegeMajorList[i].majors.forEach(function(m) {
                                var opt = document.createElement('option');
                                opt.value = m;
                                opt.text = m;
                                if (m === r.major) opt.selected = true;
                                majorSel.appendChild(opt);
                            });
                            break;
                        }
                    }
                }
                document.getElementById('className').value = r.className || '';
                document.getElementById('identityType').value = r.identityType || '学生';
                document.getElementById('phone').value = r.phone || '';
                document.getElementById('status').value = r.status;
                document.getElementById('modal').style.display = 'flex';
            }
        });
    }

    function saveReader() {
        let identityType = document.getElementById('identityType').value;
        let isTeacher = identityType === '教师';
          // 获取手机号
    let phone = document.getElementById('phone').value.trim();

    // ========== 手机号校验（新增） ==========
    if (phone) {
        // 1. 检查是否为 11 位纯数字
        if (!/^\d{11}$/.test(phone)) {
            showWarning('手机号必须是 11 位纯数字');
            return;
        }
        // 2. 检查第一位是否为 1（中国大陆手机号规范）
        if (!phone.startsWith('1')) {
            showWarning('手机号必须以 1 开头');
            return;
        }
    }
        let reader = {
            readerId: document.getElementById('readerId').value || null,
            readerName: document.getElementById('readerName').value,
            gender: document.getElementById('gender').value,
            college: document.getElementById('college').value,
            major: document.getElementById('major').value,
            className: isTeacher ? '' : document.getElementById('className').value,
            identityType: identityType,
            phone: document.getElementById('phone').value,
            status: parseInt(document.getElementById('status').value)
        };
        let url, method;
        if (reader.readerId) {
            url = '/reader/update';
            method = 'put';
            reader.readerNo = document.getElementById('readerAccount').value;
        } else {
            url = '/reader/add';
            method = 'post';
            if (!isTeacher) {
                reader.registerYear = parseInt(document.getElementById('registerYear').value);
            }
        }
        axios[method](url, reader).then(res => {
            if (res.data && res.data.code === 200) {
                closeModal();
                if (!reader.readerId && res.data.data && res.data.data.readerId) {
                    // 新增成功，查询并跳转到新读者所在页
                    var keyword = document.getElementById('keyword') ? document.getElementById('keyword').value : '';
                    axios.get('/reader/readers/find-page', {
                        params: { readerId: res.data.data.readerId, keyword: keyword, pageSize: 10 }
                    }).then(function(pageRes) {
                        if (pageRes.data.code === 200) {
                            loadReaders(keyword, pageRes.data.data);
                        } else {
                            loadReaders(keyword, 1);
                        }
                    });
                } else {
                    var keyword = document.getElementById('keyword') ? document.getElementById('keyword').value : '';
                    loadReaders(keyword, readerCurrentPage);
                }
                showSuccess(reader.readerId ? '修改成功' : '新增成功，默认密码123456');
            } else {
                showError(res.data ? res.data.message : '保存失败');
            }
        }).catch(err => {
            showError('保存失败：' + (err.response?.data?.message || err.message));
        });
    }

  function clearSearch() {
    document.getElementById('keyword').value = '';
    loadReaders();
}
    function deleteReader(id) {
        if(confirm('确定删除？')) {
            var currentKeyword = document.getElementById('keyword') ? document.getElementById('keyword').value : '';
            var currentPage = (typeof readerCurrentPage !== 'undefined') ? readerCurrentPage : 1;
            axios.delete('/reader/delete/' + id).then(function(res) {
                if (res.data && res.data.code === 200) {
                    loadReaders(currentKeyword, currentPage);
                } else {
                    showError(res.data ? res.data.msg || res.data.message : '删除失败');
                }
            }).catch(function(err) {
                showError('删除失败：' + (err.response?.data?.msg || err.response?.data?.message || err.message));
            });
        }
    }
    function resetPassword(id) { if(confirm('重置密码为123456？')) axios.put('/reader/resetPassword/' + id).then(() => showSuccess('密码已重置为123456')); }
    function closeModal() { document.getElementById('modal').style.display = 'none'; }

    // 导入读者
    function importReaders(fileInput) {
        if (!fileInput.files || fileInput.files.length === 0) return;

        var file = fileInput.files[0];
        var formData = new FormData();
        formData.append('file', file);

        axios.post('/reader/import', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        }).then(res => {
            if (res.data.code === 200) {
                showSuccess(res.data.message || '导入成功');
                loadReaders();
            } else {
                showError(res.data.message || '导入失败');
            }
            fileInput.value = '';
        }).catch(err => {
            showError('导入失败：' + (err.response?.data?.message || err.message));
            fileInput.value = '';
        });
    }

    loadCollegeMajorList();
    loadReaders();
