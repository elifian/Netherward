# Файлы данных

Каждый файл, который Netherward читает или пишет вне папки настроек. `<мир>`: папка мира.

## Датапак

| Файл | Содержимое |
| --- | --- |
| `data/netherward/recipe/infernal_compass.json` | Рецепт компаса: без рисунка, четыре части, результат `netherward:infernal_compass` |
| `data/netherward/tags/item/explosion_resistant.json` | Предметы, которые не уничтожаются взрывами |
| `data/curios/tags/item/belt.json` | Пускает компас в слот пояса Curios |
| `data/accessories/tags/item/belt.json` | Пускает компас в слот пояса Accessories |
| `data/netherward/curios/entities/player.json` | Даёт игроку слот пояса Curios |

`/reload` подменяет их сразу. Рецепт обычный, так что датапак может заменить его по тому же пути.

### Теги

| Тег | Значения из мода | Для чего |
| --- | --- | --- |
| `#netherward:explosion_resistant` (предмет) | Компас и его четыре части | Выброшенные предметы из тега переживают взрывы; добавьте сюда другие предметы, чтобы защитить и их |
| `#curios:belt` (предмет) | `netherward:infernal_compass` | Компас подходит в слот пояса Curios (NeoForge) |
| `#accessories:belt` (предмет) | `netherward:infernal_compass` | Компас подходит в слот пояса Accessories (Fabric) |

У обоих тегов пояса `replace` равно `false`, поэтому они дополняют теги других модов.

## Добыча

Части компаса добавляет в ванильные таблицы сундуков сам мод, а не файл данных; шанс зафиксирован: 1 к 80 на таблицу, а серверная опция `lootParts` его выключает. Каждая перечисленная таблица получает один лишний пул с одним броском: часть с весом 1 против пустой записи с весом 79.

| Часть | Таблицы добычи (`minecraft:chests/...`) |
| --- | --- |
| Чёрный обод | `buried_treasure`, `underwater_ruin_big`, `underwater_ruin_small` |
| Костяная игла | `ancient_city`, `ancient_city_ice_box` |
| Кровавый камень | `trial_chambers/reward`, `trial_chambers/reward_common`, `trial_chambers/reward_rare`, `trial_chambers/reward_unique`, `trial_chambers/reward_ominous`, `trial_chambers/reward_ominous_common`, `trial_chambers/reward_ominous_rare`, `trial_chambers/reward_ominous_unique` |
| Печать душ | `jungle_temple`, `desert_pyramid` |

## Ресурспак

| Файл | Содержимое |
| --- | --- |
| `assets/netherward/tooltipoverhaul/custom_frames.json` | Правило рамок Tooltip Overhaul для компаса и его частей |

Файл объявляет одну рамку, `netherward_infernal_compass`, для компаса и четырёх частей с включённым `disableTooltip` и приоритетом 1000. Tooltip Overhaul тогда не рисует свою подсказку для этих предметов, а Netherward рисует адскую рамку (клиентская опция `tooltipFrame`). Файл читается, только если Tooltip Overhaul установлен.

## Файл мира

`<мир>/netherward/birthdays.json` запоминает, каким игрокам уже показали поздравление. Это JSON-объект: UUID игрока и дата показа:

```
{
    "00000000-0000-0000-0000-000000000000": "2026-05-15"
}
```

Поздравление показывается раз в день на игрока. Файл пишет мод; если его удалить, поздравление покажется снова в тот же день. Сами дни рождения заданы в коде (15 мая и 30 октября), а поздравление включает `birthdayNotice`, см. [Настройки](Configuration.md).

Души в плену хранятся в данных мира под именем `DamnedSouls`; см. [Проклятие](Damnation.md).

См. также: [Первые шаги](Getting-Started.md), [Инфернальный компас](Infernal-Compass.md)
