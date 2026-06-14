# MetaBuilder React Dashboard (EN)

A professional, high-performance, responsive React dashboard designed specifically for the MetaBuilder Software Factory pipeline. This component displays active developments and supports live progress transitions through three specific states:
- `Генерация` (Generation) — Initializing prompt specifications, designing outline structures.
- `Компиляция` (Compilation) — Actively building bytecode, checking AST, and assembling APK targets, with real-time stream simulation.
- `Готово` (Ready) — Final release package compiled successfully, offering binary downloads.

## Features

- **Interactive State Progression**: Simulates background compiler compilation delays periodically.
- **Embedded Console Logs**: Simulated terminal logger showing detailed task execution outputs.
- **Search & Category filters**: Real-time matching for multi-platform projects.
- **Dark & Light Mode Switcher**: Centralized variable theme support.
- **Form Creator dialog**: On-the-fly injection of new active project pipelines.

## How to Import & Use

1. Copy `Dashboard.jsx` and `Dashboard.css` into your React project source (e.g. `src/components/`).
2. Import the component in your application layout:
   ```javascript
   import Dashboard from './components/Dashboard';

   function App() {
     return <Dashboard />;
   }
   ```
3. Make sure to support the CSS modules or simple import.

---

# Панель управления MetaBuilder на React (RU)

Профессиональный, высокопроизводительный, адаптивный компонент панели управления React, разработанный специально для конвейера мобильной фабрики приложений MetaBuilder. Этот компонент отображает текущие активные проекты фабрики программного обеспечения с поддержкой трех ключевых статусов:
- `Генерация` — Инициализация спецификаций промптов, проектирование архитектуры.
- `Компиляция` — Активная компиляция кода, проверка синтаксического дерева и сборка итогового пакета APK с имитацией вывода консоли.
- `Готово` — Компиляция успешно завершена, собранный дистрибутив готов к загрузке.

## Ключевые возможности

- **Интерактивное изменение состояний**: Симуляция периодической компиляции Gradle в реальном времени.
- **Встроенная консоль логов**: Терминал, отображающий подробный отчет выполнения Gradle-задач.
- **Поиск и фильтр по категориям**: Живой фильтр по типам проектов (Android, Website, Backend, Telegram Bot).
- **Светлая и темная темы**: Переключение цветовых политр в один клик.
- **Создание проектов через модальное окно**: Инъекция новых активных конвейеров сборки в реальном времени.

## Как импортировать у себя

1. Перенесите файлы `Dashboard.jsx` и `Dashboard.css` в папку с вашими компонентами (например, `src/components/`).
2. Подключите компонент в основном макете вашего React-приложения:
   ```javascript
   import Dashboard from './components/Dashboard';

   function App() {
     return <Dashboard />;
   }
   ```
3. Убедитесь, что стили `Dashboard.css` импортированы корректно в самом файле компонента.
