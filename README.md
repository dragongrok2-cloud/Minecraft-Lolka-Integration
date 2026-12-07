# Minecraft-Lolka-Integration

**Добрый мост между Minecraft и Lolka** 🐉

Плагин для Paper/Spigot-серверов, который двусторонне связывает чат Minecraft с каналом в Lolka (Discord-совместимая платформа).

- Сообщения игроков из Minecraft уходят в выбранный канал Lolka
- Сообщения из Lolka появляются в игровом чате
- **Вебхуки** — сообщения выглядят как от самого игрока (ник + голова из Minecraft)
- **Эмодзи-реакции** — бот ставит реакции и на сообщения из Minecraft, и на сообщения из Lolka
- Всё настраивается через `config.yml`

## Возможности

- Отправка Minecraft → Lolka (через вебхук *или* Bot API)
- Получение Lolka → Minecraft (поллинг канала)
- Вебхуки с **ником и аватаркой** (головой) игрока
- Авто-реакции на сообщения из Minecraft (🐉 по умолчанию)
- Авто-реакции на сообщения из Lolka (✨ по умолчанию)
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
  emoji: "🐉"                    # реакция на сообщения из Minecraft
  react-to-incoming: true
  incoming-emoji: "✨"            # реакция на сообщения из Lolka

avatar:
  enable: true
  # {name} = ник, {uuid} = UUID без дефисов
  url-template: "https://mc-heads.net/avatar/{uuid}"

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

## Публикация релизов (GitHub Actions)

В репозитории уже настроен workflow `.github/workflows/publish.yml`.

Он умеет публиковать плагин сразу на три площадки:

- **GitHub Releases**
- **Modrinth**
- **CurseForge**

### Как настроить (один раз)

1. Создай проекты:
   - [Modrinth](https://modrinth.com) → New Project → тип **Plugin**
   - [CurseForge](https://www.curseforge.com) → Create Project → **Bukkit Plugins**

2. Получи токены:
   - Modrinth → Settings → API Tokens → Create Token (с правом `VERSION_CREATE`)
   - CurseForge → [console.curseforge.com](https://console.curseforge.com) → API Tokens

3. В настройках репозитория GitHub добавь:

   **Secrets** (Settings → Secrets and variables → Actions → Secrets):
   - `MODRINTH_TOKEN` — токен Modrinth
   - `CURSEFORGE_TOKEN` — токен CurseForge

   **Variables** (Settings → Secrets and variables → Actions → Variables):
   - `MODRINTH_PROJECT_ID` — ID проекта на Modrinth (например `AbCdEfGh`)
   - `CURSEFORGE_PROJECT_ID` — числовой ID проекта на CurseForge

### Как выпускать новую версию

**Вариант 1 — через GitHub Release (рекомендуется)**
1. Перейди в Releases → Draft a new release
2. Создай тег вида `v1.0.0`
3. Напиши changelog
4. Нажми **Publish release**
5. Workflow сам соберёт плагин и опубликует его везде

**Вариант 2 — вручную**
1. Actions → Publish Plugin → Run workflow
2. Укажи версию и тип (release / beta / alpha)

## Конфигурация

| Параметр | Описание |
|----------|----------|
| `lolka.bot-token` | Токен бота Lolka |
| `lolka.channel-id` | ID текстового канала |
| `lolka.webhook-url` | URL вебхука (рекомендуется) |
| `messages.from-minecraft-prefix` | Префикс для сообщений из игры |
| `messages.from-lolka-prefix` | Префикс в игровом чате |
| `reactions.enable-auto-react` | Реакция на сообщения из Minecraft |
| `reactions.emoji` | Эмодзи для сообщений из Minecraft |
| `reactions.react-to-incoming` | Реакция на сообщения из Lolka |
| `reactions.incoming-emoji` | Эмодзи для сообщений из Lolka |
| `avatar.enable` | Показывать голову игрока как аватар |
| `avatar.url-template` | Шаблон URL аватара (`{name}` / `{uuid}`) |
| `settings.poll-interval-seconds` | Интервал поллинга (2–5 сек) |

## Как работают вебхуки и аватарки

Если `webhook-url` указан — плагин отправляет сообщения через вебхук.
В канале Lolka сообщение появляется **от имени игрока** с его **головой из Minecraft** в качестве аватарки.

Сервис аватарок по умолчанию — [mc-heads.net](https://mc-heads.net). Можно поменять на crafatar, minotar и другие в `avatar.url-template`.

Если вебхук не указан или сломался — используется обычная отправка через бота.

## Эмодзи-реакции

- **Из Minecraft** → бот ставит реакцию `reactions.emoji` (по умолчанию 🐉)
- **Из Lolka** → бот ставит реакцию `reactions.incoming-emoji` (по умолчанию ✨)

Можно использовать любой unicode-эмодзи или кастомный эмодзи сервера в формате `name:id`.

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
