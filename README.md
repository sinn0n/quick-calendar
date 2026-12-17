<div align="center">

<img src="docs/assets/logo.jpg" alt="QuickCalendar Logo" width="128" height="128" />

# QuickCalendar

**Минималистичный Android-календарь в стиле Liquid Glass Dark для быстрой отметки задач прямо из уведомлений и виджетов**

*Локальное хранение без аккаунтов · Голосовой ввод RU/EN · Адаптировано под Android 8.0+ и MagicOS*

<br />

[![Скачать APK v1.1.0](https://img.shields.io/badge/Скачать_APK-v1.1.0-F05434?style=for-the-badge&logo=android&logoColor=white)](https://github.com/sinn0n/quick-calendar/releases/latest/download/QuickCalendar.apk)
&nbsp;
[![Все релизы](https://img.shields.io/badge/GitHub_Releases-v1.1.0-1F2937?style=for-the-badge&logo=github&logoColor=white)](https://github.com/sinn0n/quick-calendar/releases/latest)

<br />

![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?style=flat-square&logo=android&logoColor=white)
![MagicOS Ready](https://img.shields.io/badge/MagicOS-Ready-007DFF?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_You-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Tests](https://img.shields.io/badge/Unit_Tests-27%2F27_passed-22C55E?style=flat-square)
![Languages](https://img.shields.io/badge/Языки-RU%20%7C%20EN-6366F1?style=flat-square)

</div>

---

## Скриншоты

<div align="center">
<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen-calendar.jpg" alt="Календарь Месяц и Неделя" width="260" />
      <br />
      <b>Liquid Glass Dark Календарь</b>
      <br />
      <sub>Изумрудное стекло, коралловый маркер, круглые чекбоксы и стеклянный док</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen-editor.jpg" alt="Голосовой ввод и редактор задач" width="260" />
      <br />
      <b>Редактор и голосовой ввод</b>
      <br />
      <sub>Автоподстановка даты/времени из речи, повторы и подзадачи</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen-notifications-widgets.jpg" alt="Уведомления и виджеты" width="260" />
      <br />
      <b>Уведомления и виджеты Glance</b>
      <br />
      <sub>Кнопки «Выполнено» / «Отложить» в шторке и виджеты на экране</sub>
    </td>
  </tr>
</table>
</div>

---

## Ключевые возможности

* **Отметка задач в 1 нажатие из уведомлений** — напоминания перед задачами содержат кнопки **«Выполнено»** и **«Отложить 15м»**, а ежедневная **утренняя сводка** позволяет закрывать ближайшие задачи прямо из шторки без открытия приложения.
* **Два вида календаря (Месяц и Неделя)** — компактная сетка с индикаторами занятости, быстрая кнопка возврата к «Сегодня» и отдельный блок для просроченных задач с переносом на «Сегодня» в один клик.
* **Обычные и крупные задачи** — задачи «в течение дня» (без времени), задачи с временем и длительностью, заметки и чеклист подзадач.
* **Гибкие повторяющиеся задачи** — каждый день, по выбранным дням недели, ежемесячно (с корректной обработкой коротких месяцев и високосных лет) или каждые N дней. Отметка выполнения сохраняется строго за конкретную дату, не ломая серию.
* **Голосовой ввод с локальным RU/EN парсером** — произнесите задачу, дату и время, и поля заполнятся автоматически (без облачных API):

| Что сказать | Название | Дата | Время |
| :--- | :--- | :--- | :--- |
| *«Купить молоко завтра в 18:30»* | Купить молоко | Завтра | `18:30` |
| *«Созвон по проекту в пятницу в 10 утра»* | Созвон по проекту | Ближайшая пятница | `10:00` |
| *«Позвонить маме через полчаса»* | Позвонить маме | Сегодня | `+30 мин` |
| *«Сдать отчёт 25 декабря в 14:00»* | Сдать отчёт | 25 декабря | `14:00` |
| *«Call Alex on Monday at 3 pm»* | Call Alex | Next Monday | `15:00` |

* **3 виджета рабочего стола (Jetpack Glance)** + системные шорткаты:
  * **Задачи на сегодня (4×2)** — интерактивные чекбоксы прямо на домашнем экране, кнопки `+` и микрофона.
  * **Компактный календарь (4×2, «жидкое стекло»)** — полупрозрачный стеклянный виджет: слева дата и мини-календарь с коралловым маркером сегодняшнего дня, справа список задач на сегодня (с чекбоксами или «Сегодня нет событий») и стеклянные кнопки `+` и микрофона.
  * **Быстрое добавление (1×1)** — мгновенный запуск текстового или голосового ввода.
  * **App Shortcuts** (долгое нажатие на иконку) и **Quick Settings Tile** (плитка в шторке быстрых настроек).
* **Полностью приватное и автономное хранение** — всё хранится локально в Room (SQLite), без регистрации, серверов и лишних разрешений.
* **Material You + RU / EN** — динамические цвета обоев на Android 12+ (и светлая/тёмная палитра на Android 8–11), живое переключение языка в настройках.

---

## Установка APK и настройка на MagicOS (Honor)

1. Нажмите кнопку **[Скачать APK v1.1.0](https://github.com/sinn0n/quick-calendar/releases/latest/download/QuickCalendar.apk)** сверху (для приватного репозитория нужно быть авторизованным в GitHub в браузере).
2. Установите скачанный файл `QuickCalendar.apk` на смартфон (Android 8.0+).
3. Откройте **Настройки** внутри приложения (иконка шестерёнки) и проверьте блок **«Надёжность фона (MagicOS / Android)»**:
   * Разрешите **уведомления** и **точные будильники**.
   * Отключите **оптимизацию батареи** для QuickCalendar.
   * На смартфонах Honor (**MagicOS**) дополнительно откройте: *Батарея → Запуск приложений → QuickCalendar* и переведите на **ручное управление** (включите *Автозапуск*, *Косвенный запуск*, *Работу в фоне*).
   * Нажмите **«Отправить тестовое уведомление»**, чтобы убедиться, что кнопки «Выполнено» и «Отложить 15м» работают мгновенно.

---

## Стек и архитектура

* **Язык и UI:** Kotlin 2.0, Jetpack Compose, Material 3 (Material You), Jetpack Glance (`glance-appwidget`, `glance-material3`)
* **Хранение данных:** Room (SQLite), Jetpack DataStore Preferences
* **DI и асинхронность:** Hilt (KSP), Kotlin Coroutines & Flow
* **Фон и уведомления:** `AlarmManager` (`setExactAndAllowWhileIdle`), `BroadcastReceiver`, `BootReceiver`, `TileService`
* **Тестирование (27 unit-тестов):** JUnit 4, Robolectric, Room In-Memory DB, Coroutines Test

```text
app/src/main/java/com/oshiro/quickcalendar/
├── data/           # Room Database, DAO, Entities, SettingsDataStore, TaskRepository
├── di/             # Hilt-модули (БД, репозитории, будильники, виджеты)
├── domain/         # Модели, RecurrenceEngine, VoiceTaskParser (RU/EN), порты
├── notification/   # NotificationHelper, TaskAlarmScheduler, BroadcastReceivers (Done/Snooze/Boot)
├── tile/           # QuickAddTileService (плитка в шторке быстрых настроек)
├── ui/             # Material You Theme, CalendarScreen, TaskEditorSheet, SettingsScreen
└── widget/         # TodayTasksWidget, CompactCalendarWidget, QuickAddWidget
```

---

## Сборка и запуск тестов локально

Требования: **JDK 17** и **Android SDK (API 35)**.

```bash
# Прогнать все 27 автотестов (Room, Recurrence, Voice NLP, Notifications, ViewModel, Localization)
./gradlew testDebugUnitTest

# Собрать установочный Debug APK
./gradlew assembleDebug
```

Готовый APK сохраняется по пути `app/build/outputs/apk/debug/app-debug.apk`.
