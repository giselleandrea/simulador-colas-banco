# Simulador de colas de un banco

Simula la sala de atención de un banco: los clientes piden un turno y esperan a que los atienda una de las ventanillas abiertas. Usa RabbitMQ para repartir los turnos entre las ventanillas y para mostrar los avisos en los paneles de la sala.

![Un cliente pide tres turnos, dos ventanillas se los reparten y el panel muestra los avisos](docs/simulador.png)

## Cómo funciona

```mermaid
flowchart LR
    C[Cliente] -->|turno| D{{direct_turnos<br/>exchange direct}}
    C -->|aviso| F{{avisos_exchange<br/>exchange fanout}}
    D --> Q[(Cola turnos)]
    Q --> V1[Ventanilla 1]
    Q --> V2[Ventanilla 2]
    F --> P1[Panel de avisos 1]
    F --> P2[Panel de avisos 2]
```

El proyecto muestra dos patrones de mensajería:

- **Cola de trabajo:** las ventanillas comparten una cola y cada turno lo atiende una sola.
- **Publicación y suscripción:** cada panel tiene su propia cola temporal, así que todos reciben todos los avisos.

## Decisiones técnicas

- **Un turno a la vez por ventanilla** (`basicQos(1)`): el siguiente turno pasa a la primera ventanilla que queda libre.
- **Confirmación al terminar la atención** (`basicAck`): si una ventanilla se cierra mientras atiende, RabbitMQ entrega ese turno a otra.
- **Cola durable y turnos persistentes:** los turnos esperan en la cola aunque no haya ventanillas abiertas.
- **Una sola declaración de la cola y los exchanges** (`RabbitMQInitializer`): los programas se pueden abrir en cualquier orden.

## Tecnologías

Java 21, Maven, RabbitMQ 3, Swing y JUnit 5.

## Cómo ejecutarlo

Necesitas Java 21, Maven y Docker.

1. Inicia RabbitMQ y compila:

   ```bash
   docker compose up -d
   mvn clean compile
   ```

2. Abre cada ventana en una terminal distinta. Puedes abrir varias ventanillas y varios paneles.

   ```bash
   mvn exec:java -Dexec.mainClass="com.simulador.banco.ui.ReceptorAvisosUI"
   mvn exec:java -Dexec.mainClass="com.simulador.banco.ui.VentanillaConsumidorUI"
   mvn exec:java -Dexec.mainClass="com.simulador.banco.ui.ClienteProductorUI"
   ```

3. Presiona **Solicitar Turno** en la ventana del cliente. Cada atención dura 3 segundos.

La consola de RabbitMQ está en <http://localhost:15672>, con usuario `guest` y contraseña `guest`.

También hay versiones de consola, sin ventanas: `ReceptorAvisos`, `VentanillaConsumidor`, `ClienteProductor` y `AvisoPublico`, en el paquete `com.simulador.banco`.

### Configuración

Para usar otro servidor de RabbitMQ, define estas variables de entorno:

| Variable | Valor por defecto |
|---|---|
| `RABBITMQ_HOST` | `localhost` |
| `RABBITMQ_PORT` | `5672` |
| `RABBITMQ_USER` | `guest` |
| `RABBITMQ_PASSWORD` | `guest` |

## Pruebas

```bash
docker compose up -d
mvn test
```

Se ejecutan contra RabbitMQ y comprueban que:

- un turno espera hasta que se abre una ventanilla;
- las ventanillas se reparten los turnos sin repetirlos;
- si una ventanilla se cierra, otra atiende su turno;
- todos los paneles reciben cada aviso.

Si RabbitMQ no está disponible, las pruebas se omiten. Cierra las ventanillas antes de ejecutarlas, porque usan la misma cola y la vacían al empezar.

## Limitaciones

- El número de turno es la hora en milisegundos, no un consecutivo.
- El panel avisa cuando se pide un turno; todavía no indica qué ventanilla lo atiende.

## Autora

Giselle Quiceno — [github.com/giselleandrea](https://github.com/giselleandrea)

## Licencia

[MIT](LICENSE)
