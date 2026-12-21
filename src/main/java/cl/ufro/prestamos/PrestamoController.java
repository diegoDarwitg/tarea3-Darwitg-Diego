package cl.ufro.prestamos;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PrestamoController {
    private final PrestamoValidator validador = new PrestamoValidator();

    public record Solicitud(String cadena) {}

    @PostMapping("/api/prestamos/validar")
    public ResponseEntity<Map<String, Object>> validar(@RequestBody Solicitud solicitud) {
        var errores = validador.validar(solicitud.cadena(), LocalDate.now(ZoneId.systemDefault()));
        String timestamp = Instant.now().toString();

        if (errores.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "valido", true,
                    "mensaje", "Préstamo validado correctamente",
                    "timestamp", timestamp));
        }

        var respuesta = Map.<String, Object>of("valido", false, "errores", errores, "timestamp", timestamp);
        if (errores.getFirst().campo().equals("cadena")) {
            return ResponseEntity.badRequest().body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }
}