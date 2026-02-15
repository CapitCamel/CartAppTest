Тестовое Android-приложение с двумя экранами: **Каталог** и **Корзина**.

- Каталог загружается из локального JSON
- Корзина хранится в **Room** 
- UI на **Jetpack Compose**
- Архитектура: **Clean Architecture + multi-module**

---

## Функциональность

### Каталог
Этот экран как я понимаю необязателен т.к. в тз про него сказано не было,
поэтому я его сделал давольно простым и не особо функциональным. Экран этот мне нужен только для добавления в карзину
- Сетка товаров (2 колонки)
- Добавление товара в корзину
- Переход в корзину из TopBar

### Корзина
- Список товаров в корзине
- Для каждого товара:
  - изображение
  - название
  - количество (изменение `+ / −`)
  - цена за единицу
  - удаление свайпом
- Отображение итоговой суммы
- Кнопка **«Оформить»** (логика не требуется по ТЗ)

---

## Модули

### `:app`
- Entry point приложения
- Настройка навигации (NavHost)
- Hilt setup / Application class
- Сборка фичей и core-модулей

### `:feature:cart`
- UI и логика экранов каталога и карзины

### `:core:domain`
- Domain модели (`Product`, `CartItem`, …)
- Интерфейсы репозиториев (`CatalogRepository`, `CartRepository`)
- UseCases (`ObserveProducts`, `ObserveCart`, `AddToCart`, `Inc/Dec`, `Remove`, `Clear`, …)

### `:core:data`
(Я решил хранить карзину в Room) 
- Реализации репозиториев
- Room: `Entity`, `Dao`, `Database`
- DataSource для JSON из `assets`
- DTO + мапперы DTO → domain
- Сборка итогового списка товаров: **leaf-товары из `catalog` + root `products`**, удаление дублей по `id`

### `:core:ui`
- Переиспользуемые UI-компоненты и утилиты:

---

## Технологии

- Kotlin
- Jetpack Compose (Material 3)
- Navigation Compose
- Coroutines + Flow
- Room
- Hilt
- Coil (AsyncImage)
- Gradle Kotlin DSL
