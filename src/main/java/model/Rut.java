package model;

import util.RutInvalidoException;
import java.util.Objects;

//Representa un RUT chileno. Valida formato y dígito verificador
public class Rut {

    private String numero;
    public Rut(String numeroRUT) {//Construye un RUT validando y normalizando el texto recibido.
        this.numero = validarYNormalizar(numeroRUT);
    }

    // Valida formato y DV. Devuelve el RUT normalizado (sin puntos, con guion).
    private static String validarYNormalizar(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new RutInvalidoException("RUT no puede ser nulo o vacío");
        }
        String limpio = rut.replace(".", "").replace(" ", "").toUpperCase();
        if (!limpio.matches("[0-9]+-[0-9K]")) {
            throw new RutInvalidoException("Formato de RUT no válido: " + rut);
        }
        String[] partes = limpio.split("-");
        String dvEsperado = calcularDv(partes[0]);
        if (!dvEsperado.equals(partes[1])) {
            throw new RutInvalidoException(
                "Dígito verificador incorrecto. Se esperaba " + dvEsperado + " para " + partes[0]);
        }
        return limpio;
    }

    // Calcula el dígito verificador
    private static String calcularDv(String cuerpo) {
        int suma = 0, mult = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * mult;
            mult = (mult == 7) ? 2 : mult + 1;
        }
        int res = 11 - (suma % 11);
        if (res == 11) return "0";
        if (res == 10) return "K";
        return String.valueOf(res);
    }
    //Devuelve el RUT normalizado
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = validarYNormalizar(numero); }

    @Override
    public String toString() { return numero; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rut)) return false;
        return Objects.equals(numero, ((Rut) o).numero);
    }

    @Override
    public int hashCode() { return Objects.hash(numero); }
}