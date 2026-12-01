# Reforged Leveling (NeoForge 1.21.1)

A Minecraft weapon/armor leveling mod with Terraria-inspired reforging prefixes.

## Prefixes and reforging
- Weapons use a Terraria-inspired pool of positive, negative, and mixed prefixes: Godly, Demonic, Ruthless, Keen, Broken, Shoddy, Deadly, Quick, and more.
- Weapon damage, attack speed, critical chance, and knockback prefix effects are percentage-based where applicable. For example, Godly gives +15% damage, +5% critical chance, and +15% knockback; Broken gives -30% damage and -20% knockback.
- Initial weapon rolls have a configurable chance to receive no prefix (25% by default). Bad weapon prefixes have Terraria-style initial-roll mercy (a 2/3 chance to be discarded).
- Reforging at an anvil with a Reforge Stone always gives a different prefix and keeps the item's level and XP.
- Armor has its own separate custom pool with defense, toughness, health, movement speed, knockback resistance, and luck effects. Terraria does not apply weapon prefixes to armor, so this is a Minecraft-specific extension.

## Item leveling
- Weapons gain XP from damage dealt and kills; armor gains XP from damage taken.
- Each level adds a percentage of the item's own base damage, armor, toughness, and mining speed.
- Percentage growth is additive by default: at +50% weapon damage per level, a weapon with 10 base damage gains +5 damage per level. Enable `compoundLevels` in the config for exponential growth instead.
- Maximum level defaults to 10 and can be increased in the config (up to 1000).

## Other features
- Enchantments scale every 10 item levels (x2, then x3, x4 of the original), capped at level 30 by default. Single-level enchantments are skipped; blacklist supported.
- Tools with mining speed gain extra mining speed per level.
- Reforge Stone recipe: gold ingot + lapis lazuli + amethyst shard (shapeless).
- Config: `config/reforgedleveling-common.toml`.
- Commands (operator permission): `/reforgedleveling reroll`, `set <name>`, `level <n>`, and `list` (acts on the held item).

This is Terraria-inspired, not a 1:1 port: Minecraft's item and attribute system differs, and the armor prefix pool is an added Minecraft feature.
