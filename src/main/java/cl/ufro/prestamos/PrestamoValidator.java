package cl.ufro.prestamos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PrestamoValidator {
    public record ErrorValidacion(String campo, String mensaje) {}

    private final Set<String> catalogo = cargarCatalogo();

    public List<ErrorValidacion> validar(String cadena, LocalDate hoy) {
        String[] campos = cadena == null ? new String[0] : cadena.split(",", -1);
        if (campos.length != 5) {
            return List.of(new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"));
        }

        List<ErrorValidacion> errores = new ArrayList<>();
        if (!campos[0].matches("[A-Z]{3}-[0-9]{4}")) {
            errores.add(new ErrorValidacion("codigo_libro", "Formato de código no válido"));
        } else if (!catalogo.contains(campos[0])) {
            errores.add(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }

        if (!campos[1].matches("[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}-[0-9K]")) {
            errores.add(new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
        } else if (!digitoVerificadorCorrecto(campos[1])) {
            errores.add(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }

        int maximoDias = switch (campos[2]) {
            case "estudiante" -> 7;
            case "funcionario" -> 10;
            case "docente" -> 14;
            default -> 0;
        };
        if (maximoDias == 0) {
            errores.add(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
        }

        LocalDate prestamo = leerFecha(campos[3]);
        if (prestamo == null) {
            errores.add(new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"));
        } else if (prestamo.isAfter(hoy)) {
            errores.add(new ErrorValidacion("fecha_prestamo",
                    "La fecha de préstamo no puede ser posterior a la fecha actual"));
            prestamo = null;
        }

        LocalDate devolucion = leerFecha(campos[4]);
        if (devolucion == null) {
            errores.add(new ErrorValidacion("fecha_devolucion", "Formato de fecha no válido"));
        } else if (prestamo != null && maximoDias > 0) {
            if (!devolucion.isAfter(prestamo)) {
                errores.add(new ErrorValidacion("fecha_devolucion",
                        "La fecha de devolución debe ser posterior a la fecha de préstamo"));
            } else if (ChronoUnit.DAYS.between(prestamo, devolucion) > maximoDias) {
                errores.add(new ErrorValidacion("fecha_devolucion",
                        "El plazo excede el máximo permitido para el tipo de usuario"));
            }
        }
        return errores;
    }

    private static Set<String> cargarCatalogo() {
        var archivo = PrestamoValidator.class.getResourceAsStream("/libros.csv");
        if (archivo == null) {
            throw new IllegalStateException("Falta libros.csv en los recursos del proyecto");
        }
        Set<String> codigos = new HashSet<>();
        try (var lector = new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8))) {
            lector.readLine();
            for (String linea; (linea = lector.readLine()) != null; ) {
                if (!linea.isBlank()) {
                    codigos.add(linea.split(",", 2)[0]);
                }
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo leer libros.csv", ex);
        }
        return codigos;
    }

    private static boolean digitoVerificadorCorrecto(String rut) {
        String numero = rut.substring(0, rut.indexOf('-')).replace(".", "");
        int suma = 0;
        for (int i = 0; i < numero.length(); i++) {
            suma += (numero.charAt(numero.length() - 1 - i) - '0') * (2 + i % 6);
        }
        int resultado = 11 - suma % 11;
        char esperado = switch (resultado) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> (char) ('0' + resultado);
        };
        return esperado == rut.charAt(rut.length() - 1);
    }

    private static LocalDate leerFecha(String texto) {
        if (!texto.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}