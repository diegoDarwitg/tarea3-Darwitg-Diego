package cl.ufro.prestamos;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrestamoValidatorTest {
    private static final LocalDate HOY = LocalDate.of(2026, 12, 20);
    private final PrestamoValidator validator = new PrestamoValidator();

    @Test
    void aceptaEstudianteAlLimite() {
        assertTrue(validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17", HOY).isEmpty());
    }

    @Test
    void aceptaFuncionarioAlLimite() {
        assertTrue(validator.validar("MAT-0107,12.345.678-5,funcionario,2026-11-10,2026-11-20", HOY).isEmpty());
    }

    @Test
    void aceptaDocenteConRutKAlLimite() {
        assertTrue(validator.validar("HIS-0500,12.345.670-K,docente,2026-11-10,2026-11-24", HOY).isEmpty());
    }

    @Test
    void rechazaFormatoDelCodigo() {
        verificarError("inf-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17",
                "codigo_libro", "Formato de código no válido");
    }

    @Test
    void rechazaDigitoVerificadorErroneo() {
        verificarError("INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-17",
                "rut_usuario", "Dígito verificador incorrecto");
    }

    @Test
    void rechazaPlazoExcedido() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-18",
                "fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario");
    }

    @Test
    void rechazaCodigoFueraDelCatalogo() {
        verificarError("INF-9999,20.345.678-6,estudiante,2026-11-10,2026-11-17",
                "codigo_libro", "Código no encontrado en el catálogo");
    }

    @Test
    void rechazaRutSinPuntos() {
        verificarError("INF-0042,20345678-6,estudiante,2026-11-10,2026-11-17",
                "rut_usuario", "Formato de RUT no válido");
    }

    @Test
    void rechazaTipoNoPermitidoSinCalcularPlazo() {
        verificarError("INF-0042,20.345.678-6,Estudiante,2026-11-10,2026-11-30",
                "tipo_usuario", "Tipo de usuario no válido");
    }

    @Test
    void rechazaFechaPrestamoInexistente() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-02-30,2026-03-01",
                "fecha_prestamo", "Formato de fecha no válido");
    }

    @Test
    void rechazaPrestamoFuturoSinValidarOrdenDeDevolucion() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-12-21,2026-12-20",
                "fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual");
    }

    @Test
    void rechazaDevolucionEnLaMismaFecha() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-10",
                "fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo");
    }

    @Test
    void rechazaDevolucionConFechaInexistente() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-31",
                "fecha_devolucion", "Formato de fecha no válido");
    }

    @Test
    void rechazaCantidadIncorrectaDeCampos() {
        verificarError("INF-0042,20.345.678-6,estudiante,2026-11-10",
                "cadena", "La cadena debe contener exactamente 5 campos");
    }

    @Test
    void conservaCampoFinalVacioYReportaErroresEnOrden() {
        var errores = validator.validar("inf-0042,20.345.678-5,estudiante,2026-11-10,", HOY);
        assertEquals(java.util.List.of(
                new PrestamoValidator.ErrorValidacion("codigo_libro", "Formato de código no válido"),
                new PrestamoValidator.ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"),
                new PrestamoValidator.ErrorValidacion("fecha_devolucion", "Formato de fecha no válido")), errores);
    }

    private void verificarError(String cadena, String campo, String mensaje) {
        assertEquals(java.util.List.of(new PrestamoValidator.ErrorValidacion(campo, mensaje)),
                validator.validar(cadena, HOY));
    }
}