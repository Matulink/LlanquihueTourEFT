package model;

import interfaces.Registrable;
import java.util.Objects;

/* Producto turístico ofrecido por la agencia (excursión, tour gastronómico,
   paseo lacustre, ruta cultural, etc.) */
public class Producto implements Registrable {

    private int id;
    private String nombre;
    private String tipo;
    private double precio;
    private int duracionHoras;

    private static String sanitizar(String texto) {
        return texto == null ? "" : texto.replace(";", ",").trim();
    }
    //Constructor. Construye un nuevo producto.
    public Producto(int id, String nombre, String tipo, double precio, int duracionHoras) {
        this.id = id;
        this.nombre = sanitizar(nombre);
        this.tipo = sanitizar(tipo);
        this.precio = precio;
        this.duracionHoras = duracionHoras;
    }

    //Getter y Setter
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public double getPrecio() { return precio; }
    public int getDuracionHoras() { return duracionHoras; }

    public void setNombre(String nombre) { this.nombre = sanitizar(nombre); }
    public void setTipo(String tipo) { this.tipo = sanitizar(tipo); }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setDuracionHoras(int duracionHoras) { this.duracionHoras = duracionHoras; }

    @Override
    public void registrar() {
        System.out.println("Registrando producto #" + id + ": " + nombre);
    }

    @Override
    public String mostrarDatos() { return toString(); }

    @Override
    public String toString() {
        return String.format("[Producto #%d] %s | Tipo: %s | Precio: $%.0f | Duración: %dh",
                id, nombre, tipo, precio, duracionHoras);
    }

    //Dos productos son iguales si comparten el mismo Id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        return id == ((Producto) o).id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}