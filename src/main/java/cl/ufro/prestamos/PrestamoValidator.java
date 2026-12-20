package cl.ufro.prestamos;

import java.time.LocalDate;
import java.util.List;

public class PrestamoValidator {
    public record ErrorValidacion(String campo, String mensaje) {}

    public List<ErrorValidacion> validar(String cadena, LocalDate hoy) {
        throw new UnsupportedOperationException("Pendiente en fase Roja");
    }
}