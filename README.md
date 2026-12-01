# SafetyNet Alerts

## Requirements

- JDK 25 LTS
- Maven 3.10

## Testing

1. `mvn verify` to run tests and generate a JaCoCo report in [/target/site/jacoco/index.html](/target/site/jacoco/index.html)
2. `mvn site` to generate project site (including Surefire test report) in [/target/site/index.html](/target/site/index.html)

## Running

`mvn spring-boot:run` to run the app on [localhost:8080](http://localhost:8080) (redirects to Swagger UI)

Swagger UI is accessible at [localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
