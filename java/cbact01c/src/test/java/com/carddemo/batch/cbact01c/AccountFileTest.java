package com.carddemo.batch.cbact01c;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** File-status semantics of the {@code ACCTFILE} KSDS: {@code 00}, {@code 10} and {@code 23}. */
class AccountFileTest {

  private static AccountFile open(Path dir, String... keys) throws IOException {
    Path input = dir.resolve("acct.txt");
    Files.write(input, List.of(keys), StandardCharsets.ISO_8859_1);
    return AccountFile.open(input);
  }

  @Test
  void sequentialReadsReturnStatus00InKeyOrderThen10(@TempDir Path dir) throws IOException {
    AccountFile file = open(dir, "00000000002", "00000000001");
    ReadResult first = file.readNext();
    ReadResult second = file.readNext();
    ReadResult third = file.readNext();
    assertAll(
        () -> assertEquals(FileStatus.OK, first.status()),
        () -> assertTrue(((ReadResult.Found) first).record().startsWith("00000000001")),
        () -> assertEquals(Account.RECORD_LENGTH, ((ReadResult.Found) first).record().length()),
        () -> assertTrue(((ReadResult.Found) second).record().startsWith("00000000002")),
        () -> assertInstanceOf(ReadResult.EndOfFile.class, third),
        () -> assertEquals(FileStatus.END_OF_FILE, third.status()));
  }

  @Test
  void emptyFileIsImmediatelyAtEndOfFile(@TempDir Path dir) throws IOException {
    AccountFile file = open(dir);
    assertEquals(FileStatus.END_OF_FILE, file.readNext().status());
  }

  @Test
  void endOfFileRepeats(@TempDir Path dir) throws IOException {
    AccountFile file = open(dir, "00000000001");
    file.readNext();
    assertAll(
        () -> assertInstanceOf(ReadResult.EndOfFile.class, file.readNext()),
        () -> assertInstanceOf(ReadResult.EndOfFile.class, file.readNext()));
  }

  @Test
  void keyedReadFindsARecord(@TempDir Path dir) throws IOException {
    AccountFile file = open(dir, "00000000001", "00000000002");
    assertTrue(file.read("00000000002").orElseThrow().startsWith("00000000002"));
  }

  @Test
  void keyedReadOfAMissingKeyIsStatus23(@TempDir Path dir) throws IOException {
    AccountFile file = open(dir, "00000000001");
    assertTrue(file.read("00000000099").isEmpty());
  }
}
