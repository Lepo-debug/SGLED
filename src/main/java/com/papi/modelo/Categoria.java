package com.papi.modelo;

public class Categoria {

    private String id;
    private String nome;
    private String descricao;

    // Construtor vazio (necessário para Firebase)
    public Categoria() {
    }

    // Construtor usado ao criar novas categorias
    public Categoria(String id, String nome, String descricao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
    }

    // ---------- GETTERS e SETTERS ----------
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    // ---------- MÉTODOS ÚTEIS ----------
    @Override
    public String toString() {
        return nome; // Para exibir em JComboBox, tabelas etc.
    }
}
