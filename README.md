# Marketing Kit

A marketing toolkit based on DDD (Domain-Driven Design) architecture, containing various marketing tools, each independently extensible.

## Project Architecture

The project adopts DDD architecture, divided into four layers:

1. **Common Layer**: Provides common functionality such as utility classes, constants, exception handling, etc.
2. **Infrastructure Layer**: Infrastructure layer, responsible for database access, message queues, and other underlying implementations
3. **Domain Layer**: Domain layer, containing business entities, value objects, domain services, etc.
4. **App Layer**: Application service layer, orchestrating domain objects to implement business processes
5. **API Layer**: Provides REST interfaces externally

## System Modules

- **marketingkit-common**: Common module, providing globally shared utility classes, etc.
- **marketingkit-linkgo**: LinkGo service module
  - **linkgo-infrastructure**: LinkGo infrastructure layer
  - **linkgo-domain**: LinkGo domain layer
  - **linkgo-app**: LinkGo application service layer
  - **linkgo-management**: LinkGo management backend
  - **linkgo-redirect**: LinkGo redirect service

Future possible extensions of other marketing tool modules (such as third-party channel promotion, etc.) will also follow the same layered architecture and can be deployed and run independently.

## Technology Stack

- JDK 17
- Spring Boot 2.7.18
- MyBatis-Plus
- MySQL
- Redis
- Maven

## Development Environment Configuration

### Database Initialization

Create database:

```sql
CREATE DATABASE marketingkit DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

Create short link table:

```sql
CREATE TABLE `t_short_link` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  `code` varchar(20) NOT NULL COMMENT 'Short link code',
  `original_url` varchar(1024) NOT NULL COMMENT 'Original URL',
  `domain` varchar(128) NOT NULL COMMENT 'Domain',
  `expire_time` datetime DEFAULT NULL COMMENT 'Expiration time',
  `description` varchar(255) DEFAULT NULL COMMENT 'Description',
  `creator_id` bigint(20) DEFAULT NULL COMMENT 'Creator',
  `create_time` datetime NOT NULL COMMENT 'Creation time',
  `update_time` datetime NOT NULL COMMENT 'Update time',
  `del_flag` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'Delete flag (0-normal, 1-deleted)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Short link table';
```

### How to Start

1. **Management Backend Service** 

```bash
cd marketingkit-linkgo/linkgo-api/linkgo-admin-api
mvn spring-boot:run
```

Management backend access URL: http://localhost:8080/api

Swagger API documentation: http://localhost:8080/api/swagger-ui/index.html

2. **Link Redirect Service**

```bash
cd marketingkit-linkgo/linkgo-api/linkgo-hop-api
mvn spring-boot:run
```

Short link access example: http://localhost:8081/{short-link-code}

## How to Extend New Marketing Tools

1. Add new modules in the root pom.xml
2. Create corresponding sub-modules according to DDD layered architecture
3. Develop corresponding functionality while maintaining decoupling from existing modules

## How to Deploy Independently

Each marketing tool module can be packaged and deployed independently without affecting each other. For example:

```bash
cd marketingkit-linkgo/linkgo-management
mvn clean package -DskipTests
```

Then run the generated jar package:

```bash
java -jar target/linkgo-management-1.0-SNAPSHOT.jar
``` 