# XPBottleStore

XPBottleStore lets players withdraw experience points into custom experience bottles and redeem them by right-clicking. Experience totals are calculated directly from player level and progress to avoid rounding and enchanting discrepancies.

## Features

- Store a specific amount of XP or all current XP with `/xpbottle <amount|all>`.
- Exact XP calculation using Minecraft level-to-points formulas instead of `getTotalExperience()`.
- Bottle values are stored in item `PersistentDataContainer` tags and redeemed on right-click.
- Configurable minimum XP, maximum XP, optional percentage tax, and optional glass bottle requirement.
- Configuration reload command with tab completion.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/xpbottle <amount\|all>` | Withdraw XP points into a stored XP bottle | `xpbottlestore.use` | `true` |
| `/xpbottle reload` | Reload `config.yml` | `xpbottlestore.admin` | `op` |

## Default Configuration

```yaml
# Minimum XP points required to create a bottle.
min-xp: 10

# Maximum XP points allowed per bottle.
max-xp: 100000

# Percentage of XP deducted as tax when creating a bottle (0.0 to 99.0).
tax-percent: 0.0

# Whether players must have an empty glass bottle in their inventory to store XP.
require-empty-bottle: false
```

## Requirements

- Paper or Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
