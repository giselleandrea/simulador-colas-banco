package com.simulador.banco;

import com.rabbitmq.client.Channel;

import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class VentanillaConsumidor {
    public static final long TIEMPO_ATENCION_MS = 3000;

    public static void main(String[] args) throws Exception {
        Channel channel = RabbitMQConnection.getConnection().createChannel();
        atender(channel, TIEMPO_ATENCION_MS, System.out::println);
        System.out.println("Esperando turnos en Ventanilla...");
    }

    /**
     * Atiende un turno a la vez. El turno se confirma al terminar la atención:
     * si la ventanilla se cierra antes, RabbitMQ lo entrega a otra.
     */
    public static void atender(Channel channel, long tiempoAtencionMs, Consumer<String> informar) throws Exception {
        RabbitMQInitializer.inicializar(channel);
        channel.basicQos(1);

        channel.basicConsume(RabbitMQInitializer.COLA_TURNOS, false, (consumerTag, delivery) -> {
            String turno = new String(delivery.getBody(), StandardCharsets.UTF_8);
            informar.accept("Atendiendo: " + turno);
            try {
                Thread.sleep(tiempoAtencionMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
            informar.accept("Finalizado: " + turno);
        }, consumerTag -> {});
    }
}
