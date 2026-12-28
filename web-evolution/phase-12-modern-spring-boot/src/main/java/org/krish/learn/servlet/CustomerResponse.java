package org.krish.learn.servlet;


public record CustomerResponse(long id,
        String firstName,
        String lastName,
        String email) {
}
