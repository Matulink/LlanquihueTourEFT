package model;
//Representa a un guia de Llanquihue Tour, hereda de persona
public class Guia extends Persona {
    private String actividad; // Tipo de actividad, por ejemplo: Cultural, aventuras, gastronomico, etc

    //Constructor, Construye un nuevo guía.
    public Guia(String nombre, String apellido, Rut rut, Direccion direccion,
                String correo, String telefono, String actividad) {
        super(nombre, apellido, rut, direccion,correo,telefono);
        this.actividad = actividad;
    }

    //Getter y Setter
    public String getActividad() { return actividad; }
    public void setActividad(String actividad) { this.actividad = actividad; }

    //ToString
    @Override
    public String toString() {
        return "[GUIA] " + super.toString() + " | Actividad: " + actividad;
    }
}