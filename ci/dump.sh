#!/usr/bin/env bash
# Temporary porting helper: collects the build log and class signatures.
cd "$GITHUB_WORKSPACE"
mkdir -p /tmp/ci-out
cp /tmp/build.log /tmp/ci-out/build.log
cp build/libs/*.jar /tmp/ci-out/ 2>/dev/null || true
JARS=$(find "$HOME/.gradle/caches" .gradle -name '*.jar' 2>/dev/null | grep -Ei 'minecraft|armorposer|fabric' | grep -v sources)
echo "$JARS" > /tmp/ci-out/jars.txt
for j in $JARS; do unzip -Z1 "$j" '*.class' 2>/dev/null; done | grep -E '^(net/minecraft|com/mojang/blaze3d|com/mrbysco|net/fabricmc/fabric/api/client)' | sed 's/\.class$//' | sort -u > /tmp/ci-out/classes.txt
CP=$(echo "$JARS" | tr '\n' ':')
NAMES='LocalPlayer|AbstractClientPlayer|ClientPacketListener|CommonListenerCookie|Minecraft|GameRenderer|LevelRenderer|LevelExtractor|Gui|Hud|ItemInHandRenderer|FirstPersonHandsAndItemsRenderer(\$.*)?|MouseHandler|MultiPlayerGameMode|Options|OptionInstance\$UnitDouble|AvatarRenderer|ArmorStandRenderer|ArmorStandArmorModel|PlayerModel|KeyMapping(\$Category)?|InputConstants(\$Type)?|GuiGraphicsExtractor|OrderedSubmitNodeCollector|SubmitNodeCollector|PostChain(\$TargetBundle)?|LevelTargetBundle|RenderTypes|GraphicsPreset|LevelLoadTracker|EntityRenderDispatcher|ClientLevel|ClientInput|KeyboardInput|ShaderManager|ClientTelemetryManager|ArmorStandScreen|ToggleButton(\$Builder)?|Reference|SyncData|ArmorStandSyncPayload|LevelRenderState|Screen|KeyMappingHelper|FirstPersonHandsAndItems|FirstPersonHandsAndItemsRenderState(\$.*)?|PlayerRenderState(\$.*)?|CameraRenderState|ItemActivation|ChatAbilities(\$.*)?|Entity|Camera|ArmorStand|BlockOutlineRenderState|EntityRenderState|PostEffectCommand|Hud'
grep -E "/($NAMES)$" /tmp/ci-out/classes.txt | while read -r c; do javap -p -s -cp "$CP" "${c//\//.}"; done > /tmp/ci-out/api.txt 2>&1
grep -E '/(Minecraft|GameRenderer|LevelRenderer|LevelExtractor|Gui|Hud|ItemInHandRenderer|FirstPersonHandsAndItemsRenderer|MouseHandler|MultiPlayerGameMode|FirstPersonHandsAndItems|AvatarRenderer|LocalPlayer|ClientPacketListener|KeyboardHandler)$' /tmp/ci-out/classes.txt | while read -r c; do echo "== $c"; javap -p -c -cp "$CP" "${c//\//.}" | grep -E '^  [^ ].*\(|invoke|bipush +9$'; done > /tmp/ci-out/calls.txt 2>&1
cd /tmp/ci-out
git init -q -b ci-out
git add -A
git -c user.name=ci -c user.email=ci@users.noreply.github.com commit -qm "ci output for ${GITHUB_SHA}"
git push -qf "https://x-access-token:${GH_TOKEN}@github.com/${GITHUB_REPOSITORY}.git" ci-out
