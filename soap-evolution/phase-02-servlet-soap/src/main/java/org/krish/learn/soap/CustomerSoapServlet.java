package org.krish.learn.soap;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = "/customer-service")
public final class CustomerSoapServlet extends HttpServlet {
    private transient SoapMessageProcessor processor;

    @Override
    public void init() throws ServletException {
        processor = new SoapMessageProcessor(new CustomerService());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/xml");
        SoapMessageProcessor.Result result = processor.process(request.getInputStream());
        response.setStatus(result.status());
        response.getWriter().write(result.body());
    }
}
