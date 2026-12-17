
package com.retailhub.api.controller;

import com.retailhub.domain.exception.BusinessException;
import com.retailhub.domain.exception.ResourceNotFoundException;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("test")
@RequestMapping("/api/v1/test-exceptions")
class ExceptionTestController {

    @GetMapping("/business")
    public void throwBusinessException() {
        throw new BusinessException(
                "Product stock is insufficient"
        );
    }

    @GetMapping("/not-found")
    public void throwResourceNotFoundException() {
        throw new ResourceNotFoundException(
                "Product with ID 999 was not found"
        );
    }

    @GetMapping("/unexpected")
    public void throwUnexpectedException() {
        throw new IllegalStateException(
                "Simulated internal system failure"
        );
    }

}
