package com.minicrm.contact.mapper;

import com.minicrm.contact.dto.ContactResponse;
import com.minicrm.contact.dto.CreateContactRequest;
import com.minicrm.contact.dto.UpdateContactRequest;
import com.minicrm.contact.entity.Contact;

public class ContactMapper {
    public static Contact toEntity(CreateContactRequest request) {
        Contact contact = new Contact();
    
        contact.setName(request.getName());
        contact.setEmail(request.getEmail());
        contact.setPhone(request.getPhone());
        contact.setAddress(request.getAddress());
        contact.setCity(request.getCity());
        contact.setState(request.getState());
        contact.setZip(request.getZip());
        contact.setCountry(request.getCountry());
    
        return contact;
    }

    public static void updateEntity(Contact contact, UpdateContactRequest request) {    
        contact.setName(request.getName());
        contact.setEmail(request.getEmail());
        contact.setPhone(request.getPhone());
        contact.setAddress(request.getAddress());
        contact.setCity(request.getCity());
        contact.setState(request.getState());
        contact.setZip(request.getZip());
        contact.setCountry(request.getCountry());
    }

    public static ContactResponse toResponse(Contact contact) {
        return new ContactResponse(
            contact.getId(),
            contact.getName(),
            contact.getEmail(),
            contact.getPhone(),
            contact.getAddress(),
            contact.getCity(),
            contact.getState(),
            contact.getZip(),
            contact.getCountry(),
            contact.getCreatedAt(),
            contact.getUpdatedAt()
        );
    }
}
