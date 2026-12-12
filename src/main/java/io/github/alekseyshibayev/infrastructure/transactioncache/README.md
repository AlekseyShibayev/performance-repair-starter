## Spring Boot Starter


## Что это и зачем?
Стартер предоставляет бин TransactionCache, интерфейс-фасад,
который предназначен для кеширования результатов работы методов в рамках транзакции.


## У меня есть @Cacheable, зачем мне что-то ещё?
Не все кеш провайдеры предоставляют поддержку транзакционного кеша.
Например EhCache - не предоставляет.


## Что под капотом?
Под капотом ThreadLocal переменная, которая инициируется при первой записи в кеш и очищается в конце транзакции.


## Как этим пользоваться?

API TransactionCache предоставляет набор перегруженных методов, для работы с кешом.

### 1. Кеширование одиночного действия.

```java
  <V> V get(String cacheName, Supplier<V> supplier);
```

Допустим, у вас есть какой-то метод, например:

```java
private String getX_() {
        .. hard work ...
        return X; 
}
```

Вы знаете, что результат его выполнения, в рамках одной транзакции всегда одинаковый.
Тогда можно закешировать результат так:

```java
private String getX() {
    return transactionCache.get("UNIQUE_CACHE_NAME", () -> getX_());
}
```

### 2. Кеширование действия с разными ключами.
```java
    <K, V> V get(String cacheName, K identifier, Supplier<V> supplier);
```
Тоже что и п.1, но можно дополнительно задать ключ.

Допустим, у вас есть какой-то метод, например:

```java
private String getX_(String key) {
        .. hard work ...
        return X; 
}
```
Тогда можно закешировать результат так:

```java
private String getX(String key) {
    return transactionCache.get("UNIQUE_CACHE_NAME", key, () -> getX_());
}
```

### 3. Кеширование действия с разными ключами и возможностью задать условие добавления в кеш.
```java
    <K, V> V get(String cacheName, K identifier, Supplier<V> supplier, Predicate<V> addingCondition);
```
Тоже что и п.2, но можно дополнительно задать условие добавления в кеш.

Например, вы не хотите сохранять null или Optional.empty().

Допустим, у вас есть какой-то метод, например:

```java
private Optional<String> getX_(String key) {
        .. hard work ...
        return Optional.of(X); 
}
```

Тогда можно закешировать результат, игнорируя Optional.empty, так:

```java
private String getX(String key) {
    return transactionCache.get("UNIQUE_CACHE_NAME", key, () -> getX_(), Optional::isPresent);
}
```

### 4. Кеширование null.

Методы без `addingCondition` (п.1 и п.2) кешируют результат supplier'а всегда, в том числе `null`.
Поэтому повторный вызов в той же транзакции вернёт закешированный `null` и не выполнит supplier снова.

Если `null` кешировать не нужно, используйте `addingCondition`, например `Objects::nonNull`:

```java
transactionCache.get("UNIQUE_CACHE_NAME", key, () -> getX_(), Objects::nonNull);
```

Условие проверяется только при записи в кеш. Если данные в рамках транзакции могли измениться
(например, после вставки), очищайте кеш методом `evict()`.
