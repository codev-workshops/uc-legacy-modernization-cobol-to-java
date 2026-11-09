package com.carddemo.batch.cbact01c;

import com.carddemo.batch.cbact01c.AccountExtractJob.Datasets;
import java.nio.file.Path;
import java.util.Map;

/**
 * The scenarios of {@code src/test/cobol/regenerate-golden.sh}: an input and the DDs the oracle run
 * redirects ({@code ORACLE_OUTFILE} and so on), with the file status the run must abend with, or
 * blank when it ends normally.
 */
enum OracleScenario {
  SAMPLE("sample", OracleOutput.SAMPLE_INPUT, Map.of(), ""),
  EDGE("edge", OracleOutput.INPUT.resolve("acctdata-edge.txt"), Map.of(), ""),
  EMPTY("empty", OracleOutput.INPUT.resolve("acctdata-empty.txt"), Map.of(), ""),
  MISSING_INPUT(
      "missing-input",
      Path.of("/dev/null"),
      Map.of("ORACLE_SKIP_LOAD", "1"),
      FileStatus.FILE_NOT_FOUND),
  OUTFILE_FULL(
      "outfile-full",
      OracleOutput.SAMPLE_INPUT,
      Map.of("ORACLE_OUTFILE", "/dev/full"),
      FileStatus.BOUNDARY_VIOLATION),
  ARRYFILE_FULL(
      "arryfile-full",
      OracleOutput.SAMPLE_INPUT,
      Map.of("ORACLE_ARRYFILE", "/dev/full"),
      FileStatus.BOUNDARY_VIOLATION),
  VBRCFILE_FULL(
      "vbrcfile-full",
      OracleOutput.SAMPLE_INPUT,
      Map.of("ORACLE_VBRCFILE", "/dev/full"),
      FileStatus.BOUNDARY_VIOLATION),
  OUTFILE_NO_DIR(
      "outfile-no-dir",
      OracleOutput.SAMPLE_INPUT,
      Map.of("ORACLE_OUTFILE", "/nonexistent-cbact01c/OUTFILE"),
      FileStatus.PERMANENT_ERROR);

  final String goldenName;
  final Path input;
  final Map<String, String> oracleEnv;
  final String abendStatus;

  OracleScenario(String goldenName, Path input, Map<String, String> oracleEnv, String abendStatus) {
    this.goldenName = goldenName;
    this.input = input;
    this.oracleEnv = oracleEnv;
    this.abendStatus = abendStatus;
  }

  boolean abends() {
    return !abendStatus.isEmpty();
  }

  /** The DDs of the Java run: outputs in {@code workDir} unless the scenario redirects them. */
  Datasets datasets(Path workDir) {
    Path acctFile = oracleEnv.containsKey("ORACLE_SKIP_LOAD") ? workDir.resolve("no-ksds") : input;
    return new Datasets(
        acctFile,
        dd("ORACLE_OUTFILE", workDir.resolve("OUTFILE")),
        dd("ORACLE_ARRYFILE", workDir.resolve("ARRYFILE")),
        dd("ORACLE_VBRCFILE", workDir.resolve("VBRCFILE")));
  }

  private Path dd(String variable, Path otherwise) {
    String path = oracleEnv.get(variable);
    return path == null ? otherwise : Path.of(path);
  }
}
