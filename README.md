# REST API Aggregator

Многопоточный агрегатор данных из открытых REST API на Java (Spring Boot).

## Этап 2
Программа опрашивает несколько внешних API параллельно, приводит данные к единой модели, сохраняет их в файл и управляется через собственный REST API. Поддержка консольного режима из 1 этапа сохранена в архитектуре ядра, но управление теперь происходит через веб-интерфейс.

## 1. Выбранные API

Все они возвращают JSON/CSV с вложенными объектами/массивами и поддерживают query-параметры.

| Название API | Назначение | Нужен ли ключ | Ссылка |
| :--- | :--- | :--- | :--- |
| **CoinGecko** | Курсы криптовалют | Нет | https://www.coingecko.com/en/api |
| **Frankfurter** | Курсы валют (Forex) | Нет | https://www.frankfurter.app/docs/ |
| **NewsAPI** | Мировые новости | **Да** (API Key) | https://newsapi.org/ |

*Отдельно для NewsAPI требуется API-ключ, который не хранится в репозитории (я его вынес в конфигурацию).*

## 2. Архитектура и обработка данных

Проект построен по принципам SOLID. Ядро приложения изолировано от слоя управления (REST API).

| Слой (Пакет) | Ответственность (Что делает?) |
| :--- | :--- |
| `controller` | REST-контроллеры (управление опросом и чтение данных).|
| `service` | Включает `DataAggregatorService` (агрегация) и `PollingScheduler` (управление пулом потоков). |
| `api` | Контракт (`ApiClient`) и базовый класс (`AbstractApiClient`). Содержит логику HTTP (OkHttp), парсинга (Jackson) и логирования. |
| `api.impl` | Конкретные реализации для CoinGecko, Frankfurter, NewsAPI (Spring `@Component`). |
| `io` | Потокобезопасная запись (`ParallelDataWriter`) и чтение (CSV/JSON реализации). |
| `config` | Настройки Spring (`AppConfig`, `PollingProperties`), внедрение зависимостей (IoC). |

**Схема обработки данных (Этап 2):**
```text
[HTTP-клиент] 
      │ (POST /polling/start)
      ▼
[REST Контроллер] ──(запускает)──► [Планировщик (ScheduledThreadPool)]
                                        │
                                        ▼ (n потоков, интервал t)
                                  [API Клиенты (OkHttp)]
                                        │
                                        ▼ (сырой JSON -> Jackson)
                                  [Единая модель данных]
                                        │
                                        ▼ (BlockingQueue)
                                  [ParallelDataWriter] ──(запись)──► [Файл: data.json / data.csv]


curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{
  "configs": [
    {
      "api": "coingecko",
      "params": {
        "ids": "dogecoin,ripple",
        "vs_currencies": "usd"
      }
    }
  ]
}'
```
**Тесты и базовые команды**
```
curl http://localhost:8080/polling/status

curl -X POST http://localhost:8080/polling/start
curl -X POST http://localhost:8080/polling/stop

curl http://localhost:8080/data

curl "http://localhost:8080/data?source=coingecko"
```
Тести запуска:
1)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{
  "n": 2,
  "t": 10,
  "configs": [
    {
      "api": "coingecko",
      "params": {
        "ids": "dogecoin,ripple",
        "vs_currencies": "usd,rub"
      }
    },
    {
      "api": "newsapi",
      "params": {
        "country": "us",
        "category": "technology",
        "q": "GTA"
      }
    },
    {
      "api": "newsapi",
        "params": {
            "country": "us",
            "category": "technology",
            "q": "GTA"
        }
    }
  ]
}'
```
2)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{"n": 5, "t": 3}'
```
3)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{"n": 1, "configs": []}'
```
4)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{"configs": [{"api": "CoinGecko", "params": {"ids": "bitcoin"}}]}'
```
5)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{"n": 0, "t": -5}'
```
6)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{"n": 2, "t": 1, "configs": [
  {"api": "coingecko", "params": {"ids": "bitcoin", "vs_currencies": "usd"}},
  {"api": "frankfurter", "params": {"from": "USD"}}
]}'
```
7)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{"configs": [{"api": "coingecko", "params": {}}]}'
```
8)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{"n": 10, "configs": [{"api": "frankfurter", "params": {"from": "EUR"}}]}'
```
9)
```
curl -X POST http://localhost:8080/polling/start \
-H "Content-Type: application/json" \
-d '{"n": 2, "configs": [}'
```