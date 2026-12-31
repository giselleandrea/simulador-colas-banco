package com.simulador.banco;

import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

public class RabbitMQConnection {
    public static Connection getConnection() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(variable("RABBITMQ_HOST", "localhost"));
        factory.setPort(Integer.parseInt(variable("RABBITMQ_PORT", "5672")));
        factory.setUsername(variable("RABBITMQ_USER", "guest"));
        factory.setPassword(variable("RABBITMQ_PASSWORD", "guest"));
        return factory.newConnection();
    }

    private static String variable(String nombre, String valorPorDefecto) {
        String valor = System.getenv(nombre);
        return valor == null || valor.isBlank() ? valorPorDefecto : valor;
    }
}
