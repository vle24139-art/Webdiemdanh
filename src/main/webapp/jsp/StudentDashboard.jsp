<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cổng Thông Tin Sinh Viên</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        .custom-scrollbar::-webkit-scrollbar { width: 6px; }
        .custom-scrollbar::-webkit-scrollbar-track { background: #f8fafc; border-radius: 4px; }
        .custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 4px; }
        .custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
    </style>
</head>
<body class="bg-gray-50 pb-20 font-sans">

    <nav class="bg-blue-800 text-white shadow-md sticky top-0 z-50">
        <div class="max-w-5xl mx-auto px-4 py-3 flex justify-between items-center">
            <div class="flex items-center gap-3">
                <img src="${pageContext.request.contextPath}/images/logo.png" alt="Logo" class="h-10 w-auto object-contain hidden md:block">
                <div>
                    <h1 class="font-bold text-base md:text-lg truncate max-w-[200px] md:max-w-none">${currentUser.fullname}</h1>
                    <p class="text-xs text-blue-200 tracking-wide">MSSV: ${currentUser.personid}</p>
                </div>
            </div>
            <div class="flex items-center gap-2">
                <a href="${pageContext.request.contextPath}/ChangePasswordServlet" class="text-white text-sm bg-blue-700 hover:bg-blue-600 px-4 py-2 rounded-lg font-bold transition flex items-center gap-2">
                    <span class="hidden md:inline">Đổi mật khẩu</span>
                    <i class="fa-solid fa-key"></i>
                </a>
                <a href="${pageContext.request.contextPath}/LoginServlet?action=logout" class="text-white text-sm bg-blue-700 hover:bg-red-500 px-4 py-2 rounded-lg font-bold transition flex items-center gap-2">
                    <span class="hidden md:inline">Đăng xuất</span>
                    <i class="fa-solid fa-right-from-bracket"></i>
                </a>
            </div>
        </div>
    </nav>

    <div class="max-w-5xl mx-auto mt-8 px-4 grid grid-cols-1 md:grid-cols-3 gap-6">

        <div class="md:col-span-1 space-y-6">
            <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden relative">
                <div class="h-20 bg-gradient-to-r from-blue-600 to-indigo-600"></div>
                <div class="px-6 flex justify-center -mt-10 mb-4">
                    <div class="w-20 h-20 bg-white rounded-full p-1 shadow-md border border-gray-100">
                        <div class="w-full h-full bg-blue-50 text-blue-700 rounded-full flex items-center justify-center text-3xl font-black">
                            ${avatarInitial}
                        </div>
                    </div>
                </div>
                <div class="px-6 pb-6 text-center border-b border-gray-100">
                    <h2 class="text-xl font-bold text-gray-800">${currentUser.fullname}</h2>
                    <p class="text-sm text-gray-500 font-mono mt-1">${currentUser.personid}</p>
                    <span class="inline-block mt-2 px-3 py-1 bg-green-100 text-green-700 text-xs font-bold rounded-full border border-green-200">
                        <i class="fa-solid fa-circle-check mr-1"></i> Đang theo học
                    </span>
                </div>

                <div class="p-6 bg-gray-50 space-y-4 text-sm">
                    <div class="flex flex-col">
                        <span class="text-gray-400 text-xs font-bold uppercase tracking-wider mb-1"><i class="fa-solid fa-graduation-cap mr-1"></i>Lớp Hành Chính</span>
                        <span class="font-bold text-gray-800">${currentUser.classid}</span>
                    </div>
                    <div class="flex flex-col">
                        <span class="text-gray-400 text-xs font-bold uppercase tracking-wider mb-1"><i class="fa-solid fa-building mr-1"></i>Khoa</span>
                        <span class="font-bold text-gray-800">${currentUser.faculty}</span>
                    </div>
                </div>
            </div>

            <div class="grid grid-cols-2 gap-4">
                <div class="bg-white rounded-2xl shadow-sm border border-gray-200 p-4 flex flex-col justify-center items-center text-center">
                    <p class="text-[11px] text-gray-400 font-bold uppercase tracking-wider mb-1">Môn đang học</p>
                    <p class="text-3xl font-black text-blue-600">${dashboard.enrolledCount}</p>
                </div>
                <div class="bg-white rounded-2xl shadow-sm border border-gray-200 p-4 flex flex-col justify-center items-center text-center">
                    <p class="text-[11px] text-gray-400 font-bold uppercase tracking-wider mb-1">Tổng có mặt</p>
                    <p class="text-3xl font-black text-green-600">${dashboard.totalPresent}</p>
                </div>
            </div>
        </div>

        <div class="md:col-span-2">
            <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden flex flex-col h-[700px]">
                <div class="bg-gray-50 px-6 py-4 border-b border-gray-200 flex justify-between items-center shrink-0">
                    <h3 class="font-bold text-gray-800 text-lg flex items-center">
                        <i class="fa-solid fa-clock-rotate-left text-blue-600 mr-2"></i> Lịch Trình & Điểm Danh
                    </h3>
                    <button onclick="location.reload()" class="text-sm text-blue-600 font-bold hover:underline bg-blue-50 px-3 py-1.5 rounded-lg border border-blue-100 transition">
                        <i class="fa-solid fa-rotate-right mr-1"></i> Làm mới
                    </button>
                </div>

                <div class="p-6 flex-grow overflow-y-auto custom-scrollbar bg-gray-50/50">
                    <c:choose>
                        <c:when test="${empty dashboard.classes}">
                            <div class="h-full flex flex-col items-center justify-center text-gray-400">
                                <i class="fa-solid fa-folder-open text-6xl mb-4 text-gray-300"></i>
                                <p class="text-lg font-bold text-gray-600">Bạn chưa học môn nào</p>
                                <p class="text-sm mt-1 text-center">Hãy liên hệ với giáo vụ để được thêm vào danh sách lớp.</p>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="classView" items="${dashboard.classes}">
                                <div class="mb-8 bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
                                    <div class="bg-indigo-600 px-5 py-4 flex justify-between items-center text-white">
                                        <h4 class="font-bold text-lg flex items-center tracking-wide">
                                            <i class="fa-solid fa-book-open text-indigo-200 mr-2"></i> ${classView.classId}
                                        </h4>
                                        <div class="flex gap-2 text-xs font-bold">
                                            <span class="bg-green-500 px-2 py-1 rounded shadow-inner">Có mặt: ${classView.presentCount}</span>
                                            <span class="bg-red-500 px-2 py-1 rounded shadow-inner">Vắng: ${classView.absentCount}</span>
                                        </div>
                                    </div>

                                    <div class="divide-y divide-gray-100">
                                        <c:choose>
                                            <c:when test="${empty classView.sessions}">
                                                <div class="p-6 text-center text-gray-400 text-sm font-medium italic">
                                                    <i class="fa-solid fa-calendar-xmark text-2xl mb-2 text-gray-300 block"></i>
                                                    Giảng viên chưa tạo lộ trình buổi học nào.
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <c:forEach var="sessionInfo" items="${classView.sessions}">
                                                    <c:set var="iconColor" value="text-gray-300" />
                                                    <c:set var="iconClass" value="fa-circle" />
                                                    <c:set var="badgeClass" value="bg-gray-100 text-gray-500 border-gray-200" />

                                                    <c:choose>
                                                        <c:when test="${sessionInfo.displayStatus == 'Có mặt'}">
                                                            <c:set var="iconColor" value="text-green-500" />
                                                            <c:set var="iconClass" value="fa-circle-check" />
                                                            <c:set var="badgeClass" value="bg-green-50 text-green-700 border-green-200" />
                                                        </c:when>
                                                        <c:when test="${sessionInfo.displayStatus == 'Vắng mặt'}">
                                                            <c:set var="iconColor" value="text-red-500" />
                                                            <c:set var="iconClass" value="fa-circle-xmark" />
                                                            <c:set var="badgeClass" value="bg-red-50 text-red-700 border-red-200" />
                                                        </c:when>
                                                        <c:when test="${sessionInfo.displayStatus == 'Đang mở'}">
                                                            <c:set var="iconColor" value="text-blue-500 animate-pulse" />
                                                            <c:set var="iconClass" value="fa-qrcode" />
                                                            <c:set var="badgeClass" value="bg-blue-100 text-blue-700 border-blue-300 shadow-sm" />
                                                        </c:when>
                                                    </c:choose>

                                                    <div class="p-4 flex justify-between items-center hover:bg-gray-50 transition duration-150">
                                                        <div class="flex items-center gap-4">
                                                            <div class="w-8 flex justify-center ${iconColor}">
                                                                <i class="fa-solid ${iconClass} text-2xl"></i>
                                                            </div>
                                                            <div>
                                                                <p class="font-bold text-gray-800">${sessionInfo.sessionName}</p>
                                                                <p class="text-xs text-gray-400 font-medium mt-0.5">
                                                                    <i class="fa-regular fa-clock mr-1"></i>
                                                                    <c:choose>
                                                                        <c:when test="${not empty sessionInfo.attendanceTime}">
                                                                            <fmt:formatDate value="${sessionInfo.attendanceTime}" pattern="HH:mm - dd/MM/yyyy" />
                                                                        </c:when>
                                                                        <c:otherwise>---</c:otherwise>
                                                                    </c:choose>
                                                                </p>
                                                            </div>
                                                        </div>
                                                        <div class="text-right">
                                                            <span class="inline-flex items-center justify-center min-w-[80px] text-xs font-black uppercase tracking-wider px-3 py-1.5 rounded-lg border ${badgeClass}">
                                                                ${sessionInfo.displayStatus}
                                                            </span>
                                                        </div>
                                                    </div>
                                                </c:forEach>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

</body>
</html>
