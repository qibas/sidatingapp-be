package io.qibas.sidating_app_be.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

/**
 * Unit tests for the HelloWorldController
 */
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest
@AutoConfigureMockMvc
public class HelloWorldControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Test that the root endpoint returns the hello view
     * with the expected model attributes
     */
    @Test
    public void testHelloWorldEndpoint() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("hello"))
                .andExpect(MockMvcResultMatchers.model().attribute("title", "Spring Boot MVC Introduction"))
                .andExpect(MockMvcResultMatchers.model().attribute("message", "Hello World from Spring Boot MVC!"));
    }   
    
    @Test
    public void testHelloWithPathParamEndpointFirst() throws Exception {
        String name = "Fikar";
        mockMvc.perform(MockMvcRequestBuilders.get("/" + name))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("hello"))
                .andExpect(MockMvcResultMatchers.model().attribute("title", "Spring Boot MVC Introduction"))
                .andExpect(MockMvcResultMatchers.model().attribute("message", "Hello, " + name + "! Welcome to Spring Boot MVC!"));
    }

    @Test
    public void testHelloWithPathParamEndpointSecond() throws Exception {
        String name = "Rayyan";
        mockMvc.perform(MockMvcRequestBuilders.get("/" + name))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("hello"))
                .andExpect(MockMvcResultMatchers.model().attribute("title", "Spring Boot MVC Introduction"))
                .andExpect(MockMvcResultMatchers.model().attribute("message", "Hello, " + name + "! Welcome to Spring Boot MVC!"));
    }
}
