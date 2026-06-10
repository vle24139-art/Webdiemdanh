<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Báo Cáo Điểm Danh Tổng Hợp</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        .table-scroll::-webkit-scrollbar { height: 10px; width: 10px;}
        .table-scroll::-webkit-scrollbar-track { background: #f1f1f1; border-radius: 8px; }
        .table-scroll::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 8px; }
        .table-scroll::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
        
        /* Cố định 2 cột đầu tiên khi cuộn ngang */
        .sticky-col-1 { position: sticky; left: 0; z-index: 10; background-color: white; border-right: 1px solid #e2e8f0; }
        .sticky-col-2 { position: sticky; left: 120px; z-index: 10; background-color: white; border-right: 2px solid #cbd5e1; box-shadow: 2px 0 5px rgba(0,0,0,0.05);}
        thead .sticky-col-1, thead .sticky-col-2 { background-color: #f8fafc; z-index: 20; }
    </style>
</head>
<body class="bg-gray-50 p-4 md:p-8 font-sans min-h-screen">

    <div class="max-w-screen-2xl mx-auto">
        
       <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 bg-white p-6 rounded-2xl shadow-sm border border-gray-200 gap-4">
    <div>
        <h1 class="text-3xl font-extrabold text-indigo-900 tracking-tight flex items-center gap-3">
            <img src="${pageContext.request.contextPath}/images/logo.png"
                 alt="Logo"
                 class="h-10 object-contain">
            Báo Cáo Điểm Danh
        </h1>
        <p class="text-gray-500 mt-1">Tra cứu ma trận điểm danh tổng hợp của các lớp học phần</p>
    </div>
    <div>
        <a href="${pageContext.request.contextPath}/ClassServlet"
           class="bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold py-2.5 px-5 rounded-xl border border-gray-300 transition flex items-center justify-center gap-2">
            <i class="fa-solid fa-arrow-left"></i> Trở về Quản lý Lớp
        </a>
    </div>
</div>

        <div class="bg-white p-6 rounded-2xl shadow-sm border border-gray-200 mb-6">
            <form action="${pageContext.request.contextPath}/AttendanceServlet" method="GET" class="flex flex-col md:flex-row items-end gap-4">
                <input type="hidden" name="action" value="view_report">
                
                <div class="w-full md:w-1/3">
                    <label class="block text-sm font-bold text-gray-700 mb-2">Chọn Lớp Học Phần để xem báo cáo</label>
                    <div class="relative">
                        <i class="fa-solid fa-chalkboard-user absolute left-3 top-3 text-gray-400"></i>
                        <select name="classId" required class="w-full border border-gray-300 pl-10 pr-4 py-2.5 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none appearance-none bg-gray-50 font-bold text-indigo-900">
                            <option value="">-- Chọn lớp học phần --</option>
                            <c:forEach var="c" items="${myClasses}">
                                <option value="${c.courseClassId}" ${selectedClassId == c.courseClassId ? 'selected' : ''}>
                                    ${c.courseClassId} - ${c.courseName}
                                </option>
                            </c:forEach>
                        </select>
                        <i class="fa-solid fa-chevron-down absolute right-4 top-3.5 text-gray-400 pointer-events-none text-sm"></i>
                    </div>
                </div>
                
                <button type="submit" class="w-full md:w-auto bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-2.5 px-6 rounded-xl shadow-md transition flex items-center justify-center gap-2">
                    <i class="fa-solid fa-filter"></i> Xem Báo Cáo
                </button>
                
                <c:if test="${not empty reportList}">
                    <button type="button" onclick="window.print()" class="w-full md:w-auto bg-green-600 hover:bg-green-700 text-white font-bold py-2.5 px-6 rounded-xl shadow-md transition flex items-center justify-center gap-2 ml-auto">
                        <i class="fa-solid fa-print"></i> In Báo Cáo
                    </button>
                </c:if>
            </form>
        </div>

        <c:if test="${not empty selectedClassId}">
            <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden flex flex-col">
                
                <div class="p-5 border-b border-gray-100 bg-gray-50 flex justify-between items-center">
                    <h2 class="font-bold text-lg text-gray-800">Ma trận điểm danh: <span class="text-indigo-600">${selectedClassId}</span></h2>
                    <span class="bg-indigo-100 text-indigo-800 px-3 py-1 rounded-lg text-sm font-bold">Sĩ số chốt: ${totalCount} SV</span>
                </div>

                <c:choose>
                    <c:when test="${empty reportList}">
                        <div class="p-12 text-center">
                            <i class="fa-solid fa-folder-open text-4xl text-gray-300 mb-3"></i>
                            <p class="text-gray-500 font-medium">Lớp này chưa có danh sách sinh viên hoặc chưa có dữ liệu điểm danh.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="overflow-x-auto table-scroll w-full pb-4">
                            <table class="w-full text-left border-collapse whitespace-nowrap min-w-max">
                                <thead>
                                    <tr class="bg-slate-50 text-slate-600 text-xs uppercase tracking-wider">
                                        <th class="p-4 border-b border-r border-slate-200 sticky-col-1 w-[120px] shadow-[1px_0_0_#e2e8f0]">Mã SV</th>
                                        <th class="p-4 border-b border-r-2 border-slate-300 sticky-col-2 w-[220px]">Họ và Tên</th>
                                        
                                        <c:forEach var="ses" items="${classSessions}">
                                            <th class="p-4 border-b border-r border-slate-200 text-center w-16" title="${ses.sessionName}">
                                                B.${ses.sessionIndex}
                                            </th>
                                        </c:forEach>
                                        
                                        <th class="p-4 border-b border-l-2 border-slate-300 text-center bg-green-50 text-green-700 w-24">Tổng Có Mặt</th>
                                        <th class="p-4 border-b border-l border-slate-200 text-center bg-red-50 text-red-700 w-24">Tổng Vắng</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="row" items="${reportList}">
                                        <tr class="border-b border-slate-100 hover:bg-indigo-50/30 transition group">
                                            
                                            <td class="p-4 font-mono font-bold text-indigo-900 sticky-col-1 group-hover:bg-indigo-50/50">${row.studentId}</td>
                                            <td class="p-4 font-bold text-slate-800 sticky-col-2 group-hover:bg-indigo-50/50 truncate max-w-[220px]" title="${row.studentName}">${row.studentName}</td>
                                            
                                            <c:forEach var="ses" items="${classSessions}">
                                                <td class="p-4 border-r border-slate-100 text-center">
                                                    <c:choose>
                                                        <c:when test="${row.statusMap[ses.id] == 'Có mặt'}">
                                                            <div class="w-6 h-6 mx-auto bg-green-100 rounded flex items-center justify-center text-green-600" title="Có mặt buổi ${ses.sessionIndex}">
                                                                <i class="fa-solid fa-check text-[10px] font-black"></i>
                                                            </div>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <div class="w-6 h-6 mx-auto bg-red-100 rounded flex items-center justify-center text-red-500" title="Vắng mặt buổi ${ses.sessionIndex}">
                                                                <i class="fa-solid fa-xmark text-[11px] font-black"></i>
                                                            </div>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </c:forEach>
                                            
                                            <td class="p-4 border-l-2 border-slate-300 text-center font-black text-green-600 bg-green-50/30">${row.presentCount}</td>
                                            <td class="p-4 border-l border-slate-100 text-center font-black text-red-500 bg-red-50/30">${row.absentCount}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
                
            </div>
            
            <div class="mt-4 flex gap-6 text-sm text-gray-600 justify-end">
                <div class="flex items-center gap-2"><div class="w-4 h-4 bg-green-100 text-green-600 flex items-center justify-center rounded"><i class="fa-solid fa-check text-[8px]"></i></div> : Đã điểm danh (Có mặt)</div>
                <div class="flex items-center gap-2"><div class="w-4 h-4 bg-red-100 text-red-500 flex items-center justify-center rounded"><i class="fa-solid fa-xmark text-[9px]"></i></div> : Vắng mặt (Chưa điểm danh)</div>
            </div>
        </c:if>

    </div>
</body>
</html>