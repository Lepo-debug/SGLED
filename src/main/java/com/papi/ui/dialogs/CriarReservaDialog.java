package com.papi.ui.dialogs;

import com.papi.modelo.*;
import org.jdatepicker.impl.*;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class CriarReservaDialog extends JDialog {

    private final SistemaEscola sistema;
    private final Usuario professor;

    private JComboBox<String> comboMateriais;
    private JTextField campoQtd;

    private JDatePickerImpl pickerDataUso;
    private JSpinner spinnerHoraUso;

    private JDatePickerImpl pickerDataDevol;
    private JSpinner spinnerHoraDevol;

    public CriarReservaDialog(JFrame parent, SistemaEscola sistema, Usuario professor) {
        super(parent, "Nova Reserva", true);
        this.sistema = sistema;
        this.professor = professor;

        setSize(420, 350);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(7, 2, 8, 8));

        // --- Material ---
        add(new JLabel("Material:"));
        comboMateriais = new JComboBox<>();
        for (Material m : sistema.getMateriais()) {
            comboMateriais.addItem(m.getId() + " - " + m.getNome());
        }
        add(comboMateriais);

        // --- Quantidade ---
        add(new JLabel("Quantidade:"));
        campoQtd = new JTextField();
        add(campoQtd);

        // --- Data/Hora de Uso ---
        add(new JLabel("Data de Uso:"));
        pickerDataUso = criarDatePicker();
        add(pickerDataUso);

        add(new JLabel("Hora de Uso:"));
        spinnerHoraUso = criarSpinnerHora();
        add(spinnerHoraUso);

        // --- Data/Hora de Devolução ---
        add(new JLabel("Data de Devolução:"));
        pickerDataDevol = criarDatePicker();
        add(pickerDataDevol);

        add(new JLabel("Hora de Devolução:"));
        spinnerHoraDevol = criarSpinnerHora();
        add(spinnerHoraDevol);

        // --- Botão ---
        JButton btnSalvar = new JButton("Reservar");
        btnSalvar.addActionListener(e -> salvarReserva());
        add(new JLabel());
        add(btnSalvar);
    }


    // CRIA DATE PICKER (CALENDÁRIO)

    private JDatePickerImpl criarDatePicker() {
        UtilDateModel model = new UtilDateModel();
        model.setSelected(true);

        Properties p = new Properties();
        p.put("text.today", "Hoje");
        p.put("text.month", "Mês");
        p.put("text.year", "Ano");

        JDatePanelImpl panel = new JDatePanelImpl(model, p);
        return new JDatePickerImpl(panel, new DateLabelFormatter());
    }


    // CRIA SPINNER DE HORA (HH:mm)

    private JSpinner criarSpinnerHora() {
        SpinnerDateModel model = new SpinnerDateModel();
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "HH:mm");
        spinner.setEditor(editor);
        return spinner;
    }


    // SALVAR RESERVA

    private void salvarReserva() {
        try {
            String materialStr = (String) comboMateriais.getSelectedItem();
            if (materialStr == null || !materialStr.contains(" - ")) {
                JOptionPane.showMessageDialog(this, "Selecione um material válido.");
                return;
            }

            String idMaterial = materialStr.split(" - ")[0];
            Material m = sistema.getMaterialById(idMaterial);
            if (m == null) {
                JOptionPane.showMessageDialog(this, "Material não encontrado.");
                return;
            }


int qtd = Integer.parseInt(campoQtd.getText().trim());
if (qtd <= 0) {
    JOptionPane.showMessageDialog(this, "Quantidade inválida.");
    return;
}

if (qtd > m.getQuantidade()) {
    JOptionPane.showMessageDialog(this, 
        "Stock insuficiente!\nDisponível em stock: " + m.getQuantidade(), 
        "Bloqueio de Reserva", 
        JOptionPane.ERROR_MESSAGE);
    return;
}

            Date dataUso = combinarDataHora(
                    (Date) pickerDataUso.getModel().getValue(),
                    (Date) spinnerHoraUso.getValue()
            );

            Date dataDevol = combinarDataHora(
                    (Date) pickerDataDevol.getModel().getValue(),
                    (Date) spinnerHoraDevol.getValue()
            );

            Date agora = new Date();

            if (dataUso.before(agora)) {
                JOptionPane.showMessageDialog(this, "Não é possível reservar para datas passadas.");
                return;
            }

            if (dataDevol.before(dataUso)) {
                JOptionPane.showMessageDialog(this, "A data de devolução deve ser após a data de uso.");
                return;
            }   

            if (!sistema.horarioDisponivel(m, dataUso, dataDevol)) {
                JOptionPane.showMessageDialog(this, "Este material já está reservado neste horário.");
                return;
            }

            // Se passou todas as validações, cria a reserva
            sistema.criarReserva(m, professor, qtd, dataUso, dataDevol);

            JOptionPane.showMessageDialog(this, "Reserva criada com sucesso!");
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erro ao criar reserva: " + ex.getMessage());
        }
    }


    // COMBINA DATA + HORA EM Um Date

    private Date combinarDataHora(Date data, Date hora) {
        Calendar cData = Calendar.getInstance();
        cData.setTime(data);

        Calendar cHora = Calendar.getInstance();
        cHora.setTime(hora);

        cData.set(Calendar.HOUR_OF_DAY, cHora.get(Calendar.HOUR_OF_DAY));
        cData.set(Calendar.MINUTE, cHora.get(Calendar.MINUTE));
        cData.set(Calendar.SECOND, 0);
        cData.set(Calendar.MILLISECOND, 0);

        return cData.getTime();
    }


    // FORMATADOR DO DATE PICKER

    private static class DateLabelFormatter extends JFormattedTextField.AbstractFormatter {
        private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        @Override
        public Object stringToValue(String text) throws ParseException {
            return sdf.parse(text);
        }

        @Override
        public String valueToString(Object value) {
            if (value instanceof Calendar cal) {
                return sdf.format(cal.getTime());
            }
            return "";
        }
    }
}
