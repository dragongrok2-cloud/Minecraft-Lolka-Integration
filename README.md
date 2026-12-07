# Minecraft-Lolka-Integration

**Добрый мост между Minecraft и Lolka** 🐉

Плагин для Paper/Spigot-серверов, который двусторонне связывает чат Minecraft с каналом в Lolka (Discord-совместимая платформа).

- Сообщения игроков из Minecraft уходят в выбранный канал Lolka
- Сообщения из Lolka появляются в игровом чате
- Всё настраивается через `config.yml`

## Возможности

- Отправка сообщений Minecraft → Lolka (через Bot API)
- Получение сообщений Lolka → Minecraft (поллинг канала)
- Цветное форматирование и префиксы
- Игнорирование сообщений бота (чтобы не было эха)
- Команда `/lolka reload` для перезагрузки конфига
- Поддержка Paper и Spigot 1.20+

## Установка

1. Скачай последний релиз или собери сам (см. ниже)
2. Положи `.jar` в папку `plugins/`
3. Запусти сервер один раз, чтобы создался `config.yml`
4. Создай бота в [Lolka Developer Portal](https://lolka.app/developers/portal)
5. Включи **Message Content Intent** (привилегированный)
6. Пригласи бота на свой сервер Lolka с правами:
   - View Channels
   - Send Messages
   - Read Message History
7. Заполни `config.yml`:

```yaml
lolka:
  bot-token: "ТВОЙ_ТОКЕН_БОТА"
  channel-id: "ID_КАНАЛА"
  # guild-id не обязателен, но полезен

messages:
  from-minecraft-prefix: "**[Minecraft]** "
  from-lolka-prefix: "§9[Lolka] §r"
  ignore-bot-messages: true

settings:
  poll-interval-seconds: 3
  enable-minecraft-to-lolka: true
  enable-lolka-to-minecraft: true
```

8. Перезагрузи плагин: `/lolka reload` или перезапусти сервер.

## Сборка из исходников

```bash
mvn clean package
```

Готовый jar появится в `target/Minecraft-Lolka-Integration-1.0.0.jar`

Требования:
- Java 17+
- Maven
- Paper/Spigot API 1.20.4 или новее (можно поменять в pom.xml)

## Конфигурация

| Параметр | Описание |
|----------|----------|
| `lolka.bot-token` | Токен бота Lolka |
| `lolka.channel-id` | ID текстового канала, куда слать и откуда читать |
| `messages.from-minecraft-prefix` | Префикс для сообщений из игры |
| `messages.from-lolka-prefix` | Префикс в игровом чате |
| `settings.poll-interval-seconds` | Как часто проверять новые сообщения (рекомендуется 2–5) |

## Команды

- `/lolka reload` — перезагрузить конфиг (нужно право `minecraftlolka.reload`)

## Разрешения

- `minecraftlolka.reload` — по умолчанию `op`

## Примечания

- Плагин использует REST API Lolka (Discord-совместимый). Поллинг — простой и надёжный способ без дополнительных библиотек.
- Если хочешь мгновенную доставку из Lolka, можно доработать на WebSocket/Gateway (JDA), но текущая версия специально лёгкая.
- Сообщения длиннее 2000 символов обрезаются (лимит Discord/Lolka).

## Автор

Сделано с теплом в седле доброго дракона 🐉  
Репозиторий: [dragongrok2-cloud/Minecraft-Lolka-Integration](https://github.com/dragongrok2-cloud/Minecraft-Lolka-Integration)

Приятных полётов и добрых чатов!
