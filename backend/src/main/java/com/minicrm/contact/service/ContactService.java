package com.minicrm.contact.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.minicrm.contact.dto.ContactResponse;
import com.minicrm.contact.dto.CreateContactRequest;
import com.minicrm.contact.dto.UpdateContactRequest;
import com.minicrm.contact.entity.Contact;
import com.minicrm.contact.exception.ContactNotFoundException;
import com.minicrm.contact.mapper.ContactMapper;
import com.minicrm.contact.repository.ContactRepository;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public List<ContactResponse> listAll() {
        return contactRepository.findAll()
                .stream()
                .map(ContactMapper::toResponse)
                .toList();
    }

    public ContactResponse createContact(CreateContactRequest request) {
        Contact contact = ContactMapper.toEntity(request);
        LocalDateTime now = LocalDateTime.now();
  
        contact.setCreatedAt(now);
        contact.setUpdatedAt(now);

        Contact savedContact = contactRepository.save(contact);
        return ContactMapper.toResponse(savedContact);
    }

    public ContactResponse updateContact(Long id, UpdateContactRequest request){

        Contact contact = contactRepository.findById(id)
             .orElseThrow(() -> new ContactNotFoundException(id));
        ContactMapper.updateEntity(contact, request);
        LocalDateTime now = LocalDateTime.now();
        contact.setUpdatedAt(now);

        Contact savedContact = contactRepository.save(contact);
        return ContactMapper.toResponse(savedContact);
    }

    public Optional<ContactResponse> findContactById(Long id) {
        return contactRepository.findById(id).map(ContactMapper::toResponse);
    }

    public void removeById(Long id) {
        if (!contactRepository.existsById(id)) {
            throw new ContactNotFoundException(id);
        }
    
        contactRepository.deleteById(id);
    }

    public boolean hasId(Long id) {
        return contactRepository.existsById(id);
    }

}
