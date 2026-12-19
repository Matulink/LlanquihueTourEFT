package data;

import interfaces.Registrable;
import model.*;
import util.DatoDuplicadoException;
import util.DatoInvalidoException;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/*
 Gestiona todas las colecciones y la persistencia .txt.
 Aplica validación de unicidad para RUT, correo y teléfono
 entre todas las personas (clientes, guías y proveedores).
 */
public class GestorDatos {

    private static final String DIR = "src/main/resources";
    private static final String F_CLIENTES = DIR + "/clientes.txt";
    private static final String F_GUIAS = DIR + "/guias.txt";
    private static final String F_PROVEEDORES = DIR + "/proveedores.txt";
    private static final String F_PRODUCTOS = DIR + "/productos.txt";
    private static final String F_PAQUETES = DIR + "/paquetes.txt";
    private static final String F_RESERVAS = DIR + "/reservas.txt";

    private List<Cliente> clientes = new ArrayList<>();
    private List<Guia> guias = new ArrayList<>();
    private List<Proveedor> proveedores = new ArrayList<>();
    private List<Producto> productos = new ArrayList<>();
    private List<PaqueteTuristico> paquetes = new ArrayList<>();
    private List<Reserva> reservas = new ArrayList<>();


    //Crea el gestor, asegura la existencia del directorio data, y carga todos los archivos existentes.
    public GestorDatos() {
        new File(DIR).mkdirs();
        cargarTodo();
    }

    /*
    Carga todas las colecciones desde los archivos code.txt
    Si un archivo no existe, la colección correspondiente queda vacía.*/
    public void cargarTodo() {
        productos = cargarProductos();
        clientes = cargarClientes();
        guias = cargarGuias();
        proveedores = cargarProveedores();
        paquetes = cargarPaquetes();
        reservas = cargarReservas();
    }

    // ---------- LISTA POLIMÓRFICA ----------
    //Devuelve todas las entidades registrables en una única lista polimórfica.
    public List<Registrable> getTodos() {
        List<Registrable> todos = new ArrayList<>();
        todos.addAll(clientes); todos.addAll(guias); todos.addAll(proveedores);
        todos.addAll(productos); todos.addAll(paquetes); todos.addAll(reservas);
        return todos;
    }

    //Cuenta cuántas entidades hay por tipo
    public Map<String, Integer> contarPorTipo() {
        Map<String, Integer> cont = new LinkedHashMap<>();
        cont.put("Clientes", clientes.size());
        cont.put("Guías", guias.size());
        cont.put("Proveedores", proveedores.size());
        cont.put("Productos", productos.size());
        cont.put("Paquetes", paquetes.size());
        cont.put("Reservas", reservas.size());
        return cont;
    }

    // ---------- VALIDACIÓN DE DUPLICIDAD ----------
    /*
    Valida que el RUT, correo y teléfono no existan ya en ninguna persona
    (cliente, guía o proveedor). Lanza DatoDuplicadoException si hay duplicado.
    */
    private void validarDuplicidadPersona(Rut rut, String correo, String telefono) {
        List<Persona> todas = new ArrayList<>();
        todas.addAll(clientes); todas.addAll(guias); todas.addAll(proveedores);
        for (Persona p : todas) {
            if (p.getRut().equals(rut))
                throw new DatoDuplicadoException("Ya existe una persona con RUT " + rut);
            if (p.getCorreo().equalsIgnoreCase(correo))
                throw new DatoDuplicadoException("Ya existe una persona con correo " + correo);
            if (p.getTelefono().equals(telefono))
                throw new DatoDuplicadoException("Ya existe una persona con teléfono " + telefono);
        }
    }

    // ================= CLIENTES =================
    private List<Cliente> cargarClientes() {
        List<Cliente> lista = new ArrayList<>();
        File f = new File(F_CLIENTES);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea; int nro = 0;
            while ((linea = br.readLine()) != null) {
                nro++; if (linea.trim().isEmpty()) continue;
                try {
                    String[] p = linea.split(";", -1);
                    lista.add(new Cliente(p[0], p[1], new Rut(p[2]),
                            new Direccion(p[3], Integer.parseInt(p[4]), p[5], p[6]),
                            p[7], p[8], p[9]));
                } catch (Exception e) {
                    System.err.println("[Clientes] línea " + nro + " inválida: " + e.getMessage());
                }
            }
        } catch (IOException e) { System.err.println("Error leyendo clientes: " + e.getMessage()); }
        return lista;
    }

    private void guardarClientes() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(F_CLIENTES))) {
            for (Cliente c : clientes) {
                pw.println(c.getNombre() + ";" + c.getApellido() + ";" + c.getRut().getNumero() + ";" +
                        c.getDireccion().getCalle() + ";" + c.getDireccion().getNum() + ";" +
                        c.getDireccion().getCiudad() + ";" + c.getDireccion().getRegion() + ";" +
                        c.getCorreo() + ";" + c.getTelefono() + ";" + c.getOrigen());
            }
        } catch (IOException e) { System.err.println("Error guardando clientes: " + e.getMessage()); }
    }

    //Agrega un cliente validando duplicidad
    public void agregarCliente(Cliente c) {
        validarDuplicidadPersona(c.getRut(), c.getCorreo(), c.getTelefono());
        clientes.add(c); guardarClientes();
    }
    // Elimina un cliente y persiste los cambios
    public boolean eliminarCliente(Cliente c) {
        boolean tieneReservas = reservas.stream()
                .anyMatch(r -> r.getCliente().equals(c));

        if (tieneReservas) {
            throw new DatoInvalidoException(
                    "No se puede eliminar el cliente porque tiene reservas asociadas.");
        }

        boolean ok = clientes.remove(c);
        if (ok) guardarClientes();
        return ok;
    }
    //muestra la lista de clientes
    public List<Cliente> getClientes() { return clientes; }

    //Busca un cliente por su objeto rut
    public Cliente buscarCliente(Rut rut) {
        if (rut == null) return null;
        for (Cliente c : clientes) if (c.getRut().equals(rut)) return c;
        return null;
    }

    //Busca un cliente por el texto del RUT
    public Cliente buscarCliente(String rutTexto) {
        if (rutTexto == null) return null;
        String normalizado = rutTexto.replace(".", "").replace(" ", "").toUpperCase();
        for (Cliente c : clientes)
            if (c.getRut().getNumero().equalsIgnoreCase(normalizado)) return c;
        return null;
    }

    //Filtra clientes por texto libre (nombre, apellido, RUT o correo)
    public List<Cliente> filtrarClientes(String texto) {
        return filtrarClientes(texto, "");
    }

    //Filtra clientes por texto libre y por origen.
    public List<Cliente> filtrarClientes(String texto, String origen) {
        String t = (texto == null) ? "" : texto.trim().toLowerCase();
        String o = (origen == null) ? "" : origen.trim().toLowerCase();
        return clientes.stream()
                .filter(c -> t.isEmpty()
                        || c.getNombre().toLowerCase().contains(t)
                        || c.getApellido().toLowerCase().contains(t)
                        || c.getRut().getNumero().toLowerCase().contains(t)
                        || c.getCorreo().toLowerCase().contains(t))
                .filter(c -> o.isEmpty() || c.getOrigen().toLowerCase().contains(o))
                .collect(Collectors.toList());
    }

    // ================= GUÍAS =================
    private List<Guia> cargarGuias() {
        List<Guia> lista = new ArrayList<>();
        File f = new File(F_GUIAS);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea; int nro = 0;
            while ((linea = br.readLine()) != null) {
                nro++; if (linea.trim().isEmpty()) continue;
                try {
                    String[] p = linea.split(";", -1);
                    lista.add(new Guia(p[0], p[1], new Rut(p[2]),
                            new Direccion(p[3], Integer.parseInt(p[4]), p[5], p[6]),
                            p[7], p[8], p[9]));
                } catch (Exception e) {
                    System.err.println("[Guías] línea " + nro + " inválida: " + e.getMessage());
                }
            }
        } catch (IOException e) { System.err.println("Error leyendo guías: " + e.getMessage()); }
        return lista;
    }

    private void guardarGuias() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(F_GUIAS))) {
            for (Guia g : guias) {
                pw.println(g.getNombre() + ";" + g.getApellido() + ";" + g.getRut().getNumero() + ";" +
                        g.getDireccion().getCalle() + ";" + g.getDireccion().getNum() + ";" +
                        g.getDireccion().getCiudad() + ";" + g.getDireccion().getRegion() + ";" +
                        g.getCorreo() + ";" + g.getTelefono() + ";" + g.getActividad());
            }
        } catch (IOException e) { System.err.println("Error guardando guías: " + e.getMessage()); }
    }

    //Agrega un guía validando duplicidad
    public void agregarGuia(Guia g) {
        validarDuplicidadPersona(g.getRut(), g.getCorreo(), g.getTelefono());
        guias.add(g); guardarGuias();
    }

    //Elimina un guía y persiste los cambios.
    public boolean eliminarGuia(Guia g) {
        boolean ok = guias.remove(g); if (ok) guardarGuias(); return ok;
    }

    //Muestra la lista de guías
    public List<Guia> getGuias() { return guias; }

    //Filtra guías por texto libre
    public List<Guia> filtrarGuias(String texto) {
        return filtrarGuias(texto, "");
    }

    //Filtra guías por texto libre y actividad
    public List<Guia> filtrarGuias(String texto, String actividad) {
        String t = (texto == null) ? "" : texto.trim().toLowerCase();
        String a = (actividad == null) ? "" : actividad.trim().toLowerCase();
        return guias.stream()
                .filter(g -> t.isEmpty()
                        || g.getNombre().toLowerCase().contains(t)
                        || g.getApellido().toLowerCase().contains(t)
                        || g.getRut().getNumero().toLowerCase().contains(t))
                .filter(g -> a.isEmpty() || g.getActividad().toLowerCase().contains(a))
                .collect(Collectors.toList());
    }


    // ================= PROVEEDORES =================
    private List<Proveedor> cargarProveedores() {
        List<Proveedor> lista = new ArrayList<>();
        File f = new File(F_PROVEEDORES);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea; int nro = 0;
            while ((linea = br.readLine()) != null) {
                nro++; if (linea.trim().isEmpty()) continue;
                try {
                    String[] p = linea.split(";", -1);
                    lista.add(new Proveedor(p[0], p[1], new Rut(p[2]),
                            new Direccion(p[3], Integer.parseInt(p[4]), p[5], p[6]),
                            p[7], p[8], p[9]));
                } catch (Exception e) {
                    System.err.println("[Proveedores] línea " + nro + " inválida: " + e.getMessage());
                }
            }
        } catch (IOException e) { System.err.println("Error leyendo proveedores: " + e.getMessage()); }
        return lista;
    }

    private void guardarProveedores() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(F_PROVEEDORES))) {
            for (Proveedor p : proveedores) {
                pw.println(p.getNombre() + ";" + p.getApellido() + ";" + p.getRut().getNumero() + ";" +
                        p.getDireccion().getCalle() + ";" + p.getDireccion().getNum() + ";" +
                        p.getDireccion().getCiudad() + ";" + p.getDireccion().getRegion() + ";" +
                        p.getCorreo() + ";" + p.getTelefono() + ";" + p.getServicio());
            }
        } catch (IOException e) { System.err.println("Error guardando proveedores: " + e.getMessage()); }
    }

    //Agrega un proveedor validando duplicidad
    public void agregarProveedor(Proveedor p) {
        validarDuplicidadPersona(p.getRut(), p.getCorreo(), p.getTelefono());
        proveedores.add(p); guardarProveedores();
    }

    //Elimina un proveedor y persiste los cambios
    public boolean eliminarProveedor(Proveedor p) {
        boolean ok = proveedores.remove(p); if (ok) guardarProveedores(); return ok;
    }

    //Muestra la lista  de proveedores
    public List<Proveedor> getProveedores() { return proveedores; }

    //filtra proveedores por texto libre.
    public List<Proveedor> filtrarProveedores(String texto) {
        return filtrarProveedores(texto, "");
    }

    //Filtra proveedores por texto libre y servicio.
    public List<Proveedor> filtrarProveedores(String texto, String servicio) {
        String t = (texto == null) ? "" : texto.trim().toLowerCase();
        String s = (servicio == null) ? "" : servicio.trim().toLowerCase();
        return proveedores.stream()
                .filter(p -> t.isEmpty()
                        || p.getNombre().toLowerCase().contains(t)
                        || p.getApellido().toLowerCase().contains(t)
                        || p.getRut().getNumero().toLowerCase().contains(t))
                .filter(p -> s.isEmpty() || p.getServicio().toLowerCase().contains(s))
                .collect(Collectors.toList());
    }

    // ================= PRODUCTOS =================
    private List<Producto> cargarProductos() {
        List<Producto> lista = new ArrayList<>();
        File f = new File(F_PRODUCTOS);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea; int nro = 0;
            while ((linea = br.readLine()) != null) {
                nro++; if (linea.trim().isEmpty()) continue;
                try {
                    String[] p = linea.split(";", -1);
                    lista.add(new Producto(Integer.parseInt(p[0]), p[1], p[2],
                            Double.parseDouble(p[3]), Integer.parseInt(p[4])));
                } catch (Exception e) {
                    System.err.println("[Productos] línea " + nro + " inválida: " + e.getMessage());
                }
            }
        } catch (IOException e) { System.err.println("Error leyendo productos: " + e.getMessage()); }
        return lista;
    }

    private void guardarProductos() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(F_PRODUCTOS))) {
            for (Producto p : productos) {
                pw.println(p.getId() + ";" + p.getNombre() + ";" + p.getTipo() + ";" +
                        p.getPrecio() + ";" + p.getDuracionHoras());
            }
        } catch (IOException e) { System.err.println("Error guardando productos: " + e.getMessage()); }
    }

    // Agrega un producto y persiste los cambios.
    public void agregarProducto(Producto p) { productos.add(p); guardarProductos(); }

    //Elimina un producto y persiste los cambios
    public boolean eliminarProducto(Producto p) {
        boolean ok = productos.remove(p);

        if (ok) {
            // Quitar el producto de todos los paquetes que lo contengan
            for (PaqueteTuristico paq : paquetes) {
                paq.quitarProducto(p);
            }
            guardarProductos();
            guardarPaquetes();
        }

        return ok;
    }

    //Muestra la lista de productos
    public List<Producto> getProductos() { return productos; }

    //Busca un producto por su id
    public Producto buscarProducto(int id) {
        for (Producto p : productos) if (p.getId() == id) return p;
        return null;
    }

    //Busca un producto por su nombre
    public Producto buscarProducto(String nombre) {
        if (nombre == null) return null;
        String n = nombre.trim().toLowerCase();
        for (Producto p : productos)
            if (p.getNombre().toLowerCase().contains(n)) return p;
        return null;
    }

    //Filtra productos por texto libre
    public List<Producto> filtrarProductos(String texto) {
        return filtrarProductos(texto, "");
    }

    //Filtra productos por texto libre y tipo
    public List<Producto> filtrarProductos(String texto, String tipo) {
        String t = (texto == null) ? "" : texto.trim().toLowerCase();
        String tp = (tipo == null) ? "" : tipo.trim().toLowerCase();
        return productos.stream()
                .filter(p -> t.isEmpty() || p.getNombre().toLowerCase().contains(t))
                .filter(p -> tp.isEmpty() || p.getTipo().toLowerCase().contains(tp))
                .collect(Collectors.toList());
    }

    //Devuelve el siguiente identificador disponible para un producto
    public int siguienteIdProducto() {
        return productos.stream().mapToInt(Producto::getId).max().orElse(0) + 1;
    }


    // ================= PAQUETES =================
    private List<PaqueteTuristico> cargarPaquetes() {
        List<PaqueteTuristico> lista = new ArrayList<>();
        File f = new File(F_PAQUETES);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea; int nro = 0;
            while ((linea = br.readLine()) != null) {
                nro++; if (linea.trim().isEmpty()) continue;
                try {
                    String[] p = linea.split(";", -1);
                    PaqueteTuristico paq = new PaqueteTuristico(
                            Integer.parseInt(p[0]), p[1],
                            LocalDate.parse(p[2]), LocalDate.parse(p[3]));
                    if (p.length > 4 && !p[4].isEmpty()) {
                        for (String idStr : p[4].split(",")) {
                            Producto prod = buscarProducto(Integer.parseInt(idStr.trim()));
                            if (prod != null) paq.agregarProducto(prod);
                        }
                    }
                    lista.add(paq);
                } catch (Exception e) {
                    System.err.println("[Paquetes] línea " + nro + " inválida: " + e.getMessage());
                }
            }
        } catch (IOException e) { System.err.println("Error leyendo paquetes: " + e.getMessage()); }
        return lista;
    }

    private void guardarPaquetes() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(F_PAQUETES))) {
            for (PaqueteTuristico p : paquetes) {
                StringBuilder ids = new StringBuilder();
                for (int i = 0; i < p.getProductos().size(); i++) {
                    if (i > 0) ids.append(",");
                    ids.append(p.getProductos().get(i).getId());
                }
                pw.println(p.getId() + ";" + p.getNombre() + ";" +
                        p.getFechaInicio() + ";" + p.getFechaFin() + ";" + ids);
            }
        } catch (IOException e) { System.err.println("Error guardando paquetes: " + e.getMessage()); }
    }

    //Agrega un paquete y persiste los cambios
    public void agregarPaquete(PaqueteTuristico p) { paquetes.add(p); guardarPaquetes(); }

    //Elimina un paquete y persiste los cambios.
    public boolean eliminarPaquete(PaqueteTuristico p) {
        boolean tieneReservas = reservas.stream()
                .anyMatch(r -> r.getPaquete().equals(p));

        if (tieneReservas) {
            throw new DatoInvalidoException(
                    "No se puede eliminar el paquete porque tiene reservas asociadas.");
        }

        boolean ok = paquetes.remove(p);
        if (ok) guardarPaquetes();
        return ok;
    }

    //Muestra la lista de paquetes
    public List<PaqueteTuristico> getPaquetes() { return paquetes; }

    //Busca un paquete por si id
    public PaqueteTuristico buscarPaquete(int id) {
        for (PaqueteTuristico p : paquetes) if (p.getId() == id) return p;
        return null;
    }

    //Busca un paquete por su nombre
    public PaqueteTuristico buscarPaquete(String nombre) {
        if (nombre == null) return null;
        String n = nombre.trim().toLowerCase();
        for (PaqueteTuristico p : paquetes)
            if (p.getNombre().toLowerCase().contains(n)) return p;
        return null;
    }

    //Filtra paquetes por texto libre
    public List<PaqueteTuristico> filtrarPaquetes(String texto) {
        return filtrarPaquetes(texto, null, null);
    }

    //filtra paquetes por texto libre y rango de fechas.
    public List<PaqueteTuristico> filtrarPaquetes(String texto, LocalDate desde, LocalDate hasta) {
        String t = (texto == null) ? "" : texto.trim().toLowerCase();
        return paquetes.stream()
                .filter(p -> t.isEmpty() || p.getNombre().toLowerCase().contains(t))
                .filter(p -> desde == null || !p.getFechaInicio().isBefore(desde))
                .filter(p -> hasta == null || !p.getFechaInicio().isAfter(hasta))
                .collect(Collectors.toList());
    }

    //Devuelve el siguiente identificador disponible para un paquete.
    public int siguienteIdPaquete() {
        return paquetes.stream().mapToInt(PaqueteTuristico::getId).max().orElse(0) + 1;
    }

    // ================= RESERVAS =================
    private List<Reserva> cargarReservas() {
        List<Reserva> lista = new ArrayList<>();
        File f = new File(F_RESERVAS);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea; int nro = 0;
            while ((linea = br.readLine()) != null) {
                nro++; if (linea.trim().isEmpty()) continue;
                try {
                    String[] p = linea.split(";", -1);
                    Cliente cli = buscarCliente(p[1]);
                    PaqueteTuristico paq = buscarPaquete(Integer.parseInt(p[2]));
                    if (cli == null || paq == null) {
                        System.err.println("[Reservas] línea " + nro + " con referencias inválidas");
                        continue;
                    }
                    lista.add(new Reserva(Integer.parseInt(p[0]), cli, paq,
                            LocalDate.parse(p[3]), p[4],
                            p.length > 5 ? p[5] : "Efectivo"));
                } catch (Exception e) {
                    System.err.println("[Reservas] línea " + nro + " inválida: " + e.getMessage());
                }
            }
        } catch (IOException e) { System.err.println("Error leyendo reservas: " + e.getMessage()); }
        return lista;
    }

    private void guardarReservas() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(F_RESERVAS))) {
            for (Reserva r : reservas) {
                pw.println(r.getId() + ";" + r.getCliente().getRut().getNumero() + ";" +
                        r.getPaquete().getId() + ";" + r.getFecha() + ";" +
                        r.getEstado() + ";" + r.getFormaPago());
            }
        } catch (IOException e) { System.err.println("Error guardando reservas: " + e.getMessage()); }
    }

    //Agrega una reserva y persiste los cambios.
    public void agregarReserva(Reserva r) { reservas.add(r); guardarReservas(); }

    //Elimina una reserva y persiste los cambios.
    public boolean eliminarReserva(Reserva r) {
        boolean ok = reservas.remove(r); if (ok) guardarReservas(); return ok;
    }

    //Muestra la lista de reservas
    public List<Reserva> getReservas() { return reservas; }

    //Filtra las reservas por texto libre
    public List<Reserva> filtrarReservas(String texto) {
        return filtrarReservas(texto, "");
    }

    //Filtra reservas por texto libre y estado
    public List<Reserva> filtrarReservas(String texto, String estado) {
        String t = (texto == null) ? "" : texto.trim().toLowerCase();
        String e = (estado == null) ? "" : estado.trim().toLowerCase();
        return reservas.stream()
                .filter(r -> t.isEmpty()
                        || r.getCliente().getNombreCompleto().toLowerCase().contains(t)
                        || r.getCliente().getRut().getNumero().toLowerCase().contains(t)
                        || r.getPaquete().getNombre().toLowerCase().contains(t))
                .filter(r -> e.isEmpty() || r.getEstado().toLowerCase().contains(e))
                .collect(Collectors.toList());
    }

    //Devuelve el siguiente identificador disponible para una reserva.
    public int siguienteIdReserva() {
        return reservas.stream().mapToInt(Reserva::getId).max().orElse(0) + 1;
    }

}