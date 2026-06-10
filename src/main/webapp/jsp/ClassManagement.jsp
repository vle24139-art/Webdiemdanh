<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản Lý Lớp Học Phần</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        .custom-scrollbar::-webkit-scrollbar { width: 6px; }
        .custom-scrollbar::-webkit-scrollbar-track { background: #f8fafc; border-radius: 4px; }
        .custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 4px; }
        .custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
    </style>
</head>
<body class="bg-gray-100 min-h-screen font-sans">

   <nav class="bg-indigo-800 text-white shadow-md sticky top-0 z-50 mb-8">
    <div class="max-w-7xl mx-auto px-4 py-3 flex justify-between items-center">
        <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-white rounded-full flex items-center justify-center shadow-sm overflow-hidden">
                <img src="${pageContext.request.contextPath}/images/logo.png"
                     alt="Logo"
                     class="w-8 h-8 object-contain">
            </div>
            <div>
                <h1 class="font-bold text-base md:text-lg truncate max-w-[200px] md:max-w-none">
                    ${sessionScope.currentUser.fullname}
                </h1>
                <p class="text-xs text-indigo-200 tracking-wide">
                    Vai trò: ${sessionScope.currentUser.role}
                </p>
            </div>
        </div>
        <div class="flex items-center gap-2">
            <c:if test="${sessionScope.currentUser.role != 'Admin'}">
                <a href="${pageContext.request.contextPath}/ChangePasswordServlet"
                   class="text-white text-sm bg-indigo-700 hover:bg-indigo-600 px-4 py-2 rounded-lg font-bold transition flex items-center gap-2 shadow-sm">
                    <span class="hidden md:inline">Đổi mật khẩu</span>
                    <i class="fa-solid fa-key"></i>
                </a>
            </c:if>
            <a href="${pageContext.request.contextPath}/LoginServlet?action=logout"
               class="text-white text-sm bg-indigo-700 hover:bg-red-500 px-4 py-2 rounded-lg font-bold transition flex items-center gap-2 shadow-sm">
                <span class="hidden md:inline">Đăng xuất</span>
                <i class="fa-solid fa-right-from-bracket"></i>
            </a>
        </div>
    </div>
</nav>

    <div class="max-w-7xl mx-auto px-4 md:px-8 pb-10">
        
        <c:if test="${not empty sessionScope.message}">
            <div id="toastMessage" class="bg-indigo-600 text-white px-6 py-4 rounded-lg shadow-lg mb-6 flex justify-between items-center transform transition-all duration-500 hover:scale-[1.01]">
                <div class="flex items-center gap-3">
                    <i class="fa-solid fa-circle-check text-2xl text-green-300"></i>
                    <span class="font-medium text-lg">${sessionScope.message}</span>
                </div>
                <button onclick="document.getElementById('toastMessage').style.display='none'" class="text-white hover:text-gray-200">
                    <i class="fa-solid fa-xmark text-xl"></i>
                </button>
            </div>
            <c:remove var="message" scope="session" />
        </c:if>

        <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 bg-white p-6 rounded-2xl shadow-sm border border-gray-200 gap-4">
            <div>
                <h1 class="text-3xl font-extrabold text-gray-800 tracking-tight">Danh Sách Lớp Học</h1>
                <p class="text-gray-500 mt-1">Quản lý môn học, sĩ số và theo dõi tiến độ giảng dạy</p>
            </div>
            <div class="flex gap-3 w-full md:w-auto">
                <c:choose>
                    <c:when test="${sessionScope.currentUser.role == 'Admin'}">
                        <button onclick="openAddClassModal()" class="flex-1 md:flex-none bg-blue-600 hover:bg-blue-700 text-white font-bold py-2.5 px-5 rounded-xl shadow-md transition flex items-center justify-center gap-2">
                            <i class="fa-solid fa-plus"></i> Thêm Lớp Mới
                        </button>
                        <a href="${pageContext.request.contextPath}/jsp/AdminDashboard.jsp" 
                           class="flex-1 md:flex-none bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold py-2.5 px-5 rounded-xl border border-gray-300 transition flex items-center justify-center gap-2">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                    </c:when>
                    <c:otherwise>
                        <button onclick="location.reload()" class="flex-1 md:flex-none bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold py-2.5 px-5 rounded-xl border border-gray-300 transition flex items-center justify-center gap-2">
                            <i class="fa-solid fa-rotate-right"></i> Làm mới danh sách
                        </button>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <c:forEach var="c" items="${classes}">
                
                <c:set var="cId" value="${c.courseClassId}" />
                <c:set var="percent" value="${progressMap[cId] != null ? progressMap[cId] : 0}" />
                <c:set var="conducted" value="${conductedMap[cId] != null ? conductedMap[cId] : 0}" />
                <c:set var="total" value="${c.totalSessions > 0 ? c.totalSessions : 15}" />
                <c:set var="isLocked" value="${percent == 100 || c.status == 'Đã đóng'}" />

                <div class="bg-white rounded-2xl shadow-sm border ${isLocked ? 'border-red-300' : 'border-gray-200'} overflow-visible hover:shadow-xl transition-all duration-300 flex flex-col relative">
                    
                    <c:if test="${isLocked}">
                        <div class="absolute -top-3 -right-3 bg-red-500 text-white text-xs font-black px-3 py-1 rounded-full shadow-md z-10 animate-bounce">
                            <i class="fa-solid fa-lock mr-1"></i> ĐÓNG DỮ LIỆU
                        </div>
                    </c:if>

                    <div class="bg-gradient-to-r from-blue-50 to-indigo-50 px-5 py-4 border-b border-gray-100 rounded-t-2xl">
                        <div class="flex justify-between items-start mb-1">
                            <span class="px-2.5 py-1 ${isLocked ? 'bg-red-100 text-red-700' : (c.status == 'Hoạt động' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700')} text-[11px] font-black uppercase tracking-wider rounded-md">
                                ${isLocked ? 'ĐÃ KẾT THÚC' : c.status}
                            </span>
                            <c:if test="${sessionScope.currentUser.role == 'Admin' && not isLocked}">
                                <div class="flex gap-2">
                                    <a href="${pageContext.request.contextPath}/ClassServlet?action=edit&id=${c.id}" class="text-gray-400 hover:text-blue-600 transition" title="Chỉnh sửa"><i class="fa-solid fa-pen-to-square"></i></a>
                                    <a href="${pageContext.request.contextPath}/ClassServlet?action=delete&id=${c.id}" onclick="return confirm('Xóa lớp này toàn bộ dữ liệu sinh viên và lịch sử điểm danh sẽ bị mất vĩnh viễn. Bạn có chắc chắn?');" class="text-gray-400 hover:text-red-600 transition" title="Xóa lớp"><i class="fa-solid fa-trash"></i></a>
                                </div>
                            </c:if>
                        </div>
                        <h3 class="font-bold text-gray-900 text-xl tracking-tight">${c.courseClassId}</h3>
                        <p class="text-gray-600 text-sm font-medium truncate mt-0.5" title="${c.courseName}">${c.courseName}</p>
                    </div>
                    
                    <div class="p-5 flex-grow flex flex-col justify-between">
                        <div class="space-y-4">
                            <div class="flex justify-between items-center bg-gray-50 p-3 rounded-xl border border-gray-100">
                                <div>
                                    <p class="text-[10px] text-gray-400 font-bold uppercase tracking-wider mb-0.5">Sĩ số</p>
                                    <p class="font-black text-indigo-600 text-lg leading-none">
                                        <c:choose><c:when test="${not empty studentCounts[cId]}">${studentCounts[cId]}</c:when><c:otherwise>0</c:otherwise></c:choose>
                                        <i class="fa-solid fa-user text-sm ml-0.5 opacity-50"></i>
                                    </p>
                                </div>
                                <div class="text-right">
                                    <p class="text-[10px] text-gray-400 font-bold uppercase tracking-wider mb-0.5">Giảng viên</p>
                                    <p class="font-bold text-gray-800 text-sm truncate max-w-[120px]" title="${c.teacherName}">${c.teacherName}</p>
                                </div>
                            </div>

                            <div class="mt-2">
                                <div class="flex justify-between items-end mb-1.5">
                                    <p class="text-xs font-bold ${isLocked ? 'text-red-600' : 'text-blue-700'} uppercase">
                                        <i class="fa-solid ${isLocked ? 'fa-flag-checkered' : 'fa-chart-line'} mr-1"></i> Tiến độ
                                    </p>
                                    <p class="text-xs font-bold text-gray-500">${conducted}/${total} buổi (<span class="${isLocked ? 'text-red-600' : 'text-blue-600'}">${percent}%</span>)</p>
                                </div>
                                <div class="w-full bg-gray-200 rounded-full h-2 shadow-inner overflow-hidden">
                                    <div class="h-2 rounded-full transition-all duration-1000 ${isLocked ? 'bg-red-500' : 'bg-gradient-to-r from-blue-400 to-blue-600'}" style="width: ${percent}%"></div>
                                </div>
                            </div>
                        </div>

                        <div class="mt-5 pt-4 border-t border-dashed border-gray-200">
                            <button onclick="openStudentManager('${c.courseClassId}')" ${isLocked && sessionScope.currentUser.role != 'Admin' ? 'disabled' : ''} class="w-full ${isLocked ? 'bg-gray-100 text-gray-400 border border-gray-200 cursor-not-allowed' : 'bg-gray-800 text-white hover:bg-black shadow-sm'} py-2.5 rounded-lg text-sm font-bold transition flex justify-center items-center gap-2">
                                <c:choose>
                                    <c:when test="${isLocked}">
                                        <i class="fa-solid fa-lock"></i> Lớp Khóa (Chỉ Xem Danh Sách)
                                    </c:when>
                                    <c:otherwise>
                                        <i class="fa-solid fa-user-plus"></i> Quản lý danh sách sinh viên
                                    </c:otherwise>
                                </c:choose>
                            </button>
                        </div>
                    </div>

                    <div class="px-5 py-4 ${isLocked ? 'bg-red-50' : 'bg-gray-50'} border-t ${isLocked ? 'border-red-100' : 'border-gray-100'} rounded-b-2xl">
                        <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_sessions&courseClassId=${c.courseClassId}" 
                           class="w-full flex items-center justify-center gap-2 bg-white border-2 ${isLocked ? 'border-red-400 text-red-600 hover:bg-red-50' : 'border-indigo-600 text-indigo-700 hover:bg-indigo-600 hover:text-white'} font-bold py-2 rounded-xl transition">
                            <c:choose>
                                <c:when test="${isLocked}">
                                    <i class="fa-solid fa-eye"></i> Xem Báo Cáo & Dữ Liệu Cũ
                                </c:when>
                                <c:otherwise>
                                    <i class="fa-solid fa-qrcode"></i> Lộ trình & Điểm Danh
                                </c:otherwise>
                            </c:choose>
                        </a>
                    </div>
                </div>
            </c:forEach>
        </div>
        
        <c:if test="${empty classes}">
            <div class="bg-white rounded-3xl border border-dashed border-gray-300 p-16 text-center shadow-sm mt-6">
                <div class="w-24 h-24 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-6"><i class="fa-solid fa-chalkboard-user text-5xl text-gray-300"></i></div>
                <h2 class="text-2xl font-bold text-gray-800 mb-2">Chưa có lớp học nào</h2>
                <p class="text-gray-500">Hiện tại bạn chưa được phân công lớp học phần nào.</p>
            </div>
        </c:if>

    </div>

    <div id="addClassModal" class="hidden fixed inset-0 bg-gray-900 bg-opacity-60 z-50 flex items-center justify-center backdrop-blur-sm transition-opacity">
        <div class="bg-white rounded-2xl shadow-2xl w-full max-w-lg mx-4 overflow-hidden transform scale-95 transition-transform duration-300" id="modalContent">
            <div class="bg-blue-600 px-6 py-4 flex justify-between items-center">
                <h2 class="text-white font-bold text-xl" id="modalTitle">Thêm Lớp Mới</h2>
                <button onclick="closeAddClassModal()" class="text-white hover:text-red-200 text-3xl leading-none">&times;</button>
            </div>
            <form action="${pageContext.request.contextPath}/ClassServlet" method="POST" class="p-6">
                <input type="hidden" name="id" id="classId" value="${classroom.id}">
                <div class="grid grid-cols-2 gap-4 mb-4">
                    <div class="col-span-2 sm:col-span-1">
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Mã Lớp Học Phần <span class="text-red-500">*</span></label>
                        <input type="text" name="courseClassId" id="modalCourseClassId" value="${classroom.courseClassId}" required 
                               class="w-full border border-gray-300 p-2.5 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none ${not empty classroom ? 'bg-gray-100 cursor-not-allowed' : ''}"
                               ${not empty classroom ? 'readonly title="Không thể đổi Mã Lớp sau khi tạo"' : ''}>
                    </div>
                    <div class="col-span-2 sm:col-span-1">
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Số buổi học <span class="text-red-500">*</span></label>
                        <input type="number" name="totalSessions" id="totalSessions" min="1" max="50" value="${classroom.totalSessions}"
                               class="w-full border border-gray-300 p-2.5 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none ${not empty classroom ? 'bg-gray-100 cursor-not-allowed' : ''}" 
                               placeholder="VD: 15" ${empty classroom ? 'required' : 'readonly title="Không thể đổi số buổi sau khi tạo lớp"'}>
                    </div>
                </div>
                <div class="mb-4">
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Tên Môn Học <span class="text-red-500">*</span></label>
                    <input type="text" name="courseName" id="courseName" value="${classroom.courseName}" required class="w-full border border-gray-300 p-2.5 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none">
                </div>
                <div class="mb-4">
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Giảng Viên <span class="text-red-500">*</span></label>
                    <select name="teacherInfo" id="teacherInfo" required class="w-full border border-gray-300 p-2.5 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none">
                        <option value="">-- Chọn giảng viên --</option>
                        <c:forEach var="t" items="${teachers}">
                            <option value="${t.personid}|${t.fullname}" ${classroom.teacherId == t.personid ? 'selected' : ''}>${t.fullname} (${t.personid})</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-6">
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Trạng Thái Lớp</label>
                    <select name="status" id="status" class="w-full border border-gray-300 p-2.5 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none">
                        <option value="Hoạt động" ${classroom.status == 'Hoạt động' ? 'selected' : ''}>Hoạt động (Đang mở)</option>
                        <option value="Đã đóng" ${classroom.status == 'Đã đóng' ? 'selected' : ''}>Đã đóng (Khóa dữ liệu)</option>
                    </select>
                </div>
                <div class="flex justify-end gap-3 border-t border-gray-100 pt-4">
                    <button type="button" onclick="closeAddClassModal()" class="px-5 py-2.5 bg-gray-100 text-gray-700 font-bold rounded-xl hover:bg-gray-200 transition">Hủy bỏ</button>
                    <button type="submit" class="px-5 py-2.5 bg-blue-600 text-white font-bold rounded-xl hover:bg-blue-700 transition shadow-md">Lưu Lớp Học</button>
                </div>
            </form>
        </div>
    </div>

    <div id="studentManagerModal" class="hidden fixed inset-0 bg-gray-900 bg-opacity-70 z-[60] flex items-center justify-center backdrop-blur-sm transition-opacity">
        <div class="bg-white rounded-2xl shadow-2xl w-full max-w-5xl h-[85vh] mx-4 overflow-hidden flex flex-col" id="studentManagerContent">
            <div class="bg-indigo-700 px-6 py-4 flex justify-between items-center shrink-0">
                <div>
                    <h2 class="text-white font-bold text-xl">Quản Lý Danh Sách: <span id="mgrClassName" class="text-yellow-300"></span></h2>
                    <p class="text-indigo-200 text-sm">Thêm sinh viên từ các lớp hành chính hoặc tìm kiếm sinh viên học lại/cải thiện.</p>
                </div>
                <button onclick="closeStudentManager()" class="text-white hover:text-red-200 text-3xl leading-none">&times;</button>
            </div>
            
            <div class="flex-grow flex flex-col md:flex-row p-4 gap-4 overflow-hidden bg-gray-100">
                <div class="flex-1 bg-white border border-gray-200 rounded-xl flex flex-col overflow-hidden shadow-sm">
                    <div class="p-3 bg-gray-50 border-b flex flex-col gap-2 shrink-0">
                        <h3 class="font-bold text-gray-700 text-sm uppercase"><i class="fa-solid fa-magnifying-glass mr-1"></i> Tra cứu toàn trường</h3>
                        <select id="adminClassFilter" onchange="filterAvailableStudents()" class="w-full border border-gray-300 p-2 rounded text-sm focus:ring-1 focus:ring-blue-500 outline-none">
                            <option value="">-- Tất cả lớp hành chính --</option>
                        </select>
                        <input type="text" id="searchInput" onkeyup="filterAvailableStudents()" class="w-full border border-gray-300 p-2 rounded text-sm focus:ring-1 focus:ring-blue-500 outline-none" placeholder="Nhập tên hoặc mã SV (Học cải thiện)...">
                    </div>
                    <div id="availableList" class="flex-grow overflow-y-auto p-2 space-y-1 custom-scrollbar"></div>
                    <div class="p-3 bg-gray-50 border-t shrink-0">
                        <button onclick="addAllVisible()" class="w-full bg-blue-100 text-blue-700 hover:bg-blue-200 py-2 rounded text-sm font-bold transition">
                            <i class="fa-solid fa-angles-right"></i> Thêm tất cả đang hiển thị
                        </button>
                    </div>
                </div>

                <div class="hidden md:flex flex-col justify-center items-center px-2">
                    <i class="fa-solid fa-arrow-right-arrow-left text-3xl text-gray-300"></i>
                </div>

                <div class="flex-1 bg-white border border-indigo-200 rounded-xl flex flex-col overflow-hidden shadow-sm ring-1 ring-indigo-50">
                    <div class="p-3 bg-indigo-50 border-b border-indigo-100 flex justify-between items-center shrink-0">
                        <h3 class="font-bold text-indigo-800 text-sm uppercase"><i class="fa-solid fa-user-check mr-1"></i> Đã chọn vào lớp</h3>
                        <span class="bg-indigo-600 text-white text-xs px-2 py-1 rounded-full font-bold">Sĩ số: <span id="selectedCount">0</span></span>
                    </div>
                    <div id="selectedList" class="flex-grow overflow-y-auto p-2 space-y-1 custom-scrollbar"></div>
                    <div class="p-3 bg-indigo-50 border-t border-indigo-100 shrink-0">
                        <button onclick="removeAll()" class="w-full bg-red-100 text-red-700 hover:bg-red-200 py-2 rounded text-sm font-bold transition">
                            <i class="fa-solid fa-trash-can"></i> Xóa tất cả
                        </button>
                    </div>
                </div>
            </div>
            
            <div class="bg-white border-t px-6 py-4 flex justify-end gap-3 shrink-0">
                <button onclick="closeStudentManager()" class="px-5 py-2.5 bg-gray-100 text-gray-700 font-bold rounded-xl hover:bg-gray-200 transition">Hủy bỏ</button>
                <form id="saveListForm" action="${pageContext.request.contextPath}/EnrollStudentServlet" method="POST">
                    <input type="hidden" name="courseClassId" id="submit_courseClassId">
                    <input type="hidden" name="studentIds" id="submit_studentIds">
                    <button type="button" onclick="submitStudentList()" class="px-6 py-2.5 bg-indigo-600 text-white font-bold rounded-xl hover:bg-indigo-700 transition shadow-md flex items-center gap-2">
                        <i class="fa-solid fa-floppy-disk"></i> Lưu Danh Sách Môn Học
                    </button>
                </form>
            </div>
        </div>
    </div>

    <script>
        const allStudents = ${empty allStudentsJson ? '[]' : allStudentsJson};
        const enrolledDataRaw = ${empty enrolledStudentsJson ? '{}' : enrolledStudentsJson};
        
        const enrolledData = {};
        for(let key in enrolledDataRaw) {
            enrolledData[key] = enrolledDataRaw[key].split(',').map(id => id.trim()).filter(id => id !== '');
        }

        let currentCourseId = ''; let selectedSet = new Set(); let currentVisibleLeftIds = [];

        document.addEventListener("DOMContentLoaded", () => {
            const adminClasses = [...new Set(allStudents.map(s => s.cls).filter(c => c !== ''))].sort();
            const filterDropdown = document.getElementById('adminClassFilter');
            adminClasses.forEach(cls => {
                const opt = document.createElement('option'); opt.value = cls; opt.innerText = "Sinh viên Lớp " + cls;
                filterDropdown.appendChild(opt);
            });
        });

        function openStudentManager(courseClassId) {
            currentCourseId = courseClassId; document.getElementById('mgrClassName').innerText = courseClassId;
            document.getElementById('submit_courseClassId').value = courseClassId;
            const currentList = enrolledData[courseClassId] || []; selectedSet = new Set(currentList);
            document.getElementById('adminClassFilter').value = ''; document.getElementById('searchInput').value = '';
            filterAvailableStudents(); document.getElementById('studentManagerModal').classList.remove('hidden');
        }

        function closeStudentManager() { document.getElementById('studentManagerModal').classList.add('hidden'); }

        function filterAvailableStudents() {
            const filterCls = document.getElementById('adminClassFilter').value;
            const searchKw = document.getElementById('searchInput').value.toLowerCase().trim();
            const leftListEl = document.getElementById('availableList');
            const rightListEl = document.getElementById('selectedList');
            let leftHTML = ''; let rightHTML = ''; currentVisibleLeftIds = []; 

            allStudents.forEach(s => {
                if (selectedSet.has(s.id)) {
                    rightHTML += `
                        <div class="flex justify-between items-center p-2.5 bg-indigo-100/50 hover:bg-indigo-100 border border-indigo-200 rounded-lg transition group">
                            <div><span class="font-bold text-sm text-indigo-900">\${s.id}</span> - <span class="text-sm font-medium text-gray-800">\${s.name}</span> <span class="text-[11px] font-bold text-indigo-500 bg-white px-1 py-0.5 rounded ml-1">\${s.cls}</span></div>
                            <button type="button" onclick="removeStudent('\${s.id}')" class="text-red-400 hover:text-red-600 bg-white rounded-full w-6 h-6 flex items-center justify-center shadow-sm opacity-50 group-hover:opacity-100 transition"><i class="fa-solid fa-minus"></i></button>
                        </div>`;
                } else {
                    let matchClass = (filterCls === '' || s.cls === filterCls);
                    let matchSearch = (searchKw === '' || s.name.toLowerCase().includes(searchKw) || s.id.toLowerCase().includes(searchKw));
                    if (matchClass && matchSearch) {
                        currentVisibleLeftIds.push(s.id);
                        leftHTML += `
                            <div class="flex justify-between items-center p-2.5 bg-white hover:bg-blue-50 border border-gray-100 rounded-lg cursor-pointer transition shadow-sm" onclick="addStudent('\${s.id}')">
                                <div><span class="font-bold text-sm text-gray-800">\${s.id}</span> - <span class="text-sm text-gray-700">\${s.name}</span> <span class="text-xs text-gray-400 ml-1">(\${s.cls})</span></div>
                                <button type="button" class="text-blue-500 hover:text-blue-700 bg-blue-100 rounded-full w-6 h-6 flex items-center justify-center"><i class="fa-solid fa-plus"></i></button>
                            </div>`;
                    }
                }
            });

            leftListEl.innerHTML = leftHTML || '<p class="text-gray-400 text-sm italic p-4 text-center">Không tìm thấy sinh viên.</p>';
            rightListEl.innerHTML = rightHTML || '<p class="text-gray-400 text-sm italic p-4 text-center">Lớp này chưa có sinh viên.</p>';
            document.getElementById('selectedCount').innerText = selectedSet.size;
        }

        function addStudent(id) { selectedSet.add(id); filterAvailableStudents(); }
        function removeStudent(id) { selectedSet.delete(id); filterAvailableStudents(); }
        function addAllVisible() { if (currentVisibleLeftIds.length === 0) return; currentVisibleLeftIds.forEach(id => selectedSet.add(id)); filterAvailableStudents(); }
        function removeAll() { if (selectedSet.size === 0) return; if(confirm("Xóa tất cả sinh viên khỏi lớp học phần này?")) { selectedSet.clear(); filterAvailableStudents(); } }
        function submitStudentList() { const arr = Array.from(selectedSet); document.getElementById('submit_studentIds').value = arr.join(','); document.getElementById('saveListForm').submit(); }

        const addClassModal = document.getElementById('addClassModal'); const modalContent = document.getElementById('modalContent');
        function openAddClassModal() {
            document.getElementById('modalTitle').innerText = 'Thêm Lớp Học Mới'; document.getElementById('classId').value = ''; 
            const modalCourseClassId = document.getElementById('modalCourseClassId'); modalCourseClassId.value = ''; modalCourseClassId.readOnly = false; modalCourseClassId.classList.remove('bg-gray-100', 'cursor-not-allowed');
            document.getElementById('courseName').value = ''; document.getElementById('teacherInfo').value = ''; document.getElementById('status').value = 'Hoạt động';
            const totalSessionsInput = document.getElementById('totalSessions'); totalSessionsInput.value = ''; totalSessionsInput.readOnly = false; totalSessionsInput.classList.remove('bg-gray-100', 'cursor-not-allowed');
            addClassModal.classList.remove('hidden'); setTimeout(() => modalContent.classList.remove('scale-95'), 10);
        }
        function closeAddClassModal() {
            modalContent.classList.add('scale-95'); setTimeout(() => addClassModal.classList.add('hidden'), 300);
            if (window.location.search.includes('action=edit')) window.history.replaceState({}, document.title, window.location.pathname);
        }

        <c:if test="${not empty classroom}">
            document.addEventListener("DOMContentLoaded", function() {
                document.getElementById('modalTitle').innerText = 'Cập Nhật Lớp Học'; addClassModal.classList.remove('hidden'); setTimeout(() => modalContent.classList.remove('scale-95'), 10);
            });
        </c:if>

        setTimeout(() => { const toast = document.getElementById('toastMessage'); if(toast) { toast.style.opacity = '0'; setTimeout(() => toast.style.display = 'none', 500); } }, 5000);
    </script>
</body>
</html>
