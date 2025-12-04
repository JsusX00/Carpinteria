package pantallas;

import com.toedter.calendar.JDateChooser;
import dao.GastoDAO;
import dao.PagoDAO;
import dao.ProyectoDAO;
import model.Gasto;
import model.Pago;
import model.Proyecto;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.io.FileOutputStream;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.stream.Collectors;

import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;

public class FinanzasPanel extends JPanel {
    private JList<String> ingresosList;
    private JList<String> egresosList;
    private JDateChooser fromDateChooser;
    private JDateChooser toDateChooser;
    private JButton filterButton;
    private JButton generateReportButton;
    private JLabel ingresosMesLabel;
    private JLabel ingresosAnioLabel;
    private JLabel ingresosTotalesLabel;
    private JLabel gastosMesLabel;
    private JLabel gastosAnioLabel;
    private JLabel gastosTotalesLabel;
    private JLabel gananciaBrutaMesLabel;
    private JLabel gananciaBrutaAnioLabel;
    private JLabel gananciaBrutaTotalLabel;
    private JLabel gananciaNetaMesLabel;
    private JLabel gananciaNetaAnioLabel;
    private JLabel gananciaNetaTotalLabel;

    private PagoDAO pagoDAO = new PagoDAO();
    private ProyectoDAO proyectoDAO = new ProyectoDAO();
    private GastoDAO gastoDAO = new GastoDAO();

    public FinanzasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de filtros
        JPanel filterPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filtros de Fecha"));

        fromDateChooser = new JDateChooser();
        toDateChooser = new JDateChooser();
        filterButton = new JButton("Filtrar");

        filterPanel.add(new JLabel("Desde:"));
        filterPanel.add(fromDateChooser);
        filterPanel.add(new JLabel()); // Espaciador
        filterPanel.add(new JLabel("Hasta:"));
        filterPanel.add(toDateChooser);
        filterPanel.add(filterButton);

        add(filterPanel, BorderLayout.NORTH);

        // Panel de listas
        JPanel listPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel ingresosPanel = new JPanel(new BorderLayout());
        ingresosPanel.setBorder(BorderFactory.createTitledBorder("Ingresos"));
        ingresosList = new JList<>();
        ingresosPanel.add(new JScrollPane(ingresosList), BorderLayout.CENTER);

        JPanel egresosPanel = new JPanel(new BorderLayout());
        egresosPanel.setBorder(BorderFactory.createTitledBorder("Egresos"));
        egresosList = new JList<>();
        egresosPanel.add(new JScrollPane(egresosList), BorderLayout.CENTER);

        listPanel.add(ingresosPanel);
        listPanel.add(egresosPanel);

        add(listPanel, BorderLayout.CENTER);

        // Panel de resumen
        JPanel summaryPanel = new JPanel(new GridLayout(12, 1, 5, 5));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Resumen de Finanzas"));

        ingresosMesLabel = new JLabel("Ingresos del mes: $0.00");
        ingresosAnioLabel = new JLabel("Ingresos del año: $0.00");
        ingresosTotalesLabel = new JLabel("Ingresos totales: $0.00");
        gastosMesLabel = new JLabel("Gastos del mes: $0.00");
        gastosAnioLabel = new JLabel("Gastos del año: $0.00");
        gastosTotalesLabel = new JLabel("Gastos totales: $0.00");
        gananciaBrutaMesLabel = new JLabel("Ganancia bruta del mes: $0.00");
        gananciaBrutaAnioLabel = new JLabel("Ganancia bruta del año: $0.00");
        gananciaBrutaTotalLabel = new JLabel("Ganancia bruta total: $0.00");
        gananciaNetaMesLabel = new JLabel("Ganancia neta del mes: $0.00");
        gananciaNetaAnioLabel = new JLabel("Ganancia neta del año: $0.00");
        gananciaNetaTotalLabel = new JLabel("Ganancia neta total: $0.00");

        summaryPanel.add(ingresosMesLabel);
        summaryPanel.add(ingresosAnioLabel);
        summaryPanel.add(ingresosTotalesLabel);
        summaryPanel.add(gastosMesLabel);
        summaryPanel.add(gastosAnioLabel);
        summaryPanel.add(gastosTotalesLabel);
        summaryPanel.add(gananciaBrutaMesLabel);
        summaryPanel.add(gananciaBrutaAnioLabel);
        summaryPanel.add(gananciaBrutaTotalLabel);
        summaryPanel.add(gananciaNetaMesLabel);
        summaryPanel.add(gananciaNetaAnioLabel);
        summaryPanel.add(gananciaNetaTotalLabel);

        JPanel summaryWrapper = new JPanel(new BorderLayout());
        summaryWrapper.add(summaryPanel, BorderLayout.CENTER);

        // Botón de generar reporte
        generateReportButton = new JButton("Generar Reporte");
        generateReportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JDialog reportDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(FinanzasPanel.this),
                        "Generar Reporte", true);
                reportDialog.setLayout(new BorderLayout(10, 10));
                reportDialog.setSize(400, 200);
                reportDialog.setLocationRelativeTo(FinanzasPanel.this);

                JPanel dialogPanel = new JPanel(new GridLayout(3, 2, 10, 10));
                dialogPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                JDateChooser fromDateDialogChooser = new JDateChooser();
                JDateChooser toDateDialogChooser = new JDateChooser();

                dialogPanel.add(new JLabel("Desde:"));
                dialogPanel.add(fromDateDialogChooser);
                dialogPanel.add(new JLabel("Hasta:"));
                dialogPanel.add(toDateDialogChooser);

                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
                JButton generateButton = new JButton("Generar");
                JButton cancelButton = new JButton("Cancelar");

                buttonPanel.add(generateButton);
                buttonPanel.add(cancelButton);

                reportDialog.add(dialogPanel, BorderLayout.CENTER);
                reportDialog.add(buttonPanel, BorderLayout.SOUTH);

                // Listener del botón "Generar"
                generateButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        Date fromDate = fromDateDialogChooser.getDate();
                        Date toDate = toDateDialogChooser.getDate();

                        if (fromDate == null || toDate == null) {
                            JOptionPane.showMessageDialog(reportDialog, "Por favor, selecciona ambas fechas.", "Error",
                                    JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        if (fromDate.after(toDate)) {
                            JOptionPane.showMessageDialog(reportDialog,
                                    "La fecha de inicio debe ser anterior a la fecha final.", "Error",
                                    JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        try {
                            generatePDFReport(fromDate, toDate);
                        } catch (Exception e1) {
                            // TODO Auto-generated catch block
                            e1.printStackTrace();
                        }
                        reportDialog.dispose(); // Cierra el diálogo después de generar el reporte
                    }
                });

                // Listener del botón "Cancelar"
                cancelButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        reportDialog.dispose(); // Cierra el diálogo sin hacer nada
                    }
                });

                reportDialog.setVisible(true);
            }
        });

        summaryWrapper.add(generateReportButton, BorderLayout.EAST);

        add(summaryWrapper, BorderLayout.SOUTH);

        // Cargar datos iniciales
        loadFinances(null, null);

        // Configurar botón de filtro
        filterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Date fromDate = fromDateChooser.getDate();
                Date toDate = toDateChooser.getDate();
                loadFinances(fromDate, toDate);
            }
        });

        // Agregar ComponentListener para actualizar datos cuando el panel se haga
        // visible
        addComponentListener(new ComponentListener() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadFinances(null, null);
            }

            @Override
            public void componentResized(ComponentEvent e) {
                // No es necesario implementar este método
            }

            @Override
            public void componentMoved(ComponentEvent e) {
                // No es necesario implementar este método
            }

            @Override
            public void componentHidden(ComponentEvent e) {
                // No es necesario implementar este método
            }
        });
    }

    private void loadFinances(Date fromDate, Date toDate) {
        try {
            // Código para cargar los datos (sin cambios)
            List<Pago> pagos = pagoDAO.getAll();
            List<Proyecto> proyectos = ProyectoDAO.getAll();
            List<String> ingresos = pagos.stream()
                    .filter(p -> isWithinDateRange(p.getFechaPago(), fromDate, toDate))
                    .map(p -> {
                        String proyectoNombre = proyectos.stream()
                                .filter(pr -> pr.getIdProyecto() == p.getIdProyecto())
                                .map(Proyecto::getNombreProyecto)
                                .findFirst()
                                .orElse("Proyecto desconocido");
                        return String.format("%s - %s - $%.2f", p.getFechaPago(), proyectoNombre, p.getMonto());
                    })
                    .collect(Collectors.toList());
            ingresosList.setListData(ingresos.toArray(new String[0]));

            List<Gasto> gastos = gastoDAO.getAll();
            List<String> egresos = gastos.stream()
                    .filter(g -> isWithinDateRange(g.getFechaGasto(), fromDate, toDate))
                    .map(g -> String.format("%s - $%.2f", g.getFechaGasto(), g.getCostoTotal()))
                    .collect(Collectors.toList());
            egresosList.setListData(egresos.toArray(new String[0]));

            updateSummary(pagos, gastos);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar los datos", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSummary(List<Pago> pagos, List<Gasto> gastos) {
        double ingresosMes = calculateIngresos(pagos, getFirstDayOfMonth(), getLastDayOfMonth());
        double ingresosAnio = calculateIngresos(pagos, getFirstDayOfYear(), getLastDayOfYear());
        double ingresosTotales = calculateIngresos(pagos, null, null);

        double gastosMes = calculateGastos(gastos, getFirstDayOfMonth(), getLastDayOfMonth());
        double gastosAnio = calculateGastos(gastos, getFirstDayOfYear(), getLastDayOfYear());
        double gastosTotales = calculateGastos(gastos, null, null);

        double gananciaBrutaMes = ingresosMes - gastosMes;
        double gananciaBrutaAnio = ingresosAnio - gastosAnio;
        double gananciaBrutaTotal = ingresosTotales - gastosTotales;

        double gananciaNetaMes = gananciaBrutaMes - (gananciaBrutaMes * 0.15);
        double gananciaNetaAnio = gananciaBrutaAnio - (gananciaBrutaAnio * 0.15);
        double gananciaNetaTotal = gananciaBrutaTotal - (gananciaBrutaTotal * 0.15);

        ingresosMesLabel.setText(String.format("Ingresos del mes: $%.2f", ingresosMes));
        ingresosAnioLabel.setText(String.format("Ingresos del año: $%.2f", ingresosAnio));
        ingresosTotalesLabel.setText(String.format("Ingresos totales: $%.2f", ingresosTotales));
        gastosMesLabel.setText(String.format("Gastos del mes: $%.2f", gastosMes));
        gastosAnioLabel.setText(String.format("Gastos del año: $%.2f", gastosAnio));
        gastosTotalesLabel.setText(String.format("Gastos totales: $%.2f", gastosTotales));
        gananciaBrutaMesLabel.setText(String.format("Ganancia bruta del mes: $%.2f", gananciaBrutaMes));
        gananciaBrutaAnioLabel.setText(String.format("Ganancia bruta del año: $%.2f", gananciaBrutaAnio));
        gananciaBrutaTotalLabel.setText(String.format("Ganancia bruta total: $%.2f", gananciaBrutaTotal));
        gananciaNetaMesLabel.setText(String.format("Ganancia neta del mes: $%.2f", gananciaNetaMes));
        gananciaNetaAnioLabel.setText(String.format("Ganancia neta del año: $%.2f", gananciaNetaAnio));
        gananciaNetaTotalLabel.setText(String.format("Ganancia neta total: $%.2f", gananciaNetaTotal));
    }

    private double calculateIngresos(List<Pago> pagos, Date fromDate, Date toDate) {
        return pagos.stream()
                .filter(p -> isWithinDateRange(p.getFechaPago(), fromDate, toDate))
                .mapToDouble(Pago::getMonto)
                .sum();
    }

    private double calculateGastos(List<Gasto> gastos, Date fromDate, Date toDate) {
        return gastos.stream()
                .filter(g -> isWithinDateRange(g.getFechaGasto(), fromDate, toDate))
                .mapToDouble(Gasto::getCostoTotal)
                .sum();
    }

    private boolean isWithinDateRange(Date date, Date fromDate, Date toDate) {
        if (fromDate != null && date.before(fromDate)) {
            return false;
        }
        if (toDate != null && date.after(toDate)) {
            return false;
        }
        return true;
    }

    private Date getFirstDayOfMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTime();
    }

    private Date getLastDayOfMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        return calendar.getTime();
    }

    private Date getFirstDayOfYear() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_YEAR, 1);
        return calendar.getTime();
    }

    private Date getLastDayOfYear() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_YEAR, calendar.getActualMaximum(Calendar.DAY_OF_YEAR));
        return calendar.getTime();
    }

    public void generatePDFReport(Date startDate, Date endDate) throws Exception {
        List<Pago> pagos = pagoDAO.getAll();
        List<Gasto> gastos = gastoDAO.getAll();

        List<Pago> filteredPagos = pagos.stream()
                .filter(p -> isWithinDateRange(p.getFechaPago(), startDate, endDate))
                .collect(Collectors.toList());
        List<Gasto> filteredGastos = gastos.stream()
                .filter(g -> isWithinDateRange(g.getFechaGasto(), startDate, endDate))
                .collect(Collectors.toList());

        double ingresos = filteredPagos.stream().mapToDouble(Pago::getMonto).sum();
        double egresos = filteredGastos.stream().mapToDouble(Gasto::getCostoTotal).sum();
        double gananciaBruta = ingresos - egresos;
        double gananciaNeta = gananciaBruta >= 0 ? gananciaBruta - (gananciaBruta * 0.15)
                : gananciaBruta + (gananciaBruta * 0.15);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setTimeZone(TimeZone.getTimeZone("America/Matamoros"));
        String formattedStartDate = sdf.format(startDate);
        String formattedEndDate = sdf.format(endDate);

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filePath = String.format("Reporte_Finanzas_CarpinteriaCesar_%s.pdf", timestamp);

        Document document = new Document(PageSize.A4, 36, 36, 54, 72);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(filePath));
        writer.setPageEvent(new HeaderFooter("CARPINTERÍA CESAR", sdf.format(new Date())));

        document.open();

        // Título del documento
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.BLACK);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.ORANGE);
        Font contentFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
        BaseColor tableHeaderColor = new BaseColor(247, 202, 24); // Amarillo como en la imagen

        Paragraph title = new Paragraph("CARPINTERÍA CESAR", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph(
                String.format("Estado Financiero\nPeriodo: %s - %s\n\n", formattedStartDate, formattedEndDate),
                contentFont));

        // Tabla de ingresos
        PdfPTable ingresosTable = createStyledTable(new String[] { "Fecha", "Monto (MXN $)" }, tableHeaderColor);
        for (Pago pago : filteredPagos) {
            ingresosTable.addCell(sdf.format(pago.getFechaPago()));
            ingresosTable.addCell(String.format("%.2f", pago.getMonto()));
        }
        document.add(new Paragraph("Ingresos", sectionFont));
        document.add(ingresosTable);

        // Tabla de egresos
        PdfPTable egresosTable = createStyledTable(new String[] { "Fecha", "Monto (MXN $)" }, tableHeaderColor);
        for (Gasto gasto : filteredGastos) {
            egresosTable.addCell(sdf.format(gasto.getFechaGasto()));
            egresosTable.addCell(String.format("%.2f", gasto.getCostoTotal()));
        }
        document.add(new Paragraph("\nEgresos", sectionFont));
        document.add(egresosTable);

        // Resumen financiero
        PdfPTable resumenTable = createStyledTable(new String[] { "Descripción", "Monto (MXN $)" }, tableHeaderColor);
        resumenTable.addCell("Total Ingresos");
        resumenTable.addCell(String.format("%.2f", ingresos));
        resumenTable.addCell("Total Egresos");
        resumenTable.addCell(String.format("%.2f", egresos));
        resumenTable.addCell("Ganancia Bruta");
        resumenTable.addCell(String.format("%.2f", gananciaBruta));
        resumenTable.addCell("Ganancia Neta (15% deducido)");
        resumenTable.addCell(String.format("%.2f", gananciaNeta));
        document.add(new Paragraph("\nResumen Financiero", sectionFont));
        document.add(resumenTable);

        document.close();
    }

    // Método para crear tablas estilizadas
    private PdfPTable createStyledTable(String[] headers, BaseColor headerColor) throws DocumentException {
        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);

        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(headerColor);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
        }
        return table;
    }

    // Clase para encabezados y pies de página
    class HeaderFooter extends PdfPageEventHelper {
        private String header;
        private String footerDate;

        public HeaderFooter(String header, String footerDate) {
            this.header = header;
            this.footerDate = footerDate;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte canvas = writer.getDirectContent();
            ColumnText.showTextAligned(canvas, Element.ALIGN_CENTER,
                    new Phrase(header, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)), 110, 800, 0);
            ColumnText.showTextAligned(canvas, Element.ALIGN_CENTER, new Phrase("Página " + writer.getPageNumber()),
                    110, 20, 0);
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT, new Phrase(footerDate), 570, 20, 0);
        }
    }

}
