package org.dikotla.backend.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ExceptionTestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void resourceNotFoundReturnsStandard404Response() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Recipe not found"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void invalidRequestReturnsStandard400Response() throws Exception {
        mockMvc.perform(get("/test/quantity").param("quantity", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid request"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void unexpectedExceptionReturnsStandard500Response() throws Exception {
        mockMvc.perform(get("/test/failure"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

//    @Test
//    void returns400WithConsistentBodyWhenValidationFails() throws Exception {
//        mockMvc.perform(post("/test/validate")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"name\": \"\"}"))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.status").value(400))
//                .andExpect(jsonPath("$.message").isNotEmpty())
//                .andExpect(jsonPath("$.timestamp").exists());
//    }

    @RestController
    @RequestMapping("/test")
    static class ExceptionTestController {

        @GetMapping("/not-found")
        void notFound() {
            throw new ResourceNotFoundException("Recipe not found");
        }

        @GetMapping("/quantity")
        int quantity(@RequestParam int quantity) {
            return quantity;
        }

        @GetMapping("/failure")
        void failure() {
            throw new IllegalStateException("Internal detail");
        }

//        @PostMapping("/test/validate")
//        void validate(@Valid @RequestBody SampleRequest request) {
//        }
//
//        record SampleRequest(@NotBlank(message = "name must not be blank") String name) {}
    }
}
