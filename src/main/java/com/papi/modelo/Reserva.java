package com.papi.modelo;

import java.util.Date;

public class Reserva {
    private String id;
    private Usuario professor;
    private Material material;
    private int quantidade;
    private Date dataUso;
    private Date dataDevolucao;
    private String status;
    private String observacao; // Novo campo para o motivo do cancelamento

    public Reserva() {}

    // --- Getters e Setters Existentes ---

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Usuario getProfessor() { return professor; }
    public void setProfessor(Usuario professor) { this.professor = professor; }

    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public Date getDataUso() { return dataUso; }
    public void setDataUso(Date dataUso) { this.dataUso = dataUso; }

    public Date getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(Date dataDevolucao) { this.dataDevolucao = dataDevolucao; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getObservacao() { return observacao; }
     public void setObservacao(String observacao) { this.observacao = observacao; }
}