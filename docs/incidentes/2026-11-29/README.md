# Material del incidente

Datos capturados de un entorno de pruebas con empresas y personas **ficticias**. Empieza por [01-reporte-inicial.md](01-reporte-inicial.md).

| Archivo | Qué es |
|---|---|
| [01-reporte-inicial.md](01-reporte-inicial.md) | El reporte tal como llegó |
| `logs/api-ventana.jsonl` | Todas las líneas de la API (JSON, formato logstash) entre las 03:30:30 y las 03:38:30 (hora de Lima), sin filtrar |
| `metricas/*.csv` | Series de Prometheus de la ventana: una fila cada vez que cambia el valor (paso de 15 s) |
| `metricas/*.json` | Las mismas series completas, con la consulta usada |
| `dashboard/grafana-completo.png` | Tablero «Planilla360 — API» en la ventana (horas de Lima) |
| `correo/mensajes.csv` | Todos los correos salientes capturados esa madrugada |
| `correo/mailpit-bandeja.png` | Vista de la bandeja de pruebas |
| `auditoria/planilla-textiles.json` | Historial de cambios de la planilla de noviembre de Textiles Andinos |
| `auditoria/planilla-la-espiga.json` | Historial de la planilla de noviembre de Panadería La Espiga |
| `datos/planilla-textiles.json` | Planilla, estado de las boletas y lista de boletas, consultados después |

## Notas para leer los datos

- Los logs usan la hora de Lima (`-05:00`). Las respuestas de la API (auditoría, boletas) usan UTC (`Z`): 08:30Z son las 03:30 en Lima.
- Cada petición HTTP tiene un `traceId`; ver `docs/runbooks/logs-por-traceid.md` en el repositorio del api.
- Identificadores de empresa: Textiles Andinos `11111111-1111-4111-8111-111111111111`; Panadería La Espiga `22222222-2222-4222-8222-222222222222`.
- Los contadores de Prometheus son acumulados desde el arranque de la API (03:25, unos minutos antes de la ventana).
- Los mensajes de las colas se consumen en menos tiempo que el intervalo de raspado (15 s).
- Con `jq`: `jq -c 'select(.traceId=="<traceId>")' logs/api-ventana.jsonl`.
