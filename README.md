# ЛР3 — информационные системы

## Пул соединений — Apache Commons DBCP2

Используется `org.apache.commons.dbcp2.managed.BasicManagedDataSource` (commons-dbcp2 2.14.0), создаётся в
`config/HibernateSessionFactoryProducer`. Соединения к PostgreSQL берутся через `PGXADataSource` и автоматически
регистрируются в JTA-транзакциях Narayana, поэтому autocommit и коммит управляются транзакцией, а не пулом.

Явно параметры пула не задаются, действуют значения по умолчанию:

| Параметр | Значение | Что значит |
|---|---|---|
| `initialSize` | 0 | При старте соединения не создаются, открываются по запросу |
| `maxTotal` | 8 | Не больше 8 соединений одновременно |
| `maxIdle` | 8 | Сколько свободных соединений может храниться в пуле |
| `minIdle` | 0 | Минимального запаса свободных соединений нет |
| `maxWait` | −1 | Если все соединения заняты, запрос ждёт свободное бесконечно |
| `testOnBorrow` | true | Соединение проверяется, когда его берут из пула |
| `validationQuery` | не задан | Проверка идёт через `Connection.isValid()` драйвера |
| `testOnReturn` / `testWhileIdle` | false / false | При возврате и в простое соединения не проверяются |
| `durationBetweenEvictionRuns` | −1 | Фоновая очистка простаивающих соединений выключена |
| `minEvictableIdleDuration` | 30 мин | Не действует, пока очистка выключена |
| `maxConnLifetime` | −1 | Время жизни соединения не ограничено |
| `removeAbandonedOnBorrow` / `OnMaintenance` | false | Пул не забирает соединения, которые не вернули |
| `poolPreparedStatements` | false | `PreparedStatement` не кэшируются |
| `lifo` | true | Первым выдаётся соединение, вернувшееся в пул последним |
| `rollbackOnReturn` | true | При возврате соединения в пул выполняется rollback |

При нагрузке больше 8 одновременных запросов к БД (например, в сценарии JMeter) лишние запросы ждут в очереди
свободное соединение, таймаута ожидания нет.

## L2-кэш — Infinispan

Подключение в `hibernate.cfg.xml`:

- `hibernate.cache.use_second_level_cache = true`
- `hibernate.cache.region.factory_class = org.infinispan.hibernate.cache.v6.InfinispanRegionFactory`
- `hibernate.cache.infinispan.cfg = org/infinispan/hibernate/cache/commons/builder/infinispan-configs-local.xml`
  (встроенный конфиг Infinispan 16.3.2 для одного сервера без кластера)

Кэшируются сущности `Movie`, `Person`, `Location`, `Coordinates` со стратегией `<cache usage="read-write"/>`
в `*.hbm.xml`. Кэш живёт только в памяти этой JVM, на диск ничего не пишется.

### Регионы сущностей (шаблон `entity`)

| Параметр | Значение | Влияние на хранение |
|---|---|---|
| `memory max-count` | 10000 | Не больше 10 000 записей в каждом регионе. При переполнении вытесняются наименее используемые |
| `expiration max-idle` | 100000 мс (100 с) | Запись, к которой не обращались 100 секунд, удаляется |
| `expiration interval` | 5000 мс | Раз в 5 секунд фоновый поток удаляет такие записи |
| `encoding` | `application/x-java-object` | Записи хранятся как Java-объекты в куче, без сериализации |
| `transaction mode` | NONE | Сам кэш не участвует в транзакциях. Согласованность с БД обеспечивает стратегия read-write в Hibernate |
| `simple-cache` | true | Облегчённый кэш без транзакций, без хранилища на диске и без кластеризации, зато быстрый |
| `statistics` | false | Встроенная статистика Infinispan выключена (hits/misses считает Hibernate) |

### Служебные регионы

- **`pending-puts`** (`max-idle` 60 с). Защищает от записи устаревших данных в кэш, пока параллельная транзакция
  меняет ту же сущность. Используется при read-write.
- **`local-query`** (max-count 10000, max-idle 100 с). Не используется: кэш запросов не включён
  (`hibernate.cache.use_query_cache` не задан).
- **`timestamps`** (без вытеснения и без expiration). Нужен только кэшу запросов, поэтому тоже простаивает.

### Логирование статистики (cache hits / misses)

Реализовано через CDI interceptor: аннотация `@LogL2CacheStatistics` и `cache/L2CacheStatisticsInterceptor`.
Аннотация стоит на сервисах (`MovieService`, `PersonService`, `LocationService`, `CoordinatesService`,
`MovieOperationService`, `ImportService`). После каждого вызова метода, если статистика Hibernate включена,
в лог пишутся накопленные `hits` и `misses` L2-кэша.

`hibernate.generate_statistics` не задан, поэтому при старте статистика выключена. Включается и выключается
администратором:

```
GET /api/cache-statistics           -> {"enabled": false}
PUT /api/cache-statistics  {"enabled": true}
```
