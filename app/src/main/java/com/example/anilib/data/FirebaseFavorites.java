package com.example.anilib.data;

import androidx.annotation.NonNull;
import com.example.anilib.data.model.AnimeFull;
import com.example.anilib.data.model.AnimeShort;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseFavorites {
    public interface BoolCallback { void onResult(boolean value); }
    public interface ListCallback { void onResult(List<AnimeShort> list); }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private DocumentReference ref(String uid, int animeId) {
        return db.collection("users").document(uid)
                .collection("favorites").document(String.valueOf(animeId));
    }

    public void observeFavorite(String uid, int animeId, @NonNull BoolCallback cb) {
        ref(uid, animeId).addSnapshotListener((snap, e) -> cb.onResult(snap != null && snap.exists()));
    }

    public void add(String uid, @NonNull AnimeFull a) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("id", a.id);
        doc.put("titleRu", a.russian!=null ? a.russian : a.name);
        doc.put("name", a.name);
        doc.put("russian", a.russian);
        doc.put("kind", a.kind);
        doc.put("episodes", a.episodes);
        doc.put("score", a.score);
        doc.put("imagePreview", a.image!=null?a.image.preview:null);
        doc.put("url", a.url);
        ref(uid, a.id).set(doc);
    }

    public void remove(String uid, int animeId) { ref(uid, animeId).delete(); }

    public void listenAll(String uid, @NonNull ListCallback cb) {
        db.collection("users").document(uid)
                .collection("favorites")
                .addSnapshotListener((snap, e) -> {
                    List<AnimeShort> out = new ArrayList<>();
                    if (snap != null) {
                        for (QueryDocumentSnapshot d : snap) {
                            AnimeShort a = new AnimeShort();
                            a.id = d.getLong("id").intValue();
                            a.name = d.getString("name");
                            a.russian = d.getString("russian");
                            a.kind = d.getString("kind");
                            a.episodes = d.getLong("episodes") != null ? d.getLong("episodes").intValue() : null;
                            a.score = d.getString("score");
                            AnimeShort.Image img = new AnimeShort.Image();
                            img.preview = d.getString("imagePreview");
                            a.image = img;
                            out.add(a);
                        }
                    }
                    cb.onResult(out);
                });
    }
}
