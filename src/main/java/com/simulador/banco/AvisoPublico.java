package com.simulador.banco;

import com.rabbitmq.client.Channel;

import java.nio.charset.StandardCharsets;

public class AvisoPublico {

    public static void main(String[] args) throws Exception {
        try (var connection = RabbitMQConnection.getConnection();
             Channel channel = connection.createChannel()) {
            RabbitMQInitializer.inicializar(channel);

            String mensaje = "¡Nuevo turno disponible!";
            publicar(channel, mensaje);
            System.out.println("Aviso enviado: " + mensaje);
        }
    }

    public static void publicar(Channel channel, String mensaje) throws Exception {
        channel.basicPublish(RabbitMQInitializer.EXCHANGE_AVISOS, "", null, mensaje.getBytes(StandardCharsets.UTF_8));
    }
}
