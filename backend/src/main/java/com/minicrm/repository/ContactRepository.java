package com.minicrm.repository;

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

    default Contact saveContact(Contact entity) {
        LocalDateTime now = LocalDateTime.now();
        if (entity.getId() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        return save(entity);
    }

    // My Customer Functions
    // default Contact create(Contact contact) {
    //     LocalDateTime now = LocalDateTime.now();
    //     contact.setCreatedAt(now);
    //     contact.setUpdatedAt(now);
    //     return save(contact);
    // }

    // default Contact update(Contact contact) {
    //     contact.setUpdatedAt(LocalDateTime.now());
    //     return save(contact);
    // }

    // From JPA
    default Optional<Contact> findContactById(Long id) {
        return findById(id);
    }

    default List<Contact> listAll() {
        return findAll();
    }

    default void removeById(Long id) {
        deleteById(id);
    }

    default boolean hasId(Long id) {
        return existsById(id);
    }
}
