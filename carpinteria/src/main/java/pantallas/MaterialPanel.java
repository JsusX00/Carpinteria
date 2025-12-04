package pantallas;

import dao.DatabaseConnection;
import dao.GastoDAO;
import dao.MaterialDAO;
import model.Gasto;
import model.Material;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class MaterialPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private MaterialDAO materialDAO;
    private Connection connection;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> sorter;

    public MaterialPanel() {
        materialDAO = new MaterialDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);

        // Title Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        JLabel titleLabel = new JLabel("Inventario");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        JLabel subtitleLabel = new JLabel("Gestiona tu inventario de materiales y productos");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Search and Add Panel
        JPanel searchAddPanel = new JPanel(new BorderLayout(10, 0));
        searchAddPanel.setBackground(Color.WHITE);

        // Search Panel with icon
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(Color.WHITE);
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(300, 35));
        searchPanel.add(searchField, BorderLayout.CENTER);

        // Add Button
        JButton addButton = createStyledButton("Añadir producto");
        addButton.setBackground(new Color(33, 33, 33));
        addButton.setForeground(Color.WHITE);

        JButton restockButton = createStyledButton("Reabastecer");
        restockButton.setBackground(new Color(33, 33, 33));
        restockButton.setForeground(Color.WHITE);

        searchAddPanel.add(searchPanel, BorderLayout.WEST);
        searchAddPanel.add(addButton, BorderLayout.EAST);

        searchAddPanel.add(restockButton, BorderLayout.CENTER);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(searchAddPanel, BorderLayout.EAST);

        // Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // Create table
        tableModel = new DefaultTableModel(
                new String[] { "ID", "Nombre", "Descripción", "Stock", "Precio", "Acciones" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Only actions column is editable
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(50);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 10));

        // Custom header renderer
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setBackground(Color.WHITE);
                label.setForeground(Color.GRAY);
                label.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
                return label;
            }
        });

        // Set action column renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new ActionButtonRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new ActionButtonEditor(new JCheckBox(), this));

        // Add components
        add(headerPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Add button action
        addButton.addActionListener(e -> addMaterial());
        restockButton.addActionListener(e -> restockMaterial());

        loadTableData();

        // Configure sorter for real-time search
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Add listener for real-time search
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                search();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                search();
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                search();
            }

            private void search() {
                String text = searchField.getText();
                if (text.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        // Add listener to reload data when panel is shown
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                loadTableData();
            }
        });
    }

    private void loadTableData() {
        try {
            tableModel.setRowCount(0);
            List<Material> materiales = materialDAO.getAll();
            for (Material material : materiales) {
                tableModel.addRow(new Object[] {
                        material.getIdMaterial(),
                        material.getNombreMaterial(),
                        material.getDescripcion(),
                        material.getCantidadStock() + " " + material.getMedida(),
                        "$" + material.getPrecioUnidad(),
                        "actions"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e.getMessage());
        }
    }

    private void addMaterial() {
        try {
            // Obtener todos los materiales para calcular el nuevo ID
            List<Material> materiales = materialDAO.getAll();
            int nuevoId = materiales.size() + 1;

            // Crear nuevo material con el ID calculado
            Material material = new Material();
            material.setIdMaterial(nuevoId);
            material.setNombreMaterial(JOptionPane.showInputDialog(this, "Nombre del Material:"));
            material.setDescripcion(JOptionPane.showInputDialog(this, "Descripción:"));
            material.setCantidadStock(Integer.parseInt(JOptionPane.showInputDialog(this, "Cantidad en Stock:")));
            material.setPrecioUnidad(Double.valueOf(JOptionPane.showInputDialog(this, "Precio por Unidad:")));

            // Selector de unidad de medida
            String[] unidades = { "Kg", "Litro", "Metro" };
            String medida = (String) JOptionPane.showInputDialog(this, "Unidad de Medida:",
                    "Seleccionar unidad de medida",
                    JOptionPane.QUESTION_MESSAGE, null, unidades, unidades[0]);
            material.setMedida(medida);

            materialDAO.create(material);
            loadTableData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al añadir material: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error: Por favor ingrese valores numéricos válidos", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void updateMaterial() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un material para actualizar.", "Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idMaterial = (int) tableModel.getValueAt(selectedRow, 0);
            String currentNombre = (String) tableModel.getValueAt(selectedRow, 1);
            String currentDescripcion = (String) tableModel.getValueAt(selectedRow, 2);
            String currentStock = (String) tableModel.getValueAt(selectedRow, 3);
            String currentPrecio = ((String) tableModel.getValueAt(selectedRow, 4)).replace("$", "");

            Material material = new Material();
            material.setIdMaterial(idMaterial);

            String newNombre = JOptionPane.showInputDialog(this, "Nombre del Material:", currentNombre);
            if (newNombre == null)
                return; // Usuario canceló
            material.setNombreMaterial(newNombre);

            String newDescripcion = JOptionPane.showInputDialog(this, "Descripción:", currentDescripcion);
            if (newDescripcion == null)
                return;
            material.setDescripcion(newDescripcion);

            String stockStr = JOptionPane.showInputDialog(this, "Cantidad en Stock:", currentStock);
            if (stockStr == null)
                return;
            material.setCantidadStock(Integer.parseInt(stockStr.split(" ")[0])); // Extraer solo el número

            String precioStr = JOptionPane.showInputDialog(this, "Precio por Unidad:", currentPrecio);
            if (precioStr == null)
                return;
            material.setPrecioUnidad(Double.parseDouble(precioStr));

            // Selector de unidad de medida
            String[] unidades = { "Kg", "Litro", "Metro" };
            String newMedida = (String) JOptionPane.showInputDialog(this, "Unidad de Medida:",
                    "Seleccionar unidad de medida",
                    JOptionPane.QUESTION_MESSAGE, null, unidades, currentStock.split(" ")[1]); // Extraer solo la unidad
            if (newMedida == null)
                return;
            material.setMedida(newMedida);

            materialDAO.update(material);
            loadTableData();
            JOptionPane.showMessageDialog(this, "Material actualizado exitosamente", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar material: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error: Por favor ingrese valores numéricos válidos", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void deleteMaterial() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un material para eliminar.", "Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idMaterial = (int) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de que deseas eliminar este material? Se eliminarán las dependencias.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Primero, eliminar los detalles del proyecto asociados
                String deleteDetallesSQL = "DELETE FROM detalle_proyecto WHERE id_material = ?";
                connection = DatabaseConnection.getConnection();
                PreparedStatement deleteDetallesStmt = connection.prepareStatement(deleteDetallesSQL);
                deleteDetallesStmt.setInt(1, idMaterial);
                deleteDetallesStmt.executeUpdate();

                // Luego, eliminar el material
                materialDAO.delete(idMaterial);
                loadTableData();

                JOptionPane.showMessageDialog(this, "Material y sus referencias eliminados exitosamente.", "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al eliminar material: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void restockMaterial() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un material para reabastecer.", "Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idMaterial = (int) tableModel.getValueAt(selectedRow, 0);
            String nombreMaterial = (String) tableModel.getValueAt(selectedRow, 1);
            double precioUnitario = Double
                    .parseDouble(((String) tableModel.getValueAt(selectedRow, 4)).replace("$", ""));

            // Solicitar cantidad a reabastecer
            String cantidadStr = JOptionPane.showInputDialog(this,
                    "Ingresa la cantidad a reabastecer para " + nombreMaterial + ":",
                    "Reabastecer",
                    JOptionPane.PLAIN_MESSAGE);

            if (cantidadStr == null || cantidadStr.trim().isEmpty()) {
                return; // Cancelado por el usuario
            }

            double cantidad = Double.parseDouble(cantidadStr);
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Calcular el costo total del reabastecimiento
            double costoTotal = cantidad * precioUnitario;

            // Registrar el gasto
            Gasto gasto = new Gasto();
            gasto.setFechaGasto(new java.sql.Date(System.currentTimeMillis()));
            gasto.setIdMaterial(idMaterial);
            gasto.setCantidad(cantidad);
            gasto.setCostoUnitario(precioUnitario);
            gasto.setCostoTotal(costoTotal);

            GastoDAO gastoDAO = new GastoDAO();
            gastoDAO.create(gasto);

            // Actualizar el stock en la tabla de materiales
            Material material = materialDAO.read(idMaterial);
            material.setCantidadStock(material.getCantidadStock() + (int) cantidad);
            materialDAO.update(material);

            // Recargar los datos de la tabla
            loadTableData();

            JOptionPane.showMessageDialog(this,
                    "Material reabastecido exitosamente.\nCantidad: " + cantidad +
                            "\nCosto Total: $" + costoTotal,
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al reabastecer material: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Por favor ingresa un valor numérico válido para la cantidad.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 35));
        return button;
    }

    // ============ CAMBIOS AQUÍ: Sin imágenes, solo texto ============
    class ActionButtonRenderer extends DefaultTableCellRenderer {
        private JPanel panel;
        private JButton updateButton;
        private JButton deleteButton;

        public ActionButtonRenderer() {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setBackground(Color.WHITE);

            // Botón Editar con texto en lugar de imagen
            updateButton = new JButton("✏️");
            updateButton.setFont(new Font("Arial", Font.PLAIN, 16));
            updateButton.setBorderPainted(false);
            updateButton.setContentAreaFilled(false);
            updateButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            updateButton.setToolTipText("Editar");

            // Botón Eliminar con texto en lugar de imagen
            deleteButton = new JButton("🗑️");
            deleteButton.setFont(new Font("Arial", Font.PLAIN, 16));
            deleteButton.setBorderPainted(false);
            deleteButton.setContentAreaFilled(false);
            deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            deleteButton.setToolTipText("Eliminar");

            panel.add(updateButton);
            panel.add(deleteButton);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            return panel;
        }
    }

    class ActionButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton updateButton;
        private JButton deleteButton;
        private MaterialPanel materialPanel;
        private String currentAction = "";
        protected boolean isPushed;
        private int row;
        private JTable table;

        public ActionButtonEditor(JCheckBox checkBox, MaterialPanel materialPanel) {
            super(checkBox);
            this.materialPanel = materialPanel;

            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setBackground(Color.WHITE);

            // Botón Editar con texto en lugar de imagen
            updateButton = new JButton("✏️");
            updateButton.setFont(new Font("Arial", Font.PLAIN, 16));
            updateButton.setBorderPainted(false);
            updateButton.setContentAreaFilled(false);
            updateButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            updateButton.setToolTipText("Editar");
            updateButton.addActionListener(e -> {
                isPushed = true;
                SwingUtilities.invokeLater(() -> {
                    materialPanel.updateMaterial();
                    fireEditingCanceled();
                });
            });

            // Botón Eliminar con texto en lugar de imagen
            deleteButton = new JButton("🗑️");
            deleteButton.setFont(new Font("Arial", Font.PLAIN, 16));
            deleteButton.setBorderPainted(false);
            deleteButton.setContentAreaFilled(false);
            deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            deleteButton.setToolTipText("Eliminar");
            deleteButton.addActionListener(e -> {
                isPushed = true;
                SwingUtilities.invokeLater(() -> {
                    materialPanel.deleteMaterial();
                    fireEditingCanceled();
                });
            });

            panel.add(updateButton);
            panel.add(deleteButton);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            this.table = table;
            this.row = row;
            isPushed = false;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return currentAction;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        @Override
        protected void fireEditingStopped() {
            // No necesitamos hacer nada aquí
        }

        @Override
        protected void fireEditingCanceled() {
            super.fireEditingCanceled();
        }
    }
}