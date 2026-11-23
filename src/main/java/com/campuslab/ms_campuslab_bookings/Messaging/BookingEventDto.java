package com.campuslab.ms_campuslab_bookings.Messaging;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Evento de reserva del tópico campuslab.bookings.events.
 * La key del mensaje es bookingId: todos los cambios de una reserva van a la misma partición y se leen en orden.
 */
public record BookingEventDto(
        String eventId,
        String type,
        String bookingId,
        String resourceId,
        String studentId,
        String status,
        String from,
        String to,
        String occurredAt) {

    public String toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("eventId", eventId);
        m.put("type", type);
        m.put("bookingId", bookingId);
        m.put("resourceId", resourceId);
        m.put("studentId", studentId);
        m.put("status", status);
        m.put("from", from);
        m.put("to", to);
        m.put("occurredAt", occurredAt);
        return JsonUtil.toJson(m);
    }

    /** Lanza IllegalArgumentException si el JSON es inválido o faltan campos obligatorios (va directo a la DLT). */
    public static BookingEventDto fromJson(String json) {
        if (json == null) {
            throw new IllegalArgumentException("El evento de reserva viene vacío");
        }
        Map<String, Object> m;
        try {
            m = JsonUtil.parse(json);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("El evento no es JSON válido: " + e.getMessage());
        }
        BookingEventDto dto = new BookingEventDto(s(m, "eventId"), s(m, "type"), s(m, "bookingId"),
                s(m, "resourceId"), s(m, "studentId"), s(m, "status"), s(m, "from"), s(m, "to"), s(m, "occurredAt"));
        if (dto.bookingId() == null || dto.status() == null) {
            throw new IllegalArgumentException("Al evento le falta bookingId o status");
        }
        return dto;
    }

    private static String s(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : String.valueOf(v);
    }
}
