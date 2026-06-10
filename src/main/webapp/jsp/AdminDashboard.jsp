<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-100 min-h-screen">
    <nav class="bg-blue-900 text-white p-4 shadow-md">
        <div class="max-w-7xl mx-auto flex justify-between items-center">
            <h1 class="text-xl font-bold flex items-center">
                <img src="${pageContext.request.contextPath}/images/logo.png" 
                     alt="Logo" 
                     class="h-8 mr-2">
                Trang Quản Trị Hệ Thống
            </h1>
            <a href="${pageContext.request.contextPath}/LoginServlet?action=logout" 
               class="text-sm bg-red-600 px-3 py-1 rounded hover:bg-red-700">
               Đăng Xuất
            </a>
        </div>
    </nav>

    <div class="max-w-5xl mx-auto mt-12 px-4">
        <h2 class="text-3xl font-bold text-gray-800 text-center mb-10">Bạn muốn quản lý đối tượng nào?</h2>
        
        <div class="grid md:grid-cols-3 gap-6">
            <!-- Card Quản lý Sinh viên -->
            <a href="${pageContext.request.contextPath}/UserServlet" class="group bg-white p-8 rounded-2xl shadow-lg hover:shadow-2xl transition transform hover:-translate-y-1 border border-gray-200 cursor-pointer text-center">
                <div class="w-20 h-20 bg-green-100 text-green-600 rounded-full flex items-center justify-center mx-auto mb-6 text-4xl group-hover:bg-green-600 group-hover:text-white transition">
                    <i class="fa-solid fa-user-graduate"></i>
                </div>
                <h3 class="text-2xl font-bold text-gray-800 mb-2">Quản Lý Sinh Viên</h3>
                <p class="text-gray-500">Thêm, sửa, xóa thông tin sinh viên và xem danh sách lớp.</p>
            </a>

            <!-- Card Quản lý Giảng viên -->
            <a href="${pageContext.request.contextPath}/TeacherServlet" class="group bg-white p-8 rounded-2xl shadow-lg hover:shadow-2xl transition transform hover:-translate-y-1 border border-gray-200 cursor-pointer text-center">
                <div class="w-20 h-20 bg-purple-100 text-purple-600 rounded-full flex items-center justify-center mx-auto mb-6 text-4xl group-hover:bg-purple-600 group-hover:text-white transition">
                    <i class="fa-solid fa-chalkboard-user"></i>
                </div>
                <h3 class="text-2xl font-bold text-gray-800 mb-2">Quản Lý Giảng Viên</h3>
                <p class="text-gray-500">Cấp phát tài khoản giảng viên và phân công khoa viện.</p>
            </a>
                <a href="${pageContext.request.contextPath}/ClassServlet" class="group bg-white p-8 rounded-2xl shadow-lg hover:shadow-2xl transition transform hover:-translate-y-1 border border-gray-200 cursor-pointer text-center">
                <div class="w-20 h-20 bg-orange-100 text-orange-600 rounded-full flex items-center justify-center mx-auto mb-6 text-4xl group-hover:bg-orange-600 group-hover:text-white transition">
                    <i class="fa-solid fa-book-open"></i>
                </div>
                <h3 class="text-2xl font-bold text-gray-800 mb-2">Lớp Học Phần</h3>
                <p class="text-gray-500">Tạo lớp tín chỉ và phân công giảng viên giảng dạy.</p>
            </a>
        </div>
    </div>
</body>
</html>