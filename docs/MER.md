# MER normalizado de VerdeUrbano (Caso 19)

![Modelo entidad-relación](MER.png)

| Tabla | Clave primaria | Relaciones | Propósito |
|---|---|---|---|
| `solicitante` | `codigo` (`ENT-0001`) | 1:N con `solicitud` | Datos de la entidad relacionada |
| `estado` | `id` | 1:N con `solicitud` | Catálogo de Pendiente, En proceso y Finalizada |
| `solicitud` | `codigo` (`JAR-0001`) | N:1 con `solicitante` y `estado` | Atributos comunes de OrdenJardineria |
| `poda` | `solicitud_codigo` | 1:1 con `solicitud` | Plantas y altura |
| `riego` | `solicitud_codigo` | 1:1 con `solicitud` | Sistema y sector |

La relación **Solicitante 1:N Solicitud** permite registrar muchas solicitudes por entidad. La regla R2 limita ese máximo a cinco: el DAO la comprueba dentro de la misma transacción que guarda, bloqueando primero el solicitante.

Separamos Poda y Riego porque tienen campos distintos. Un registro de `solicitud` tiene datos de **solo un subtipo** y la aplicación valida ese criterio. El costo del servicio **no se almacena**: se obtiene mediante el método polimórfico `calcularValor()`.

El esquema está normalizado: valores atómicos, claves primarias simples y datos de solicitantes/estados separados para evitar duplicación.
