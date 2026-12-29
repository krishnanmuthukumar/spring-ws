package org.krish.learn.servlet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.hamcrest.Matchers.not;

@WebMvcTest(value = CustomerController.class, properties = {
        "app.security.customer.password=test-customer-password",
        "app.security.admin.password=test-admin-password"
})
@Import({SecurityConfig.class, CorrelationIdFilter.class})
class SecurityConfigTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void anonymousRequestIsRejectedWithCorrelationId() throws Exception {
        mvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("X-Correlation-ID"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.correlationId").value(not("unavailable")));
    }

    @Test
    void customerCanReadButCannotCreateCustomers() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(List.of());
        mvc.perform(get("/api/customers").with(user("reader").roles("CUSTOMER")))
                .andExpect(status().isOk());

        mvc.perform(post("/api/customers")
                        .with(user("reader").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Fictional\",\"lastName\":\"Customer\",\"email\":\"customer@example.test\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void adminCanCreateCustomers() throws Exception {
        when(customerService.insertCustomer(any(Customer.class)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));
        mvc.perform(post("/api/customers")
                        .with(user("writer").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Fictional\",\"lastName\":\"Customer\",\"email\":\"customer@example.test\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void invalidCustomerRequestReturnsDocumentedValidationError() throws Exception {
        mvc.perform(post("/api/customers")
                        .with(user("writer").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\" " +
                                "\",\"lastName\":\"Customer\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("One or more fields are invalid."))
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.correlationId").exists());
    }
}
