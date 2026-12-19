package model;

import interfaces.Registrable;
import java.time.LocalDate;
import java.util.Objects;

// Reserva realizada por un cliente sobre un paquete turístico
public class Reserva implements Registrable {

    private int id;
    private Cliente cliente;
    private PaqueteTuristico paquete;
    private LocalDate fecha;
    private String estado;
    private String formaPago;   // NUEVO
    private double total;

    //Constructor. Construye una nueva reserva
    public Reserva(int id, Cliente cliente, PaqueteTuristico paquete,
                   LocalDate fecha, String estado, String formaPago) {
        this.id = id;
        this.cliente = cliente;
        this.paquete = paquete;
        this.fecha = fecha;
        this.estado = estado;
        this.formaPago = formaPago;
        this.total = (paquete != null) ? paquete.getPrecioTotal() : 0;
    }

    //Getter y Setter
    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public PaqueteTuristico getPaquete() { return paquete; }
    public LocalDate getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public String getFormaPago() { return formaPago; }
    public double getTotal() { return total; }

    public void setEstado(String estado) { this.estado = estado; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public void setFormaPago(String formaPago) { this.formaPago = formaPago; }

    @Override public void registrar() {
        System.out.println("Registrando reserva #" + id + " para " + cliente.getNombreCompleto());
    }
    @Override public String mostrarDatos() { return toString(); }

    @Override
    public String toString() {
        return String.format(
                "[Reserva #%d] Cliente: %s | Paquete: %s | Fecha: %s | Estado: %s | Pago: %s | Total: $%.0f",
                id, cliente.getNombreCompleto(), paquete.getNombre(),
                fecha, estado, formaPago, total);
    }

    //Dos reservas son iguales si comparten el mismo id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reserva)) return false;
        return id == ((Reserva) o).id;
    }

    @Override public int hashCode() { return Objects.hash(id); }
}
