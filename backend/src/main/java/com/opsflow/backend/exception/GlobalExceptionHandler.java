package com.opsflow.backend.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

import java.util.HashMap;


@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotfound(NotFoundException exception, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(DuplicateException.class)
    public ProblemDetail handleDuplicate(DuplicateException exception, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException exception, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(LoginException.class)
    public ProblemDetail handleLogin(LoginException exception, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(ServiceTakenException.class)
    public ProblemDetail handleServiceTaken(ServiceTakenException exception, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(SignupException.class)
    public ProblemDetail handleSignup(SignupException exception, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(UnauthorizedAccessException.class)
    public ProblemDetail handleUnauthorized(UnauthorizedAccessException exception, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(VerificationException.class)
    public ProblemDetail handleVerification(VerificationException exception, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception, HttpServletRequest httpServletRequest)
    {
        HashMap<String, Object> propsError = new HashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(field-> propsError.put(field.getField(),field.getDefaultMessage()));
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setDetail("Request Validation Error");
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        problem.setProperties(propsError);
        return problem;
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleRole(IllegalArgumentException exception ,HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(DeletionRejectedException.class)
    public ProblemDetail handleRole(DeletionRejectedException exception ,HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(IncidentException.class)
    public ProblemDetail handleRole(IncidentException exception ,HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(exception.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLockingFailureException(OptimisticLockingFailureException exception ,HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail("Resource was modified by another request. Reload and try again.");
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolationException(DataIntegrityViolationException exception ,HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail("The request conflicts with existing data");
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
}
