package cl.corschecars.api.service;

import cl.corschecars.api.dto.contact.ContactRequest;
import cl.corschecars.api.dto.contact.ContactResponse;
import cl.corschecars.api.entity.ContactMessage;
import cl.corschecars.api.repository.ContactMessageRepository;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactService {
    private final ContactMessageRepository repository;

    public ContactService(ContactMessageRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ContactResponse create(ContactRequest request) {
        ContactMessage message = new ContactMessage(
                request.nombre().trim(),
                request.email().trim().toLowerCase(Locale.ROOT),
                request.mensaje().trim());
        ContactMessage saved = repository.save(message);
        return new ContactResponse(saved.getId(), saved.getCreatedAt());
    }
}
