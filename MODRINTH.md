XPBottleStore lets players store experience points in custom experience bottles and redeem them on right-click. Experience totals are computed from Minecraft level-to-points formulas so XP amounts remain accurate after enchanting or anvil use.

## Features

- Withdraw a fixed XP amount or all available XP with `/xpbottle <amount|all>`.
- Accurate XP calculation based on level and progress bar values.
- Custom experience bottles tagged via `PersistentDataContainer` that redeem directly on right-click instead of throwing.
- Configurable minimum/maximum XP limits, optional tax percentage, and optional empty glass bottle requirement.
- Reload configuration at runtime with `/xpbottle reload`.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/xpbottle <amount\|all>` | Store XP points into a bottle | `xpbottlestore.use` | `true` |
| `/xpbottle reload` | Reload plugin configuration | `xpbottlestore.admin` | `op` |

## Default Configuration

```yaml
min-xp: 10
max-xp: 100000
tax-percent: 0.0
require-empty-bottle: false
```

## Requirements

- Paper / Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
