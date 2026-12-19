package util;
/*
 Excepción lanzada cuando se intenta registrar una persona con
 RUT, correo o teléfono que ya existe en el sistema.
*/

public class DatoDuplicadoException extends RuntimeException {
    public DatoDuplicadoException(String message) {
        super(message);
    }
}
