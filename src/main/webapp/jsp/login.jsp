<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng Nhập - NuteCheck</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-100 h-screen flex justify-center items-center">

<div class="bg-white p-8 rounded-xl shadow-lg w-full max-w-md">
    <div class="text-center mb-6">
        <img src="${pageContext.request.contextPath}/images/logo.png" alt="NuteCheck Logo" class="h-20 w-auto mx-auto mb-4 object-contain drop-shadow-sm transition transform hover:scale-105 duration-300">
        <h2 class="text-2xl font-bold text-gray-800">Đăng Nhập Hệ Thống</h2>
    </div>

    <c:if test="${not empty sessionScope.errorMessage}">
        <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded relative mb-4 text-sm text-center">
            <i class="fa-solid fa-circle-exclamation mr-1"></i> ${sessionScope.errorMessage}
        </div>
        <c:remove var="errorMessage" scope="session" />
    </c:if>

    <form action="${pageContext.request.contextPath}/LoginServlet" method="POST">
        <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2">Mã Đăng Nhập</label>
            <div class="relative">
                <span class="absolute inset-y-0 left-0 flex items-center pl-3 text-gray-500">
                    <i class="fa-solid fa-user"></i>
                </span>
                <input type="text" name="personid" class="w-full pl-10 pr-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Mã đăng nhập" required>
            </div>
        </div>

        <div class="mb-6">
            <label class="block text-gray-700 text-sm font-bold mb-2">Mật Khẩu</label>
            <div class="relative">
                <span class="absolute inset-y-0 left-0 flex items-center pl-3 text-gray-500">
                    <i class="fa-solid fa-lock"></i>
                </span>
                <input type="password" name="password" class="w-full pl-10 pr-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Nhập mật khẩu" required>
            </div>
        </div>

        <button type="submit" class="w-full bg-blue-600 text-white font-bold py-3 rounded-lg hover:bg-blue-700 transition duration-300">
            Đăng Nhập
        </button>
    </form>

    <div class="mt-6 text-center text-sm">
        <a href="${pageContext.request.contextPath}/index.html" class="text-gray-500 hover:text-blue-600">
            <i class="fa-solid fa-arrow-left mr-1"></i> Quay lại trang chủ
        </a>
    </div>
</div>

</body>
</html>
