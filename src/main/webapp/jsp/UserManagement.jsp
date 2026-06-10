<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản Lý Sinh Viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-50 p-8 font-sans">
    
    <div class="max-w-7xl mx-auto bg-white rounded-xl shadow-md overflow-hidden p-6">
        
        <div class="flex justify-between items-center mb-6 pb-4 border-b">
            <div>
                <h1 class="text-2xl font-bold text-blue-900 flex items-center">
                    <img src="${pageContext.request.contextPath}/images/logo.png" 
                         alt="Logo" 
                         class="h-8 mr-2">
                    Quản Lý Sinh Viên
                </h1>
                <p class="text-sm text-gray-500 mt-1">Quản lý hồ sơ theo Khoa và Lớp</p>
            </div>
            <a href="${pageContext.request.contextPath}/jsp/AdminDashboard.jsp" 
               class="flex items-center text-gray-600 hover:text-blue-600 transition bg-gray-100 hover:bg-blue-50 px-4 py-2 rounded-lg font-bold shadow-sm">
                <i class="fa-solid fa-arrow-left mr-2"></i>Quay lại 
            </a>
        </div>

        <c:if test="${not empty sessionScope.message}">
            <div id="toastAlert" class="bg-green-100 border border-green-400 text-green-700 px-4 py-3 rounded-lg relative mb-6 flex items-center shadow-sm transition-opacity duration-500">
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

        <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
            
            <div class="lg:col-span-1 bg-gray-50 p-5 rounded-xl border border-gray-200 shadow-sm h-fit sticky top-4">
                
                <div class="flex justify-between items-center border-b pb-3 mb-4">
                    <h2 class="text-lg font-bold text-blue-800 flex items-center">
                        <c:choose>
                            <c:when test="${not empty user}">
                                <i class="fa-solid fa-pen-to-square mr-2 text-blue-600"></i>Cập Nhật SV
                            </c:when>
                            <c:otherwise>
                                <i class="fa-solid fa-plus-circle mr-2 text-blue-600"></i>Thêm Mới SV
                            </c:otherwise>
                        </c:choose>
                    </h2>
                    
                    <c:if test="${empty user}">
                        <button type="button" onclick="document.getElementById('importExcelModal').classList.remove('hidden')" class="bg-green-100 text-green-700 hover:bg-green-600 hover:text-white border border-green-300 text-xs font-bold px-3 py-1.5 rounded-lg transition shadow-sm flex items-center gap-1">
                            <i class="fa-solid fa-file-excel"></i> Import Excel
                        </button>
                    </c:if>
                </div>
                
                <form action="${pageContext.request.contextPath}/UserServlet" method="POST">
                    <input type="hidden" name="id" value="${user.id}">

                    <div class="mb-3">
                        <label class="block text-sm font-bold text-gray-700 mb-1">Họ và Tên <span class="text-red-500">*</span></label>
                        <input type="text" name="fullname" value="${user.fullname}" required class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition" placeholder="Ví dụ: Nguyễn Văn A">
                    </div>

                    <div class="mb-3">
                        <label class="block text-sm font-bold text-gray-700 mb-1">Email <span class="text-red-500">*</span></label>
                        <input type="email" name="email" value="${user.email}" required class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-blue-500 outline-none transition" placeholder="sv@student.edu.vn">
                    </div>

                    <div class="grid grid-cols-2 gap-3 mb-3">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Mã Sinh Viên <span class="text-red-500">*</span></label>
                            <input type="text" name="personid" value="${user.personid}" required class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-blue-500 outline-none transition" placeholder="SV...">
                        </div>
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Vai Trò</label>
                            <input type="text" value="Sinh Viên" disabled class="w-full border border-gray-300 rounded-lg p-2.5 bg-gray-200 text-gray-600 font-bold text-center outline-none">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="block text-sm font-bold text-gray-700 mb-1">Khoa / Viện <span class="text-red-500">*</span></label>
                        <select name="faculty" required class="w-full border border-gray-300 rounded-lg p-2.5 bg-white focus:ring-2 focus:ring-blue-500 outline-none cursor-pointer">
                            <option value="">-- Chọn Khoa --</option>
                            <option value="Công Nghệ Thông Tin" ${user.faculty == 'Công Nghệ Thông Tin' ? 'selected' : ''}>Khoa CNTT</option>
                            <option value="Kinh Tế" ${user.faculty == 'Kinh Tế' ? 'selected' : ''}>Khoa Kinh Tế</option>
                            <option value="Điện Tử Viễn Thông" ${user.faculty == 'Điện Tử Viễn Thông' ? 'selected' : ''}>Khoa Điện Tử</option>
                            <option value="Ngôn Ngữ Anh" ${user.faculty == 'Ngôn Ngữ Anh' ? 'selected' : ''}>Khoa Ngoại Ngữ</option>
                            <option value="Lý Luận Chính Trị" ${user.faculty == 'Lý Luận Chính Trị' ? 'selected' : ''}>Khoa Lý Luận Chính Trị</option>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label class="block text-sm font-bold text-gray-700 mb-1">Lớp Hành Chính <span class="text-red-500">*</span></label>
                        <input type="text" name="classid" value="${user.classid}" required class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-blue-500 outline-none transition" placeholder="VD: D19CQCN01">
                    </div>
                    
                    <div class="mb-5">
                        <label class="block text-sm font-bold text-gray-700 mb-1">Số Điện Thoại</label>
                        <input type="text" name="phoneNumber" value="${user.phoneNumber}" class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-blue-500 outline-none transition" placeholder="09xxxxxxxx">
                    </div>

                    <div class="flex gap-3 pt-3 border-t border-gray-200 mt-4">
                        <button type="submit" class="flex-1 bg-blue-600 text-white font-bold py-2.5 px-4 rounded-lg hover:bg-blue-700 transition shadow-md flex items-center justify-center gap-2">
                            <i class="fa-solid fa-save"></i>Lưu Hồ Sơ
                        </button>
                        
                        <c:if test="${not empty user}">
                            <a href="${pageContext.request.contextPath}/UserServlet" class="bg-gray-200 text-gray-700 font-bold py-2.5 px-5 rounded-lg hover:bg-gray-300 transition flex items-center justify-center">
                                Hủy
                            </a>
                        </c:if>
                    </div>
                </form>
            </div>

            <div class="lg:col-span-2 flex flex-col bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden h-fit">
                
                <div class="bg-gray-50 p-4 border-b border-gray-200 flex flex-col gap-3">
                    <form action="${pageContext.request.contextPath}/UserServlet" method="GET" class="grid grid-cols-1 md:grid-cols-3 gap-3">
                        
                        <div class="relative">
                            <select name="filterFaculty" onchange="this.form.submit()" class="w-full border border-gray-300 rounded-lg pl-3 pr-8 py-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none cursor-pointer bg-white appearance-none">
                                <option value="">-- Tất cả Khoa --</option>
                                <c:forEach var="f" items="${distinctFaculties}">
                                    <option value="${f}" ${currentFaculty == f ? 'selected' : ''}>${f}</option>
                                </c:forEach>
                            </select>
                            <div class="pointer-events-none absolute inset-y-0 right-0 flex items-center px-2 text-gray-500">
                                <i class="fa-solid fa-chevron-down text-xs"></i>
                            </div>
                        </div>

                        <div class="relative">
                            <select name="filterClass" onchange="this.form.submit()" class="w-full border border-gray-300 rounded-lg pl-3 pr-8 py-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none cursor-pointer bg-white appearance-none">
                                <option value="">-- Tất cả Lớp --</option>
                                <c:forEach var="c" items="${distinctClasses}">
                                    <option value="${c}" ${currentClass == c ? 'selected' : ''}>${c}</option>
                                </c:forEach>
                            </select>
                            <div class="pointer-events-none absolute inset-y-0 right-0 flex items-center px-2 text-gray-500">
                                <i class="fa-solid fa-chevron-down text-xs"></i>
                            </div>
                        </div>

                        <div class="flex gap-2">
                            <div class="relative flex-grow">
                            <span class="absolute inset-y-0 left-0 flex items-center pl-3 text-gray-400">
                                <i class="fa-solid fa-magnifying-glass"></i>
                            </span>
                            
                            <input type="text" id="searchInput" name="search" autocomplete="off" value="${currentSearch}" 
                                   class="w-full pl-9 pr-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 outline-none transition" 
                                   placeholder="Gõ tên hoặc mã SV để tìm kiếm...">
                                   
                            <ul id="suggestionBox" class="absolute z-50 w-full bg-white border border-gray-200 rounded-lg shadow-xl mt-1 hidden max-h-60 overflow-y-auto divide-y divide-gray-100">
                            </ul>
                        </div>
                            
                            <button type="submit" class="bg-gray-800 text-white px-4 py-2 rounded-lg text-sm font-bold hover:bg-black transition shadow-sm flex items-center gap-2">
                                Lọc
                            </button>
                            
                            <c:if test="${not empty currentSearch or not empty currentFaculty or not empty currentClass}">
                                <a href="${pageContext.request.contextPath}/UserServlet" class="bg-red-50 text-red-600 border border-red-200 hover:bg-red-100 px-3 py-2 rounded-lg transition flex items-center justify-center" title="Xóa bộ lọc">
                                    <i class="fa-solid fa-xmark"></i>
                                </a>
                            </c:if>
                        </div>
                    </form>
                </div>

                <div class="overflow-x-auto flex-grow min-h-[400px]">
                    <table class="min-w-full divide-y divide-gray-200">
                        <thead class="bg-gray-100">
                            <tr>
                                <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider w-16">STT</th>
                                <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider">Họ Tên / Email</th>
                                <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider">Khoa / Lớp</th>
                                <th class="px-6 py-3 text-left text-xs font-bold text-gray-500 uppercase tracking-wider">Mã SV</th>
                                <th class="px-6 py-3 text-right text-xs font-bold text-gray-500 uppercase tracking-wider">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-200">
                            <c:forEach var="u" items="${users}" varStatus="loop">
                                <tr class="hover:bg-green-50 transition duration-150 group">
                                    
                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-bold">
                                        ${(currentPage - 1) * 6 + loop.index + 1}
                                    </td>
                                    
                                    <td class="px-6 py-4 whitespace-nowrap">
                                        <div class="flex items-center">
                                            <div class="flex-shrink-0 h-10 w-10">
                                                <div class="h-10 w-10 rounded-full bg-green-100 flex items-center justify-center text-green-700 font-bold text-lg shadow-inner">
                                                    ${not empty u.fullname ? u.fullname.substring(0, 1).toUpperCase() : 'S'}
                                                </div>
                                            </div>
                                            <div class="ml-4">
                                                <div class="text-sm font-bold text-gray-900">${u.fullname}</div>
                                                <div class="text-xs text-gray-500">${u.email}</div>
                                                <div class="text-xs text-green-600 mt-1 font-medium"><i class="fa-solid fa-phone mr-1"></i>${u.phoneNumber}</div>
                                            </div>
                                        </div>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap">
                                        <div class="text-[11px] text-gray-400 uppercase font-bold tracking-tighter">${not empty u.faculty ? u.faculty : 'Chưa cập nhật'}</div>
                                        <span class="px-2 py-0.5 inline-flex text-xs leading-5 font-bold rounded-md bg-green-100 text-green-800 border border-green-200 mt-1 shadow-sm">
                                            ${u.classid}
                                        </span>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                        <span class="font-mono font-bold bg-gray-100 px-2 py-1 rounded text-gray-700 border border-gray-200">${u.personid}</span>
                                    </td>
                                    <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                        <div class="flex justify-end gap-2 opacity-100 sm:opacity-50 group-hover:opacity-100 transition-opacity">
                                            <a href="${pageContext.request.contextPath}/UserServlet?action=edit&id=${u.id}" class="bg-blue-50 text-blue-600 w-8 h-8 rounded flex items-center justify-center hover:bg-blue-600 hover:text-white transition shadow-sm" title="Sửa hồ sơ">
                                                <i class="fa-solid fa-pen"></i>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/UserServlet?action=delete&id=${u.id}" onclick="return confirm('Xác nhận xóa sinh viên: ${u.fullname}?');" class="bg-red-50 text-red-600 w-8 h-8 rounded flex items-center justify-center hover:bg-red-600 hover:text-white transition shadow-sm" title="Xóa hồ sơ">
                                                <i class="fa-solid fa-trash-can"></i>
                                            </a>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty users}">
                                <tr>
                                    <td colspan="5" class="text-center py-12">
                                        <div class="inline-flex items-center justify-center w-16 h-16 rounded-full bg-gray-50 mb-3">
                                            <i class="fa-solid fa-user-slash text-2xl text-gray-300"></i>
                                        </div>
                                        <p class="text-gray-500 font-medium">Không tìm thấy sinh viên nào phù hợp.</p>
                                        <c:if test="${not empty currentSearch or not empty currentFaculty or not empty currentClass}">
                                            <a href="${pageContext.request.contextPath}/UserServlet" class="text-blue-600 hover:underline mt-2 inline-block text-sm font-bold">Xóa bộ lọc</a>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>

                <div class="bg-white px-4 py-3 flex flex-col sm:flex-row items-center justify-between border-t border-gray-200">
                    <div class="text-sm text-gray-500 mb-2 sm:mb-0">
                        Hiển thị trang <span class="font-bold text-blue-600">${currentPage}</span> / <span class="font-bold">${totalPages > 0 ? totalPages : 1}</span> 
                        (Tổng <span class="font-bold">${totalRecords}</span> hồ sơ)
                    </div>

                    <c:if test="${totalPages > 1}">
                        <nav class="relative z-0 inline-flex rounded-md shadow-sm -space-x-px" aria-label="Pagination">
                            <c:choose>
                                <c:when test="${currentPage > 1}">
                                    <a href="?search=${currentSearch}&filterFaculty=${currentFaculty}&filterClass=${currentClass}&page=${currentPage - 1}" class="relative inline-flex items-center px-3 py-2 rounded-l-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50">
                                        <i class="fa-solid fa-chevron-left text-xs"></i>
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <button disabled class="relative inline-flex items-center px-3 py-2 rounded-l-md border border-gray-200 bg-gray-50 text-sm font-medium text-gray-400 cursor-not-allowed">
                                        <i class="fa-solid fa-chevron-left text-xs"></i>
                                    </button>
                                </c:otherwise>
                            </c:choose>
                            
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <a href="?search=${currentSearch}&filterFaculty=${currentFaculty}&filterClass=${currentClass}&page=${i}" 
                                   class="relative inline-flex items-center px-4 py-2 border text-sm font-medium
                                   ${i == currentPage ? 'z-10 bg-blue-50 border-blue-500 text-blue-600' : 'bg-white border-gray-300 text-gray-500 hover:bg-gray-50'}">
                                    ${i}
                                </a>
                            </c:forEach>

                            <c:choose>
                                <c:when test="${currentPage < totalPages}">
                                    <a href="?search=${currentSearch}&filterFaculty=${currentFaculty}&filterClass=${currentClass}&page=${currentPage + 1}" class="relative inline-flex items-center px-3 py-2 rounded-r-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50">
                                        <i class="fa-solid fa-chevron-right text-xs"></i>
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <button disabled class="relative inline-flex items-center px-3 py-2 rounded-r-md border border-gray-200 bg-gray-50 text-sm font-medium text-gray-400 cursor-not-allowed">
                                        <i class="fa-solid fa-chevron-right text-xs"></i>
                                    </button>
                                </c:otherwise>
                            </c:choose>
                        </nav>
                    </c:if>
                </div>

            </div>
        </div>
    </div>

    <div id="importExcelModal" class="hidden fixed inset-0 bg-gray-900 bg-opacity-60 z-50 flex items-center justify-center backdrop-blur-sm transition-opacity">
        <div class="bg-white rounded-2xl shadow-2xl w-full max-w-md mx-4 overflow-hidden">
            <div class="bg-green-600 px-6 py-4 flex justify-between items-center">
                <h2 class="text-white font-bold text-xl"><i class="fa-solid fa-file-excel mr-2"></i>Import Danh Sách</h2>
                <button type="button" onclick="document.getElementById('importExcelModal').classList.add('hidden')" class="text-white hover:text-red-200 text-3xl leading-none">&times;</button>
            </div>
            
            <form action="${pageContext.request.contextPath}/UserServlet?action=import_excel" method="POST" enctype="multipart/form-data" class="p-6">
                <div class="mb-4">
                    <p class="text-sm text-gray-600 mb-3 border-l-4 border-yellow-400 pl-3 bg-yellow-50 py-2">
                        Vui lòng chuẩn bị file Excel (.xlsx) theo đúng thứ tự 6 cột: 
                        <br><strong>Mã SV | Họ Tên | Email | Khoa | Lớp | SĐT</strong> (Không tính dòng tiêu đề 1).
                    </p>
                    <label class="block text-sm font-bold text-gray-700 mb-2">Chọn file Excel tải lên <span class="text-red-500">*</span></label>
                    <input type="file" name="excelFile" accept=".xlsx, .xls" required class="block w-full text-sm text-gray-500 file:mr-4 file:py-2.5 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-semibold file:bg-green-50 file:text-green-700 hover:file:bg-green-100 cursor-pointer border border-gray-300 rounded-lg">
                </div>
                <div class="flex justify-end gap-3 border-t border-gray-100 pt-4 mt-4">
                    <button type="button" onclick="document.getElementById('importExcelModal').classList.add('hidden')" class="px-5 py-2 bg-gray-100 text-gray-700 font-bold rounded-lg hover:bg-gray-200 transition">Đóng</button>
                    <button type="submit" class="px-5 py-2 bg-green-600 text-white font-bold rounded-lg hover:bg-green-700 transition shadow-md flex items-center gap-2">
                        <i class="fa-solid fa-cloud-arrow-up"></i> Bắt đầu Import
                    </button>
                </div>
            </form>
        </div>
    </div>
<script>
        // 1. Lấy dữ liệu từ Backend đẩy vào mảng JavaScript
        const allUsers = [
            <c:forEach var="u" items="${allUsersForDropdown}">
                { id: "${u.personid}", name: "${u.fullname}" },
            </c:forEach>
        ];

        const searchInput = document.getElementById('searchInput');
        const suggestionBox = document.getElementById('suggestionBox');

        // 2. Bắt sự kiện khi người dùng gõ phím
        searchInput.addEventListener('input', function() {
            const val = this.value.trim().toLowerCase();
            suggestionBox.innerHTML = ''; 
            
            if (val.length === 0) {
                suggestionBox.classList.add('hidden');
                return;
            }

            // Vẫn giữ logic lọc ngầm theo cả Mã SV và Tên
            const filtered = allUsers.filter(u => 
                u.id.toLowerCase().includes(val) || 
                u.name.toLowerCase().includes(val)
            ).slice(0, 8); 

            if (filtered.length > 0) {
                filtered.forEach(u => {
                    const li = document.createElement('li');
                    li.className = 'px-4 py-2.5 hover:bg-blue-50 cursor-pointer text-sm text-gray-700 transition flex items-center gap-2';
                    
                    // CHỈ HIỂN THỊ TÊN SINH VIÊN (Đã bỏ phần u.id)
                    li.innerHTML = '<i class="fa-solid fa-user text-gray-400 text-xs"></i> <span class="font-bold text-gray-900">' + u.name + '</span>';
                    
                    // KHI CLICK CHỌN, CHỈ ĐIỀN TÊN VÀO Ô INPUT
                    li.onclick = () => {
                        searchInput.value = u.name;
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

        // 3. Ẩn Dropdown khi click chuột ra vùng khác trên màn hình
        document.addEventListener('click', function(e) {
            if (e.target !== searchInput && e.target !== suggestionBox) {
                suggestionBox.classList.add('hidden');
            }
        });
    </script>
</body>
</html>
