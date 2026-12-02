<div align="center">

# 📚 Библиотека — Учет книг, читателей и выдачи

**Индивидуальный проект по дисциплине «Разработка мобильных приложений»**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Java%2011-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![MinSDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-1E88E5?style=for-the-badge)](#)
[![TargetSDK](https://img.shields.io/badge/Target%20SDK-37-283593?style=for-the-badge)](#)
[![Database](https://img.shields.io/badge/Database-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](#)

---

### 🎓 Академическая информация

| Поле | Данные |
| :--- | :--- |
| **Университет** | **ULIM** *(Международный Независимый Университет Молдовы / Free International University of Moldova)* |
| **Тема проекта** | **Тема №17** — *«Библиотека — учет книг, читателей и выдачи книг»* |
| **Автор (Студент)** | **Перевалов Иван** *(Perevalov Ivan)* |
| **Научный руководитель** | **Бодруг Светлана** *(Prof. Bodrug Svetlana)* |

</div>

---

## 📖 О проекте

**«Библиотека (Тема 17)»** — это нативное Android-приложение на **Java**, разработанное для автоматизации работы библиотеки: ведения формуляров выдачи книг, контроля сроков возврата, поиска по фонду и расчета штрафных санкций за просрочку.

Данные сохраняются локально в базе данных **SQLite** и доступны без подключения к интернету. При первом запуске база автоматически наполняется демонстрационными записями.

---

## ✨ Основные возможности

### 🏠 1. Главный экран и аналитика ([`MainActivity`](app/src/main/java/com/example/perevalovivantema17/MainActivity.java))
- **Сводка в реальном времени:** общее количество выдач, число книг на руках, процент возврата с прогресс-баром (`ProgressBar`) и средний срок выдачи.
- **Умный поиск:** мгновенная фильтрация по названию книги, автору, ФИО читателя и номеру читательского билета.
- **Гибкие фильтры:**
  - выбор жанра через выпадающий список (`Spinner`);
  - переключатель `Switch` для отображения только активных выдач («На руках»).
- **Список карточек:** кастомный [`LibraryRecordAdapter`](app/src/main/java/com/example/perevalovivantema17/LibraryRecordAdapter.java) с цветовыми индикаторами статуса и жанра.
- **Контекстное меню и ActionBar:** быстрый просмотр, редактирование, удаление с подтверждением (`AlertDialog`), окно аналитики фонда и справка «О программе».

### 📝 2. Создание и редактирование выдачи ([`FormActivity`](app/src/main/java/com/example/perevalovivantema17/FormActivity.java))
- **Полная форма формуляра:** название, автор, жанр (`Spinner`), ФИО читателя и номер читательского билета.
- **Режим выдачи (`RadioGroup`):** *«Абонемент (на дом)»* или *«Читальный зал»*.
- **Дополнительные характеристики (`CheckBox`):** *«Твердый переплет»*, *«Новое издание»*, *«Ценное издание (залог)»*.
- **Срок и дата:** интерактивный ползунок `SeekBar` для выбора срока выдачи, календарь `DatePicker` и переключатель статуса возврата `Switch`.
- **Валидация данных:**
  - проверка обязательных полей и минимальной длины ФИО (от 3 символов);
  - проверка номера читательского билета (целое число в диапазоне `100..99999`);
  - бизнес-правило: для *читального зала* разрешенный срок выдачи ограничен **14 днями**.

### 🔍 3. Карточка выдачи и расчет пени ([`DetailActivity`](app/src/main/java/com/example/perevalovivantema17/DetailActivity.java))
- **Детальный просмотр** всех параметров формуляра с визуальным бейджем статуса.
- **Быстрая смена статуса:** переключение «На руках» ↔ «Возвращена» в один клик с сохранением в БД.
- **Калькулятор просрочки и пени:**
  - ввод фактического числа дней пользования книгой (`0..365`);
  - автоматический расчет дней просрочки и суммы штрафа:
    - **15 руб./день** — базовый тариф;
    - **30 руб./день** — для книг с пометкой *«Ценное издание (залог)»*.

---

## 🗄️ Структура базы данных SQLite

Реализована в [`DatabaseHelper`](app/src/main/java/com/example/perevalovivantema17/DatabaseHelper.java) (`library_tema17.db`, таблица `library_records`):

| Поле | Тип | Описание |
| :--- | :--- | :--- |
| `_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Уникальный идентификатор формуляра |
| `book_title` | `TEXT NOT NULL` | Название книги |
| `book_author` | `TEXT NOT NULL` | Автор книги |
| `genre` | `TEXT` | Жанр / раздел литературы |
| `reader_name` | `TEXT NOT NULL` | ФИО читателя |
| `ticket_number` | `TEXT NOT NULL` | Номер читательского билета |
| `issue_type` | `TEXT` | Режим выдачи (*Абонемент* / *Читальный зал*) |
| `options` | `TEXT` | Особые отметки экземпляра |
| `loan_days` | `INTEGER` | Разрешенный срок выдачи (в днях) |
| `issue_date` | `TEXT` | Дата выдачи (`ДД.ММ.ГГГГ`) |
| `is_returned` | `INTEGER DEFAULT 0` | Статус возврата (`0` — на руках, `1` — возвращена) |

---

## 🗂️ Структура проекта

```text
PerevalovIvantema17/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/perevalovivantema17/
│       │   ├── MainActivity.java           # Главный экран, поиск, фильтры и статистика
│       │   ├── FormActivity.java           # Экран добавления/редактирования записи + валидация
│       │   ├── DetailActivity.java         # Карточка записи, смена статуса и расчет штрафа
│       │   ├── DatabaseHelper.java         # SQLite CRUD и начальные данные
│       │   ├── LibraryRecord.java          # Модель данных (Serializable)
│       │   └── LibraryRecordAdapter.java   # Адаптер списка карточек (ViewHolder)
│       └── res/
│           ├── drawable/                   # Градиенты, бейджи статусов, векторные иконки
│           ├── layout/                     # activity_main, activity_form, activity_detail, item_library_record
│           ├── menu/                       # main_menu.xml
│           └── values/                     # colors.xml, strings.xml, themes.xml
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 🛠️ Стек технологий

- **Язык:** Java 11
- **UI & Компоненты:** Android SDK, AppCompat, Material Components (`com.google.android.material:material`), XML-разметка (`ListView`, `Spinner`, `SeekBar`, `DatePicker`, `Switch`, `RadioGroup`, `CheckBox`)
- **Хранение данных:** SQLite (`SQLiteOpenHelper`)
- **Сборка:** Gradle Kotlin DSL (`AGP 9.5.0`)
- **Совместимость:** `minSdk = 24` (Android 7.0) — `targetSdk = 37`

---

## 🚀 Запуск проекта

1. Клонируйте репозиторий:
   ```bash
   git clone https://github.com/<your-username>/PerevalovIvantema17.git
   ```
2. Откройте папку проекта в **Android Studio**.
3. Дождитесь завершения **Gradle Sync**.
4. Выберите эмулятор или подключенное Android-устройство (API 24+) и нажмите **Run ▶**.

---

<div align="center">

Сделано с ❤️ для **ULIM University** · **Перевалов Иван** · Тема №17 · Преподаватель: **Бодруг Светлана**

</div>
