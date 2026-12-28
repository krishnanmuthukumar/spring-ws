package org.krish.learn.servlet;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Spring MVC endpoints showing JSP views alongside JSON responses. */
@Controller
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * JSON create route, used to demonstrate @ControllerAdvice validation errors.
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<CustomerResponse> createCustomerJson(@Valid @RequestBody CustomerForm form)
            throws SQLException {
        Customer customer = new Customer(form.getFirstName(), form.getLastName(), form.getEmail());
        Optional<Customer> insertedCustomer = customerService.insertCustomer(customer);
        return ResponseEntity.status(201).body(toResponse(insertedCustomer.get()));
    }

    /** JSON collection: GET /customers/api */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<CustomerResponse> customersJson() throws SQLException {
        return customerService.getAllCustomers().stream().map(c -> toResponse(c)).toList();
    }

    /** JSON item: GET /customers/api/123 */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<CustomerResponse> customerJson(@PathVariable("id") long id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive.");
        }
        Customer customer = customerService.getCustomerById(id);
        return customer == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(toResponse(customer));
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getCustomerId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail());
    }
}
