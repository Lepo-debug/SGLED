package com.papi.ui.material;

import com.papi.modelo.Material;
import com.papi.modelo.SistemaEscola;
import com.papi.modelo.Usuario;
import com.papi.modelo.Categoria;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class EditarMaterialDialog extends JDialog {

    private JTextField campoNome, campoDescricao, campoQuantidade, campoLocalizacao;
    private final JComboBox<String> comboCategoria;
    private final SistemaEscola sistema;
    private final Usuario usuario;
    private final Material material;

    public EditarMaterialDialog(Frame dono, SistemaEscola sistema, Usuario usuario, Material material) {
        super(dono, "Editar Material", true);
        this.sistema = sistema;
        this.usuario = usuario;
        this.material = material;

        setSize(420, 320);
        setLocationRelativeTo(dono);
        setLayout(new GridLayout(6, 2, 10, 10));

        add(new JLabel("Nome:"));
        campoNome = new JTextField(material.getNome());
        add(campoNome);

        add(new JLabel("Descrição:"));
        campoDescricao = new JTextField(material.getDescricao());
        add(campoDescricao);

        add(new JLabel("Categoria:"));
        comboCategoria = new JComboBox<>();
        comboCategoria.setEditable(true);
        populaCategorias();
        // selecionar a categoria atual (mostrar o nome)
        String nomeAtualCat = "";
        if (material.getCategoria() != null) {
            // material.getCategoria() pode ser Categoria ou String dependendo da sua modelagem;
            // aqui Material armazena Categoria, então pegamos o nome se houver.
            try {
                Categoria c = material.getCategoria();
                if (c != null) nomeAtualCat = c.getNome();
            } catch (ClassCastException ex) {
                // fallback: se por algum motivo for String
                Object val = material.getCategoria();
                if (val != null) nomeAtualCat = val.toString();
            }
        }
        if (!nomeAtualCat.isEmpty()) comboCategoria.setSelectedItem(nomeAtualCat);
        add(comboCategoria);

        add(new JLabel("Quantidade:"));
        campoQuantidade = new JTextField(String.valueOf(material.getQuantidade()));
        add(campoQuantidade);

        add(new JLabel("Localização:"));
        campoLocalizacao = new JTextField(material.getLocalizacao());
        add(campoLocalizacao);

        JButton btnSalvar = new JButton("Salvar Alterações");
        btnSalvar.addActionListener(e -> salvarAlteracoes());
        add(new JLabel());
        add(btnSalvar);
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

    private void salvarAlteracoes() {
        try {
            material.setNome(campoNome.getText().trim());
            material.setDescricao(campoDescricao.getText().trim());

            String categoriaNome = "";
            // obtém a string da combo (suporta edição)
            if (comboCategoria.getEditor() != null && comboCategoria.isEditable()) {
                Object item = comboCategoria.getEditor().getItem();
                categoriaNome = item != null ? item.toString().trim() : "";
            } else {
                Object sel = comboCategoria.getSelectedItem();
                categoriaNome = sel != null ? sel.toString().trim() : "";
            }

            // garante categoria no sistema (cria se necessário)
            if (categoriaNome != null && !categoriaNome.isEmpty()) {
                sistema.adicionarCategoriaSeNaoExistir(categoriaNome);
            }

            // converte/recupera objeto Categoria para armazenar no material
            Categoria catObj = null;
            if (categoriaNome != null && !categoriaNome.isEmpty()) {
                catObj = sistema.getCategoriaByNome(categoriaNome);
                if (catObj == null) {
                    // fallback: cria um objeto Categoria temporário (id será gerado quando salvar no Firebase)
                    catObj = new Categoria(java.util.UUID.randomUUID().toString(), categoriaNome, "");
                }
            }

            // material.setCategoria espera um Categoria — setamos o objeto
            material.setCategoria(catObj);

            material.setQuantidade(Integer.parseInt(campoQuantidade.getText().trim()));
            material.setLocalizacao(campoLocalizacao.getText().trim());

            // Atualiza no Firebase e na lista local via método público
            // Observação: atualizarMaterial requer o usuário que realizou a ação
            sistema.atualizarMaterial(material, usuario.getUsername());

            // Registra ação
            sistema.registrarAcao(usuario.getUsername(),
                    "Editou material: " + material.getNome(),
                    material,
                    0);

            JOptionPane.showMessageDialog(this, "Material atualizado com sucesso!");
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida!");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erro ao atualizar material: " + ex.getMessage());
        }
    }
}
