package org.krish.learn.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

public class CustomerServlet extends HttpServlet {
	private static final Logger LOGGER = Logger.getLogger(CustomerServlet.class.getName());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	CustomerService customerService;

	/** Builds the customer business service used by all customer routes. */
	public CustomerServlet() {
		this.customerService = new CustomerService(new CustomerRepository());
	}

	/** Runs customer listing and returns the logical name of its view, if successful. */
	public String handleGet(HandlerContext context) throws ServletException, IOException {
		doGet(context.request(), context.response());
		return (String) context.request().getAttribute(ManualDispatcherServlet.VIEW_NAME_ATTRIBUTE);
	}

	/** Runs customer creation; the method writes its own success or error response. */
	public String handlePost(HandlerContext context) throws ServletException, IOException {
		doPost(context.request(), context.response());
		return null;
	}

	/** Runs customer update; the method writes its own success or error response. */
	public String handlePut(HandlerContext context) throws ServletException, IOException {
		doPut(context.request(), context.response());
		return null;
	}

	/** Runs customer deletion; the method writes its own success or error response. */
	public String handleDelete(HandlerContext context) throws ServletException, IOException {
		doDelete(context.request(), context.response());
		return null;
	}

	/** Loads customers and places them on the request for the dispatcher-resolved JSP. */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String id = request.getParameter("id");
		List<Customer> customers = new ArrayList<>();
		if (id != null && !id.isBlank()) {

			long customerId;
			try {
				customerId = Long.parseLong(id.trim());
			} catch (NumberFormatException e) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				response.getWriter().println("Invalid customer ID format.");
				return;
			}

			if (customerId <= 0) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				response.getWriter().println("Customer ID must be a positive integer.");
				return;
			}

			try {
				Customer customer = customerService.getCustomerById(customerId);
				if (customer != null) {
					customers.add(customer);
				} else {
					response.setStatus(HttpServletResponse.SC_NOT_FOUND);
					response.getWriter().println("Customer not found.");
					return;
				}
			} catch (IllegalStateException e) {
				LOGGER.log(Level.SEVERE, "Database configuration is missing while retrieving customers", e);
				response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				response.getWriter()
						.println("Database configuration is missing. Check the application server environment.");
				return;
			} catch (SQLException e) {
				LOGGER.log(Level.SEVERE, "Unable to retrieve customers", e);
				response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				response.getWriter().println("Unable to retrieve customers");
				return;
			}
			request.setAttribute("customers", customers);
			request.setAttribute(ManualDispatcherServlet.VIEW_NAME_ATTRIBUTE, "customer-list");
		} else {
			try {
				customers = customerService.getAllCustomers();
			} catch (IllegalStateException e) {
				LOGGER.log(Level.SEVERE, "Database configuration is missing while retrieving customers", e);
				response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				response.getWriter()
						.println("Database configuration is missing. Check the application server environment.");
				return;
			} catch (SQLException e) {
				LOGGER.log(Level.SEVERE, "Unable to retrieve customers", e);
				response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				response.getWriter().println("Unable to retrieve customers");
				return;
			}
			request.setAttribute("customers", customers);
			request.setAttribute(ManualDispatcherServlet.VIEW_NAME_ATTRIBUTE, "customer-list");
		}
	}

	/** Validates form fields and creates one customer. */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// Read form parameters
		String firstName = request.getParameter("first_name");
		String lastName = request.getParameter("last_name");
		String email = request.getParameter("email");

		if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank() || email == null
				|| email.isBlank()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("All fields are required.");
			return;
		}

		try {
			Customer customer = new Customer(firstName, lastName, email);
			customerService.insertCustomer(customer);
		} catch (IllegalArgumentException e) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println(e.getMessage());
			return;
		} catch (IllegalStateException e) {
			LOGGER.log(Level.SEVERE, "Database configuration is missing while adding a customer", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter()
					.println("Database configuration is missing. Check the application server environment.");
			return;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Unable to add customer", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().println("Unable to add customer");
			return;
		}
		response.getWriter().println("Customer added successfully.");
	}

	/** Validates the identifier and fields, then updates the requested customer. */
	@Override
	protected void doPut(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String id = request.getParameter("id");
		String firstName = request.getParameter("first_name");
		String lastName = request.getParameter("last_name");
		String email = request.getParameter("email");

		if (id == null || id.isBlank()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Customer ID is required for update.");
			return;
		}

		if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank() || email == null
				|| email.isBlank()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("All fields are required.");
			return;
		}

		

		long customerId;
		try {
			customerId = Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Invalid customer ID format.");
			return;
		}

		if (customerId <= 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Customer ID must be a positive integer.");
			return;
		}

		try {
			Customer customer = new Customer(firstName, lastName, email);
			customer.setCustomerId(customerId);
			boolean updated = customerService.updateCustomer(customer);
			if (!updated) {
				response.setStatus(HttpServletResponse.SC_NOT_FOUND);
				response.getWriter().println("Customer not found.");
				return;
			}
		} catch (IllegalArgumentException e) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println(e.getMessage());
			return;
		} catch (IllegalStateException e) {
			LOGGER.log(Level.SEVERE, "Database configuration is missing while updating a customer", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter()
					.println("Database configuration is missing. Check the application server environment.");
			return;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Unable to update customer", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().println("Unable to update customer");
			return;
		}
		response.getWriter().println("Customer updated successfully.");
	}

	/** Validates the identifier, then deletes the requested customer. */
	@Override
	protected void doDelete(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String id = request.getParameter("id");

		if (id == null || id.isBlank()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Customer ID is required for deletion.");
			return;
		}

		long customerId;
		try {
			customerId = Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Invalid customer ID format.");
			return;
		}

		if (customerId <= 0) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().println("Customer ID must be a positive integer.");
			return;
		}

		try {
			boolean deleted = customerService.deleteCustomer(customerId);
			if (!deleted) {
				response.setStatus(HttpServletResponse.SC_NOT_FOUND);
				response.getWriter().println("Customer not found.");
				return;
			}
		} catch (IllegalStateException e) {
			LOGGER.log(Level.SEVERE, "Database configuration is missing while deleting a customer", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter()
					.println("Database configuration is missing. Check the application server environment.");
			return;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Unable to delete customer", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().println("Unable to delete customer");
			return;
		}
		response.getWriter().println("Customer deleted successfully.");
	}

	
}
