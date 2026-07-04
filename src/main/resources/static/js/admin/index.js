    function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); document.querySelector('.sidebar-overlay').style.display = document.getElementById('sidebar').classList.contains('open') ? 'block' : 'none'; }
    function closeSidebar() { document.getElementById('sidebar').classList.remove('open'); document.querySelector('.sidebar-overlay').style.display = 'none'; }

    function displayCurrentDate() {
        const now = new Date();
        document.getElementById('currentDate').innerText = `${now.getFullYear()}年${now.getMonth()+1}月${now.getDate()}日 ${['周日','周一','周二','周三','周四','周五','周六'][now.getDay()]}`;
    }

    function loadStats() {
        axios.get('/admin/stats').then(res => {
            if (res.data.code === 200) {
                const s = res.data.data;
                document.getElementById('totalStock').innerText = s.totalStock || 0;
                document.getElementById('todayBorrowCount').innerText = s.todayBorrowCount || 0;
                document.getElementById('borrowedCount').innerText = s.borrowedCount || 0;
                document.getElementById('overdueCount').innerText = s.overdueCount || 0;
                document.getElementById('readerCount').innerText = s.readerCount || 0;
                document.getElementById('categoryCount').innerText = s.categoryCount || 0;
                document.getElementById('availableBooks').innerText = (s.totalStock - s.borrowedCount) || 0;

                // 渲染借阅排行榜
                if (s.borrowRanking && s.borrowRanking.length > 0) {
                    const rankingList = document.getElementById('borrowRankingList');
                    let html = '<div style="max-height: 260px; overflow-y: auto;">';
                    s.borrowRanking.forEach((item, index) => {
                        const medal = index === 0 ? '🥇' : (index === 1 ? '🥈' : (index === 2 ? '🥉' : `${index + 1}`));
                        const medalColor = index === 0 ? '#ffd700' : (index === 1 ? '#c0c0c0' : (index === 2 ? '#cd7f32' : '#999'));
                        html += `
                            <div class="ranking-item" style="display: flex; align-items: center; padding: 10px 0; border-bottom: 1px solid #eee;">
                                <div style="width: 35px; font-weight: bold; font-size: 18px; color: ${medalColor};">${medal}</div>
                                <div style="flex: 1;">
                                    <div style="font-weight: 500; cursor: pointer; color: #667eea;" onclick="window.location.href='/admin/books'">${item.bookName}</div>
                                    <div style="font-size: 12px; color: #999;">${item.author}</div>
                                </div>
                                <div style="background: #667eea; color: white; padding: 4px 12px; border-radius: 20px; font-size: 12px;">借阅 ${item.borrowCount} 次</div>
                            </div>
                        `;
                    });
                    html += '</div>';
                    rankingList.innerHTML = html;
                } else {
                    document.getElementById('borrowRankingList').innerHTML = '<div style="text-align: center; padding: 20px; color: #999;"><i class="fas fa-inbox"></i> 暂无借阅数据</div>';
                }
            }
        });
    }

    displayCurrentDate(); loadStats(); setInterval(loadStats, 30000);
