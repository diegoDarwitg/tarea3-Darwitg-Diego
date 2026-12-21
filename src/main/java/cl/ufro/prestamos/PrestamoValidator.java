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

    private static final String FECHA_DEVOLUCION = "fecha_devolucion";

    private final Set<String> catalogo = cargarCatalogo();

    public List<ErrorValidacion> validar(String cadena, LocalDate hoy) {
        String[] campos = cadena == null ? new String[0] : cadena.split(",", -1);
        if (campos.length != 5) {
            return List.of(new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"));
        }

        List<ErrorValidacion> errores = new ArrayList<>();
        validarCodigo(campos[0], errores);
        validarRut(campos[1], errores);
        int maximoDias = validarTipo(campos[2], errores);
        LocalDate prestamo = validarFechaPrestamo(campos[3], hoy, errores);
        validarFechaDevolucion(campos[4], prestamo, maximoDias, errores);
        return errores;
    }

    private void validarCodigo(String codigo, List<ErrorValidacion> errores) {
        if (!codigo.matches("[A-Z]{3}-\\d{4}")) {
            errores.add(new ErrorValidacion("codigo_libro", "Formato de código no válido"));
        } else if (!catalogo.contains(codigo)) {
            errores.add(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }
    }

    private static void validarRut(String rut, List<ErrorValidacion> errores) {
        if (!rut.matches("\\d{2}\\.\\d{3}\\.\\d{3}-[\\dK]")) {
            errores.add(new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
        } else if (!digitoVerificadorCorrecto(rut)) {
            errores.add(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }
    }

    private static int validarTipo(String tipo, List<ErrorValidacion> errores) {
        int maximoDias = switch (tipo) {
            case "estudiante" -> 7;
            case "funcionario" -> 10;
            case "docente" -> 14;
            default -> 0;
        };
        if (maximoDias == 0) {
            errores.add(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
        }
        return maximoDias;
    }

    private static LocalDate validarFechaPrestamo(String texto, LocalDate hoy, List<ErrorValidacion> errores) {
        LocalDate prestamo = leerFecha(texto);
        if (prestamo == null) {
            errores.add(new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"));
            return null;
        }
        if (prestamo.isAfter(hoy)) {
            errores.add(new ErrorValidacion("fecha_prestamo",
                    "La fecha de préstamo no puede ser posterior a la fecha actual"));
            return null;
        }
        return prestamo;
    }

    private static void validarFechaDevolucion(String texto, LocalDate prestamo, int maximoDias,
                                               List<ErrorValidacion> errores) {
        LocalDate devolucion = leerFecha(texto);
        if (devolucion == null) {
            errores.add(new ErrorValidacion(FECHA_DEVOLUCION, "Formato de fecha no válido"));
            return;
        }
        if (prestamo == null || maximoDias == 0) {
            return;
        }
        if (!devolucion.isAfter(prestamo)) {
            errores.add(new ErrorValidacion(FECHA_DEVOLUCION,
                    "La fecha de devolución debe ser posterior a la fecha de préstamo"));
        } else if (ChronoUnit.DAYS.between(prestamo, devolucion) > maximoDias) {
            errores.add(new ErrorValidacion(FECHA_DEVOLUCION,
                    "El plazo excede el máximo permitido para el tipo de usuario"));
        }
    }
    private static Set<String> cargarCatalogo() {
        var archivo = PrestamoValidator.class.getResourceAsStream("/libros.csv");
        if (archivo == null) {
            throw new IllegalStateException("Falta libros.csv en los recursos del proyecto");
        }
        Set<String> codigos = new HashSet<>();
        try (var lector = new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8))) {
            String encabezado = lector.readLine();
            if (!"codigo,titulo".equals(encabezado)) {
                throw new IllegalStateException("Encabezado inesperado en libros.csv");
            }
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
        if (!texto.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}