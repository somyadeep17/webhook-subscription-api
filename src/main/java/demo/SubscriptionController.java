package demo;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {
    public record Request(String url, String event) {}
    public record Subscription(String id, String url, String event) {}

    private final Map<String, Subscription> store = new ConcurrentHashMap<>();

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Subscription create(@RequestBody Request r) {
        if (r.url() == null || !r.url().startsWith("https://") || r.event() == null || r.event().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "https url and event are required");
        }
        // Same url and event always give the same id, so duplicates are caught atomically.
        String id = UUID.nameUUIDFromBytes((r.url() + "|" + r.event()).getBytes()).toString();
        Subscription s = new Subscription(id, r.url(), r.event());
        if (store.putIfAbsent(id, s) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "already subscribed");
        }
        return s;
    }

    @GetMapping
    public Collection<Subscription> list() {
        return store.values();
    }

    @GetMapping("/{id}")
    public Subscription get(@PathVariable String id) {
        Subscription s = store.get(id);
        if (s == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return s;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        if (store.remove(id) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
