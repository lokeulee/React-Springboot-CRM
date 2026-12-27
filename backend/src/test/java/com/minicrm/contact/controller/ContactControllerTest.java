package com.minicrm.contact.controller;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.junit.jupiter.api.BeforeEach;

import com.minicrm.contact.service.ContactService;
import com.minicrm.exception.GlobalExceptionHandler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;

import com.minicrm.contact.dto.ContactResponse;
import com.minicrm.contact.dto.CreateContactRequest;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;

import com.minicrm.contact.dto.ContactResponse;
import com.minicrm.contact.dto.UpdateContactRequest;
import com.minicrm.contact.exception.ContactNotFoundException;

@ExtendWith(MockitoExtension.class)
public class ContactControllerTest {

    @Mock
    private ContactService contactService;

    @InjectMocks
    private ContactController contactController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .standaloneSetup(contactController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @Test
    void testCreateContact() throws Exception {

        // Arrange: prepare the response that our mocked Service will return.
        ContactResponse response = new ContactResponse(
            1L,
            "John Doe",
            "john.doe@example.com",
            "1234567890",
            "123 Main St",
            "Anytown",
            "CA",
            "12345",
            "USA",
            null,
            null
        );

        // Tell Mockito what the Service should return when createContact() is called.
        when(contactService.createContact(any(CreateContactRequest.class)))
            .thenReturn(response);

        // Act: simulate an HTTP POST request.
        mockMvc.perform(post("/api/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "John Doe",
                        "email": "john.doe@example.com",
                        "phone": "1234567890"
                    }
                    """))

            // Assert: verify the HTTP status and response JSON.
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    void testCreateContactValidationFailure() throws Exception {

        // Act: send a POST request with invalid data.
        mockMvc.perform(post("/api/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "invalid-email",
                        "phone": "123"
                    }
                    """))

            // Assert: validation should reject the request.
            .andExpect(status().isBadRequest())

            // Verify the structured error response.
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Validation Failed"))
            .andExpect(jsonPath("$.message").value("Please check your input"))
            .andExpect(jsonPath("$.fieldErrors.name").exists())
            .andExpect(jsonPath("$.fieldErrors.email").exists())
            .andExpect(jsonPath("$.fieldErrors.phone").exists());
    }

    @Test
    void testGetAllContacts() throws Exception {

        // Arrange: prepare two contacts that the mocked Service will return.
        ContactResponse contact1 = new ContactResponse(
            1L, "John Doe", "john@example.com", "1234567890",
            null, null, null, null, null, null, null
        );

        ContactResponse contact2 = new ContactResponse(
            2L, "Jane Doe", "jane@example.com", "0987654321",
            null, null, null, null, null, null, null
        );

        when(contactService.listAll())
            .thenReturn(List.of(contact1, contact2));

        // Act: simulate GET /api/contacts.
        mockMvc.perform(get("/api/contacts"))

            // Assert: check HTTP status and returned JSON.
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].name").value("John Doe"))
            .andExpect(jsonPath("$[1].name").value("Jane Doe"));

        // Verify that the Service was called once.
        verify(contactService, times(1)).listAll();
    }

    @Test
    void testGetContactById() throws Exception {

        // Arrange: prepare a contact.
        ContactResponse contact = new ContactResponse(
            1L, "John Doe", "john@example.com", "1234567890",
            null, null, null, null, null, null, null
        );

        when(contactService.findContactById(1L))
            .thenReturn(Optional.of(contact));

        // Act: simulate GET /api/contacts/1.
        mockMvc.perform(get("/api/contacts/1"))

            // Assert: verify the response.
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("John Doe"));

        verify(contactService).findContactById(1L);
    }

    @Test
    void testGetContactByIdNotFound() throws Exception {

        // Arrange: simulate a lookup that returns no contact.
        when(contactService.findContactById(999L))
            .thenReturn(Optional.empty());

        // Act: request a nonexistent contact.
        mockMvc.perform(get("/api/contacts/999"))

            // Assert: Controller should return 404.
            .andExpect(status().isNotFound());

        verify(contactService).findContactById(999L);
    }

    @Test
    void testUpdateContact() throws Exception {

        // Arrange: prepare the updated response.
        ContactResponse response = new ContactResponse(
            1L, "John Updated", "john@example.com", "1234567890",
            null, null, null, null, null, null, null
        );

        when(contactService.updateContact(
            eq(1L),
            any(UpdateContactRequest.class)
        )).thenReturn(response);

        // Act: simulate PUT /api/contacts/1.
        mockMvc.perform(put("/api/contacts/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "John Updated",
                        "email": "john@example.com",
                        "phone": "1234567890"
                    }
                    """))

            // Assert: verify the successful update response.
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("John Updated"))
            .andExpect(jsonPath("$.id").value(1));

        verify(contactService).updateContact(
            eq(1L),
            any(UpdateContactRequest.class)
        );
    }

    @Test
    void testUpdateContactValidationFailure() throws Exception {

        // Act: send invalid update data.
        mockMvc.perform(put("/api/contacts/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "invalid-email",
                        "phone": "123"
                    }
                    """))

            // Assert: validation should return 400.
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.fieldErrors.name").exists())
            .andExpect(jsonPath("$.fieldErrors.email").exists())
            .andExpect(jsonPath("$.fieldErrors.phone").exists());

        // The Service should never be called because validation failed first.
        verify(contactService, never())
            .updateContact(any(Long.class), any(UpdateContactRequest.class));
    }

    @Test
    void testUpdateContactNotFound() throws Exception {

        // Arrange: simulate the Service throwing our custom exception.
        when(contactService.updateContact(
            eq(999L),
            any(UpdateContactRequest.class)
        )).thenThrow(new ContactNotFoundException(999L));

        // Act: attempt to update a nonexistent contact.
        mockMvc.perform(put("/api/contacts/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "John Doe",
                        "email": "john@example.com",
                        "phone": "1234567890"
                    }
                    """))

            // Assert: GlobalExceptionHandler should return structured 404.
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Contact not found"));
    }

    @Test
    void testDeleteContact() throws Exception {

        // Act: simulate DELETE /api/contacts/1.
        mockMvc.perform(delete("/api/contacts/1"))

            // Assert: successful deletion returns 204 without a body.
            .andExpect(status().isNoContent());

        verify(contactService).removeById(1L);
    }

    @Test
    void testDeleteContactNotFound() throws Exception {

        // Arrange: simulate the Service throwing ContactNotFoundException.
        org.mockito.Mockito.doThrow(new ContactNotFoundException(999L))
            .when(contactService).removeById(999L);

        // Act: attempt to delete a nonexistent contact.
        mockMvc.perform(delete("/api/contacts/999"))

            // Assert: GlobalExceptionHandler should return 404.
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Contact not found"));
    }
}