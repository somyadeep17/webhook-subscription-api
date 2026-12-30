# Webhook Subscription API

Spring Boot REST API to manage webhook subscriptions (in-memory storage).

    mvn test              # run tests
    mvn spring-boot:run   # start on port 8080

    curl -i -X POST localhost:8080/subscriptions -H "Content-Type: application/json" \
      -d '{"url":"https://example.com/hook","event":"message.created"}'
