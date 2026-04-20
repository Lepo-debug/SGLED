package com.papi;

import com.papi.modelo.SistemaEscola;
import com.papi.ui.TelaLogin;
import com.papi.firebase.FirebaseConfig;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Inicializa o sistema com o Firebase
                SistemaEscola sistema = new SistemaEscola(FirebaseConfig.getDatabase());

                // Abre a tela de login passando o sistema
                new TelaLogin(sistema).setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
                javax.swing.JOptionPane.showMessageDialog(null, 
                    "Erro ao iniciar o sistema: " + e.getMessage());
            }
        });
    }
}
