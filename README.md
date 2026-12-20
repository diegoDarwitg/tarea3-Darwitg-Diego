# Tarea 3 · Validación de préstamos

**Estudiante:** Diego Darwitg
**GitHub:** [diegoDarwitg](https://github.com/diegoDarwitg)

## Levantar y probar en Windows

Requiere Java 21. Desde PowerShell, ejecuta las pruebas o levanta la API con el Maven Wrapper.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Con el servidor escuchando en el puerto 8080, abre otra terminal:

```powershell
'{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}' | curl.exe --include --header 'Content-Type: application/json' --data-binary '@-' 'http://localhost:8080/api/prestamos/validar'
```

El endpoint devuelve:

- `200` y `valido: true` si todos los campos cumplen las reglas.
- `200` y `valido: false` si hay errores de campo, informados en el orden de la cadena.
- `400` y un único error de campo `cadena` si la cadena no contiene exactamente cinco campos.