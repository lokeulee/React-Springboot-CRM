package com.minicrm.contact.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.minicrm.contact.dto.CreateContactRequest;
import com.minicrm.contact.dto.UpdateContactRequest;
import com.minicrm.contact.entity.Contact;
import com.minicrm.contact.mapper.ContactMapper;
import com.minicrm.contact.repository.ContactRepository;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public List<Contact> listAll() {
        return contactRepository.findAll();
    }

    public Contact createContact(CreateContactRequest request) {
        Contact contact = ContactMapper.toEntity(request);
        LocalDateTime now = LocalDateTime.now();
        if (contact.getId() == null) {
            contact.setCreatedAt(now);
        }
        contact.setUpdatedAt(now);
        return contactRepository.save(contact);
    }

    public Contact updateContact(Long id, UpdateContactRequest request){

        Contact contact = findContactById(id)
                    .orElseThrow(() -> new RuntimeException("Contact not found"));
        ContactMapper.updateEntity(contact, request);
        LocalDateTime now = LocalDateTime.now();
        contact.setUpdatedAt(now);
        return contactRepository.save(contact);
    }

    public Optional<Contact> findContactById(Long id) {
        return contactRepository.findById(id);
    }

    public void removeById(Long id) {
        System.out.println("Received ID: " + id);

        System.out.println("Exists before: "
            + contactRepository.existsById(id));

        contactRepository.deleteById(id);

        System.out.println("Exists after: "
            + contactRepository.existsById(id));
    }

    public boolean hasId(Long id) {
        return contactRepository.existsById(id);
    }

}
