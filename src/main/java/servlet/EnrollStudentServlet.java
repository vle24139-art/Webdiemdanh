package servlet;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.AppConstants;
import util.FirestoreUtils;
import util.ServletUtils;
import util.SessionUtils;
import util.TextUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet(name = "EnrollStudentServlet", urlPatterns = {"/EnrollStudentServlet"})
public class EnrollStudentServlet extends HttpServlet {
    @Override
    protected void doPost(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireTeacherOrAdmin(req, resp)) {
            return;
        }

        req.setCharacterEncoding("UTF-8");
        final String courseClassId = TextUtils.trimToNull(req.getParameter("courseClassId"));
        final String rawIds = TextUtils.trimToEmpty(req.getParameter("studentIds"));

        if (courseClassId == null) {
            ServletUtils.setSessionMessage(req, "Dữ liệu không hợp lệ: Thiếu mã lớp học phần.");
            ServletUtils.redirect(resp, req, "/ClassServlet");
            return;
        }

        try {
            final Firestore db = FirebaseInitializer.getFirestore();
            final DocumentSnapshot classDoc = FirestoreUtils.getFirstOrNull(
                    db.collection(AppConstants.COLLECTION_CLASSES).whereEqualTo("courseClassId", courseClassId)
            );
            if (classDoc == null) {
                throw new IllegalArgumentException("Không tìm thấy lớp học phần: " + courseClassId);
            }

            final Set<String> uniqueInputIds = new HashSet<>();
            for (String studentId : rawIds.split("[,\\s\\n]+")) {
                String cleanId = TextUtils.trimToEmpty(studentId);
                if (!cleanId.isEmpty()) {
                    uniqueInputIds.add(cleanId);
                }
            }

            final Map<String, QueryDocumentSnapshot> validStudentMap = new HashMap<>();
            for (List<String> chunk : FirestoreUtils.chunkStrings(uniqueInputIds, AppConstants.FIRESTORE_WHERE_IN_LIMIT)) {
                for (QueryDocumentSnapshot document : FirestoreUtils.getDocuments(
                        db.collection(AppConstants.COLLECTION_USERS)
                                .whereIn("personid", chunk)
                                .whereEqualTo("role", AppConstants.ROLE_STUDENT))) {
                    validStudentMap.put(document.getString("personid"), document);
                }
            }

            final List<FirestoreUtils.BatchOperation> operations = new ArrayList<>();
            for (QueryDocumentSnapshot document : FirestoreUtils.getDocuments(
                    db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereEqualTo("courseClassId", courseClassId))) {
                String studentId = TextUtils.trimToEmpty(document.getString("studentId"));
                boolean willBeSetWithSameDocumentId = validStudentMap.containsKey(studentId)
                        && document.getId().equals(buildClassMemberDocumentId(courseClassId, studentId));
                if (!willBeSetWithSameDocumentId) {
                    operations.add(batch -> batch.delete(document.getReference()));
                }
            }

            final Timestamp now = Timestamp.now();
            for (Map.Entry<String, QueryDocumentSnapshot> entry : validStudentMap.entrySet()) {
                QueryDocumentSnapshot studentDoc = entry.getValue();
                DocumentReference memberRef = db.collection(AppConstants.COLLECTION_CLASS_MEMBERS)
                        .document(buildClassMemberDocumentId(courseClassId, entry.getKey()));

                Map<String, Object> data = new HashMap<>();
                data.put("courseClassId", courseClassId);
                data.put("studentId", entry.getKey());
                data.put("studentName", TextUtils.trimToEmpty(studentDoc.getString("fullname")));
                data.put("studentClass", TextUtils.trimToEmpty(studentDoc.getString("classid")));
                data.put("studentDocId", studentDoc.getId());
                data.put("enrolledAt", now);
                operations.add(batch -> batch.set(memberRef, data));
            }

            FirestoreUtils.commitInChunks(db, operations);
            ServletUtils.setSessionMessage(req, "Thành công: Đã lưu " + validStudentMap.size()
                    + " sinh viên vào lớp học " + courseClassId);
        } catch (Exception e) {
            e.printStackTrace();
            ServletUtils.setSessionMessage(req, "Loi luu Firebase: " + e.getMessage());
        }

        ServletUtils.redirect(resp, req, "/ClassServlet");
    }

    private String buildClassMemberDocumentId(final String courseClassId, final String studentId) {
        return (courseClassId + "_" + studentId).replace("/", "_");
    }
}
