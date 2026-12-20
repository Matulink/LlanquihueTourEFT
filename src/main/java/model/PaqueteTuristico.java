package model;

import interfaces.Registrable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//* Paquete turístico que agrupa varios Productos.
public class PaqueteTuristico implements Registrable {

    private int id;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private final List<Producto> productos = new ArrayList<>();

    private static String sanitizar(String texto) {
        return texto == null ? "" : texto.replace(";", ",").trim();
    }

    //Construye un nuevo paquete turístico sin productos
    public PaqueteTuristico(int id, String nombre, LocalDate fechaInicio, LocalDate fechaFin) {
        this.id = id;
        this.nombre = sanitizar(nombre);
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }
    //Agrega un producto al paquete si no está repetido
    public void agregarProducto(Producto p) {
        if (p != null && !productos.contains(p)) productos.add(p);
    }
    //Quita un producto del paquete
    public void quitarProducto(Producto p) { productos.remove(p); }

    // Suma de precios de todos los productos del paquete
    public double getPrecioTotal() {
        return productos.stream().mapToDouble(Producto::getPrecio).sum();
    }

    //Getter y Setter
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public List<Producto> getProductos() { return productos; }

    public void setNombre(String nombre) { this.nombre = sanitizar(nombre); }
    public void setFechaInicio(LocalDate fi) { this.fechaInicio = fi; }
    public void setFechaFin(LocalDate ff) { this.fechaFin = ff; }

    @Override
    public void registrar() {
        System.out.println("Registrando paquete #" + id + ": " + nombre);
    }

    @Override
    public String mostrarDatos() { return toString(); }

    @Override
    public String toString() {
        return String.format("[Paquete #%d] %s | %s a %s | Productos: %d | Precio total: $%.0f",
                id, nombre, fechaInicio, fechaFin, productos.size(), getPrecioTotal());
    }

    //Dos paquetes son iguales si comparten el mismo Id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PaqueteTuristico)) return false;
        return id == ((PaqueteTuristico) o).id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}