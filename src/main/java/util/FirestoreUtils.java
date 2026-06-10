package util;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class FirestoreUtils {
    private FirestoreUtils() {
    }

    @FunctionalInterface
    public interface BatchOperation {
        void apply(WriteBatch batch);
    }

    public static List<QueryDocumentSnapshot> getDocuments(Query query) throws Exception {
        return query.get().get().getDocuments();
    }

    public static DocumentSnapshot getFirstOrNull(Query query) throws Exception {
        List<QueryDocumentSnapshot> documents = getDocuments(query.limit(1));
        return documents.isEmpty() ? null : documents.get(0);
    }

    public static void commitInChunks(Firestore db, List<BatchOperation> operations) throws Exception {
        if (operations.isEmpty()) {
            return;
        }
        WriteBatch batch = db.batch();
        int pending = 0;
        List<ApiFuture<List<com.google.cloud.firestore.WriteResult>>> futures = new ArrayList<>();
        for (BatchOperation operation : operations) {
            operation.apply(batch);
            pending++;
            if (pending >= AppConstants.FIRESTORE_BATCH_LIMIT) {
                futures.add(batch.commit());
                batch = db.batch();
                pending = 0;
            }
        }
        if (pending > 0) {
            futures.add(batch.commit());
        }
        for (ApiFuture<List<com.google.cloud.firestore.WriteResult>> future : futures) {
            future.get();
        }
    }

    public static List<List<String>> chunkStrings(Collection<String> values, int chunkSize) {
        List<String> items = new ArrayList<>(values);
        List<List<String>> chunks = new ArrayList<>();
        for (int index = 0; index < items.size(); index += chunkSize) {
            chunks.add(items.subList(index, Math.min(items.size(), index + chunkSize)));
        }
        return chunks;
    }

    public static DocumentReference newDocument(CollectionReference collection) {
        return collection.document();
    }
}
