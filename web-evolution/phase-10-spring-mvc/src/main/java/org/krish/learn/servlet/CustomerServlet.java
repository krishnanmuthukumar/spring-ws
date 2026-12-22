package org.krish.learn.servlet;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Customer request handlers; the dispatcher is responsible for sending their results. */
public class CustomerServlet {
    
    private final CustomerService customerService;

    public CustomerServlet(CustomerService customerService) {
        this.customerService = customerService;
    }


    /** Lists all customers or returns one matching the optional id query parameter. */
    public HandlerResult handleGet(HandlerContext context) throws Exception {
        String id = context.request().getParameter("id");
        List<Customer> customers;
        if (id == null || id.isBlank()) {
            customers = customerService.getAllCustomers();
        } else {
            Customer customer = customerService.getCustomerById(parseId(id, "Customer"));
            if (customer == null) {
                throw new RequestFailure(HttpServletResponse.SC_NOT_FOUND, "Customer not found.");
            }
            customers = List.of(customer);
        }
        return HandlerResult.view("customer-list", Map.of("customers", customers));
    }

    /** Validates the form and creates a customer. */
    public HandlerResult handlePost(HandlerContext context) throws Exception {
        HttpServletRequest request = context.request();
        String firstName = required(request, "first_name");
        String lastName = required(request, "last_name");
        String email = required(request, "email");
        customerService.insertCustomer(new Customer(firstName, lastName, email));
        return HandlerResult.text(HttpServletResponse.SC_OK, "Customer added successfully.");
    }

    /** Validates the form and updates the selected customer. */
    public HandlerResult handlePut(HandlerContext context) throws Exception {
        HttpServletRequest request = context.request();
        long id = parseId(required(request, "id"), "Customer");
        Customer customer = new Customer(required(request, "first_name"),
                required(request, "last_name"), required(request, "email"));
        customer.setCustomerId(id);
        if (!customerService.updateCustomer(customer)) {
            throw new RequestFailure(HttpServletResponse.SC_NOT_FOUND, "Customer not found.");
        }
        return HandlerResult.text(HttpServletResponse.SC_OK, "Customer updated successfully.");
    }

    /** Validates the identifier and deletes the selected customer. */
    public HandlerResult handleDelete(HandlerContext context) throws Exception {
        long id = parseId(required(context.request(), "id"), "Customer");
        if (!customerService.deleteCustomer(id)) {
            throw new RequestFailure(HttpServletResponse.SC_NOT_FOUND, "Customer not found.");
        }
        return HandlerResult.text(HttpServletResponse.SC_OK, "Customer deleted successfully.");
    }

    /** Reads a nonblank form value or throws a client-safe HTTP 400 failure. */
    private static String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new RequestFailure(HttpServletResponse.SC_BAD_REQUEST, name + " is required.");
        }
        return value.trim();
    }

    /** Parses a positive identifier or throws a client-safe HTTP 400 failure. */
    private static long parseId(String value, String entity) {
        try {
            long id = Long.parseLong(value.trim());
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // The dispatcher will send the validation message below as HTTP 400.
        }
        throw new RequestFailure(HttpServletResponse.SC_BAD_REQUEST, "Invalid " + entity + " ID.");
    }
}
