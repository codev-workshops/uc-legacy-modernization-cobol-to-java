package com.carddemo.batch.cbact01c;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Iterator;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The account KSDS ({@code ACCTFILE}, {@code RECORD KEY IS FD-ACCT-ID}) as an ordered map from key
 * to record.
 *
 * <p>The Java version reads an ASCII unload of the KSDS: one 300-byte record per line, as in {@code
 * app/data/ASCII/acctdata.txt}. Lines may be in any order; like a KSDS, the records are returned in
 * ascending {@code ACCT-ID} order. Short lines are padded with spaces. Keys compare as strings,
 * which for the all-digit {@code PIC 9(11)} key is the same order in ASCII and EBCDIC.
 */
public final class AccountFile implements AccountInput {

  private final NavigableMap<String, String> byKey;
  private final Iterator<String> cursor;

  private AccountFile(NavigableMap<String, String> byKey) {
    this.byKey = Collections.unmodifiableNavigableMap(byKey);
    this.cursor = this.byKey.values().iterator();
  }

  /**
   * Loads an account unload ({@code OPEN INPUT}).
   *
   * @param path the unload file
   * @return the file, positioned before the lowest key
   * @throws IOException if the file cannot be read
   * @throws InvalidAccountFileException if a record is too long or a key is duplicated
   */
  public static AccountFile open(Path path) throws IOException {
    NavigableMap<String, String> byKey = new TreeMap<>();
    int lineNumber = 0;
    for (String line : Files.readAllLines(path, StandardCharsets.ISO_8859_1)) {
      lineNumber++;
      if (line.length() > Account.RECORD_LENGTH) {
        throw new InvalidAccountFileException(
            "line " + lineNumber + " is " + line.length() + " bytes, the KSDS LRECL is 300");
      }
      String record = Alphanumeric.fit(line, Account.RECORD_LENGTH);
      String key = record.substring(0, Account.KEY_LENGTH);
      if (byKey.putIfAbsent(key, record) != null) {
        throw new InvalidAccountFileException("line " + lineNumber + " duplicates key " + key);
      }
    }
    return new AccountFile(byKey);
  }

  /** Returns the number of records. */
  public int size() {
    return byKey.size();
  }

  @Override
  public ReadResult readNext() {
    return cursor.hasNext() ? new ReadResult.Found(cursor.next()) : new ReadResult.EndOfFile();
  }

  /**
   * Keyed read ({@code READ ... KEY IS FD-ACCT-ID}). CBACT01C only reads sequentially, so it never
   * sees status {@code 23}; the lookup is part of the KSDS abstraction for the sibling programs.
   *
   * @param key the 11-digit {@code ACCT-ID}
   * @return the record, or empty for status {@code 23} ({@code INVALID KEY})
   */
  public Optional<String> read(String key) {
    return Optional.ofNullable(byKey.get(key));
  }

  /** Nothing to release: the unload is read completely at open. */
  @Override
  public void close() {}

  /** The unload cannot be a KSDS image: a record is longer than 300 bytes or a key repeats. */
  public static final class InvalidAccountFileException extends IOException {

    private static final long serialVersionUID = 1L;

    InvalidAccountFileException(String message) {
      super(message);
    }
  }
}
