**Minecraft mod for beta 1.7.3**
# EightNights

**EightNights** is a mod themed around Hanukkah and Ashkenazi culture. It introduces decorative blocks, minigame-like interactions and new foods.  
Light candles, play dreidel, share chocolate gelt, and prepare traditional dishes such as challah, latkes, sufganiyot and rugelach.  
Designed to be as simple as possible to keep vanilla beta vibe.

**EightNights** does not contain any explicitly religious content, it focuses purely on possitive cultural aspects like good food and decorations.  
So just like other holiday or Christmas mods, it can be enjoyed by everyone! 

<details>
<summary>Note on naming:</summary>
Due to various possible transliterations into English, differences between Yiddish and Hebrew names for the same things, and regional variations
- I had a hard time choosing names for some items.

I mostly decided to go with names more recognizable to a broader audience - for example choosing **"Sufganiyah" instead of "Pontshke"**.

In future, maybe, I'll introduce a setting to choose different packs of item names. _Maybe_.
</details>

## Features

- **Candles** - made from honey (beeswax) and string.
- **Hanukkiah** - put up to 9 candles in it. Brightness depends on number of them. Can be extinguished and lit with flint & steel.
- **Dreidel** - spin it for fun or play with friends. After spinning, shows a result it landed on!
- **Chocolate Gelt** - you can place it like a block, to make shared pot of Gelt while playing Dreidel. Right-click to take half of pot, break to take whole!
- **Latkes** - classic fried potato dish. Eat it as is, or make variants **with Sour Cream or Applesauce**.
- **Sufganiyah** - sweet fried doughnut-like. Can be made **with chocolate or fruit jam filling**.
- **Rugelach** - baked and sweet, with same fillings as Sufganiyah.
- **Challah** - special bread for special occasions. 
- **Festive Garland** - just small decoration on walls made of colourful paper.

![Preview](preview/preview0.jpg)

## Dependencies
### Required

- **[StationAPI](https://modrinth.com/mod/stationapi)** - version >= **2.0.0-alpha.6.4**
- **[Foodies](https://modrinth.com/mod/foodies)** - version >= **1.1.4** - required because EightNights depend on food items not avaible in vanilla beta 1.7.3.
- **[FarnUtil](https://modrinth.com/mod/farnutil)** - version >= **3.3.2-babric** - required by **Foodies** anyway. 

### Recommended mods

- **[Always More Items](https://modrinth.com/mod/always-more-items)** - useful to see recipes in survival.
- **[BH Creative](https://modrinth.com/mod/bh-creative)** - EightNights has own creative tab with every new item.
- **[Glass Config API](https://modrinth.com/mod/glass-config-api)** - used for ingame config of several EightNights' interactions.
- **[Whats This](https://modrinth.com/mod/whats-this)** - provides additional useful information with a Probe for new blocks.


## Compatibility

- **[Shineko](https://modrinth.com/mod/shineko)** - breaks dynamic light levels for blocks, so Hanukkiah always emits max light level, even when candles are unlit, or there are no candles. 
This problem does not happen without Shineko enabled. Tested with Shineko '1.0.0-alpha.5' and StationAPI '2.0.0-alpha.6.4' and '2.0.0-alpha.6.5'. 
- **No other known compatibility issues**.

## License

The following files are licensed under the **EUPL-1.2-or-later**, unless stated otherwise:

- Java source files under `src/main/java/`
- JSON files under `src/main/resources/data/`

See [LICENSE](LICENSE) for the full licence text.

Assets, such as textures, sounds, and other files under `src/main/resources/assets/`, are **not licensed under the EUPL**.  
These assets may not be redistributed, modified, or reused without prior permission.