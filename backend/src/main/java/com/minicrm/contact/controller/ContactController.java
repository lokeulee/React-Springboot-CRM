package com.minicrm.contact.controller;

import java.net.URI;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.minicrm.contact.dto.ContactResponse;
import com.minicrm.contact.dto.CreateContactRequest;
import com.minicrm.contact.dto.UpdateContactRequest;
import com.minicrm.contact.service.ContactService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<ContactResponse> createContact(
        @Valid @RequestBody CreateContactRequest request
    ) {
        ContactResponse created = contactService.createContact(request);
    
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
    
        return ResponseEntity
            .created(location)
            .body(created);
    }

    @GetMapping
    public ResponseEntity<List<ContactResponse>> listAll() {
        return ResponseEntity.ok(contactService.listAll());
    }

    @GetMapping("{id}")
    public ResponseEntity<ContactResponse> findById(@PathVariable Long id) {
        return contactService.findContactById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("{id}")
    public ResponseEntity<ContactResponse> updateContact(
        @PathVariable Long id,
        @Valid @RequestBody UpdateContactRequest request
    ) {
        return ResponseEntity.ok(
            contactService.updateContact(id, request)
        );
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        contactService.removeById(id);
        return ResponseEntity.noContent().build();
    }
}
