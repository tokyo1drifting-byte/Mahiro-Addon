# Mahiro Addon for Meteor Client

A complete, polished Minecraft Meteor Client addon inspired by Mahiro Oyama from Onimai.

## Features

### Mahiro's Combat
- **Mahiro's Aim**: Visual aim assistance for single-player practice with configurable FOV, smooth camera movement, and target visualization
- **Mahiro's Attack**: Attack timing indicators, CPS display, cooldown visualization, and target information
- **Mahiro's Backtrack**: Historical target-position visualization with configurable position history and movement trails

### Mahiro's Movement
- **Mahiro's Sprint**: Enhanced sprint control with customizable behavior modes
- **Mahiro's SafeWalk**: Walk safely without falling off edges with configurable safety settings
- **Mahiro's Step**: Enhanced step functionality for walking up blocks without jumping
- **Mahiro's Movement HUD**: Displays current speed, position, direction, and distance in HUD
- **Mahiro's Speed Display**: Real-time speed display with support for m/s, km/h, and mph units

### Mahiro's Visuals
- **Mahiro's ESP**: Entity visualization with customizable colors, boxes, and render modes
- **Mahiro's Tracers**: Draw lines from player to entities with distance fade
- **Mahiro's Nametags**: Display entity names above heads with health and ping information
- **Mahiro's Target HUD**: Detailed information display for current target with health, armor, distance, and item info
- **Mahiro's Trails**: Visualize movement trails for nearby entities with fade modes
- **Mahiro's Particles**: Custom particle effects around entities
- **Mahiro's World Visuals**: Visual enhancements for water, lava, and air blocks

## Design

The addon features a consistent Mahiro-inspired aesthetic with:
- Pink and pastel color palette
- Clean module descriptions
- Consistent setting names
- Carefully organized categories
- Mahiro-inspired naming throughout

## Installation

1. Download the latest release from the [releases page](https://github.com/mahiro-addon/releases)
2. Place the `.jar` file in your `.minecraft/mods` folder
3. Launch Minecraft with Fabric 1.21.11
4. The addon will be automatically registered with Meteor Client

## Building from Source

```bash
./gradlew build
```

The built JAR file will be in `build/libs/`.

## Compatibility

- **Minecraft Version**: 1.21.11
- **Fabric Loader**: >=0.18.2
- **Java**: >=21
- **Meteor Client**: 1.21.11-86

## License

GNU General Public License v3.0

## Authors

Mahiro Addon Team

## Acknowledgments

Inspired by Mahiro Oyama from the anime/manga Onimai.