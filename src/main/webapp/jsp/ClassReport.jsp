<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Báo Cáo Điểm Danh - ${courseClassId}</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-100 p-4 md:p-8 min-h-screen font-sans">
    
    <div class="max-w-7xl mx-auto">
       <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 bg-white p-6 rounded-2xl shadow-sm border border-gray-200">
    <div>
        <h1 class="text-3xl font-extrabold text-gray-800 tracking-tight flex items-center gap-3">
            <img src="${pageContext.request.contextPath}/images/logo.png"
                 alt="Logo"
                 class="h-10 object-contain">
            Báo Cáo Tình Hình Học Tập
        </h1>
        <p class="text-gray-500 mt-1 font-medium">
            Lớp: <span class="text-indigo-600 font-bold">${courseClassId}</span> - ${courseName}
        </p>
    </div>
    <div class="mt-4 md:mt-0 flex gap-3">
        <button type="button"
                onclick="document.getElementById('exportModal').classList.remove('hidden')"
                class="bg-green-600 hover:bg-green-700 text-white font-bold py-2.5 px-5 rounded-xl shadow-md transition flex items-center gap-2">
            <i class="fa-solid fa-file-excel text-lg"></i> Cấu hình Xuất Excel
        </button>
        
        <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_sessions&courseClassId=${courseClassId}"
           class="bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold py-2.5 px-5 rounded-xl border border-gray-300 transition flex items-center gap-2">
            <i class="fa-solid fa-arrow-left"></i> Trở về
        </a>
    </div>
</div>

        <div class="grid grid-cols-1 md:grid-cols-4 gap-6 mb-6">
            
            <div class="bg-white p-5 rounded-2xl border border-gray-200 shadow-sm flex items-center">
                <div class="w-14 h-14 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 text-2xl mr-4"><i class="fa-solid fa-layer-group"></i></div>
                <div>
                    <p class="text-sm text-gray-500 font-bold uppercase">Tiến Độ Lớp Học</p>
                    <p class="text-2xl font-black text-gray-800">${conductedSessions} <span class="text-lg font-bold text-gray-400">/ ${totalSessions}</span></p>
                </div>
            </div>
            
            <div class="bg-white p-5 rounded-2xl border border-gray-200 shadow-sm flex items-center">
                <div class="w-14 h-14 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 text-2xl mr-4"><i class="fa-solid fa-users"></i></div>
                <div>
                    <p class="text-sm text-gray-500 font-bold uppercase">Tổng Sĩ Số</p>
                    <p class="text-2xl font-black text-gray-800">${totalRecords} <span class="text-sm font-medium text-gray-400">SV</span></p>
                </div>
            </div>

            <div class="bg-white p-5 rounded-2xl border-l-4 border-l-green-500 shadow-sm flex items-center">
                <div class="w-14 h-14 rounded-full bg-green-100 flex items-center justify-center text-green-600 text-2xl mr-4"><i class="fa-solid fa-user-check"></i></div>
                <div>
                    <p class="text-sm text-green-600 font-bold uppercase">Đủ Điều Kiện Thi</p>
                    <p class="text-2xl font-black text-green-700">${eligibleCount} <span class="text-sm font-medium opacity-70">SV</span></p>
                </div>
            </div>

            <div class="bg-white p-5 rounded-2xl border-l-4 border-l-red-500 shadow-sm flex items-center">
                <div class="w-14 h-14 rounded-full bg-red-100 flex items-center justify-center text-red-600 text-2xl mr-4"><i class="fa-solid fa-user-xmark"></i></div>
                <div>
                    <p class="text-sm text-red-600 font-bold uppercase">Cấm Thi (Vắng > 20%)</p>
                    <p class="text-2xl font-black text-red-700">${bannedCount} <span class="text-sm font-medium opacity-70">SV</span></p>
                </div>
            </div>
        </div>

        <div class="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden">
            <div class="bg-gray-50 px-6 py-4 border-b border-gray-200 flex justify-between items-center">
                <h3 class="font-bold text-gray-700 uppercase tracking-wider text-sm"><i class="fa-solid fa-list-ol mr-2"></i>Chi Tiết Điểm Danh</h3>
                <div class="flex items-center gap-3">
                    <c:if test="${totalPages > 0}">
                        <span class="text-xs font-bold text-gray-500">Trang ${currentPage}/${totalPages}</span>
                    </c:if>
                    <span class="bg-yellow-100 text-yellow-800 text-xs font-bold px-3 py-1 rounded-full"><i class="fa-solid fa-triangle-exclamation mr-1"></i> Quy chế: Vắng > 20% cấm thi</span>
                </div>
            </div>
            
            <div class="overflow-x-auto">
                <table class="min-w-full divide-y divide-gray-200">
                    <thead class="bg-gray-50">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider w-12">STT</th>
                            <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider">Thông Tin Sinh Viên</th>
                            <th class="px-6 py-3 text-center text-xs font-bold text-gray-500 uppercase tracking-wider">Có Mặt</th>
                            <th class="px-6 py-3 text-center text-xs font-bold text-gray-500 uppercase tracking-wider">Vắng Mặt</th>
                            <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider w-48">Tỷ Lệ Vắng</th>
                            <th class="px-6 py-3 text-center text-xs font-bold text-gray-500 uppercase tracking-wider">Trạng Thái</th>
                        </tr>
                    </thead>
                    <tbody class="bg-white divide-y divide-gray-200">
                        <c:forEach var="r" items="${reportList}" varStatus="loop">
                            <tr class="hover:bg-gray-50 transition ${not r.isEligible ? 'bg-red-50/50' : ''}">
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-bold">${startOrder + loop.index}</td>
                                
                                <td class="px-6 py-4 whitespace-nowrap">
                                    <div class="flex items-center">
                                        <div class="flex-shrink-0 h-10 w-10">
                                            <div class="h-10 w-10 rounded-full ${r.isEligible ? 'bg-indigo-100 text-indigo-600' : 'bg-red-100 text-red-600'} flex items-center justify-center font-bold text-lg">
                                                ${not empty r.studentName ? r.studentName.substring(0,1).toUpperCase() : 'S'}
                                            </div>
                                        </div>
                                        <div class="ml-4">
                                            <div class="text-sm font-bold text-gray-900">${r.studentName}</div>
                                            <div class="text-xs text-gray-500 font-mono">
                                                ${r.studentId} 
                                                <c:if test="${not empty r.studentClass}">• <span class="font-sans font-medium">${r.studentClass}</span></c:if>
                                            </div>
                                        </div>
                                    </div>
                                </td>
                                
                                <td class="px-6 py-4 whitespace-nowrap text-center">
                                    <span class="text-lg font-black text-green-600">${r.presentCount}</span>
                                </td>
                                
                                <td class="px-6 py-4 whitespace-nowrap text-center">
                                    <span class="text-lg font-black ${r.absentCount > 0 ? 'text-red-500' : 'text-gray-400'}">${r.absentCount}</span>
                                </td>

                                <td class="px-6 py-4 whitespace-nowrap">
                                    <div class="flex items-center justify-between mb-1">
                                        <span class="text-xs font-bold ${not r.isEligible ? 'text-red-600' : 'text-gray-600'}">${r.absentRate}%</span>
                                    </div>
                                    <div class="w-full bg-gray-200 rounded-full h-2.5 shadow-inner">
                                        <div class="h-2.5 rounded-full ${r.absentRate <= 10 ? 'bg-green-500' : (r.absentRate <= 20 ? 'bg-yellow-400' : 'bg-red-600')}" 
                                             style="width: ${r.absentRate > 100 ? 100 : r.absentRate}%"></div>
                                    </div>
                                </td>

                                <td class="px-6 py-4 whitespace-nowrap text-center">
                                    <c:choose>
                                        <c:when test="${r.isEligible}">
                                            <span class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-md text-xs font-bold bg-green-100 text-green-700 border border-green-200">
                                                <i class="fa-solid fa-check"></i> Đủ Điều Kiện
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-md text-xs font-black bg-red-100 text-red-700 border border-red-300 animate-pulse">
                                                <i class="fa-solid fa-ban"></i> CẤM THI
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                        
                        <c:if test="${empty reportList}">
                            <tr>
                                <td colspan="6" class="px-6 py-12 text-center text-gray-500 italic">
                                    <i class="fa-regular fa-folder-open text-3xl mb-2 text-gray-300 block"></i>
                                    Lớp học chưa có dữ liệu điểm danh hoặc chưa có sinh viên nào.
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
            <c:if test="${totalPages > 1}">
                <div class="px-6 py-4 bg-gray-50 border-t border-gray-200 flex flex-col md:flex-row items-center justify-between gap-3">
                    <p class="text-sm text-gray-500 font-medium">
                        Hiển thị ${startOrder} - ${startOrder + reportList.size() - 1} trong ${totalRecords} sinh viên
                    </p>
                    <div class="inline-flex rounded-lg shadow-sm overflow-hidden border border-gray-300">
                        <c:choose>
                            <c:when test="${currentPage > 1}">
                                <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_report&classId=${courseClassId}&page=${currentPage - 1}"
                                   class="px-4 py-2 bg-white text-sm font-bold text-gray-600 hover:bg-gray-100 border-r border-gray-300">
                                    <i class="fa-solid fa-chevron-left mr-1"></i> Trước
                                </a>
                            </c:when>
                            <c:otherwise>
                                <span class="px-4 py-2 bg-gray-100 text-sm font-bold text-gray-400 border-r border-gray-300 cursor-not-allowed">
                                    <i class="fa-solid fa-chevron-left mr-1"></i> Trước
                                </span>
                            </c:otherwise>
                        </c:choose>

                        <c:forEach begin="1" end="${totalPages}" var="i">
                            <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_report&classId=${courseClassId}&page=${i}"
                               class="px-3 py-2 text-sm font-bold border-r border-gray-300 ${i == currentPage ? 'bg-indigo-600 text-white' : 'bg-white text-gray-600 hover:bg-gray-100'}">
                                ${i}
                            </a>
                        </c:forEach>

                        <c:choose>
                            <c:when test="${currentPage < totalPages}">
                                <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_report&classId=${courseClassId}&page=${currentPage + 1}"
                                   class="px-4 py-2 bg-white text-sm font-bold text-gray-600 hover:bg-gray-100">
                                    Sau <i class="fa-solid fa-chevron-right ml-1"></i>
                                </a>
                            </c:when>
                            <c:otherwise>
                                <span class="px-4 py-2 bg-gray-100 text-sm font-bold text-gray-400 cursor-not-allowed">
                                    Sau <i class="fa-solid fa-chevron-right ml-1"></i>
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </c:if>
        </div>
    </div>
                <div id="exportModal" class="hidden fixed inset-0 bg-gray-900 bg-opacity-60 z-50 flex items-center justify-center backdrop-blur-sm transition-opacity">
        <div class="bg-white rounded-2xl shadow-2xl w-full max-w-md mx-4 overflow-hidden">
            <div class="bg-green-600 px-6 py-4 flex justify-between items-center">
                <h2 class="text-white font-bold text-xl"><i class="fa-solid fa-file-excel mr-2"></i>Cấu Hình Báo Cáo</h2>
                <button type="button" onclick="document.getElementById('exportModal').classList.add('hidden')" class="text-white hover:text-red-200 text-3xl leading-none">&times;</button>
            </div>
            
            <form action="${pageContext.request.contextPath}/ExportExcelServlet" method="GET" class="p-6">
                <input type="hidden" name="classId" value="${courseClassId}">
                
                <div class="mb-4">
                    <label class="block text-sm font-bold text-gray-700 mb-1">Tên Cán Bộ Giảng Dạy</label>
                    <input type="text" name="teacherName" placeholder="Ví dụ: Nguyễn Văn A (bỏ trống sẽ lấy mặc định)" class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-green-500 outline-none transition">
                </div>

                <div class="grid grid-cols-2 gap-4 mb-5">
                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Mã Học Phần</label>
                        <input type="text" name="courseCode" placeholder="VD: INT1434" class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-green-500 outline-none transition">
                    </div>
                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Số Tín Chỉ</label>
                        <input type="number" name="credits" value="3" min="1" max="10" class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-green-500 outline-none transition">
                    </div>
                </div>

                <div class="flex justify-end gap-3 border-t border-gray-100 pt-4 mt-4">
                    <button type="button" onclick="document.getElementById('exportModal').classList.add('hidden')" class="px-5 py-2 bg-gray-100 text-gray-700 font-bold rounded-lg hover:bg-gray-200 transition">Hủy</button>
                    <button type="submit" onclick="setTimeout(() => document.getElementById('exportModal').classList.add('hidden'), 500)" class="px-5 py-2 bg-green-600 text-white font-bold rounded-lg hover:bg-green-700 transition shadow-md flex items-center gap-2">
                        <i class="fa-solid fa-download"></i> Tải File
                    </button>
                </div>
            </form>
        </div>
    </div>
</body>
</html>
