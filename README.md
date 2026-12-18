# Show Me What You Got Reborn

Show off your items in chat, for Minecraft 26.4 on Fabric and NeoForge. This is a continuation of
[Show Me What You Got](https://github.com/apace100/show-me-what-you-got) by apace100 (MIT), which stopped at
Minecraft 1.21.3. Maintained by MohgWorks.

## How to use

1. Open your inventory (or any chest, furnace and so on).
2. Hover an item and press **Ctrl + your chat key** (Ctrl+T by default).
3. Chat opens with the item's name in it, colored so you can see it's linked. Type around it if you like, then send.

Everyone sees the item's name as a link. Hovering it shows the item's full tooltip with a picture of the item.
The link survives chat drafts and chat history (press Up to send it again).

## Client and server

- **Server:** required. It turns the name into the link.
- **Client:** required to share items and to see the item picture in the tooltip.
- Players without the mod can still join and still see shared items as normal item links.
  On a server without the mod, the item name is sent as plain text.

The server only links items the player really has (inventory, ender chest, or the container they shared it
from in the last 10 minutes), so modified clients can't fake items. Creative players can link anything.

## For data pack and mod makers

Set `"smwyg:hide_stack": true` in an item's `custom_data` to keep the picture out of its tooltip (same key as
the original mod).

## Build

Each loader is its own Gradle build. Both read the shared code in `common/`.

```
cd fabric && ./gradlew build      # fabric/build/libs/showmewhatyougot-<version>-fabric.jar
cd neoforge && ./gradlew build    # neoforge/build/libs/showmewhatyougot-<version>-neoforge.jar
```

Needs JDK 25. Targets Minecraft 26.4 and 26.4.1, Fabric Loader 0.19.5+ with Fabric API, and NeoForge 26.4.

## License

MIT. Original code by apace100, port and changes by MohgWorks. See [LICENSE](LICENSE).
