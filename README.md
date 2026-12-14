> *This project is a fork of [ArdaPaths](https://github.com/ArdaCraft/ArdaPaths) by Ajcool & Paul, originally developed for [ArdaCraft](https://www.ardacraft.me).*

# WesterosPaths
Animated story trails that guide players through the [WesterosCraft](https://westeroscraft.com/) map.

- Download: [Modrinth](https://modrinth.com/mod/westeros-paths)
- Player guide: [westeroscraft.com/docs/modpack/westerospaths](https://westeroscraft.com/docs/modpack/westerospaths)
- Agent and contributor notes: [AGENTS.md](AGENTS.md)

## Blocks and Items

### Path Marker
This is the main item of the mod. When placed in the world, multiple path markers can be connected together. By using the path marker item on a path marker block, then selecting another path marker, you can set the second block as the target; a path will now appear between the two blocks.

Path markers can also have a message and a range configured that is displayed when players get close enough. Ctrl + Use with this item on an existing path marker allows you to configure the range and message.

Using this item on a path marker, then clicking on another, will set the second marker as the targeted path.

> [!IMPORTANT]
> A marker can be referenced by multiple paths and chapters.

#### Marker Configuration screen

Accessed by Ctrl + Use on a placed Path Marker block.

> [!IMPORTANT]
> When editing a marker, the configuration will be applied to current selected chapter on the Pathfinder. Make sure to select the correct chapter on the Pathfinder _before_ editing a marker.

The configuration screen allows editing of the marker properties. By default the current selected chapter on the Pathfinder is used to determine which chapter's marker properties are being edited. The path and chapter can be changed using the `Edit Data for Path` and `Chapter` dropdowns at the top of the screen.

<img align="left" width="280" src="https://github.com/user-attachments/assets/90e8b6a0-28f9-46ca-9170-7625fca536c2">

- `Chapter Start` indicates whether this marker is the start of the chapter.
- `Show title on trail` indicates whether the chapter title should be displayed on the trail when the chapter becomes active.
- `Proximity message` the message displayed to players when they are within range of the marker
- `Activation range` the range (in blocks) at which the proximity message is displayed
- `R Speed` the speed at which the message is displayed to the player (lower is faster)
- `F Delay` Base delay (in ms) applied before any text fading begins. This value ensures a minimum fade delay regardless of the text length.
- `F Factor` Additional delay applied per character. Longer text results in a longer total fade delay.
- `Opacity` the minimum opacity of the text before the message disappears completely


#### Marker links screen

A marker can belong to multiple paths and chapters. The `Edit Links` button on the marker configuration screen allows breaking these links.

#### Chapter Configuration screen

Accessed through the marker configuration screen by clicking the `Edit Chapters` button.

<img align="left" width="280" src="https://github.com/user-attachments/assets/1ce9b230-9dfe-4772-8dc8-f74100370acf">

- `id` a unique identifier for the chapter
- `name` the name of the chapter. Will be displayed on chapter changed on a trail when using the Pathfinder if the user enabled the chapter titles display
- `date` the date associated with this message / event (display purposes only)
- `index` the index of the chapter : this will determine its position in the chapter selection dropdowns and is used in determining which chapter to switch to when changing chapters.
- `warp` the warp location for this chapter (this functionality uses HuskHomes warp command). This is the teleport location when the user clicks `Return to Chapter Start` on their Pathfinder. Acceptable values for this field are either a warp location or a set of coordinates (x y z) such as `-56 16 12`
- `book` the book this chapter belongs to (e.g. `agot`, `acok`, `asos`, `affc`, `adwd`). This allows a single path to contain chapters from multiple books. The Pathfinder's book filter uses this field to show only relevant paths and chapters.

<br/><br/><br/>

##### Notes

- A new Chapter can be added by clicking the `+` next to the chapter selection dropdown
- The current chapter can be deleted by clicking the `-` next to the chapter selection dropdown (note, the default chapter for a given path _cannot be deleted_)
- The current **Path colors** can be adjusted, all colors are expected to be hex color values (ie: #eab113). The path colors define the trail, the chapters dropdown and the title colors.
- The **Path colors** can be changed without editing a chapter (click the `apply` button to save the changes). Color changes are also saved when editing a chapter and clicking the `save` button.

### Pathfinder

The pathfinder is an item that allows players to select and follow paths. When used, the pathfinder opens the following configuration screen.

<img align="left" width="280" src="https://github.com/user-attachments/assets/46c50ff2-9468-4bad-ac23-b291f2142336">

- `Filter by Book` dropdown filters paths and chapters by book (e.g. A Game of Thrones, A Clash of Kings). Select "All Books" to show everything.
- `Select a Path to Follow` dropdown allows selecting a character's path to follow (filtered by the selected book)
- `Select a Chapter` dropdown allows selecting a chapter within the selected path (filtered by the selected book)
- `Return to Path` teleports the player to the last visited path marker for the selected chapter
- `Return to Chapter Start` teleports the player to the warp location defined for the selected chapter
- `Proximity text` toggle the display of proximity messages when approaching markers
- `Text speed multiplier` - Default **100% of set value** adjusts the speed at which proximity messages are displayed (lower is faster)
- `Chapter titles` - Default **Off** - toggle the display of chapter titles when reaching a new chapter marker
- `Chapter title fade delay` - Default **2 seconds** - the speed at which chapter titles fade out (lower is faster)

## Path Configuration

By default, WesterosPaths is configured for use on the WesterosCraft server with four built-in paths of characters from the ASOIAF series.

New paths can be added to the `westeros-paths/server.json` file with the following format:

```json
{
    "paths": [
        {
            "id": "0",
            "name": "A Custom Path",
            "primary_color": {
                "red": 255,
                "green": 215,
                "blue": 0
            },
            "secondary_color": {
                "red": 230,
                "green": 194,
                "blue": 0
            },
            "tertiary_color": {
                "red": 255,
                "green": 227,
                "blue": 77
            },
            "chapters": {
                "default": {
                    "id": "default",
                    "name": "Default",
                    "date": "0",
                    "index": 0,
                    "warp": "warpLocation",
                    "book": ""
                },
                "got_example_1": {
                    "id": "got_example_1",
                    "name": "Chapter I",
                    "date": "",
                    "index": 1,
                    "warp": "",
                    "book": "agot"
                }
            }
        }
    ]
}
```

## Credits

***Credit to Monsterfish_ for the pathfinder texture.***

***Credit to Ajcool & Paul for developing the mod.***
 
 
 
