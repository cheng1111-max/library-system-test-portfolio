    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }

var bookCurrentPage = 1;
var bookTotalPages = 1;

function loadBooks(keyword = '', pageNum = 1) {
    let url = `/admin/books/page?pageNum=${pageNum}&pageSize=10`;
    if (keyword) {
        url += '&keyword=' + encodeURIComponent(keyword);
    }
    axios.get(url).then(res => {
        if (res.data.code === 200) {
            const data = res.data.data;
            const tbody = document.getElementById('bookTableBody');
            tbody.innerHTML = '';
            const books = data.list;

            bookCurrentPage = data.pageNum;
            bookTotalPages = data.totalPages;

            if (books.length === 0 && pageNum > 1) {
                loadBooks(keyword, pageNum - 1);
                return;
            }

            if (books.length === 0) {
                tbody.innerHTML = '<tr><td colspan="9" style="text-align: center; padding: 40px; color: #999;"><i class="fas fa-inbox"></i> 暂无图书数据</td></tr>';
                renderBookPagination(keyword);
                return;
            }

            const startNum = (pageNum - 1) * 10 + 1;
            books.forEach((book, index) => {
                const row = tbody.insertRow();
                row.insertCell(0).innerText = startNum + index;
                row.insertCell(1).innerHTML = `<a href="javascript:void(0)" onclick="showBookDetail(${book.bookId})" style="color:#667eea;text-decoration:none;">${book.bookName}</a>`;
                row.insertCell(2).innerText = book.author;
                row.insertCell(3).innerText = book.publisher || '-';
                row.insertCell(4).innerText = book.isbn || '-';
                row.insertCell(5).innerText = book.category || '-';
                row.insertCell(6).innerText = book.availableStock || 0;
                row.insertCell(7).innerHTML = `<span class="status-badge ${book.status === '可借' ? 'status-available' : 'status-borrowed'}">${book.status}</span>`;
                row.insertCell(8).innerHTML = `<button class="btn btn-warning" onclick="editBook(${book.bookId})"><i class="fas fa-edit"></i> 编辑</button> <button class="btn btn-danger" onclick="deleteBook(${book.bookId})"><i class="fas fa-trash"></i> 删除</button>`;
            });

            renderBookPagination(keyword);
        }
    });
}

function renderBookPagination(keyword) {
    const pagination = document.getElementById('bookPagination');
    if (bookTotalPages <= 1) {
        pagination.innerHTML = '';
        return;
    }

    let html = `
        <button onclick="loadBooks(document.getElementById('keyword').value, bookCurrentPage - 1)" ${bookCurrentPage === 1 ? 'disabled' : ''}>上一页</button>
        <span>第 ${bookCurrentPage} 页 | 当前共有 ${bookTotalPages} 页</span>
        <button onclick="loadBooks(document.getElementById('keyword').value, bookCurrentPage + 1)" ${bookCurrentPage === bookTotalPages ? 'disabled' : ''}>下一页</button>
        <span>跳转到</span>
        <input type="number" id="bookPageInput" min="1" max="${bookTotalPages}" value="${bookCurrentPage}" onkeypress="if(event.key === 'Enter') jumpToBookPage(document.getElementById('keyword').value)">
        <button onclick="jumpToBookPage(document.getElementById('keyword').value)">跳转</button>
    `;
    pagination.innerHTML = html;
}

function jumpToBookPage(keyword) {
    const input = document.getElementById('bookPageInput');
    let pageNum = parseInt(input.value);
    if (pageNum < 1) pageNum = 1;
    if (pageNum > bookTotalPages) pageNum = bookTotalPages;
    loadBooks(keyword, pageNum);
}
function clearSearch() {
    document.getElementById('keyword').value = '';
    loadBooks();
}
function showBookDetail(bookId) {
    axios.get('/admin/books/list').then(res => {
        if (res.data.code === 200) {
            const book = res.data.data.find(b => b.bookId === bookId);
            if (book) {
                const content = `
                    <div class="info-row" style="display: flex; padding: 8px 0;">
                        <div style="width: 80px; font-weight: 500;">书名：</div>
                        <div>${book.bookName}</div>
                    </div>
                    <div class="info-row" style="display: flex; padding: 8px 0;">
                        <div style="width: 80px; font-weight: 500;">作者：</div>
                        <div>${book.author}</div>
                    </div>
                    <div class="info-row" style="display: flex; padding: 8px 0;">
                        <div style="width: 80px; font-weight: 500;">出版社：</div>
                        <div>${book.publisher || '-'}</div>
                    </div>
                    <div class="info-row" style="display: flex; padding: 8px 0;">
                        <div style="width: 80px; font-weight: 500;">出版日期：</div>
                        <div>${book.publishDate ? new Date(book.publishDate).toLocaleDateString() : '-'}</div>
                    </div>
                    <div class="info-row" style="display: flex; padding: 8px 0;">
                        <div style="width: 80px; font-weight: 500;">ISBN：</div>
                        <div>${book.isbn || '-'}</div>
                    </div>
                    <div class="info-row" style="display: flex; padding: 8px 0;">
                        <div style="width: 80px; font-weight: 500;">分类：</div>
                        <div>${book.category || '-'}</div>
                    </div>
                    <div class="info-row" style="display: flex; padding: 8px 0;">
                        <div style="width: 80px; font-weight: 500;">库存：</div>
                        <div>${book.availableStock || 0}</div>
                    </div>
                    <div class="info-row" style="display: flex; padding: 8px 0;">
                        <div style="width: 80px; font-weight: 500;">状态：</div>
                        <div>${book.status}</div>
                    </div>
                `;
                document.getElementById('bookDetailContent').innerHTML = content;
                document.getElementById('bookDetailModal').style.display = 'flex';
            } else {
                showWarning('未找到图书信息');
            }
        }
    }).catch(err => {
        console.error('获取图书详情失败:', err);
       showError('获取图书详情失败');
    });
}

function closeBookDetailModal() {
    document.getElementById('bookDetailModal').style.display = 'none';
}
    function searchBooks() { loadBooks(document.getElementById('keyword').value); }

    function showAddModal() {
        document.getElementById('modalTitle').innerText = '新增图书';
        document.getElementById('bookId').value = '';
        document.querySelectorAll('#modal input').forEach(i => i.value = '');
        document.getElementById('bookStock').value = '1';
        setDateSelectors(null);
        document.getElementById('modal').style.display = 'flex';
    }

    function editBook(id) {
        axios.get('/admin/books/list').then(res => {
            const b = res.data.data.find(x => x.bookId === id);
            if(b) {
                document.getElementById('modalTitle').innerText = '编辑图书';
                document.getElementById('bookId').value = b.bookId;
                document.getElementById('bookName').value = b.bookName;
                document.getElementById('bookAuthor').value = b.author;
                document.getElementById('bookPublisher').value = b.publisher || '';
                document.getElementById('bookCategory').value = b.category || '';
                document.getElementById('bookIsbn').value = b.isbn || '';
                document.getElementById('bookStock').value = b.availableStock || 1;
                setDateSelectors(b.publishDate);
                document.getElementById('modal').style.display = 'flex';
            }
        });
    }

function saveBook() {
    // 1. 获取表单值并去除首尾空格
    var bookId = document.getElementById('bookId').value || null;
    var bookName = document.getElementById('bookName').value.trim();
    var author = document.getElementById('bookAuthor').value.trim();
    var publisher = document.getElementById('bookPublisher').value.trim();
    var category = document.getElementById('bookCategory').value.trim();
    var isbn = document.getElementById('bookIsbn').value.trim();
    var stock = parseInt(document.getElementById('bookStock').value);

    // 2. 必填校验：书名（1~100字符）
    if (!bookName) {
        showWarning('请填写书名');
        return;
    }
    if (bookName.length > 100) {
        showWarning('书名不能超过100个字符');
        return;
    }

    // 3. 必填校验：作者（1~50字符）
    if (!author) {
        showWarning('请填写作者');
        return;
    }
    if (author.length > 50) {
        showWarning('作者名不能超过50个字符');
        return;
    }

    // 4. 出版社（可选，最多50字符）
    if (publisher && publisher.length > 50) {
        showWarning('出版社名称不能超过50个字符');
        return;
    }

    // 5. 分类（可选，最多30字符）
    if (category && category.length > 30) {
        showWarning('分类名称不能超过30个字符');
        return;
    }

    // 6. ISBN 格式校验（核心）
    if (isbn) {
        // 先去除所有连字符
        var cleanIsbn = isbn.replace(/-/g, '');
        // 长度校验：10~20位（不含连字符）
        if (cleanIsbn.length < 10 || cleanIsbn.length > 20) {
            showWarning('ISBN 长度必须在 10~20 位之间（不含连字符）');
            return;
        }
        // 字符校验：只能包含数字和字母 X（大小写均可）
        if (!/^[0-9Xx]+$/.test(cleanIsbn)) {
            showWarning('ISBN 只能包含数字和字母 X（不区分大小写）');
            return;
        }
    }

    // 7. 库存校验（必须 >= 0）
    if (isNaN(stock) || stock < 0) {
        showWarning('库存数量不能小于0');
        return;
    }

    // 8. 组装数据对象
    var book = {
        bookId: bookId,
        bookName: bookName,
        author: author,
        publisher: publisher || null,
        category: category || null,
        isbn: isbn || null,
        publishDate: document.getElementById('publishDate').value || null,
        totalStock: stock,
        availableStock: stock
    };

    // 9. 发送请求（保持原有逻辑不变）
    var url = book.bookId ? '/admin/books/update' : '/admin/books/add';
    var method = book.bookId ? 'put' : 'post';
    axios[method](url, book).then(function(res) {
        closeModal();
        if (!book.bookId && res && res.data && res.data.code === 200 && res.data.data && res.data.data.bookId) {
            var keyword = document.getElementById('keyword') ? document.getElementById('keyword').value : '';
            axios.get('/admin/books/find-page', {
                params: { bookId: res.data.data.bookId, keyword: keyword, pageSize: 10 }
            }).then(function(pageRes) {
                if (pageRes.data.code === 200) {
                    loadBooks(keyword, pageRes.data.data);
                } else {
                    loadBooks(keyword, 1);
                }
            });
        } else {
            var keyword = document.getElementById('keyword') ? document.getElementById('keyword').value : '';
            loadBooks(keyword, bookCurrentPage);
        }
        showSuccess(book.bookId ? '修改成功' : '新增成功');
    }).catch(function(err) {
        showError('操作失败：' + (err.response?.data?.message || err.message));
    });
}

    function deleteBook(id) {
        if(confirm('确定删除？')) {
            var currentKeyword = document.getElementById('keyword') ? document.getElementById('keyword').value : '';
            var currentPage = (typeof bookCurrentPage !== 'undefined') ? bookCurrentPage : 1;
            axios.delete('/admin/books/delete/' + id).then(function(res) {
                if (res.data && res.data.code === 200) {
                    loadBooks(currentKeyword, currentPage);
                } else {
                    showError(res.data ? res.data.msg || res.data.message : '删除失败');
                }
            }).catch(function(err) {
                showError('删除失败：' + (err.response?.data?.msg || err.response?.data?.message || err.message));
            });
        }
    }

    function closeModal() { document.getElementById('modal').style.display = 'none'; }

    function importBooks(fileInput) {
        if (!fileInput.files || fileInput.files.length === 0) return;

        var file = fileInput.files[0];
        var formData = new FormData();
        formData.append('file', file);

        axios.post('/admin/books/import', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        }).then(res => {
            if (res.data.code === 200) {
                showSuccess(res.data.message || '导入成功');
                loadBooks();
            } else {
                showError(res.data.message || '导入失败');
            }
            fileInput.value = '';
        }).catch(err => {
            showError('导入失败：' + (err.response?.data?.message || err.message));
            fileInput.value = '';
        });
    }

    function setDateSelectors(dateStr) {
        if (!dateStr) {
            document.getElementById('publishDate').value = '';
            return;
        }
        var d = new Date(dateStr);
        if (!isNaN(d.getTime())) {
            document.getElementById('publishDate').value = d.toISOString().split('T')[0];
        }
    }
    loadBooks();