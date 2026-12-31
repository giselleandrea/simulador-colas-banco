package com.simulador.banco;

import com.rabbitmq.client.Channel;

/**
 * Único lugar donde se declaran la cola y los exchanges. RabbitMQ rechaza una
 * declaración con propiedades distintas a las existentes, así que todos los
 * programas usan esta y se pueden abrir en cualquier orden.
 */
public class RabbitMQInitializer {
    public static final String EXCHANGE_TURNOS = "direct_turnos";
    public static final String EXCHANGE_AVISOS = "avisos_exchange";
    public static final String COLA_TURNOS = "turnos";
    public static final String CLAVE_TURNO = "turno";

    public static void inicializar(Channel canal) throws Exception {
        // Turnos: exchange directo hacia una cola durable que comparten las ventanillas
        canal.exchangeDeclare(EXCHANGE_TURNOS, "direct", true);
        canal.queueDeclare(COLA_TURNOS, true, false, false, null);
        canal.queueBind(COLA_TURNOS, EXCHANGE_TURNOS, CLAVE_TURNO);

        // Avisos: exchange fanout, cada panel recibe su propia copia
        canal.exchangeDeclare(EXCHANGE_AVISOS, "fanout", true);
    }
}
