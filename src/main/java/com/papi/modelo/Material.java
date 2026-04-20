package com.papi.modelo;

public class Material {
    private String id;
    private String nome;
    private String descricao;
    private Categoria categoria; // antes era String
    private int quantidade;
    private String localizacao;

    // Construtor vazio (Firebase exige)
    public Material() {}

    // Construtor completo
    public Material(String id, String nome, String descricao, Categoria categoria, int quantidade, String localizacao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.quantidade = quantidade;
        this.localizacao = localizacao;
    }

    // Construtor sem id (quando o id é gerado automaticamente)
    public Material(String nome, String descricao, Categoria categoria, int quantidade, String localizacao) {
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.quantidade = quantidade;
        this.localizacao = localizacao;
    }

    // Getters / Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }

    @Override
    public String toString() {
        String cat = (categoria != null ? categoria.getNome() : "Sem categoria");
        return nome + " (" + cat + ") - " + quantidade;
    }
}
