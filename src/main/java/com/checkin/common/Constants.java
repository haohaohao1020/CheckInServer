package com.checkin.common;

public class Constants {

    public static final String DEFAULT_PASSWORD = "123456";

    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_MANAGER = "manager";
    public static final String ROLE_USER = "user";

    public static final String CHECKIN_STATUS_NORMAL = "normal";
    public static final String CHECKIN_STATUS_LATE = "late";
    public static final String CHECKIN_STATUS_EARLY = "early";
    public static final String CHECKIN_STATUS_ABSENT = "absent";

    public static final String APPLY_STATUS_PENDING = "pending";
    public static final String APPLY_STATUS_APPROVED = "approved";
    public static final String APPLY_STATUS_REJECTED = "rejected";

    public static final String APPLY_TYPE_CHECKIN = "checkin";
    public static final String APPLY_TYPE_CHECKOUT = "checkout";

    public static final String LEAVE_TYPE_ANNUAL = "annual";
    public static final String LEAVE_TYPE_SICK = "sick";
    public static final String LEAVE_TYPE_PERSONAL = "personal";
    public static final String LEAVE_TYPE_MARRIAGE = "marriage";
    public static final String LEAVE_TYPE_MATERNITY = "maternity";

    public static final String OVERTIME_TYPE_NORMAL = "normal";
    public static final String OVERTIME_TYPE_WEEKEND = "weekend";
    public static final String OVERTIME_TYPE_HOLIDAY = "holiday";

    public static final String REDIS_KEY_PREFIX = "checkin:";
    public static final String REDIS_KEY_USER_INFO = REDIS_KEY_PREFIX + "user:info:";
    public static final String REDIS_KEY_TOKEN = REDIS_KEY_PREFIX + "token:";
    public static final String REDIS_KEY_SHIFT_CONFIG = REDIS_KEY_PREFIX + "shift:config";
    public static final String REDIS_KEY_CHECKIN_LOCK = REDIS_KEY_PREFIX + "checkin:lock:";
    public static final String REDIS_KEY_RATE_LIMIT = REDIS_KEY_PREFIX + "rate:limit:";
    public static final String REDIS_KEY_DUPLICATE_SUBMIT = REDIS_KEY_PREFIX + "duplicate:";

    public static final int TOKEN_EXPIRE_TIME = 86400;
    public static final int CHECKIN_LOCK_EXPIRE_TIME = 5;
    public static final int RATE_LIMIT_EXPIRE_TIME = 60;
    public static final int DUPLICATE_SUBMIT_EXPIRE_TIME = 3;
}
