package demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(SubscriptionController.class)
class SubscriptionControllerTest {
    @Autowired MockMvc mvc;

    private MockHttpServletRequestBuilder create(String url) {
        return post("/subscriptions").contentType("application/json")
                .content("{\"url\":\"" + url + "\",\"event\":\"message.created\"}");
    }

    @Test void createsThenRejectsDuplicate() throws Exception {
        mvc.perform(create("https://example.com/a")).andExpect(status().isCreated());
        mvc.perform(create("https://example.com/a")).andExpect(status().isConflict());
    }

    @Test void rejectsNonHttpsUrl() throws Exception {
        mvc.perform(create("http://example.com/b")).andExpect(status().isBadRequest());
    }

    @Test void unknownIdIsNotFound() throws Exception {
        mvc.perform(get("/subscriptions/missing")).andExpect(status().isNotFound());
        mvc.perform(delete("/subscriptions/missing")).andExpect(status().isNotFound());
    }
}
