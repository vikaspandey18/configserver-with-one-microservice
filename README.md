## Spring Cloud Config Server with Testing Microservice

This project demonstrates how to set up Spring Cloud Config Server and connect it to a Spring Boot microservice (testing) to externalize configuration and manage environment-specific properties.

The goal is simple:

Centralize configuration in one place

Let microservices read config based on profile (default, dev, etc.)

### Project Structure

```

├── configserver
│   ├── src/main/java/com/example/configserver
│   │   └── ConfigserverApplication.java
│   ├── src/main/resources
│   │   ├── application.properties
│   │   └── config
│   │       ├── testing.properties
│   │       └── testing-dev.properties
│
├── testing
│   ├── src/main/java/com/example/testing
│   │   ├── TestingApplication.java
│   │   ├── TestingContactInfoDto.java
│   │   └── TestingController.java
│   └── src/main/resources
│       └── application.properties


```

### Prerequisites

```
Java 17 (or Java 11)

Maven

Basic understanding of Spring Boot

Port 8071 should be free (Or You Can Choose Any Port)
```

### Step 1: Config Server Setup

### 1.1 Dependencies (Config Server)

Add the following dependency to configserver/pom.xml:

```
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-config-server</artifactId>
</dependency>
```

### 1.2 Enable Config Server (Important)

```
@SpringBootApplication
@EnableConfigServer
public class ConfigserverApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigserverApplication.class, args);
    }
}

```
### 1.3 Config Server application.properties

```
spring.application.name=configserver
server.port=8071

spring.profiles.active=native
spring.cloud.config.server.native.search-locations=classpath:/config

management.endpoints.web.exposure.include=*

```

<ul>
  <li>Native profile tells Spring to read config from local classpath</li>
  <li>Config files are stored inside src/main/resources/config</li>
</ul> 

### Step 2: Configuration Files in Config Server
### 2.1 Default Config (testing.properties)

```
build.version=1.0

testing.message=Welcome to Testing Application Default Server
testing.contactDetails.name=John Doe - Developer
testing.contactDetails.email=john@eazybank.com

testing.onCallSupport[0]=(555) 555-1234
testing.onCallSupport[1]=(555) 523-1345


```

### 2.2 Development Config (testing-dev.properties)

```
build.version=1.1

testing.message=Welcome to Testing Application development Server
testing.contactDetails.name=John Doe - Developer
testing.contactDetails.email=john@eazybank.com

testing.onCallSupport[0]=(555) 555-1234
testing.onCallSupport[1]=(555) 523-1345


```

### Step 3: Testing Microservice Setup

### 3.1 Microservice application.properties

```
spring.application.name=testing
spring.profiles.active=dev

spring.config.import=optional:configserver:http://localhost:8071/

```

<ul>
  <li>spring.application.name must match config file name (testing)</li>
  <li>spring.profiles.active=dev loads testing-dev.properties</li>
  <li>Config server URL points to port 8071</li>
</ul>


### Step 4: Configuration Properties DTO (Important)

```
@ConfigurationProperties(prefix = "testing")
@Getter
@Setter
public class TestingContactInfoDto {

    private String message;
    private Map<String, String> contactDetails;
    private List<String> onCallSupport;

}

```

### Step 5: Enable Configuration Properties (Important)

```
@SpringBootApplication
@EnableConfigurationProperties(value = {TestingContactInfoDto.class})
public class TestingApplication {

    public static void main(String[] args) {
        SpringApplication.run(TestingApplication.class, args);
    }
}


```

### Step 6: REST Controller

```
@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class TestingController {

    @Autowired
    private TestingContactInfoDto testingContactInfoDto;

    @Value("${build.version}")
    private String build;

    @GetMapping("/build")
    public ResponseEntity<String> getBuild() {
        return ResponseEntity.ok(build);
    }

    @GetMapping("/testingInfo")
    public ResponseEntity<TestingContactInfoDto> testingInfo() {
        return ResponseEntity.ok(testingContactInfoDto);
    }
}

```

### Step 7: Verify Endpoints

#### 7.1 Build Version

```
GET http://localhost:8080/api/build
```
Response:
```
1.1

```

#### 7.2 Testing Info

```
GET http://localhost:8080/api/testingInfo

```
Response

```
{
  "message": "Welcome to Testing Application development Server",
  "contactDetails": {
    "name": "John Doe - Developer",
    "email": "john@eazybank.com"
  },
  "onCallSupport": [
    "(555) 555-1234",
    "(555) 523-1345"
  ]
}

```


### Key Concepts Recap

Config Server centralizes configuration

Profile-based config loads environment-specific values

@ConfigurationProperties maps grouped properties

spring.config.import connects microservice to config server

### Notes

Config Server must always start first

Property file name must match spring.application.name

Profile determines which config file is loaded

### Conclusion

This setup allows you to manage configuration cleanly across environments and microservices without redeploying applications.
It is production-ready and scales easily when more services are added.
