package model;
//Representa a un proveedor de servicios o insumos de Llanquihue Tour, heredando datos de la clase persona
public class Proveedor extends Persona {
    private String servicio; // Ej: Insumos,alimentación,folletería,combustible

    //Constructor
    public Proveedor(String nombre, String apellido, Rut rut, Direccion direccion,
                     String correo, String telefono, String servicio) {
        super(nombre, apellido, rut, direccion,correo,telefono);
        this.servicio = servicio == null ? "" : servicio.replace(";", ",").trim();
    }

    //Getter y Setter
    public String getServicio() { return servicio; }
    public void setServicio(String servicio) {
        this.servicio = servicio == null ? "" : servicio.replace(";", ",").trim();}

    @Override
    public void registrar() {
        System.out.println("Registrando proveedor: " + getNombreCompleto()
                + " | Servicio: " + servicio);
    }
    //ToString
    @Override
    public String toString() {
        return "[PROVEEDOR] " + super.toString() + " | Servicio: " + servicio;
    }
}