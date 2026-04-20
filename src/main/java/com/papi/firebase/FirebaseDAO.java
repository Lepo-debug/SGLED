package com.papi.firebase;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import java.util.*;
import java.util.concurrent.ExecutionException;

public class FirebaseDAO {

    public static Firestore getDB() {
        return FirestoreClient.getFirestore();
    }

    public static void salvar(String colecao, String id, Map<String, Object> dados) {
        try {
            Firestore db = getDB();
            db.collection(colecao).document(id).set(dados);
            System.out.println("Documento salvo: " + colecao + "/" + id);
        } catch (Exception e) {
            System.err.println("Erro ao salvar no Firebase: " + e.getMessage());
        }
    }

    public static List<Map<String, Object>> listar(String colecao) {
        List<Map<String, Object>> lista = new ArrayList<>();
        try {
            Firestore db = getDB();
            ApiFuture<QuerySnapshot> future = db.collection(colecao).get();
            List<QueryDocumentSnapshot> docs = future.get().getDocuments();
            for (QueryDocumentSnapshot d : docs) {
                lista.add(d.getData());
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
