package com.proyecto;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

import javax.swing.border.*;

import model.Material;
import model.Proyecto;
import dao.MaterialDAO;
import dao.ProyectoDAO;
import pantallas.*;
import resources.Figtree;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import resources.Figtree;

public class AdministradorCarpinteria extends JFrame {
    // Componentes principales
    private JPanel panelLateral;
    private JPanel panelPrincipal;
    private JPanel panelContenido;
    private JPanel panelCard; // Panel para manejar los distintos "pantallas"
    private MaterialPanel materialPanel; // Panel de inventario
    private OrdenesPanel ordenesPanel;
    private FinanzasPanel finanzasPanel;
    // CardLayout para cambiar entre paneles
    private CardLayout cardLayout;

    // diseño

    // Constructor
    public AdministradorCarpinteria() throws SQLException {
        setTitle("Administrador de Carpintería");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Inicializar paneles
        crearPanelLateral();
        crearPanelPrincipal();
        crearPanelCard();

        // Agregar paneles al marco
        add(panelLateral, BorderLayout.WEST);
        add(panelCard, BorderLayout.CENTER);

        setLocationRelativeTo(null);
    }

    private void crearPanelLateral() {
        panelLateral = new JPanel();
        panelLateral.setPreferredSize(new Dimension(200, getHeight()));
        panelLateral.setBackground(new Color(245, 245, 245));
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));

        // Título del panel lateral
        JLabel etiquetaTitulo = new JLabel("Carpinteria Cesar");
        etiquetaTitulo.setFont(new Font("Rockwell", Font.BOLD, 20));
        etiquetaTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        etiquetaTitulo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Botones de navegación
        JButton[] botonesNavegacion = {
                crearBotonNavegacion("Tablero Principal", "🏠", "principal"),
                crearBotonNavegacion("Órdenes", "📋", "ordenes"),
                crearBotonNavegacion("Inventario", "📦", "inventario"),
                crearBotonNavegacion("Finanzas", "💰", "finanzas"),
        };

        panelLateral.add(etiquetaTitulo);

        // Agregar botones al panel
        for (JButton boton : botonesNavegacion) {
            panelLateral.add(boton);
            panelLateral.add(Box.createRigidArea(new Dimension(0, 10)));
        }
    }

    private JButton crearBotonNavegacion(String texto, String icono, String panelName) {
        JButton boton = new JButton(icono + " " + texto);
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setMaximumSize(new Dimension(180, 40));
        boton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setBackground(new Color(0, 0, 0));
        boton.setForeground(new Color(255, 255, 255));
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setMargin(new Insets(0, 10, 0, 0)); // Ajusta el valor '10' para definir el margen izquierdo.

        boton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(new Color(255, 255, 255));
                boton.setForeground(new Color(0, 0, 0));
            }

            public void mouseExited(MouseEvent e) {
                boton.setBackground(new Color(0, 0, 0));
                boton.setForeground(new Color(255, 255, 255));

            }
        });

        // Acción para cambiar de panel al hacer clic en el botón
        boton.addActionListener(e -> cardLayout.show(panelCard, panelName));

        return boton;
    }

    private void crearPanelCard() throws SQLException {
        panelCard = new JPanel();
        cardLayout = new CardLayout();
        panelCard.setLayout(cardLayout);

        // Crear e inicializar el panel de inventario
        materialPanel = new MaterialPanel();
        ordenesPanel = new OrdenesPanel();
        finanzasPanel = new FinanzasPanel();

        // Añadir paneles al panel de CardLayout
        panelCard.add(panelPrincipal, "principal");
        panelCard.add(materialPanel, "inventario");
        panelCard.add(ordenesPanel, "ordenes");
        panelCard.add(finanzasPanel, "finanzas");

        // Mostrar el panel principal por defecto
        cardLayout.show(panelCard, "principal");
    }

    private void crearPanelPrincipal() throws SQLException {
        panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout());
        panelPrincipal.setBackground(Color.WHITE);

        // Panel superior con título
        JPanel panelEncabezado = new JPanel();
        panelEncabezado.setLayout(new FlowLayout(FlowLayout.LEFT));
        panelEncabezado.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel etiquetaEncabezado = new JLabel("Tablero Principal");
        etiquetaEncabezado.setFont(Figtree.getCustomFont(Font.BOLD, 24));
        panelEncabezado.add(etiquetaEncabezado);

        // Panel de contenido con cuadrícula de tarjetas
        panelContenido = new JPanel(new GridLayout(2, 2, 20, 20));
        panelContenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Crear tarjetas de información
        crearTarjetaOrdenesRecientes();
        crearTarjetaEstadisticasOrdenes();
        crearTarjetaMaterialesBajoStock();
        panelPrincipal.add(panelEncabezado, BorderLayout.NORTH);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);
    }

    private void crearTarjetaOrdenesRecientes() throws SQLException {
        JPanel tarjeta = crearTarjeta("Órdenes Recientes del Mes");

        JPanel listaOrdenes = new JPanel();
        listaOrdenes.setLayout(new BoxLayout(listaOrdenes, BoxLayout.Y_AXIS));

        // Obtener todos los proyectos
        List<Proyecto> proyectos = ProyectoDAO.getAll();

        // Obtener el mes y año actual
        Calendar calendario = Calendar.getInstance();
        int mesActual = calendario.get(Calendar.MONTH) + 1; // Calendar.MONTH va de 0-11
        int añoActual = calendario.get(Calendar.YEAR);

        // Filtrar y ordenar proyectos del mes actual
        List<Proyecto> ordenesDelMes = proyectos.stream()
                .filter(proyecto -> {
                    Calendar fechaProyecto = Calendar.getInstance();
                    fechaProyecto.setTime(proyecto.getFechaInicio());
                    return fechaProyecto.get(Calendar.MONTH) + 1 == mesActual &&
                            fechaProyecto.get(Calendar.YEAR) == añoActual;
                })
                .sorted((p1, p2) -> p2.getFechaInicio().compareTo(p1.getFechaInicio())) // Ordenar por fecha más
                                                                                        // reciente
                .limit(5) // Limitar a los 5 más recientes
                .collect(Collectors.toList());

        if (ordenesDelMes.isEmpty()) {
            JLabel sinOrdenes = new JLabel("No hay órdenes este mes");
            sinOrdenes.setFont(Figtree.getCustomFont(Font.PLAIN, 16));
            sinOrdenes.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
            listaOrdenes.add(sinOrdenes);
        } else {
            // Crear etiqueta para cada orden
            for (Proyecto proyecto : ordenesDelMes) {
                // Formatear la fecha a un string legible
                SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
                String fechaStr = formatoFecha.format(proyecto.getFechaInicio());

                // Crear el texto de la orden con el formato deseado
                String textoOrden = String.format("%s - %s (%s)",
                        proyecto.getNombreProyecto(),
                        proyecto.getEstado(),
                        fechaStr);

                JLabel etiquetaOrden = new JLabel(textoOrden);
                etiquetaOrden.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

                // Asignar color según el estado
                switch (proyecto.getEstado()) {
                    case "En curso":
                        etiquetaOrden.setForeground(new Color(0, 128, 0)); // Verde
                        break;
                    case "Finalizado":
                        etiquetaOrden.setForeground(new Color(0, 0, 255)); // Azul
                        break;
                    case "Cancelado":
                        etiquetaOrden.setForeground(new Color(255, 0, 0)); // Rojo
                        break;
                }

                listaOrdenes.add(etiquetaOrden);
            }
        }

        // Agregar un scroll pane en caso de que haya muchas órdenes
        JScrollPane scrollPane = new JScrollPane(listaOrdenes);
        scrollPane.setPreferredSize(new Dimension(300, 200));
        scrollPane.setBorder(null);

        tarjeta.add(scrollPane);
        panelContenido.add(tarjeta);
    }

    private void crearTarjetaEstadisticasOrdenes() throws SQLException {
        JPanel tarjeta = crearTarjeta("Estadísticas de Órdenes");

        JPanel panelEstadisticas = new JPanel(new GridLayout(4, 2, 10, 5));
        panelEstadisticas.setOpaque(false);

        // Obtener todos los proyectos
        List<Proyecto> proyectos = ProyectoDAO.getAll();

        // Contadores para cada estado
        int totalProyectos = proyectos.size();
        int proyectosEnCurso = 0;
        int proyectosFinalizados = 0;
        int proyectosCancelados = 0;

        for (Proyecto proyecto : proyectos) {
            switch (proyecto.getEstado()) {
                case "En curso":
                    proyectosEnCurso++;
                    break;
                case "Finalizado":
                    proyectosFinalizados++;
                    break;
                case "Cancelado":
                    proyectosCancelados++;
                    break;
            }
        }

        // Etiquetas de estadística
        JLabel totalLabel = new JLabel("Total de órdenes:");
        totalLabel.setFont(Figtree.getCustomFont(Font.BOLD, 16));
        JLabel totalValue = new JLabel(String.valueOf(totalProyectos));
        totalValue.setFont(Figtree.getCustomFont(Font.PLAIN, 16));
        JLabel enCursoLabel = new JLabel("Órdenes en curso:");
        enCursoLabel.setFont(Figtree.getCustomFont(Font.BOLD, 16));
        JLabel enCursoValue = new JLabel(String.valueOf(proyectosEnCurso));
        enCursoValue.setFont(Figtree.getCustomFont(Font.PLAIN, 16));
        JLabel finalizadoLabel = new JLabel("Órdenes finalizadas:");
        finalizadoLabel.setFont(Figtree.getCustomFont(Font.BOLD, 16));
        JLabel finalizadoValue = new JLabel(String.valueOf(proyectosFinalizados));
        finalizadoValue.setFont(Figtree.getCustomFont(Font.PLAIN, 16));
        JLabel canceladoLabel = new JLabel("Órdenes canceladas:");
        canceladoLabel.setFont(Figtree.getCustomFont(Font.BOLD, 16));
        JLabel canceladoValue = new JLabel(String.valueOf(proyectosCancelados));
        canceladoValue.setFont(Figtree.getCustomFont(Font.PLAIN, 16));

        // Agregar a panel de estadísticas
        panelEstadisticas.add(totalLabel);
        panelEstadisticas.add(totalValue);
        panelEstadisticas.add(enCursoLabel);
        panelEstadisticas.add(enCursoValue);
        panelEstadisticas.add(finalizadoLabel);
        panelEstadisticas.add(finalizadoValue);
        panelEstadisticas.add(canceladoLabel);
        panelEstadisticas.add(canceladoValue);

        tarjeta.add(panelEstadisticas);
        panelContenido.add(tarjeta);
    }

    private void crearTarjetaMaterialesBajoStock() throws SQLException {
        JPanel tarjeta = crearTarjeta("Materiales con Bajo Stock");

        JPanel listaMateriales = new JPanel();
        listaMateriales.setLayout(new BoxLayout(listaMateriales, BoxLayout.Y_AXIS));

        // Obtener todos los materiales
        List<Material> materiales = new MaterialDAO().getAll();

        // Filtrar materiales con cantidad menor a 20
        List<Material> materialesBajoStock = materiales.stream()
                .filter(material -> material.getCantidadStock() < 20)
                .collect(Collectors.toList());

        if (materialesBajoStock.isEmpty()) {
            JLabel sinMateriales = new JLabel("Todos los materiales tienen stock suficiente");
            sinMateriales.setFont(Figtree.getCustomFont(Font.PLAIN, 16));
            sinMateriales.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
            listaMateriales.add(sinMateriales);
        } else {
            // Crear etiqueta para cada material con bajo stock
            for (Material material : materialesBajoStock) {
                String textoMaterial = String.format("%s - %d en stock",
                        material.getNombreMaterial(),
                        material.getCantidadStock());

                JLabel etiquetaMaterial = new JLabel(textoMaterial);
                etiquetaMaterial.setFont(Figtree.getCustomFont(Font.PLAIN, 16));
                etiquetaMaterial.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
                etiquetaMaterial.setForeground(new Color(255, 0, 0)); // Color rojo para indicar bajo stock

                listaMateriales.add(etiquetaMaterial);
            }
        }

        // Agregar un scroll pane en caso de que haya muchos materiales
        JScrollPane scrollPane = new JScrollPane(listaMateriales);
        scrollPane.setPreferredSize(new Dimension(300, 200));
        scrollPane.setBorder(null);

        tarjeta.add(scrollPane);
        panelContenido.add(tarjeta);
    }

    private JPanel crearTarjeta(String titulo) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BorderLayout());
        tarjeta.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        tarjeta.setBackground(Color.WHITE);

        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setFont(Figtree.getCustomFont(Font.BOLD, 20));
        tarjeta.add(etiquetaTitulo, BorderLayout.NORTH);

        return tarjeta;
    }

    // Método principal
    public static void main(String[] args) {

        try {
            SwingUtilities.invokeLater(() -> {
                try {
                    AdministradorCarpinteria ventana = new AdministradorCarpinteria();
                    ventana.setVisible(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
