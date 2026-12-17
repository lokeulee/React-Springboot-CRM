package com.minicrm.contact.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minicrm.contact.entity.Contact;
import com.minicrm.contact.service.ContactService;

@RestController
@RequestMapping("/api/contacts/")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<Contact> createContact(@RequestBody Contact contact) {
        return ResponseEntity.ok(contactService.saveContact(contact));
    }

    @GetMapping
    public ResponseEntity<List<Contact>> listAll() {
        return ResponseEntity.ok(contactService.listAll());
    }

    @GetMapping("{id}")
    public ResponseEntity<Contact> findById(@PathVariable Long id) {
        return contactService.findContactById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("{id}")
    public ResponseEntity<Contact> saveContact(
        @PathVariable Long id,
        @RequestBody Contact contact) {
            return contactService.findContactById(id)
            .map(existing -> {
                existing.setName(contact.getName());
                existing.setEmail(contact.getEmail());
                existing.setPhone(contact.getPhone());
                existing.setAddress(contact.getAddress());
                existing.setCity(contact.getCity());
                existing.setState(contact.getState());
                existing.setZip(contact.getZip());
                existing.setCountry(contact.getCountry());
            
                return ResponseEntity.ok(
                    contactService.saveContact(existing)
                );
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        contactService.removeById(id);
        return ResponseEntity.noContent().build();
    }
}
