package com.carddemo.batch.cbact01c;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FileStatusTest {

  @ParameterizedTest
  @CsvSource({"35, 0035", "00, 0000", "10, 0010", "9A, 9065"})
  void formatsLike9910DisplayIoStatus(String status, String expected) {
    assertEquals(expected, FileStatus.format(status));
  }

  @Test
  void nonNumericSecondByteIsShownAsItsBinaryValue() {
    assertEquals("9032", FileStatus.format("9 "));
  }

  @Test
  void diskFullIsStatus34() {
    assertEquals(
        FileStatus.BOUNDARY_VIOLATION,
        FileStatus.forOutput(new IOException("No space left on device")));
  }

  @Test
  void otherWriteFailuresAreStatus30() {
    assertEquals(FileStatus.PERMANENT_ERROR, FileStatus.forOutput(new IOException("I/O error")));
  }

  @Test
  void missingInputIsStatus35() {
    assertEquals(
        FileStatus.FILE_NOT_FOUND, FileStatus.forInputOpen(new NoSuchFileException("ACCTFILE")));
  }

  @Test
  void failedReadKeepsItsStatus() {
    assertEquals("30", new ReadResult.Failed("30").status());
  }
}
