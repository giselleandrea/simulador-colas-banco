package com.simulador.banco;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Pruebas contra un RabbitMQ real. Si no hay ninguno disponible, se omiten. */
class SimuladorColasTest {
    private final List<Connection> conexiones = new ArrayList<>();

    @BeforeEach
    void vaciarCola() throws Exception {
        Channel canal;
        try {
            canal = abrirCanal();
        } catch (java.io.IOException e) {
            assumeTrue(false, "RabbitMQ no está disponible: " + e.getMessage());
            return;
        }
        RabbitMQInitializer.inicializar(canal);
        canal.queuePurge(RabbitMQInitializer.COLA_TURNOS);
    }

    @AfterEach
    void cerrarConexiones() throws Exception {
        for (Connection conexion : conexiones) {
            if (conexion.isOpen()) conexion.close();
        }
    }

    @Test
    void elTurnoEsperaHastaQueAbreUnaVentanilla() throws Exception {
        String turno = ClienteProductor.solicitarTurno();
        BlockingQueue<String> ventanilla = abrirVentanilla(0);

        assertEquals("Atendiendo: " + turno, esperar(ventanilla));
        assertEquals("Finalizado: " + turno, esperar(ventanilla));
    }

    @Test
    void lasVentanillasSeRepartenLosTurnosSinRepetirlos() throws Exception {
        BlockingQueue<String> primera = abrirVentanilla(200);
        BlockingQueue<String> segunda = abrirVentanilla(200);
        String turnoA = ClienteProductor.solicitarTurno();
        Thread.sleep(5);
        String turnoB = ClienteProductor.solicitarTurno();

        List<String> atendidos = List.of(esperar(primera), esperar(segunda));

        assertTrue(atendidos.contains("Atendiendo: " + turnoA));
        assertTrue(atendidos.contains("Atendiendo: " + turnoB));
    }

    @Test
    void siUnaVentanillaSeCierraOtraAtiendeSuTurno() throws Exception {
        BlockingQueue<String> primera = abrirVentanilla(60_000);
        Connection conexionPrimera = conexiones.get(conexiones.size() - 1);
        String turno = ClienteProductor.solicitarTurno();
        assertEquals("Atendiendo: " + turno, esperar(primera));

        conexionPrimera.abort(1000);
        BlockingQueue<String> segunda = abrirVentanilla(0);

        assertEquals("Atendiendo: " + turno, esperar(segunda));
    }

    @Test
    void todosLosPanelesRecibenElAviso() throws Exception {
        BlockingQueue<String> panelUno = abrirPanel();
        BlockingQueue<String> panelDos = abrirPanel();

        String turno = ClienteProductor.solicitarTurno();

        assertEquals(turno, esperar(panelUno));
        assertEquals(turno, esperar(panelDos));
    }

    private Channel abrirCanal() throws Exception {
        Connection conexion = RabbitMQConnection.getConnection();
        conexiones.add(conexion);
        return conexion.createChannel();
    }

    private BlockingQueue<String> abrirVentanilla(long tiempoAtencionMs) throws Exception {
        BlockingQueue<String> mensajes = new LinkedBlockingQueue<>();
        VentanillaConsumidor.atender(abrirCanal(), tiempoAtencionMs, mensajes::add);
        return mensajes;
    }

    private BlockingQueue<String> abrirPanel() throws Exception {
        BlockingQueue<String> avisos = new LinkedBlockingQueue<>();
        ReceptorAvisos.escuchar(abrirCanal(), avisos::add);
        return avisos;
    }

    private String esperar(BlockingQueue<String> mensajes) throws InterruptedException {
        String mensaje = mensajes.poll(5, TimeUnit.SECONDS);
        assertNotNull(mensaje, "No llegó ningún mensaje en 5 segundos");
        return mensaje;
    }
}
