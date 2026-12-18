package interfaces;

//Contrato común para todas las entidades registrables del sistema
public interface Registrable {

    /** Registra la entidad en el sistema (log interno). */
    void registrar();

    /** Devuelve una representación textual de los datos de la entidad. */
    String mostrarDatos();
}