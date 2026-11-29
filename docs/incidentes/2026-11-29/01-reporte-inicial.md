# Incidente en producción: boletas de noviembre de Textiles Andinos

| Campo | Valor |
|---|---|
| Reportado por | RRHH de Textiles Andinos S.A.C. (vía soporte) |
| Fecha y hora del hecho | domingo 29/11/2026, alrededor de las 03:33 (hora de Lima), cierre de mes |
| Severidad provisional | alta (toca la planilla del mes y avisos a trabajadores) |
| Estado | abierto, sin diagnóstico |

## Mensaje de RRHH (Carlos Huamán)

> Hola. Anoche hicimos el cierre de la planilla mensual de noviembre 2026. Calculé la planilla, revisé las validaciones y la cerré. El sistema me confirmó que quedó **Cerrada** y las boletas figuran como enviadas.
>
> Al rato **Miguel Torres** y **Elena Vargas** me escribieron: les llegó **dos veces** el correo «Tu boleta de pago de 2026-11 está disponible». Preguntan si se les va a pagar dos veces o si hay dos boletas distintas. Que yo sepa, a los demás les llegó una sola vez, pero no he preguntado a todos.
>
> Todavía **no registramos el pago**. ¿Podemos pagar con tranquilidad?

## Mensaje de la administradora (Rosa Quispe)

> Revisé la auditoría de la planilla y aparecen **dos registros de cierre**, uno con el usuario de RRHH y otro con el mío. Los dos dicen que la planilla pasó de **Calculada** a **Cerrada**. Yo también le di a cerrar y no me salió ningún error. Entendía que una planilla se cierra una sola vez.

## Nota de soporte

- No hay reportes de otras empresas. Panadería La Espiga también cerró su planilla de noviembre esa madrugada.
- Se adjuntan los registros de la API en JSON, las métricas de Prometheus, una captura del tablero de Grafana, el listado de correos salientes y la auditoría (ver [README.md](README.md)).

## Lo que se pide

1. Diagnóstico: qué pasó, a quién afectó y qué datos quedaron mal (si alguno). Con evidencia.
2. Respuesta para RRHH: si puede pagar y qué debe hacer antes.
3. Reproducirlo en tu máquina.
4. Corrección urgente (hotfix) con una prueba que falle sin ella. Acuerda antes con tu responsable la rama de partida (ver `CONTRIBUTING.md`).
5. Postmortem sin culpa con la plantilla `docs/postmortem/PLANTILLA.md` del repositorio del api.
