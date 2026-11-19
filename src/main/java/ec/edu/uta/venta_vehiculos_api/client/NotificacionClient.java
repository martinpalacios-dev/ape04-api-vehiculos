package ec.edu.uta.venta_vehiculos_api.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import ec.edu.uta.venta_vehiculos_api.dto.NotificacionRequest;
import ec.edu.uta.venta_vehiculos_api.dto.NotificacionResponse;

@Component
public class NotificacionClient {

    private final RestClient restClient;
    private final String key;
    private final String destinatario;

    public NotificacionClient(
            @Value("${servicios.notificaciones.url}") String url,
            @Value("${servicios.notificaciones.key}") String key,
            @Value("${servicios.notificaciones.destinatario}") String destinatario) {

        this.key = key;
        this.destinatario = destinatario;

        // Sin timeouts, una caída de notificaciones colgaría el POST de vehículos
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000);
        fabrica.setReadTimeout(3000);

        this.restClient = RestClient
                .builder()
                .baseUrl(url)
                .requestFactory(fabrica)
                .build();
    }

    public void enviar(
            Integer vehiculoId,
            String tipo,
            String mensaje) {

        NotificacionRequest request =
                new NotificacionRequest(
                        vehiculoId,
                        destinatario,
                        tipo,
                        mensaje
                );

        try {

            NotificacionResponse respuesta =
                    restClient
                            .post()
                            .uri("/api/notificaciones")
                            .header("X-Notificacion-Key", key)
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(request)
                            .retrieve()
                            .body(NotificacionResponse.class);

            if (respuesta != null) {

                System.out.println(
                        "NOTIFICACION: "
                                + respuesta.getMensaje()
                );
            }

        } catch (RestClientException e) {

            System.out.println(
                    "No se pudo contactar con "
                            + "notificaciones-service: "
                            + e.getMessage()
            );
        }
    }
}