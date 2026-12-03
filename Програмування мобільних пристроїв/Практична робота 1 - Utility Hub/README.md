# Практична робота №1 — Utility Hub

Це самостійний Android Studio-проєкт Java. Він має власні Gradle settings, wrapper і `app`-модуль; у ньому немає коду Student Planner чи менеджера паролів. Налаштування теми й тла додані в цей застосунок для Лабораторної №1 згідно з вказівкою до завдання.

## Реалізовано

- 18 плиток у сітці 3 × 3 на двох горизонтальних сторінках.
- Робочий конвертер UAH, USD, EUR і PLN з навчальними фіксованими курсами та `BigDecimal`.
- Світла/темна тема та системний вибір фонового зображення збережені між запусками.
- Інші 17 плиток поки демонстраційні й повідомляють про відсутній модуль.

## Версії та запуск

Android Gradle Plugin 8.7.3, Gradle Wrapper 8.9, Java 17, compile/target SDK 35, minSdk 24. Використані AppCompat 1.7.0, Fragment 1.8.5, RecyclerView 1.3.2, ViewPager2 1.1.0, Material 1.12.0, JUnit 4.13.2.

Встановіть Android SDK Platform 35 і відкрийте саме цю папку у Android Studio. Команди з каталогу проєкту:

```bash
./gradlew test
./gradlew assembleDebug
```

Тести й збірка проходять. APK: `app/build/outputs/apk/debug/app-debug.apk`. Скриншоти реального запуску містяться в `screenshots/`.

## Звіт

Повний звіт із результатами та обмеженнями: [`../REPORT-PRACTICAL1.docx`](../REPORT-PRACTICAL1.docx).
