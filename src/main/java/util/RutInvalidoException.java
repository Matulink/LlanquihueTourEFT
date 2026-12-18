package util;

// Excepción lanzada cuando un RUT tiene formato o dígito verificador inválido.
public class RutInvalidoException extends RuntimeException {
    public RutInvalidoException(String message) {
        super(message);
    }
}
