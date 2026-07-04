    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }

var bookCurrentPage = 1;
var bookTotalPages = 1;
var currentBooksData = [];

function loadBooks(keyword = '', pageNum = 1) {
    let url = `/reader/books/list?pageNum=${pageNum}&pageSize=10`;
    if (keyword) {
        url += '&keyword=' + encodeURIComponent(keyword);
    }
    axios.get(url).then(res => {
        const tbody = document.getElementById('bookTableBody');
        tbody.innerHTML = '';
        const data = res.data.data;
        const books = data.list;

        // 保存当前数据供弹窗使用
        currentBooksData = books;

        if (books.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" style="text-align: center; padding: 40px; color: #999;"><i class="fas fa-inbox"></i> 暂无图书数据</td></tr>';
            document.getElementById('bookPagination').innerHTML = '';
            return;
        }

        bookCurrentPage = data.pageNum;
        bookTotalPages = data.totalPages;

        books.forEach(book => {
            const row = tbody.insertRow();
            row.insertCell(0).innerHTML = `<a href="javascript:void(0)" onclick="showBookDetail(${book.bookId})" class="book-link"><i class="fas fa-book"></i> ${book.bookName}</a>`;
            row.insertCell(1).innerHTML = `<i class="fas fa-user-edit"></i> ${book.author}`;
            row.insertCell(2).innerText = book.publisher || '-';
            row.insertCell(3).innerText = book.publishDate ? book.publishDate.substring(0, 10) : '-';
            row.insertCell(4).innerText = book.category || '-';
            row.insertCell(5).innerHTML = `<span class="status-badge ${book.status === '可借' ? 'status-available' : 'status-borrowed'}">${book.status}</span>`;
        });

        renderBookPagination(keyword);
    }).catch(err => {
        console.error('加载图书失败:', err);
    });
}

function renderBookPagination(keyword) {
    var pagination = document.getElementById('bookPagination');
    if (bookTotalPages <= 1) {
        pagination.innerHTML = '';
        return;
    }

    var html = `
        <button onclick="loadBooks('${keyword}', ${bookCurrentPage - 1})" ${bookCurrentPage === 1 ? 'disabled' : ''}>上一页</button>
        <span>第 ${bookCurrentPage} 页 | 当前共有 ${bookTotalPages} 页</span>
        <button onclick="loadBooks('${keyword}', ${bookCurrentPage + 1})" ${bookCurrentPage === bookTotalPages ? 'disabled' : ''}>下一页</button>
        <span>跳转到</span>
        <input type="number" id="readerBookPageInput" min="1" max="${bookTotalPages}" value="${bookCurrentPage}" onkeypress="if(event.key === 'Enter') jumpToReaderBookPage('${keyword}')">
        <button onclick="jumpToReaderBookPage('${keyword}')">跳转</button>
    `;
    pagination.innerHTML = html;
}

function jumpToReaderBookPage(keyword) {
    var input = document.getElementById('readerBookPageInput');
    var pageNum = parseInt(input.value);
    if (pageNum < 1) pageNum = 1;
    if (pageNum > bookTotalPages) pageNum = bookTotalPages;
    loadBooks(keyword, pageNum);
}

function searchBooks() { loadBooks(document.getElementById('keyword').value, 1); }

function clearSearch() {
    document.getElementById('keyword').value = '';
    loadBooks('', 1);
}

// ========== 图书详情弹窗 ==========
function showBookDetail(bookId) {
    // 先从当前列表数据中查找
    var book = currentBooksData.find(function(b) { return b.bookId === bookId; });

    if (book) {
        renderBookDetail(book);
        document.getElementById('bookDetailModal').style.display = 'flex';
    } else {
        // 如果当前列表没有，从后端获取所有数据
        axios.get('/reader/books/list?pageNum=1&pageSize=1000').then(function(res) {
            if (res.data.code === 200) {
                var allBooks = res.data.data.list || [];
                var found = allBooks.find(function(b) { return b.bookId === bookId; });
                if (found) {
                    renderBookDetail(found);
                    document.getElementById('bookDetailModal').style.display = 'flex';
                } else {
                    showWarning('未找到图书信息');
                }
            } else {
                showWarning('未找到图书信息');
            }
        }).catch(function(err) {
            console.error('获取图书详情失败:', err);
            showWarning('获取图书详情失败');
        });
    }
}

function renderBookDetail(book) {
    var content = `
        <div class="info-row">
            <div class="info-label">书名：</div>
            <div class="info-value">${book.bookName}</div>
        </div>
        <div class="info-row">
            <div class="info-label">作者：</div>
            <div class="info-value">${book.author}</div>
        </div>
        <div class="info-row">
            <div class="info-label">出版社：</div>
            <div class="info-value">${book.publisher || '-'}</div>
        </div>
        <div class="info-row">
            <div class="info-label">出版日期：</div>
            <div class="info-value">${book.publishDate ? new Date(book.publishDate).toISOString().slice(0,10) : '-'}</div>
        </div>
        <div class="info-row">
            <div class="info-label">分类：</div>
            <div class="info-value">${book.category || '-'}</div>
        </div>
        <div class="info-row">
            <div class="info-label">ISBN：</div>
            <div class="info-value">${book.isbn || '-'}</div>
        </div>
        <div class="info-row">
            <div class="info-label">库存：</div>
            <div class="info-value">${book.availableStock || 0} 本</div>
        </div>
        <div class="info-row">
            <div class="info-label">状态：</div>
            <div class="info-value"><span class="status-badge ${book.status === '可借' ? 'status-available' : 'status-borrowed'}">${book.status}</span></div>
        </div>
    `;
    document.getElementById('bookDetailContent').innerHTML = content;
}

function closeBookDetailModal() {
    document.getElementById('bookDetailModal').style.display = 'none';
}

// 点击弹窗外部关闭
document.getElementById('bookDetailModal').addEventListener('click', function(e) {
    if (e.target === this) {
        closeBookDetailModal();
    }
});

loadBooks();