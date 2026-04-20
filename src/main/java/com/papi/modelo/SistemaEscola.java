package com.papi.modelo;

import com.google.firebase.database.*;
import java.util.*;

public class SistemaEscola {

    private final DatabaseReference db;

    private final List<Material> materiais = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Reserva> reservas = new ArrayList<>();
    private final List<Registro> registros = new ArrayList<>();
    private final List<Categoria> categorias = new ArrayList<>();

    private Runnable onDadosAtualizados;

    public SistemaEscola(DatabaseReference db) {
        this.db = db;
        iniciarListenersTempoReal();
    }

    
    // GET DB (USADO NA TELA PRINCIPAL)
    
    public DatabaseReference getDb() {
        return db;
    }

    
    // LISTENERS EM TEMPO REAL
    
    private void iniciarListenersTempoReal() {
        if (db == null) return;

        db.child("materiais").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(DataSnapshot snapshot) {
                carregarMateriais(snapshot);
                dispararAtualizacao();
            }
            @Override public void onCancelled(DatabaseError error) {}
        });

        db.child("usuarios").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(DataSnapshot snapshot) {
                carregarUsuarios(snapshot);
                dispararAtualizacao();
            }
            @Override public void onCancelled(DatabaseError error) {}
        });

        db.child("reservas").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(DataSnapshot snapshot) {
                carregarReservas(snapshot);
                dispararAtualizacao();
            }
            @Override public void onCancelled(DatabaseError error) {}
        });

        db.child("registros").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(DataSnapshot snapshot) {
                carregarRegistros(snapshot);
                dispararAtualizacao();
            }
            @Override public void onCancelled(DatabaseError error) {}
        });

        db.child("categorias").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(DataSnapshot snapshot) {
                carregarCategorias(snapshot);
                dispararAtualizacao();
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    private void dispararAtualizacao() {
        if (onDadosAtualizados != null) onDadosAtualizados.run();
    }

    public void setOnDadosAtualizados(Runnable callback) {
        this.onDadosAtualizados = callback;
    }

    
    // CARREGAMENTO
    
    private void carregarMateriais(DataSnapshot snapshot) {
    materiais.clear();

    if (!snapshot.exists()) return;

    for (DataSnapshot s : snapshot.getChildren()) {
        try {
            String id = s.child("id").getValue(String.class);
            String nome = s.child("nome").getValue(String.class);
            String descricao = s.child("descricao").getValue(String.class);
            String categoriaNome = s.child("categoria").getValue(String.class);
            Integer quantidade = s.child("quantidade").getValue(Integer.class);
            String localizacao = s.child("localizacao").getValue(String.class);

            if (id == null || nome == null) continue;

            Categoria categoria = null;
            if (categoriaNome != null) {
                categoria = getCategoriaByNome(categoriaNome);
                if (categoria == null) {
                    categoria = new Categoria(
                            UUID.randomUUID().toString(),
                            categoriaNome,
                            ""
                    );
                    categorias.add(categoria);
                }
            }

            Material m = new Material(
                    id,
                    nome,
                    descricao,
                    categoria,
                    quantidade != null ? quantidade : 0,
                    localizacao
            );

            materiais.add(m);

        } catch (Exception ex) {
            System.err.println("Erro ao carregar material: " + ex.getMessage());
        }
    }

    System.out.println("Materiais carregados: " + materiais.size());
}


    private void carregarUsuarios(DataSnapshot snapshot) {
        usuarios.clear();
        for (DataSnapshot s : snapshot.getChildren()) {
            Usuario u = s.getValue(Usuario.class);
            if (u != null) usuarios.add(u);
        }
    }

    private void carregarReservas(DataSnapshot snapshot) {
        reservas.clear();
        for (DataSnapshot s : snapshot.getChildren()) {
            Reserva r = s.getValue(Reserva.class);
            if (r != null) reservas.add(r);
        }
    }

    private void carregarRegistros(DataSnapshot snapshot) {
        registros.clear();
        for (DataSnapshot s : snapshot.getChildren()) {
            Registro r = s.getValue(Registro.class);
            if (r != null) registros.add(r);
        }
    }

    private void carregarCategorias(DataSnapshot snapshot) {
        categorias.clear();
        for (DataSnapshot s : snapshot.getChildren()) {
            Categoria c = s.getValue(Categoria.class);
            if (c != null) categorias.add(c);
        }
    }

    public void removerMaterial(String id) {
    // Remove da lista de materiais
    Material m = getMaterialById(id);
    if (m != null) {
        getMateriais().remove(m);
        
        // Registra a ação no sistema
        registrarAcao(
            "Eliminar Material",
            "Material eliminado do sistema",
            m,
            0
        );
        
        // Se estiver integrado com Firebase, sincroniza
        if (getDb() != null) {
            getDb().child("materiais").child(id).removeValueAsync();
        }
        
        // Notifica observers
        dispararAtualizacao();
    }
}

    
    // CATEGORIAS
    
    public List<Categoria> getCategorias() {
        return categorias;
    }

    public Categoria getCategoriaByNome(String nome) {
        if (nome == null) return null;
        for (Categoria c : categorias) {
            if (nome.equalsIgnoreCase(c.getNome())) return c;
        }
        return null;
    }

    public void adicionarCategoriaSeNaoExistir(String nome) {
        if (nome == null || getCategoriaByNome(nome) != null) return;

        String id = db.child("categorias").push().getKey();
        if (id == null) id = UUID.randomUUID().toString();

        Categoria c = new Categoria(id, nome, "");
        categorias.add(c);
        db.child("categorias").child(id).setValueAsync(c);
    }

    
    // MATERIAIS
    
    public List<Material> getMateriais() {
        return materiais;
    }

    public Material getMaterialById(String id) {
        for (Material m : materiais)
            if (m.getId().equals(id)) return m;
        return null;
    }

    public void adicionarMaterial(Material m, String usuario) {
    adicionarCategoriaSeNaoExistir(m.getCategoria().getNome());

    String id = db.child("materiais").push().getKey();
    if (id == null) id = UUID.randomUUID().toString();
    m.setId(id);

    salvarMaterialFirebase(m);
    // REMOVA: materiais.add(m); 
    registrarAcao(usuario, "Adicionou material", m, m.getQuantidade());
}

    public void atualizarMaterial(Material m, String usuario) {
        salvarMaterialFirebase(m);
        registrarAcao(usuario, "Atualizou material", m, 0);
    }

    private void salvarMaterialFirebase(Material m) {
        Map<String, Object> dados = new HashMap<>();
        dados.put("id", m.getId());
        dados.put("nome", m.getNome());
        dados.put("descricao", m.getDescricao());
        dados.put("categoria", m.getCategoria().getNome());
        dados.put("quantidade", m.getQuantidade());
        dados.put("localizacao", m.getLocalizacao());

        db.child("materiais").child(m.getId()).setValueAsync(dados);
    }

    
    // ENTRADA / SAÍDA (USADO NA TELA PRINCIPAL)
    
    // --- ENTRADA (CORRIGIDO) ---
public void registrarEntrada(Material m, int qtd, String usuario, String obs) {
    // Calculamos o novo valor final
    int novoValorTotal = m.getQuantidade() + qtd;
    
    // Enviamos PARA O CLOUD (o listener vai atualizar a lista local sozinho)
    db.child("materiais").child(m.getId()).child("quantidade").setValueAsync(novoValorTotal);
    
    registrarAcao(usuario, "Entrada (" + obs + ")", m, qtd);
}

// --- SAÍDA (CORRIGIDO) ---
public boolean registrarSaida(Material m, int qtd, String usuario, String obs) {
    if (m.getQuantidade() < qtd) return false;

    // Calculamos o novo valor final
    int novoValorTotal = m.getQuantidade() - qtd;
    
    // Enviamos PARA O CLOUD
    db.child("materiais").child(m.getId()).child("quantidade").setValueAsync(novoValorTotal);
    
    registrarAcao(usuario, "Saída (" + obs + ")", m, qtd);
    return true;
}

    
    // STOCK
    
    public Map<String, Integer> getStockPorCategoria() {
        Map<String, Integer> mapa = new HashMap<>();
        for (Material m : materiais) {
            String nome = m.getCategoria() != null ? m.getCategoria().getNome() : "Sem Categoria";
            mapa.put(nome, mapa.getOrDefault(nome, 0) + m.getQuantidade());
        }
        return mapa;
    }

    public List<Material> getMateriaisPorCategoria(Categoria c) {
    List<Material> lista = new ArrayList<>();
    for (Material m : materiais) {
        if (m.getCategoria() != null &&
            m.getCategoria().getNome().equalsIgnoreCase(c.getNome())) {
            lista.add(m);
        }
    }
    return lista;
}


    
    // RESERVAS
    
    public List<Reserva> getReservas() {
        return reservas;
    }

   public void concluirReserva(String id, String usuarioLogado) {

    Reserva r = getReservaById(id);
    if (r == null || !"Em uso".equalsIgnoreCase(r.getStatus())) return;

    // BUSCAR MATERIAL ATUAL
    Material materialAtual = getMaterialById(r.getMaterial().getId());
    if (materialAtual == null) return;

    int novaQtd = materialAtual.getQuantidade() + r.getQuantidade();

    db.child("materiais")
      .child(materialAtual.getId())
      .child("quantidade")
      .setValueAsync(novaQtd);

    db.child("reservas")
      .child(id)
      .child("status")
      .setValueAsync("Concluída");

    registrarAcao(
        usuarioLogado,
        "Devolução: " + materialAtual.getNome(),
        materialAtual,
        r.getQuantidade()
    );
}



    public boolean iniciarReserva(String id, String usuario) {
    Reserva r = getReservaById(id);
    if (r == null || !"Pendente".equalsIgnoreCase(r.getStatus())) return false;

    // BUSCA O MATERIAL ATUALIZADO (Evita usar o 'm' antigo que veio com a reserva)
    Material matOriginal = getMaterialById(r.getMaterial().getId());
    if (matOriginal == null || matOriginal.getQuantidade() < r.getQuantidade()) return false;

    int novaQtd = matOriginal.getQuantidade() - r.getQuantidade();

    // Sincroniza com o Firebase
    db.child("materiais").child(matOriginal.getId()).child("quantidade").setValueAsync(novaQtd);
    db.child("reservas").child(id).child("status").setValueAsync("Em uso");

    registrarAcao(usuario, "Iniciou reserva", matOriginal, r.getQuantidade());
    return true;
}


    public void cancelarReserva(String id, String usuario) {
        db.child("reservas").child(id).child("status").setValueAsync("Cancelada");
        registrarAcao(usuario, "Cancelou reserva", null, 0);
    }

    public boolean cancelarReservaComMotivo(String id, String usuario, String motivo) {

    if (motivo == null || motivo.trim().isEmpty()) return false;

    Reserva r = getReservaById(id);
    if (r == null) return false;

    // Só PENDENTE pode ser cancelada
    if (!"Pendente".equalsIgnoreCase(r.getStatus())) {
        return false;
    }

    r.setStatus("Cancelada");
    db.child("reservas").child(id).child("status").setValueAsync("Cancelada");

    registrarAcao(
            usuario,
            "Cancelou reserva (" + motivo + ")",
            r.getMaterial(),
            r.getQuantidade()
    );

    return true;
}



    public void criarReserva(Material m, Usuario professor, int qtd, Date dataUso, Date dataDev) {
    if (m == null || professor == null) return;

    String key = db.child("reservas").push().getKey();
    if (key == null) key = UUID.randomUUID().toString();

    Reserva r = new Reserva();
    r.setId(key);
    r.setProfessor(professor);
    r.setMaterial(m);
    r.setQuantidade(qtd);
    r.setDataUso(dataUso);
    r.setDataDevolucao(dataDev);
    r.setStatus("Pendente");

    // APENAS salva no Firebase. 
    // O carregarReservas() vai cuidar de colocar na lista sozinho.
    db.child("reservas").child(key).setValueAsync(r);

    registrarAcao(professor.getUsername(), "Criou reserva", m, qtd);
}

   public boolean horarioDisponivel(Material m, Date inicio, Date fim) {
    for (Reserva r : reservas) {
        // Se a reserva for de outro material, ignora
        if (!r.getMaterial().getId().equals(m.getId())) continue;

        // SE a reserva estiver Cancelada ou Concluída, ela NÃO ocupa horário.
        // Usamos trim() e ignoreCase para evitar erros de digitação no Firebase
        String status = r.getStatus() != null ? r.getStatus().trim() : "";
        if (status.equalsIgnoreCase("Cancelada") || status.equalsIgnoreCase("Concluída")) {
            continue; 
        }

        Date rInicio = r.getDataUso();
        Date rFim = r.getDataDevolucao();

        // Lógica de sobreposição
        if (inicio.before(rFim) && fim.after(rInicio)) {
            return false; // Existe conflito
        }
    }
    return true;
}
    public Reserva getReservaById(String id) {
    for (Reserva r : reservas) {
        if (r.getId().equals(id)) {
            return r;
        }
    }
    return null;
}



    
    // REGISTROS
    
    public List<Registro> getRegistros() {
        return registros;
    }

    public void registrarAcao(String usuario, String acao, Material material, int qtd) {
        String key = db.child("registros").push().getKey();
        if (key == null) key = UUID.randomUUID().toString();

        Registro r = new Registro(usuario, acao,
                material != null ? material.getNome() : "", qtd);

        registros.add(r);
        db.child("registros").child(key).setValueAsync(r);
    }

    
    // USUÁRIOS
    
    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public Usuario getUsuarioByUsername(String username) {
        for (Usuario u : usuarios)
            if (u.getUsername().equals(username)) return u;
        return null;
    }

    public void adicionarUsuario(Usuario u) {
        usuarios.add(u);
        db.child("usuarios").child(u.getUsername()).setValueAsync(u);
    }

    public void removerUsuario(String username) {
        usuarios.removeIf(u -> u.getUsername().equals(username));
        db.child("usuarios").child(username).removeValueAsync();
    }

}
