package com.campuslab.ms_campuslab_bookings.Config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Topics como código: Spring los crea al arrancar si no existen (no modifica los que ya existen).
 * 3 particiones = hasta 3 consumidores del mismo grupo en paralelo; 3 réplicas con min.insync.replicas=2
 * tolera la caída de 1 broker sin perder mensajes ni dejar de aceptar escrituras.
 */
@Configuration
public class KafkaTopicConfig {

    /** Retención de 7 días: los consumidores (report y audit) ya persisten en su propia base de datos. */
    @Bean
    public NewTopic bookingsEvents() {
        return TopicBuilder.name("campuslab.bookings.events")
                .partitions(3).replicas(3)
                .config("retention.ms", String.valueOf(7L * 24 * 60 * 60 * 1000))
                .config("min.insync.replicas", "2")
                .build();
    }

    /**
     * Retención de 14 días, el doble que el topic de origen: así un mensaje fallido
     * sigue disponible para análisis aunque el original ya se haya borrado.
     */
    @Bean
    public NewTopic bookingsEventsDlt() {
        return TopicBuilder.name("campuslab.bookings.events.DLT")
                .partitions(3).replicas(3)
                .config("retention.ms", String.valueOf(14L * 24 * 60 * 60 * 1000))
                .config("min.insync.replicas", "2")
                .build();
    }
}
