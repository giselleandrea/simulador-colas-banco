package com.simulador.banco.ui;

import com.rabbitmq.client.Channel;
import com.simulador.banco.RabbitMQConnection;
import com.simulador.banco.ReceptorAvisos;

import javax.swing.*;
import java.awt.*;

public class ReceptorAvisosUI {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Panel de Avisos Públicos");
        JTextArea area = new JTextArea(10, 40);
        area.setEditable(false);
        area.setFont(new Font("Arial", Font.PLAIN, 14));
        area.setBackground(new Color(245, 245, 245));
        area.setForeground(Color.DARK_GRAY);

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(211, 211, 211)));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton button = new JButton("Cerrar");
        button.addActionListener(e -> System.exit(0));
        panel.add(button, BorderLayout.SOUTH);

        frame.add(panel);
        frame.setSize(500, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        try {
            Channel channel = RabbitMQConnection.getConnection().createChannel();
            ReceptorAvisos.escuchar(channel,
                    aviso -> SwingUtilities.invokeLater(() -> area.append("Aviso recibido: " + aviso + "\n")));
            area.append("Esperando avisos públicos...\n");
        } catch (Exception ex) {
            area.append("No se pudo conectar con RabbitMQ: " + ex.getMessage() + "\n");
        }
    }
}
