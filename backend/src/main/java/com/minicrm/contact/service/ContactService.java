package com.minicrm.contact.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.minicrm.contact.entity.Contact;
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

    public Contact saveContact(Contact contact) {
        LocalDateTime now = LocalDateTime.now();
        if (contact.getId() == null) {
            contact.setCreatedAt(now);
        }
        contact.setUpdatedAt(now);
        return contactRepository.save(contact);
    }

    public Optional<Contact> findContactById(Long id) {
        return contactRepository.findById(id);
    }

    public void removeById(Long id) {
        contactRepository.deleteById(id);
    }

    public boolean hasId(Long id) {
        return contactRepository.existsById(id);
    }

}
