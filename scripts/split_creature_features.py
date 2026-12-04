from pathlib import Path
import json, re, shutil, zipfile

ROOT = Path.cwd()
ARCHIVE = ROOT / "Los_Colgantes_1.5.0_onda_invernal_source (2).zip"
TMP = ROOT / ".creature-source"
OUT = ROOT / "split-creatures"
if not ARCHIVE.is_file():
    raise SystemExit("Missing original Los Colgantes 1.5.0 source ZIP")
if TMP.exists(): shutil.rmtree(TMP)
if OUT.exists(): shutil.rmtree(OUT)
TMP.mkdir()
OUT.mkdir()
with zipfile.ZipFile(ARCHIVE) as z:
    z.extractall(TMP)
builds = list(TMP.rglob("build.gradle"))
if len(builds) != 1: raise SystemExit(f"Expected one build.gradle, got {len(builds)}")
SRCROOT = builds[0].parent
JAVA = SRCROOT / "src/main/java"
RES = SRCROOT / "src/main/resources"

def read(rel):
    p = JAVA / rel
    if not p.is_file():
        # The original 1.5.0 archive predates this client-side input handler.
        # Supply the same small mouse-click bridge used by the modular generator.
        if rel == "com/santy/colgantes/client/ClientStruggleInput.java":
            return """package com.santy.colgantes.client;

import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.network.ModNetwork;
import com.santy.colgantes.network.StruggleC2S;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ColgantesMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientStruggleInput {
    private ClientStruggleInput() { }
    @SubscribeEvent
    public static void onMouseClick(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || event.getAction() != GLFW.GLFW_PRESS) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;
        ModNetwork.CHANNEL.sendToServer(new StruggleC2S());
    }
}
"""
        raise SystemExit(f"Missing Java source {p}")
    return p.read_text(encoding="utf-8")

def put(project, rel, data):
    p = project / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(data, encoding="utf-8")

def cp_resource(project, rel, dest=None):
    src = RES / rel
    if not src.exists(): raise SystemExit(f"Missing resource {src}")
    dst = project / "src/main/resources" / (dest or rel)
    dst.parent.mkdir(parents=True, exist_ok=True)
    if src.is_dir(): shutil.copytree(src, dst, dirs_exist_ok=True)
    else: shutil.copy2(src, dst)

def project_base(folder, modid, name, description):
    p = OUT / folder
    p.mkdir()
    for f in ["build.gradle", "settings.gradle"]:
        shutil.copy2(SRCROOT / f, p / f)
    build = (p / "build.gradle").read_text(encoding="utf-8")
    build = build.replace("mods { colgantes {", f"mods {{ {modid} {{")
    (p / "build.gradle").write_text(build, encoding="utf-8")
    settings = (p / "settings.gradle").read_text(encoding="utf-8")
    settings = re.sub(r"rootProject.name\s*=\s*['\"][^'\"]+['\"]", f"rootProject.name = '{modid}'", settings)
    (p / "settings.gradle").write_text(settings, encoding="utf-8")
    props = (
        "org.gradle.jvmargs=-Xmx3G\norg.gradle.daemon=false\n"
        "minecraft_version=1.20.1\nminecraft_version_range=[1.20.1,1.21)\n"
        "forge_version=47.4.28\nforge_version_range=[47.4.28,)\nloader_version_range=[47,)\n"
        "mapping_channel=official\nmapping_version=1.20.1\n"
        f"mod_id={modid}\nmod_name={name}\nmod_license=MIT\nmod_version=1.5.0\n"
        f"mod_group_id=com.santy.{modid}\nmod_authors=TadeoVera\nmod_description={description}\n"
    )
    put(p, "gradle.properties", props)
    toml = (
        'modLoader="javafml"\nloaderVersion="[47,)"\nlicense="MIT"\n\n'
        f'[[mods]]\nmodId="{modid}"\nversion="1.5.0"\ndisplayName="{name}"\nauthors="TadeoVera"\n'
        f"description='''{description}'''\n\n"
        f"[[dependencies.{modid}]]\nmodId=\"forge\"\nmandatory=true\nversionRange=\"[47.4.28,)\"\nordering=\"NONE\"\nside=\"BOTH\"\n\n"
        f"[[dependencies.{modid}]]\nmodId=\"minecraft\"\nmandatory=true\nversionRange=\"[1.20.1,1.21)\"\nordering=\"NONE\"\nside=\"BOTH\"\n"
    )
    put(p, "src/main/resources/META-INF/mods.toml", toml)
    put(p, "src/main/resources/pack.mcmeta", json.dumps({"pack":{"description":name,"pack_format":15}}))
    put(p, ".gitignore", ".gradle/\nbuild/\nrun/\nrepo/\n.tools/\ncompilacion.log\n.idea/\n*.iml\n")
    bat = r'''@echo off
setlocal
cd /d "%~dp0"
echo ==============================================
echo   MODNAME - Minecraft 1.20.1 / Forge 47.4.28
echo   JDK 17 / Gradle 8.8
echo ==============================================
where java >nul 2>nul
if errorlevel 1 (echo ERROR: Instala JDK 17 de 64 bits.& pause & exit /b 1)
where javac >nul 2>nul
if errorlevel 1 (echo ERROR: Necesitas un JDK 17.& pause & exit /b 1)
powershell -NoProfile -ExecutionPolicy Bypass -Command "$v=(java -version 2>&1 | Select-Object -First 1).ToString(); if ($v -notmatch '17') { Write-Host 'Se necesita JDK 17:' $v; exit 1 }; $c=(javac -version 2>&1 | Select-Object -First 1).ToString(); if ($c -notmatch '17') { Write-Host 'Se necesita javac 17:' $c; exit 1 }"
if errorlevel 1 (echo Revisa JAVA_HOME y PATH.& pause & exit /b 1)
set "TOOLS=%~dp0.tools"
set "GRADLE_HOME=%TOOLS%\gradle-8.8"
set "GRADLE_ZIP=%TOOLS%\gradle-8.8-bin.zip"
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  if not exist "%TOOLS%" mkdir "%TOOLS%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.8-bin.zip' -OutFile '%GRADLE_ZIP%'"
  if errorlevel 1 (echo ERROR: No se pudo descargar Gradle.& pause & exit /b 1)
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%GRADLE_ZIP%' -DestinationPath '%TOOLS%' -Force"
  if errorlevel 1 (echo ERROR: No se pudo extraer Gradle.& pause & exit /b 1)
)
call "%GRADLE_HOME%\bin\gradle.bat" clean build --no-daemon --console=plain > "%~dp0compilacion.log" 2>&1
set "RESULT=%ERRORLEVEL%"
type "%~dp0compilacion.log"
if not "%RESULT%"=="0" (echo ERROR: Compilacion fallida. Adjunta compilacion.log.& pause & exit /b %RESULT%)
echo COMPILACION CORRECTA. JAR en build\libs\
pause
exit /b 0
'''
    put(p, "build.bat", bat.replace("MODNAME", name))
    put(p, "README.md",
        f"# {name}\n\n{description}\n\n"
        "Minecraft 1.20.1 · Forge 47.4.28 · JDK 17 (64 bits) · Gradle 8.8 · "
        "ForgeGradle [6.0,6.2) · mappings official 1.20.1.\n\n"
        "En Windows instalá JDK 17 y ejecutá build.bat. El JAR aparece en build/libs/.\n")
    return p

# --- Colgantes: keep original IDs and all mechanics specific to the small creature.
col_desc = "Grupos de Colgantes nocturnos, persecución, adhesión al jugador, forcejeo, ralentización y daño gradual."
COL = project_base("01-colgantes", "colgantes", "Los Colgantes", col_desc)
j = COL / "src/main/java/com/santy/colgantes"
for rel in ["ColgantesMod.java", "entity/ColganteEntity.java", "client/ClientStruggleInput.java",
            "client/ColganteModel.java", "client/ColganteRenderer.java", "network/ModNetwork.java",
            "network/StruggleC2S.java", "util/PlayerEvents.java"]:
    put(COL, "src/main/java/com/santy/colgantes/" + rel, read("com/santy/colgantes/" + rel))

put(COL, "src/main/java/com/santy/colgantes/registry/ModEntities.java", '''package com.santy.colgantes.registry;
import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.entity.ColganteEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
public final class ModEntities {
 public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ColgantesMod.MODID);
 public static final RegistryObject<EntityType<ColganteEntity>> COLGANTE = ENTITY_TYPES.register("colgante", () ->
  EntityType.Builder.of(ColganteEntity::new, MobCategory.MONSTER).sized(0.92F,2.45F).clientTrackingRange(72).updateInterval(2).build("colgantes:colgante"));
 private ModEntities() {}
 public static void registerAttributes(EntityAttributeCreationEvent event) { event.put(COLGANTE.get(), ColganteEntity.createAttributes().build()); }
}
''')
put(COL, "src/main/java/com/santy/colgantes/registry/ModSounds.java", '''package com.santy.colgantes.registry;
import com.santy.colgantes.ColgantesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
public final class ModSounds {
 public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ColgantesMod.MODID);
 public static final RegistryObject<SoundEvent> COLGANTE_SPAWN=sound("colgante_spawn");
 public static final RegistryObject<SoundEvent> COLGANTE_CHASE=sound("colgante_chase");
 public static final RegistryObject<SoundEvent> COLGANTE_HURT=sound("colgante_hurt");
 public static final RegistryObject<SoundEvent> COLGANTE_LATCH=sound("colgante_latch");
 public static final RegistryObject<SoundEvent> COLGANTE_ON_PLAYER=sound("colgante_on_player");
 public static final RegistryObject<SoundEvent> COLGANTE_RELEASE=sound("colgante_release");
 public static final RegistryObject<SoundEvent> COLGANTE_DEATH=sound("colgante_death");
 private static RegistryObject<SoundEvent> sound(String n) { return SOUNDS.register(n,()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ColgantesMod.MODID,n))); }
 private ModSounds() {}
}
''')
put(COL, "src/main/java/com/santy/colgantes/client/ClientModEvents.java", '''package com.santy.colgantes.client;
import com.santy.colgantes.ColgantesMod;
import com.santy.colgantes.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=ColgantesMod.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClientModEvents {
 private ClientModEvents() {}
 @SubscribeEvent public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions e) { e.registerLayerDefinition(ColganteModel.LAYER_LOCATION,ColganteModel::createBodyLayer); }
 @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(ModEntities.COLGANTE.get(),ColganteRenderer::new); }
}
''')
# Strip Penitente-specific spawn linkage from original WorldEvents, retain all Colgante group spawning.
world = read("com/santy/colgantes/util/WorldEvents.java")
for line in ["import com.santy.colgantes.entity.PenitenteEntity;\n",
             "import net.minecraftforge.event.entity.living.LivingDeathEvent;\n"]:
    world = world.replace(line, "")
world = re.sub(r"\s*private static final double PENITENTE_EXCLUSION_RADIUS = .*?;\n", "\n", world)
world = re.sub(r"\s*private static final Map<ServerLevel, Map<UUID, BlockPos>> PENITENTE_SPAWN_ZONES = .*?;\n", "\n", world)
world = re.sub(r"\n    @SubscribeEvent\n    public static void onPenitenteDeath\(LivingDeathEvent event\) \{.*?\n    \}\n", "\n", world, flags=re.S)
world = world.replace("        PENITENTE_SPAWN_ZONES.clear();\n", "")
world = world.replace("                PENITENTE_SPAWN_ZONES.remove(level);\n", "")
world = re.sub(r"\s*// Each successful pack of 5-8 small creatures can call in one large stalker\.\n\s*if \(spawned >= 5.*?\n\s*\}\n", "\n", world, flags=re.S)
world = re.sub(r"\n    private static boolean hasNoPenitenteWithin\(.*?\n    private static BlockPos findSpawnPosition", "\n    private static BlockPos findSpawnPosition", world, flags=re.S)
if "Penitente" in world or "PENITENTE" in world: raise SystemExit("Colgante WorldEvents still refers to Penitente")
put(COL, "src/main/java/com/santy/colgantes/util/WorldEvents.java", world)
# Colgante resources only.
for d in ["colgante_chase","colgante_death","colgante_hurt","colgante_latch","colgante_on_player","colgante_release","colgante_spawn"]:
    cp_resource(COL, f"assets/colgantes/sounds/{d}")
cp_resource(COL, "assets/colgantes/textures/entity/colgante.png")
snd=json.loads((RES/"assets/colgantes/sounds.json").read_text(encoding="utf-8"))
put(COL,"src/main/resources/assets/colgantes/sounds.json",json.dumps({k:v for k,v in snd.items() if k.startswith("colgante_")},ensure_ascii=False,indent=2))
for lang in ["es_es.json","en_us.json"]:
    d=json.loads((RES/f"assets/colgantes/lang/{lang}").read_text(encoding="utf-8"))
    d={k:v for k,v in d.items() if k=="entity.colgantes.colgante" or k.startswith("subtitles.colgantes.colgante_")}
    put(COL,f"src/main/resources/assets/colgantes/lang/{lang}",json.dumps(d,ensure_ascii=False,indent=2))
cp_resource(COL,"data/colgantes/loot_tables/entities/colgante.json")
put(COL,"SEPARACION.md","Colgantes mantiene el modid colgantes y el registro original colgantes:colgante. Incluye solo la IA, el agarre, el forcejeo, los sonidos y la aparición en grupos del Colgante. No incluye clases, recursos ni registros del Penitente.\n")

# --- Penitente: separate modid, namespace, entity registration, sounds and independent spawner.
pen_desc = "Entidad nocturna de gran tamaño con IA de persecución, modelo, textura y sonidos propios. Su aparición nocturna es autónoma y ya no depende de que aparezcan grupos de Colgantes."
PEN = project_base("02-penitente","penitente","El Penitente",pen_desc)
for old, new in [("entity/PenitenteEntity.java","entity/PenitenteEntity.java"),
                 ("client/PenitenteModel.java","client/PenitenteModel.java"),
                 ("client/PenitenteRenderer.java","client/PenitenteRenderer.java")]:
    s=read("com/santy/colgantes/"+old)
    s=s.replace("package com.santy.colgantes.","package com.santy.penitente.")
    s=s.replace("com.santy.colgantes.entity.PenitenteEntity","com.santy.penitente.entity.PenitenteEntity")
    s=s.replace("com.santy.colgantes.registry.ModSounds","com.santy.penitente.registry.PenitenteSounds")
    s=s.replace("ModSounds.PENITENTE_","PenitenteSounds.PENITENTE_")
    s=s.replace("com.santy.colgantes.ColgantesMod","com.santy.penitente.PenitenteMod")
    s=s.replace("ColgantesMod.MODID","PenitenteMod.MODID")
    put(PEN,"src/main/java/com/santy/penitente/"+new,s)
put(PEN,"src/main/java/com/santy/penitente/PenitenteMod.java",'''package com.santy.penitente;
import com.santy.penitente.registry.PenitenteEntities;
import com.santy.penitente.registry.PenitenteSounds;
import com.santy.penitente.util.PenitenteWorldEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
@Mod(PenitenteMod.MODID)
public class PenitenteMod {
 public static final String MODID="penitente";
 public PenitenteMod() {
  IEventBus bus=FMLJavaModLoadingContext.get().getModEventBus();
  PenitenteEntities.ENTITY_TYPES.register(bus);
  PenitenteSounds.SOUNDS.register(bus);
  bus.addListener(PenitenteEntities::registerAttributes);
  MinecraftForge.EVENT_BUS.register(PenitenteWorldEvents.class);
 }
}
''')
put(PEN,"src/main/java/com/santy/penitente/registry/PenitenteEntities.java",'''package com.santy.penitente.registry;
import com.santy.penitente.PenitenteMod;
import com.santy.penitente.entity.PenitenteEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
public final class PenitenteEntities {
 public static final DeferredRegister<EntityType<?>> ENTITY_TYPES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,PenitenteMod.MODID);
 public static final RegistryObject<EntityType<PenitenteEntity>> PENITENTE=ENTITY_TYPES.register("penitente",()->EntityType.Builder.of(PenitenteEntity::new,MobCategory.MONSTER).sized(1.85F,4.6F).clientTrackingRange(96).updateInterval(2).build("penitente:penitente"));
 private PenitenteEntities() {}
 public static void registerAttributes(EntityAttributeCreationEvent e) { e.put(PENITENTE.get(),PenitenteEntity.createAttributes().build()); }
}
''')
put(PEN,"src/main/java/com/santy/penitente/registry/PenitenteSounds.java",'''package com.santy.penitente.registry;
import com.santy.penitente.PenitenteMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
public final class PenitenteSounds {
 public static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,PenitenteMod.MODID);
 public static final RegistryObject<SoundEvent> PENITENTE_SPAWN=sound("penitente_spawn");
 public static final RegistryObject<SoundEvent> PENITENTE_ROAR=sound("penitente_roar");
 public static final RegistryObject<SoundEvent> PENITENTE_ATTACK=sound("penitente_attack");
 public static final RegistryObject<SoundEvent> PENITENTE_HURT=sound("penitente_hurt");
 public static final RegistryObject<SoundEvent> PENITENTE_DEATH=sound("penitente_death");
 private static RegistryObject<SoundEvent> sound(String n) { return SOUNDS.register(n,()->SoundEvent.createVariableRangeEvent(new ResourceLocation(PenitenteMod.MODID,n))); }
 private PenitenteSounds() {}
}
''')
put(PEN,"src/main/java/com/santy/penitente/client/PenitenteClientModEvents.java",'''package com.santy.penitente.client;
import com.santy.penitente.PenitenteMod;
import com.santy.penitente.registry.PenitenteEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=PenitenteMod.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class PenitenteClientModEvents {
 private PenitenteClientModEvents() {}
 @SubscribeEvent public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions e) { e.registerLayerDefinition(PenitenteModel.LAYER_LOCATION,PenitenteModel::createBodyLayer); }
 @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(PenitenteEntities.PENITENTE.get(),PenitenteRenderer::new); }
}
''')
put(PEN,"src/main/java/com/santy/penitente/util/PenitenteWorldEvents.java",'''package com.santy.penitente.util;
import com.santy.penitente.entity.PenitenteEntity;
import com.santy.penitente.registry.PenitenteEntities;
import com.santy.penitente.registry.PenitenteSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Autonomous night spawn controller; no Colgantes mod or class is required. */
public final class PenitenteWorldEvents {
 private static long ticks=0L;
 private static final int SPAWN_INTERVAL_TICKS=720;
 private static final double EXCLUSION_RADIUS=30.0D*16.0D;
 private static final Map<UUID,Long> LAST_ATTEMPT=new HashMap<>();
 private static final Map<ServerLevel,Map<UUID,BlockPos>> SPAWN_ZONES=new HashMap<>();
 private PenitenteWorldEvents() {}
 @SubscribeEvent public static void onServerStopping(net.minecraftforge.event.server.ServerStoppingEvent e) { SPAWN_ZONES.clear(); LAST_ATTEMPT.clear(); ticks=0L; }
 @SubscribeEvent public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent e) { LAST_ATTEMPT.remove(e.getEntity().getUUID()); }
 @SubscribeEvent public static void onDeath(LivingDeathEvent e) {
  if (!(e.getEntity() instanceof PenitenteEntity mob) || !(mob.level() instanceof ServerLevel level)) return;
  Map<UUID,BlockPos> zones=SPAWN_ZONES.get(level);
  if(zones!=null){ zones.remove(mob.getUUID()); if(zones.isEmpty()) SPAWN_ZONES.remove(level); }
 }
 @SubscribeEvent public static void onServerTick(TickEvent.ServerTickEvent e) {
  if(e.phase!=TickEvent.Phase.END || ++ticks%40L!=0L) return;
  for(ServerLevel level:e.getServer().getAllLevels()) {
   if(level.dimension()!=Level.OVERWORLD) continue;
   long time=Math.floorMod(level.getDayTime(),24000L);
   if(time<14200L || time>=23000L) {
    SPAWN_ZONES.remove(level);
    for(ServerPlayer player:level.players()) LAST_ATTEMPT.remove(player.getUUID());
    continue;
   }
   for(ServerPlayer player:level.players()) {
    if(!player.isAlive()||player.isSpectator()||player.isCreative()) continue;
    long now=level.getGameTime();
    long last=LAST_ATTEMPT.getOrDefault(player.getUUID(),now-SPAWN_INTERVAL_TICKS);
    if(now-last<SPAWN_INTERVAL_TICKS) continue;
    LAST_ATTEMPT.put(player.getUUID(),now);
    if(noPenitenteNear(level,player.blockPosition())) spawnNear(player);
   }
  }
 }
 private static boolean noPenitenteNear(ServerLevel level,BlockPos center) {
  double r2=EXCLUSION_RADIUS*EXCLUSION_RADIUS;
  for(BlockPos prior:SPAWN_ZONES.getOrDefault(level,Map.of()).values()) {
   double dx=prior.getX()-center.getX(), dz=prior.getZ()-center.getZ();
   if(dx*dx+dz*dz<=r2) return false;
  }
  AABB area=new AABB(center).inflate(EXCLUSION_RADIUS,256.0D,EXCLUSION_RADIUS);
  return level.getEntitiesOfClass(PenitenteEntity.class,area,m->{double dx=m.getX()-(center.getX()+0.5D),dz=m.getZ()-(center.getZ()+0.5D);return m.isAlive()&&dx*dx+dz*dz<=r2;}).isEmpty();
 }
 private static void spawnNear(ServerPlayer player) {
  ServerLevel level=player.serverLevel();
  BlockPos pos=findSpawnPosition(player,38,48,18);
  if(pos==null) return;
  PenitenteEntity mob=PenitenteEntities.PENITENTE.get().create(level);
  if(mob==null) return;
  mob.moveTo(pos.getX()+0.5D,pos.getY(),pos.getZ()+0.5D,level.getRandom().nextFloat()*360.0F,0.0F);
  net.minecraftforge.event.ForgeEventFactory.onFinalizeSpawn(mob,level,level.getCurrentDifficultyAt(pos),MobSpawnType.NATURAL,null,null);
  if(level.addFreshEntity(mob)) {
   SPAWN_ZONES.computeIfAbsent(level,k->new HashMap<>()).put(mob.getUUID(),pos);
   level.playSound(null,pos,PenitenteSounds.PENITENTE_SPAWN.get(),SoundSource.HOSTILE,1.8F,0.84F+level.getRandom().nextFloat()*0.12F);
  }
 }
 private static BlockPos findSpawnPosition(ServerPlayer player,int min,int max,int maxY) {
  ServerLevel level=player.serverLevel();
  for(int i=0;i<24;i++) {
   double angle=level.getRandom().nextDouble()*Math.PI*2.0D;
   int radius=min+level.getRandom().nextInt(max-min+1);
   int x=player.blockPosition().getX()+(int)Math.round(Math.cos(angle)*radius);
   int z=player.blockPosition().getZ()+(int)Math.round(Math.sin(angle)*radius);
   int y;
   if(!level.canSeeSky(player.blockPosition())||player.getY()<58.0D) y=player.blockPosition().getY()+level.getRandom().nextInt(maxY*2+1)-maxY;
   else { y=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z); if(Math.abs(y-player.blockPosition().getY())>maxY) continue; }
   BlockPos pos=new BlockPos(x,y,z);
   double ds=pos.distSqr(player.blockPosition());
   if(ds<(double)min*min||ds>(double)(max+2)*(max+2)||level.getMaxLocalRawBrightness(pos)>8) continue;
   if(valid(level,pos)) return pos;
  }
  return null;
 }
 private static boolean valid(ServerLevel level,BlockPos pos) {
  if(!level.isLoaded(pos)||!level.isLoaded(pos.above())||!level.isLoaded(pos.below())) return false;
  BlockState feet=level.getBlockState(pos), head=level.getBlockState(pos.above()), floor=level.getBlockState(pos.below());
  return feet.isAir()&&head.isAir()&&floor.isFaceSturdy(level,pos.below(),Direction.UP)&&!level.getFluidState(pos).isSource()&&!level.getFluidState(pos.above()).isSource();
 }
}
''')
# Copy only Penitente assets and move registry namespace to penitente.
cp_resource(PEN,"assets/colgantes/textures/entity/penitente.png","assets/penitente/textures/entity/penitente.png")
for d in ["penitente_attack","penitente_death","penitente_hurt","penitente_roar","penitente_spawn"]:
    cp_resource(PEN,f"assets/colgantes/sounds/{d}","assets/penitente/sounds/"+d)
sounds=json.loads((RES/"assets/colgantes/sounds.json").read_text())
ps={k:v for k,v in sounds.items() if k.startswith("penitente_")}
for event in ps.values():
    event["subtitle"]=event.get("subtitle","").replace("subtitles.colgantes.","subtitles.penitente.")
    for sound in event.get("sounds",[]): sound["name"]=sound["name"].replace("colgantes:","penitente:")
put(PEN,"src/main/resources/assets/penitente/sounds.json",json.dumps(ps,ensure_ascii=False,indent=2))
lang={
 "es_es.json":{
  "entity.penitente.penitente":"El Penitente",
  "subtitles.penitente.penitente_spawn":"Algo enorme aparece en la niebla",
  "subtitles.penitente.penitente_roar":"El Penitente ruge",
  "subtitles.penitente.penitente_attack":"El Penitente conecta un golpe",
  "subtitles.penitente.penitente_hurt":"El Penitente gruñe de dolor",
  "subtitles.penitente.penitente_death":"El Penitente cae"},
 "en_us.json":{
  "entity.penitente.penitente":"The Penitent",
  "subtitles.penitente.penitente_spawn":"Something huge emerges from the fog",
  "subtitles.penitente.penitente_roar":"The Penitent roars",
  "subtitles.penitente.penitente_attack":"The Penitent strikes",
  "subtitles.penitente.penitente_hurt":"The Penitent groans in pain",
  "subtitles.penitente.penitente_death":"The Penitent falls"}}
for file,data in lang.items(): put(PEN,"src/main/resources/assets/penitente/lang/"+file,json.dumps(data,ensure_ascii=False,indent=2))
cp_resource(PEN,"data/colgantes/loot_tables/entities/penitente.json","data/penitente/loot_tables/entities/penitente.json")
put(PEN,"SEPARACION.md","Mod independiente con ID penitente. El spawn ya no espera a que aparezca un grupo de Colgantes: intenta aparecer desde el día 14200, cada 720 ticks por jugador, en oscuridad, a 38-48 bloques y manteniendo la exclusión de 30 chunks. La IA, tamaño, textura y eventos de sonido son los de la versión 1.5.0.\n")

# Keep the access-transformer file referenced by the original Forge build script.
for proj in [COL, PEN]:
    put(proj, "src/main/resources/META-INF/accesstransformer.cfg",
        "# No access transformers required by this standalone creature module.\\n")
# Fix Colgante event's Forge PlayerEvent import and assert package isolation.
for proj, forbidden in [(COL,["PenitenteEntity","PenitenteSounds","PenitenteEntities","penitente:"]),
                        (PEN,["ColganteEntity","ColgantesMod","ModNetwork","StruggleC2S","colgantes:"])]:
    java="\n".join(p.read_text() for p in (proj/"src/main/java").rglob("*.java"))
    for word in forbidden:
        if word in java: raise SystemExit(f"{proj.name} unexpectedly references {word}")
    sounds=json.loads((proj/"src/main/resources/assets"/proj.name.split("-")[-1]/"sounds.json").read_text())
    print(proj.name,"sources",len(list((proj/"src/main/java").rglob("*.java"))),"sound events",len(sounds))

# Regeneration trigger: standalone creature separation.

# Workflow trigger revision.\n