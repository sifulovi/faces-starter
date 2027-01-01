package com.sio.starter.data;

import jakarta.data.exceptions.OptimisticLockingFailureException;
import jakarta.persistence.OptimisticLockException;

public final class Conflicts {

    private Conflicts() {
    }

    /** Whether saving failed because someone else changed or deleted the record first. */
    public static boolean isConflict(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t instanceof OptimisticLockException || t instanceof OptimisticLockingFailureException) {
                return true;
            }
        }
        return false;
    }
}
