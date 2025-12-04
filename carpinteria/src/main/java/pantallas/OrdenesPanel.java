package pantallas;

import javax.swing.*;
import dao.ProyectoDAO;
import dao.DetalleProyectoDAO;
import dao.MaterialDAO;
import dao.ClienteDAO;
import model.Proyecto;
import model.DetalleProyecto;
import model.Material;
import model.Cliente;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

public class OrdenesPanel extends JPanel {

    private ProyectoDAO proyectoDAO;
    private DetalleProyectoDAO detalleProyectoDAO;
    private MaterialDAO materialDAO;
    private ClienteDAO clienteDAO;

    public OrdenesPanel() {
        proyectoDAO = new ProyectoDAO();
        detalleProyectoDAO = new DetalleProyectoDAO();
        materialDAO = new MaterialDAO();
        clienteDAO = new ClienteDAO();
        setLayout(new BorderLayout());

        // Panel superior con título y botón de nueva orden
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Órdenes de Carpintería");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Botón de nueva orden
        JButton newOrderButton = new JButton("Nueva Orden");
        newOrderButton.setBackground(Color.BLACK);
        newOrderButton.setForeground(Color.WHITE);
        newOrderButton.setFocusPainted(false);
        newOrderButton.setPreferredSize(new Dimension(120, 35));
        newOrderButton.addActionListener(e -> {
            OrdenCarpinteriaDialog dialog = new OrdenCarpinteriaDialog(this);
            dialog.setVisible(true);
        });

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(newOrderButton, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try {
            List<Proyecto> proyectos = proyectoDAO.getAll();
            for (Proyecto proyecto : proyectos) {
                cardPanel.add(createOrderCard(proyecto));
                cardPanel.add(Box.createVerticalStrut(15));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(cardPanel);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createOrderCard(Proyecto proyecto) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel clientNameLabel = new JLabel(proyecto.getNombreProyecto());
        clientNameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        card.add(clientNameLabel, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        bodyPanel.add(new JLabel("Estado: " + proyecto.getEstado(), JLabel.LEFT));
        bodyPanel.add(new JLabel("Fecha de inicio: " + proyecto.getFechaInicio(), JLabel.LEFT));
        bodyPanel.add(new JLabel("Monto total: $" + proyecto.getTotal(), JLabel.LEFT));

        for (Component component : bodyPanel.getComponents()) {
            ((JLabel) component).setFont(new Font("Arial", Font.PLAIN, 16));
        }

        card.add(bodyPanel, BorderLayout.CENTER);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // Botón para ver detalles
        JButton detailsButton = new JButton("Ver detalles");
        detailsButton.setBackground(Color.BLACK);
        detailsButton.setForeground(Color.WHITE);
        detailsButton.setFocusPainted(false);
        detailsButton.setPreferredSize(new Dimension(120, 35));
        detailsButton.addActionListener(e -> showOrderDetails(proyecto));
        buttonPanel.add(detailsButton);

        // Solo mostrar botones de completar o cancelar si el estado es "En Curso"
        if ("En Curso".equalsIgnoreCase(proyecto.getEstado())) {
            // Botón para completar orden
            JButton completeOrderButton = new JButton("Completar Orden");
            completeOrderButton.setBackground(new Color(0, 128, 0)); // Verde
            completeOrderButton.setForeground(Color.WHITE);
            completeOrderButton.setFocusPainted(false);
            completeOrderButton.setPreferredSize(new Dimension(150, 35));
            completeOrderButton.addActionListener(e -> completeOrder(proyecto));
            buttonPanel.add(completeOrderButton);

            // Botón para cancelar orden
            JButton cancelOrderButton = new JButton("Cancelar Orden");
            cancelOrderButton.setBackground(Color.RED);
            cancelOrderButton.setForeground(Color.WHITE);
            cancelOrderButton.setFocusPainted(false);
            cancelOrderButton.setPreferredSize(new Dimension(150, 35));
            cancelOrderButton.addActionListener(e -> cancelOrder(proyecto));
            buttonPanel.add(cancelOrderButton);
        }

        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    // Método para completar una orden
    private void completeOrder(Proyecto proyecto) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que deseas completar esta orden? Los materiales utilizados se descontarán del inventario.",
                "Completar Orden",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                List<DetalleProyecto> detalles = detalleProyectoDAO.getDetallesByProyecto(proyecto.getIdProyecto());

                for (DetalleProyecto detalle : detalles) {
                    Material material = materialDAO.read(detalle.getIdMaterial());
                    int nuevaCantidad = material.getCantidadStock() - detalle.getCantidadUtilizada();

                    if (nuevaCantidad < 0) {
                        JOptionPane.showMessageDialog(this,
                                "No hay suficiente cantidad de " + material.getNombreMaterial() +
                                        " para completar la orden.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    material.setCantidadStock(nuevaCantidad);
                    materialDAO.update(material);
                }

                proyecto.setEstado("Finalizado");
                proyectoDAO.update(proyecto);

                JOptionPane.showMessageDialog(this,
                        "La orden ha sido completada y los materiales descontados del inventario.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                reloadPanel();

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Método para cancelar una orden
    private void cancelOrder(Proyecto proyecto) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que deseas cancelar esta orden? Puedes descontar materiales manualmente si es necesario.",
                "Cancelar Orden",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                List<DetalleProyecto> detalles = detalleProyectoDAO.getDetallesByProyecto(proyecto.getIdProyecto());

                for (DetalleProyecto detalle : detalles) {
                    Material material = materialDAO.read(detalle.getIdMaterial());

                    String cantidadGastadaStr = JOptionPane.showInputDialog(
                            this,
                            "¿Cuántas unidades de " + material.getNombreMaterial() + " se gastaron?",
                            "0");

                    if (cantidadGastadaStr != null && !cantidadGastadaStr.isEmpty()) {
                        int cantidadGastada = Integer.parseInt(cantidadGastadaStr);

                        int nuevaCantidad = material.getCantidadStock() - cantidadGastada;

                        if (nuevaCantidad < 0) {
                            JOptionPane.showMessageDialog(this,
                                    "No puedes descontar más de la cantidad en inventario para "
                                            + material.getNombreMaterial(),
                                    "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        material.setCantidadStock(nuevaCantidad);
                        materialDAO.update(material);
                    }
                }

                proyecto.setEstado("Cancelado");
                proyectoDAO.update(proyecto);

                JOptionPane.showMessageDialog(this,
                        "La orden ha sido cancelada y los materiales se han actualizado.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                reloadPanel();

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Método para recargar el panel
    private void reloadPanel() {
        removeAll();
        revalidate();
        repaint();

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try {
            List<Proyecto> proyectos = proyectoDAO.getAll();
            for (Proyecto proyecto : proyectos) {
                cardPanel.add(createOrderCard(proyecto));
                cardPanel.add(Box.createVerticalStrut(15));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(cardPanel);
        add(scrollPane, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private void showOrderDetails(Proyecto proyecto) {
        JDialog dialog = new JDialog();
        dialog.setUndecorated(true);
        dialog.setTitle("Detalles de la Orden");
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        // Título
        JLabel titleLabel = new JLabel("Detalles de la Orden");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        try {
            Cliente cliente = clienteDAO.read(proyecto.getIdCliente());

            // Sección de información del cliente
            JLabel clienteHeader = new JLabel("Información del Cliente");
            clienteHeader.setFont(new Font("Arial", Font.BOLD, 14));
            clienteHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(clienteHeader);
            mainPanel.add(Box.createVerticalStrut(10));

            JPanel clientePanel = new JPanel(new GridLayout(3, 1, 5, 5));
            clientePanel.setBackground(Color.WHITE);
            clientePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            clientePanel.add(new JLabel("👤 " + cliente.getNombre() + " " + cliente.getApellido()));
            clientePanel.add(new JLabel("📞 " + cliente.getTelefono()));
            clientePanel.add(new JLabel("✉️ " + cliente.getEmail()));
            mainPanel.add(clientePanel);
            mainPanel.add(Box.createVerticalStrut(20));

            // Sección de detalles de la orden
            JLabel detallesHeader = new JLabel("Detalles de la Orden");
            detallesHeader.setFont(new Font("Arial", Font.BOLD, 14));
            detallesHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(detallesHeader);
            mainPanel.add(Box.createVerticalStrut(10));

            JPanel detallesPanel = new JPanel(new GridLayout(3, 2, 15, 5));
            detallesPanel.setBackground(Color.WHITE);
            detallesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel estadoLabel = new JLabel("Estado:");
            JLabel estadoValor = new JLabel(proyecto.getEstado());
            estadoValor.setBackground(Color.BLACK);
            estadoValor.setForeground(Color.WHITE);
            estadoValor.setOpaque(true);
            estadoValor.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));

            detallesPanel.add(new JLabel("Estado:"));
            detallesPanel.add(estadoValor);
            detallesPanel.add(new JLabel("Fecha de inicio:"));
            detallesPanel.add(new JLabel(proyecto.getFechaInicio().toString()));
            detallesPanel.add(new JLabel("Monto total:"));
            detallesPanel.add(new JLabel("$" + proyecto.getTotal()));
            mainPanel.add(detallesPanel);
            mainPanel.add(Box.createVerticalStrut(20));

            // Sección de materiales
            JLabel materialesHeader = new JLabel("Materiales Utilizados");
            materialesHeader.setFont(new Font("Arial", Font.BOLD, 14));
            materialesHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(materialesHeader);
            mainPanel.add(Box.createVerticalStrut(10));

            List<DetalleProyecto> detalles = detalleProyectoDAO.getDetallesByProyecto(proyecto.getIdProyecto());
            JPanel materialesPanel = new JPanel();
            materialesPanel.setLayout(new BoxLayout(materialesPanel, BoxLayout.Y_AXIS));
            materialesPanel.setBackground(Color.WHITE);

            for (DetalleProyecto detalle : detalles) {
                Material material = materialDAO.read(detalle.getIdMaterial());
                JPanel materialRow = new JPanel(new BorderLayout());
                materialRow.setBackground(Color.WHITE);
                materialRow.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
                materialRow.add(new JLabel(material.getNombreMaterial()), BorderLayout.WEST);
                materialRow.add(new JLabel(detalle.getCantidadUtilizada() + " " + material.getMedida()),
                        BorderLayout.EAST);
                materialRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                materialesPanel.add(materialRow);
            }

            JScrollPane materialesScroll = new JScrollPane(materialesPanel);
            materialesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            materialesScroll.setBorder(null);
            mainPanel.add(materialesScroll);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        JScrollPane mainScrollPane = new JScrollPane(mainPanel);
        mainScrollPane.setBorder(null);
        dialog.add(mainScrollPane, BorderLayout.CENTER);

        // Botón de cerrar
        JButton closeButton = new JButton("Cerrar");
        closeButton.setBackground(Color.WHITE);
        closeButton.setForeground(Color.BLACK);
        closeButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        closeButton.setFocusPainted(false);
        closeButton.setPreferredSize(new Dimension(100, 35));
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }
}