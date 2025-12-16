package org.example;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class    ApiClient {

    // Tarea que hace una petición HTTP
    static class ApiRequestTask implements Runnable {
        private final int id;
        private final String url;
        private final String acceptHeader;

        public ApiRequestTask(int id, String url, String acceptHeader) {
            this.id = id;
            this.url = url;
            this.acceptHeader = acceptHeader;
        }

        @Override
        public void run() {
            try {
                // Cada tarea crea su propio cliente (varios clientes “distintos”)
                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Accept", acceptHeader)
                        .build();

                // Aquí uso send síncrono, el paralelismo lo da el pool de hilos
                HttpResponse<String> response =
                        client.send(request, HttpResponse.BodyHandlers.ofString());

                System.out.println("[" + Thread.currentThread().getName() + "] "
                        + "Petición " + id + " (" + acceptHeader + "):");
                System.out.println(response.body());
                System.out.println("-------------------------------------------------");

            } catch (Exception e) {
                System.out.println("Error en la petición " + id + ": " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        String url = "http://localhost:8080/api/message";

        // Creamos un pool de hilos fijo de 4 hilos
        ExecutorService pool = Executors.newFixedThreadPool(4);

        // Lanzamos varias peticiones “a la vez”
        // Por ejemplo 10 peticiones alternando JSON y XML
        int numPeticiones = 10;
        for (int i = 1; i <= numPeticiones; i++) {
            String tipo = (i % 2 == 0) ? "application/json" : "text/xml";
            ApiRequestTask tarea = new ApiRequestTask(i, url, tipo);
            pool.submit(tarea);
        }

        // Cerramos el pool: no acepta más tareas, pero termina las que ya tiene
        pool.shutdown();
        // Esperamos a que terminen (máx 1 minuto)
        if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
            System.out.println("Algunas tareas no han terminado a tiempo.");
        }

        System.out.println("Todas las peticiones han sido procesadas.");
    }
}
