package com.carddemo.batch.cbact01c;

/**
 * Outcome of a sequential {@code READ} of {@code ACCTFILE}, replacing the {@code ACCTFILE-STATUS}
 * checks of paragraph {@code 1000-ACCTFILE-GET-NEXT}.
 */
public sealed interface ReadResult
    permits ReadResult.Found, ReadResult.EndOfFile, ReadResult.Failed {

  /** Returns the two-character file status the COBOL program would see. */
  String status();

  /**
   * Status {@code 00}: the next record in key order.
   *
   * @param record the 300-byte {@code ACCOUNT-RECORD}
   */
  record Found(String record) implements ReadResult {
    @Override
    public String status() {
      return FileStatus.OK;
    }
  }

  /** Status {@code 10}: no more records. */
  record EndOfFile() implements ReadResult {
    @Override
    public String status() {
      return FileStatus.END_OF_FILE;
    }
  }

  /**
   * Any other status: the read failed.
   *
   * @param status the file status
   */
  record Failed(String status) implements ReadResult {}
}
