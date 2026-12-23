package org.krish.learn.servlet;

import java.sql.SQLException;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Spring MVC endpoints showing JSP views alongside JSON responses. */
@Controller
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /** Server-rendered collection page: GET /spring/customers */
    @GetMapping
    public String customerList(Model model) throws SQLException {
        model.addAttribute("customers", customerService.getAllCustomers());
        return "customer/list";
    }

    /** Server-rendered form: GET /spring/customers/new */
    @GetMapping("/new")
    public String customerForm() {
        return "customer/form";
    }

    /** Form binding: POST /spring/customers */
    @PostMapping
    public String createCustomer(
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("email") String email,
            RedirectAttributes redirectAttributes) throws SQLException {
        Customer customer = new Customer(firstName, lastName, email);
        customerService.insertCustomer(customer);
        redirectAttributes.addFlashAttribute("message", "Customer created successfully.");
        return "redirect:/spring/customers";
    }

    /** JSON collection: GET /spring/customers/api */
    @GetMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Customer> customersJson() throws SQLException {
        return customerService.getAllCustomers();
    }

    /** JSON item: GET /spring/customers/api/123 */
    @GetMapping(value = "/api/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Customer> customerJson(@PathVariable("id") long id) throws SQLException {
        Customer customer = customerService.getCustomerById(id);
        return customer == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(customer);
    }
}
