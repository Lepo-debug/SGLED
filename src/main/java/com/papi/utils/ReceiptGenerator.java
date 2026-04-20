package com.papi.utils;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.papi.modelo.Reserva;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;

public class ReceiptGenerator {

    public static String gerarComprovanteReserva(Reserva r) throws Exception {
        if (r == null) throw new IllegalArgumentException("Reserva nula");

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String nomeArquivo = "comprovante_reserva_" + r.getId() + ".pdf";
        File out = new File(System.getProperty("user.home"), nomeArquivo);

        Document doc = new Document(PageSize.A4);
        PdfWriter.getInstance(doc, new FileOutputStream(out));
        doc.open();

        Font title = new Font(Font.HELVETICA, 16, Font.BOLD);
        Font label = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font normal = new Font(Font.HELVETICA, 12, Font.NORMAL);

        doc.add(new Paragraph("Comprovante de Retirada / Reserva", title));
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(2);
        table.setWidths(new float[]{1f, 2f});
        table.setWidthPercentage(100);

        addCell(table, "Reserva ID:", label);
        addCell(table, r.getId(), normal);

        addCell(table, "Professor:", label);
        addCell(table, r.getProfessor() != null ? r.getProfessor().getNome() : "-", normal);

        addCell(table, "Material:", label);
        addCell(table, r.getMaterial() != null ? r.getMaterial().getNome() : "-", normal);

        addCell(table, "Quantidade:", label);
        addCell(table, String.valueOf(r.getQuantidade()), normal);

        addCell(table, "Data uso:", label);
        addCell(table, r.getDataUso() != null ? sdf.format(r.getDataUso()) : "-", normal);

        addCell(table, "Data devolução:", label);
        addCell(table, r.getDataDevolucao() != null ? sdf.format(r.getDataDevolucao()) : "-", normal);

        addCell(table, "Status:", label);
        addCell(table, r.getStatus(), normal);

        addCell(table, "Gerado em:", label);
        addCell(table, sdf.format(new java.util.Date()), normal);

        doc.add(table);
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Assinatura do responsável: ______________________", normal));

        doc.close();
        return out.getAbsolutePath();
    }

    private static void addCell(PdfPTable t, String text, Font f) {
        PdfPCell c = new PdfPCell(new Phrase(text, f));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(6);
        t.addCell(c);
    }
}
