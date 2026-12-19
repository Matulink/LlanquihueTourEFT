package util;
/*
 Excepción lanzada cuando un atributo de una entidad tiene un formato
 o valor inválido (por ejemplo, correo electrónico mal formado o
 teléfono con formato incorrecto).
 */

public class DatoInvalidoException extends RuntimeException {
    public DatoInvalidoException(String message) {
        super(message);
    }
}
