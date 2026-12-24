---
item_ids:
  - ae2thing:backpack_terminal
  - ae2thing:wireless_dual_interface_terminal
navigation:
  title: Terminals
  parent: guide.md
  position: 80
  icon: ae2thing:backpack_terminal
categories:
  - ae2things
author: vcwdfca
date: 2026-11-27
updated: 2026-12-24
---

# Terminals

This module covers the two large terminals and the quality-of-life features AE2Things adds to ordinary AE2 terminals.

<Column>
  <Row>
    <ItemImage id="ae2thing:backpack_terminal" scale="4" />
    <ItemImage id="ae2thing:wireless_dual_interface_terminal" scale="4" />
  </Row>
</Column>

## Backpack Terminal

<ItemImage id="ae2thing:backpack_terminal" label="right" />

The Backpack Terminal exposes a wearable backpack as an ME-style terminal.

![Backpack Terminal](../assets/images/backpack_terminal.png)

- Right-click to open it, or bind **Open Backpack Terminal** in Controls.
- Supported backpacks: the Backpack mod, Adventure Backpacks, Forestry backpacks and OKBackpack.
- It shows the backpack inventory and a crafting grid, so you can work from backpack contents directly.
- It can be equipped in a Baubles slot when `terminalBaubles` is enabled.
- Tinkers' Construct tool modification is optional and controlled by `backpackTerminalAddTicSupport`.

### Magnet modes

Sneak and right-click the terminal to cycle:

| Mode | Behaviour |
| --- | --- |
| Off | No pickup. |
| Pickup to inventory | Pulls drops toward the player and collects them normally. |
| Pickup to backpack | Sends drops straight into the backpack inventory. |

The range is set by `magnetRange` (default 32 blocks). The magnet also collects nearby experience orbs.

<RecipeFor id="ae2thing:backpack_terminal" />

## Wireless Dual Interface Terminal

<ItemImage id="ae2thing:wireless_dual_interface_terminal" label="right" />

![Dual Interface Terminal](../assets/images/dual_interface_terminal.png)

One item combines two tools:

- an **interface terminal** that lists interfaces on the current ME network and lets you inspect or edit their patterns remotely;
- a **pattern terminal** with crafting and processing pattern encoding.

It follows normal AE2 wireless terminal rules: link it to a network, keep it powered, and use an Infinity Booster Card for unlimited range. It fits a Baubles slot when `terminalBaubles` is enabled. Its keybind is unbound by default; set **Open Dual Interface Terminal**, or use the terminal menu below.

### Pattern pages

| Setting | Value |
| --- | --- |
| Pages | `multiPagesSupport`, 2–64 |
| Input slots per page | 16 |
| Output slots per page | 4 |
| Inverted mode | Swaps input and output capacities |

Lowering the page count can leave extra pages on existing patterns, so only reduce it when those recipes are no longer needed.

### Fluid substitution

The standard Pattern Terminal (including Extended and Wireless Pattern Terminals) and the crafting-pattern page of the Dual Interface Terminal have a droplet-icon **Fluid Substitution** toggle. Its state is saved with the terminal:

- Enabled (blue droplet): filled fluid-container ingredients draw the fluid they would consume directly from the ME network. The consumed amount is the fluid in the input minus any of the same fluid left in the container's crafting remainder; the container itself is neither required nor returned. Containers whose crafting remainder leaves the same amount of fluid are not substituted.
- Disabled (grey droplet): the encoded fluid-container ingredients are used as before, and their crafting remainders are returned normally.
- Only crafting patterns are affected. The button is hidden in processing mode and the setting is not written to processing patterns. A slot is substituted only when it contains fluid and its item defines a crafting remainder that leaves less of that fluid.

Currently supported: Molecular Assembler (requires the Duality Interface), GT's Large Molecular Assembler (only when GT is installed), Twist Space Technology's Extreme Crafting Center (only when Twist Space Technology is installed), ScienceNotLeisure's Assembler Matrix (only when ScienceNotLeisure is installed), GT-Never-Reset's Assembler Matrix (only when GT-Never-Reset is installed), and Neo ECO AE Extension's extensible crafting subsystem (only when Neo ECO AE Extension is installed).

The toggle is stored in the encoded pattern. Existing patterns without the field are treated as disabled, and loading an encoded pattern restores the toggle state from the pattern.

### Auto upload

Auto upload is exclusive to this terminal. Enable it under **NEI Options → AE2 Thing → Dual Interface Terminal**.

- With **Auto upload pattern** on, an NEI recipe transfer encodes and uploads the pattern when exactly one interface can run the recipe.
- If several interfaces match, the first match is highlighted. <kbd>Alt</kbd> + click the encode button uploads to it; <kbd>Alt</kbd> + scroll over the button cycles the target.
- The terminal reports no blank pattern, an occupied slot or a duplicate pattern in chat instead of failing silently.

### Filter byproducts

**Filter byproducts (keep one output)** is enabled by default under **NEI Options → AE2 Thing → Dual Interface Terminal**. When it is on and a multi-output processing recipe is transferred from NEI, only its first output is written to the pattern. The other outputs are not lost; when alternative outputs are available, a plus sign is shown in the top-left corner of the primary output slot:

- **Right click** the primary output slot to open a panel with every output of the recipe, then left click the output you want to keep.

The selected output and the full output list are saved with the terminal, so switching remains available after reopening the screen. When **Filter byproducts** is off, nothing is filtered and all recipe outputs are written as before. A recipe with only one output behaves exactly as if the feature were off, with no plus sign shown.

The same option is also available on the standard Pattern Terminal and the Extended Pattern Terminal; right click the primary output slot to open the output panel.

After an automatic upload, changing the output and <kbd>Alt</kbd> + left clicking the encode button overwrites the pattern in the highlighted upload slot with the current pattern panel contents.

### Pattern check

The Dual Interface Terminal has a **Pattern check** sidebar button:

- It shows only interfaces containing a processing pattern with multiple outputs, or multiple patterns that share the same primary output.
- Problematic pattern slots are outlined. Click the button again to show every interface.

### Enhanced search

If the default target selection picks the wrong interface, enable **Enhanced recipe search**. Start the query with `@`, then the recipe pool name, page title, category or id, followed by filters. Plain numbers match whole values; prefix a term with `-` to exclude it.

Circuits use the `c:` prefix and are only recognized by an enhanced query starting with `@`:

```text
@gt.recipe.centrifuge
@gt.recipe.centrifuge c:0
@gt.recipe.centrifuge c:5
@gt.recipe.centrifuge c:*
```

Without a `c:` filter, interfaces with circuit 0 or an unknown circuit match. `c:*` ignores the circuit; valid circuits are 0..24. Full GT recipe pool IDs also accept a joined circuit filter, for example `@gt.recipe.multimixerc:0`.

A custom-named interface may declare a single circuit at the end of its name, for example `Industrial Mixer 0`. A comma-separated circuit list may be followed by a label, as in `Industrial Mixer 2,7,10 Arcane Bath`. Circuits reported by the adjacent machine are merged with the declaration. An explicit declaration does not inherit circuit 0 just because no circuit was reported.

When the matching NEI append option is enabled, GT recipes with non-consumed items (NC) add those items to the search suggestion. If an interface reports an NC list, the search checks it as well, including NBT for NBT-sensitive recipes.

The search only works while the NEI option is enabled. To log diagnostics, enable both Enhanced recipe search debug in NEI and `Enable debug log` in the mod configuration. The log distinguishes query matches from the results that remain visible after the other filters.

<RecipeFor id="ae2thing:wireless_dual_interface_terminal" fallbackText="Requires AE2FC wireless terminals." />

## Terminal menu

The **Open Terminal Menu** keybind lists supported wireless terminals in your inventory and Baubles slots. It covers AE2FC ultra and base terminals, the Dual Interface Terminal, wireless crafting terminals and the Backpack Terminal. Use it when several terminals share one open key or when a terminal is equipped rather than held.

## Native terminal quality of life

These features enhance ordinary AE2 terminals; they do not replace them.

| Feature | What it does |
| --- | --- |
| Enhanced pins | Pin items or crafting jobs. <kbd>Alt</kbd> + click switches modes; <kbd>Ctrl</kbd> + click changes rows. |
| Player pin layout | Fixed or scrolling (`scrollPlayerPins`). |
| Crafting pin order | Auto, FIFO or LRU. |
| Quick order | Middle-click NEI items, bookmarks, history rows or subpanels to order through a wireless terminal. |
| NEI auto crafting | Use NEI auto crafting in AE terminals. |
| History and status | Show recent history, inventory and crafting state. |
| Pinned crafting bar | Track jobs; optionally remove finished ones. |
| Crafting tree and replan | Show the tree or replan. Unavailable in lite crafting mode. |
| Pattern item rename | <kbd>Ctrl</kbd> + middle-click edits an item name inside a pattern. |

With modern interaction enabled, <kbd>Ctrl</kbd> + left-click toggles an item pin, <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + left-click stores and pins, and <kbd>Shift</kbd> + right-click unpins.

### Quick order and return

Quick order requires a linked wireless terminal in the inventory, a Baubles slot or a Yog slot. A craftable item opens the amount screen; while already on that screen, middle-clicking another item changes the target.

When ordering from an external GUI such as Ender IO, Forestry, Thaumcraft, Thaumic Energistics, Tinkers' Construct or ModularUI2, the amount or confirmation screen records the previous GUI and offers a way back to it.

### NEI bookmark pull

Press <kbd>V</kbd> on an NEI bookmark while an AE terminal GUI is open. The wireless terminal pulls the bookmarked items from ME storage into the player inventory, not only from the item panel.

## Modern container interaction

When `modernInteraction` is enabled, clicking a fluid, essentia or mana container in a terminal fills or drains it directly from network storage, without holding the usual container key. It works with cells, tanks, phials and Botania mana containers.

If the held item is empty or the filled result needs a container, the terminal can retrieve a suitable empty container from the ME network. `defaultContainers` maps a stack type to a preferred empty item, for example `fluid=IC2:itemCellEmpty@0`; repeat entries for the same type to try several containers in order.
