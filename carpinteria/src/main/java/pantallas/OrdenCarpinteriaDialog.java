package pantallas;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.text.SimpleDateFormat;
import java.math.BigDecimal;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.toedter.calendar.JDateChooser;
import java.sql.SQLException;
import dao.*;
import model.*;

public class OrdenCarpinteriaDialog extends JDialog {
    private static final double PORCENTAJE_GANANCIA = 0.30; // 30% de ganancia
    private static final Color BACKGROUND_COLOR = Color.WHITE;
    private static final Color ACCENT_COLOR = new Color(33, 33, 33);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private JPanel clientePanel;
    private JPanel proyectoPanel;
    private JPanel materialesPanel;

    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtDireccion;
    private JTextField txtTelefono;
    private JTextField txtEmail;

    private JTextField txtNombreProyecto;
    private JTextArea txtDescripcion;
    private JDateChooser fechaEstimadaChooser;

    private JTextField txtBusquedaMaterial;
    private JTable tablaMateriales;
    private JTable tablaMaterialesSeleccionados;
    private DefaultTableModel modeloMateriales;
    private DefaultTableModel modeloMaterialesSeleccionados;

    private JLabel lblTotal;
    private Double totalProyecto;

    private ClienteDAO clienteDAO;
    private ProyectoDAO proyectoDAO;
    private MaterialDAO materialDAO;
    private DetalleProyectoDAO detalleProyectoDAO;
    private PagoDAO pagoDAO;
    private TableRowSorter<DefaultTableModel> sorter;

    // Mapa para mantener la relación entre filas y IDs de materiales
    private Map<Integer, Integer> materialIdMap = new HashMap<>();

    public OrdenCarpinteriaDialog(JPanel parent) {
        initComponents();
        initDAOs();
        cargarMateriales();
        setupModernUI();
    }

    private void initDAOs() {
        clienteDAO = new ClienteDAO();
        proyectoDAO = new ProyectoDAO();
        materialDAO = new MaterialDAO();
        detalleProyectoDAO = new DetalleProyectoDAO();
        pagoDAO = new PagoDAO();
    }

    private void setupModernUI() {
        setBackground(BACKGROUND_COLOR);
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setSize(900, 900);
        setLocationRelativeTo(null);
        setUndecorated(true);
        JTabbedPane tabbedPane = createModernTabbedPane();

        initClientePanel();
        initProyectoPanel();
        initMaterialesPanel();

        tabbedPane.addTab("Cliente", clientePanel);
        tabbedPane.addTab("Proyecto", proyectoPanel);
        tabbedPane.addTab("Materiales", materialesPanel);

        add(tabbedPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        JButton btnCancelar = createModernButton("Cancelar");
        JButton btnGuardar = createModernButton("Guardar Orden");
        btnGuardar.setBackground(ACCENT_COLOR);
        btnGuardar.setForeground(Color.WHITE);
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardarOrden());

        buttonPanel.add(btnCancelar);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(btnGuardar);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JTabbedPane createModernTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(HEADER_FONT);
        tabbedPane.setBackground(BACKGROUND_COLOR);
        tabbedPane.setBorder(null);
        return tabbedPane;
    }

    private void initClientePanel() {
        clientePanel = new JPanel();
        clientePanel.setLayout(new BoxLayout(clientePanel, BoxLayout.Y_AXIS));
        clientePanel.setBackground(BACKGROUND_COLOR);
        clientePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        txtNombre = createModernTextField("Nombre del cliente");
        txtApellido = createModernTextField("Apellido del cliente");
        txtDireccion = createModernTextField("Dirección completa");
        txtTelefono = createModernTextField("Número de teléfono");
        txtEmail = createModernTextField("Correo electrónico");

        clientePanel.add(createFormField("Nombre", txtNombre));
        clientePanel.add(Box.createVerticalStrut(15));
        clientePanel.add(createFormField("Apellido", txtApellido));
        clientePanel.add(Box.createVerticalStrut(15));
        clientePanel.add(createFormField("Dirección", txtDireccion));
        clientePanel.add(Box.createVerticalStrut(15));
        clientePanel.add(createFormField("Teléfono", txtTelefono));
        clientePanel.add(Box.createVerticalStrut(15));
        clientePanel.add(createFormField("Email", txtEmail));
    }

    private void initProyectoPanel() {
        proyectoPanel = new JPanel();
        proyectoPanel.setLayout(new BoxLayout(proyectoPanel, BoxLayout.Y_AXIS));
        proyectoPanel.setBackground(BACKGROUND_COLOR);
        proyectoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        txtNombreProyecto = createModernTextField("Nombre del proyecto");
        txtDescripcion = createModernTextArea("Descripción detallada del proyecto");
        fechaEstimadaChooser = createModernDateChooser();
        fechaEstimadaChooser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        proyectoPanel.add(createFormField("Nombre del Proyecto", txtNombreProyecto));
        proyectoPanel.add(Box.createVerticalStrut(15));
        proyectoPanel.add(createFormField("Descripción", new JScrollPane(txtDescripcion)));
        proyectoPanel.add(Box.createVerticalStrut(15));
        proyectoPanel.add(createFormField("Fecha Estimada", fechaEstimadaChooser));
    }

    private void initMaterialesPanel() {
        materialesPanel = new JPanel(new BorderLayout(10, 10));
        materialesPanel.setBackground(BACKGROUND_COLOR);
        materialesPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel de búsqueda
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(BACKGROUND_COLOR);
        txtBusquedaMaterial = createModernTextField("Buscar Material");
        searchPanel.add(txtBusquedaMaterial);

        // Configuración de tablas
        modeloMateriales = new DefaultTableModel(
                new Object[] { "Nombre", "Descripción", "Stock", "Precio", "Medida" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaMateriales = createModernTable(modeloMateriales);
        modeloMaterialesSeleccionados = new DefaultTableModel(
                new Object[] { "Nombre", "Cantidad", "Precio Unitario", "Subtotal" }, 0);
        tablaMaterialesSeleccionados = createModernTable(modeloMaterialesSeleccionados);

        // Configurar el filtrado
        sorter = new TableRowSorter<>(modeloMateriales);
        tablaMateriales.setRowSorter(sorter);
        setupSearchListener();

        // Panel de tablas
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                createTablePanel(tablaMateriales, "Materiales Disponibles"),
                createTablePanel(tablaMaterialesSeleccionados, "Materiales Seleccionados"));
        splitPane.setDividerLocation(300);
        splitPane.setBackground(BACKGROUND_COLOR);

        // Panel inferior
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(BACKGROUND_COLOR);
        JButton btnAgregar = createModernButton("Agregar");
        btnAgregar.addActionListener(e -> agregarMaterialSeleccionado());
        bottomPanel.add(btnAgregar, BorderLayout.WEST);

        lblTotal = new JLabel("Total: $0.00");
        lblTotal.setFont(HEADER_FONT);
        bottomPanel.add(lblTotal, BorderLayout.EAST);

        materialesPanel.add(searchPanel, BorderLayout.NORTH);
        materialesPanel.add(splitPane, BorderLayout.CENTER);
        materialesPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    private JTextField createModernTextField(String placeholder) {
        JTextField field = new JTextField(20);
        field.setFont(LABEL_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return field;
    }

    private JTextArea createModernTextArea(String placeholder) {
        JTextArea area = new JTextArea(5, 20);
        area.setFont(LABEL_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return area;
    }

    private JDateChooser createModernDateChooser() {
        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setFont(LABEL_FONT);
        dateChooser.setPreferredSize(new Dimension(200, 30));
        return dateChooser;
    }

    private JButton createModernButton(String text) {
        JButton button = new JButton(text);
        button.setFont(LABEL_FONT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(new Color(240, 240, 240));
        button.setPreferredSize(new Dimension(120, 35));
        return button;
    }

    private JTable createModernTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(LABEL_FONT);
        table.getTableHeader().setFont(HEADER_FONT);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230));
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        table.getTableHeader().setForeground(ACCENT_COLOR);
        return table;
    }

    private JPanel createTablePanel(JTable table, String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFormField(String labelText, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);

        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (field instanceof JTextField) {
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        }

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);

        return panel;
    }

    private void setupSearchListener() {
        txtBusquedaMaterial.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarMateriales();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarMateriales();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarMateriales();
            }
        });
    }

    private void cargarMateriales() {
        try {
            List<Material> materiales = materialDAO.getAll();
            modeloMateriales.setRowCount(0);
            materialIdMap.clear();
            int row = 0;
            for (Material material : materiales) {
                modeloMateriales.addRow(new Object[] {
                        material.getNombreMaterial(),
                        material.getDescripcion(),
                        material.getCantidadStock(),
                        material.getPrecioUnidad(),
                        material.getMedida()
                });
                materialIdMap.put(row, material.getIdMaterial());
                row++;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar materiales: " + e.getMessage());
        }
    }

    private void filtrarMateriales() {
        String texto = txtBusquedaMaterial.getText().toLowerCase();
        if (texto.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            // Crear un filtro que busque en la columna de nombre y descripción
            sorter.setRowFilter(RowFilter.orFilter(Arrays.asList(
                    RowFilter.regexFilter("(?i)" + texto, 0), // Columna nombre
                    RowFilter.regexFilter("(?i)" + texto, 1) // Columna descripción
            )));
        }
    }

    private void agregarMaterialSeleccionado() {
        int selectedRow = tablaMateriales.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un material");
            return;
        }

        // Convertir el índice de la vista al índice del modelo
        int modelRow = tablaMateriales.convertRowIndexToModel(selectedRow);

        String cantidad = JOptionPane.showInputDialog(this, "Ingrese la cantidad:");
        if (cantidad != null && !cantidad.isEmpty()) {
            try {
                int cantidadInt = Integer.parseInt(cantidad);
                int stock = (int) modeloMateriales.getValueAt(modelRow, 2);

                if (cantidadInt > stock) {
                    JOptionPane.showMessageDialog(this, "No hay suficiente stock disponible");
                    return;
                }

                Object[] rowData = {
                        modeloMateriales.getValueAt(modelRow, 0), // Nombre
                        cantidadInt,
                        modeloMateriales.getValueAt(modelRow, 3), // Precio
                        cantidadInt * (double) modeloMateriales.getValueAt(modelRow, 3)
                };
                modeloMaterialesSeleccionados.addRow(rowData);
                actualizarTotal();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Por favor, ingrese un número válido");
            }
        }
    }

    private void actualizarTotal() {
        double total = 0;
        for (int i = 0; i < modeloMaterialesSeleccionados.getRowCount(); i++) {
            total += (double) modeloMaterialesSeleccionados.getValueAt(i, 3);
        }
        total *= (1 + PORCENTAJE_GANANCIA);
        totalProyecto = total;
        lblTotal.setText(String.format("Total: $" + total));
    }

    private void guardarOrden() {
        try {
            if (!validarCampos()) {
                return;
            }

            // Guardar cliente con ID autogenerado
            Cliente cliente = new Cliente();
            cliente.setIdCliente(generarIdCliente());
            cliente.setNombre(txtNombre.getText());
            cliente.setApellido(txtApellido.getText());
            cliente.setDireccion(txtDireccion.getText());
            cliente.setTelefono(txtTelefono.getText());
            cliente.setEmail(txtEmail.getText());
            clienteDAO.create(cliente);

            // Guardar proyecto
            Proyecto proyecto = new Proyecto();
            proyecto.setIdProyecto(generarIdProyecto());
            proyecto.setNombreProyecto(txtNombreProyecto.getText());
            proyecto.setDescripcion(txtDescripcion.getText());
            proyecto.setFechaInicio(new Date());
            proyecto.setFechaFinEstimada(fechaEstimadaChooser.getDate());
            proyecto.setEstado("Activo");
            proyecto.setIdCliente(cliente.getIdCliente());
            proyecto.setTotal(totalProyecto.doubleValue());
            proyectoDAO.create(proyecto);

            // Guardar detalles del proyecto
            for (int i = 0; i < modeloMaterialesSeleccionados.getRowCount(); i++) {
                String nombreMaterial = (String) modeloMaterialesSeleccionados.getValueAt(i, 0);
                int idMaterial = obtenerIdMaterialPorNombre(nombreMaterial);

                DetalleProyecto detalle = new DetalleProyecto();
                detalle.setIdDetalleProyecto(generarIdDetalle());
                detalle.setIdProyecto(proyecto.getIdProyecto());
                detalle.setIdMaterial(idMaterial);
                detalle.setCantidadUtilizada((int) modeloMaterialesSeleccionados.getValueAt(i, 1));
                detalle.setHorasTrabajadas(0.0);
                detalleProyectoDAO.create(detalle);
            }

            // Guardar pago
            Pago pago = new Pago();
            pago.setIdPago(generarIdPago());
            pago.setFechaPago(new Date());
            pago.setMonto(totalProyecto);
            pago.setIdProyecto(proyecto.getIdProyecto());
            pagoDAO.create(pago);

            JOptionPane.showMessageDialog(this, "Orden guardada exitosamente");
            limpiarCampos();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar la orden: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private int generarIdCliente() throws SQLException {
        List<Cliente> clientes = clienteDAO.getAll();
        if (clientes.isEmpty()) {
            return 1;
        }
        return clientes.stream()
                .mapToInt(Cliente::getIdCliente)
                .max()
                .getAsInt() + 1;
    }

    private int generarIdProyecto() throws SQLException {
        List<Proyecto> proyectos = proyectoDAO.getAll();
        if (proyectos.isEmpty()) {
            return 1;
        }
        return proyectos.stream()
                .mapToInt(Proyecto::getIdProyecto)
                .max()
                .getAsInt() + 1;
    }

    private int generarIdDetalle() throws SQLException {
        List<DetalleProyecto> detalles = detalleProyectoDAO.getAll();
        if (detalles.isEmpty()) {
            return 1;
        }
        return detalles.stream()
                .mapToInt(DetalleProyecto::getIdDetalleProyecto)
                .max()
                .getAsInt() + 1;
    }

    private int generarIdPago() throws SQLException {
        List<Pago> pagos = pagoDAO.getAll();
        if (pagos.isEmpty()) {
            return 1;
        }
        return pagos.stream()
                .mapToInt(Pago::getIdPago)
                .max()
                .getAsInt() + 1;
    }

    private int obtenerIdMaterialPorNombre(String nombreMaterial) throws SQLException {
        List<Material> materiales = materialDAO.getAll();
        for (Material material : materiales) {
            if (material.getNombreMaterial().equals(nombreMaterial)) {
                return material.getIdMaterial();
            }
        }
        throw new SQLException("Material no encontrado: " + nombreMaterial);
    }

    private boolean validarCampos() {
        if (txtNombre.getText().isEmpty() || txtApellido.getText().isEmpty() ||
                txtDireccion.getText().isEmpty() || txtTelefono.getText().isEmpty() ||
                txtEmail.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos del cliente");
            return false;
        }

        if (txtNombreProyecto.getText().isEmpty() || txtDescripcion.getText().isEmpty() ||
                fechaEstimadaChooser.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos del proyecto");
            return false;
        }

        if (modeloMaterialesSeleccionados.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar al menos un material");
            return false;
        }

        return true;
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtApellido.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");

        txtNombreProyecto.setText("");
        txtDescripcion.setText("");
        fechaEstimadaChooser.setDate(null);

        modeloMaterialesSeleccionados.setRowCount(0);
        actualizarTotal();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            OrdenCarpinteriaDialog dialog = new OrdenCarpinteriaDialog(null);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setVisible(true);
        });
    }
}