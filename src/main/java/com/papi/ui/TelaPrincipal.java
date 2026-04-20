package com.papi.ui;

import com.papi.firebase.FirebaseConfig;
import com.papi.modelo.*;
import com.papi.ui.material.AdicionarMaterialDialog;
import com.papi.ui.material.EditarMaterialDialog;
import com.papi.ui.dialogs.CriarReservaDialog;
import com.papi.ui.dialogs.GerirUsuariosDialog;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Map;
import java.util.Objects;
import java.util.List;

public class TelaPrincipal extends JFrame {

    private final SistemaEscola sistema;
    private final Usuario usuario;

    private DefaultTableModel modeloMateriais;
    private DefaultTableModel modeloReservas;
    private DefaultTableModel modeloRegistros;
    private DefaultTableModel modeloUsuarios;
    private DefaultTableModel modeloStock;
    private JTable tabelaCategorias;
    private JTable tabelaItensStock;
    private DefaultTableModel modeloCategorias;
    private DefaultTableModel modeloItensStock;


// ===== TEMA ESCURO LEGÍVEL =====
private static final Color FUNDO = Color.lightGray;
private static final Color PAINEL = Color.WHITE;
private static final Color HEADER = Color.lightGray;

private static final Color TEXTO = Color.BLACK;
private static final Color TEXTO_HEADER = Color.BLACK;

private static final Color AZUL = new Color(0,120,215);
private static final Color CINZA_CLARO = new Color(0,0,0);


    

    public TelaPrincipal(SistemaEscola sistema, Usuario usuario) {
        
        try {
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
} catch (Exception ignored) {}

        if (sistema == null || usuario == null) {
            throw new IllegalArgumentException("Sistema e usuário não podem ser nulos");
        }

        this.sistema = sistema;
        this.usuario = usuario;

        setTitle("Sistema Escolar - " + usuario.getNome() + " (" + usuario.getTipo() + ")");
        ImageIcon icon = new ImageIcon(
        getClass().getResource("/led.png")
);
setIconImage(icon.getImage());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(fonte(14, true));
        abas.setBackground(CINZA_CLARO);


        criarAbaMateriais(abas);
        // permitimos que professor, funcionario e admin vejam reservas (conforme pedido)
        if (usuario.isProfessor() || usuario.isFuncionario() || usuario.isAdmin()) criarAbaReservas(abas);
        if (usuario.isFuncionario() || usuario.isAdmin()) criarAbaRegistros(abas);
        if (usuario.isAdmin()) criarAbaUsuarios(abas);

        
            criarAbaStock(abas); // nova aba Stock

        setLayout(new BorderLayout());

add(criarHeader(), BorderLayout.NORTH);
add(abas, BorderLayout.CENTER);

atualizarMateriais();
if (modeloReservas != null) atualizarReservas();
if (modeloRegistros != null) atualizarRegistros();
if (modeloUsuarios != null) atualizarUsuarios();
// SÓ atualiza o stock se a aba tiver sido criada (ou seja, se não for Professor)
if (modeloCategorias != null) atualizarStock(); 

        // Também permite sistema disparar localmente
        sistema.setOnDadosAtualizados(() -> SwingUtilities.invokeLater(() -> {
            atualizarMateriais();
            atualizarReservas();
            atualizarRegistros();
            atualizarUsuarios();
            atualizarStock();
        }));
    }

private java.awt.Font fonte(int tamanho, boolean bold) {
    return new java.awt.Font("Segoe UI", bold ? java.awt.Font.BOLD : java.awt.Font.PLAIN, tamanho);
}

private JPanel criarHeader() {
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(HEADER);
    header.setPreferredSize(new Dimension(100,60));

    // LOGO
    JLabel logo = new JLabel();
    try{
        ImageIcon icon = new ImageIcon(getClass().getResource("/led.png"));
        Image img = icon.getImage().getScaledInstance(40,40,Image.SCALE_SMOOTH);
        logo.setIcon(new ImageIcon(img));
    }catch(Exception e){}

    logo.setBorder(BorderFactory.createEmptyBorder(10,15,10,10));

    // TITULO
    JLabel titulo = new JLabel("Sistema Escolar");
    titulo.setForeground(Color.BLACK);
    titulo.setFont(new java.awt.Font("Segoe UI",java.awt.Font.BOLD,20));

    // USUARIO
    JLabel user = new JLabel(usuario.getNome()+" ("+usuario.getTipo()+")");
    user.setForeground(Color.LIGHT_GRAY);
    user.setBorder(BorderFactory.createEmptyBorder(0,0,0,20));

    JPanel centro = new JPanel(new FlowLayout(FlowLayout.LEFT));
    centro.setOpaque(false);
    centro.add(titulo);

    header.add(logo,BorderLayout.WEST);
    header.add(centro,BorderLayout.CENTER);
    header.add(user,BorderLayout.EAST);

    return header;
}

private JButton botao(String texto){

    JButton btn = new JButton(texto);

    btn.setFont(new Font("Segoe UI",Font.BOLD,13));
    btn.setBackground(AZUL);
    btn.setForeground(Color.BLACK);

    btn.setFocusPainted(false);
    btn.setBorder(BorderFactory.createEmptyBorder(8,20,8,20));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

    return btn;
}

private void estilizarTabela(JTable tabela) {

    tabela.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
    tabela.setRowHeight(32);

    tabela.setBackground(PAINEL);
    tabela.setForeground(TEXTO);

    tabela.setGridColor(new Color(70,70,70));

    tabela.setSelectionBackground(AZUL);
    tabela.setSelectionForeground(Color.BLACK);

    JTableHeader header = tabela.getTableHeader();
    header.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
    header.setBackground(HEADER);
    header.setForeground(TEXTO_HEADER);

    tabela.setShowVerticalLines(false);
}



    // ---------- MATERIAIS ----------
    private void criarAbaMateriais(JTabbedPane abas) {
        modeloMateriais = new DefaultTableModel(
        new Object[]{"ID", "Nome", "Descrição", "Categoria"}, 0
) {
    @Override public boolean isCellEditable(int r, int c) { return false; }
};


        JTable tabela = new JTable(modeloMateriais);
        estilizarTabela(tabela);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(PAINEL);
scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(FUNDO);
        painel.add(scroll, BorderLayout.CENTER);

        if (usuario.isFuncionario() || usuario.isAdmin()) {
            JPanel botoes = new JPanel();
botoes.setBackground(FUNDO);
            JButton btnAdd = botao("Adicionar");
            JButton btnEditar = botao("Editar");
            JButton btnExcluir = botao("Eliminar");
            

            btnAdd.addActionListener(e -> {
                new AdicionarMaterialDialog(this, sistema, usuario).setVisible(true);
                atualizarMateriais();
                atualizarStock();
            });

            btnEditar.addActionListener(e -> {
                int row = tabela.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Selecione um material.");
                    return;
                }
                String id = modeloMateriais.getValueAt(row, 0).toString();
                Material m = sistema.getMaterialById(id);
                if (m != null) {
                    new EditarMaterialDialog(this, sistema, usuario, m).setVisible(true);
                    atualizarMateriais();
                    atualizarStock();
                } else {
                    JOptionPane.showMessageDialog(this, "Material não encontrado.");
                }
            }
        );
        btnExcluir.addActionListener(e -> {
    int row = tabela.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Selecione um material.");
        return;
    }

    String id = modeloMateriais.getValueAt(row, 0).toString();
    Material m = sistema.getMaterialById(id);

    if (m == null) {
        JOptionPane.showMessageDialog(this, "Material não encontrado.");
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Tem certeza que deseja eliminar este material?",
            "Confirmar eliminação",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) return;

    sistema.removerMaterial(id);

    atualizarMateriais();
    atualizarStock();
    atualizarRegistros();
});


            botoes.add(btnAdd);
            botoes.add(btnEditar);
            botoes.add(btnExcluir);
            

            painel.add(botoes, BorderLayout.SOUTH);
        }

        if (usuario.isProfessor()) {
            JPanel botoesProf = new JPanel();
            JButton btnReservar = botao("Reservar Material");
            btnReservar.addActionListener(e -> {
                new CriarReservaDialog(this, sistema, usuario).setVisible(true);
                atualizarReservas();
            });
            botoesProf.add(btnReservar);
            painel.add(botoesProf, BorderLayout.SOUTH);
        }

        abas.add(" Materiais", painel);
    }

    

    // ---------- RESERVAS ----------
    private void criarAbaReservas(JTabbedPane abas) {
    modeloReservas = new DefaultTableModel(
            new Object[]{"ID", "Professor", "Material", "Qtd", "Data Utilização", "Data Devolução", "Estado", "Observação"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    JTable tabela = new JTable(modeloReservas);
    estilizarTabela(tabela);

    abas.setBackground(new Color(30,30,30));
    abas.setForeground(Color.BLACK);
    abas.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));

    JScrollPane scroll = new JScrollPane(tabela);
    scroll.getViewport().setBackground(PAINEL);
scroll.setBorder(BorderFactory.createEmptyBorder());

    JPanel painel = new JPanel(new BorderLayout());
    painel.setBackground(FUNDO);
    painel.add(scroll, BorderLayout.CENTER);

    JPanel botoes = new JPanel();
botoes.setBackground(FUNDO);
    JButton btnConcluir = botao("Concluir");
    JButton btnCancelar = botao("Cancelar");
    JButton btnRetirarImprimir = botao("Gerar Documento / Marcar 'Em uso'");
    // começa tudo invisível
    btnConcluir.setVisible(false);
    btnCancelar.setVisible(false);
    btnRetirarImprimir.setVisible(false);

    botoes.add(btnConcluir);
    botoes.add(btnCancelar);
    botoes.add(btnRetirarImprimir);

    painel.add(botoes, BorderLayout.SOUTH);
    abas.add("Reservas", painel);

    // CONTROLE DE BOTÕES POR STATUS
   // CONTROLE DE BOTÕES POR STATUS
tabela.getSelectionModel().addListSelectionListener(e -> {
    if (e.getValueIsAdjusting()) return;

    // Resetar visibilidade
    btnConcluir.setVisible(false);
    btnCancelar.setVisible(false);
    btnRetirarImprimir.setVisible(false);

    int row = tabela.getSelectedRow();
    if (row < 0) return;

    String status = modeloReservas.getValueAt(row, 6).toString();

    if ("Pendente".equalsIgnoreCase(status)) {
        btnCancelar.setVisible(true);
        // SÓ mostra o botão de imprimir/em uso se NÃO for professor
        if (!usuario.isProfessor()) {
            btnRetirarImprimir.setVisible(true);
        }
    }
    else if ("Em uso".equalsIgnoreCase(status)) {
        // SÓ mostra concluir se NÃO for professor
        if (!usuario.isProfessor()) {
            btnConcluir.setVisible(true);
        }
    }
});

    // AÇÕES DOS BOTÕES (inalteradas)
   btnConcluir.addActionListener(e -> {
    int row = tabela.getSelectedRow();
    if (row < 0) return;

    String id = modeloReservas.getValueAt(row, 0).toString();
    
    // Deixe o SistemaEscola fazer todo o trabalho pesado
    sistema.concluirReserva(id, usuario.getUsername());
    
    JOptionPane.showMessageDialog(this, "Processando devolução...");
});

    btnCancelar.addActionListener(e -> {
    int row = tabela.getSelectedRow();
    if (row < 0) { 
        JOptionPane.showMessageDialog(this, "Selecione uma reserva."); 
        return; 
    }
    
    String id = modeloReservas.getValueAt(row, 0).toString();
    Reserva r = sistema.getReservas().stream()
                       .filter(x -> x.getId().equals(id))
                       .findFirst()
                       .orElse(null);
    
    if (r == null) return;

    // Verificar permissão
    if (usuario.isAdmin() || usuario.isFuncionario() || 
       (usuario.isProfessor() && r.getProfessor().getUsername().equals(usuario.getUsername()))) {
        
        // 1. PEDIR O MOTIVO PRIMEIRO
        String motivo = JOptionPane.showInputDialog(this, 
            "Indique o motivo do cancelamento:", 
            "Confirmar Cancelamento", 
            JOptionPane.WARNING_MESSAGE);
        
        // Se o utilizador fechar a janela ou clicar em cancelar no popup, para aqui
        if (motivo == null) return; 
        
        if (motivo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "É obrigatório indicar um motivo para cancelar.");
            return;
        }

        // 2. GRAVAR NO FIREBASE (Estado e Observação)
        sistema.getDb().child("reservas").child(id).child("status").setValueAsync("Cancelado");
        sistema.getDb().child("reservas").child(id).child("observacao").setValueAsync("Cancelado: " + motivo);
        
        // 3. ATUALIZAR LOCALMENTE
        r.setStatus("Cancelado");
        r.setObservacao("Cancelado: " + motivo);
        
        JOptionPane.showMessageDialog(this, "Reserva cancelada com sucesso.");
        atualizarReservas();
        atualizarRegistros();
        
    } else {
        JOptionPane.showMessageDialog(this, "Não tem permissão para cancelar esta reserva.");
    }
});

        btnRetirarImprimir.addActionListener(e -> {

    int row = tabela.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Selecione uma reserva.");
        return;
    }

    String id = modeloReservas.getValueAt(row, 0).toString();
    Reserva r = sistema.getReservaById(id);

    boolean sucesso = sistema.iniciarReserva(id, usuario.getUsername());

    if (sucesso) {

        try {

            File pdf = gerarPdfRetirada(r);

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdf);
            }

            JOptionPane.showMessageDialog(this, "PDF gerado e aberto automaticamente.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar PDF: " + ex.getMessage());
            ex.printStackTrace();
        }

    } else {
        JOptionPane.showMessageDialog(this, "Não foi possível iniciar a reserva. Verifique o stock ou o status.");
    }

});

        // Botões visíveis conforme papel
        if (usuario.isAdmin() || usuario.isFuncionario()) {
            botoes.add(btnConcluir);
            botoes.add(btnCancelar);
            botoes.add(btnRetirarImprimir);
        } else if (usuario.isProfessor()) 
            botoes.add(btnCancelar);

        painel.add(botoes, BorderLayout.SOUTH);
        abas.add("Reservas", painel);
    }

    // ---------- REGISTROS ----------
    private void criarAbaRegistros(JTabbedPane abas) {
        modeloRegistros = new DefaultTableModel(
                new Object[]{"Data", "Utilizador", "Ação", "Material", "Qtd", "Observação"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabela = new JTable(modeloRegistros);
        estilizarTabela(tabela);
        abas.add("Registos", new JScrollPane(tabela));
    }

    // ---------- UTILIZADORES ----------
    private void criarAbaUsuarios(JTabbedPane abas) {
        modeloUsuarios = new DefaultTableModel(
                new Object[]{"Nome", "Utilizador", "Cargo"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabela = new JTable(modeloUsuarios);
        estilizarTabela(tabela);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(PAINEL);
scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(FUNDO);
        painel.add(scroll, BorderLayout.CENTER);

        JPanel botoes = new JPanel();
botoes.setBackground(FUNDO);
        JButton btnGerir = botao("Gerir Utilizadores");
        btnGerir.addActionListener(e -> new GerirUsuariosDialog(this, sistema, usuario).setVisible(true));
        botoes.add(btnGerir);

        painel.add(botoes, BorderLayout.SOUTH);
        abas.add("Utilizadores", painel);
    }

    // ---------- STOCK (nova aba) ----------
    private void criarAbaStock(JTabbedPane abas) {

    JPanel painel = new JPanel(new BorderLayout());
    painel.setBackground(FUNDO);

    

    // BOTÃO GERAL
    JButton btnGeral = botao("Geral");
    btnGeral.addActionListener(e -> carregarTodosItensStock());

   
    // TABELA DE CATEGORIAS
    modeloCategorias = new DefaultTableModel(
            new Object[]{"Categoria"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    tabelaCategorias = new JTable(modeloCategorias);
    estilizarTabela(tabelaCategorias);

    JScrollPane scrollCategorias = new JScrollPane(tabelaCategorias);

    JPanel painelCategorias = new JPanel(new BorderLayout());
    painelCategorias.add(btnGeral, BorderLayout.NORTH);
    painelCategorias.add(scrollCategorias, BorderLayout.CENTER);
    painelCategorias.setPreferredSize(new Dimension(250, 0));

    // TABELA DE ITENS
    modeloItensStock = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Descrição", "Quantidade", "Localização"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    tabelaItensStock = new JTable(modeloItensStock);
    estilizarTabela(tabelaItensStock);

    JScrollPane scrollItens = new JScrollPane(tabelaItensStock);

    // SPLIT
    JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            painelCategorias,
            scrollItens
    );
    split.setDividerLocation(250);

    painel.add(split, BorderLayout.CENTER);

    // BOTÕES ENTRADA / SAÍDA
    if (usuario.isFuncionario() || usuario.isAdmin()) {
        JPanel botoes = new JPanel();
        botoes.setBackground(FUNDO);

        JButton btnEntrada = botao("Entrada");
        JButton btnSaida = botao("Saída");

        btnEntrada.addActionListener(e -> registrarMovimentoStock(true));
        btnSaida.addActionListener(e -> registrarMovimentoStock(false));

        botoes.add(btnEntrada);
        botoes.add(btnSaida);

        painel.add(botoes, BorderLayout.SOUTH);
    }

    // EVENTOS
    tabelaCategorias.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) carregarItensDaCategoria();
    });

    abas.add("Stock", painel);

    atualizarCategoriasStock();
    carregarTodosItensStock(); // começa no geral
}

    // ---------- ATUALIZAÇÕES ----------
    private void atualizarMateriais() {
    if (modeloMateriais == null) return;
    modeloMateriais.setRowCount(0); // Limpa a tabela antes de popular

    List<Material> lista = sistema.getMateriais();
    for (Material m : lista) {
        modeloMateriais.addRow(new Object[]{
            m.getId(),
            m.getNome(),
            m.getDescricao(),
            m.getCategoria() != null ? m.getCategoria().getNome() : "Sem Categoria"
        });
    }
}


    private void atualizarReservas() {
    if (modeloReservas == null || sistema.getReservas() == null) return;
    modeloReservas.setRowCount(0);
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    
    for (Reserva r : sistema.getReservas()) {
        String uso = r.getDataUso() != null ? sdf.format(r.getDataUso()) : "-";
        String dev = r.getDataDevolucao() != null ? sdf.format(r.getDataDevolucao()) : "-";
        
        modeloReservas.addRow(new Object[]{
                r.getId(),
                r.getProfessor() != null ? r.getProfessor().getNome() : "N/A",
                r.getMaterial() != null ? r.getMaterial().getNome() : "N/A",
                r.getQuantidade(),
                uso,
                dev,
                r.getStatus(),
                r.getObservacao() != null ? r.getObservacao() : "" // Coluna da observação
        });
    }
}

    private void atualizarRegistros() {
        if (modeloRegistros == null || sistema.getRegistros() == null) return;
        modeloRegistros.setRowCount(0);

        // ordenar mais novo primeiro (Registro tem getData() -> long timestamp)
        java.util.List<Registro> lista = new java.util.ArrayList<>(sistema.getRegistros());
        lista.sort((a, b) -> Long.compare(b.getData(), a.getData()));

        for (Registro reg : lista) {
            String acao = reg.getAcao() != null ? reg.getAcao() : "";
            String obsExtra = "";

            int open = acao.indexOf('(');
            int close = acao.indexOf(')', open);
            if (open >= 0 && close > open) {
                obsExtra = acao.substring(open + 1, close).trim();
                acao = (acao.substring(0, open) + acao.substring(close + 1)).trim();
            }

            String observacaoFinal = reg.getObservacao();
            if (observacaoFinal == null) observacaoFinal = "";
            if (!obsExtra.isEmpty()) {
                if (!observacaoFinal.isEmpty()) observacaoFinal += " | ";
                observacaoFinal += obsExtra;
            }

            modeloRegistros.addRow(new Object[]{
                    reg.getDataFormatada(),
                    reg.getUsuario(),
                    acao,
                    reg.getMaterial(),
                    reg.getQuantidade(),
                    observacaoFinal
            });
        }
    }

    private void atualizarUsuarios() {
        if (modeloUsuarios == null || sistema.getUsuarios() == null) return;
        modeloUsuarios.setRowCount(0);
        for (Usuario u : sistema.getUsuarios()) {
            modeloUsuarios.addRow(new Object[]{
                    u.getNome(), u.getUsername(), u.getTipo()
            });
        }
    }

    private void atualizarStock() {
    atualizarCategoriasStock();
    carregarItensDaCategoria();
}


    private void atualizarCategoriasStock() {
    modeloCategorias.setRowCount(0);

    sistema.getMateriais()
            .stream()
            .map(Material::getCategoria)
            .filter(Objects::nonNull)
            .distinct()
            .forEach(cat -> modeloCategorias.addRow(new Object[]{cat}));
}


    private void carregarItensDaCategoria() {
    modeloItensStock.setRowCount(0);

    int row = tabelaCategorias.getSelectedRow();
    if (row < 0) return;

    Categoria categoriaSelecionada =
            (Categoria) modeloCategorias.getValueAt(row, 0);

    for (Material m : sistema.getMateriais()) {
        if (m.getCategoria().equals(categoriaSelecionada)) {
            modeloItensStock.addRow(new Object[]{
                    m.getId(),
                    m.getNome(),
                    m.getDescricao(),
                    m.getQuantidade(),
                    m.getLocalizacao()
            });
        }
    }
}



    private void registrarMovimentoStock(boolean entrada) {

    int row = tabelaItensStock.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Selecione um item.");
        return;
    }

    String id = modeloItensStock.getValueAt(row, 0).toString();
    Material m = sistema.getMaterialById(id);

    if (m == null) {
        JOptionPane.showMessageDialog(this, "Material não encontrado.");
        return;
    }

    String qtdStr = JOptionPane.showInputDialog(
            this,
            "Quantidade de " + (entrada ? "entrada" : "saída") + ":"
    );
    if (qtdStr == null) return;

    String motivo = JOptionPane.showInputDialog(this, "Motivo:");
    if (motivo == null || motivo.isBlank()) {
        JOptionPane.showMessageDialog(this, "Motivo é obrigatório.");
        return;
    }

    try {
        int qtd = Integer.parseInt(qtdStr);

        if (entrada) {
            sistema.registrarEntrada(m, qtd, usuario.getUsername(), motivo);
        } else {
            boolean ok = sistema.registrarSaida(m, qtd, usuario.getUsername(), motivo);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Quantidade insuficiente.");
                return;
            }
        }
        
        carregarItensDaCategoria();
        atualizarRegistros();

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Quantidade inválida.");
    }
}


    // ---------- GERA PDF DE RETIRADA ----------
    private File gerarPdfRetirada(Reserva r) throws Exception {

    String userHome = System.getProperty("user.home") + "/Downloads";
    String filename = "retirada_reserva_" + r.getId() + ".pdf";
    File out = new File(userHome, filename);

    Document doc = new Document();
    PdfWriter.getInstance(doc, new FileOutputStream(out));
    doc.open();

    // ===== FONTES =====
    com.lowagie.text.Font titulo = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 16, com.lowagie.text.Font.BOLD);
    com.lowagie.text.Font normal = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 11);
    com.lowagie.text.Font negrito = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 11, com.lowagie.text.Font.BOLD);

    // ===== LOGO =====
    try {
        com.lowagie.text.Image logo = com.lowagie.text.Image.getInstance(
                getClass().getResource("/logo_escola.png").getPath()
        );
        logo.scaleToFit(100, 100);
        logo.setAlignment(com.lowagie.text.Image.ALIGN_CENTER);
        doc.add(logo);
    } catch (Exception e) {
        // se a logo falhar, o PDF continua funcionando
        System.out.println("Logo não encontrada.");
    }

    // ===== TÍTULO =====
    Paragraph pTitulo = new Paragraph("\nDocumento de Retirada de Material\n\n", titulo);
    pTitulo.setAlignment(Element.ALIGN_CENTER);
    doc.add(pTitulo);

    // ===== NOME DA ESCOLA =====
    Paragraph escola = new Paragraph("Escola Secundária Viriato – Viseu\n\n", negrito);
    escola.setAlignment(Element.ALIGN_CENTER);
    doc.add(escola);

    // ===== DADOS =====
    doc.add(new Paragraph("Reserva ID: " + r.getId(), normal));
    doc.add(new Paragraph("Professor: " +
            (r.getProfessor() != null ? r.getProfessor().getNome() : "N/A"), normal));
    doc.add(new Paragraph("Material: " +
            (r.getMaterial() != null ? r.getMaterial().getNome() : "N/A"), normal));
    doc.add(new Paragraph("Quantidade: " + r.getQuantidade(), normal));

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    doc.add(new Paragraph("Data de Uso: " +
            (r.getDataUso() != null ? sdf.format(r.getDataUso()) : "-"), normal));
    doc.add(new Paragraph("Data de Devolução: " +
            (r.getDataDevolucao() != null ? sdf.format(r.getDataDevolucao()) : "-"), normal));

    doc.add(new Paragraph("Status da Reserva: " + r.getStatus(), normal));

    doc.add(new Paragraph("\nGerado por: " + usuario.getNome(), normal));
    doc.add(new Paragraph("Data de emissão: " + sdf.format(new java.util.Date()), normal));

    // ===== ASSINATURAS =====
    doc.add(new Paragraph("\n\nAssinatura do Professor: ________________________________"));
    doc.add(new Paragraph("\nAssinatura do Funcionário: ________________________________"));

    doc.close();
    return out;
}



    private void carregarTodosItensStock() {
    modeloItensStock.setRowCount(0);

    for (Material m : sistema.getMateriais()) {
        modeloItensStock.addRow(new Object[]{
                m.getId(),
                m.getNome(),
                m.getDescricao(),
                m.getQuantidade(),
                m.getLocalizacao()
        });
    }
}



}
