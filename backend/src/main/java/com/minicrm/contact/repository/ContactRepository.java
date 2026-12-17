package com.minicrm.contact.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minicrm.contact.entity.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    // I am relearning template from my C++ days
    // default <S extends Contact> S saveContact(S entity) {
    //     LocalDateTime now = LocalDateTime.now();
    //     if (entity.getId() == null) {
    //         entity.setCreatedAt(now);
    //     }
    //     entity.setUpdatedAt(now);
    //     return save(entity);
    // }
}
