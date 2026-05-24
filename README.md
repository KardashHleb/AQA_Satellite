# API Automation

Black-box API-тесты для проекта спутникового центра управления. Проект **не входит** в проект `satellite-manager` и запускается отдельно.

## Предусловия

Основной проект satellite-manager поднят и доступен по HTTP (через Docker Compose из корня основного репозитория проекта satellite-manager):

```bash
docker compose up --build
```

Проверка:

| Сервис | URL | Health |
|--------|-----|--------|
| server | http://localhost:8082 | http://localhost:8082/actuator/health |
| mission-service | http://localhost:8083 | http://localhost:8083/actuator/health |
| telemetry-service | http://localhost:8084 | http://localhost:8084/actuator/health |

После первого запуска server создаёт сид **RU Basic** (спутники `ДЗЗ-1`, `Связь-1` и др.) — часть тестов опирается на эти данные.

## Запускать рекомендую следующей командой

```powershell
.\gradlew.bat clean test allureServe --continue
```


## Запуск тестов

Команды выполняются из корня этого репозитория. В **PowerShell** на Windows перед `gradlew.bat` нужен префикс `.\` (иначе команда не найдётся).

### Только тесты

```powershell
# Windows (PowerShell)
.\gradlew.bat clean test
```

```bash
# Linux / macOS
./gradlew clean test
```

Прогон без очистки `build/`:

```powershell
.\gradlew.bat test
```

### Тесты + Allure в браузере

Allure пишет сырые результаты в `build/allure-results` даже при упавших тестах. Чтобы **`allureServe` запустился после failed-тестов**, добавьте `--continue`:

```powershell
.\gradlew.bat clean test allureServe --continue
```

Без `--continue` Gradle остановится на `:test FAILED` и до `allureServe` не дойдёт.

Только отчёт по уже прогнанным тестам (результаты в `build/allure-results`):

```powershell
.\gradlew.bat allureServe
```

Скрипт: тесты, затем Allure **в любом случае** (даже если тесты упали):

```powershell
.\scripts\run-tests-and-allure.ps1
```

### Allure: HTML на диске (без веб-сервера)

```powershell
.\gradlew.bat allureReport
```

Открыть: `build/reports/allure-report/index.html`.

Остановка локального сервера Allure (`allureServe`): **Ctrl+C**.

### Пример отчёта (скриншот)

В папке [`png/`](png/) лежит принт-скрин локального Allure Report после прогона тестов — для наглядности в репозитории, без обязательного запуска `allureServe`.

## Allure: как устроен отчёт

### Объём и имена тестов

- В прогоне **24 теста** — по одному JUnit-методу на каждый целевой HTTP-сценарий (см. таблицу покрытия ниже).
- Название в отчёте совпадает с **`@DisplayName`** в Java, например `GET /api/crud/satellites/{id}` или `POST /api/.../activate` — то же, что в коде тест-класса.
- Имя метода (`getSatelliteById`, `activateSatellite` и т.д.) в Suites тоже видно, но в списке тестов отображается в первую очередь **DisplayName** (ручка API).

### Группировка (Behaviors)

На тест-классах заданы **`@Epic`** и **`@Feature`** (Allure):

| Epic | Feature (примеры) | Класс |
|------|-------------------|--------|
| Server | Space operations, CRUD constellations, CRUD satellites, … | `SpaceOperationApiTest`, `ConstellationCrudApiTest`, … |
| Telemetry service | Registry | `KnownSatellitesApiTest` |
| Mission service | Remote overview | `RemoteOverviewApiTest` |

В отчёте раздел **Behaviors** (дерево Epic → Feature → тесты) показывает, какой блок API падал или прошёл.

### Описание ошибок при падении

Настройка в коде: `allure-junit5`, `allure-rest-assured`, базовый класс `BaseApiTest` с фильтром `AllureRestAssured` и логированием REST Assured при failed assertion.

Для **упавшего** теста в Allure доступно:

| Что видно | Откуда |
|-----------|--------|
| **Текст ошибки** | JUnit / Rest Assured (например, `JSON path id doesn't match. Expected: not null Actual: null`) |
| **Stack trace** | полная цепочка до строки в Java (`TestData`, тест-класс, Rest Assured) |
| **Request** (attachment) | URL, заголовки, тело запроса (JSON) |
| **HTTP/1.1 …** (attachment) | код ответа и тело ответа сервера |

По вложениям можно понять **характер сбоя** (неверный статус, пустое поле в JSON, неверный контракт) без повторного запуска с отладчиком. Сырые результаты пишутся в `build/allure-results` (`src/test/resources/allure.properties`).

Отдельной типологии дефектов в проекте **нет** — классификация через сообщение assertion и HTTP-вложения.

## Покрытие API (24 эндпоинта)

| # | Метод | Путь | Тест-класс |
|---|--------|------|------------|
| 1 | GET | `/api/constellations` | `SpaceOperationApiTest` |
| 2 | GET | `/api/constellations/{name}` | `SpaceOperationApiTest` |
| 3 | GET | `/api/overview` | `SpaceOperationApiTest` |
| 4 | POST | `/api/add-satellites` | `SpaceOperationApiTest` |
| 5 | POST | `/api/missions` | `SpaceOperationApiTest` |
| 6 | POST | `.../activate` | `SpaceOperationApiTest` |
| 7 | POST | `.../deactivate` | `SpaceOperationApiTest` |
| 8 | POST | `.../photo` | `SpaceOperationApiTest` |
| 9 | POST | `.../send-data` | `SpaceOperationApiTest` |
| 10 | GET | `/api/crud/constellations` | `ConstellationCrudApiTest` |
| 11 | GET | `/api/crud/constellations/{name}` | `ConstellationCrudApiTest` |
| 12 | POST | `/api/crud/constellations` | `ConstellationCrudApiTest` |
| 13 | PUT | `/api/crud/constellations/{name}` | `ConstellationCrudApiTest` |
| 14 | DELETE | `/api/crud/constellations/{name}` | `ConstellationCrudApiTest` |
| 15 | GET | `/api/crud/satellites/by-constellation/{name}` | `SatelliteCrudApiTest` |
| 16 | GET | `/api/crud/satellites/{id}` | `SatelliteCrudApiTest` |
| 17 | POST | `/api/crud/satellites` | `SatelliteCrudApiTest` |
| 18 | DELETE | `/api/crud/satellites/{id}` | `SatelliteCrudApiTest` |
| 19 | GET | `/api/crud/energy-systems/{id}` | `EnergySystemCrudApiTest` |
| 20 | PATCH | `/api/crud/energy-systems/{id}` | `EnergySystemCrudApiTest` |
| 21 | GET | `/api/crud/satellite-states/{id}` | `SatelliteStateCrudApiTest` |
| 22 | PATCH | `/api/crud/satellite-states/{id}` | `SatelliteStateCrudApiTest` |
| 23 | GET | `/api/remote/overview` (mission, :8083) | `RemoteOverviewApiTest` |
| 24 | GET | `/api/telemetry/known-satellites` (:8084) | `KnownSatellitesApiTest` |

Каждый тест атомарен: один HTTP-вызов целевой ручки; подготовка данных (если нужна) выполняется в том же методе.

## Стек

- Java 21, Gradle (Groovy DSL)
- JUnit 5, REST Assured
- Allure: Java-адаптеры 2.34.0 (`allure-junit5`, `allure-rest-assured`), commandline 2.42.0 (`allureServe` / `allureReport`)

## Типичные ошибки

| Симптом | Причина |
|---------|---------|
| Connection refused | Не запущен docker compose / сервисы |
| 404 на `RU Basic` | Server не успел инициализировать сид — перезапустите `server` |
| Mission test failed | `mission-service` не видит server (`SERVER_URL`) |
| 24 tests, много failed | Проверьте все три порта 8082–8084 |
