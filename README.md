# CodedX SSO Demo Application

A complete Spring Boot demo application showcasing the integration with CodedX Single Sign-On SDK. This application demonstrates how to implement user authentication, registration, and account management using the CodedX SSO service.

## Features

- **User Registration** - Create new user accounts with email/phone verification
- **Account Verification** - Verify accounts using codes sent via email/SMS
- **User Authentication** - Login with email or phone number
- **Token Management** - Refresh, validate, and logout sessions
- **Profile Management** - Retrieve user information
- **Security** - IP tracking and user agent validation
- **RESTful API** - Clean, well-documented endpoints
- **Swagger Documentation** - Interactive API documentation

## Prerequisites

- Java 17 or higher
- Maven 3.6+ or Gradle 7+
- CodedX SSO service credentials
- Spring Boot 3.0+

## Installation

### 1. Clone the Repository

```bash
git clone https://github.com/martourez21/codedx-sso-demo.git
cd codedx-sso-demo
```

### 2. Configure Application Properties

Create `application.yml` in `src/main/resources`:

```yaml
# CodedX SSO Configuration
codedx:
  sso:
    base-url: ${SSO_BASE_URL:https://sso.yourcompany.com/api/sso}
    api-key: ${SSO_API_KEY}
    api-secret: ${SSO_API_SECRET}
    client-app-id: ${SSO_CLIENT_APP_ID}
    connect-timeout: 5000
    read-timeout: 10000
    enable-logging: true

# Server Configuration
server:
  port: 8080
  servlet:
    context-path: /demo

# Spring Configuration
spring:
  application:
    name: codedx-sso-demo
  jackson:
    time-zone: UTC
    date-format: yyyy-MM-dd'T'HH:mm:ss.SSS'Z'

# Logging Configuration
logging:
  level:
    com.codedstreams.codedx: DEBUG
    com.codedstreams.codedx.demo: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

### 3. Set Environment Variables

```bash
export SSO_API_KEY=your-api-key
export SSO_API_SECRET=your-api-secret
export SSO_CLIENT_APP_ID=your-client-app-id
export SSO_BASE_URL=https://sso.yourcompany.com/api/sso
```

## Quick Start

### 1. Build the Application

```bash
# Using Maven
mvn clean install

# Using Gradle
gradle build
```

### 2. Run the Application

```bash
# Using Maven
mvn spring-boot:run

# Using Gradle
gradle bootRun

# Or run the JAR file
java -jar target/codedx-sso-demo-1.0.0.jar
```

### 3. Access the Application

- **Application**: http://localhost:8080/demo
- **Swagger UI**: http://localhost:8080/demo/swagger-ui.html
- **API Documentation**: http://localhost:8080/demo/v3/api-docs

## API Endpoints

### Authentication Endpoints

| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| `POST` | `/api/auth/register` | Register new user | None |
| `POST` | `/api/auth/login` | Authenticate user | None |
| `POST` | `/api/auth/refresh` | Refresh access token | None |
| `POST` | `/api/auth/logout` | Logout user | Bearer Token |
| `GET` | `/api/auth/profile` | Get user profile | Bearer Token |
| `GET` | `/api/auth/validate` | Validate token | Bearer Token |
| `POST` | `/api/auth/verify` | Verify account | None |
| `POST` | `/api/auth/resend-verification` | Resend verification code | None |

## Complete Usage Examples

### 1. User Registration Flow

#### Step 1: Register a New User

```bash
curl -X POST "http://localhost:8080/demo/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "phoneNumber": "+1234567890",
    "password": "securePassword123"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Registration successful. Please check your email for verification.",
  "data": null,
  "timestamp": "2024-01-20T10:30:00.000Z"
}
```

#### Step 2: Verify Account

```bash
curl -X POST "http://localhost:8080/demo/api/auth/verify?code=123456&identifier=user@example.com" \
  -H "Content-Type: application/json"
```

**Response:**
```json
{
  "success": true,
  "message": "Account verified successfully! You can now login.",
  "data": null,
  "timestamp": "2024-01-20T10:35:00.000Z"
}
```

#### Step 3: Resend Verification Code (if needed)

```bash
curl -X POST "http://localhost:8080/demo/api/auth/resend-verification?identifier=user@example.com" \
  -H "Content-Type: application/json"
```

### 2. User Authentication Flow

#### Login with Email/Phone

```bash
curl -X POST "http://localhost:8080/demo/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "user@example.com",
    "password": "securePassword123"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "id": "user-123",
      "email": "user@example.com",
      "phoneNumber": "+1234567890",
      "emailVerified": true,
      "phoneVerified": true,
      "createdAt": "2024-01-20T10:30:00.000Z",
      "lastLogin": "2024-01-20T10:40:00.000Z"
    }
  },
  "timestamp": "2024-01-20T10:40:00.000Z"
}
```

### 3. Authenticated Operations

#### Get User Profile

```bash
curl -X GET "http://localhost:8080/demo/api/auth/profile" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..."
```

#### Validate Token

```bash
curl -X GET "http://localhost:8080/demo/api/auth/validate" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..."
```

#### Refresh Token

```bash
curl -X POST "http://localhost:8080/demo/api/auth/refresh?refreshToken=eyJhbGciOiJIUzI1NiIs..." \
  -H "Content-Type: application/json"
```

#### Logout

```bash
curl -X POST "http://localhost:8080/demo/api/auth/logout" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..."
```

## Spring Boot Configuration

### Main Application Class

```java
package com.codedstreams.codedx.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CodedxSsoDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(CodedxSsoDemoApplication.class, args);
    }
}
```

### SSO Configuration

```java
package com.codedstreams.codedx.demo.config;

import com.codedstreams.codedx.sso.sdk.CodedxSsoSdk;
import com.codedstreams.codedx.sso.sdk.config.SsoConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SsoConfiguration {

    @Bean
    @ConfigurationProperties(prefix = "codedx.sso")
    public SsoConfig ssoConfig() {
        return new SsoConfig();
    }

    @Bean
    public CodedxSsoSdk codedxSsoSdk(SsoConfig ssoConfig) {
        return CodedxSsoSdk.create(ssoConfig);
    }
}
```

## Request/Response Models

### Login Request
```json
{
  "identifier": "string (email or phone)",
  "password": "string"
}
```

### Register Request
```json
{
  "email": "string",
  "phoneNumber": "string",
  "password": "string"
}
```

### API Response Format
```json
{
  "success": "boolean",
  "message": "string",
  "data": "object",
  "timestamp": "ISO8601 date string"
}
```

## Error Handling

The application provides comprehensive error handling with consistent response format:

```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": "2024-01-20T10:40:00.000Z"
}
```

### Common Error Scenarios

1. **Invalid Credentials**
   ```json
   {"success": false, "message": "Login failed: Invalid credentials"}
   ```

2. **Account Not Verified**
   ```json
   {"success": false, "message": "Login failed: Account not verified"}
   ```

3. **Invalid Verification Code**
   ```json
   {"success": false, "message": "Verification failed: Invalid code"}
   ```

4. **Token Expired**
   ```json
   {"success": false, "message": "Token validation failed: Token expired"}
   ```

## Security Features

- **IP Address Tracking**: All requests are logged with client IP addresses
- **User Agent Validation**: Browser/device information is captured
- **Bearer Token Authentication**: JWT tokens for secure API access
- **Input Validation**: Jakarta validation annotations on all DTOs
- **CORS Configuration**: Configurable cross-origin resource sharing

## Monitoring and Logging

The application includes comprehensive logging:

```java
// Example log output
2024-01-20 10:30:00 - User registration attempted: user@example.com from IP: 192.168.1.100
2024-01-20 10:35:00 - Account verification successful: user@example.com
2024-01-20 10:40:00 - User login successful: user@example.com
```

## Testing

### Run Unit Tests

```bash
mvn test
```

### Integration Testing

Use the provided Postman collection in `/docs/postman` folder or test via Swagger UI.

### Sample Test Code

```java
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AuthControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testUserRegistrationAndLoginFlow() {
        // Test complete registration → verification → login flow
    }
}
```

## Deployment

### Docker Deployment

```dockerfile
FROM openjdk:17-jre-slim
COPY target/codedx-sso-demo-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
docker build -t codedx-sso-demo .
docker run -p 8080:8080 \
  -e SSO_API_KEY=your-key \
  -e SSO_API_SECRET=your-secret \
  codedx-sso-demo
```
## Troubleshooting

### Common Issues

1. **Connection Timeout**
    - Check SSO service URL configuration
    - Verify network connectivity
    - Increase timeout values in configuration

2. **Authentication Failures**
    - Verify API key and secret
    - Check client app ID configuration
    - Ensure SSO service is running

3. **Verification Code Issues**
    - Check email/SMS delivery
    - Verify code expiration time
    - Ensure correct identifier format

### Debug Mode

Enable debug logging for troubleshooting:

```yaml
logging:
  level:
    com.codedstreams.codedx: DEBUG
    com.codedstreams.codedx.demo: DEBUG
```

## Support

- **Documentation**: [CodedX SSO SDK Docs](https://docs.codedx.com/sso)
- **API Reference**: Generated Swagger UI at `/swagger-ui.html`
- **Issues**: [GitHub Issues](https://github.com/martourez21/codedx-sso-demo/issues)
- **Contact**: nestorabiawuh@gmail.com

## Version Information

- **Application Version**: 1.0.0
- **SDK Version**: 1.0.3
- **Spring Boot**: 3.0+
- **Java**: 17+

## Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.

## License

This demo application is licensed under the MIT License. See LICENSE file for details.

---

**Built with ❤️ by Nestor Martourez**  
[📧 Email](mailto:nestorabiawuh@gmail.com) | [💼 LinkedIn](https://www.linkedin.com/in/nestor-abiangang/) | [🐙 GitHub](https://github.com/martourez21)

**CodedX SSO SDK**: [GitHub Repository](https://github.com/martourez21/codedx-sso-java-sdk) | [Documentation](https://martourez21.github.io/codedx-sso-java-sdk/)