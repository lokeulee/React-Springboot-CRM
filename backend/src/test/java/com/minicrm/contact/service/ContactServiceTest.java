package com.minicrm.contact.service;

// JUnit assertions: used to check whether the test results match expectations.
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
// Mockito utilities: used to configure and verify mock behaviour.
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.minicrm.contact.dto.ContactResponse;
import com.minicrm.contact.dto.CreateContactRequest;
import com.minicrm.contact.entity.Contact;
import com.minicrm.contact.exception.ContactNotFoundException;
import com.minicrm.contact.repository.ContactRepository;

// Connects Mockito to JUnit 5.
// This allows Mockito to initialise our @Mock and @InjectMocks fields automatically.
@ExtendWith(MockitoExtension.class)
public class ContactServiceTest {

    // @InjectMocks tells Mockito to create a real ContactService instance
    // and inject its mocked dependencies into it.
    @InjectMocks
    private ContactService contactService;

    // @Mock creates a fake ContactRepository.
    // Calls to this repository will not access the actual MySQL database.
    @Mock
    private ContactRepository contactRepository;

    @Test
    public void testCreateContact() {
        // Arrange: prepare the request data for our test.
        CreateContactRequest request = new CreateContactRequest(
            "John Doe",
            "john.doe@example.com",
            "1234567890",
            "123 Main St",
            "Anytown",
            "CA",
            "12345",
            "USA"
        );

        // Mockito stubbing:
        // when() defines how a mocked method should behave.
        //
        // any(Contact.class) means the mock accepts any Contact object
        // passed into save().
        //
        // thenAnswer() lets us define a custom response based on the
        // actual argument passed into the mocked method.
        when(contactRepository.save(any(Contact.class)))
            .thenAnswer(invocation -> {

                // getArgument(0) retrieves the first argument passed to save().
                Contact contact = invocation.getArgument(0);

                contact.setId(1L);

                return contact;
            });

        // Act: execute the actual ContactService method.
        ContactResponse response = contactService.createContact(request);

        assertEquals("John Doe", response.getName());
        assertEquals("john.doe@example.com", response.getEmail());
        assertEquals("1234567890", response.getPhone());
    }

    @Test
    public void testDeleteContact() {
        Long id = 1L;

        // Tell Mockito to pretend that contact ID 1 exists.
        when(contactRepository.existsById(id)).thenReturn(true);

        contactService.removeById(id);

        verify(contactRepository).deleteById(id);
    }

    @Test
    public void testDeleteContactNotFound() {
        Long id = 999L;

        // Tell Mockito to pretend that contact ID 999 does not exist.
        when(contactRepository.existsById(id)).thenReturn(false);

        // Assert that calling removeById() throws ContactNotFoundException.
        //
        // assertThrows() accepts:
        // 1. The exception type we expect.
        // 2. A lambda containing the code that should throw it.
        assertThrows(
            ContactNotFoundException.class,
            () -> contactService.removeById(id)
        );

        // never() verifies that deleteById() was NOT called.
        // This ensures the Service does not attempt deletion
        // when the contact does not exist.
        verify(contactRepository, never()).deleteById(id);
    }

    @Test
    public void testFindContactById() {
        // Arrange: prepare a Contact Entity.
        Long id = 1L;
        Contact contact = new Contact();
        contact.setId(id);
        contact.setName("John Doe");
        contact.setEmail("john.doe@example.com");

        // Tell Mockito what findById() should return.
        when(contactRepository.findById(id)).thenReturn(Optional.of(contact));

        // Act: call the actual Service method.
        Optional<ContactResponse> response = contactService.findContactById(id);

        // Assert: verify the contact was found and mapped correctly.
        assertTrue(response.isPresent());
        assertEquals("John Doe", response.get().getName());
        assertEquals("john.doe@example.com", response.get().getEmail());

        // Verify that the repository was queried once.
        verify(contactRepository, times(1)).findById(id);
    }

    @Test
    public void testFindContactByIdNotFound() {
        Long id = 999L;

        // Simulate a repository lookup that finds nothing.
        when(contactRepository.findById(id)).thenReturn(Optional.empty());

        // Call the Service.
        Optional<ContactResponse> response = contactService.findContactById(id);

        // Verify the result is empty.
        assertTrue(response.isEmpty());

        // Verify the repository was queried.
        verify(contactRepository).findById(id);
    }

    @Test
    public void testListAllContacts() {
        // Arrange: prepare two Contact Entities.
        Contact contact1 = new Contact();
        contact1.setId(1L);
        contact1.setName("John Doe");

        Contact contact2 = new Contact();
        contact2.setId(2L);
        contact2.setName("Jane Doe");

        when(contactRepository.findAll())
            .thenReturn(List.of(contact1, contact2));

        // Act: retrieve all contacts.
        List<ContactResponse> response = contactService.listAll();

        // Assert: verify the returned list.
        assertEquals(2, response.size());
        assertEquals("John Doe", response.get(0).getName());
        assertEquals("Jane Doe", response.get(1).getName());

        verify(contactRepository).findAll();
    }
}