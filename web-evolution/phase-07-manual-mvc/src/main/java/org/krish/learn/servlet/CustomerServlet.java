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

public class CustomerServlet extends HttpServlet implements RequestHandler {
	private static final Logger LOGGER = Logger.getLogger(CustomerServlet.class.getName());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	CustomerService customerService;

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		switch (request.getMethod()) {
		case "GET" -> doGet(request, response);
		case "POST" -> doPost(request, response);
		case "PUT" -> doPut(request, response);
		case "DELETE" -> doDelete(request, response);
		default -> {
			response.setHeader("Allow", "GET, POST, PUT, DELETE");
			response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Method not supported for customers.");
		}
		}
	}

	public CustomerServlet() {
		this.customerService = new CustomerService(new CustomerRepository());
	}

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
			request.getRequestDispatcher("/customer-list.jsp").forward(request, response);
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
			request.getRequestDispatcher("/customer-list.jsp").forward(request, response);
		}
	}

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
