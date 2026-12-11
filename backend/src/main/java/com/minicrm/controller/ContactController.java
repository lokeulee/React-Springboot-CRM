package com.minicrm.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.minicrm.contact.entity.Contact;
import com.minicrm.service.ContactService;

public class ContactController {
    private final ContactService contactService;
    private static final String prefix = "/api/contacts/";

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping(prefix)
    public ResponseEntity<Contact> createContact(@RequestBody Contact contact) {
        return ResponseEntity.ok(contactService.saveContact(contact));
    }

    @GetMapping(prefix)
    public ResponseEntity<List<Contact>> listAll() {
        return ResponseEntity.ok(contactService.listAll());
    }

    @GetMapping(prefix + "{id}")
    public ResponseEntity<Contact> findById(@PathVariable Long id) {
        return ResponseEntity.ok(contactService.findContactById(id).orElse(null));
    }

    @PutMapping(prefix + "{id}")
    public ResponseEntity<Contact> saveContact(@RequestBody Contact contact) {
        return ResponseEntity.ok(contactService.saveContact(contact));
    }

    @DeleteMapping(prefix + "{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        contactService.removeById(id);
        return ResponseEntity.noContent().build();
    }
}
