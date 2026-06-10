<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Kết Quả Điểm Danh</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-100 flex items-center justify-center min-h-screen px-4">

    <div class="bg-white rounded-2xl shadow-xl w-full max-w-sm overflow-hidden">
        <div class="p-6 text-center">
            <c:choose>
                <c:when test="${status == 'success'}">
                    <div class="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4 animate-bounce">
                        <i class="fa-solid fa-check text-3xl text-green-600"></i>
                    </div>
                    <h2 class="text-xl font-bold text-green-700 mb-1">Điểm Danh Thành Công!</h2>
                    <p class="text-xs text-gray-500 mb-6">Dữ liệu đã được ghi nhận vào hệ thống</p>
                </c:when>
                <c:when test="${status == 'warning'}">
                    <div class="w-16 h-16 bg-yellow-100 rounded-full flex items-center justify-center mx-auto mb-4">
                        <i class="fa-solid fa-triangle-exclamation text-3xl text-yellow-600"></i>
                    </div>
                    <h2 class="text-xl font-bold text-yellow-700 mb-1">Thông Báo</h2>
                    <p class="text-gray-600 text-sm mb-6">${message}</p>
                </c:when>
                <c:otherwise>
                    <div class="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center mx-auto mb-4">
                        <i class="fa-solid fa-xmark text-3xl text-red-600"></i>
                    </div>
                    <h2 class="text-xl font-bold text-red-700 mb-1">Thất Bại</h2>
                    <p class="text-gray-600 text-sm mb-6">${message}</p>
                </c:otherwise>
            </c:choose>

            <c:if test="${not empty sessionInfo}">
                <div class="bg-gray-50 rounded-xl border border-gray-200 p-4 text-left text-sm space-y-2 mb-6 shadow-inner">
                    <div class="flex justify-between border-b border-gray-200 pb-2">
                        <span class="text-gray-500">Sinh viên:</span>
                        <span class="font-bold text-gray-800">${sessionScope.currentUser.fullname}</span>
                    </div>
                    <div class="flex justify-between border-b border-gray-200 pb-2">
                        <span class="text-gray-500">Mã SV:</span>
                        <span class="font-bold text-gray-800">${sessionScope.currentUser.personid}</span>
                    </div>
                    <div class="flex justify-between border-b border-gray-200 pb-2">
                        <span class="text-gray-500">Lớp HP:</span>
                        <span class="font-bold text-blue-600">${sessionInfo.courseClassId}</span>
                    </div>
                    <div class="flex justify-between border-b border-gray-200 pb-2">
                        <span class="text-gray-500">Buổi:</span>
                        <span class="font-bold text-gray-800">${sessionInfo.sessionName}</span>
                    </div>
                    <div class="flex justify-between pt-1">
                        <span class="text-gray-500">Thời gian:</span>
                        <span class="font-mono text-gray-800 font-bold">${checkInDisplay}</span>
                    </div>
                </div>
            </c:if>

            <a href="${pageContext.request.contextPath}/StudentDashboardServlet" class="block w-full bg-blue-600 text-white font-bold py-3 rounded-xl hover:bg-blue-700 transition shadow-lg text-sm uppercase tracking-wide">
                Quay Về Trang Chủ
            </a>
        </div>

        <div class="bg-gray-50 p-2 text-center text-[10px] text-gray-400 border-t">
            NuteCheck System &copy; 2025
        </div>
    </div>

</body>
</html>
