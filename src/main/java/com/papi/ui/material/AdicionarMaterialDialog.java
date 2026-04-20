package com.papi.ui.material;

import com.papi.modelo.Material;
import com.papi.modelo.SistemaEscola;
import com.papi.modelo.Usuario;
import com.papi.modelo.Categoria;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdicionarMaterialDialog extends JDialog {

    private final JTextField campoNome;
    private final JTextField campoDescricao;
    private final JComboBox<String> comboCategoria;
    private final JTextField campoQuantidade;
    private final JTextField campoLocalizacao;
    private final SistemaEscola sistema;
    private final Usuario usuario;

    public AdicionarMaterialDialog(Frame dono, SistemaEscola sistema, Usuario usuario) {
        super(dono, "Adicionar Material", true);
        this.sistema = sistema;
        this.usuario = usuario;

        // Layout
        setLayout(new GridLayout(6, 2, 8, 8));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        add(new JLabel("Nome:"));
        campoNome = new JTextField();
        add(campoNome);

        add(new JLabel("Descrição:"));
        campoDescricao = new JTextField();
        add(campoDescricao);

        add(new JLabel("Categoria:"));
        comboCategoria = new JComboBox<>();
        comboCategoria.setEditable(true);
        populaCategorias();
        add(comboCategoria);

        add(new JLabel("Quantidade:"));
        campoQuantidade = new JTextField();
        add(campoQuantidade);

        add(new JLabel("Localização:"));
        campoLocalizacao = new JTextField();
        add(campoLocalizacao);

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(e -> salvarMaterial());
        add(new JLabel());
        add(btnSalvar);

        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private void populaCategorias() {
        comboCategoria.removeAllItems();
        if (sistema != null) {
            List<Categoria> cats = sistema.getCategorias();
            if (cats != null) {
                for (Categoria c : cats) comboCategoria.addItem(c.getNome());
            }
        }
    }

private void salvarMaterial() {
    try {
        if (sistema == null) {
            JOptionPane.showMessageDialog(this, "Erro interno: sistema não inicializado.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (usuario == null) {
            JOptionPane.showMessageDialog(this, "Erro interno: utilizador não definido (login).", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String nome = campoNome.getText().trim();
        String descricao = campoDescricao.getText().trim();
        String categoria = (comboCategoria.getEditor() != null)
                ? comboCategoria.getEditor().getItem().toString().trim()
                : (comboCategoria.getSelectedItem() != null ? comboCategoria.getSelectedItem().toString().trim() : "");
        String qtdText = campoQuantidade.getText().trim();
        String localizacao = campoLocalizacao.getText().trim();

        if (nome.isEmpty() || categoria.isEmpty() || qtdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha os campos obrigatórios: Nome, Categoria e Quantidade.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantidade;
        try {
            quantidade = Integer.parseInt(qtdText);
            if (quantidade < 0) throw new NumberFormatException("Quantidade negativa");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida. Introduza um número inteiro positivo.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // converte a string para objeto Categoria
        Categoria catObj = sistema.getCategoriaByNome(categoria);
        if (catObj == null) {
            catObj = new Categoria(java.util.UUID.randomUUID().toString(), categoria, "");
        }

        // AGORA SIM — cria o material corretamente
        Material m = new Material(nome, descricao, catObj, quantidade, localizacao);

        // adiciona no sistema
        sistema.adicionarMaterial(m, usuario.getUsername());

        JOptionPane.showMessageDialog(this, "Material adicionado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    } catch (Exception ex) {
        ex.printStackTrace();
        String msg = "Erro ao adicionar material: " + ex.getClass().getSimpleName();
        if (ex.getMessage() != null) msg += " - " + ex.getMessage();
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}

}
