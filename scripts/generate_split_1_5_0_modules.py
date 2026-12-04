# Generator for stand-alone modules extracted from Los Colgantes 1.5.0.
#!/usr/bin/env python3
from __future__ import annotations
import json, pathlib, re, shutil, zipfile

ROOT = pathlib.Path.cwd()
ARCHIVE = ROOT / "Los_Colgantes_1.5.0_onda_invernal_source (2).zip"
OUT = ROOT / "split-modules"
RELEASE = ROOT / "release"
if not ARCHIVE.is_file():
    raise SystemExit("Missing original source archive: " + ARCHIVE.name)
if OUT.exists(): shutil.rmtree(OUT)
OUT.mkdir(parents=True)
TMP = ROOT / ".split-source"
if TMP.exists(): shutil.rmtree(TMP)
TMP.mkdir()
with zipfile.ZipFile(ARCHIVE) as z:
    z.extractall(TMP)
builds = list(TMP.rglob("build.gradle"))
if len(builds) != 1: raise SystemExit("Expected one source build.gradle, found " + str(len(builds)))
SOURCE = builds[0].parent
JAVA = SOURCE / "src/main/java"
RES = SOURCE / "src/main/resources"

def read_java(rel):
    p = JAVA / rel
    if not p.is_file(): raise SystemExit("Missing source file: " + str(p))
    return p.read_text(encoding="utf-8")

def write_text(base, rel, content):
    p = base / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(content, encoding="utf-8")

def copy_rel(base, rel):
    src = RES / rel
    if not src.exists(): raise SystemExit("Missing resource path: " + str(src))
    dst = base / "src/main/resources" / rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    if src.is_dir(): shutil.copytree(src, dst, dirs_exist_ok=True)
    else: shutil.copy2(src, dst)

BUILD_GRADLE = r'''plugins {
    id 'eclipse'
    id 'idea'
    id 'maven-publish'
    id 'net.minecraftforge.gradle' version '[6.0,6.2)'
}
version = mod_version
group = mod_group_id
base { archivesName = mod_id }
java.toolchain.languageVersion = JavaLanguageVersion.of(17)
minecraft {
    mappings channel: mapping_channel, version: mapping_version
    if (file('src/main/resources/META-INF/accesstransformer.cfg').exists()) {
        accessTransformer = file('src/main/resources/META-INF/accesstransformer.cfg')
    }
    copyIdeResources = true
    runs {
        configureEach {
            workingDirectory project.file('run')
            property 'forge.logging.markers', 'REGISTRIES'
            property 'forge.logging.console.level', 'info'
            mods {
                @MODID@ { source sourceSets.main }
            }
        }
        client { }
        server { args '--nogui' }
    }
}
repositories { }
dependencies {
    minecraft "net.minecraftforge:forge:" + minecraft_version + "-" + forge_version
}
jar {
    manifest {
        attributes([
            'Specification-Title': mod_id,
            'Specification-Vendor': mod_authors,
            'Specification-Version': '1',
            'Implementation-Title': project.name,
            'Implementation-Version': project.jar.archiveVersion,
            'Implementation-Vendor': mod_authors
        ])
    }
    finalizedBy 'reobfJar'
}
publishing {
    publications { register('mavenJava', MavenPublication) { artifact jar } }
    repositories { maven { url "file://" + project.projectDir + "/repo" } }
}
'''

BUILD_BAT = r'''@echo off
setlocal
cd /d "%~dp0"
echo ==============================================
echo   @MODNAME@ - Minecraft 1.20.1 / Forge 47.4.28
echo   JDK 17 / Gradle 8.8
echo ==============================================
where java >nul 2>nul
if errorlevel 1 (echo ERROR: Instala JDK 17 de 64 bits.& pause & exit /b 1)
where javac >nul 2>nul
if errorlevel 1 (echo ERROR: Necesitas un JDK 17, no solo Java Runtime.& pause & exit /b 1)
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

def create_project(folder, modid, modname, group, description, files, resources=(), extras=None):
    p = OUT / folder
    p.mkdir(parents=True)
    build = BUILD_GRADLE.replace("@MODID@", modid)
    bat = BUILD_BAT.replace("@MODNAME@", modname)
    write_text(p, "build.gradle", build)
    write_text(p, "settings.gradle", "pluginManagement { repositories { gradlePluginPortal(); maven { url = 'https://maven.minecraftforge.net/' } } }\nrootProject.name = '" + modid + "'\n")
    props = (
        "org.gradle.jvmargs=-Xmx3G\norg.gradle.daemon=false\n"
        "minecraft_version=1.20.1\nminecraft_version_range=[1.20.1,1.21)\n"
        "forge_version=47.4.28\nforge_version_range=[47.4.28,)\nloader_version_range=[47,)\n"
        "mapping_channel=official\nmapping_version=1.20.1\n"
        "mod_id=" + modid + "\nmod_name=" + modname + "\nmod_license=MIT\n"
        "mod_version=1.5.0\nmod_group_id=com.tadeovera." + group + "\n"
        "mod_authors=TadeoVera\nmod_description=" + description.replace("\n", " ").replace("=", ":") + "\n"
    )
    write_text(p, "gradle.properties", props)
    write_text(p, "build.bat", bat)
    write_text(p, ".gitignore", ".gradle/\nbuild/\nrun/\nrepo/\n.tools/\ncompilacion.log\n.idea/\n*.iml\n")
    write_text(p, "src/main/resources/META-INF/mods.toml",
        'modLoader="javafml"\nloaderVersion="[47,)"\nlicense="MIT"\n\n[[mods]]\nmodId="' + modid + '"\nversion="1.5.0"\ndisplayName="' + modname + '"\nauthors="TadeoVera"\ndescription=\'\'\'' + description + '\'\'\'\n\n'
        '[[dependencies.' + modid + ']]\nmodId="forge"\nmandatory=true\nversionRange="[47.4.28,)"\nordering="NONE"\nside="BOTH"\n\n'
        '[[dependencies.' + modid + ']]\nmodId="minecraft"\nmandatory=true\nversionRange="[1.20.1,1.21)"\nordering="NONE"\nside="BOTH"\n')
    write_text(p, "src/main/resources/pack.mcmeta", '{"pack":{"description":"' + modname + '","pack_format":15}}\n')
    write_text(p, "README.md",
        "# " + modname + " — módulo independiente de Los Colgantes 1.5.0\n\n" + description + "\n\n"
        "Entorno bloqueado: Minecraft 1.20.1, Forge 47.4.28, JDK 17 de 64 bits, Gradle 8.8, "
        "ForgeGradle [6.0,6.2), mappings official 1.20.1.\n\n"
        "En Windows instalá JDK 17 y ejecutá build.bat. El JAR aparece en build/libs/. "
        "No requiere los demás módulos.\n")
    write_text(p, "UPSTREAM_ORIGIN.txt", "Extraído de Los Colgantes 1.5.0; no es un módulo de versiones anteriores.\n")
    for rel, content in files.items(): write_text(p, "src/main/java/" + rel, content)
    for rel in resources: copy_rel(p, rel)
    if extras:
        for rel, content in extras.items(): write_text(p, rel, content)
    return p

# 1. Reticle: no direct class dependency on the shoulder-camera module.
crosshair = read_java("com/santy/colgantes/client/ClientAimCrosshair.java")
crosshair = crosshair.replace("com.santy.colgantes.ColgantesMod", "com.tadeovera.aimreticle.AimReticleMod")
crosshair = crosshair.replace("ColgantesMod.MODID", "AimReticleMod.MODID")
crosshair = crosshair.replace("|| !ClientCameraEvents.isCinematicEnabled()\n                ", "")
crosshair = crosshair.replace("ClientCameraEvents.getCurrentFov()", "currentFov")
crosshair = crosshair.replace(
    "    private static final float MAX_FOV = 150.0F;\n",
    "    private static final float MAX_FOV = 150.0F;\n    private static double currentFov = 70.0D;\n")
crosshair = crosshair.replace(
    "    private ClientAimCrosshair() { }\n",
    "    private ClientAimCrosshair() { }\n\n"
    "    @SubscribeEvent\n"
    "    public static void onComputeFov(net.minecraftforge.client.event.ViewportEvent.ComputeFov event) {\n"
    "        currentFov = event.getFOV();\n"
    "    }\n")
if "ClientCameraEvents" in crosshair: raise SystemExit("Crosshair still coupled to camera class.")
create_project("01-reticula", "aimreticle", "Reticula de Apuntado", "aimreticle",
    "Retícula minimalista de cuatro brazos que proyecta el punto real de apuntado del jugador cuando está en tercera persona.",
    {
        "com/tadeovera/aimreticle/AimReticleMod.java":
            "package com.tadeovera.aimreticle;\nimport net.minecraftforge.fml.common.Mod;\n"
            "@Mod(AimReticleMod.MODID) public final class AimReticleMod {\n"
            "public static final String MODID=\"aimreticle\"; public AimReticleMod() { }\n}\n",
        "com/tadeovera/aimreticle/client/ClientAimCrosshair.java": crosshair.replace(
            "package com.santy.colgantes.client;", "package com.tadeovera.aimreticle.client;")
    })

# 2. Shoulder camera: standalone and no FOV accessor shared with the reticle.
cam = read_java("com/santy/colgantes/client/ClientCameraEvents.java")
cam = cam.replace("com.santy.colgantes.ColgantesMod", "com.tadeovera.shouldercamera.ShoulderCameraMod")
cam = cam.replace("ColgantesMod.MODID", "ShoulderCameraMod.MODID")
cam = cam.replace("    private static double currentFov = 70.0D;\n", "")
cam = re.sub(r"\n    public static double getCurrentFov\(\) \{\n        return currentFov;\n    \}\n", "\n", cam)
cam = re.sub(r"\n    @SubscribeEvent\n    public static void onComputeFov\(ViewportEvent\.ComputeFov event\) \{\n        currentFov = event\.getFOV\(\);\n    \}\n", "\n", cam)
key = read_java("com/santy/colgantes/client/ClientCameraKey.java")
key = key.replace("com.santy.colgantes.ColgantesMod", "com.tadeovera.shouldercamera.ShoulderCameraMod")
key = key.replace("ColgantesMod.MODID", "ShoulderCameraMod.MODID").replace("key.colgantes.toggle_camera", "key.shouldercamera.toggle_camera")
create_project("02-camara-hombro", "shouldercamera", "Camara de Hombro", "shouldercamera",
    "Camara de tercera persona al hombro, acercamiento al correr, balanceo suave y ajuste ante paredes. Tecla V para alternar con primera persona.",
    {
        "com/tadeovera/shouldercamera/ShoulderCameraMod.java":
            "package com.tadeovera.shouldercamera;\nimport net.minecraftforge.fml.common.Mod;\n"
            "@Mod(ShoulderCameraMod.MODID) public final class ShoulderCameraMod {\n"
            "public static final String MODID=\"shouldercamera\"; public ShoulderCameraMod() { }\n}\n",
        "com/tadeovera/shouldercamera/client/ClientCameraEvents.java": cam.replace(
            "package com.santy.colgantes.client;", "package com.tadeovera.shouldercamera.client;"),
        "com/tadeovera/shouldercamera/client/ClientCameraKey.java": key.replace(
            "package com.santy.colgantes.client;", "package com.tadeovera.shouldercamera.client;"),
    }, ["META-INF/accesstransformer.cfg"], {
        "src/main/resources/assets/shouldercamera/lang/en_us.json":
            json.dumps({"key.shouldercamera.toggle_camera":"Toggle shoulder camera"}, indent=2) + "\n",
        "src/main/resources/assets/shouldercamera/lang/es_es.json":
            json.dumps({"key.shouldercamera.toggle_camera":"Alternar camara de hombro"}, indent=2) + "\n"
    })

# 3. Fog and darkness. The struggle packet was an unrelated creature mechanic.
fog = read_java("com/santy/colgantes/client/ClientEffects.java")
fog = fog.replace("com.santy.colgantes.ColgantesMod", "com.tadeovera.winterfog.WinterFogMod")
fog = fog.replace("ColgantesMod.MODID", "WinterFogMod.MODID")
for line in [
    "import com.santy.colgantes.network.ModNetwork;\n",
    "import com.santy.colgantes.network.StruggleC2S;\n",
    "import net.minecraft.ChatFormatting;\n",
    "import net.minecraftforge.client.event.InputEvent;\n",
    "import org.lwjgl.glfw.GLFW;\n"]:
    fog = fog.replace(line, "")
fog = re.sub(r"\n    @SubscribeEvent\n    public static void onMouseClick\(InputEvent\.MouseButton\.Pre event\) \{.*?\n    \}\n", "\n", fog, flags=re.S)
if "ModNetwork" in fog or "StruggleC2S" in fog: raise SystemExit("Fog still references creature struggle networking.")
fog = fog.replace("package com.santy.colgantes.client;", "package com.tadeovera.winterfog.client;")
create_project("03-niebla-oscurecimiento", "winterfog", "Niebla y Oscurecimiento Invernal", "winterfog",
    "Niebla exterior azul carbon y gamma ambiental baja durante la noche y en cuevas sin luz; restaura el gamma original al volver la claridad.",
    {
        "com/tadeovera/winterfog/WinterFogMod.java":
            "package com.tadeovera.winterfog;\nimport net.minecraftforge.fml.common.Mod;\n"
            "@Mod(WinterFogMod.MODID) public final class WinterFogMod {\n"
            "public static final String MODID=\"winterfog\"; public WinterFogMod() { }\n}\n",
        "com/tadeovera/winterfog/client/ClientEffects.java": fog
    })

# 4. Winter terrain wave: self-contained in original 1.5.0.
terrain = read_java("com/santy/colgantes/util/FrozenWorldTransition.java")
terrain = terrain.replace("com.santy.colgantes.ColgantesMod", "com.tadeovera.winterwave.WinterWaveMod")
terrain = terrain.replace("ColgantesMod.MODID", "WinterWaveMod.MODID")
terrain = terrain.replace("package com.santy.colgantes.util;", "package com.tadeovera.winterwave.util;")
create_project("04-onda-invernal-terreno", "winterwave", "Onda Invernal del Terreno", "winterwave",
    "Onda radial nocturna de terreno: nieve continua en superficies aptas, agua congelada, suelo y vegetacion oscurecidos y restauracion gradual al amanecer.",
    {
        "com/tadeovera/winterwave/WinterWaveMod.java":
            "package com.tadeovera.winterwave;\nimport net.minecraftforge.fml.common.Mod;\n"
            "@Mod(WinterWaveMod.MODID) public final class WinterWaveMod {\n"
            "public static final String MODID=\"winterwave\"; public WinterWaveMod() { }\n}\n",
        "com/tadeovera/winterwave/util/FrozenWorldTransition.java": terrain
    })

# 5. The two creature species remain a single independent subsystem because
# the original 1.5.0 spawn director couples their natural appearances.
creature_paths = [
    "com/santy/colgantes/ColgantesMod.java",
    "com/santy/colgantes/client/ClientModEvents.java",
    "com/santy/colgantes/client/ColganteModel.java",
    "com/santy/colgantes/client/ColganteRenderer.java",
    "com/santy/colgantes/client/PenitenteModel.java",
    "com/santy/colgantes/client/PenitenteRenderer.java",
    "com/santy/colgantes/entity/ColganteEntity.java",
    "com/santy/colgantes/entity/PenitenteEntity.java",
    "com/santy/colgantes/network/ModNetwork.java",
    "com/santy/colgantes/network/StruggleC2S.java",
    "com/santy/colgantes/registry/ModEntities.java",
    "com/santy/colgantes/registry/ModSounds.java",
    "com/santy/colgantes/util/PlayerEvents.java",
    "com/santy/colgantes/util/WorldEvents.java",
]
creatures = {p: read_java(p) for p in creature_paths}
creatures["com/santy/colgantes/client/ClientStruggleInput.java"] = '''package com.santy.colgantes.client;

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
'''
create_project("05-criaturas-colgante-y-penitente", "colgantes", "Los Colgantes - Criaturas Nocturnas", "colgantes",
    "Sistema original de criaturas 1.5.0: Colgantes y Penitente, IA, modelos, texturas, sonidos, aparicion nocturna, adhesion al jugador y forcejeo.",
    creatures, ["assets/colgantes", "data/colgantes"], {
        "src/main/resources/META-INF/accesstransformer.cfg":
            "# No camera access transformer is needed by the standalone creature module.\n"
    })

INDEX = """# Los Colgantes 1.5.0 — módulos separados

Origen: archivo fuente original Los Colgantes 1.5.0, onda invernal.
Entorno: Minecraft 1.20.1, Forge 47.4.28, JDK 17, Gradle 8.8 y mappings official 1.20.1.
ForgeGradle conserva el rango original [6.0,6.2).

## Módulos
1. 01-reticula — retícula y proyección del apuntado real.
2. 02-camara-hombro — cámara tercera persona, tecla V, acercamiento al correr, balanceo y colisiones.
3. 03-niebla-oscurecimiento — niebla azul carbón y gamma nocturna.
4. 04-onda-invernal-terreno — onda radial de transformación del terreno y restauración al amanecer.
5. 05-criaturas-colgante-y-penitente — ambos mobs, IA, modelos, texturas, sonidos, aparición nocturna y forcejeo.

Las criaturas se mantienen juntas porque el spawner original de 1.5.0 crea grupos de Colgantes y puede invocar al Penitente dentro del mismo ciclo; también comparten registro y eventos de sonido. Separarlos alteraría el comportamiento de aparición de la versión original.

## Pruebas
Instalá un solo JAR por vez en .minecraft/mods para probar cada función. Para probar la experiencia combinada, instalá los cinco JAR. Quitá antes el JAR monolítico colgantes-1.5.0.jar para evitar duplicar el modid colgantes.

## Integración futura
No se deben anidar JAR dentro de otro JAR. La versión maestra se construirá unificando las fuentes en un único proyecto Forge y conservando cada función en su propio paquete. Cada módulo deberá exponer puntos de extensión/interfaz para interacción con los demás, sin dependencia directa entre features. Se conservarán identificadores únicos y un único punto de entrada @Mod.
"""
write_text(OUT, "MODULOS.md", INDEX)

if RELEASE.exists(): shutil.rmtree(RELEASE)
(RELEASE / "sources").mkdir(parents=True)
(RELEASE / "jars").mkdir(parents=True)
source_zip = RELEASE / "sources" / "Los_Colgantes_1.5.0_MODULOS_FUENTE.zip"
with zipfile.ZipFile(source_zip, "w", zipfile.ZIP_DEFLATED) as z:
    z.write(OUT / "MODULOS.md", "MODULOS.md")
    for p in sorted(OUT.rglob("*")):
        if not p.is_file(): continue
        if any(x in {".gradle", "build", "run", ".tools"} for x in p.parts): continue
        z.write(p, str(p.relative_to(ROOT)))

print("Generated modules:")
for p in sorted(x for x in OUT.iterdir() if x.is_dir()):
    n_java = len(list((p / "src/main/java").rglob("*.java")))
    n_res = len([x for x in (p / "src/main/resources").rglob("*") if x.is_file()])
    print(p.name, n_java, "Java files,", n_res, "resources")
print("Source bundle:", source_zip)

# CI trigger for separate Colgantes and Penitente outputs.
