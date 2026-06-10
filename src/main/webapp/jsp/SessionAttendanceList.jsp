<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chi Tiết: ${sessionName}</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-50 p-6 font-sans">
    
    <div class="max-w-5xl mx-auto">
        <div class="bg-white p-6 rounded-2xl shadow-sm border border-gray-200 mb-6 flex justify-between items-center">
            <div>
    <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-3">
        <img src="${pageContext.request.contextPath}/images/logo.png"
             alt="Logo"
             class="h-8 object-contain">
        Chi Tiết: <span class="text-indigo-600">${sessionName}</span>
    </h1>
    
    <div class="mt-3 flex gap-3 text-sm font-bold">
        <span class="bg-gray-100 text-gray-800 px-3 py-1.5 rounded-lg border border-gray-200">
            <i class="fa-solid fa-users text-gray-500 mr-1"></i> Sĩ Số: ${totalCount}
        </span>
        <span class="bg-green-50 text-green-700 px-3 py-1.5 rounded-lg border border-green-200">
            <i class="fa-solid fa-check text-green-500 mr-1"></i> Có mặt: ${presentCount}
        </span>
        <span class="bg-red-50 text-red-600 px-3 py-1.5 rounded-lg border border-red-200">
            <i class="fa-solid fa-xmark text-red-500 mr-1"></i> Vắng: ${absentCount}
        </span>
    </div>
    
    <c:if test="${isClassLocked}">
        <div class="mt-3 inline-flex items-center bg-red-50 text-red-700 px-3 py-1.5 text-xs font-bold rounded-lg border border-red-200 uppercase tracking-wide">
            <i class="fa-solid fa-lock mr-2"></i> Môn học đã đóng. Dữ liệu bị khóa.
        </div>
    </c:if>
</div>
            <button onclick="history.back()" class="bg-white border-2 border-gray-200 hover:bg-gray-100 text-gray-800 px-5 py-2.5 rounded-xl transition font-bold">
                <i class="fa-solid fa-arrow-left mr-2"></i> Trở về
            </button>
        </div>

        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden">
            <table class="w-full text-left border-collapse">
                <thead>
                    <tr class="bg-gray-50 text-gray-500 text-xs uppercase tracking-wider border-b border-gray-200">
                        <th class="p-4 font-bold">Mã Sinh Viên</th>
                        <th class="p-4 font-bold">Họ và Tên</th>
                        <th class="p-4 font-bold text-center">Thời gian quét</th>
                        <th class="p-4 font-bold text-center">Trạng Thái</th>
                        <th class="p-4 font-bold text-center">Thao Tác</th>
                    </tr>
                </thead>
                <tbody class="text-sm">
                    <c:forEach var="log" items="${logs}">
                        <tr class="border-b hover:bg-gray-50 transition">
                            <td class="p-4 font-mono font-bold text-indigo-900">${log.studentId}</td>
                            <td class="p-4 font-bold text-gray-800">${log.studentName}</td>
                            <td class="p-4 text-center text-gray-500 font-mono">
                                <c:choose>
                                    <c:when test="${not empty log.checkInTime}">
                                        <fmt:formatDate value="${log.checkInTime.toDate()}" pattern="HH:mm:ss dd/MM"/>
                                    </c:when>
                                    <c:otherwise>--:--</c:otherwise>
                                </c:choose>
                            </td>
                            <td class="p-4 text-center">
                                <c:choose>
                                    <c:when test="${log.status == 'Có mặt'}">
                                        <span class="bg-green-100 text-green-700 px-3 py-1.5 rounded-full text-xs font-bold border border-green-200 uppercase inline-flex items-center"><i class="fa-solid fa-check mr-1"></i> Có mặt</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="bg-red-50 text-red-600 px-3 py-1.5 rounded-full text-xs font-bold border border-red-200 uppercase inline-flex items-center"><i class="fa-solid fa-xmark mr-1 text-red-500"></i> Vắng</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="p-4 text-center">
                                <c:if test="${log.status != 'Có mặt'}">
                                    <c:choose>
                                        <c:when test="${not isClassLocked}">
                                            <form action="${pageContext.request.contextPath}/AttendanceServlet" method="POST">
                                                <input type="hidden" name="action" value="manual_checkin">
                                                <input type="hidden" name="sessionId" value="${param.sessionId}">
                                                <input type="hidden" name="studentId" value="${log.studentId}">
                                                <input type="hidden" name="studentName" value="${log.studentName}">
                                                <input type="hidden" name="courseClassId" value="${log.classId}">
                                                <input type="hidden" name="sessionName" value="${param.sessionName}">
                                                <button type="submit" onclick="return confirm('Xác nhận điểm danh BÙ cho SV ${log.studentName}?');" class="bg-white text-blue-600 border border-blue-200 hover:bg-blue-600 hover:text-white px-3 py-1.5 rounded-lg text-xs font-bold transition shadow-sm"><i class="fa-solid fa-user-check mr-1"></i> Điểm danh bù</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-gray-300 bg-gray-50 border border-gray-100 px-3 py-1.5 rounded-lg text-xs cursor-not-allowed"><i class="fa-solid fa-lock"></i> Đã khóa</span>
                                        </c:otherwise>
                                    </c:choose>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>