# Mahiro Addon for Meteor Client

A complete, polished Minecraft Meteor Client addon inspired by Mahiro Oyama from Onimai.

## Features

### Mahiro's Combat
- **Mahiro's Aim**: Visual aim assistance for single-player practice with FOV visualization and target indicators
- **Mahiro's Attack**: CPS display, attack timing indicators, cooldown visualization, and target information
- **Mahiro's Backtrack**: Historical target-position visualization with movement trails (no packet manipulation)

### Mahiro's Movement
- **Mahiro's Sprint**: Automatic sprint with configurable conditions
- **Mahiro's SafeWalk**: Prevents walking off edges
- **Mahiro's Step**: Configurable step height for climbing blocks and stairs
- **Mahiro's Movement HUD**: Display movement information on screen
- **Mahiro's Speed Display**: Real-time speed display with color changes based on movement speed

### Mahiro's Visuals
- **Mahiro's ESP**: Entity ESP with boxes, names, and health bars
- **Mahiro's Tracers**: Lines from player to entities
- **Mahiro's Nametags**: Custom nametags with health bars and team colors
- **Mahiro's Target HUD**: Display information about the current target
- **Mahiro's Trails**: Movement trails for entities
- **Mahiro's Particles**: Custom particle effects around entities
- **Mahiro's World Visuals**: Block outlines and bounding boxes

## Design

- **Pink and pastel color palette** inspired by Mahiro
- Clean, modular, and maintainable code
- Consistent setting names and descriptions
- Proper category organization

## Installation

1. Download the built JAR from the releases
2. Place it in your Meteor Client `mods` folder
3. Launch Minecraft with Meteor Client installed
4. The addon will be automatically registered

## Building

```bash
./gradlew build
```

The built JAR will be in `build/libs/`

## Requirements

- Minecraft 1.20.1+ (compatible with Meteor Client 26.3+)
- Java 21+
- Fabric Loader 0.19.5+

## License

MIT License - See LICENSE file for details.