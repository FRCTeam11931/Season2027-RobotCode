package frc.robot;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pathplanner.lib.commands.PathPlannerAuto;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.path.PathPlannerPath;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/**
 * PATHPLANNER FILE CHECKS: makes sure every path and auto in src/main/deploy/pathplanner loads.
 *
 * <p>This catches a broken auto before it reaches the robot: a path file that was renamed or
 * deleted while an auto still uses it, a hand-edited file with a typo, or a file saved by a newer
 * PathPlanner app than the robot code's PathPlannerLib.
 *
 * <p>Each path and each auto shows up as its own test, named after the file.
 */
class PathPlannerFilesTest {
  private static final Path PATHPLANNER_DIR = Path.of("src", "main", "deploy", "pathplanner");
  private static final Path PATHS_DIR = PATHPLANNER_DIR.resolve("paths");
  private static final Path AUTOS_DIR = PATHPLANNER_DIR.resolve("autos");

  private static final ObjectMapper JSON = new ObjectMapper();

  /**
   * Without a valid settings.json, PathPlanner is never configured and the robot silently has
   * NO autos (the chooser only shows "None").
   */
  @Test
  void robotConfigLoads() {
    assertTrue(
        Files.exists(PATHPLANNER_DIR.resolve("settings.json")),
        "pathplanner/settings.json is missing: open the PathPlanner app, Settings -> Robot Config");
    RobotConfig config =
        assertDoesNotThrow(
            RobotConfig::fromGUISettings,
            "pathplanner/settings.json could not be read by PathPlannerLib");
    assertTrue(config.isHolonomic, "settings.json must be in holonomic (swerve) mode");
    assertEquals(4, config.numModules, "settings.json should describe 4 swerve modules");
  }

  @TestFactory
  Stream<DynamicTest> everyPathLoads() throws IOException {
    return filesEndingWith(PATHS_DIR, ".path").stream()
        .map(
            name ->
                DynamicTest.dynamicTest(
                    "path: " + name,
                    () -> {
                      PathPlannerPath path =
                          assertDoesNotThrow(
                              () -> PathPlannerPath.fromPathFile(name),
                              "PathPlanner could not load paths/" + name + ".path");
                      assertFalse(
                          path.getAllPathPoints().isEmpty(),
                          "paths/" + name + ".path has no points");
                    }));
  }

  @TestFactory
  Stream<DynamicTest> everyAutoLoadsWithAllItsPaths() throws IOException {
    return filesEndingWith(AUTOS_DIR, ".auto").stream()
        .map(
            name ->
                DynamicTest.dynamicTest(
                    "auto: " + name,
                    () -> {
                      JsonNode auto = JSON.readTree(AUTOS_DIR.resolve(name + ".auto").toFile());

                      // Every path the auto follows must exist as a .path file.
                      for (String pathName : findValues(auto, "path", "pathName")) {
                        assertTrue(
                            Files.exists(PATHS_DIR.resolve(pathName + ".path")),
                            "Auto \"" + name + "\" uses path \"" + pathName
                                + "\", but paths/" + pathName + ".path does not exist");
                      }

                      // And PathPlannerLib itself must be able to read the auto.
                      assertDoesNotThrow(
                          () -> PathPlannerAuto.getPathGroupFromAutoFile(name),
                          "PathPlanner could not load autos/" + name + ".auto");
                    }));
  }

  // ---------------- helpers ----------------

  /** File names (without the extension) in a folder; an empty list if the folder is missing. */
  private static List<String> filesEndingWith(Path dir, String extension) throws IOException {
    if (!Files.isDirectory(dir)) {
      return List.of();
    }
    try (Stream<Path> files = Files.list(dir)) {
      return files
          .map(Path::getFileName)
          .map(Path::toString)
          .filter(f -> f.endsWith(extension))
          .map(f -> f.substring(0, f.length() - extension.length()))
          .sorted()
          .toList();
    }
  }

  /**
   * Finds every command of the given type ("path", "named", ...) anywhere in an auto, including
   * inside sequential/parallel groups, and returns its {@code field} value.
   */
  static List<String> findValues(JsonNode node, String commandType, String field) {
    List<String> out = new ArrayList<>();
    collect(node, commandType, field, out);
    return out;
  }

  private static void collect(JsonNode node, String type, String field, List<String> out) {
    if (node == null) {
      return;
    }
    if (node.isObject()) {
      if (type.equals(node.path("type").asText())) {
        String value = node.path("data").path(field).asText(null);
        if (value != null) {
          out.add(value);
        }
      }
      node.elements().forEachRemaining(child -> collect(child, type, field, out));
    } else if (node.isArray()) {
      node.elements().forEachRemaining(child -> collect(child, type, field, out));
    }
  }

  /** Every .auto file in the deploy folder (used by RobotStartupTest for named commands). */
  static List<File> autoFiles() throws IOException {
    List<File> files = new ArrayList<>();
    for (String name : filesEndingWith(AUTOS_DIR, ".auto")) {
      files.add(AUTOS_DIR.resolve(name + ".auto").toFile());
    }
    return files;
  }

  /** Names of every "named command" used by any auto. */
  static List<String> namedCommandsUsedByAutos() throws IOException {
    List<String> names = new ArrayList<>();
    for (File file : autoFiles()) {
      names.addAll(findValues(JSON.readTree(file), "named", "name"));
    }
    return names;
  }
}
