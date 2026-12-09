# Translating

The mod is written in English. Russian is fully translated; no other language has a translation yet.

## What there is to translate

One file, 36 lines, `assets/netherward/lang/en_us.json`:

- **Items**: the names of the Infernal Compass and its four parts, and the bound soul line on the compass.
- **Messages**: the sealed gate notices, the damnation messages with their detail lines, the birthday greeting.
- **Commands**: the replies of the `/netherward` commands.

Anything left untranslated shows in English, so a half-finished translation still works.

## Step by step

The kit needs nothing installed and no source folder: it downloads the current English texts itself and opens an editor in the browser.

1. Download the kit for the system from the [latest release](https://github.com/elifian/Netherward/releases/latest) and unzip it anywhere:

   | System | x64 | arm64 |
   |---|---|---|
   | Windows | `netherward-translation-kit-windows-x64.zip` | `netherward-translation-kit-windows-arm64.zip` |
   | macOS | `netherward-translation-kit-macos-x64.zip` | `netherward-translation-kit-macos-arm64.zip` |
   | Linux | `netherward-translation-kit-linux-x64.zip` | `netherward-translation-kit-linux-arm64.zip` |

   Most Windows and Linux PCs are x64; a Mac with Apple Silicon (M1 and newer) is arm64, an Intel Mac is x64.

2. Start `fallen-translate` in the unzipped folder (on Windows and macOS a double-click is enough). A console window opens, then the editor in the browser; keep the window open while translating.
3. Pick the language by its Minecraft code (`de_de`, `ja_jp`, `zh_cn` and so on) and translate. The editor checks placeholders, shows Russian next to the English to compare and marks lines whose English changed since they were translated.
4. Press Save, then Build resource pack. The work and `Netherward zh_cn.zip` are in the folder `netherward_translation` next to the program.
5. Drop the zip into the `resourcepacks` folder of Minecraft, turn it on and check the result in the game. Every later start downloads the English again and adds the lines that appeared since.
6. When the work is done, send `zh_cn.json` from that folder to the mod author or open a pull request with it.

Without internet the kit works from the texts it downloaded last time.
On macOS Gatekeeper stops the first start: System Settings > Privacy & Security > Open Anyway lets it through.

## Placeholders

Some lines contain `%s`, `%d` or `%1$s`. The game puts a value there: a name, a number, a time. Every placeholder stays in the translated line, as many as English has. They can move around: if the language needs the second value first, the line uses `%2$s` and `%1$s` instead of two `%s`. `%%` is a plain percent sign. The editor refuses to build while placeholders do not match English.

## Fonts

The mod draws its text with the regular Minecraft font, so every script the game can draw works, and the editor has no font preview and no glyph check.
