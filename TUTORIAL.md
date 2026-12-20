# Hello Neighbor Menu — как собрать и запустить

Состоит из двух частей:
1. **APK-меню** (папка `app/`) — плавающая иконка, меню, ESP-рамка, «Welcome pasha srati».
2. **Агент Frida** (`frida/agent.ts`) — код внутри игры: бессмертие, noclip, поиск соседа.
Меню и агент общаются по localhost:38400.

## 1. Собрать APK
1. Установи Android Studio, открой папку `HelloNeighborMenu`.
2. Дождись Gradle sync → Build → Build APK(s). Файл: `app/build/outputs/apk/debug/app-debug.apk`.
3. Установи на телефон, запусти, выдай «Поверх других приложений» и уведомления.
   Покажется «Хряк», затем сама запустится Hello Neighbor (ищется по названию) и меню откроется автоматически. Кнопки: ✕ — закрыть меню, «Выйти совсем» — полностью выключить приложение.

## 2. Подключить функции к игре (нужен один из способов)
Игра — Unity IL2CPP, функции работают только если код выполняется внутри процесса игры.

### Вариант A: Frida-gadget в APK игры (без root) — рекомендую
1. Скачай APK Hello Neighbor (свою легальную копию) и распакуй `apktool d`.
2. Скачай `frida-gadget-<версия>-android-arm64.so.xz` с github.com/frida/frida/releases, распакуй,
   положи как `lib/arm64-v8a/libfrida-gadget.so`.
3. Положи рядом `libfrida-gadget.config.so`:
   `{"interaction":{"type":"script","path":"libagent.so"}}` и скомпилированный агент как `libagent.so`.
4. Добавь вызов `System.loadLibrary("frida-gadget")` в smali главного Activity (или используй `objection patchapk`:
   `objection patchapk -s hello-neighbor.apk`).
5. Подпиши (`apksigner` / uber-apk-signer), добавь в AndroidManifest `<uses-permission android:name="android.permission.INTERNET"/>`
   если её нет, установи.

### Вариант B: root + frida-server
`adb shell su -c ./frida-server &`, затем `frida -U -f <package игры> -l _agent.js`.

## 3. Собрать агент
```
cd frida && npm install && npm run build      # получится _agent.js
```

## 4. Настроить имена под твою версию (обязательно!)
В `agent.ts` блок `CONFIG`: `neighborClass`, `playerClass`, `playerUpdate`, `killMethods`.
Узнать имена: запусти игру с агентом, в консоли Frida набери `dumpClasses()` — выведет классы с
neighbor/player/kill/die. Подставь реальные и пересобери. Без этого шага функции не заработают,
у разных версий игры имена отличаются.

## 5. Порядок запуска
1. Открой меню-приложение (иконка появилась).
2. Запусти пропатченную игру. В меню статус сменится на «● подключено к игре».
3. Тапни иконку → включай ESP / Бессмертие / Noclip, ползунок — скорость.

## Частые проблемы
- Нет иконки: не выдан overlay-permission; отключи «оптимизацию батареи» для приложения.
- «ожидание игры»: у игры нет INTERNET (localhost-сокет), агент не загрузился или меню закрыто.
- Игра вылетает при старте: неверное имя класса в CONFIG, либо версия gadget не совпадает с bridge.
- Рамка ESP смещена: поправь размеры в `EspView.onDraw`.
- Noclip падает под землю: снизь скорость или включай только на ровном месте.
Работает только в оффлайн-версии; в онлайне не используй.

## Сборка прямо с телефона (без ПК)
1. Создай аккаунт на github.com, новый репозиторий (Private).
2. Загрузи туда содержимое проекта (Add file → Upload files; папку `.github` тоже, в браузере включи «Desktop site»).
3. Вкладка Actions → Build → дождись зелёной галочки (2–4 мин).
4. Открой запуск → Artifacts → скачай `HN-Menu-apk` (APK меню) и `frida-agent` (`_agent.js`). Распакуй zip и установи APK.
Патч самой игры (frida-gadget) на телефоне делают приложениями вроде **Objection/ApkTool M** или MT Manager — это самая сложная часть, проще на ПК.
