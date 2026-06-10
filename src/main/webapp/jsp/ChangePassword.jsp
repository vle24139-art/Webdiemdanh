<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đổi mật khẩu</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-100 min-h-screen flex items-center justify-center px-4">
    <div class="w-full max-w-md overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-lg">
        <div class="bg-indigo-700 px-6 py-5 text-white">
            <h1 class="flex items-center gap-2 text-xl font-bold">
                <i class="fa-solid fa-key"></i>
                Đổi mật khẩu
            </h1>
            <p class="mt-1 text-sm text-indigo-100">${sessionScope.currentUser.fullname}</p>
        </div>

        <div class="p-6">
            <c:if test="${forcePasswordChange}">
                <div class="mb-4 rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-800">
                    Tài khoản này đang dùng mật khẩu mặc định. Bạn phải đổi mật khẩu trước khi tiếp tục.
                </div>
            </c:if>

            <c:if test="${not empty errorMessage}">
                <div class="mb-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
                    ${errorMessage}
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/ChangePasswordServlet" method="post" class="space-y-4">
                <div>
                    <label class="mb-1 block text-sm font-semibold text-gray-700">Mật khẩu hiện tại</label>
                    <input type="password" name="currentPassword" required class="w-full rounded-lg border border-gray-300 px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500">
                </div>
                <div>
                    <label class="mb-1 block text-sm font-semibold text-gray-700">Mật khẩu mới</label>
                    <input type="password" name="newPassword" required minlength="8" class="w-full rounded-lg border border-gray-300 px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500">
                </div>
                <div>
                    <label class="mb-1 block text-sm font-semibold text-gray-700">Xác nhận mật khẩu mới</label>
                    <input type="password" name="confirmPassword" required minlength="8" class="w-full rounded-lg border border-gray-300 px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500">
                </div>

                <div class="flex items-center gap-3 pt-2">
                    <button type="submit" class="flex-1 rounded-xl bg-indigo-600 px-4 py-3 text-sm font-bold text-white transition hover:bg-indigo-700">
                        Cập nhật mật khẩu
                    </button>
                    <c:if test="${not forcePasswordChange}">
                        <a href="${pageContext.request.contextPath}${backPath}"
                           class="rounded-xl border border-gray-300 px-4 py-3 text-sm font-bold text-gray-700 transition hover:bg-gray-50">
                            Quay lại
                        </a>
                    </c:if>
                </div>
            </form>
        </div>
    </div>
</body>
</html>
