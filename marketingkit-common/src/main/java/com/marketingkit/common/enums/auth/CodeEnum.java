package com.marketingkit.common.enums.auth;

public enum CodeEnum {
    SUCC("000000", "Success"),
    FAILURE("100001", "Failure"),
    ERROR("100002", "Internal error"),
    PARAM_ERROR("100003", "Parameter error"),
    CHECK_CODE_ERROR("100005", "Verification code error"),
    NAME_PWD_ERROR("100006", "Username or password error"),
    NOT_FOUND_ACCOUNT("100007", "Account does not exist"),
    USER_INVALID_SESSION_ERROR("100013", "Session expired"),
    USER_NOTRESOURCES_ERROR("100014", "Access permission restricted, access denied!"),
    ALREADY_USED("100015", "Currently in use, cannot be deleted"),
    SERVICE_ERROR("100000", "Server is temporarily unavailable, please try again later!"),
    REPEAT("103004", "Account already exists!!"),
    NAME_REPEAT("103005", "Name already exists!!"),
    PERMISSION_DENIED("103006", "Insufficient permissions..."),
    ILLEGAL_PARAM("103007", "Invalid parameter!"),
    MIN_PARAM_ERROR("100033", "Required key value missing"),
    DELETE_ZERO_RULETYPE("100015", "Delete rule set is 0"),
    PASSWD_ERROR("100004", "Password error"),
    CONFIRM_PASSWORD_ERROR("100006", "Confirm password error"),
    codeT_FOUND_ACCOUNT("100007", "Account does not exist"),
    IS_INVALID_ACCOUNT("100008", "This user has been locked, please contact administrator to unlock"),
    IS_FIRST_LOGIN("100009", "First login"),
    LOGIN_PASSWD_ERR_MORE_THEN_COUNT("100010", "Login password error entered more than five times"),
    INVALID_IP_ADDRESS("100011", "IP login restricted"),
    ERROR_FILE("100015", "File format error"),
    ERROR_FILE_UPLOAD_SYSTEM("100016", "Upload failed, file system exception, please contact customer service"),
    OCCUPIED("103000", "This apiCode has already created an administrator"),
    NOT_PRODUCT("103001", "No business product selected for activation!"),
    UCCOMPAY_ERROR("103002", "Failed to insert company information!"),
    UCCOMPAY_EXIST("103003", "This company already exists!"),
    CREATE_NOT_APICODE("103005", "Failed to get ApiCode corresponding to company"),
    CREATE_NOT_USERNAME("103006", "Failed to get company name"),
    NOT_USER_DATA_BY_APICODE("103007", "Failed to get user information for this apiCode"),
    USER_TYPE_ERROE("103008", "Merchant type is not administrator"),
    NOT_RULES("103009", "No rule set"),
    NOT_TYPE_VERSION("103017", "No rule set version"),
    NOT_IDSTR_EMPTY("103010", "Id cannot be empty"),
    RESPONSE_CODE_EMPTY("103011", "No data"),
    RESPONSE_CODE_COMPANY_USECOUNT_IS_OVER("103012", "Company approval count exceeded"),
    RESPONSE_CODE_APPROVEING_NOT_OTHER("103013", "Cannot perform other operations while approval is in progress"),
    FIELDS("103015", "Rule variable length greater than 20"),
    VALIDATE_RULE("103016", "No parameters or weight exceeds normal range (100=>weight>0) or style is empty"),
    TIMEOUT("103014", "Match result is empty, no report generated"),
    EXAMINE_USECOUNT_IS_OVER("100010", "You have exceeded the daily access limit!"),
    COMPASS_IN_LOANWARN_SUCC("1000018", "Successfully transferred to loan monitoring"),
    CHANGETOLOAN_REPEAT("1000019", "Pre-loan to loan monitoring, this data has already been transferred to loan monitoring."),
    HAVE_TASK("1000020", "There is currently a task in progress, please wait!"),
    COMPASS_IN_LOANWARN_ERROR("1000099", "Failed to transfer to loan monitoring"),
    COBWEB_OVERLIMITS("2000001", "Exceeded count limit"),
    COBWEB_COMPANY_NOT_EXITS("2000002", "Post-loan management not activated"),
    COBWEB_NORIGHTS("2000003", "Product permission not activated"),
    COBWEB_REQUEST_WRONG("2000004", "Invalid request"),
    COBWEB_OVERL_TIMES("2000005", "Business has expired"),
    RULES_ERROR("3000000", "Rule set dependent data products duplicated"),
    NAME_EXIST("3000001", "Strategy name already exists"),
    IP_ADDRESS_ERROR("3000002", "Failed to get IP address!"),
    IP_CHECK_FAIL("3000003", "IP whitelist verification failed!"),
    API_SUCC("00", "Success"),
    API_OTHER_ERROR("100001", "Other error"),
    API_DECISION_ERROR("200007", "Decision result is empty"),
    API_PARAM_ERROR("100003", "Required key value missing or invalid"),
    API_OVER_LIMIT("100010", "Insufficient count"),
    API_USER_ERROR("100011", "Account disabled, please contact customer service"),
    API_STRATEGY_ERROR("100013", "apicode not configured for this strategy"),
    API_NOT_PRODUCT("100014", "Insufficient product permissions"),
    API_ALL_SUCC("200008", "All strategies successful"),
    API_NOT_ALL_SUCC("200009", "Partial strategies successful"),
    API_ALL_FAIL("200010", "All strategies failed"),
    API_FLAT_ERROR("200006", "Data flattening error"),
    TASK_PRIORITY_EXIST("100401", "Current sort number already exists");

    private final String code;
    private final String message;

    private CodeEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return this.code;
    }

    public String getMessage() {
        return this.message;
    }
}
