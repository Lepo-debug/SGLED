package com.papi.modelo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

public class Registro {
    private String id;
    private String usuario;
    private String acao;
    private String material;
    private int quantidade;
    private String observacao;
    private long data; // timestamp em milissegundos

    private static final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public Registro() {
        // Firebase precisa do construtor vazio
    }

    public Registro(String usuario, String acao, String material, int quantidade) {
        this(usuario, acao, material, quantidade, "");
    }

    public Registro(String usuario, String acao, String material, int quantidade, String observacao) {
        this.id = UUID.randomUUID().toString();
        this.usuario = usuario;
        this.acao = acao;
        this.material = material;
        this.quantidade = quantidade;
        this.observacao = observacao;

        // salva timestamp corretamente
        this.data = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getAcao() { return acao; }
    public void setAcao(String acao) { this.acao = acao; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }


    // este método garante que a data sempre aparece formatada

    public String getDataFormatada() {
        return sdf.format(new Date(data));
    }

    public long getData() { return data; }
    public void setData(long data) { this.data = data; }

    //   toString formatado (usado em logs, debug, etc)

    @Override
    public String toString() {
        String infoMaterial = (material != null && !material.isEmpty()) ? " - Material: " + material : "";
        String infoQtd = quantidade > 0 ? " (Qtd: " + quantidade + ")" : "";
        String infoObs = (observacao != null && !observacao.isEmpty()) ? " - Obs: " + observacao : "";

        return "[" + getDataFormatada() + "] "
                + usuario + " - " + acao + infoMaterial + infoQtd + infoObs;
    }
}
