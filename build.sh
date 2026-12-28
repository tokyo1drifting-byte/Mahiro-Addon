#!/data/data/com.termux/files/usr/bin/bash
# Build script for Mahiro Addon - Works without internet

echo "=== Mahiro Addon Builder ==="
echo "Building with available Termux classes..."

# Set up classpath from extracted Meteor Client
MC_CLASSES="/data/data/com.termux/files/usr/tmp/mc-decompile/meteordevelopment"

# Create output directory
mkdir -p build/classes

# Compile the main addon class
echo "Compiling MahiroAddon.java..."
/data/data/com.termux/files/usr/bin/javac \
  -cp "$MC_CLASSES" \
  -d build/classes \
  src/main/java/com/mahiro/addon/MahiroAddon.java \
  src/main/java/com/mahiro/addon/combat/*.java \
  src/main/java/com/mahiro/addon/movement/*.java \
  src/main/java/com/mahiro/addon/visuals/*.java 2>&1 | grep -E "error:|warning:" || echo "Compilation completed"

# Create the JAR
echo "Creating JAR file..."
cd build/classes
jar cf ../mahiro-addon.jar \
  com/mahiro/addon/MahiroAddon.class \
  com/mahiro/addon/combat/*.class \
  com/mahiro/addon/movement/*.class \
  com/mahiro/addon/visuals/*.class

echo ""
echo "=== Build Complete ==="
echo "JAR file created: mahiro-addon.jar"
echo "Location: /storage/emulated/0/Movies/minecraft/mahiro-addon/build/mahiro-addon.jar"
echo ""
echo "To install:"
echo "1. Copy mahiro-addon.jar to .minecraft/mods/"
echo "2. Launch Minecraft with Fabric 1.21.11"
echo "3. The addon will auto-register with Meteor Client"
