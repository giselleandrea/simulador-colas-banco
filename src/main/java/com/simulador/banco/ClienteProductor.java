package com.simulador.banco;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.MessageProperties;

import java.nio.charset.StandardCharsets;

public class ClienteProductor {

    public static void main(String[] args) throws Exception {
        System.out.println("Turno enviado: " + solicitarTurno());
    }

    /** Publica un turno para las ventanillas y lo anuncia en los paneles de avisos. */
    public static String solicitarTurno() throws Exception {
        try (var connection = RabbitMQConnection.getConnection();
             Channel channel = connection.createChannel()) {
            RabbitMQInitializer.inicializar(channel);

            String mensaje = "Turno: Cliente #" + System.currentTimeMillis();
            channel.basicPublish(RabbitMQInitializer.EXCHANGE_TURNOS, RabbitMQInitializer.CLAVE_TURNO,
                    MessageProperties.PERSISTENT_TEXT_PLAIN, mensaje.getBytes(StandardCharsets.UTF_8));
            AvisoPublico.publicar(channel, mensaje);
            return mensaje;
        }
    }
}
