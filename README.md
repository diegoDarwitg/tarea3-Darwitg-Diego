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
## Informe SonarQube

**Proyecto:** Tarea 3 Diego Darwitg. **Rama analizada:** `develop`. La cobertura se obtuvo con JaCoCo.

La línea base corresponde al commit `745a7e1`. Las correcciones están integradas en `cf00d06`; las 19 pruebas pasaron después de aplicarlas. El análisis final se ejecutó sobre develop tras integrar las correcciones, con SonarQube en Standard Experience. La cobertura bajó de 93,1 % a 91,9 %, pero sigue sobre el mínimo exigido.

| Métrica | Antes | Después |
| --- | ---: | ---: |
| Bugs | 1 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 93,1 % | 91,9 % |
| Code Smells | 9 | 0 |

| Commit | Problema reportado por SonarQube | Cambio realizado |
| --- | --- | --- |
| [`645e678`](https://github.com/diegoDarwitg/tarea3-Darwitg-Diego/commit/645e6780dcdd0e980f01ffdb4725d3576a2d372f) | Se ignoraba el retorno de `readLine()`, se repetía el literal `fecha_devolucion`, los patrones usaban clases de dígitos redundantes y el controlador no especificaba la zona horaria. | Se valida el encabezado de `libros.csv`, se reutiliza una constante, se simplifican las expresiones regulares y se indica explícitamente la zona horaria del sistema. |
