    function toggleSidebar() {
        document.getElementById('sidebar').classList.toggle('open');
        document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none';
    }
    function closeSidebar() {
        document.getElementById('sidebar').classList.remove('open');
        document.querySelector('.sidebar-overlay').style.display = 'none';
    }

    function formatDate(dateStr) {
        if (!dateStr) return '-';
        var date = new Date(dateStr);
        return date.getFullYear() + '-' + (date.getMonth()+1) + '-' + date.getDate();
    }

    function isOverdue(dueDate) {
        return new Date(dueDate) < new Date();
    }

var borrowCurrentPage = 1;
var borrowTotalPages = 1;

function loadRecords(keyword = '', pageNum = 1) {
    let url = `/admin/borrows/page?pageNum=${pageNum}&pageSize=10`;
    if (keyword) {
        url += '&keyword=' + encodeURIComponent(keyword);
    }

    axios.get(url).then(function(res) {
        if (res.data.code === 200) {
            var data = res.data.data;
            var records = data.list;
            var tbody = document.getElementById('borrowTableBody');
            tbody.innerHTML = '';

            if (records.length === 0) {
                tbody.innerHTML = '<tr><td colspan="8" style="text-align: center; padding: 40px; color: #999;"><i class="fas fa-inbox"></i> 暂无借阅记录</td></tr>';
                return;
            }

            borrowCurrentPage = data.pageNum;
            borrowTotalPages = data.totalPages;
            var startNum = (pageNum - 1) * 10 + 1;

            for (var i = 0; i < records.length; i++) {
                var record = records[i];
                var row = tbody.insertRow();
                row.insertCell(0).innerText = startNum + i;
                row.insertCell(1).innerText = record.readerNo || '-';
                row.insertCell(2).innerText = record.readerName || '-';
                row.insertCell(3).innerText = record.bookName || '-';
                row.insertCell(4).innerText = formatDate(record.borrowTime);

                var isBorrowed = record.status === '借出中' || record.status === 'Borrowed' || record.status === 'borrowed';
                var isReturned = record.status === '已归还' || record.status === 'Returned' || record.status === 'returned';
                var overdue = isBorrowed && isOverdue(record.dueTime);
                if (overdue) {
                    row.insertCell(5).innerHTML = '<span style="color:#f44336;">' + formatDate(record.dueTime) + '</span>';
                } else {
                    row.insertCell(5).innerText = formatDate(record.dueTime);
                }

                var statusClass = 'status-borrowed';
                var statusText = '借出中';
                if (isReturned) {
                    statusClass = 'status-returned';
                    statusText = '已归还';
                } else if (overdue) {
                    statusClass = 'status-overdue';
                    statusText = '逾期';
                }
                row.insertCell(6).innerHTML = '<span class="status-badge ' + statusClass + '">' + statusText + '</span>';

                if (isBorrowed) {
                    row.insertCell(7).innerHTML = '<button class="btn btn-warning" onclick="renewBook(' + record.borrowId + ')">续借</button> <button class="btn btn-success" onclick="returnBook(' + record.borrowId + ')">还书</button>';
                } else {
                    row.insertCell(7).innerHTML = '-';
                }
            }

            renderBorrowPagination(keyword);
        }
    }).catch(function(err) {
        console.error('加载借阅记录失败:', err);
    });
}

function renderBorrowPagination(keyword) {
    var pagination = document.getElementById('borrowPagination');
    if (borrowTotalPages <= 1) {
        pagination.innerHTML = '';
        return;
    }

    var html = `
        <button onclick="loadRecords('${keyword}', ${borrowCurrentPage - 1})" ${borrowCurrentPage === 1 ? 'disabled' : ''}>上一页</button>
        <span>第 ${borrowCurrentPage} 页 | 当前共有 ${borrowTotalPages} 页</span>
        <button onclick="loadRecords('${keyword}', ${borrowCurrentPage + 1})" ${borrowCurrentPage === borrowTotalPages ? 'disabled' : ''}>下一页</button>
        <span>跳转到</span>
        <input type="number" id="borrowPageInput" min="1" max="${borrowTotalPages}" value="${borrowCurrentPage}" onkeypress="if(event.key === 'Enter') jumpToBorrowPage('${keyword}')">
        <button onclick="jumpToBorrowPage('${keyword}')">跳转</button>
    `;
    pagination.innerHTML = html;
}

function jumpToBorrowPage(keyword) {
    var input = document.getElementById('borrowPageInput');
    var pageNum = parseInt(input.value);
    if (pageNum < 1) pageNum = 1;
    if (pageNum > borrowTotalPages) pageNum = borrowTotalPages;
    loadRecords(keyword, pageNum);
}

    function searchRecords() {
        loadRecords(document.getElementById('keyword').value);
    }

function clearSearch() {
    document.getElementById('keyword').value = '';
    loadRecords();
}

    function showBorrowModal() {
        var readerTrigger = document.getElementById('readerSelectTrigger');
        var readerOptions = document.getElementById('readerSelectOptions');
        var bookTrigger = document.getElementById('bookSelectTrigger');
        var bookOptions = document.getElementById('bookSelectOptions');

        readerTrigger.textContent = '请选择读者';
        readerTrigger.setAttribute('data-value', '');
        readerOptions.innerHTML = '';

        bookTrigger.textContent = '请选择图书';
        bookTrigger.setAttribute('data-value', '');
        bookOptions.innerHTML = '';

        axios.get('/admin/borrows/readers').then(function(res) {
            for (var i = 0; i < res.data.data.length; i++) {
                var r = res.data.data[i];
                var div = document.createElement('div');
                div.textContent = r.readerName + ' (' + r.readerNo + ')';
                div.setAttribute('data-value', r.readerId);
                div.onclick = function() {
                    selectOption('reader', this);
                };
                readerOptions.appendChild(div);
            }
        });

        axios.get('/admin/borrows/available-books').then(function(res) {
            for (var i = 0; i < res.data.data.length; i++) {
                var b = res.data.data[i];
                var div = document.createElement('div');
                div.textContent = b.bookName + ' (库存:' + b.availableStock + ')';
                div.setAttribute('data-value', b.bookId);
                div.onclick = function() {
                    selectOption('book', this);
                };
                bookOptions.appendChild(div);
            }
        });

        document.getElementById('borrowModal').style.display = 'flex';
    }

    function toggleDropdown(type) {
        var options = document.getElementById(type + 'SelectOptions');
        var trigger = document.getElementById(type + 'SelectTrigger');

        if (options.classList.contains('show')) {
            options.classList.remove('show');
            return;
        }

        document.querySelectorAll('.custom-select-options').forEach(function(el) {
            el.classList.remove('show');
        });

        options.classList.add('show');

        setTimeout(function() {
            options.scrollTop = 0;
        }, 0);
    }

    function selectOption(type, element) {
        var trigger = document.getElementById(type + 'SelectTrigger');
        var options = document.getElementById(type + 'SelectOptions');

        trigger.textContent = element.textContent;
        trigger.setAttribute('data-value', element.getAttribute('data-value'));

        options.querySelectorAll('div').forEach(function(el) {
            el.classList.remove('selected');
        });
        element.classList.add('selected');

        options.classList.remove('show');
    }

    document.addEventListener('click', function(e) {
        if (!e.target.closest('.custom-select')) {
            document.querySelectorAll('.custom-select-options').forEach(function(el) {
                el.classList.remove('show');
            });
        }
    });

    function closeBorrowModal() {
        document.getElementById('borrowModal').style.display = 'none';
    }

    function doBorrow() {
        var readerId = document.getElementById('readerSelectTrigger').getAttribute('data-value');
        var bookId = document.getElementById('bookSelectTrigger').getAttribute('data-value');
        if (!readerId || !bookId) {
           showWarning('请选择读者和图书');
            return;
        }
        axios.post('/admin/borrows/borrow', null, {
            params: { readerId: readerId, bookId: bookId }
        }).then(function(res) {
            if (res.data.code === 200) {
                showSuccess('借书成功');
                closeBorrowModal();
                var newBorrowId = res.data.data;
                var keyword = document.getElementById('keyword').value || '';
                // 查询这条新记录在第几页，然后跳过去
                axios.get('/admin/borrows/find-page', {
                    params: { borrowId: newBorrowId, keyword: keyword, pageSize: 10 }
                }).then(function(pageRes) {
                    if (pageRes.data.code === 200) {
                        var targetPage = pageRes.data.data;
                        loadRecords(keyword, targetPage);
                    } else {
                        // 查不到就默认回到第 1 页
                        loadRecords(keyword, 1);
                    }
                }).catch(function() {
                    loadRecords(keyword, 1);
                });
            } else {
                showError(res.data.message || '借书失败');
            }
        }).catch(function(err) {
            showError('借书失败：' + (err.response?.data?.message || err.message));
        });
    }

    function returnBook(id) {
        if (confirm('确认还书吗？')) {
            axios.put('/admin/borrows/return/' + id).then(function(res) {
                if (res.data.code === 200) {
                    showSuccess(res.data.message);
                    var keyword = document.getElementById('keyword').value || '';
                    loadRecords(keyword, borrowCurrentPage);
                } else {
                    showError(res.data.message || '还书失败');
                }
            }).catch(function(err) {
                showError('还书失败：' + (err.response?.data?.message || err.message));
            });
        }
    }

    function renewBook(id) {
        if (confirm('确认续借吗？')) {
            axios.put('/admin/borrows/renew/' + id).then(function(res) {
                if (res.data.code === 200) {
                    showSuccess(res.data.message);
                    var keyword = document.getElementById('keyword').value || '';
                    loadRecords(keyword, borrowCurrentPage);
                } else {
                    showError(res.data.message || '续借失败');
                }
            }).catch(function(err) {
                showError('续借失败：' + (err.response?.data?.message || err.message));
            });
        }
    }

    function remindOverdue() {
        axios.post('/admin/borrows/remind-overdue').then(function(res) {
            if (res.data.code === 200) {
                showSuccess(res.data.message);
            } else {
               showError('提醒失败：' + res.data.message);
            }
        }).catch(function(err) {
            showError('提醒失败');
        });
    }

    // 页面加载
    loadRecords();
