
package com.minicrm.contact;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class ContactIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testContactCrudFlow() throws Exception {

        // 1. CREATE
        MvcResult createResult = mockMvc.perform(post("/api/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Integration Test",
                        "email": "integration@example.com",
                        "phone": "1234567890",
                        "address": "123 Test Street",
                        "city": "Kuala Lumpur",
                        "state": "KL",
                        "zip": "50000",
                        "country": "Malaysia"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Integration Test"))
            .andExpect(jsonPath("$.email").value("integration@example.com"))
            .andReturn();

        // Extract the generated ID from the Location response header.
        String location = createResult.getResponse().getHeader("Location");
        String id = location.substring(location.lastIndexOf('/') + 1);

        // 2. READ
        mockMvc.perform(get("/api/contacts/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.name").value("Integration Test"));

        // 3. UPDATE
        MvcResult updateResult = mockMvc.perform(put("/api/contacts/" + id)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "name": "Updated Integration Test",
                "email": "updated@example.com",
                "phone": "1234567890"
            }
            """))
    .andReturn();

    System.out.println("UPDATE STATUS: "
            + updateResult.getResponse().getStatus());

    System.out.println("UPDATE BODY: "
            + updateResult.getResponse().getContentAsString());

    org.junit.jupiter.api.Assertions.assertEquals(
        200, updateResult.getResponse().getStatus()
    );

        // 4. DELETE
        mockMvc.perform(delete("/api/contacts/" + id))
            .andExpect(status().isNoContent());

        // 5. CONFIRM DELETION
        mockMvc.perform(get("/api/contacts/" + id))
            .andExpect(status().isNotFound());
    }
}
