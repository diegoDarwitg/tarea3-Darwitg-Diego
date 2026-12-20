package cl.ufro.prestamos;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PrestamoControllerTest {
    @LocalServerPort
    private int puerto;
    private final HttpClient cliente = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void validaSolicitudCorrecta() throws IOException, InterruptedException {
        var respuesta = enviar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17");
        assertEquals(200, respuesta.statusCode());
        var cuerpo = json.readTree(respuesta.body());
        assertTrue(cuerpo.path("valido").asBoolean());
        assertEquals("Préstamo validado correctamente", cuerpo.path("mensaje").asText());
        assertFalse(cuerpo.has("errores"));
        assertDoesNotThrow(() -> java.time.Instant.parse(cuerpo.path("timestamp").asText()));
    }

    @Test
    void devuelveErroresDeCamposEnOrdenConEstado200() throws IOException, InterruptedException {
        var respuesta = enviar("INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-18");
        assertEquals(200, respuesta.statusCode());
        var cuerpo = json.readTree(respuesta.body());
        assertTrue(cuerpo.path("valido").isBoolean());
        assertFalse(cuerpo.path("valido").asBoolean());
        var errores = cuerpo.path("errores");
        assertEquals(2, errores.size());
        assertEquals("rut_usuario", errores.get(0).path("campo").asText());
        assertEquals("Dígito verificador incorrecto", errores.get(0).path("mensaje").asText());
        assertEquals("fecha_devolucion", errores.get(1).path("campo").asText());
        assertEquals("El plazo excede el máximo permitido para el tipo de usuario",
                errores.get(1).path("mensaje").asText());
    }

    @Test
    void devuelveErrorDeCadenaConEstado400() throws IOException, InterruptedException {
        var respuesta = enviar("INF-0042,20.345.678-6,estudiante,2026-11-10");
        assertEquals(400, respuesta.statusCode());
        var cuerpo = json.readTree(respuesta.body());
        assertTrue(cuerpo.path("valido").isBoolean());
        assertFalse(cuerpo.path("valido").asBoolean());
        var errores = cuerpo.path("errores");
        assertEquals(1, errores.size());
        assertEquals("cadena", errores.get(0).path("campo").asText());
        assertEquals("La cadena debe contener exactamente 5 campos", errores.get(0).path("mensaje").asText());
    }

    private HttpResponse<String> enviar(String cadena) throws IOException, InterruptedException {
        var solicitud = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + puerto + "/api/prestamos/validar"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(java.util.Map.of("cadena", cadena))))
                .build();
        return cliente.send(solicitud, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}