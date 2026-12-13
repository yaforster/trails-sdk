package io.github.yaforster.trails.adapter.api.rest;

import io.github.yaforster.trails.adapter.api.rest.action.ActionController;
import io.github.yaforster.trails.adapter.api.rest.actionresult.ActionResultController;
import io.github.yaforster.trails.adapter.api.rest.application.ApplicationController;
import io.github.yaforster.trails.adapter.api.rest.artifact.ArtifactController;
import io.github.yaforster.trails.adapter.api.rest.capabilities.CapabilitiesController;
import io.github.yaforster.trails.adapter.api.rest.deployment.DeploymentController;
import io.github.yaforster.trails.adapter.api.rest.element.ElementController;
import io.github.yaforster.trails.adapter.api.rest.print.PrintController;
import io.github.yaforster.trails.adapter.api.rest.stage.StageController;
import io.github.yaforster.trails.adapter.api.rest.testdata.TestDataController;
import io.github.yaforster.trails.adapter.api.rest.testpath.TestPathController;
import io.github.yaforster.trails.adapter.api.rest.testplan.ActionDetailsValidationException;
import io.github.yaforster.trails.adapter.api.rest.testplan.TestPlanController;
import io.github.yaforster.trails.adapter.api.rest.tag.TagController;
import io.github.yaforster.trails.adapter.api.rest.testrun.TestRunController;
import io.github.yaforster.trails.adapter.api.rest.testset.TestSetController;
import io.github.yaforster.trails.adapter.api.rest.user.UserProfileController;
import io.github.yaforster.trails.core.ErrorClassification;
import io.github.yaforster.trails.core.TrailsException;
import io.github.yaforster.trails.core.TagAssignmentException;
import io.github.yaforster.trails.core.TagLabelConflictException;
import io.github.yaforster.trails.core.ValidationViolation;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Maps REST resource failures to safe RFC 9457 problem details.
 */
@RestControllerAdvice(assignableTypes = {ApplicationController.class, ActionController.class, ElementController.class,
        StageController.class, TestDataController.class, DeploymentController.class, TestPlanController.class,
        TestRunController.class, TestSetController.class, TestPathController.class, ActionResultController.class,
        ArtifactController.class, PrintController.class, UserProfileController.class, CapabilitiesController.class,
        TagController.class})
public final class ResourceExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ResourceExceptionHandler.class);

    @ExceptionHandler(ApiRequestValidationException.class)
    ResponseEntity<Map<String, Object>> handleValidation(ApiRequestValidationException exception) {
        return RestProblems.response(HttpStatus.BAD_REQUEST, exception.violations());
    }

    @ExceptionHandler(TagLabelConflictException.class)
    ResponseEntity<Map<String, Object>> handleTagLabelConflict() {
        return RestProblems.response(HttpStatus.CONFLICT, List.of(new ValidationViolation("TAG_LABEL_CONFLICT",
                "A tag with this label already exists, including retired tags.", "/label")));
    }

    @ExceptionHandler(TagAssignmentException.class)
    ResponseEntity<Map<String, Object>> handleTagAssignmentConflict() {
        return RestProblems.response(HttpStatus.CONFLICT, List.of(new ValidationViolation("TAG_ASSIGNMENT_INVALID",
                "Every selected tag must still exist and be active; no assignments were changed.", "/tagIds")));
    }

    @ExceptionHandler(ActionDetailsValidationException.class)
    ResponseEntity<Map<String, Object>> handleActionDetailsValidation(ActionDetailsValidationException exception) {
        return RestProblems.response(HttpStatus.BAD_REQUEST, exception.getValidationViolations());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException exception) {
        return RestProblems.response(HttpStatus.BAD_REQUEST, exception.getConstraintViolations()
                                                                      .stream()
                                                                      .sorted(Comparator.comparing(
                                                                              violation -> violation.getPropertyPath()
                                                                                                    .toString()))
                                                                      .map(this::constraintViolation)
                                                                      .toList());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        return RestProblems.response(HttpStatus.BAD_REQUEST, exception.getBindingResult()
                                                                      .getFieldErrors()
                                                                      .stream()
                                                                      .sorted(Comparator.comparing(
                                                                              FieldError::getField))
                                                                      .map(error -> new ValidationViolation(
                                                                              "REQUEST_CONSTRAINT_VIOLATION",
                                                                              "Request parameter must satisfy the declared constraint.",
                                                                              "/" + error.getField()))
                                                                      .toList());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, Object>> handleUnreadableRequestBody() {
        return RestProblems.response(HttpStatus.BAD_REQUEST, List.of(
                new ValidationViolation("REQUEST_BODY_UNREADABLE", "Request body must be readable JSON.", "/")));
    }

    @ExceptionHandler(TrailsException.class)
    ResponseEntity<Map<String, Object>> handleTrailsFailure(TrailsException exception) {
        int status = determineStatus(exception);
        return RestProblems.response(HttpStatus.valueOf(status));
    }

    private static int determineStatus(TrailsException exception) {
        if (exception.errorClassification() == ErrorClassification.NOT_FOUND) {
            return HttpStatus.NOT_FOUND.value();
        }
        return HttpStatus.INTERNAL_SERVER_ERROR.value();
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    ResponseEntity<Map<String, Object>> handleAuthorizationDenied() {
        return RestProblems.response(HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, Object>> handleStatus(ResponseStatusException exception) {
        int status = exception.getStatusCode()
                              .value();
        return RestProblems.response(HttpStatus.valueOf(status));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, Object>> handleUnexpectedFailure(Exception exception) {
        log.warn("REST resource failure error={}", exception.getClass()
                                                            .getSimpleName());
        return RestProblems.response(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ValidationViolation constraintViolation(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath()
                                       .toString();
        String parameter = propertyPath.substring(propertyPath.lastIndexOf('.') + 1);
        return new ValidationViolation("REQUEST_CONSTRAINT_VIOLATION",
                "Request parameter must satisfy the declared constraint.", "/" + parameter);
    }

}
