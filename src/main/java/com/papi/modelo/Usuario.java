package com.papi.modelo;

public class Usuario {
    private String username;
    private String nome;
    private String senha;
    private String tipo; // <- este nome deve ser igual ao campo no Firebase

    public Usuario() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    // Métodos auxiliares para controlo de permissões
    public boolean isAdmin() { return "admin".equalsIgnoreCase(tipo); }
    public boolean isProfessor() { return "professor".equalsIgnoreCase(tipo); }
    public boolean isFuncionario() { return "funcionario".equalsIgnoreCase(tipo); }

    public String getPapel() {
    return tipo;
}

}
