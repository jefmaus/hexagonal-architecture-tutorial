# 🧭 Gestión de Órdenes · Arquitectura Hexagonal con Spring Boot

![Java](https://img.shields.io/badge/Java-21%2B-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![Arquitectura](https://img.shields.io/badge/Arquitectura-Hexagonal%20%C2%B7%20Ports%20%26%20Adapters-2563EB)
![Tests](https://img.shields.io/badge/tests-47%20en%20verde-16A34A)
![ArchUnit](https://img.shields.io/badge/ArchUnit-guardi%C3%A1n%20de%20capas-F59E0B)

> **Aprende arquitectura hexagonal en una tarde, con un proyecto real que compila, se ejecuta y se prueba solo.**
> Cada clase del código dice en qué capa vive, qué papel cumple y de qué puede depender.

📘 **Guía visual interactiva:** abre [`docs/guia-interactiva.html`](docs/guia-interactiva.html) en tu navegador (doble clic). Es una infografía con diagramas clicables, el recorrido de una petición paso a paso y un test de "¿me conviene esta arquitectura?".

---

## 📑 Índice

1. [¿Qué es este proyecto?](#1--qué-es-este-proyecto)
2. [Arranque en 60 segundos](#2--arranque-en-60-segundos)
3. [El problema que resuelve](#3--el-problema-que-resuelve)
4. [Un poco de historia: quién la creó y cuándo](#4--un-poco-de-historia-quién-la-creó-y-cuándo)
5. [Las capas de la arquitectura](#5--las-capas-de-la-arquitectura)
6. [Hexagonal ⇄ Clean Architecture ⇄ este proyecto](#6--hexagonal--clean-architecture--este-proyecto)
7. [El mapa del proyecto: cada archivo en su capa](#7--el-mapa-del-proyecto-cada-archivo-en-su-capa)
8. [Capa por capa, clase por clase](#8--capa-por-capa-clase-por-clase)
9. [Recorrido de una petición de principio a fin](#9--recorrido-de-una-petición-de-principio-a-fin)
10. [Tests: la arquitectura se vigila sola](#10--tests-la-arquitectura-se-vigila-sola)
11. [Del híbrido al núcleo puro: el diff](#11--del-híbrido-al-núcleo-puro-el-diff)
12. [Receta: cómo añadir una funcionalidad](#12--receta-cómo-añadir-una-funcionalidad)
13. [¿Cuándo usarla? (y cuándo NO)](#13--cuándo-usarla-y-cuándo-no)
14. [Antipatrones y errores comunes](#14--antipatrones-y-errores-comunes)
15. [Glosario](#15--glosario)
16. [Mapa mental](#16--mapa-mental)
17. [Navegación rápida: si buscas X, ve a Y](#17--navegación-rápida-si-buscas-x-ve-a-y)
18. [Referencias](#18--referencias)

---

## 1. 🎯 ¿Qué es este proyecto?

Una **API REST de gestión de órdenes** (pedidos), hecha a propósito pequeña, que implementa la **Arquitectura Hexagonal** (también llamada **Puertos y Adaptadores**) con Java 21 y Spring Boot 4.

**Lo que hace:**

| Acción | Endpoint | Regla de negocio que se aplica |
|---|---|---|
| Crear una orden | `POST /api/orders` | Debe tener cliente y al menos 1 ítem; cantidad y precio > 0 |
| Listar órdenes | `GET /api/orders` | — |
| Consultar una orden | `GET /api/orders/{id}` | Si no existe → 404 |
| Confirmar | `POST /api/orders/{id}/confirm` | Solo si está `PENDING` |
| Cancelar | `POST /api/orders/{id}/cancel` | Solo si está `PENDING` o `CONFIRMED` |
| Avisar al cliente | (automático al confirmar/cancelar) | Se hace a través de un puerto de notificación |

```mermaid
stateDiagram-v2
    [*] --> PENDING : Order.create()
    PENDING --> CONFIRMED : confirm()
    PENDING --> CANCELLED : cancel()
    CONFIRMED --> CANCELLED : cancel() (antes del envío)
    CANCELLED --> [*]
    note right of CONFIRMED : aceptada, aún no enviada
```

**Qué significa cada estado** (y por qué una orden confirmada todavía se puede cancelar):

| Estado | Significado | ¿Qué se puede hacer? |
|---|---|---|
| `PENDING` | Recién creada, esperando confirmación | Confirmarla o cancelarla |
| `CONFIRMED` | Aceptada en firme, pero **todavía no enviada** | Cancelarla, igual que anulas una compra online antes de que salga del almacén |
| `CANCELLED` | Estado final | Nada: confirmarla o cancelarla otra vez devuelve `409 Conflict` |

Esta regla vive en el dominio, en `OrderStatus.canTransitionTo`. El ejercicio de la [sección 12](#12--receta-cómo-añadir-una-funcionalidad) añade el estado `SHIPPED` (enviada): a partir de ahí la orden **ya no** se podrá cancelar.

**Su finalidad es doble:**

1. 🎓 **Enseñar.** Para que alguien que nunca ha visto esta arquitectura la entienda rápido: diagramas, código comentado capa por capa, tests que la explican y una guía interactiva.
2. 🧱 **Servir de base.** Para que copies la estructura en un proyecto real: paquetes, convenciones, mappers, manejo de errores, tests por capa y reglas de ArchUnit ya listas.

**Lo que vas a aprender:**

- [x] Qué es el **dominio** y por qué no debe saber nada de Spring, JPA ni HTTP.
- [x] Qué es un **puerto** (de entrada y de salida) y qué es un **adaptador** (primario y secundario).
- [x] Cómo se **invierte la dependencia** para que la base de datos dependa del negocio, y no al revés.
- [x] Cómo **cambiar un adaptador por otro** (JPA ⇄ memoria) sin tocar una línea del núcleo.
- [x] Cómo **probar** cada capa por separado y cómo **blindar** la arquitectura con ArchUnit.
- [x] **Cuándo merece la pena** y cuándo es matar moscas a cañonazos.

**Stack:** Java 21 · Spring Boot 4.1.2 (Spring MVC, Spring Data JPA, Validation) · H2 en memoria · springdoc-openapi (Swagger UI) · JUnit 5 · AssertJ · Mockito · ArchUnit 1.5.

---

## 2. ⚡ Arranque en 60 segundos

**Requisito:** Java 21 o superior. No necesitas instalar Maven: el proyecto trae el *Maven Wrapper* (`mvnw`).

```bash
./mvnw spring-boot:run
```

En Windows (CMD/PowerShell) usa `mvnw.cmd spring-boot:run`. Al arrancar, el adaptador de consola `DemoDataLoader` crea 2 órdenes de ejemplo.

| Qué | Dónde |
|---|---|
| API | http://localhost:8080/api/orders |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Consola H2 | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:ordersdb`, usuario `sa`, sin contraseña) |
| Peticiones listas para usar | [`requests.http`](requests.http) (IntelliJ o VS Code REST Client) |

Prueba rápida con `curl`:

```bash
curl -s -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" -d '{"customerId":"customer-99","items":[{"productId":"SKU-KB","productName":"Teclado","quantity":2,"unitPrice":45.00}]}'
```

Respuesta (`201 Created`, con cabecera `Location`):

```json
{"id":"18fd5804-…","customerId":"customer-99","status":"PENDING",
 "items":[{"productId":"SKU-KB","productName":"Teclado","quantity":2,"unitPrice":45.00,"subtotal":90.00}],
 "total":90.00,"createdAt":"2026-11-05T21:19:28.674Z"}
```

Confirmar dos veces la misma orden devuelve un `409` en formato estándar [`ProblemDetail`](https://www.rfc-editor.org/rfc/rfc9457):

```json
{"title":"Transición de estado no permitida","status":409,
 "detail":"La orden 18fd5804-… no puede pasar de CONFIRMED a CONFIRMED",
 "currentStatus":"CONFIRMED","targetStatus":"CONFIRMED"}
```

🔌 **La demo estrella: cambiar de adaptador sin tocar el núcleo.** Arranca con el perfil `inmemory` y las órdenes se guardan en un `Map` en lugar de en la base de datos:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory
```

En el log verás: `[PERSISTENCIA] Adaptador activo para OrderRepositoryPort: EN MEMORIA (Map)`. El controller, los casos de uso y el dominio no han cambiado ni una línea.

🧪 **Ejecutar todos los tests** (incluye el guardián de arquitectura):

```bash
./mvnw verify
```

---

## 3. 🤔 El problema que resuelve

En la **arquitectura en capas clásica**, la base de datos está "abajo" y todo depende de ella. Las entidades JPA acaban viajando del repositorio al controller, las reglas de negocio se mezclan con anotaciones de framework y cambiar de tecnología duele en todas partes.

```mermaid
flowchart TB
    subgraph clasica["❌ Capas clásicas: todo depende de la base de datos"]
        direction TB
        C1["Controller"] --> S1["Service<br/>(reglas + @Transactional + JPA)"]
        S1 --> R1["Repository JPA"]
        R1 --> DB1[("Base de datos")]
        E1["@Entity Order<br/>(usada en TODAS las capas)"]
        C1 -.-> E1
        S1 -.-> E1
        R1 -.-> E1
    end
```

En la **arquitectura hexagonal** el negocio está en el **centro** y todo lo demás (web, base de datos, correo, Kafka…) son **detalles enchufables** que dependen de él.

```mermaid
flowchart LR
    subgraph fuera_izq["Lado primario (driving)"]
        WEB["REST Controller"]
        CLI["Consola / Tests"]
    end
    subgraph nucleo["✅ Núcleo: no depende de nadie"]
        PIN(["Puertos de entrada"])
        APP["Casos de uso"]
        DOM["Dominio"]
        POUT(["Puertos de salida"])
        PIN --> APP --> DOM
        APP --> POUT
    end
    subgraph fuera_der["Lado secundario (driven)"]
        JPA["Adaptador JPA"]
        MAIL["Adaptador de notificación"]
    end
    WEB --> PIN
    CLI --> PIN
    JPA -. implementa .-> POUT
    MAIL -. implementa .-> POUT
```

**La idea en una frase:** *el código de negocio no sabe quién lo llama ni dónde se guardan sus datos.* Por eso puedes probarlo sin servidor ni base de datos, y cambiar de tecnología sin reescribirlo.

---

## 4. 📜 Un poco de historia: quién la creó y cuándo

La **Arquitectura Hexagonal** la creó **Alistair Cockburn**, uno de los firmantes del *Manifiesto Ágil*. Él mismo cuenta que dibujó el primer hexágono en **1994** en sus notas de curso. La idea se discutió durante años en el *Portland Pattern Repository* (la primera wiki) y en **2005** la publicó como artículo y le dio su nombre "oficial": **Ports and Adapters** (Puertos y Adaptadores).

| Año | Hito |
|---|---|
| **1994** | Cockburn dibuja por primera vez el hexágono en sus notas de curso. |
| **2005** | Publica el artículo *Hexagonal Architecture* y renombra el patrón como **Ports and Adapters**. |
| **2008** | Jeffrey Palermo propone la **Onion Architecture** (anillos concéntricos, mismas ideas). |
| **2012** | Robert C. Martin ("Uncle Bob") publica *The Clean Architecture* en su blog (13 de agosto) y unifica Hexagonal, Onion y otras en una sola regla. |
| **2017** | Martin publica el libro *Clean Architecture*. |
| **2024** | Cockburn y Juan Manuel Garrido de Paz publican el libro *Hexagonal Architecture Explained*. |

**¿Para qué la creó?** Para que una aplicación pueda ser **usada igual** por personas, otros programas, tests automáticos o scripts, y para poder **desarrollarla y probarla aislada** de las bases de datos y dispositivos reales con los que funcionará en producción.

**¿Por qué un hexágono?** 🔶 ¡No es porque haya 6 de nada! Cockburn quería alejarse del dibujo clásico de capas "de arriba a abajo" y necesitaba una figura con **espacio para dibujar varios puertos** en cada lado. El número de lados es irrelevante.

**La analogía que lo explica todo: los puertos USB** 🔌

- Tu portátil (el **núcleo**) define un **puerto USB** (una especificación, un contrato).
- Un ratón, un teclado o un disco (los **adaptadores**) **cumplen** esa especificación.
- El portátil no sabe ni le importa qué marca de ratón conectas. Puedes cambiarlo sin abrir el portátil.
- Y para probar el portátil en la fábrica, conectan un **dispositivo de prueba** al mismo puerto. Eso es un test con un adaptador falso.

---

## 5. 🧅 Las capas de la arquitectura

![Arquitectura hexagonal: capas, puertos y adaptadores](docs/images/01-hexagonal-capas.svg)

De dentro hacia fuera:

| Capa | Paquete | Qué contiene | Puede depender de |
|---|---|---|---|
| 🔵 **Dominio** | `domain` | Entidades, Value Objects, reglas de negocio, excepciones de negocio | **Nada** (solo Java) |
| 🟢 **Aplicación** | `application` | Casos de uso (servicios) y **puertos**: interfaces de entrada y de salida | Dominio |
| ⚪ **Infraestructura** | `infrastructure` | **Adaptadores**: REST, consola, JPA, memoria, notificaciones; configuración | Aplicación y dominio |

**Los dos lados del hexágono:**

- **Lado primario o *driving*** (izquierda): los actores que **usan** la aplicación, como un navegador, otra API, un test o un comando de consola. Sus **adaptadores primarios** (p. ej. `OrderController`) **invocan** un **puerto de entrada** (p. ej. `CreateOrderUseCase`).
- **Lado secundario o *driven*** (derecha): lo que la aplicación **necesita usar**, como una base de datos, un servicio de correo o un broker. La aplicación define un **puerto de salida** (p. ej. `OrderRepositoryPort`) y un **adaptador secundario** (p. ej. `OrderJpaAdapter`) lo **implementa**.

### La Regla de Dependencia y la Inversión de Dependencias (DIP)

> **Las dependencias del código fuente siempre apuntan hacia el centro.**

En el lado primario es natural: el controller llama al caso de uso y depende de él. El truco está en el lado secundario. El caso de uso **necesita** guardar, pero no puede depender de JPA. Entonces el núcleo **define** la interfaz que necesita y la infraestructura la **implementa**:

```mermaid
classDiagram
    direction LR
    class ConfirmOrderService {
        +confirmOrder(OrderId) Order
    }
    class OrderRepositoryPort {
        <<interface>>
        +save(Order) Order
        +findById(OrderId) Optional~Order~
        +findAll() List~Order~
    }
    class OrderJpaAdapter {
        -SpringDataOrderRepository repository
    }
    ConfirmOrderService --> OrderRepositoryPort : usa
    OrderJpaAdapter ..|> OrderRepositoryPort : implementa
    note for OrderRepositoryPort "Lo DEFINE el núcleo (application/port/out)"
    note for OrderJpaAdapter "Lo IMPLEMENTA la infraestructura: depende HACIA DENTRO"
```

Los datos van del núcleo a la base de datos, pero la **dependencia del código** va de la base de datos al núcleo. Eso es la **Inversión de Dependencias**: la "D" de SOLID.

### 🖼️ ¿Es correcto el diagrama de la imagen de referencia?

Sí, en lo esencial: lado primario a la izquierda, secundario a la derecha, dominio en el centro y dependencias hacia dentro. Hay dos matices que conviene conocer:

1. **En el artículo original de Cockburn solo hay "dentro" (la aplicación) y "fuera".** Los puertos **pertenecen** a la aplicación (son su frontera). La división en anillos (dominio / casos de uso / adaptadores) es un refinamiento posterior que mezcla ideas de Onion y Clean Architecture. Es muy útil y es la que usa este proyecto, pero no está en el original.
2. **El hexágono no tiene significado numérico.** No hay "6 puertos" ni "6 capas": solo es una forma con espacio para dibujar varios enchufes.

---

## 6. 🔄 Hexagonal ⇄ Clean Architecture ⇄ este proyecto

![Equivalencias entre Hexagonal, Clean Architecture y este proyecto](docs/images/03-hexagonal-vs-clean.svg)

| Hexagonal (Cockburn) | Clean Architecture (Martin) | En este proyecto | Ejemplos reales |
|---|---|---|---|
| Dominio (dentro) | **Entities** (Enterprise Business Rules) | `domain` | `Order`, `Money`, `OrderStatus` |
| Aplicación + **puertos** | **Use Cases** (Application Business Rules) + *boundaries* | `application` | `ConfirmOrderUseCase`, `ConfirmOrderService`, `OrderRepositoryPort` |
| **Adaptadores** | **Interface Adapters** (controllers, gateways, presenters) | `infrastructure.adapter` | `OrderController`, `OrderJpaAdapter` |
| Actores y tecnología (fuera) | **Frameworks & Drivers** | `infrastructure.config` + dependencias | Spring Boot, H2, JPA, `OpenApiConfig` |

**Hexagonal** enfatiza la **simetría izquierda/derecha** (quién me usa ⇄ qué uso). **Clean** enfatiza los **anillos**. Las dos se apoyan en la misma regla: **el código solo depende de lo que está más adentro.**

---

## 7. 🗺️ El mapa del proyecto: cada archivo en su capa

![Diagrama extendido con cada clase del proyecto](docs/images/02-hexagonal-proyecto.svg)

La misma información como diagrama vivo (GitHub lo renderiza a partir del texto):

```mermaid
flowchart LR
    subgraph IN["⚪ Infraestructura · adaptadores primarios"]
        CTRL["OrderController<br/>+ GlobalExceptionHandler<br/>+ OrderWebMapper + DTOs"]
        CLI["DemoDataLoader"]
    end

    subgraph APP["🟢 Aplicación"]
        PIN(["port/in<br/>CreateOrderUseCase<br/>GetOrderUseCase<br/>ConfirmOrderUseCase<br/>CancelOrderUseCase"])
        SRV["service<br/>CreateOrderService<br/>GetOrderService<br/>ConfirmOrderService<br/>CancelOrderService"]
        P1(["port/out<br/>OrderRepositoryPort"])
        P2(["port/out<br/>OrderNotificationPort"])
    end

    subgraph DOM["🔵 Dominio"]
        ORDER["Order ★<br/>OrderItem · Money<br/>OrderId · OrderStatus"]
        EXC["DomainException<br/>InvalidOrderStateException<br/>OrderNotFoundException"]
    end

    subgraph OUT["⚪ Infraestructura · adaptadores secundarios"]
        JPA["OrderJpaAdapter<br/>+ OrderJpaEntity + OrderJpaMapper<br/>+ SpringDataOrderRepository"]
        MEM["InMemoryOrderRepositoryAdapter"]
        LOG["LoggingOrderNotificationAdapter"]
    end

    CTRL -- invoca --> PIN
    CLI -- invoca --> PIN
    PIN -. implementados por .-> SRV
    SRV -- usa --> DOM
    SRV -- usa --> P1 & P2
    P1 -. implementado por .-> JPA & MEM
    P2 -. implementado por .-> LOG
```

> Lectura: los adaptadores primarios **invocan** puertos de entrada; los servicios los **implementan**, usan el dominio y piden lo que necesitan a través de puertos de salida, que **implementan** los adaptadores secundarios.

---

## 8. 🔬 Capa por capa, clase por clase

Árbol completo, con el papel de cada archivo:

```text
src/main/java/com/example/orders/
├── HexagonalOrdersApplication.java          ⚙️ arranque de Spring Boot (mundo exterior)
│
├── domain/                                  🔵 DOMINIO · cero dependencias
│   ├── model/
│   │   ├── Order.java                       ★ Entidad · Raíz de agregado
│   │   ├── OrderItem.java                   Value Object (línea de la orden)
│   │   ├── Money.java                       Value Object (dinero)
│   │   ├── OrderId.java                     Value Object (identificador tipado)
│   │   └── OrderStatus.java                 Enum con la máquina de estados
│   └── exception/
│       ├── DomainException.java             Regla de negocio violada (base)
│       ├── InvalidOrderStateException.java  Transición de estado no permitida
│       └── OrderNotFoundException.java      La orden no existe
│
├── application/                             🟢 APLICACIÓN · casos de uso + puertos
│   ├── port/
│   │   ├── in/                              ◀ Puertos de ENTRADA (driving ports)
│   │   │   ├── CreateOrderUseCase.java
│   │   │   ├── CreateOrderCommand.java      Datos de entrada del caso de uso
│   │   │   ├── GetOrderUseCase.java
│   │   │   ├── ConfirmOrderUseCase.java
│   │   │   └── CancelOrderUseCase.java
│   │   └── out/                             ▶ Puertos de SALIDA (driven ports)
│   │       ├── OrderRepositoryPort.java
│   │       └── OrderNotificationPort.java
│   └── service/                             Implementaciones de los casos de uso
│       ├── CreateOrderService.java
│       ├── GetOrderService.java
│       ├── ConfirmOrderService.java
│       └── CancelOrderService.java
│
└── infrastructure/                          ⚪ INFRAESTRUCTURA · adaptadores
    ├── adapter/
    │   ├── in/                              ◀ Adaptadores PRIMARIOS (driving)
    │   │   ├── web/
    │   │   │   ├── OrderController.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── dto/ (CreateOrderRequest, OrderItemRequest, OrderResponse, OrderItemResponse)
    │   │   │   └── mapper/OrderWebMapper.java
    │   │   └── cli/
    │   │       └── DemoDataLoader.java
    │   └── out/                             ▶ Adaptadores SECUNDARIOS (driven)
    │       ├── persistence/
    │       │   ├── jpa/ (OrderJpaAdapter, OrderJpaEntity, OrderItemEmbeddable,
    │       │   │         SpringDataOrderRepository, OrderJpaMapper)
    │       │   └── inmemory/InMemoryOrderRepositoryAdapter.java
    │       └── notification/
    │           └── LoggingOrderNotificationAdapter.java
    └── config/
        └── OpenApiConfig.java
```

> 💡 Cada clase empieza con una cabecera `[CAPA] · [ROL] · [PUEDE DEPENDER DE]`. Abre cualquier archivo y sabrás al instante dónde estás.

### 8.1 🔵 Dominio (`domain`): el corazón

Contiene **las reglas del negocio y nada más**. No hay `@Entity`, ni `@Service`, ni `@JsonProperty`. Se puede compilar y probar con Java puro.

| Clase | Tipo | Responsabilidad |
|---|---|---|
| [`Order`](src/main/java/com/example/orders/domain/model/Order.java) | ★ Entidad / Raíz de agregado | Agrupa los ítems, calcula el `total()`, controla las transiciones (`confirm()`, `cancel()`). Se crea con `Order.create(...)` (aplica reglas) y se reconstruye con `Order.restore(...)` (desde la persistencia). Su igualdad es por **identidad** (id). |
| [`OrderItem`](src/main/java/com/example/orders/domain/model/OrderItem.java) | Value Object (`record`) | Producto, cantidad y precio. Se auto-valida (cantidad > 0, precio > 0) y calcula su `subtotal()`. |
| [`Money`](src/main/java/com/example/orders/domain/model/Money.java) | Value Object (`record`) | Dinero inmutable, nunca negativo, con escala fija. `10` y `10.00` son iguales. |
| [`OrderId`](src/main/java/com/example/orders/domain/model/OrderId.java) | Value Object (`record`) | Id tipado: imposible confundirlo con otro UUID. El dominio genera su propia identidad. |
| [`OrderStatus`](src/main/java/com/example/orders/domain/model/OrderStatus.java) | Enum con reglas | `PENDING`, `CONFIRMED`, `CANCELLED` y `canTransitionTo()`: la máquina de estados vive en el dominio. |
| [`DomainException`](src/main/java/com/example/orders/domain/exception/DomainException.java) | Excepción de negocio | Base de "se violó una regla". No conoce HTTP. |
| [`InvalidOrderStateException`](src/main/java/com/example/orders/domain/exception/InvalidOrderStateException.java) | Excepción de negocio | Transición no permitida (p. ej. confirmar una cancelada). |
| [`OrderNotFoundException`](src/main/java/com/example/orders/domain/exception/OrderNotFoundException.java) | Excepción de negocio | La orden pedida no existe. |

Así protege la entidad sus reglas. Fíjate en que no hay setters públicos:

```java
public void confirm() {
    changeStatusTo(OrderStatus.CONFIRMED);
}

private void changeStatusTo(OrderStatus target) {
    if (!status.canTransitionTo(target)) {
        throw new InvalidOrderStateException(id, status, target);
    }
    this.status = target;
}
```

### 8.2 🟢 Aplicación (`application`): casos de uso y puertos

Responde a **qué sabe hacer el sistema**. **Orquesta** el dominio, pero no decide las reglas. Define los **puertos**, es decir, los contratos con el exterior.

**Puertos de entrada (`application.port.in`)**: lo que el sistema ofrece. Son interfaces y los llaman los adaptadores primarios.

| Clase | Tipo | Responsabilidad |
|---|---|---|
| [`CreateOrderUseCase`](src/main/java/com/example/orders/application/port/in/CreateOrderUseCase.java) | Puerto de entrada | `createOrder(CreateOrderCommand)` |
| [`CreateOrderCommand`](src/main/java/com/example/orders/application/port/in/CreateOrderCommand.java) | Command (`record`) | Datos de entrada del caso de uso, **independientes de HTTP**. |
| [`GetOrderUseCase`](src/main/java/com/example/orders/application/port/in/GetOrderUseCase.java) | Puerto de entrada | `getOrder(OrderId)` y `getAllOrders()` |
| [`ConfirmOrderUseCase`](src/main/java/com/example/orders/application/port/in/ConfirmOrderUseCase.java) | Puerto de entrada | `confirmOrder(OrderId)` |
| [`CancelOrderUseCase`](src/main/java/com/example/orders/application/port/in/CancelOrderUseCase.java) | Puerto de entrada | `cancelOrder(OrderId)` |

**Puertos de salida (`application.port.out`)**: lo que el sistema necesita. Son interfaces y las implementan los adaptadores secundarios.

| Clase | Tipo | Responsabilidad | Implementaciones |
|---|---|---|---|
| [`OrderRepositoryPort`](src/main/java/com/example/orders/application/port/out/OrderRepositoryPort.java) | Puerto de salida | `save`, `findById`, `findAll`, en lenguaje del dominio | `OrderJpaAdapter`, `InMemoryOrderRepositoryAdapter` |
| [`OrderNotificationPort`](src/main/java/com/example/orders/application/port/out/OrderNotificationPort.java) | Puerto de salida | Avisar al cliente de confirmaciones y cancelaciones | `LoggingOrderNotificationAdapter` |

**Servicios (`application.service`)**: implementan los puertos de entrada.

| Clase | Implementa | Usa los puertos |
|---|---|---|
| [`CreateOrderService`](src/main/java/com/example/orders/application/service/CreateOrderService.java) | `CreateOrderUseCase` | `OrderRepositoryPort` |
| [`GetOrderService`](src/main/java/com/example/orders/application/service/GetOrderService.java) | `GetOrderUseCase` | `OrderRepositoryPort` |
| [`ConfirmOrderService`](src/main/java/com/example/orders/application/service/ConfirmOrderService.java) | `ConfirmOrderUseCase` | `OrderRepositoryPort`, `OrderNotificationPort` |
| [`CancelOrderService`](src/main/java/com/example/orders/application/service/CancelOrderService.java) | `CancelOrderUseCase` | `OrderRepositoryPort`, `OrderNotificationPort` |

El patrón de todo caso de uso que modifica algo es **cargar → regla del dominio → guardar → avisar**:

```java
@Service
@Transactional
public class ConfirmOrderService implements ConfirmOrderUseCase {

    private final OrderRepositoryPort orderRepository;          // interfaz, no JPA
    private final OrderNotificationPort orderNotification;      // interfaz, no email

    @Override
    public Order confirmOrder(OrderId id) {
        Order order = orderRepository.findById(id)               // 1. cargar
                .orElseThrow(() -> new OrderNotFoundException(id));
        order.confirm();                                         // 2. regla de negocio (dominio)
        Order saved = orderRepository.save(order);               // 3. guardar
        orderNotification.notifyOrderConfirmed(saved);           // 4. avisar
        return saved;
    }
}
```

> En esta rama (`main`, versión **híbrida**) los servicios llevan `@Service` y `@Transactional`: es lo único de Spring que se permite en la aplicación. En la rama `nucleo-puro` desaparecen. Lo vemos en la [sección 11](#11--del-híbrido-al-núcleo-puro-el-diff).

### 8.3 ⚪ Infraestructura (`infrastructure`): los adaptadores

Aquí vive **todo lo técnico**. Los adaptadores **traducen** entre el mundo exterior y el núcleo, y no contienen reglas de negocio.

**Adaptadores primarios (driving), en `infrastructure.adapter.in`:**

| Clase | Tipo | Responsabilidad |
|---|---|---|
| [`OrderController`](src/main/java/com/example/orders/infrastructure/adapter/in/web/OrderController.java) | Adaptador REST | Traduce HTTP → caso de uso → HTTP. Depende solo de los **puertos de entrada**. |
| [`GlobalExceptionHandler`](src/main/java/com/example/orders/infrastructure/adapter/in/web/GlobalExceptionHandler.java) | Parte del adaptador REST | Traduce excepciones de dominio a HTTP: `OrderNotFoundException`→404, `InvalidOrderStateException`→409, `DomainException`→422, validación→400 y cualquier error inesperado→500 genérico, todo con `ProblemDetail`. Registra los errores en `logs/orders.log` (WARN los esperados, ERROR los inesperados). |
| [`CreateOrderRequest`](src/main/java/com/example/orders/infrastructure/adapter/in/web/dto/CreateOrderRequest.java), [`OrderItemRequest`](src/main/java/com/example/orders/infrastructure/adapter/in/web/dto/OrderItemRequest.java) | DTO de entrada | JSON de entrada con validación de **formato** (`@NotBlank`, `@Positive`). |
| [`OrderResponse`](src/main/java/com/example/orders/infrastructure/adapter/in/web/dto/OrderResponse.java), [`OrderItemResponse`](src/main/java/com/example/orders/infrastructure/adapter/in/web/dto/OrderItemResponse.java) | DTO de salida | El **contrato público** de la API, desacoplado del modelo de dominio. |
| [`OrderWebMapper`](src/main/java/com/example/orders/infrastructure/adapter/in/web/mapper/OrderWebMapper.java) | Mapper | `CreateOrderRequest` → `CreateOrderCommand` y `Order` → `OrderResponse`. |
| [`DemoDataLoader`](src/main/java/com/example/orders/infrastructure/adapter/in/cli/DemoDataLoader.java) | Adaptador de consola | Crea datos de ejemplo al arrancar **usando los mismos puertos que el REST**. |

**Adaptadores secundarios (driven), en `infrastructure.adapter.out`:**

| Clase | Tipo | Responsabilidad |
|---|---|---|
| [`OrderJpaAdapter`](src/main/java/com/example/orders/infrastructure/adapter/out/persistence/jpa/OrderJpaAdapter.java) | Adaptador de persistencia | **Implementa** `OrderRepositoryPort` con JPA. Activo salvo con el perfil `inmemory`. |
| [`OrderJpaEntity`](src/main/java/com/example/orders/infrastructure/adapter/out/persistence/jpa/OrderJpaEntity.java) | Modelo de persistencia | El "molde de la tabla" `orders`. ⚠️ **No** es la entidad de dominio. |
| [`OrderItemEmbeddable`](src/main/java/com/example/orders/infrastructure/adapter/out/persistence/jpa/OrderItemEmbeddable.java) | Modelo de persistencia | Fila de `order_items` (`@ElementCollection`). |
| [`SpringDataOrderRepository`](src/main/java/com/example/orders/infrastructure/adapter/out/persistence/jpa/SpringDataOrderRepository.java) | Herramienta del adaptador | `JpaRepository` de Spring Data. ⚠️ **No** es el puerto y nunca se inyecta en un servicio. |
| [`OrderJpaMapper`](src/main/java/com/example/orders/infrastructure/adapter/out/persistence/jpa/OrderJpaMapper.java) | Mapper | `Order` ⇄ `OrderJpaEntity`: la "aduana" entre dominio y base de datos. |
| [`InMemoryOrderRepositoryAdapter`](src/main/java/com/example/orders/infrastructure/adapter/out/persistence/inmemory/InMemoryOrderRepositoryAdapter.java) | Adaptador alternativo | **Implementa el mismo puerto** con un `Map`. Perfil `inmemory` y tests. |
| [`LoggingOrderNotificationAdapter`](src/main/java/com/example/orders/infrastructure/adapter/out/notification/LoggingOrderNotificationAdapter.java) | Adaptador de notificación | **Implementa** `OrderNotificationPort` escribiendo en el log (simula un email). |

> **🤔 ¿Por qué los `Response` están en `in` si son una salida?**
>
> Porque `in`/`out` **no** indica hacia dónde van los datos. Indica **quién inicia la conversación**:
>
> - `adapter/in` (primario, *driving*): el mundo exterior **llama al núcleo**. Un cliente HTTP llama a `OrderController`, que llama a `CreateOrderUseCase`.
> - `adapter/out` (secundario, *driven*): el núcleo **llama al mundo exterior**. `CreateOrderService` llama a `OrderRepositoryPort`, que implementa `OrderJpaAdapter`.
>
> Cada adaptador traduce **en los dos sentidos**. `OrderController` convierte `CreateOrderRequest` → `CreateOrderCommand` a la ida y `Order` → `OrderResponse` a la vuelta: es una sola petición HTTP con su respuesta. Lo mismo pasa con `OrderJpaAdapter`: `save` envía datos a la base de datos y `findById` los trae de vuelta. Si clasificáramos por la dirección de los datos, `OrderJpaMapper.toDomain` tendría que ir a `in`, y partiríamos el adaptador JPA en dos.
>
> Además, si `OrderResponse` estuviera en `out`, el controller tendría que importarlo desde `adapter.out` y fallaría la regla `driving_adapters_do_not_know_driven_adapters` de [`HexagonalArchitectureTest`](src/test/java/com/example/orders/architecture/HexagonalArchitectureTest.java) (ver la [sección 10](#10--tests-la-arquitectura-se-vigila-sola)).
>
> **Regla práctica:** un DTO pertenece al **adaptador que lo usa**. `CreateOrderRequest` y `OrderResponse` son el contrato de la API REST y viven en `in/web/dto`. `OrderJpaEntity` es el modelo de la base de datos y vive en `out/persistence/jpa`.

**Configuración y arranque:**

| Archivo | Responsabilidad |
|---|---|
| [`HexagonalOrdersApplication`](src/main/java/com/example/orders/HexagonalOrdersApplication.java) | `main` de Spring Boot. Está en la raíz para que el escaneo encuentre todas las capas. |
| [`OpenApiConfig`](src/main/java/com/example/orders/infrastructure/config/OpenApiConfig.java) | Metadatos de Swagger. El paquete `config` es el "pegamento" del framework. |
| [`application.yml`](src/main/resources/application.yml) | H2, JPA, consola H2, Swagger y datos de demo. Configurar también es infraestructura. |

Un adaptador secundario solo traduce y delega:

```java
@Component
@Profile("!inmemory")
public class OrderJpaAdapter implements OrderRepositoryPort {

    private final SpringDataOrderRepository repository;

    @Override
    public Order save(Order order) {
        OrderJpaEntity saved = repository.save(OrderJpaMapper.toEntity(order));   // dominio → JPA
        return OrderJpaMapper.toDomain(saved);                                    // JPA → dominio
    }
}
```

### 8.4 📏 Chuleta: ¿puede X importar Y?

| ¿Puede… importar…? | Dominio | Aplicación | Adaptador de entrada | Adaptador de salida | Spring / JPA |
|---|:-:|:-:|:-:|:-:|:-:|
| **Dominio** | ✅ | ❌ | ❌ | ❌ | ❌ |
| **Aplicación** | ✅ | ✅ | ❌ | ❌ | ⚠️ solo `@Service` y `@Transactional` (híbrido) |
| **Adaptador de entrada** | ✅ | ✅ (puertos de entrada) | ✅ | ❌ | ✅ |
| **Adaptador de salida** | ✅ | ✅ (puertos de salida) | ❌ | ✅ | ✅ |

Esta tabla no es solo documentación: está **codificada en ArchUnit** ([sección 10](#10--tests-la-arquitectura-se-vigila-sola)).

---

## 9. 🎬 Recorrido de una petición de principio a fin

`POST /api/orders/{id}/confirm` atravesando todas las capas:

```mermaid
sequenceDiagram
    autonumber
    actor Cliente as Cliente HTTP
    participant CTRL as OrderController<br/>(adaptador primario)
    participant UC as ConfirmOrderUseCase<br/>(puerto de entrada)
    participant SRV as ConfirmOrderService<br/>(aplicación)
    participant REPO as OrderRepositoryPort<br/>(puerto de salida)
    participant JPA as OrderJpaAdapter<br/>(adaptador secundario)
    participant DB as H2
    participant ORD as Order<br/>(dominio)
    participant NOTIF as OrderNotificationPort<br/>(puerto de salida)
    participant LOG as LoggingOrderNotificationAdapter

    Cliente->>CTRL: POST /api/orders/{id}/confirm
    CTRL->>UC: confirmOrder(new OrderId(id))
    UC->>SRV: (Spring inyectó ConfirmOrderService)
    SRV->>REPO: findById(id)
    REPO->>JPA: (implementación activa)
    JPA->>DB: SELECT … FROM orders
    DB-->>JPA: OrderJpaEntity
    JPA-->>SRV: Order (OrderJpaMapper.toDomain)
    SRV->>ORD: confirm()
    alt la transición no está permitida
        ORD-->>SRV: InvalidOrderStateException
        SRV-->>CTRL: se propaga la excepción (rollback)
        CTRL-->>Cliente: 409 Conflict (GlobalExceptionHandler)
    else PENDING → CONFIRMED
        SRV->>REPO: save(order)
        REPO->>JPA: OrderJpaMapper.toEntity → UPDATE
        SRV->>NOTIF: notifyOrderConfirmed(order)
        NOTIF->>LOG: log "[NOTIFICACION] … CONFIRMADA"
        SRV-->>CTRL: Order
        CTRL-->>Cliente: 200 OK + OrderResponse (OrderWebMapper)
    end
```

**Fíjate en esto:**

- El **controller** no sabe que existe JPA. El **servicio** no sabe que existe HTTP. El **dominio** no sabe que existe nada.
- La **regla** ("¿se puede confirmar?") la decide `Order`, no el controller ni el servicio.
- Hay **3 traducciones**: JSON ⇄ DTO (Jackson), DTO ⇄ dominio (`OrderWebMapper`) y dominio ⇄ JPA (`OrderJpaMapper`). Ese es el precio del desacoplamiento.
- El caso de uso es la **frontera de la transacción**. Si la notificación falla después de guardar, todo se deshace (lo prueba `UseCaseTransactionIntegrationTest`).

---

## 10. 🧪 Tests: la arquitectura se vigila sola

Cada capa se prueba de la forma más barata posible. Esa es una de las grandes ventajas de la arquitectura.

| Capa | Test | Cómo | Velocidad |
|---|---|---|---|
| 🔵 Dominio | `OrderTest`, `OrderItemTest`, `MoneyTest` | JUnit puro. Sin Spring, sin mocks | ⚡ milisegundos |
| 🟢 Aplicación | `CreateOrderServiceTest`, `GetOrderServiceTest`, `ConfirmOrderServiceTest`, `CancelOrderServiceTest` | Puertos conectados a `InMemoryOrderRepositoryAdapter` y a un `FakeOrderNotificationAdapter`. Sin Mockito | ⚡ milisegundos |
| ⚪ Adaptador REST | `OrderControllerTest` | `@WebMvcTest` + `@MockitoBean` de los puertos de entrada | 🚀 segundos |
| ⚪ Adaptador JPA | `OrderJpaAdapterTest` | `@DataJpaTest` contra H2 real | 🚀 segundos |
| 🔗 Punta a punta | `OrderFlowIntegrationTest`, `UseCaseTransactionIntegrationTest` | `@SpringBootTest` con todas las capas | 🐢 segundos |
| 🔌 Intercambio de adaptadores | `InMemoryProfileIntegrationTest` | Perfil `inmemory`: los mismos casos de uso con otro adaptador | 🐢 segundos |
| 🛡️ Arquitectura | `HexagonalArchitectureTest` | **ArchUnit**: 10 reglas | ⚡ ~1 s |

### 🛡️ El guardián: `HexagonalArchitectureTest`

En un solo módulo Maven nada impide que alguien importe JPA dentro del dominio "por prisa". ArchUnit lo impide: **el build falla** con un mensaje que explica la regla rota.

| Regla | Qué protege |
|---|---|
| `dependencies_point_inwards` | Infraestructura → Aplicación → Dominio, nunca al revés |
| `domain_is_framework_free` | El dominio no importa Spring, Jakarta, Hibernate ni Jackson |
| `application_only_uses_spring_stereotypes_and_transactions` | Contrato híbrido: de Spring, solo `@Service` y `@Transactional` |
| `application_knows_nothing_about_persistence_or_web` | Sin `jakarta.persistence`, servlet ni validation en los casos de uso |
| `input_ports_are_interfaces` / `output_ports_are_interfaces` | Los puertos son contratos |
| `services_implement_use_cases` | Cada servicio implementa un puerto de entrada |
| `driving_adapters_do_not_know_driven_adapters` (y viceversa) | El controller nunca habla con la base de datos directamente |
| `spring_data_repositories_stay_inside_persistence_adapter` | `JpaRepository` no se escapa del adaptador |

Por ejemplo, si alguien añade `@jakarta.persistence.Entity` a una clase del dominio:

```text
Architecture Violation - Rule 'no classes that reside in a package 'com.example.orders.domain..'
should depend on classes that reside in any package ['org.springframework..', 'jakarta..', ...],
because el dominio es Java puro: no conoce frameworks, bases de datos ni HTTP' was violated (1 times):
Class <com.example.orders.domain.model.BadIdea> is annotated with <jakarta.persistence.Entity>
```

---

## 11. 🔀 Del híbrido al núcleo puro: el diff

Este repositorio tiene **dos ramas** que compilan y pasan los mismos 47 tests:

| Rama | Estilo | Spring en la capa de aplicación |
|---|---|---|
| `main` | **Híbrido práctico** (el que se usa en la mayoría de empresas) | `@Service` + `@Transactional` |
| `nucleo-puro` | **Núcleo 100 % puro** (la versión "de libro") | Ninguno |

Para ver el cambio completo:

```bash
git diff main nucleo-puro
```

Para probar la versión pura:

```bash
git switch nucleo-puro
```

**1) Los servicios pierden las anotaciones** (mismo cambio en los 4):

```diff
 import com.example.orders.domain.model.Order;
 import com.example.orders.domain.model.OrderId;
-import org.springframework.stereotype.Service;
-import org.springframework.transaction.annotation.Transactional;

-@Service
-@Transactional
 public class ConfirmOrderService implements ConfirmOrderUseCase {
```

**2) Aparece `infrastructure/config/UseCaseConfig`**, que hace a mano lo que hacían las anotaciones: crea cada caso de uso, lo envuelve en una transacción desde fuera y lo publica con el tipo del puerto:

```java
@Configuration
public class UseCaseConfig {

    @Bean
    public ConfirmOrderUseCase confirmOrderUseCase(OrderRepositoryPort orderRepository,
                                                   OrderNotificationPort orderNotification) {
        return transactional(ConfirmOrderUseCase.class,
                new ConfirmOrderService(orderRepository, orderNotification), readWriteTransaction);
    }

    // … un @Bean por caso de uso …

    /** Proxy que abre la transacción, llama al servicio y hace commit/rollback. */
    private static <T> T transactional(Class<T> inputPort, T useCase, TransactionInterceptor transaction) {
        ProxyFactory proxyFactory = new ProxyFactory(useCase);
        proxyFactory.addAdvice(transaction);
        return inputPort.cast(proxyFactory.getProxy());
    }
}
```

**3) ArchUnit se endurece**: la aplicación ya no puede tocar Spring.

```diff
-    static final ArchRule application_only_uses_spring_stereotypes_and_transactions = noClasses()
+    static final ArchRule application_is_framework_free = noClasses()
             .that().resideInAPackage(APPLICATION)
-            .should().dependOnClassesThat(resideInAPackage("org.springframework..")
-                    .and(not(resideInAnyPackage(
-                            "org.springframework.stereotype..",
-                            "org.springframework.transaction.annotation.."))))
+            .should().dependOnClassesThat().resideInAPackage("org.springframework..")
```

**4) Lo que NO cambia:** los tests de dominio, de aplicación, de adaptadores e integración. Ni una línea. `UseCaseTransactionIntegrationTest` comprueba que el *rollback* funciona igual en las dos versiones.

| | 🟢 Híbrido (`main`) | 🔵 Núcleo puro (`nucleo-puro`) |
|---|---|---|
| **Lo que ganas** | Menos código; cualquier dev de Spring lo entiende al instante; `@Transactional(readOnly = true)` por método | La aplicación compila y se reutiliza **sin Spring** (otro framework, una Lambda, una CLI); el núcleo no tiene ninguna dependencia oculta |
| **Lo que cuesta** | La aplicación queda "atada" a 2 anotaciones de Spring (controlado por ArchUnit) | Una clase de configuración más (~80 líneas); transacciones vía AOP manual, menos familiar |
| **Recomendado si…** | Tu equipo vive en Spring y no planea salir de él (el 90 % de los casos) | El núcleo es un activo a largo plazo, se comparte entre runtimes, o quieres pureza didáctica |

> 🧠 **Moraleja:** la arquitectura hexagonal no es dogma. Lo esencial es que el **dominio** sea puro y que las **dependencias apunten hacia dentro**. Permitir `@Transactional` en los casos de uso es una concesión pragmática y consciente, **controlada por un test**.

---

## 12. 🍳 Receta: cómo añadir una funcionalidad

**Ejercicio guiado: "enviar una orden" (`SHIPPED`).** Trabaja **de dentro hacia fuera**:

```mermaid
flowchart LR
    A["1 · Dominio<br/>regla + test"] --> B["2 · Puerto de entrada<br/>ShipOrderUseCase"]
    B --> C["3 · Servicio<br/>ShipOrderService"]
    C --> D["4 · Puerto de salida<br/>(si hace falta)"]
    D --> E["5 · Adaptadores<br/>REST + notificación"]
    E --> F["6 · Tests<br/>+ verify"]
```

1. **Dominio:** en `OrderStatus` añade `SHIPPED` y la transición `CONFIRMED → SHIPPED`. En `Order` añade `ship()`. Escribe primero el test en `OrderTest` ("solo se envía una orden confirmada").
2. **Puerto de entrada:** crea `application/port/in/ShipOrderUseCase` con `Order shipOrder(OrderId id)`.
3. **Servicio:** crea `application/service/ShipOrderService` copiando el patrón de `ConfirmOrderService`: cargar → `order.ship()` → guardar → avisar.
4. **Puerto de salida:** añade `notifyOrderShipped(Order)` a `OrderNotificationPort`. El compilador te obligará a implementarlo en `LoggingOrderNotificationAdapter` (y en el fake de los tests).
5. **Adaptador REST:** en `OrderController` añade `POST /api/orders/{id}/ship` que llame a `ShipOrderUseCase`. `GlobalExceptionHandler` ya traduce los errores.
6. **Tests:** `ShipOrderServiceTest` con el adaptador en memoria, un caso en `OrderControllerTest` y ejecuta `./mvnw verify`. ArchUnit confirmará que respetaste las capas.

> ✅ Si en el paso 1 tuviste que tocar algo de Spring, JPA o HTTP… vuelve a empezar 😉

**Más ejercicios para dominar el patrón:**

| Ejercicio | Qué demuestra |
|---|---|
| Crea `EmailOrderNotificationAdapter` con `JavaMailSender` | Cambiar un adaptador secundario sin tocar el núcleo |
| Cambia H2 por PostgreSQL (dependencia + `application.yml`) | La base de datos es un detalle de configuración |
| Añade un listener de Kafka que cree órdenes | Un nuevo adaptador **primario** que reutiliza `CreateOrderUseCase` |
| Añade un `ProductCatalogPort` para validar precios contra otro servicio | Un nuevo puerto de **salida** definido por las necesidades del núcleo |
| Separa el proyecto en módulos Maven (`domain`, `application`, `infrastructure`) | Pasar de "vigilado por tests" a "imposible de compilar si rompes la regla" |

---

## 13. 🚦 ¿Cuándo usarla? (y cuándo NO)

La arquitectura hexagonal **tiene un coste**: más archivos, más interfaces, mappers entre modelos y más tiempo hasta el primer endpoint. Solo merece la pena cuando lo que protege (el negocio) vale más que ese coste.

| | Tipo de proyecto | Recomendación |
|---|---|---|
| 🔴 | **CRUD simple / API pequeña** (formularios, tablas, poca lógica) | **No.** Usa capas clásicas o Spring Data REST. Aquí los mappers y puertos son pura ceremonia. |
| 🔴 | **Prototipo, MVP, hackathon, prueba de concepto** | **No.** La prioridad es validar rápido. Ya refactorizarás si sobrevive. |
| 🔴 | **Scripts, jobs batch sencillos, funciones serverless pequeñas** | **No.** Una clase bien escrita basta. |
| 🔴 | **BFF / gateway** que solo reenvía y transforma llamadas | **No.** No hay dominio que proteger. |
| 🟡 | **Microservicio pequeño con algo de lógica** | **Versión ligera:** dominio separado + puerto solo para la persistencia. |
| 🟢 | **Dominio con reglas de negocio reales** (estados, cálculos, validaciones, políticas) | **Sí.** Es exactamente para lo que existe. |
| 🟢 | **Varios canales de entrada o salida** (REST + colas + batch; BD + APIs externas) | **Sí.** Los puertos evitan duplicar la lógica por canal. |
| 🟢 | **Sistemas de vida larga** (años) o con tecnología que cambiará | **Sí.** Cambiar BD, framework o proveedor no toca el negocio. |
| 🟢 | **Equipos grandes o varios equipos** sobre el mismo código | **Sí.** Las fronteras claras reducen conflictos. |
| 🟢 | **Alta exigencia de tests** (finanzas, salud, seguros, logística) | **Sí.** El dominio se prueba en milisegundos y sin infraestructura. |

```mermaid
flowchart TD
    Q1{"¿Hay reglas de negocio<br/>más allá de guardar y leer?"}
    Q1 -- No --> R1["🔴 Capas clásicas / CRUD"]
    Q1 -- Sí --> Q2{"¿Vivirá más de 1 año<br/>o crecerá en funcionalidades?"}
    Q2 -- No --> R2["🔴 Simple primero.<br/>Refactoriza si sobrevive"]
    Q2 -- Sí --> Q3{"¿Varios canales de entrada/salida<br/>o tecnología que puede cambiar?"}
    Q3 -- No --> R3["🟡 Versión ligera:<br/>dominio puro + puerto de persistencia"]
    Q3 -- Sí --> R4["🟢 Arquitectura hexagonal completa"]
```

**Señales de que la necesitas** (si marcas 3 o más, adelante):

- [ ] Tu lógica de negocio está repartida entre controllers, servicios y consultas SQL.
- [ ] No puedes probar una regla de negocio sin levantar Spring o la base de datos.
- [ ] Cambiar de proveedor (BD, correo, pagos) implicaría tocar decenas de clases.
- [ ] La misma lógica está duplicada en el endpoint REST y en el consumidor de mensajes.
- [ ] Las entidades JPA tienen métodos de negocio *y* anotaciones de Jackson *y* de validación.
- [ ] Hay "miedo a tocar" porque no se sabe qué se rompe.

**La versión ligera** (punto medio razonable): mantén `domain` puro con sus reglas y sus tests, crea **solo** los puertos de salida que de verdad aíslan algo (persistencia, servicios externos) y deja que el controller llame directamente a un servicio sin interfaz de entrada. Puedes crecer hacia la versión completa cuando lo pida el proyecto.

---

## 14. ⚠️ Antipatrones y errores comunes

| ❌ Error | 🔎 Síntoma | ✅ Solución |
|---|---|---|
| Usar la `@Entity` JPA como modelo de dominio | El dominio importa `jakarta.persistence` | Separa `Order` (dominio) de `OrderJpaEntity` (persistencia) con un mapper |
| Inyectar `SpringDataOrderRepository` en un servicio | El caso de uso depende de Spring Data | El servicio usa `OrderRepositoryPort`; el `JpaRepository` vive dentro del adaptador |
| Recibir el DTO HTTP en el caso de uso | `CreateOrderService` importa `CreateOrderRequest` | Usa un Command (`CreateOrderCommand`) propio de la aplicación |
| Dominio anémico | `Order` solo tiene getters/setters y las reglas están en el servicio | Mueve las reglas al dominio: `order.confirm()`, no `order.setStatus(...)` |
| Puertos definidos "por la tecnología" | `OrderJpaPort` con métodos como `findByStatusNativeQuery` | El puerto habla el idioma del negocio: `findById`, `save` |
| El controller hace de todo | `if` de negocio en el controller | El controller solo traduce: HTTP → caso de uso → HTTP |
| Excepciones HTTP en el dominio | `throw new ResponseStatusException(404)` en un servicio | Lanza `OrderNotFoundException` y tradúcela en `GlobalExceptionHandler` |
| Adaptadores que se llaman entre sí | El controller usa el adaptador JPA | Todo pasa por el núcleo (ArchUnit lo prohíbe) |
| Sobre-ingeniería | Interfaces, mappers y puertos para un CRUD de 3 tablas | Revisa la [sección 13](#13--cuándo-usarla-y-cuándo-no). No todo proyecto la necesita |
| Una interfaz por cada clase "por si acaso" | `IOrderMapper`, `IOrderWebMapper`… | Solo los **puertos** son interfaces; mappers y adaptadores son clases normales |

---

## 15. 📖 Glosario

| Término | Significado |
|---|---|
| **Dominio** | El modelo del negocio: entidades, value objects y reglas. No depende de nada. |
| **Entidad** | Objeto con **identidad** que persiste en el tiempo (`Order`). Dos entidades son iguales si tienen el mismo id. |
| **Value Object** | Objeto definido por su **valor**, inmutable y auto-validado (`Money`, `OrderItem`, `OrderId`). |
| **Agregado / Raíz de agregado** | Grupo de objetos que se modifican juntos; solo se accede a ellos a través de la raíz (`Order`). |
| **Caso de uso** | Una acción que el sistema ofrece (`ConfirmOrderUseCase`). Orquesta el dominio. |
| **Puerto** | Interfaz que define el núcleo para hablar con el exterior. **De entrada:** lo que ofrece. **De salida:** lo que necesita. |
| **Adaptador** | Implementación concreta que conecta un puerto con una tecnología. **Primario (driving):** invoca el núcleo. **Secundario (driven):** el núcleo lo invoca a través de un puerto. |
| **Driving / Driven** | *Driving* = el que "conduce" la aplicación (lado izquierdo, `adapter/in`). *Driven* = lo que la aplicación "conduce" (lado derecho, `adapter/out`). Depende de **quién inicia la llamada**, no de hacia dónde van los datos: por eso `OrderResponse` está en `in`. |
| **Command** | Objeto de entrada de un caso de uso, independiente del transporte (`CreateOrderCommand`). |
| **DTO** | Objeto de transferencia del adaptador (JSON de la API). No entra al núcleo. |
| **Mapper** | Traduce entre modelos de distintas capas (`OrderWebMapper`, `OrderJpaMapper`). |
| **Regla de dependencia** | Las dependencias del código apuntan siempre hacia el centro. |
| **DIP (Inversión de Dependencias)** | Los módulos de alto nivel no dependen de los de bajo nivel: ambos dependen de abstracciones (los puertos). |
| **Composition Root** | El lugar donde se conectan las piezas. Aquí es Spring con `@Service`/`@Component`, o `UseCaseConfig` en la versión pura. |
| **ProblemDetail** | Formato estándar (RFC 9457) para errores HTTP en JSON. |

---

## 16. 🧠 Mapa mental

```mermaid
mindmap
  root((Arquitectura Hexagonal))
    Origen
      Alistair Cockburn
      Idea 1994 · publicada 2005
      Alias Ports and Adapters
    Núcleo
      Dominio
        Entidades
        Value Objects
        Reglas de negocio
      Aplicación
        Casos de uso
        Puertos de entrada
        Puertos de salida
    Exterior
      Adaptadores primarios
        REST
        CLI
        Tests
      Adaptadores secundarios
        Base de datos
        Notificaciones
        APIs externas
    Reglas
      Dependencias hacia el centro
      Inversión de dependencias
      ArchUnit como guardián
    Úsala si
      Reglas de negocio reales
      Varios canales
      Vida larga
    Evítala si
      CRUD simple
      Prototipo o MVP
      Script pequeño
```

---

## 17. 🧭 Navegación rápida: si buscas X, ve a Y

| Si buscas… | Ve a… |
|---|---|
| Una **regla de negocio** | `domain/model` (`Order`, `OrderItem`, `OrderStatus`) |
| **Qué sabe hacer** el sistema | `application/port/in` (los `*UseCase`) |
| **Cómo** lo hace (orquestación) | `application/service` (los `*Service`) |
| **Qué necesita** del exterior | `application/port/out` (los `*Port`) |
| La **API REST** | `infrastructure/adapter/in/web` |
| Cómo se **traducen los errores** a HTTP | `GlobalExceptionHandler` |
| La **base de datos** | `infrastructure/adapter/out/persistence/jpa` |
| Cómo se **notifica** | `infrastructure/adapter/out/notification` |
| La **configuración** | `infrastructure/config` y `application.yml` |
| Las **reglas de arquitectura** | `src/test/.../architecture/HexagonalArchitectureTest.java` |
| La **versión pura** | rama `nucleo-puro` → `infrastructure/config/UseCaseConfig.java` |

---

## 18. 📚 Referencias

- Alistair Cockburn, [*Hexagonal Architecture*](https://alistair.cockburn.us/hexagonal-architecture/) (2005). El artículo original.
- Alistair Cockburn y Juan Manuel Garrido de Paz, *Hexagonal Architecture Explained* (2024). El libro de referencia del propio autor.
- Juan Manuel Garrido de Paz, [*Hexagonal Architecture*](https://jmgarridopaz.github.io/content/whathais.html) y su [entrevista a Alistair Cockburn](https://jmgarridopaz.github.io/content/interviewalistair.html).
- Jeffrey Palermo, [*The Onion Architecture*](https://jeffreypalermo.com/2008/07/the-onion-architecture-part-1/) (2008).
- Robert C. Martin, [*The Clean Architecture*](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html) (2012) y el libro *Clean Architecture* (2017).
- Tom Hombergs, *Get Your Hands Dirty on Clean Architecture* (2.ª ed., 2023). Hexagonal con Java y Spring, muy práctico.
- Herberto Graça, [*DDD, Hexagonal, Onion, Clean, CQRS… How I put it all together*](https://herbertograca.com/2017/11/16/explicit-architecture-01-ddd-hexagonal-onion-clean-cqrs-how-i-put-it-all-together/).
- [ArchUnit](https://www.archunit.org/): tests de arquitectura para Java.

---

<p align="center"><b>¿Te sirvió? Úsalo como base, rompe cosas a propósito y deja que ArchUnit te avise. 🛡️</b></p>
