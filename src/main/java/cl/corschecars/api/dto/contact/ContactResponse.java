package cl.corschecars.api.dto.contact;

import java.time.Instant;

public record ContactResponse(Long id, Instant receivedAt) {
}
