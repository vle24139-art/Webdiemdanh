package util;

public final class AppConstants {
    private AppConstants() {
    }

    public static final String COLLECTION_USERS = "Users";
    public static final String COLLECTION_TEACHERS = "Teachers";
    public static final String COLLECTION_CLASSES = "Classes";
    public static final String COLLECTION_SESSIONS = "Sessions";
    public static final String COLLECTION_ATTENDANCES = "Attendances";
    public static final String COLLECTION_CLASS_MEMBERS = "ClassMembers";

    public static final String SESSION_CURRENT_USER = "currentUser";
    public static final String SESSION_MESSAGE = "message";
    public static final String SESSION_ERROR_MESSAGE = "errorMessage";
    public static final String SESSION_REDIRECT_URL = "redirectUrl";
    public static final String SESSION_FORCE_PASSWORD_CHANGE = "forcePasswordChange";

    public static final String ROLE_ADMIN = "Admin";
    public static final String ROLE_STUDENT = "Sinh Viên";
    public static final String ROLE_TEACHER = "Giảng Viên";

    public static final String STATUS_PRESENT = "PRESENT";
    public static final String STATUS_ABSENT = "ABSENT";
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_EXPIRED = "EXPIRED";
    public static final String STATUS_CLASS_ACTIVE = "Hoạt động";
    public static final String STATUS_CLASS_LOCKED = "Đã đóng";

    public static final String DEFAULT_PASSWORD = "123456";
    public static final String FIELD_MUST_CHANGE_PASSWORD = "mustChangePassword";

    public static final int DEFAULT_TOTAL_SESSIONS = 15;
    public static final int DEFAULT_PAGE_SIZE = 6;
    public static final int DEFAULT_LOG_PAGE_SIZE = 5;
    public static final int FIRESTORE_BATCH_LIMIT = 450;
    public static final int FIRESTORE_WHERE_IN_LIMIT = 10;
}
