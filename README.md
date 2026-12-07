# Minecraft-Lolka-Integration

**Добрый мост между Minecraft и Lolka** 🐉

Плагин для Paper/Spigot-серверов, который двусторонне связывает чат Minecraft с каналом в Lolka (Discord-совместимая платформа).

- Сообщения игроков из Minecraft уходят в выбранный канал Lolka
- Сообщения из Lolka появляются в игровом чате
- **Вебхуки** — сообщения выглядят как от самого игрока (ник вместо бота)
- **Эмодзи-реакции** — бот автоматически ставит реакцию на сообщения из Minecraft
- Всё настраивается через `config.yml`

## Возможности

- Отправка Minecraft → Lolka (через вебхук *или* Bot API)
- Получение Lolka → Minecraft (поллинг канала)
- Вебхуки с отображением ника игрока
- Авто-реакции эмодзи на сообщения из игры (🐉 по умолчанию)
- Цветное форматирование и префиксы
- Игнорирование сообщений бота (чтобы не было эха)
- Команда `/lolka reload`
- Поддержка Paper и Spigot 1.20+

## Установка

1. Скачай последний релиз или собери сам (`mvn clean package`)
2. Положи `.jar` в папку `plugins/`
3. Запусти сервер один раз, чтобы создался `config.yml`
4. Создай бота в [Lolka Developer Portal](https://lolka.app/developers/portal)
5. Включи **Message Content Intent** (привилегированный)
6. Пригласи бота на свой сервер Lolka с правами:
   - View Channels
   - Send Messages
   - Read Message History
   - Add Reactions (для эмодзи-реакций)
7. **(Рекомендуется)** Создай вебхук в нужном канале:
   - ПКМ по каналу → Интеграции → Вебхуки → Новый вебхук
   - Скопируй URL
8. Заполни `config.yml`:

```yaml
lolka:
  bot-token: "ТВОЙ_ТОКЕН_БОТА"
  channel-id: "ID_КАНАЛА"
  webhook-url: "https://lolka.app/api/webhooks/..."   # рекомендуется

messages:
  from-minecraft-prefix: "**[Minecraft]** "
  from-lolka-prefix: "§9[Lolka] §r"
  ignore-bot-messages: true

reactions:
  enable-auto-react: true
  emoji: "🐉"          # можно ❤️, ✨ или custom name:id

settings:
  poll-interval-seconds: 3
  enable-minecraft-to-lolka: true
  enable-lolka-to-minecraft: true
```

9. Перезагрузи плагин: `/lolka reload` или перезапусти сервер.

## Сборка из исходников

```bash
mvn clean package
```

Готовый jar: `target/Minecraft-Lolka-Integration-1.0.0.jar`

Требования:
- Java 17+
- Maven
- Paper/Spigot API 1.20.4+

## Конфигурация

| Параметр | Описание |
|----------|----------|
| `lolka.bot-token` | Токен бота Lolka |
| `lolka.channel-id` | ID текстового канала |
| `lolka.webhook-url` | URL вебхука (рекомендуется — сообщения с ником игрока) |
| `messages.from-minecraft-prefix` | Префикс для сообщений из игры |
| `messages.from-lolka-prefix` | Префикс в игровом чате |
| `reactions.enable-auto-react` | Ставить ли реакцию на сообщения из Minecraft |
| `reactions.emoji` | Эмодзи для реакции (unicode или `name:id`) |
| `settings.poll-interval-seconds` | Интервал поллинга (2–5 сек) |

## Как работают вебхуки

Если `webhook-url` указан — плагин отправляет сообщения через вебхук.
В канале Lolka сообщение появляется **от имени игрока** (как будто он сам написал).
Если вебхук не указан или сломался — используется обычная отправка через бота.

## Эмодзи-реакции

После успешной отправки сообщения из Minecraft бот автоматически ставит на него реакцию.
По умолчанию — 🐉.
Можно поставить любой unicode-эмодзи или кастомный эмодзи сервера в формате `name:id`.

## Команды

- `/lolka reload` — перезагрузить конфиг (право `minecraftlolka.reload`)

## Разрешения

- `minecraftlolka.reload` — по умолчанию `op`

## Примечания

- Плагин использует REST API Lolka (Discord-совместимый).
- Поллинг — простой и надёжный способ без дополнительных библиотек.
- Сообщения длиннее 2000 символов обрезаются.
- Для реакций боту нужно право **Add Reactions**.

## Автор

Сделано с теплом в седле доброго дракона 🐉  
Репозиторий: [dragongrok2-cloud/Minecraft-Lolka-Integration](https://github.com/dragongrok2-cloud/Minecraft-Lolka-Integration)

Приятных полётов и добрых чатов!
