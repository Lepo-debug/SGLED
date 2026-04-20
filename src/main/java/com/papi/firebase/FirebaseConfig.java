package com.papi.firebase;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.*;
import com.google.auth.oauth2.GoogleCredentials;
import com.papi.modelo.Usuario;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class FirebaseConfig {

    private static DatabaseReference database;
    private static Runnable onDadosAtualizados; //Callback de atualização global


    //Inicializa o Firebase
 
   public static void inicializarFirebase() throws IOException {
    if (FirebaseApp.getApps().isEmpty()) {
        
        // Tenta pegar do Sistema primeiro, se não existir, usa o nome padrão
String caminhoJson = System.getenv("FIREBASE_PATH");

if (caminhoJson == null) {
    // Se não houver variável no sistema, usamos o nome do arquivo direto
    // Garanta que o arquivo JSON esteja na mesma pasta do pom.xml
    caminhoJson = "papi-d4794-firebase-adminsdk-fbsvc-f95d3a9499.json";
}

FileInputStream serviceAccount = new FileInputStream(caminhoJson);
        
        if (caminhoJson == null || caminhoJson.isEmpty()) {
            throw new IOException("Erro: A variável FIREBASE_CONFIG_PATH não foi encontrada no arquivo .env");
        }

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setDatabaseUrl("https://papi-d4794-default-rtdb.europe-west1.firebasedatabase.app/")
                .build();

        FirebaseApp.initializeApp(options);
        database = FirebaseDatabase.getInstance().getReference();

        configurarListenerGlobal();
        System.out.println("🔥 Firebase inicializado com sucesso usando .env!");
    }
}

    public static DatabaseReference getDatabase() {
        return database;
    }

    // ===========================================================
    // ✅ Autenticação de Usuário
    // ===========================================================
    public static Usuario autenticarUsuario(String username, String senha)
            throws InterruptedException, ExecutionException {

        CompletableFuture<Usuario> future = new CompletableFuture<>();

        DatabaseReference ref = database.child("usuarios").child(username);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if (!snapshot.exists()) {
                    future.complete(null);
                    return;
                }

                Map<String, Object> dados = (Map<String, Object>) snapshot.getValue();
                if (dados == null) {
                    future.complete(null);
                    return;
                }

                String senhaBanco = (String) dados.get("senha");

                if (senhaBanco != null && senhaBanco.equals(senha)) {
                    Usuario u = new Usuario();
                    u.setUsername(username);
                    u.setNome((String) dados.get("nome"));
                    u.setTipo((String) dados.get("tipo"));
                    future.complete(u);
                } else {
                    future.complete(null);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.err.println("Erro ao autenticar: " + error.getMessage());
                future.complete(null);
            }
        });

        return future.get();
    }

    // ===========================================================
    // ✅ Salvar novo usuário
    // ===========================================================
    public static void salvarUsuario(Usuario usuario) {
        if (database == null) return;
        database.child("usuarios").child(usuario.getUsername()).setValueAsync(usuario);
    }

    // ===========================================================
    // ✅ Teste de conexão
    // ===========================================================
    public static void testarConexao() {
        if (database != null) {
            database.child("teste").setValueAsync("Conexão bem-sucedida!");
            System.out.println("⚡ Teste enviado ao Firebase!");
        }
    }

    // ===========================================================
    // 🔥 LISTENER GLOBAL DE ATUALIZAÇÃO EM TEMPO REAL
    // ===========================================================
    private static void configurarListenerGlobal() {
        if (database == null) return;

        adicionarListener("materiais");
        adicionarListener("reservas");
        adicionarListener("registros");
        adicionarListener("usuarios");

        System.out.println("🔄 Listeners em tempo real ativados!");
    }

    private static void adicionarListener(String node) {
        database.child(node).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if (onDadosAtualizados != null) {
                    onDadosAtualizados.run(); // 🔔 Notifica a aplicação
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.err.println("Erro ao ouvir alterações em '" + node + "': " + error.getMessage());
            }
        });
    }

    // ===========================================================
    // 🔔 Callback externo (ex: SistemaEscola → TelaPrincipal)
    // ===========================================================
    public static void setOnDadosAtualizados(Runnable callback) {
        onDadosAtualizados = callback;
    }
}
