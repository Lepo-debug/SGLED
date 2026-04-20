package com.papi.ui;

import com.papi.modelo.*;
import com.papi.firebase.FirebaseConfig;
import com.google.firebase.database.*;

import javax.print.DocFlavor.URL;
import javax.swing.*;
import java.awt.*;

public class TelaLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private JCheckBox chkMostrarSenha;
    private JProgressBar loading;

    private final SistemaEscola sistema;

    // CORES
    private static final Color AZUL = new Color(0, 70, 140);
    private static final Color CINZA = new Color(245, 245, 245);

    public TelaLogin(SistemaEscola sistema) {
        this.sistema = sistema;
        inicializarComponentes();
    }

    private void inicializarComponentes() {

        setTitle("Sistema Escolar - Login");
        setSize(420, 560);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CINZA);

        JPanel painel = new JPanel();
        painel.setBackground(CINZA);
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // LOGO
        try {
    Image icon = Toolkit.getDefaultToolkit()
            .getImage(getClass().getResource("/led.png"));
    setIconImage(icon);
} catch (Exception e) {
    System.out.println("Ícone não encontrado!");
}

        JLabel lblLogo = new JLabel();
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            java.net.URL url = getClass().getResource("/led.png");

if (url != null) {
    lblLogo.setIcon(new ImageIcon(url));
} else {
    System.out.println("Logo não encontrada!");
}
        } catch (Exception ignored) {}

        painel.add(lblLogo);
        painel.add(Box.createVerticalStrut(15));

        // TÍTULO
        JLabel lblTitulo = new JLabel("Sistema de Gestão Escolar");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        painel.add(lblTitulo);

        JLabel lblSub = new JLabel("Autenticação");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(Color.DARK_GRAY);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        painel.add(lblSub);

        painel.add(Box.createVerticalStrut(30));

        // USUÁRIO
        txtUsuario = new JTextField();
        estilizarCampo(txtUsuario, "Utilizador");
        painel.add(txtUsuario);
        painel.add(Box.createVerticalStrut(15));

        // SENHA
        txtSenha = new JPasswordField();
        estilizarCampo(txtSenha, "Senha");
        painel.add(txtSenha);

        // MOSTRAR SENHA
        chkMostrarSenha = new JCheckBox("Mostrar senha");
        chkMostrarSenha.setBackground(CINZA);
        chkMostrarSenha.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkMostrarSenha.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkMostrarSenha.addActionListener(e ->
                txtSenha.setEchoChar(chkMostrarSenha.isSelected() ? (char) 0 : '•')
        );

        painel.add(chkMostrarSenha);
        painel.add(Box.createVerticalStrut(20));

        // BOTÃO ENTRAR
        btnEntrar = new JButton("Entrar");
        btnEntrar.setBackground(AZUL);
        btnEntrar.setForeground(Color.BLACK);
        btnEntrar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnEntrar.setFocusPainted(false);
        btnEntrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEntrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnEntrar.setMaximumSize(new Dimension(280, 45));
        btnEntrar.addActionListener(e -> autenticar());

        painel.add(btnEntrar);
        painel.add(Box.createVerticalStrut(15));

        // LOADING
        loading = new JProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);
        loading.setMaximumSize(new Dimension(280, 10));
        painel.add(loading);

        add(painel, BorderLayout.CENTER);

        txtSenha.addActionListener(e -> btnEntrar.doClick());

        SwingUtilities.invokeLater(() -> setVisible(true));
    }

    private void estilizarCampo(JTextField campo, String titulo) {
        campo.setMaximumSize(new Dimension(280, 45));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL),
                titulo
        ));
    }

    // AUTENTICAÇÃO COM LOADING
    private void autenticar() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtSenha.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        // ATIVA LOADING
        btnEntrar.setEnabled(false);
        loading.setVisible(true);

        DatabaseReference ref = FirebaseConfig.getDatabase().child("usuarios");

        ref.child(user).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                SwingUtilities.invokeLater(() -> {
                    btnEntrar.setEnabled(true);
                    loading.setVisible(false);
                });

                if (snapshot.exists()) {
                    Usuario u = snapshot.getValue(Usuario.class);

                    if (u == null) {
                        JOptionPane.showMessageDialog(TelaLogin.this,
                                "Erro ao ler dados do usuário!");
                        return;
                    }

                    if (pass.equals(u.getSenha())) {
                        SwingUtilities.invokeLater(() -> {
                            new TelaPrincipal(sistema, u).setVisible(true);
                            dispose();
                        });
                    } else {
                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(TelaLogin.this, "Senha incorreta!")
                        );
                    }
                } else {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(TelaLogin.this, "Usuário não encontrado!")
                    );
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                SwingUtilities.invokeLater(() -> {
                    btnEntrar.setEnabled(true);
                    loading.setVisible(false);
                    JOptionPane.showMessageDialog(TelaLogin.this,
                            "Erro no Firebase: " + error.getMessage());
                });
            }
        });
    }
}
