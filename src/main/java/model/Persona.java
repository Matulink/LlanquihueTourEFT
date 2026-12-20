package model;

import interfaces.Registrable;
import util.DatoInvalidoException;
import java.util.Objects;

//Clase base que representa a una persona del sistema.

public class Persona implements Registrable {

    private String nombre;
    private String apellido;
    private Rut rut;
    private Direccion direccion;
    private String correo;
    private String telefono;

    // Regex simple para validar correo electrónico.
    private static final String REGEX_CORREO = "^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    // Regex para teléfono chileno: 9 dígitos, opcional prefijo +56.
    private static final String REGEX_TELEFONO = "^(\\+?56)?[\\s-]?9[\\d]{8}$|^[\\d]{8,12}$";

    private static String sanitizar(String texto) {
        return texto == null ? "" : texto.replace(";", ",").trim();
    }

    //Constructor . Construye una nueva persona con todos sus datos.
    public Persona(String nombre, String apellido, Rut rut, Direccion direccion,
                   String correo, String telefono) {
        this.nombre = sanitizar(nombre);
        this.apellido = sanitizar(apellido);
        this.rut = rut;
        this.direccion = direccion;
        setCorreo(correo);       // valida formato
        setTelefono(telefono);   // valida formato
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public Rut getRut() { return rut; }
    public Direccion getDireccion() { return direccion; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }

    // Setters
    public void setNombre(String nombre) { this.nombre = sanitizar(nombre); }
    public void setApellido(String apellido) { this.apellido = sanitizar(apellido); }
    public void setRut(Rut rut) { this.rut = rut; }
    public void setDireccion(Direccion direccion) { this.direccion = direccion; }

    //Asigna y valida el correo electrónico
    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches(REGEX_CORREO)) {
            throw new DatoInvalidoException("Correo inválido: " + correo);
        }
        this.correo = correo.trim().toLowerCase();
    }

    //Asigna y valida el teléfono
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches(REGEX_TELEFONO)) {
            throw new DatoInvalidoException("Teléfono inválido: " + telefono);
        }
        this.telefono = telefono.trim();
    }

    //Devuelve el nombre completo
    public String getNombreCompleto() { return nombre + " " + apellido; }

    @Override
    public void registrar() {
        System.out.println("Registrando persona: " + getNombreCompleto());
    }

    @Override
    public String mostrarDatos() { return toString(); }

    @Override
    public String toString() {
        String r = (rut == null) ? "S/R" : rut.getNumero();
        String d = (direccion == null) ? "S/D" : direccion.toString();
        return "Nombre: " + nombre + " " + apellido
                + " | RUT: " + r
                + " | Dirección: " + d
                + " | Correo: " + correo
                + " | Teléfono: " + telefono;
    }

    // Dos personas son iguales si comparten RUT

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Persona)) return false;
        return Objects.equals(rut, ((Persona) o).rut);
    }

    @Override
    public int hashCode() { return Objects.hash(rut); }
}