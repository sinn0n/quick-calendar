<div align="center">

<img src="docs/assets/logo.png" alt="QuickCalendar Bento Logo" width="132" height="132" />

# QuickCalendar

**Современный Bento-календарь для Android с 4 переключаемыми стилями, быстрой отметкой задач из уведомлений и стеклянными виджетами**

*Локальное хранение без аккаунтов · Голосовой ввод RU/EN · 4 темы в 1 тап · Android 8.0+ и MagicOS*

<br />

[![Скачать APK v1.3.0](https://img.shields.io/badge/Скачать_APK-v1.3.0-5A5CE6?style=for-the-badge&logo=android&logoColor=white)](https://github.com/sinn0n/quick-calendar/releases/latest/download/QuickCalendar.apk)
&nbsp;
[![Все релизы](https://img.shields.io/badge/GitHub_Releases-v1.3.0-1F2937?style=for-the-badge&logo=github&logoColor=white)](https://github.com/sinn0n/quick-calendar/releases/latest)

<br />

![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?style=flat-square&logo=android&logoColor=white)
![MagicOS Ready](https://img.shields.io/badge/MagicOS-Ready-007DFF?style=flat-square)
![Themes](https://img.shields.io/badge/Стили-4_встроенные_темы-7D59FA?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Tests](https://img.shields.io/badge/Unit_Tests-29%2F29_passed-22C55E?style=flat-square)
![Languages](https://img.shields.io/badge/Языки-RU%20%7C%20EN-6366F1?style=flat-square)

</div>

---

## 4 встроенных стиля оформления (единый Bento-макет)

Все блоки внутри календаря (плитка с кольцом прогресса дня, плитка быстрых действий «Голос» / «+ Задача», карточка календаря Месяц/Неделя и карточки задач) сохраняют удобное Bento-расположение, а стиль переключается мгновенно по иконке палитры в шапке или в Настройках:

<div align="center">
<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/assets/style-bento.jpg" alt="Bento Soft" width="200" />
      <br />
      <b>Bento Soft</b>
      <br />
      <sub>Светлый по умолчанию: индиго-градиент и пастель</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/style-liquid-glass.jpg" alt="Liquid Glass Dark" width="200" />
      <br />
      <b>Liquid Glass</b>
      <br />
      <sub>Изумрудное жидкое стекло и коралл</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/style-editorial.jpg" alt="Editorial Minimal" width="200" />
      <br />
      <b>Editorial Minimal</b>
      <br />
      <sub>Тёплый алебастр, чёрный и вермилион</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/style-aurora.jpg" alt="Aurora OLED" width="200" />
      <br />
      <b>Aurora OLED</b>
      <br />
      <sub>Глубокий OLED и неоновая аура</sub>
    </td>
  </tr>
</table>
</div>

### Редактор задач, уведомления и стеклянные виджеты

<div align="center">
<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/assets/screen-editor.jpg" alt="Голосовой ввод и редактор задач" width="250" />
      <br />
      <b>Голосовой ввод и редактор задач</b>
      <br />
      <sub>Автоподстановка даты/времени из речи, повторы и подзадачи</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/assets/screen-notifications-widgets.jpg" alt="Уведомления и виджеты" width="250" />
      <br />
      <b>Уведомления и виджеты «жидкое стекло»</b>
      <br />
      <sub>Кнопки «Выполнено» / «Отложить» в шторке и виджеты 4×2 на экране</sub>
    </td>
  </tr>
</table>
</div>

---

## Ключевые возможности

* **Единый Bento-интерфейс + 4 переключаемых стиля** — кольцо прогресса дня (`1/3 выполнено`), блок быстрых кнопок «Голос» и «+ Задача», переключатель **Месяц / Неделя** и живая смена темы (`Bento Soft`, `Liquid Glass`, `Editorial Minimal`, `Aurora OLED`).
* **Отметка задач в 1 нажатие из уведомлений** — напоминания перед задачами содержат кнопки **«Выполнено»** и **«Отложить 15м»**, а ежедневная **утренняя сводка** позволяет закрывать ближайшие задачи прямо из шторки без открытия приложения.
* **Обычные и крупные задачи** — задачи «в течение дня» (без времени), задачи с временем и длительностью, заметки, чеклист подзадач и блок просроченных задач с переносом на «Сегодня» в 1 тап.
* **Гибкие повторяющиеся задачи** — каждый день, по выбранным дням недели, ежемесячно (с корректной обработкой коротких месяцев и високосных лет) или каждые N дней. Отметка выполнения сохраняется строго за конкретную дату, не ломая серию.
* **Голосовой ввод с локальным RU/EN парсером** — произнесите задачу, дату и время, и поля заполнятся автоматически (без облачных API):

| Что сказать | Название | Дата | Время |
| :--- | :--- | :--- | :--- |
| *«Купить молоко завтра в 18:30»* | Купить молоко | Завтра | `18:30` |
| *«Созвон по проекту в пятницу в 10 утра»* | Созвон по проекту | Ближайшая пятница | `10:00` |
| *«Позвонить маме через полчаса»* | Позвонить маме | Сегодня | `+30 мин` |
| *«Сдать отчёт 25 декабря в 14:00»* | Сдать отчёт | 25 декабря | `14:00` |
| *«Call Alex on Monday at 3 pm»* | Call Alex | Next Monday | `15:00` |

* **3 виджета рабочего стола с 5 переключаемыми стилями (Jetpack Glance)** + быстрый голосовой вызов:
  * В настройках можно выбрать стиль виджетов: **Жидкое стекло** *(полупрозрачное)*, **Bento Soft**, **Liquid Dark**, **Editorial Minimal** или **Aurora OLED**.
  * **Компактный календарь (4×2)** — двухколоночный виджет: слева дата (`18 декабря пт`) и мини-календарь с маркером текущего дня, справа список задач на сегодня с мгновенным зачёркиванием при отметке и кнопками `+` и микрофона.
  * **Задачи на сегодня (4×2)** и **Быстрое добавление (1×1)**.
  * **Быстрый голосовой вызов без входа в приложение (`ACTION_ASSIST`)** — можно назначить QuickCalendar цифровым ассистентом (вызов с любого экрана и экрана блокировки удержанием кнопки питания / жестом ассистента) или запускать через плитку в шторке быстрых настроек: задача распознаётся и сохраняется автоматически.
* **Полностью приватное и автономное хранение** — всё хранится локально в Room (SQLite), без регистрации, серверов и лишних разрешений.

---

## Установка APK и настройка на MagicOS (Honor)

1. Нажмите кнопку **[Скачать APK v1.3.0](https://github.com/sinn0n/quick-calendar/releases/latest/download/QuickCalendar.apk)** сверху (для приватного репозитория нужно быть авторизованным в GitHub в браузере).
2. Установите скачанный файл `QuickCalendar.apk` на смартфон (Android 8.0+).
3. Откройте **Настройки** внутри приложения (иконка шестерёнки) и проверьте блок **«Надёжность фона (MagicOS / Android)»**:
   * Разрешите **уведомления** и **точные будильники**.
   * Отключите **оптимизацию батареи** для QuickCalendar.
   * На смартфонах Honor (**MagicOS**) дополнительно откройте: *Батарея → Запуск приложений → QuickCalendar* и переведите на **ручное управление** (включите *Автозапуск*, *Косвенный запуск*, *Работу в фоне*).
   * Нажмите **«Отправить тестовое уведомление»**, чтобы убедиться, что кнопки «Выполнено» и «Отложить 15м» работают мгновенно.

---

## Стек и архитектура

* **Язык и UI:** Kotlin 2.0, Jetpack Compose, Material 3, кастомная 4-темная система Bento, Jetpack Glance (`glance-appwidget`)
* **Хранение данных:** Room (SQLite), Jetpack DataStore Preferences
* **DI и асинхронность:** Hilt (KSP), Kotlin Coroutines & Flow
* **Фон и уведомления:** `AlarmManager` (`setExactAndAllowWhileIdle`), `BroadcastReceiver`, `BootReceiver`, `TileService`
* **Тестирование (28 unit-тестов):** JUnit 4, Robolectric, Room In-Memory DB, Coroutines Test

```text
app/src/main/java/com/oshiro/quickcalendar/
├── data/           # Room Database, DAO, Entities, SettingsDataStore, TaskRepository
├── di/             # Hilt-модули (БД, репозитории, будильники, виджеты)
├── domain/         # Модели, AppThemeStyle, RecurrenceEngine, VoiceTaskParser (RU/EN)
├── notification/   # NotificationHelper, TaskAlarmScheduler, BroadcastReceivers (Done/Snooze/Boot)
├── tile/           # QuickAddTileService (плитка в шторке быстрых настроек)
├── ui/             # AppThemes (4 стиля), ThemePicker, Bento CalendarScreen, TaskEditor, Settings
└── widget/         # Liquid Glass Glance widgets: CompactCalendar (4×2), TodayTasks, QuickAdd
```

---

## Сборка и запуск тестов локально

Требования: **JDK 17** и **Android SDK (API 35)**.

```bash
# Прогнать все 28 автотестов
./gradlew testDebugUnitTest

# Собрать установочный Debug APK
./gradlew assembleDebug
```
