package com.papi.ui.dialogs;

import com.papi.modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Janela de gestão de usuários (somente o ADMIN pode abrir).
 * Permite adicionar e remover professores e funcionários.
 */
public class GerirUsuariosDialog extends JDialog {

    private final SistemaEscola sistema;
    private final Usuario admin;
    private final DefaultTableModel modelo;
    private final JTable tabela;

    public GerirUsuariosDialog(JFrame parent, SistemaEscola sistema, Usuario admin) {
        super(parent, "Gerir Utilizadores", true);
        this.sistema = sistema;
        this.admin = admin;

        setSize(600, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        modelo = new DefaultTableModel(new Object[]{"Nome", "Utilizador", "Cargo"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabela = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabela);

        JButton btnAdicionar = new JButton("Adicionar  Utilizador");
        JButton btnRemover = new JButton("Remover  Utilizador");

        btnAdicionar.addActionListener(e -> adicionarUsuario());
        btnRemover.addActionListener(e -> removerUsuarioSelecionado());

        JPanel botoes = new JPanel();
        botoes.add(btnAdicionar);
        botoes.add(btnRemover);

        add(scroll, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        // Preenche inicialmente
        atualizarTabela();

        // Se sistema fornecer callback em tempo real, poderíamos registrar aqui.
    }

    
    // Remover usuário selecionado
    private void removerUsuarioSelecionado() {
        int row = tabela.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um Utilizador para remover.");
            return;
        }

        Object usernameObj = modelo.getValueAt(row, 1);
        String username = usernameObj == null ? "" : usernameObj.toString();

        if (username.isBlank()) {
            JOptionPane.showMessageDialog(this, "Utilizador inválido selecionado.");
            return;
        }

        if (admin != null && username.equals(admin.getUsername())) {
            JOptionPane.showMessageDialog(this, "Você não pode remover a si mesmo!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja remover o Utilizador " + username + "?",
                "Confirmação", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            // Chama método do sistema — espera-se que exista: removerUsuario(String)
            sistema.removerUsuario(username);

            // Atualiza UI na EDT
            SwingUtilities.invokeLater(this::atualizarTabela);
        } catch (NoSuchMethodError nsme) {
            nsme.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "O método removerUsuario não existe em SistemaEscola.\nVerifique a classe SistemaEscola.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erro ao remover Utilizador: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

   
    // Adicionar usuário

    private void adicionarUsuario() {
        JTextField nomeField = new JTextField();
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        String[] papeis = {"PROFESSOR", "FUNCIONARIO", "ADMIN"};
        JComboBox<String> papelBox = new JComboBox<>(papeis);

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Nome:"));
        panel.add(nomeField);
        panel.add(new JLabel("Utilizador:"));
        panel.add(userField);
        panel.add(new JLabel("Senha:"));
        panel.add(passField);
        panel.add(new JLabel("Papel:"));
        panel.add(papelBox);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Adicionar Novo Utilizador", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String nome = nomeField.getText().trim();
        String user = userField.getText().trim();
        String senha = new String(passField.getPassword());
        String papel = (String) papelBox.getSelectedItem();

        if (nome.isEmpty() || user.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        try {
            // Verifica se já existe usuário com esse username.
            Usuario existente = null;
            try {
                existente = sistema.getUsuarioByUsername(user);
            } catch (NoSuchMethodError nsme) {
                // Se método não existir, vamos tentar procurar na lista manualmente (fallback)
                nsme.printStackTrace();
            }

            if (existente == null) {
                // fallback: percorre lista retornada por sistema.getUsuarios() se disponível
                try {
                    java.util.List<Usuario> lista = sistema.getUsuarios();
                    if (lista != null) {
                        for (Usuario u : lista) {
                            if (u != null && u.getUsername() != null && u.getUsername().equalsIgnoreCase(user)) {
                                existente = u;
                                break;
                            }
                        }
                    }
                } catch (NoSuchMethodError nsme) {
                    nsme.printStackTrace();
                }
            }

            if (existente != null) {
                JOptionPane.showMessageDialog(this, "Utilizador já existe!");
                return;
            }

            Usuario novo = new Usuario();
            novo.setNome(nome);
            novo.setUsername(user);
            novo.setSenha(senha);
            novo.setTipo(papel == null ? "PROFESSOR" : papel);

            // Chama método do sistema — espera-se que exista: adicionarUsuario(Usuario)
            sistema.adicionarUsuario(novo);

            JOptionPane.showMessageDialog(this, "Utilizador adicionado com sucesso!");
            SwingUtilities.invokeLater(this::atualizarTabela);

        } catch (NoSuchMethodError nsme) {
            nsme.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "O método adicionarUsuario/getUsuarioByUsername/getUsuarios não foi encontrado em SistemaEscola.\n" +
                            "Verifique a classe SistemaEscola e me envie se precisar de eu adaptar o diálogo.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erro ao adicionar utilizador: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Atualizar tabela
    private void atualizarTabela() {
        // executa na EDT
        SwingUtilities.invokeLater(() -> {
            modelo.setRowCount(0);
            try {
                java.util.List<Usuario> lista = sistema.getUsuarios();
                if (lista == null) return;
                for (Usuario u : lista) {
                    String nome = u.getNome() == null ? "" : u.getNome();
                    String username = u.getUsername() == null ? "" : u.getUsername();
                    String tipo = u.getTipo() == null ? "" : u.getTipo();
                    modelo.addRow(new Object[]{nome, username, tipo});
                }
            } catch (NoSuchMethodError nsme) {
                nsme.printStackTrace();
                // fallback: nada a fazer, apenas evita crash
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}
