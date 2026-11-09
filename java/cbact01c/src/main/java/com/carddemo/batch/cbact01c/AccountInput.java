package com.carddemo.batch.cbact01c;

import java.io.Closeable;

/** {@code ACCTFILE} opened for sequential input ({@code ACCESS MODE IS SEQUENTIAL}). */
public interface AccountInput extends Closeable {

  /**
   * The next record in ascending key order ({@code READ ACCTFILE-FILE}).
   *
   * @return the record, end of file, or a failure status
   */
  ReadResult readNext();
}
