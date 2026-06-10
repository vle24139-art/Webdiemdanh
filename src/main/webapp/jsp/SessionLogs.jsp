<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chi Tiết Điểm Danh - ${sessionName}</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-50 p-4 md:p-8 min-h-screen font-sans">

    <div class="max-w-5xl mx-auto">
        <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 bg-white p-6 rounded-2xl shadow-sm border border-gray-200">
            <div>
                <h1 class="text-2xl font-bold text-gray-800 tracking-tight flex items-center gap-3">
                    <img src="${pageContext.request.contextPath}/images/logo.png" alt="Logo" class="h-8 object-contain">
                    Chi Tiết Điểm Danh
                </h1>
                <p class="text-gray-500 mt-1 font-medium">
                    Buổi học: <span class="text-blue-600 font-bold">${sessionName}</span> | 
                    Lớp: <span class="font-bold">${courseClassId}</span>
                </p>
            </div>
            <div class="mt-4 md:mt-0 flex gap-3">
                <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_sessions&courseClassId=${courseClassId}"
                   class="bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold py-2.5 px-5 rounded-xl border border-gray-300 transition flex items-center gap-2 shadow-sm">
                    <i class="fa-solid fa-arrow-left"></i> Trở về lộ trình
                </a>
            </div>
        </div>

        <c:if test="${not empty sessionScope.message}">
            <div id="toastAlert" class="bg-green-100 border border-green-400 text-green-700 px-4 py-3 rounded-xl relative mb-6 flex items-center shadow-sm transition-opacity duration-500">
                <i class="fa-solid fa-circle-check mr-2 text-xl"></i>
                <span class="font-medium">${sessionScope.message}</span>
                <button onclick="document.getElementById('toastAlert').style.display='none'" class="absolute right-3 top-3 text-green-700 hover:text-green-900">
                    <i class="fa-solid fa-xmark"></i>
                </button>
            </div>
            <c:remove var="message" scope="session" />
            <script>
                setTimeout(() => {
                    const alert = document.getElementById('toastAlert');
                    if(alert) {
                        alert.style.opacity = '0';
                        setTimeout(() => alert.style.display = 'none', 500);
                    }
                }, 4000);
            </script>
        </c:if>

        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden">
            
            <div class="bg-blue-50 px-6 py-4 border-b border-blue-100 flex flex-col sm:flex-row justify-between items-center gap-4">
                <h3 class="font-bold text-blue-800 uppercase tracking-wider text-sm flex-shrink-0">
                    <i class="fa-solid fa-list-check mr-2"></i>Danh sách Sinh Viên
                </h3>
                
                <form action="${pageContext.request.contextPath}/AttendanceServlet" method="GET" class="w-full sm:w-auto relative flex">
                    <input type="hidden" name="action" value="view_session_logs">
                    <input type="hidden" name="sessionId" value="${param.sessionId}">
                    <input type="hidden" name="sessionName" value="${param.sessionName}">
                    <input type="hidden" name="courseClassId" value="${courseClassId}">
                    
                    <div class="relative w-full sm:w-[350px]">
                        <input type="text" id="searchInput" name="searchQuery" autocomplete="off" value="${searchQuery}" 
                               class="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-l-xl text-sm font-medium focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 transition shadow-sm"
                               placeholder="Gõ tên hoặc mã SV...">
                        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-gray-400">
                            <i class="fa-solid fa-magnifying-glass"></i>
                        </div>
                        
                        <ul id="suggestionBox" class="absolute z-50 w-full bg-white border border-gray-200 rounded-lg shadow-xl mt-1 hidden max-h-60 overflow-y-auto divide-y divide-gray-100 text-left">
                        </ul>
                    </div>
                    
                    <button type="submit" class="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2 rounded-r-xl shadow-sm transition font-bold text-sm">
                        Tìm
                    </button>
                    
                    <c:if test="${not empty searchQuery}">
                        <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_session_logs&sessionId=${param.sessionId}&sessionName=${param.sessionName}&courseClassId=${courseClassId}" 
                           class="ml-2 bg-gray-200 hover:bg-gray-300 text-gray-700 px-3 py-2 rounded-xl shadow-sm transition flex items-center" title="Xóa tìm kiếm">
                            <i class="fa-solid fa-xmark"></i>
                        </a>
                    </c:if>
                </form>
            </div>

            <form action="${pageContext.request.contextPath}/AttendanceServlet" method="POST">
                <input type="hidden" name="action" value="save_manual">
                <input type="hidden" name="sessionId" value="${param.sessionId}">
                <input type="hidden" name="courseClassId" value="${courseClassId}">
                <input type="hidden" name="sessionName" value="${sessionName}">
                <input type="hidden" name="searchQuery" value="${searchQuery}">

                <div class="overflow-x-auto w-full">
                    <table class="min-w-full divide-y divide-gray-200">
                        <thead class="bg-gray-50">
                            <tr>
                                <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider w-16">STT</th>
                                <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider min-w-[250px]">Thông Tin Sinh Viên</th>
                                <th class="px-6 py-3 text-center text-xs font-bold text-gray-500 uppercase tracking-wider w-48 min-w-[150px]">Trạng Thái</th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-200">
                            <c:forEach var="log" items="${logs}" varStatus="loop">
                                <tr class="hover:bg-blue-50/50 transition duration-150">
                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-bold">
                                        ${startIndex + loop.index + 1}
                                        <input type="hidden" name="studentIds" value="${log.studentId}">
                                    </td>
                                    <td class="px-6 py-4 min-w-[250px] whitespace-normal">
                                        <div class="flex items-center">
                                            <div class="flex-shrink-0 h-10 w-10">
                                                <div class="h-10 w-10 rounded-full bg-indigo-100 text-indigo-600 flex items-center justify-center font-bold text-lg">
                                                    ${not empty log.studentName ? log.studentName.substring(0,1).toUpperCase() : 'S'}
                                                </div>
                                            </div>
                                            <div class="ml-4">
                                                <div class="text-sm font-bold text-gray-900">${log.studentName}</div>
                                                <div class="text-xs text-gray-500 font-mono">${log.studentId}</div>
                                            </div>
                                        </div>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap text-center">
                                        <c:choose>
                                            <c:when test="${isClassLocked}">
                                                <span class="px-4 py-2 inline-flex text-sm leading-5 font-bold rounded-lg 
                                                      ${log.status == 'Có mặt' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}">
                                                    ${log.status == 'Có mặt' ? '<i class="fa-solid fa-check mr-2 mt-1"></i> CÓ MẶT' : '<i class="fa-solid fa-xmark mr-2 mt-1"></i> VẮNG MẶT'}
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <select name="status_${log.studentId}" class="w-full text-sm font-bold border rounded-lg px-3 py-2 outline-none focus:ring-2 focus:ring-blue-500 transition cursor-pointer 
                                                        ${log.status == 'Có mặt' ? 'bg-green-50 text-green-700 border-green-300' : 'bg-red-50 text-red-700 border-red-300'}">
                                                    <option value="PRESENT" class="text-green-700 font-bold" ${log.status == 'Có mặt' ? 'selected' : ''}>CÓ MẶT</option>
                                                    <option value="ABSENT" class="text-red-700 font-bold" ${log.status == 'Vắng' ? 'selected' : ''}>VẮNG MẶT</option>
                                                </select>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                            
                            <c:if test="${empty logs}">
                                <tr>
                                    <td colspan="3" class="px-6 py-12 text-center text-gray-500 italic">
                                        <i class="fa-solid fa-magnifying-glass text-3xl mb-2 text-gray-300 block"></i>
                                        Không tìm thấy kết quả nào khớp với yêu cầu tìm kiếm.
                                    </td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>

                <c:if test="${totalPages > 1}">
                    <div class="bg-white px-6 py-4 border-t border-gray-200 flex items-center justify-between">
                        <div class="text-sm text-gray-500 font-medium hidden md:block">
                            Trang <span class="font-bold text-gray-900">${currentPage}</span> / ${totalPages}
                        </div>
                        <div class="flex gap-2 w-full justify-center md:w-auto md:justify-end">
                            <c:choose>
                                <c:when test="${currentPage > 1}">
                                    <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_session_logs&sessionId=${param.sessionId}&sessionName=${param.sessionName}&page=${currentPage - 1}&searchQuery=${searchQuery}" 
                                       class="px-4 py-2 border border-gray-300 text-gray-700 font-bold rounded-lg hover:bg-gray-50 transition">
                                       <i class="fa-solid fa-chevron-left mr-1"></i> Trước
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <button type="button" disabled class="px-4 py-2 border border-gray-200 text-gray-300 font-bold rounded-lg cursor-not-allowed">
                                        <i class="fa-solid fa-chevron-left mr-1"></i> Trước
                                    </button>
                                </c:otherwise>
                            </c:choose>

                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_session_logs&sessionId=${param.sessionId}&sessionName=${param.sessionName}&page=${i}&searchQuery=${searchQuery}" 
                                   class="px-4 py-2 border ${currentPage == i ? 'bg-blue-600 text-white border-blue-600 shadow-sm' : 'border-gray-300 text-gray-700 hover:bg-gray-50'} font-bold rounded-lg transition hidden sm:inline-block">
                                    ${i}
                                </a>
                            </c:forEach>

                            <c:choose>
                                <c:when test="${currentPage < totalPages}">
                                    <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_session_logs&sessionId=${param.sessionId}&sessionName=${param.sessionName}&page=${currentPage + 1}&searchQuery=${searchQuery}" 
                                       class="px-4 py-2 border border-gray-300 text-gray-700 font-bold rounded-lg hover:bg-gray-50 transition">
                                       Sau <i class="fa-solid fa-chevron-right ml-1"></i>
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <button type="button" disabled class="px-4 py-2 border border-gray-200 text-gray-300 font-bold rounded-lg cursor-not-allowed">
                                        Sau <i class="fa-solid fa-chevron-right ml-1"></i>
                                    </button>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </c:if>

                <c:if test="${totalCount > 0}">
                    <div class="bg-gray-50 px-6 py-4 border-t border-gray-200 flex flex-col md:flex-row items-center justify-between gap-4">
                        <div class="text-sm text-gray-500">
                            Tìm thấy: <strong>${totalCount}</strong> kết quả (Trong đó Có mặt: <span class="text-green-600 font-bold">${presentCount}</span> | Vắng: <span class="text-red-600 font-bold">${absentCount}</span>)
                        </div>
                        
                        <c:if test="${not isClassLocked}">
                            <button type="submit" class="w-full md:w-auto bg-blue-600 hover:bg-blue-700 text-white font-bold py-2.5 px-6 rounded-xl shadow-md transition flex items-center justify-center gap-2">
                                <i class="fa-solid fa-floppy-disk"></i> Lưu Thay Đổi
                            </button>
                        </c:if>
                    </div>
                </c:if>

            </form>
        </div>
    </div>

    <script>
        const allStudents = [
            <c:forEach var="stu" items="${allStudentsForDropdown}">
                { id: "${stu.studentId}", name: "${stu.studentName}" },
            </c:forEach>
        ];

        const searchInput = document.getElementById('searchInput');
        const suggestionBox = document.getElementById('suggestionBox');

        searchInput.addEventListener('input', function() {
            const val = this.value.trim().toLowerCase();
            suggestionBox.innerHTML = ''; 
            
            if (val.length === 0) {
                suggestionBox.classList.add('hidden');
                return;
            }

            const filtered = allStudents.filter(stu => 
                stu.id.toLowerCase().includes(val) || 
                stu.name.toLowerCase().includes(val)
            ).slice(0, 8); 

            if (filtered.length > 0) {
                filtered.forEach(stu => {
                    const li = document.createElement('li');
                    li.className = 'px-4 py-2.5 hover:bg-blue-50 cursor-pointer text-sm text-gray-700 transition flex items-center gap-2';
                    li.innerHTML = '<i class="fa-solid fa-user text-gray-400 text-xs"></i> <span class="font-bold text-gray-900">' + stu.name + '</span>';
                    
                    li.onclick = () => {
                        searchInput.value = stu.name;
                        suggestionBox.classList.add('hidden');
                    };
                    suggestionBox.appendChild(li);
                });
                suggestionBox.classList.remove('hidden');
            } else {
                const li = document.createElement('li');
                li.className = 'px-4 py-3 text-sm text-gray-500 italic text-center';
                li.textContent = 'Không tìm thấy sinh viên phù hợp';
                suggestionBox.appendChild(li);
                suggestionBox.classList.remove('hidden');
            }
        });

        document.addEventListener('click', function(e) {
            if (e.target !== searchInput && e.target !== suggestionBox) {
                suggestionBox.classList.add('hidden');
            }
        });
    </script>
</body>
</html>
