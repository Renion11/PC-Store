# PC Store — уеб базирана система за електронна търговия с компютърни компоненти и периферни устройства

Курсов проект по **Софтуерна архитектура**. Spring Boot + Thymeleaf + Spring Data JPA + H2, с приложени 6 Design Patterns.

---

## 1. Технологии

| Изискване              | Какво е използвано |
|------------------------|---------------------|
| Език                   | Java 27 |
| Build tool              | Maven |
| Web framework          | Spring Boot 4.1.2 (Spring Web) |
| Архитектура             | MVC, слоеста (model / repository / service / controller / config / designpatterns) |
| Представяне             | Thymeleaf |
| Достъп до данни          | Spring Data JPA (Hibernate) |
| База данни               | H2 (in-memory) |
| Валидация                | Spring Boot Starter Validation (Jakarta Bean Validation) |

> **Важно за Spring Boot 4.x**: приложението използва **Jakarta namespace**
> (`jakarta.persistence.*`, `jakarta.validation.*`, `jakarta.servlet.*`),
> а не остарелия `javax.*`. Това е нормално и очаквано за Spring Boot 4.

---

## 2. Как се стартира проектът в IntelliJ IDEA

1. Разархивирай `.zip`-а в произволна папка.
2. Отвори IntelliJ IDEA → **File → Open...** → избери папката `pc-store` (тази, в която е `pom.xml`).
3. IntelliJ ще разпознае Maven проекта автоматично и ще изтегли зависимостите
   (изисква се интернет връзка при първото отваряне, за да се изтеглят от Maven Central).
4. Увери се, че в **File → Project Structure → Project** е избран **SDK: 27** (JDK 27).
   Ако нямаш инсталирана JDK 27, IntelliJ може да я предложи за автоматично изтегляне
   (**Project Structure → SDKs → Add SDK → Download JDK → version 27**).
5. Намери класа `PcStoreApplication` (в `src/main/java/com/ecommerce/pcstore/`)
   и го стартирай с десен бутон → **Run 'PcStoreApplication'**.
6. Отвори браузър на: **http://localhost:8080/**

### Демо акаунти (зареждат се автоматично при старт чрез `DataInitializer`)

| Роля          | Имейл               | Парола   |
|---------------|---------------------|----------|
| Администратор | admin@pcstore.bg    | admin123 |
| Клиент        | ivan@example.com    | 1234     |

### H2 конзола (преглед на базата данни "на живо")

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:pcstoredb`
- Username: `sa`, Password: *(празно)*

### Примерни кодове за отстъпка (за тестване на checkout)

| Код          | Тип        | Ефект                                   |
|--------------|------------|------------------------------------------|
| WELCOME10    | PERCENTAGE | -10% от сумата на поръчката              |
| SAVE20       | FIXED      | -20 лв. фиксирано                        |

---

## 3. Структура на проекта

```
src/main/java/com/ecommerce/pcstore/
 ├─ model/            → JPA entities (Customer, Product, Order, ...)
 ├─ repository/       → Spring Data JPA интерфейси
 ├─ service/          → бизнес логика (не-pattern-специфична)
 ├─ controller/       → MVC контролери (Thymeleaf views)
 ├─ config/           → DataInitializer (примерни данни)
 └─ designpatterns/
     ├─ creational/   → Builder, Factory Method
     ├─ structural/   → Facade, Adapter
     └─ behavioral/   → Strategy, Observer
src/main/resources/
 ├─ templates/        → Thymeleaf HTML темплейти
 ├─ static/css/       → стилове
 └─ application.properties
```

---

## 4. Приложени Design Patterns (6, по 2 от всяка категория)

### Creational

1. **Builder** — `designpatterns/creational/OrderBuilder.java`
   Сглобява обект `Order` стъпка по стъпка (клиент → адрес → артикули → отстъпка → обща сума),
   вместо конструктор с много параметри. Използва се от `OrderFacade` по време на checkout.

2. **Factory Method** — `designpatterns/creational/PaymentProcessorFactory.java`
   Връща конкретна имплементация на `PaymentProcessor` (`CardPaymentProcessor` /
   `CashOnDeliveryPaymentProcessor`) според избрания `PaymentMethod`, без клиентският код
   да знае за конкретните класове.

### Structural

3. **Facade** — `designpatterns/structural/OrderFacade.java`
   Единна входна точка за целия checkout процес — координира количка, наличности,
   отстъпки (Strategy), Builder, Factory Method и Observer зад един метод `checkout(...)`.

4. **Adapter** — `designpatterns/structural/PaymentAdapter.java` +
   `designpatterns/structural/ExternalPaymentGateway.java`
   Симулираната "външна" платежна система (`ExternalPaymentGateway`) има несъвместим метод
   `makeTransaction(double)`. `PaymentAdapter` я "превежда" към очаквания от приложението
   интерфейс `PaymentProcessor.process(Order)`. Използва се от `PaymentProcessorFactory`
   за метод на плащане CARD.

### Behavioral

5. **Strategy** — `designpatterns/behavioral/DiscountStrategy.java` + 3 имплементации
   (`PercentageDiscountStrategy`, `FixedDiscountStrategy`, `ThresholdDiscountStrategy`).
   Избира се динамично според кода на отстъпка и се прилага директно върху
   междинната сума на поръчката в `OrderFacade.checkout`.

6. **Observer** — `designpatterns/behavioral/OrderSubject.java` + `EmailNotificationObserver`.
   При всяка промяна на статус на поръчка (`OrderService.changeStatus`) всички регистрирани
   наблюдатели биват уведомени (симулирано имейл известие в конзолния лог). Нов канал за
   известяване (напр. SMS) може да се добави само чрез нов клас, имплементиращ
   `OrderStatusObserver`, без да се променя `OrderService`.

Всеки клас съдържа Javadoc коментар с: **проблем / защо е избран / употреба в проекта** —
директно копируем материал за главата "Design Patterns" в документацията.

---

## 5. Допълнителна функционалност по темата (т. 2.9)

1. **Технически характеристики** — всеки продукт има специфични за темата полета:
   `componentType` (CPU, MOTHERBOARD, RAM, GPU...), `brand`, `socket` и `warrantyMonths`,
   показани на страницата с детайли за продукта.

2. **Проверка за съвместимост** — `CompatibilityService` проверява дали CPU и дънна
   платка са съвместими по `socket` и предлага съвместими дъна на страницата с детайли
   за избран процесор.

---

## 6. Бележки за изпита/защитата

- Паролите се пазят в чист текст — целенасочено опростяване, за да остане фокусът
  върху архитектурата и patterns; споменато е изрично в Javadoc на `CustomerService`.
  За production би се ползвал `BCryptPasswordEncoder` (Spring Security).
- Плащането е изцяло симулирано (`PaymentAdapter` / `CashOnDeliveryPaymentProcessor`) —
  съответства на изискването да няма реална payment интеграция.
- Известията (Observer) са симулирани чрез логване в конзолата — виждат се в Run прозореца
  на IntelliJ при промяна на статус на поръчка.
- `spring.jpa.hibernate.ddl-auto=create-drop` означава, че базата се пресъздава при всяко
  стартиране — удобно за демонстрация, но означава, че данните не се пазят между рестарти.
