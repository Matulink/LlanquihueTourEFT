package interfaces;

//Contrato común para todas las entidades registrables del sistema
public interface Registrable {

    //Registra datos en el sistema
    void registrar();

    //Devuelve una representación textual de los datos
    String mostrarDatos();
}