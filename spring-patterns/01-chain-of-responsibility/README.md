# Вход по паролю или одноразовому приглашению

Организатор мастерской входит как `host` по паролю и выдаёт гостю приглашение на пять минут. Гость предъявляет код один раз и получает собственную сессию. При повторном входе с тем же кодом сервер должен вернуть HTTP 401.

Парольный вход, сессия организатора и выдача кодов уже работают. Предстоит создать провайдер приглашений и подключить стандартный HTTP-фильтр Spring Security, через который гость войдёт в приложение. Понадобится JDK 25. Maven Wrapper входит в проект.

## 1. Воспроизвести исходное поведение

Из папки с `pom.xml` запусти тесты. В Windows используй `mvnw.cmd`.

```sh
./mvnw test
```

На старте четыре теста проходят, три падают. В [LoginTest.java](src/test/java/training/login/LoginTest.java) найди две точки входа: один тест вызывает менеджер напрямую, остальные проверки приглашений посылают HTTP-запросы через фильтры Spring Security. После каждого этапа запускай тесты снова.

## 2. Создать провайдер приглашений

Создай класс `InvitationAuthenticationProvider` в пакете `training.login` и реализуй интерфейс Spring Security `AuthenticationProvider`. Добавь в конструктор параметр `OneTimeTokenService invitations` и сохрани его в поле. Метод `LoginSecurity.invitations()` уже регистрирует бин `InMemoryOneTimeTokenService` из Spring Security. Spring передаст провайдеру тот же экземпляр, через который контроллер выдаёт коды. [LoginSecurity.java](src/main/java/training/login/LoginSecurity.java) · [WorkshopController.java](src/main/java/training/login/WorkshopController.java)

В `LoginSecurity` Spring уже собирает упорядоченный `List<AuthenticationProvider>` и передаёт его в `ProviderManager`.

Перед реализацией прочитай описания `supports` и `authenticate`: какой аргумент получает каждый метод и что может вернуть провайдер? Затем найди на схеме `ProviderManager`, кто вызывает эти методы и передаёт запрос следующему провайдеру. [Контракт AuthenticationProvider](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/authentication/AuthenticationProvider.html) · [Архитектура аутентификации в Spring Security](https://docs.spring.io/spring-security/reference/7.2/servlet/authentication/architecture.html#servlet-authentication-providermanager)

1. Зарегистрируй класс как бин. В этом упражнении каждый тип запроса поддерживает ровно один провайдер, поэтому подойдёт любой порядок бинов в списке.
2. Реализуй `supports`. Провайдер принимает `OneTimeTokenAuthenticationToken` и пропускает парольный `UsernamePasswordAuthenticationToken`.
3. В `authenticate` передай входящий `OneTimeTokenAuthenticationToken` в метод `invitations.consume(...)`.[^consume] Если код неизвестен, истёк или уже использован, метод вернёт `null`. В этом случае выброси `BadCredentialsException`. При успехе возьми имя из возвращённого `OneTimeToken` и верни аутентифицированный токен с ролью `ROLE_GUEST`. В результате код приглашения хранить нельзя. [Контракт OneTimeTokenService.consume](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/authentication/ott/OneTimeTokenService.html#consume(org.springframework.security.authentication.ott.OneTimeTokenAuthenticationToken))

[^consume]: `consume` уже реализован в `InMemoryOneTimeTokenService` из Spring Security.

**Контрольная точка.** Тест `providerAuthenticatesAnIssuedInvitationOnce` должен пройти. Он проверяет выбор провайдера, имя и роль гостя и повторное погашение кода. Два теста HTTP-входа пока остаются красными.

## 3. Подключить вход через HTTP-фильтр

В методе `security` класса `LoginSecurity` подключи стандартный `OneTimeTokenAuthenticationFilter` к `SecurityFilterChain`. Передай фильтру тот же `ProviderManager`, который обслуживает парольный вход. Для `POST /login/ott` фильтр сам читает параметр формы `token` и передаёт менеджеру `OneTimeTokenAuthenticationToken`.

- При успехе сохрани аутентификацию в HTTP-сессии и перенаправь гостя на `/me`. Следующий запрос с той же сессией должен вернуть имя гостя. Выпуск приглашений доступен только организатору.
- При ошибке верни HTTP 401. Запрос без токена защиты от подделки межсайтовых запросов (CSRF) должен получить HTTP 403 до вызова менеджера.

<details>
<summary>Подсказка по настройке фильтра</summary>

У `OneTimeTokenAuthenticationFilter` есть настройки для менеджера, хранения контекста и обработки успеха или ошибки. Для сессии пригодятся `HttpSessionSecurityContextRepository` и `ChangeSessionIdAuthenticationStrategy`. Метод `HttpSecurity.addFilterAt` позволяет поставить фильтр на стандартную позицию его класса.

</details>

**Контрольная точка.** Запусти `./mvnw test`. Все семь тестов должны пройти. Один HTTP-тест прослеживает действующий код от выдачи до гостевой сессии и проверяет отказ при повторном входе. Другой проверяет, что неизвестный код дошёл до общего менеджера и фильтр вернул 401. Если парольный провайдер стоит первым, его `supports` вернёт `false` для приглашения. Если первым ответил провайдер приглашений, обход уже завершён.

## 4. Проследить два входа на доске

Разложи карточки провайдеров в порядке, который получился в контексте Spring. Для каждого запроса отдельно выпиши вызовы `supports` и `authenticate`. Затем поменяй карточки местами. Какие вызовы `supports` добавились или исчезли? Почему вход по-прежнему успешен?

<details>
<summary>Пример двух успешных входов, когда провайдер приглашений стоит первым</summary>

```mermaid
flowchart TB
    entry(["ProviderManager получает Authentication"])
    entry --> first{"Приглашение поддерживает тип?"}
    first -->|код| invite[["InvitationAuthenticationProvider.authenticate"]]
    invite -->|код погашен| guest(["Вернуть гостя и завершить обход"])
    first -->|пароль| second{"Парольный провайдер поддерживает тип?"}
    second -->|да| password[["DaoAuthenticationProvider.authenticate"]]
    password -->|пароль верен| host(["Вернуть организатора и завершить обход"])
```

</details>

**Вопрос для разбора.** Чем отличаются три исхода: `supports` вернул `false`, `authenticate` вернул `null`, `authenticate` выбросил `BadCredentialsException`? В первых двух случаях поиск продолжается. В третьем менеджер запоминает ошибку и может попробовать другого подходящего провайдера. В этой задаче парольный провайдер пропускает тип приглашения, поэтому ошибка дойдёт до фильтра. Первый успешный ответ завершает поиск. [Контракт ProviderManager](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/authentication/ProviderManager.html)

## Проверить через HTTP

Задай временный пароль организатора и запусти приложение из папки задачи. Базовый адрес для всех запросов — `http://127.0.0.1:8080`.

```sh
export WORKSHOP_PASSWORD='local-workshop-only'
./mvnw spring-boot:run
```

В HTTP-клиенте используй отдельные сессии для организатора и гостя. В каждой сохраняй полученные cookie и отправляй их со следующими запросами. Перед каждым `POST` выполни `GET /csrf` в той же сессии. Передай текст ответа в поле `_csrf` вместе с остальными полями формы в формате `application/x-www-form-urlencoded`.

1. **Войди как организатор.** Отправь `POST /login` с полями `username=host` и `password`. В `password` передай значение `WORKSHOP_PASSWORD`. Ожидай `302` с перенаправлением на `/me`. При переходе по этому адресу `GET /me` вернёт `200` и текст `host`.
2. **Выдай приглашение.** В сессии организатора отправь `POST /invitations` с единственным полем `_csrf`. Ожидай `200`. Скопируй код из тела ответа. Он действует пять минут и теряет силу при перезапуске приложения.
3. **Войди как гость.** В гостевой сессии отправь `POST /login/ott`. В поле `token` передай код приглашения. После реализации входа ожидай `302` с перенаправлением на `/me`. Запрос `GET /me` с гостевыми cookie вернёт `200` и текст `guest`.
4. **Проверь одноразовость кода.** Открой новую сессию без cookie, получи для неё токен через `GET /csrf` и повтори `POST /login/ott` с тем же кодом приглашения. Ожидай `401`.

Какой класс Spring играет роль маршрутизатора, который перебирает провайдеры, и по какому результату он останавливается?
