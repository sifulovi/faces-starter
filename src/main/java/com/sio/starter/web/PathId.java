package com.sio.starter.web;

/** Record ids in addresses such as /employees/view/3. */
public final class PathId {

    private PathId() {
    }

    /** Null without an id. A wrong id gives -1, which no record has, so the page answers "not found". */
    public static Long parse(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return value.matches("\\d{1,18}") ? Long.valueOf(value) : Long.valueOf(-1);
    }
}
