<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Lộ Trình Điểm Danh - ${currentClassId}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <script src="https://cdnjs.cloudflare.com/ajax/libs/qrcodejs/1.0.0/qrcode.min.js"></script>
</head>
<body class="bg-gray-50 p-4 md:p-8 min-h-screen font-sans">

    <c:if test="${not empty sessionScope.message}">
        <div id="securityAlert" class="max-w-5xl mx-auto bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6 rounded shadow-sm flex justify-between items-center transition-all duration-300">
            <div class="font-bold text-sm"><i class="fa-solid fa-shield-halved mr-2 text-lg"></i>${sessionScope.message}</div>
            <button onclick="document.getElementById('securityAlert').style.display='none'"><i class="fa-solid fa-xmark text-lg"></i></button>
        </div>
        <c:remove var="message" scope="session" />
    </c:if>

    <div class="max-w-5xl mx-auto">

        <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 bg-white px-6 py-5 rounded-2xl shadow-sm border border-gray-200 gap-4">
            <div>
                <h1 class="text-2xl font-extrabold text-gray-800 tracking-tight flex items-center gap-3">
                    <img src="${pageContext.request.contextPath}/images/logo.png" alt="Logo" class="h-8 object-contain">
                    Lộ Trình Buổi Học
                </h1>
                <p class="text-gray-500 text-sm mt-1.5">
                    Lớp: <span class="font-bold text-indigo-600 bg-indigo-50 px-2 py-0.5 rounded">${currentClassId}</span>
                    <span class="mx-2 text-gray-300">|</span>
                    Sĩ số: <strong class="text-gray-700">${totalStudents}</strong>
                </p>
            </div>

            <div class="flex flex-wrap gap-2 w-full md:w-auto">
                <a href="${pageContext.request.contextPath}/AttendanceServlet?action=view_report&classId=${currentClassId}"
                   class="flex-1 md:flex-none flex items-center justify-center bg-teal-600 text-white hover:bg-teal-700 transition px-5 py-2.5 rounded-xl shadow-sm font-bold text-sm gap-2 whitespace-nowrap">
                    <i class="fa-solid fa-users-viewfinder text-base"></i> Báo Cáo & Sinh Viên
                </a>
                <a href="${pageContext.request.contextPath}/ClassServlet"
                   class="flex-1 md:flex-none flex items-center justify-center text-gray-600 hover:text-gray-900 transition bg-gray-100 hover:bg-gray-200 px-5 py-2.5 rounded-xl font-bold border border-gray-200 gap-2 text-sm whitespace-nowrap">
                    <i class="fa-solid fa-arrow-left"></i> Về Lớp Học
                </a>
            </div>
        </div>

        <c:if test="${isClassLocked}">
            <div class="mb-6 px-5 py-3.5 bg-red-50 border border-red-200 rounded-xl flex items-center text-red-700 shadow-sm">
                <i class="fa-solid fa-lock text-xl mr-3 opacity-80"></i>
                <p class="font-medium text-sm">
                    <strong class="font-bold">Lớp học phần đã kết thúc!</strong> Hệ thống đang ở chế độ <strong>Chỉ Xem</strong>. Không thể chỉnh sửa điểm danh.
                </p>
            </div>
        </c:if>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4 pb-10">
            <c:forEach var="s" items="${sessionCards}">
                <div class="bg-white rounded-2xl shadow-sm border ${isClassLocked ? 'border-gray-200 bg-gray-50/30' : (s.open ? 'border-green-400 shadow-md ring-2 ring-green-50' : 'border-gray-200')} p-5 flex flex-col hover:shadow-md transition duration-300">

                    <div class="flex items-start justify-between mb-4 border-b border-gray-100 pb-3">
                        <div class="flex items-center gap-3.5">
                            <div class="w-12 h-12 rounded-full flex items-center justify-center font-black text-lg shrink-0 ${isClassLocked ? 'bg-gray-200 text-gray-500' : (s.pending ? 'bg-gray-100 text-gray-400' : (s.open ? 'bg-green-100 text-green-600 animate-pulse' : 'bg-indigo-100 text-indigo-600'))}">
                                ${s.sessionIndex}
                            </div>
                            <div>
                                <h3 class="text-lg font-bold ${isClassLocked ? 'text-gray-700' : (s.open ? 'text-green-700' : 'text-gray-800')}">${s.sessionName}</h3>
                                <p class="text-xs text-gray-500 font-medium mt-0.5 tracking-wide">
                                    <i class="fa-regular fa-calendar-days mr-1 text-gray-400"></i> ${s.displayDate}
                                    <span class="mx-1.5 text-gray-300">|</span>
                                    <i class="fa-regular fa-clock mr-1 text-gray-400"></i> ${s.displayTime}
                                </p>
                            </div>
                        </div>
                    </div>

                    <div class="mt-auto pt-2 flex flex-wrap items-center gap-2.5">
                        <c:choose>
                            <c:when test="${isClassLocked}">
                                <span class="bg-red-50 text-red-600 px-3 py-2 rounded-xl text-xs font-black uppercase tracking-wide border border-red-200"><i class="fa-solid fa-lock mr-1"></i> Khóa</span>
                                <a href="AttendanceServlet?action=view_session_logs&sessionId=${s.id}&sessionName=${s.sessionName}" class="flex-1 bg-white border border-gray-300 hover:bg-gray-100 text-gray-700 py-2 rounded-xl text-sm font-bold transition flex items-center justify-center gap-2">
                                    <i class="fa-solid fa-eye text-gray-500"></i> Xem Điểm Danh
                                </a>
                            </c:when>

                            <c:when test="${s.pending}">
                                <form action="${pageContext.request.contextPath}/AttendanceServlet" method="POST" class="flex w-full items-center gap-2 bg-gray-50 p-1.5 rounded-xl border border-gray-200" onsubmit="return openSessionWithLocation(this);">
                                    <input type="hidden" name="action" value="open_session">
                                    <input type="hidden" name="sessionId" value="${s.id}">
                                    <input type="hidden" name="courseClassId" value="${currentClassId}">
                                    <input type="hidden" name="latitude" value="">
                                    <input type="hidden" name="longitude" value="">
                                    <input type="hidden" name="accuracy" value="">
                                    <input type="hidden" name="radius" value="50"> <!-- Bán kính cho phép quét là 50 mét -->
                                    <select name="duration" class="bg-white border border-gray-300 p-2 rounded-lg text-sm font-bold text-indigo-900 outline-none flex-1 focus:ring-2 focus:ring-indigo-500">
                                        <option value="5">5 Phút</option>
                                        <option value="10" selected>10 Phút</option>
                                        <option value="15">15 Phút</option>
                                    </select>
                                    <button type="submit" class="flex-1 bg-indigo-600 hover:bg-indigo-700 text-white py-2 rounded-lg text-sm font-bold transition shadow-sm flex items-center justify-center gap-1.5"><i class="fa-solid fa-play"></i> Bắt đầu</button>
                                </form>
                            </c:when>

                            <c:when test="${s.open}">
                                <span class="flex-1 text-center bg-green-100 text-green-700 py-2 rounded-xl text-xs font-black uppercase tracking-wide border border-green-200"><i class="fa-solid fa-circle-dot animate-pulse mr-1"></i> Đang mở</span>
                                <button onclick="openQRModal('${s.id}', '${currentClassId}', '${s.qrCodeValue}', '${s.sessionName}')" class="flex-1 bg-green-600 hover:bg-green-700 text-white py-2 rounded-xl text-sm font-bold shadow-md transition flex items-center justify-center gap-1.5"><i class="fa-solid fa-qrcode"></i> Chiếu QR</button>
                                <a href="AttendanceServlet?action=view_session_logs&sessionId=${s.id}&sessionName=${s.sessionName}" class="flex-1 bg-indigo-100 hover:bg-indigo-200 text-indigo-700 py-2 rounded-xl text-sm font-bold transition flex items-center justify-center gap-1.5"><i class="fa-solid fa-list"></i> Kiểm tra</a>
                            </c:when>

                            <c:otherwise>
                                <span class="bg-gray-100 text-gray-500 px-3 py-2 rounded-xl text-xs font-black uppercase tracking-wide border border-gray-200">Hoàn tất</span>
                                <a href="AttendanceServlet?action=view_session_logs&sessionId=${s.id}&sessionName=${s.sessionName}" class="flex-1 bg-white border border-gray-300 hover:border-indigo-600 hover:text-indigo-600 text-gray-700 py-2 rounded-xl text-sm font-bold transition flex items-center justify-center gap-2"><i class="fa-solid fa-pen-to-square text-gray-400"></i> Chỉnh sửa</a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>

    <div id="qrModal" class="hidden fixed inset-0 z-50 bg-gray-900 bg-opacity-95 flex flex-col items-center justify-center backdrop-blur-md transition-opacity">
        <button onclick="closeQRModal()" class="absolute top-6 right-8 text-white hover:text-red-400 transition text-5xl font-light">&times;</button>
        <h2 id="qrModalTitle" class="text-white text-4xl font-black mb-2 tracking-wide drop-shadow-lg text-center">MÃ ĐIỂM DANH</h2>
        <div class="flex gap-4 mb-6">
            <div class="bg-gray-800 text-white px-4 py-2 rounded-xl border border-gray-700">Sĩ số: <span id="liveTotal" class="font-bold text-yellow-400 text-xl">${totalStudents != null ? totalStudents : 0}</span></div>
            <div class="bg-gray-800 text-white px-4 py-2 rounded-xl border border-gray-700">Đã quét: <span id="livePresent" class="font-bold text-green-400 text-xl">0</span></div>
        </div>
        <div class="bg-white p-6 rounded-3xl shadow-[0_0_50px_rgba(255,255,255,0.2)] flex flex-col items-center transform transition-transform scale-100 duration-300">
            <div id="qrcode" class="border-4 border-gray-100 p-2 rounded-xl"></div>
            <div class="w-full mt-4">
                <div class="flex justify-between text-xs font-bold text-gray-400 mb-1">
                    <span>Mã QR tự động đổi sau:</span>
                    <span id="qrTimerText" class="text-indigo-600">30s</span>
                </div>
                <div class="w-full bg-gray-200 rounded-full h-1.5">
                    <div id="qrProgressBar" class="bg-indigo-600 h-1.5 rounded-full transition-all duration-1000 ease-linear" style="width: 100%"></div>
                </div>
            </div>
            <p class="mt-4 text-gray-500 font-medium text-sm text-center">Sử dụng điện thoại quét mã để điểm danh.<br>Hệ thống tự động yêu cầu đăng nhập nếu cần.</p>
        </div>
    </div>

    <script>
        let qrCodeObj = null; let refreshInterval = null; let statsInterval = null; let countdownInterval = null;
        let currentSessionId = ''; let currentClassId = ''; let timeLeft = 30;
        const apiBaseUrl = window.location.origin + '${pageContext.request.contextPath}';
        const qrBaseUrl = 'https://maryam-noncatastrophic-consentaneously.ngrok-free.dev' + '${pageContext.request.contextPath}';

        function openQRModal(sessionId, classId, initialCode, sessionName) {
            try {
                if(statsInterval) clearInterval(statsInterval); if(countdownInterval) clearInterval(countdownInterval);
                currentSessionId = sessionId; currentClassId = classId; document.getElementById('qrModalTitle').innerText = sessionName.toUpperCase();
                drawQR(initialCode); document.getElementById('qrModal').classList.remove('hidden');
                startLiveStats(); startQRRefreshTimer();
            } catch (error) { console.error("Lỗi:", error); }
        }

        function drawQR(codeValue) {
            const fullScanUrl = qrBaseUrl + '/AttendanceServlet?action=mobile_scan&code=' + codeValue;
            const qrContainer = document.getElementById("qrcode"); qrContainer.innerHTML = "";
            qrCodeObj = new QRCode(qrContainer, { text: fullScanUrl, width: 320, height: 320, colorDark : "#000000", colorLight : "#ffffff", correctLevel : QRCode.CorrectLevel.H });
        }

        function refreshQRCode() {
            const params = new URLSearchParams(); params.append("action", "refresh_qr"); params.append("sessionId", currentSessionId); params.append("courseClassId", currentClassId);
            fetch(apiBaseUrl + '/AttendanceServlet', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: params.toString() })
            .then(response => response.json())
            .then(data => { if(data.status === "success") drawQR(data.qrCodeValue); })
        }

        function startLiveStats() { fetchStats(); statsInterval = setInterval(fetchStats, 3000); }
        function fetchStats() {
            fetch(apiBaseUrl + '/AttendanceServlet?action=get_live_stats&sessionId=' + currentSessionId + '&courseClassId=' + currentClassId)
            .then(response => response.json())
            .then(data => { if(data.total !== undefined) document.getElementById('liveTotal').innerText = data.total; if(data.present !== undefined) document.getElementById('livePresent').innerText = data.present; })
        }

        function startQRRefreshTimer() {
            timeLeft = 30; updateProgressBar();
            countdownInterval = setInterval(() => {
                timeLeft--; updateProgressBar();
                if (timeLeft <= 0) { refreshQRCode(); timeLeft = 30; }
            }, 1000);
        }

        function updateProgressBar() {
            document.getElementById('qrTimerText').innerText = timeLeft + "s";
            document.getElementById('qrProgressBar').style.width = (timeLeft / 30) * 100 + "%";
        }

        function closeQRModal() {
            document.getElementById('qrModal').classList.add('hidden');
            clearInterval(statsInterval); clearInterval(countdownInterval); window.location.reload();
        }

        document.addEventListener('keydown', function(event) {
            if (event.key === "Escape" && !document.getElementById('qrModal').classList.contains('hidden')) closeQRModal();
        });

        // Hàm lấy vị trí GPS trước khi submit form mở điểm danh
        function getLocationOnce(options) {
            return new Promise((resolve, reject) => {
                navigator.geolocation.getCurrentPosition(resolve, reject, options);
            });
        }

        function buildLocationErrorMessage(error) {
            if (!window.isSecureContext) {
                return "Trinh duyet dang mo trong boi canh khong an toan. Hay mo he thong bang HTTPS hoac localhost de duoc phep lay vi tri.";
            }
            if (!error) {
                return "Khong the xac dinh vi tri hien tai.";
            }
            if (error.code === 1) {
                return "Trinh duyet dang chan quyen truy cap vi tri. Hay cho phep Location trong cai dat trinh duyet.";
            }
            if (error.code === 2) {
                return "Thiet bi khong lay duoc tin hieu vi tri. Hay bat GPS va di chuyen den noi thoang hon.";
            }
            if (error.code === 3) {
                return "Lay vi tri bi qua thoi gian cho. Hay giu man hinh sang va thu lai.";
            }
            return "Khong the xac dinh vi tri hien tai.";
        }

        async function requestBestLocation() {
            if (!navigator.geolocation) {
                throw new Error("Trinh duyet khong ho tro GPS.");
            }

            let bestPosition = null;
            let lastError = null;
            const attempts = [
                { enableHighAccuracy: true, timeout: 12000, maximumAge: 0 },
                { enableHighAccuracy: true, timeout: 18000, maximumAge: 0 },
                { enableHighAccuracy: false, timeout: 10000, maximumAge: 30000 }
            ];

            for (const options of attempts) {
                try {
                    const position = await getLocationOnce(options);
                    if (!bestPosition || position.coords.accuracy < bestPosition.coords.accuracy) {
                        bestPosition = position;
                    }

                    if (bestPosition.coords.accuracy <= 25 || !options.enableHighAccuracy) {
                        return bestPosition;
                    }
                } catch (error) {
                    lastError = error;
                    if (error && error.code === 1) {
                        break;
                    }
                }
            }

            if (bestPosition) {
                return bestPosition;
            }

            throw lastError || new Error("Khong the xac dinh vi tri hien tai.");
        }

        function openSessionWithLocation(formElement) {
            if (navigator.geolocation) {
                const submitBtn = formElement.querySelector('button[type="submit"]');
                const originalText = submitBtn.innerHTML;
                
                // Hiệu ứng chờ khi đang định vị
                submitBtn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Định vị...';
                submitBtn.disabled = true;

                requestBestLocation().then(
                    function(position) {
                        formElement.elements['latitude'].value = position.coords.latitude;
                        formElement.elements['longitude'].value = position.coords.longitude;
                        formElement.elements['accuracy'].value = Math.round(position.coords.accuracy || 0);
                        formElement.submit(); 
                    }).catch(function(error) {
                        console.warn("Lỗi lấy vị trí: " + error.message);
                        var confirmContinue = confirm("Hệ thống không thể lấy vị trí GPS của bạn. Nếu tiếp tục, hệ thống sẽ KHÔNG áp dụng bảo mật khoảng cách đối với sinh viên (chỉ áp dụng khóa thiết bị). Bạn có muốn tiếp tục mở điểm danh?");
                        if (confirmContinue) {
                            formElement.submit();
                        } else {
                            submitBtn.innerHTML = originalText;
                            submitBtn.disabled = false;
                        }
                    });
            } else {
                alert("Trình duyệt của bạn không hỗ trợ định vị GPS. Hệ thống sẽ mở điểm danh ở chế độ mặc định.");
                formElement.submit();
            }
            return false; // Chặn form tự submit
        }
    </script>
</body>
</html>
