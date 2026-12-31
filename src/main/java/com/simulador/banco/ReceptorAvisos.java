package com.simulador.banco;

import com.rabbitmq.client.Channel;

import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class ReceptorAvisos {

    public static void main(String[] args) throws Exception {
        Channel channel = RabbitMQConnection.getConnection().createChannel();
        escuchar(channel, aviso -> System.out.println("Aviso recibido: " + aviso));
        System.out.println("Escuchando avisos...");
    }

    /** Cada receptor crea una cola temporal propia, por eso todos reciben todos los avisos. */
    public static void escuchar(Channel channel, Consumer<String> alRecibir) throws Exception {
        RabbitMQInitializer.inicializar(channel);
        String queueName = channel.queueDeclare().getQueue();
        channel.queueBind(queueName, RabbitMQInitializer.EXCHANGE_AVISOS, "");

        channel.basicConsume(queueName, true, (consumerTag, delivery) ->
                alRecibir.accept(new String(delivery.getBody(), StandardCharsets.UTF_8)), consumerTag -> {});
    }
}
