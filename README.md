# 🌐 OmniNet

**The web ring for GitWeb**, the web browser on the [Devices Mod](https://modrinth.com/mod/devices-mod) laptop in
Minecraft. Every site here is a small page you can visit in game, and they all link together in a ring.

## Get the mod

GitWeb reads OmniNet when the tiny **OmniNet mod** is installed next to the Devices Mod (Fabric, Minecraft 1.20.1).
Download it from [Releases](https://github.com/Scouted444/OmniNet/releases/latest) and put it in `.minecraft/mods`.
It's client-side only, needs no Fabric API, and is about 15 KB.

What it does:

- **Reads OmniNet first**, so the homepage, directory, web ring and every `.omni` site work.
- **Rescues the classic sites**: anything OmniNet doesn't have is loaded from whichever old GitWeb archive still has it
  (MrCrayfish's, Ultreon's or Jab125's), so `mine.craft`, `minenews.web`, `potion.wiki` and the rest work again.
- **Shows a proper "Site not found" page** instead of the raw text "404: Not Found".
- **Can point somewhere else**: change `network` in `config/omninet.json` to read a different GitHub repo laid out
  like this one.

The mod's code is in [`mod/`](mod).

## Visiting

Open **GitWeb** on a laptop. The homepage is OmniNet. Type an address and press Enter:

| Address | What's there |
|---|---|
| `welcome.official` | The OmniNet homepage |
| `welcome.official/websites` | Every site (built automatically) |
| `ring.omni` | The web ring: members, random site |
| `start.omni` | How to make a site, readable in game |
| `motorworks.app` | Motorworks cars, radio, CDs and recipes |

## Making a site

1. Copy [`_template`](_template) to `omni/yourname` (lowercase letters, numbers and `-` only).
2. Edit `omni/yourname/site.json`:
   ```json
   { "title": "My Site", "description": "One line about it", "icon": "HOME", "ring": true }
   ```
3. Edit `omni/yourname/index`. That's your page. In the ring bar, change `CHANGE-ME-omni` to `yourname-omni`.
4. Push. The checker runs, rebuilds the directory and ring, and a few minutes later `yourname.omni` works in game.

More pages: `omni/yourname/about/index` is the address `yourname.omni/about`.

Other endings work the same way: the address `name.ending/sub` is the file `ending/name/sub/index`. Use `.omni` for
OmniNet sites. Only `.official` pages here (the homepage and directory) replace GitWeb's own.

## Writing a page

A page is a stack of **modules**. Each starts with `#name` on its own line, then `key=value` lines. Leave a blank line
between modules.

```
#header
text=&f&lHello!
scale=2

#paragraph
text=This is my site.\nThis is a new line, and &ethis is yellow&r.
padding=10

#navigation
item-link-1=welcome.official
item-label-1=Home
item-icon-1=HOME
```

| Module | Needs | Can also have |
|---|---|---|
| `#header` | `text` | `scale` (1-3), `align` (left/center/right), `padding` |
| `#paragraph` | `text` | `padding`, `image` |
| `#banner` | `image` | `text` |
| `#navigation` | | up to 9 of `item-link-N`, `item-label-N`, `item-icon-N`; `color` |
| `#divider` | `size` | `color` |
| `#footer` | `title`, `sub-title`, `home-page` | `color` |
| `#redirect` | `url` | |
| `#crafting` | | `slot-1`..`slot-9`, `slot-result` as `{id:"minecraft:stone",Count:1b}` |
| `#furnace` `#brewing` `#anvil` `#loom` | | their slots |
| `#applink` | `app` (like `motorworks:dealer`) | `text` |
| `#download` | `file-app`, `file-data` | `file-name`, `text` |

- **Colours in text:** `&` codes, like `&e` yellow, `&b` aqua, `&c` red, `&a` green, `&l` bold, `&r` reset.
- **Colour numbers** (`color=`): ARGB as a signed number, like white `-1` or dark blue `-15584170`.
- **Pictures** must be on `i.imgur.com` or this repo (`https://raw.githubusercontent.com/Scouted444/OmniNet/main/...`).
- **Icons:** the list is on `start.omni/icons` and in [`tools/omninet.py`](tools/omninet.py).
- **Every line inside a module needs an `=`.** A line without one stops GitWeb loading the whole page. The checker
  catches this.

## The checker

`python3 tools/omninet.py` checks every page the way GitWeb reads it, and rebuilds the generated pages:
`welcome.official/websites`, `index.official` and everything under `ring.omni`. Don't edit those by hand.
`--check` only checks. GitHub Actions runs it on every push and commits the rebuilt pages.

## Credits

GitWeb was made by MrCrayfish for MrCrayfish's Device Mod and is kept alive by the Ultreon team (Devices Mod) and Jab125.
