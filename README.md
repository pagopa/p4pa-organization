# p4pa-organization

This application belong to the **entity** tier of the **Piattaforma Unitaria** product.

See [PU Microservice Architecture](https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/reference/technical-docs/Architettura_microservizi.pdf) for more details.

See [p4pa-doc](https://github.com/pagopa/p4pa-doc) for further documentation.

## 🧱 Role

* To handle brokers and api keys;
* To handle broker configurations
* To handle organizations and api keys;
* To handle taxonomies.

## 🌐 APIs
See [OpenAPI](openapi/generated.openapi.json), exposed through the following path:
* `/swagger-ui/index.html`

### 📌 Relevant APIs
* `PUT /brokers/{brokerId}/apiKey`: To set broker api keys;
* `GET /broker/{brokerId}/apiKey/{keyType}`: To get broker api keys;
* `PUT /organization/{organizationId}/apiKey`: To set organization api keys;
* `GET /organization/{organizationId}/apiKey/{keyType}`: To retrieve an organization api key;
* `GET /taxonomies/sync`: To ask to synchronize taxonomies.

### 📌 Common HTTP status returned:
* `200`: Successful operation;
* `401`: Invalid access token provided, thus a new login is required;
* `403`: Trying to access a not authorized resource.

## 🔎 Monitoring
See available actuator endpoints through the following path:
* `/actuator`

### 📌 Relevant endpoints
* Health (provide an accessToken to see details): `/actuator/health`
  * Liveness: `/actuator/health/liveness`
  * Readiness: `/actuator/health/readiness`
* Metrics: `/actuator/metrics`
  * Prometheus: `/actuator/prometheus`

Further endpoints are exposed through the JMX console.

## ✏️ Logging
See [log configured pattern](/src/main/resources/logback-spring.xml).

## 🔗 Dependencies

### 🗄️ Resources
* PostgreSQL

### 🧩 Microservices
* [p4pa-pagopa-payments](https://github.com/pagopa/p4pa-pagopa-payments):
  * To retrieve taxonomies;
* [p4pa-debt-positions](https://github.com/pagopa/p4pa-debt-positions):
  * To create technical position types for new organizations;
* [p4pa-workflow-hub](https://github.com/pagopa/p4pa-workflow-hub):
  * To start massive iban update to already created unpaid DP if changed.

## 🗃️ Entities handled
* `broker`
* `broker_configuration`
* `station`
* `organization`
* `organization_station`
* `org_sil_service`
* `taxonomy`

## 🔧 Configuration

See [application.yml](src/main/resources/application.yml) for each configurable property.

### 📌 Relevant configurations

#### 🌐 Application Server
| ENV         | DESCRIPTION                       | DEFAULT |
|-------------|-----------------------------------|---------|
| SERVER_PORT | Application server listening port | 8080    |

#### ✏️ Logging
| ENV                                   | DESCRIPTION                                                                                                                                            | DEFAULT |
|---------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|---------|
| LOG_LEVEL_ROOT                        | Base level                                                                                                                                             | INFO    |
| LOG_LEVEL_PAGOPA                      | Base level of custom classes                                                                                                                           | INFO    |
| LOG_LEVEL_SPRING                      | Level applied to Spring framework                                                                                                                      | INFO    |
| LOG_LEVEL_SPRING_BOOT_AVAILABILITY    | To print availability events                                                                                                                           | DEBUG   |
| LOGGING_LEVEL_API_REQUEST_EXCEPTION   | Level applied to APIs exception                                                                                                                        | INFO    |
| LOG_LEVEL_PERFORMANCE_LOG             | Level applied to [PerformanceLog](https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/reference/technical-docs/Logging.pdf)              | INFO    |
| LOG_LEVEL_PERFORMANCE_LOG_API_REQUEST | Level applied to [API Performance Log](https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/reference/technical-docs/Logging.pdf)         | INFO    |
| LOG_LEVEL_PERFORMANCE_LOG_REST_INVOKE | Level applied to [REST invoke Performance Log](https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/reference/technical-docs/Logging.pdf) | INFO    |

#### 🔁 Integrations

##### 🗄️ Resources
| ENV                                                    | DESCRIPTION                                                                           | DEFAULT                                                                                                                      |
|--------------------------------------------------------|---------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------|
| SHOW_SQL                                               | To print SQL statements                                                               | false                                                                                                                        |
| ORGANIZATION_DB_URL                                    | PostgreSQL connection string (to use in order to customize the entire string)         | jdbc:postgresql://${CLASSIFICATION_DB_HOST}:${CLASSIFICATION_DB_PORT}/${CLASSIFICATION_DB_NAME}?currentSchema=debt_positions |
| ORGANIZATION_DB_HOST                                   | PostgreSQL Host                                                                       | localhost                                                                                                                    |
| ORGANIZATION_DB_PORT                                   | PostgreSQL port                                                                       | 5432                                                                                                                         |
| ORGANIZATION_DB_NAME                                   | PostgreSQL Database name                                                              | payhub                                                                                                                       |
| ORGANIZATION_DB_USER                                   | PostgreSQL username                                                                   |                                                                                                                              |
| ORGANIZATION_DB_PASSWORD                               | PostgreSQL password                                                                   |                                                                                                                              |
| ORGANIZATION_DB_CONNECTION_IDLE_TIMEOUT_MILLISECONDS   | PostgreSQL connection idle timeout (milliseconds)                                     | 600000                                                                                                                       |
| ORGANIZATION_DB_CONNECTION_TIMEOUT_MILLISECONDS        | PostgreSQL connection timeout (milliseconds)                                          | 30000                                                                                                                        |
| ORGANIZATION_DB_CONNECTION_KEEPALIVE_TIME_MILLISECONDS | PostgreSQL connection keepalive time (milliseconds)                                   | 120000                                                                                                                       |
| ORGANIZATION_DB_CONNECTION_MAX_LIFETIME_MILLISECONDS   | PostgreSQL connection max lifetime (milliseconds)                                     | 1800000                                                                                                                      |
| ORGANIZATION_DB_CONNECTION_MAX_POOL_SIZE               | PostgreSQL connection max pool size                                                   | 10                                                                                                                           |
| ORGANIZATION_DB_CONNECTION_MIN_IDLE                    | PostgreSQL connection min idle                                                        | 10                                                                                                                           |

##### 🔗 REST
| ENV                                               | DESCRIPTION                               | DEFAULT |
|---------------------------------------------------|-------------------------------------------|---------|
| DEFAULT_REST_CONNECTION_POOL_SIZE                 | Default connection pool size              | 10      |
| DEFAULT_REST_CONNECTION_POOL_SIZE_PER_ROUTE       | Default connection pool size per route    | 5       |
| DEFAULT_REST_CONNECTION_POOL_TIME_TO_LIVE_MINUTES | Default connection pool TTL (minutes)     | 10      |
| DEFAULT_REST_TIMEOUT_CONNECT_MILLIS               | Default connection timeout (milliseconds) | 120000  |
| DEFAULT_REST_TIMEOUT_READ_MILLIS                  | Default read timeout (milliseconds)       | 120000  |

##### 🧩 Microservices
| ENV                                   | DESCRIPTION                                     | DEFAULT |
|---------------------------------------|-------------------------------------------------|---------|
| PAGOPA_PAYMENTS_BASE_URL              | Organization microservice URL                   |         |
| PAGOPA_PAYMENTS_MAX_ATTEMPTS          | Organization API max attempts                   | 3       |
| PAGOPA_PAYMENTS_WAIT_TIME_MILLIS      | Organization retry waiting time (milliseconds)  | 500     |
| PAGOPA_PAYMENTS_PRINT_BODY_WHEN_ERROR | To print body when an error occurs              | true    |
| DEBT_POSITION_BASE_URL                | DebtPositions microservice URL                  |         |
| DEBT_POSITION_MAX_ATTEMPTS            | DebtPositions API max attempts                  | 3       |
| DEBT_POSITION_WAIT_TIME_MILLIS        | DebtPositions retry waiting time (milliseconds) | 500     |
| DEBT_POSITION_PRINT_BODY_WHEN_ERROR   | To print body when an error occurs              | true    |
| WORKFLOW_HUB_BASE_URL                 | WorkflowHub microservice URL                    |         |
| WORKFLOW_HUB_MAX_ATTEMPTS             | WorkflowHub API max attempts                    | 3       |
| WORKFLOW_HUB_WAIT_TIME_MILLIS         | WorkflowHub retry waiting time (milliseconds)   | 500     |
| WORKFLOW_HUB_PRINT_BODY_WHEN_ERROR    | To print body when an error occurs              | true    |

##### 🌀 KAFKA
| ENV                                 | DESCRIPTION                                                        | DEFAULT  |
|-------------------------------------|--------------------------------------------------------------------|----------|
| KAFKA_BINDER_BROKER                 | Comma separated list of brokers to which the Kafka binder connects |          |
| KAFKA_CONFIG_METADATA_CLUSTER_CHECK_ENABLED | To enable connectio metadata validation request toward broker      | false    |
| KAFKA_CONFIG_SASL_MECHANISM         | SASL mechanism                                                     | PLAIN    |
| KAFKA_CONFIG_SECURITY_PROTOCOL      | Security protocol                                                  | SASL_SSL |

###### 📤 KAFKA PRODUCERS
| ENV                                   | DESCRIPTION                                       | DEFAULT |
|---------------------------------------|---------------------------------------------------|---------|
| KAFKA_AUDIT_TOPIC                     | Topic where to publish audit event                |         |
| KAFKA_AUDIT_PRODUCER_SASL_JAAS_CONFIG | JAAS Config string used to perform authentication |         |
| KAFKA_AUDIT_RETRIES                   | Max retries                                       | 180000  |
| KAFKA_AUDIT_REQUEST_TIMEOUT_MS        | Request timeout (milliseconds)                    | 60000   |

#### 💼 Business logic
| ENV                         | DESCRIPTION                                                                | DEFAULT |
|-----------------------------|----------------------------------------------------------------------------|---------|
| ENABLE_KAFKA_AUDIT_APPENDER | If true, it will send audit data towards kafka topic ($KAFKA_AUDIT_TOPIC). | true    |

#### 🔑 keys
| ENV                           | DESCRIPTION                                                        | DEFAULT |
|-------------------------------|--------------------------------------------------------------------|---------|
| JWT_TOKEN_PUBLIC_KEY          | p4pa-auth JWT public key                                           |         |
| BROKER_ENCRYPT_PASSWORD       | Base64 encoded key (256 bit) used to encrypt broker api keys       |         |
| ORGANIZATION_ENCRYPT_PASSWORD | Base64 encoded key (256 bit) used to encrypt organization api keys |         |

## 🛠️ Getting Started

### 📝 Prerequisites

Ensure the following tools are installed on your machine:

1. **Java 21+**
2. **Gradle** (or use the Gradle wrapper included in the repository)
3. **Docker** (to build and run on an isolated environment, optional)

### 🔐 Write Locks

```sh
./gradlew dependencies --write-locks
```

### ❇️ Check for updates

```sh
./gradlew dependencyUpdates
```

### ⚙️ Build

```sh
./gradlew clean build
```

### 🧪 Test

#### 📌 JUnit
```sh
./gradlew test
```

### 🚀 Run local

```sh
./gradlew bootRun
```

### 🐳 Build & run through Docker
```sh
docker build -t <APP_NAME> .
docker run --env-file <ENV_FILE> <APP_NAME>
```

### ⚖️ Generate dependencies licenses
```sh
./gradlew generateLicenseReport
```
