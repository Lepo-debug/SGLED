package com.papi;

import com.papi.firebase.FirebaseConfig;
import com.papi.ui.TelaLogin;
import com.papi.modelo.SistemaEscola;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import javax.swing.*;
import java.awt.Font;

public class Main {
    public static void main(String[] args) {
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

        UIManager.put("Table.rowHeight", 26);
UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 13));
UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
UIManager.put("TabbedPane.font", new Font("Segoe UI", Font.BOLD, 13));
UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 13));


        FirebaseConfig.inicializarFirebase();

        DatabaseReference db = FirebaseDatabase.getInstance().getReference();
        SistemaEscola sistema = new SistemaEscola(db);

        // 🚀 Abre a tela imediatamente
        SwingUtilities.invokeLater(() -> {
            TelaLogin tela = new TelaLogin(sistema);
            tela.setVisible(true);
        });

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Erro ao iniciar o sistema: " + e.getMessage());
    }
}
}