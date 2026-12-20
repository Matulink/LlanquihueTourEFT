package model;
//Representa a un cliente de Llanquihue Tour, hereda de persona
public class Cliente extends Persona{
    private String origen;//

    //Constructor. Construye un nuevo cliente

    public Cliente(String nombre, String apellido, Rut rut, Direccion direccion
                   ,String correo, String telefono, String origen) {
        super(nombre, apellido, rut, direccion,correo,telefono);
        this.origen = origen == null ? "" : origen.replace(";", ",").trim();//Origen del cliente (ciudad, país o canal de captación
    }

    //Getter y Setter
    public String getOrigen() {
        return origen;}
    public void setOrigen(String origen) {
        this.origen = origen == null ? "" : origen.replace(";", ",").trim();}

    @Override
    public void registrar() {
        System.out.println("Registrando cliente: " + getNombreCompleto()
                + " | Origen: " + origen);
    }
    //ToString
    @Override
    public String toString() {
        return "[Cliente] " + super.toString() + " | Origen: " + origen;
    }
}
