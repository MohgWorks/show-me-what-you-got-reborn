# Store page text (same on Modrinth and CurseForge)

**Title:** Show Me What You Got Reborn

**Summary:** Show off your items in chat with Ctrl+T. Continuation of Show Me What You Got for 26.4, now on NeoForge too.

**Categories:** Modrinth: Social, Utility, Equipment. CurseForge: Utility & QoL, Server Utility.

**Loaders:** Fabric, Quilt (through Fabric), NeoForge
**Versions:** 26.4, 26.4.1
**Environment (Modrinth):** Client required, server required.
**Dependencies:** Fabric API (required on Fabric). Nothing on NeoForge.
**License:** MIT
**Source:** https://github.com/MohgWorks/show-me-what-you-got-reborn

---

## Description

Got a sword you're proud of? Hover it in your inventory, press **Ctrl+T**, and show everyone.

**Show Me What You Got Reborn** brings back apace100's classic item-sharing mod for Minecraft 26.4, on both Fabric and NeoForge.

### How it works

1. Open your inventory or any chest.
2. Hover an item and press **Ctrl + your chat key** (Ctrl+T by default).
3. Chat opens with the item already in it. Add a message before or after, then send.

Everyone sees the item as a link in chat. Hover it to see the full tooltip, enchantments and all, with a picture of the item next to its name.

### Features

- Works from your inventory, chests, barrels, shulker boxes and any other container.
- The linked item is highlighted in the chat box, so you know it's attached.
- Press Up in chat to send the same item again.
- The server only links items you really have, so nobody can fake a stack of netherite.
- Players without the mod can still join and see shared items as normal item links.

### Client or server?

Install it on the server and on each player's client. Single player always works. On a server without the mod, the item name is sent as plain text.

### Requirements

- Minecraft 26.4 or 26.4.1
- Fabric Loader + Fabric API, or NeoForge

### FAQ

**Is this the same mod as Show Me What You Got?** It's a continuation. The original by apace100 stopped at 1.21.3. Same controls, updated to 26.4, plus NeoForge support and a few fixes.

**Can I use it in my modpack?** Yes.

**Can I hide the picture for a custom item?** Yes: set `"smwyg:hide_stack": true` in the item's custom data.

### Credits and license

Original mod by **apace100** (MIT). Port and upkeep by **MohgWorks**. MIT license.
