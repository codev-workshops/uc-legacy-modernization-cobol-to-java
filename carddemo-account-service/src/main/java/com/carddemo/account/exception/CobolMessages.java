package com.carddemo.account.exception;

/**
 * COBOL WS-INFO-MSG and WS-RETURN-MSG literals from COACTVWC.cbl and COACTUPC.cbl.
 */
public final class CobolMessages {

    private CobolMessages() {
    }

    // COACTVWC WS-INFO-MSG
    public static final String VIEW_PROMPT_FOR_INPUT = "Enter or update id of account to display";
    public static final String VIEW_INFORM_OUTPUT = "Displaying details of given Account";

    // COACTUPC WS-INFO-MSG
    public static final String UPDATE_FOUND_ACCOUNT_DATA = "Details of selected account shown above";
    public static final String UPDATE_PROMPT_FOR_SEARCH_KEYS = "Enter or update id of account to update";
    public static final String UPDATE_PROMPT_FOR_CHANGES = "Update account details presented above.";
    public static final String UPDATE_PROMPT_FOR_CONFIRMATION = "Changes validated.Press F5 to save";
    public static final String UPDATE_CONFIRM_SUCCESS = "Changes committed to database";
    public static final String UPDATE_INFORM_FAILURE = "Changes unsuccessful. Please try again";

    // Shared / COACTVWC / COACTUPC WS-RETURN-MSG
    public static final String ACCT_NOT_PROVIDED = "Account number not provided";
    public static final String ACCT_NOT_VALID_11_DIGITS = "Account number must be a non zero 11 digit number";
    public static final String DID_NOT_FIND_ACCT_IN_CARDXREF = "Did not find this account in account card xref file";
    public static final String DID_NOT_FIND_ACCT_IN_ACCTDAT = "Did not find this account in account master file";
    public static final String DID_NOT_FIND_CUST_IN_CUSTDAT = "Did not find associated customer in master file";
    public static final String NO_CHANGES_DETECTED = "No change detected with respect to values fetched.";
    public static final String INVALID_ZIP_FOR_STATE = "Invalid zip code for state";
}
