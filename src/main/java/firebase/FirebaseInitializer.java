package firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.google.cloud.firestore.Firestore;

import java.io.IOException;
import java.io.InputStream;

public class FirebaseInitializer {
    private static volatile Firestore db;

    private static final String SERVICE_ACCOUNT_KEY_FILE = "serviceAccountKey.json";
    private static final String SERVICE_ACCOUNT_ENV = "FIREBASE_SERVICE_ACCOUNT";

    public static Firestore getFirestore() throws IOException {
        if (db == null) {
            synchronized (FirebaseInitializer.class) {
                if (db == null) {
                    try {
                        initializeFirebase();
                        db = FirestoreClient.getFirestore();
                    } catch (IOException e) {
                        System.err.println(">>> LỖI KHỞI TẠO FIREBASE: " + e.getMessage());
                        throw e;
                    }
                }
            }
        }
        return db;
    }

    private static void initializeFirebase() throws IOException {
        boolean hasBeenInitialized = false;
        for (FirebaseApp app : FirebaseApp.getApps()) {
            if (app.getName().equals(FirebaseApp.DEFAULT_APP_NAME)) {
                hasBeenInitialized = true;
                break;
            }
        }

        if (hasBeenInitialized) {
            return;
        }

        InputStream serviceAccount = resolveServiceAccountStream();

        if (serviceAccount == null) {
            throw new IOException("Không tìm thấy Firebase service account từ env " + SERVICE_ACCOUNT_ENV
                    + " hoặc resource " + SERVICE_ACCOUNT_KEY_FILE + ".");
        }

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();

        FirebaseApp.initializeApp(options);
        System.out.println(">>> Firebase App đã được khởi tạo thành công.");
    }

    private static InputStream resolveServiceAccountStream() throws IOException {
        String serviceAccountJson = System.getenv(SERVICE_ACCOUNT_ENV);
        if (serviceAccountJson != null && !serviceAccountJson.isBlank()) {
            return new java.io.ByteArrayInputStream(serviceAccountJson.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        return FirebaseInitializer.class.getClassLoader().getResourceAsStream(SERVICE_ACCOUNT_KEY_FILE);
    }
}
