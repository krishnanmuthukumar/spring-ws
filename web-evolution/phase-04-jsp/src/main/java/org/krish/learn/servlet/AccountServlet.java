package org.krish.learn.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

public class AccountServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AccountServlet.class.getName());
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");

        List<Accounts> accounts = new ArrayList<>();

        if (id != null && !id.isEmpty()) {
            try {
                Long.parseLong(id);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Invalid Account ID format.");
                return;
            }
            long accountId = Long.parseLong(id);

            String sql = "SELECT * FROM accounts where account_id = ?";

            try (Connection connection = DatabaseConnection.getConnection()) {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, accountId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            LOGGER.log(Level.INFO, "Retrieved account: {0}", result.getString("account_number"));
                            accounts.add(new Accounts(result.getLong("account_id"), result.getString("account_number"),
                                    result.getString("account_type"), result.getLong("balance")));
                        }
                    }
                }
            } catch (IllegalStateException e) {
                LOGGER.log(Level.SEVERE, "Database configuration is missing while retrieving accounts", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter()
                        .println("Database configuration is missing. Check the application server environment.");
                return;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Unable to retrieve accounts", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Unable to retrieve accounts");
                return;
            }

            request.setAttribute("accounts", accounts);
            request.getRequestDispatcher("/account-list.jsp").forward(request, response);
        } else {
            String sql = "SELECT * FROM accounts";
            try (Connection connection = DatabaseConnection.getConnection()) {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    try (ResultSet result = statement.executeQuery()) {
                        while (result.next()) {
                            LOGGER.log(Level.INFO, "Retrieved account: {0}", result.getString("account_number"));
                            accounts.add(new Accounts(result.getLong("account_id"), result.getString("account_number"),
                                    result.getString("account_type"), result.getLong("balance")));
                        }
                    }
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
            request.setAttribute("accounts", accounts);
            request.getRequestDispatcher("/account-list.jsp").forward(request, response);
        }
    }


    @Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		//Read form parameters
		String customerId = request.getParameter("customer_id");
		String accountNumber = request.getParameter("account_number");
		String accountType = request.getParameter("account_type");
		String balance = request.getParameter("balance");

        if(customerId == null || customerId.isEmpty() || accountNumber == null || accountNumber.isEmpty() ||
                accountType == null || accountType.isEmpty() || balance == null || balance.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("All fields are required.");
            return;
        }

        if(Long.parseLong(balance) <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Balance cannot be zero or negative.");
            return;
        }

		String sql = "INSERT INTO accounts (customer_id, account_number, account_type, balance) VALUES (?, ?, ?, ?)";

		try (Connection connection = DatabaseConnection.getConnection()) {
			try (PreparedStatement statement = connection.prepareStatement(sql)) {
				statement.setLong(1, Long.parseLong(customerId));
				statement.setString(2, accountNumber);
				statement.setString(3, accountType);
				statement.setLong(4, Long.parseLong(balance));
				int rowsInserted = statement.executeUpdate();
				if (rowsInserted > 0) {
					//Store data in request attributes
					request.setAttribute("message", "Account added successfully.");
					request.setAttribute("customerId", customerId);
					request.setAttribute("accountNumber", accountNumber);
					request.setAttribute("accountType", accountType);
					request.setAttribute("balance", balance);
				} else {
					response.getWriter().println("Failed to add account.");
                    return;
				}
			}
		} catch (IllegalStateException e) {
			LOGGER.log(Level.SEVERE, "Database configuration is missing while adding a customer", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter()
					.println("Database configuration is missing. Check the application server environment.");
            return;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Unable to add account", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().println("Unable to add account");
            return;
		}
        //Forward to JSP page
        response.sendRedirect(request.getContextPath() + "/accounts");
	}
}
