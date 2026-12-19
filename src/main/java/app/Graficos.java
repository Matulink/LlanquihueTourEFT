package app;

import data.GestorDatos;
import interfaces.Registrable;
import model.*;
import util.DatoDuplicadoException;
import util.DatoInvalidoException;
import util.RutInvalidoException;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Ventana principal de Llanquihue Tour.
 * Interfaz gráfica con paneles de registro apilados a la izquierda
 * y un visor de registros/reportes a la derecha.
 */
public class Graficos extends JFrame {

    private final GestorDatos gestor;

    // ===================== FORMULARIO PERSONAS =====================
    private final JComboBox<String> perTipo =
            new JComboBox<>(new String[]{"Cliente", "Guía", "Proveedor"});
    private final JTextField perNombre = new JTextField();
    private final JTextField perApellido = new JTextField();
    private final JTextField perRut = new JTextField();
    private final JTextField perCorreo = new JTextField();
    private final JTextField perTelefono = new JTextField();
    private final JTextField perCalle = new JTextField();
    private final JTextField perNum = new JTextField();
    private final JTextField perCiudad = new JTextField();
    private final JTextField perRegion = new JTextField();
    private final JLabel perExtraLabel = new JLabel("Origen:");
    private final JTextField perExtra = new JTextField();

    // ===================== SELECTOR DE SERVICIO =====================
    private final JComboBox<String> srvTipo =
            new JComboBox<>(new String[]{"Producto", "Paquete", "Reserva"});
    private final CardLayout srvCards = new CardLayout();
    private final JPanel srvFormPanel = new JPanel(srvCards);
    private final JButton srvGuardar = new JButton("Guardar Producto");

    // ===================== FORMULARIO PRODUCTO =====================
    private final JTextField prodNombre = new JTextField();
    private final JComboBox<String> prodTipo = new JComboBox<>(new String[]{
            "Excursión", "Tour Gastronómico", "Paseo Lacustre", "Ruta Cultural"});
    private final JTextField prodPrecio = new JTextField();
    private final JTextField prodDuracion = new JTextField();

    // ===================== FORMULARIO PAQUETE =====================
    private final JTextField paqNombre = new JTextField();
    private final JTextField paqFIni = new JTextField(LocalDate.now().toString());
    private final JTextField paqFFin = new JTextField(LocalDate.now().plusDays(3).toString());
    private final JList<Producto> paqProductos = new JList<>();

    // ===================== FORMULARIO RESERVA =====================
    private final JComboBox<Cliente> resCliente = new JComboBox<>();
    private final JComboBox<PaqueteTuristico> resPaquete = new JComboBox<>();
    private final JTextField resFecha = new JTextField(LocalDate.now().toString());
    private final JComboBox<String> resEstado =
            new JComboBox<>(new String[]{"Pendiente", "Confirmada", "Cancelada"});
    private final JComboBox<String> resPago = new JComboBox<>(new String[]{
            "Efectivo", "Tarjeta Débito", "Tarjeta Crédito", "Transferencia"});

    // ===================== PANEL DERECHO (REGISTROS) =====================
    private final JTextArea areaRegistros = new JTextArea();
    private final JTextField filtroField = new JTextField(12);
    private final JComboBox<String> delTipo = new JComboBox<>(new String[]{
            "Cliente", "Guía", "Proveedor", "Producto", "Paquete", "Reserva"});
    private final JTextField delDato = new JTextField(10);
    private final JLabel status = new JLabel("Listo");

    public Graficos() {
        gestor = new GestorDatos();

        setTitle("Llanquihue Tour - Gestión de Entidades");
        setSize(1280, 820);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel izquierdo con los bloques apilados
        JPanel izquierda = new JPanel();
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        izquierda.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        izquierda.add(crearBloquePersona());
        izquierda.add(Box.createVerticalStrut(8));
        izquierda.add(crearBloqueServicio());

        JScrollPane scrollIzq = new JScrollPane(izquierda);
        scrollIzq.setBorder(null);

        // Panel derecho: Registros Actuales
        JPanel derecha = crearPanelRegistros();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollIzq, derecha);
        split.setDividerLocation(430);
        split.setResizeWeight(0.34);

        add(split, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        inicializarDatos();
    }

    private void inicializarDatos() {
        configurarRenderers();
        actualizarCombosReserva();
        actualizarListaProductos();
        actualizarStatus();
        mostrarReporte();
    }

    /**
     * Construye un bloque de formulario con borde titulado, grilla de campos y botón inferior.
     */
    private JPanel crearBloque(String titulo, JPanel campos, JButton boton) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), titulo,
                TitledBorder.LEFT, TitledBorder.TOP));
        panel.add(campos, BorderLayout.CENTER);
        boton.setPreferredSize(new Dimension(100, 32));
        boton.setFont(boton.getFont().deriveFont(Font.BOLD));
        panel.add(boton, BorderLayout.SOUTH);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height + 200));
        return panel;
    }

    /**
     * Bloque para registrar Cliente, Guía o Proveedor.
     */
    private JPanel crearBloquePersona() {
        JPanel campos = new JPanel(new GridLayout(0, 2, 5, 4));
        campos.add(new JLabel("Tipo:"));
        campos.add(perTipo);
        campos.add(new JLabel("Nombre:"));
        campos.add(perNombre);
        campos.add(new JLabel("Apellido:"));
        campos.add(perApellido);
        campos.add(new JLabel("RUT:"));
        campos.add(perRut);
        campos.add(new JLabel("Correo:"));
        campos.add(perCorreo);
        campos.add(new JLabel("Teléfono:"));
        campos.add(perTelefono);
        campos.add(new JLabel("Calle:"));
        campos.add(perCalle);
        campos.add(new JLabel("Número:"));
        campos.add(perNum);
        campos.add(new JLabel("Ciudad:"));
        campos.add(perCiudad);
        campos.add(new JLabel("Región:"));
        campos.add(perRegion);
        campos.add(perExtraLabel);
        campos.add(perExtra);

        perTipo.addActionListener(e -> {
            String t = (String) perTipo.getSelectedItem();
            if ("Cliente".equals(t)) perExtraLabel.setText("Origen:");
            else if ("Guía".equals(t)) perExtraLabel.setText("Actividad:");
            else perExtraLabel.setText("Servicio:");
            perExtra.setText("");
        });

        JButton btnGuardar = new JButton("Guardar Persona");
        btnGuardar.addActionListener(e -> agregarPersona());

        return crearBloque("Registrar Persona (Cliente / Guía / Proveedor)", campos, btnGuardar);
    }

    /**
     * Bloque único para registrar Producto, Paquete o Reserva.
     * Usa un JComboBox (srvTipo) y un CardLayout para alternar los formularios,
     * igual que el bloque de Personas.
     */
    private JPanel crearBloqueServicio() {
        // Panel contenedor con selector arriba y formulario dinámico debajo
        JPanel contenedor = new JPanel(new BorderLayout(5, 5));

        // Selector de tipo de servicio
        JPanel selectorPanel = new JPanel(new GridLayout(1, 2, 5, 4));
        selectorPanel.add(new JLabel("Tipo:"));
        selectorPanel.add(srvTipo);
        contenedor.add(selectorPanel, BorderLayout.NORTH);

        // Formularios en CardLayout
        srvFormPanel.add(crearFormProducto(), "Producto");
        srvFormPanel.add(crearFormPaquete(), "Paquete");
        srvFormPanel.add(crearFormReserva(), "Reserva");
        contenedor.add(srvFormPanel, BorderLayout.CENTER);

        // Evento del combo: cambia la tarjeta y actualiza el texto del botón
        srvTipo.addActionListener(e -> {
            String t = (String) srvTipo.getSelectedItem();
            srvCards.show(srvFormPanel, t);
            srvGuardar.setText("Guardar " + t);
        });

        // Botón único que despacha según el tipo seleccionado
        srvGuardar.setPreferredSize(new Dimension(100, 32));
        srvGuardar.setFont(srvGuardar.getFont().deriveFont(Font.BOLD));
        srvGuardar.addActionListener(e -> agregarServicio());

        return crearBloque("Registrar Servicio Turístico (Producto / Paquete / Reserva)",
                contenedor, srvGuardar);
    }

    /**
     * Formulario (tarjeta) para Producto.
     */
    private JPanel crearFormProducto() {
        JPanel campos = new JPanel(new GridLayout(0, 2, 5, 4));
        campos.add(new JLabel("Nombre:"));
        campos.add(prodNombre);
        campos.add(new JLabel("Tipo:"));
        campos.add(prodTipo);
        campos.add(new JLabel("Precio ($):"));
        campos.add(prodPrecio);
        campos.add(new JLabel("Duración (h):"));
        campos.add(prodDuracion);
        return campos;
    }

    /**
     * Formulario (tarjeta) para Paquete.
     */
    private JPanel crearFormPaquete() {
        JPanel campos = new JPanel(new BorderLayout(5, 5));

        JPanel grilla = new JPanel(new GridLayout(0, 2, 5, 4));
        grilla.add(new JLabel("Nombre:"));
        grilla.add(paqNombre);
        grilla.add(new JLabel("Fecha Inicio:"));
        grilla.add(paqFIni);
        grilla.add(new JLabel("Fecha Fin:"));
        grilla.add(paqFFin);
        campos.add(grilla, BorderLayout.NORTH);

        JScrollPane scrollProd = new JScrollPane(paqProductos);
        scrollProd.setPreferredSize(new Dimension(200, 80));
        scrollProd.setBorder(BorderFactory.createTitledBorder("Productos (Ctrl+clic)"));
        campos.add(scrollProd, BorderLayout.CENTER);

        return campos;
    }

    /**
     * Formulario (tarjeta) para Reserva.
     */
    private JPanel crearFormReserva() {
        JPanel campos = new JPanel(new GridLayout(0, 2, 5, 4));
        campos.add(new JLabel("Cliente:"));
        campos.add(resCliente);
        campos.add(new JLabel("Paquete:"));
        campos.add(resPaquete);
        campos.add(new JLabel("Fecha (YYYY-MM-DD):"));
        campos.add(resFecha);
        campos.add(new JLabel("Estado:"));
        campos.add(resEstado);
        campos.add(new JLabel("Forma de pago:"));
        campos.add(resPago);
        return campos;
    }

    /**
     * Panel derecho con el área de Registros Actuales y botón de reporte.
     */
    private JPanel crearPanelRegistros() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Registros Actuales",
                TitledBorder.LEFT, TitledBorder.TOP));

        JPanel barraSup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        barraSup.add(new JLabel("Filtrar:"));
        barraSup.add(filtroField);
        barraSup.add(new JLabel("| Eliminar:"));
        barraSup.add(delTipo);
        barraSup.add(delDato);
        JButton btnEliminar = new JButton("Eliminar");
        barraSup.add(btnEliminar);
        panel.add(barraSup, BorderLayout.NORTH);

        areaRegistros.setEditable(false);
        areaRegistros.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaRegistros.setBackground(Color.WHITE);
        panel.add(new JScrollPane(areaRegistros), BorderLayout.CENTER);

        JButton btnActualizar = new JButton("Actualizar / Mostrar Reporte");
        btnActualizar.setFont(btnActualizar.getFont().deriveFont(Font.BOLD, 14f));
        btnActualizar.setPreferredSize(new Dimension(100, 38));
        btnActualizar.addActionListener(e -> {
            actualizarStatus();
            mostrarReporte();
        });
        panel.add(btnActualizar, BorderLayout.SOUTH);

        filtroField.addActionListener(e -> mostrarReporte());
        btnEliminar.addActionListener(e -> eliminarEntidad());

        return panel;
    }

    private void configurarRenderers() {
        resCliente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cliente) {
                    Cliente c = (Cliente) value;
                    setText(c.getNombreCompleto() + " (" + c.getRut().getNumero() + ")");
                }
                return this;
            }
        });

        resPaquete.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof PaqueteTuristico) {
                    PaqueteTuristico p = (PaqueteTuristico) value;
                    setText("#" + p.getId() + " " + p.getNombre());
                }
                return this;
            }
        });

        paqProductos.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Producto) {
                    Producto p = (Producto) value;
                    setText(p.getNombre() + " ($" + (int) p.getPrecio() + ")");
                }
                return this;
            }
        });
    }

    // ===================== ACCIONES DE GUARDADO =====================

    private void agregarPersona() {
        String tipo = (String) perTipo.getSelectedItem();
        try {
            Rut rut = new Rut(perRut.getText().trim());
            Direccion dir = new Direccion(
                    perCalle.getText().trim(),
                    Integer.parseInt(perNum.getText().trim()),
                    perCiudad.getText().trim(),
                    perRegion.getText().trim());
            String nombre = perNombre.getText().trim();
            String apellido = perApellido.getText().trim();
            String correo = perCorreo.getText().trim();
            String tel = perTelefono.getText().trim();
            String extra = perExtra.getText().trim();

            if ("Cliente".equals(tipo)) {
                gestor.agregarCliente(new Cliente(nombre, apellido, rut, dir, correo, tel, extra));
                actualizarCombosReserva();
            } else if ("Guía".equals(tipo)) {
                gestor.agregarGuia(new Guia(nombre, apellido, rut, dir, correo, tel, extra));
            } else {
                gestor.agregarProveedor(new Proveedor(nombre, apellido, rut, dir, correo, tel, extra));
            }

            limpiarFormPersona();
            actualizarStatus();
            mostrarReporte();
        } catch (DatoDuplicadoException | DatoInvalidoException
                 | RutInvalidoException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Despacha el guardado según el tipo de servicio seleccionado en el combo.
     */
    private void agregarServicio() {
        String tipo = (String) srvTipo.getSelectedItem();
        try {
            if ("Producto".equals(tipo)) {
                agregarProducto();
            } else if ("Paquete".equals(tipo)) {
                agregarPaquete();
            } else {
                agregarReserva();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarProducto() {
        Producto p = new Producto(
                gestor.siguienteIdProducto(),
                prodNombre.getText().trim(),
                (String) prodTipo.getSelectedItem(),
                Double.parseDouble(prodPrecio.getText().trim()),
                Integer.parseInt(prodDuracion.getText().trim()));
        gestor.agregarProducto(p);
        actualizarListaProductos();
        limpiarFormProducto();
        actualizarStatus();
        mostrarReporte();
    }

    private void agregarPaquete() {
        PaqueteTuristico paq = new PaqueteTuristico(
                gestor.siguienteIdPaquete(),
                paqNombre.getText().trim(),
                LocalDate.parse(paqFIni.getText().trim()),
                LocalDate.parse(paqFFin.getText().trim()));
        List<Producto> seleccionados = paqProductos.getSelectedValuesList();
        for (Producto prod : seleccionados) {
            paq.agregarProducto(prod);
        }
        gestor.agregarPaquete(paq);
        actualizarCombosReserva();
        limpiarFormPaquete();
        actualizarStatus();
        mostrarReporte();
    }

    private void agregarReserva() {
        Cliente cli = (Cliente) resCliente.getSelectedItem();
        PaqueteTuristico paq = (PaqueteTuristico) resPaquete.getSelectedItem();
        if (cli == null || paq == null) {
            throw new DatoInvalidoException("Debe seleccionar cliente y paquete");
        }
        Reserva r = new Reserva(
                gestor.siguienteIdReserva(),
                cli, paq,
                LocalDate.parse(resFecha.getText().trim()),
                (String) resEstado.getSelectedItem(),
                (String) resPago.getSelectedItem());
        gestor.agregarReserva(r);
        actualizarStatus();
        mostrarReporte();
    }

    // ===================== LIMPIEZA DE FORMULARIOS =====================

    private void limpiarFormPersona() {
        perNombre.setText("");
        perApellido.setText("");
        perRut.setText("");
        perCorreo.setText("");
        perTelefono.setText("");
        perCalle.setText("");
        perNum.setText("");
        perExtra.setText("");
    }

    private void limpiarFormProducto() {
        prodNombre.setText("");
        prodPrecio.setText("");
        prodDuracion.setText("");
    }

    private void limpiarFormPaquete() {
        paqNombre.setText("");
        paqProductos.clearSelection();
    }

    // ===================== ELIMINACIÓN =====================

    private Integer parseEntero(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void eliminarEntidad() {
        String tipo = (String) delTipo.getSelectedItem();
        String dato = delDato.getText().trim();

        if (dato.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese RUT, ID o nombre a eliminar.");
            return;
        }

        boolean eliminado = false;

        try {
            Integer id = parseEntero(dato);

            if ("Cliente".equals(tipo)) {
                Cliente c = gestor.buscarCliente(dato);
                if (c == null) {
                    for (Cliente cl : gestor.getClientes()) {
                        if (cl.getNombreCompleto().equalsIgnoreCase(dato)) {
                            c = cl;
                            break;
                        }
                    }
                }
                if (c != null) {
                    eliminado = gestor.eliminarCliente(c);
                    actualizarCombosReserva();
                }

            } else if ("Guía".equals(tipo)) {
                for (Guia g : gestor.getGuias()) {
                    if (g.getRut().getNumero().equalsIgnoreCase(dato)
                            || g.getNombreCompleto().equalsIgnoreCase(dato)) {
                        eliminado = gestor.eliminarGuia(g);
                        break;
                    }
                }

            } else if ("Proveedor".equals(tipo)) {
                for (Proveedor p : gestor.getProveedores()) {
                    if (p.getRut().getNumero().equalsIgnoreCase(dato)
                            || p.getNombreCompleto().equalsIgnoreCase(dato)) {
                        eliminado = gestor.eliminarProveedor(p);
                        break;
                    }
                }

            } else if ("Producto".equals(tipo)) {
                Producto p = (id != null) ? gestor.buscarProducto(id) : null;
                if (p == null) p = gestor.buscarProducto(dato);

                if (p != null) {
                    eliminado = gestor.eliminarProducto(p);
                    actualizarListaProductos();
                }

            } else if ("Paquete".equals(tipo)) {
                PaqueteTuristico paq = (id != null) ? gestor.buscarPaquete(id) : null;
                if (paq == null) paq = gestor.buscarPaquete(dato);

                if (paq != null) {
                    eliminado = gestor.eliminarPaquete(paq);
                    actualizarCombosReserva();
                }

            } else if ("Reserva".equals(tipo)) {
                if (id == null) {
                    JOptionPane.showMessageDialog(this,
                            "Para Reserva debe ingresar un ID numérico.");
                    return;
                }
                for (Reserva r : gestor.getReservas()) {
                    if (r.getId() == id) {
                        eliminado = gestor.eliminarReserva(r);
                        break;
                    }
                }
            }

            if (eliminado) {
                delDato.setText("");
                actualizarStatus();
                mostrarReporte();
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se encontró el registro especificado.");
            }

        } catch (DatoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se puede eliminar", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Para este tipo debe ingresar un ID numérico.");
        }
    }

    // ===================== ACTUALIZACIÓN DE DATOS Y REPORTE =====================

    private void actualizarCombosReserva() {
        resCliente.removeAllItems();
        for (Cliente c : gestor.getClientes()) resCliente.addItem(c);
        resPaquete.removeAllItems();
        for (PaqueteTuristico p : gestor.getPaquetes()) resPaquete.addItem(p);
    }

    private void actualizarListaProductos() {
        DefaultListModel<Producto> m = new DefaultListModel<>();
        for (Producto p : gestor.getProductos()) m.addElement(p);
        paqProductos.setModel(m);
    }

    private void actualizarStatus() {
        StringBuilder sb = new StringBuilder("Totales: ");
        for (Map.Entry<String, Integer> e : gestor.contarPorTipo().entrySet()) {
            sb.append(e.getKey()).append("=").append(e.getValue()).append("   ");
        }
        status.setText(sb.toString());
    }

    private void mostrarReporte() {
        String filtro = filtroField.getText().trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        sb.append("=== REGISTROS ACTUALES ===\n\n");

        for (Registrable r : gestor.getTodos()) {
            String datos = r.mostrarDatos();
            if (filtro.isEmpty() || datos.toLowerCase().contains(filtro)) {
                sb.append(datos).append("\n");
            }
        }

        if (sb.length() == "=== REGISTROS ACTUALES ===\n\n".length()) {
            sb.append("No hay registros que coincidan con el filtro.\n");
        }

        areaRegistros.setText(sb.toString());
        areaRegistros.setCaretPosition(0);
    }
}