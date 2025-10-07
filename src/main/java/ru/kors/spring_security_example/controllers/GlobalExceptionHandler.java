package ru.kors.spring_security_example.controllers;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(HttpServletRequest request, Exception ex) {
        String requestUrl = request.getRequestURL().toString();

        if (requestUrl.contains(".well-known") || 
            requestUrl.contains("favicon.ico") ||
            requestUrl.contains("robots.txt") ||
            ex instanceof org.springframework.web.servlet.resource.NoResourceFoundException) {
            return null;
        }
        
        System.err.println("=== GLOBAL EXCEPTION HANDLER ===");
        System.err.println("Request URL: " + requestUrl);
        System.err.println("Request Method: " + request.getMethod());
        System.err.println("Exception Type: " + ex.getClass().getSimpleName());
        System.err.println("Exception Message: " + ex.getMessage());
        System.err.println("Exception Cause: " + (ex.getCause() != null ? ex.getCause().getMessage() : "null"));
        System.err.println("Exception Class: " + ex.getClass().getName());
        System.err.println("Request Parameters: " + request.getQueryString());
        System.err.println("User Agent: " + request.getHeader("User-Agent"));
        System.err.println("Stack Trace:");
        ex.printStackTrace();
        System.err.println("=== END GLOBAL EXCEPTION HANDLER ===");
        
        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("error", "Произошла ошибка: " + ex.getMessage());
        return modelAndView;
    }
}
