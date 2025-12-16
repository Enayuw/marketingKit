# LinkGo Short Link Service

A short link service based on DDD (Domain-Driven Design) architecture, providing short link generation, redirection, and management functionality.

## Project Architecture

The project adopts DDD architecture, divided into four layers:

1. **Infrastructure Layer**
   - Module: `linkgo-infrastructure`
   - Responsibility: Provides technical implementation, including database access, message queues, Redis cache, external service integration, etc.
   - Contains configuration files for various environments, such as data sources, RabbitMQ, MyBatis-Plus configurations, etc.

2. **Domain Layer**
   - Module: `linkgo-domain`
   - Responsibility: Contains core business logic, domain models, domain services, and interface definitions
   - Defines the core business rules and entities of the system

3. **Application Layer**
   - Module: `linkgo-app`
   - Responsibility: Coordinates domain objects to complete user use cases, orchestrates business processes
   - Provides service interfaces for API layer calls

4. **API Layer**
   - Module: `linkgo-ap-api`
   - Sub-modules:
     - `linkgo-admin-api`: Management backend API service, port 18881
     - `linkgo-hop-api`: Short link redirection API service

5. **Consumer Service**
   - Module: `linkgo-ap-consumer`
   - Sub-modules:
     - `linkgo-mq-consumer`: Message queue consumer service, port 18891
   - Processes messages from RabbitMQ

6. **Scheduler Service**
   - Module: `linkgo-ap-job`
   - Sub-modules:
     - `linkgo-scheduler`: Scheduled task service, port 18892
   - Executes planned tasks and scheduled operations in the system

## Technology Stack

The project uses the following main technologies:

| Technology | Version | Description |
|------------|---------|-------------|
| Spring Boot | 2.7.18 | Application framework |
| JDK | 17 | Java version |
| MyBatis-Plus | 3.5.x | ORM framework |
| MySQL | 8.0 | Database (TiDB compatible mode) |
| dynamic-datasource | 3.5.2 | Multi-datasource |
| RabbitMQ | 3.9.x | Message queue |
| Redis | 6.x | Cache |
| Redisson | 3.27.1 | Redis client |
| Springfox Swagger | 3.0.0 | API documentation |
| Logback | 1.2.x | Logging framework |
| Guava | 20.0 | Utility library |
| Lombok | 1.18.x | Code simplification |
| MapStruct | - | Object mapping |

## Environment Configuration

The project supports multi-environment configuration, including:

1. **Development Environment (dev)**: Local development environment
2. **Testing Environment (pre)**: Environment for functional testing
3. **Pre-release Environment (test)**: Testing environment simulating production
4. **Simulation Environment (sim)**: Validation environment fully simulating production
5. **Production Environment**:
   - Yizhuang (prod-yz)
   - Zhaowei (prod-zw)

Each environment is distinguished by Maven profiles and corresponding resource directories for configuration files.

## System Features

As a short link service, this project mainly provides:

1. **Short Link Generation**: Convert long URLs to short links
2. **Link Redirection**: Implement redirection from short links to original URLs through hop-api service
3. **Management Functions**: Provide backend management functions through admin-api
4. **Asynchronous Processing**: Process non-real-time tasks through message queues
5. **Scheduled Tasks**: Handle periodic work such as link expiration, data statistics, etc.

## Project Build and Startup

### Build

```bash
# Build all modules
mvn clean package -DskipTests

# Build specific environment
mvn clean package -P dev -DskipTests
```

### Start Services

1. **Management Backend Service**

```bash
cd linkgo-ap-api/linkgo-admin-api
java -jar target/linkgo-admin-api-1.0-SNAPSHOT.jar
```

Swagger API documentation: http://localhost:18881/swagger-ui/index.html

2. **Short Link Redirection Service**

```bash
cd linkgo-ap-api/linkgo-hop-api
java -jar target/linkgo-hop-api-1.0-SNAPSHOT.jar
```

3. **Message Consumer Service**

```bash
cd linkgo-ap-consumer/linkgo-mq-consumer
java -jar target/linkgo-mq-consumer-1.0-SNAPSHOT.jar
```

4. **Scheduler Service**

```bash
cd linkgo-ap-job/linkgo-scheduler
java -jar target/linkgo-scheduler-1.0-SNAPSHOT.jar
```

## Known Issues

1. `NoSuchMethodError` exception caused by Guava version conflicts
2. Potential version compatibility issues between Spring Boot Actuator and Redisson
3. Springfox incompatibility with Spring Boot 2.6+ path matching mechanism, requires special configuration

## Configuration Instructions

### Multi-datasource Configuration

The project supports master-slave datasource configuration, example:

```yaml
spring:
  datasource:
    dynamic:
      primary: master
      datasource:
        master:
          url: jdbc:mysql://localhost:3306/marketingkit
          username: root
          password: root
        slave_1:
          url: jdbc:mysql://localhost:3306/marketingkit_read
          username: root
          password: root
```

### RabbitMQ Configuration

Message queue configuration example:

```yaml
spring:
  rabbitmq:
    addresses: delivery-rabbitmq-cluster-01.brapp.com:5672
    username: strategy_distribute
    password: strategy_distribute
    publisher-confirms: true
    publisher-returns: true
    vhost: marketing_juman_02
```

## Development Guide

### Database Access

Use `@DS` annotation to specify datasource:

```java
@DS("master")
public List<User> findList() {
    return baseMapper.selectList(null);
}

@DS("slave_1")
public User getById(Long id) {
    return baseMapper.selectById(id);
}
```

### Message Sending and Consumption

Message sending example:

```java
rabbitTemplate.convertAndSend(
    MqConstants.MARKETINGEXCHANGER_NAME,
    MqConstants.SHORT_LINK_ROUTING_KEY,
    message
);
```

Message consumption example:

```java
@RabbitListener(queues = MqConstants.SHORT_LINK_QUEUE_NAME)
public void consumeMessage(Message message, Channel channel) {
    // Process message
}
```

### API Documentation Generation

Access Swagger UI: http://localhost:18881/swagger-ui/index.html

## Optimization Suggestions

1. Consider upgrading Springfox to the latest springdoc-openapi
2. Clearly lock dependency versions, especially the Guava library
3. Optimize RabbitMQ configuration, configure separately for consumer services
4. Consider using Java 17 new features for code optimization 