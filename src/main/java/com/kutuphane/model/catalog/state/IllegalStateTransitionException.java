package com.kutuphane.model.catalog.state;

import com.kutuphane.exception.BusinessException;

/** Thrown when a book copy does not allow the requested state transition. */
public class IllegalStateTransitionException extends BusinessException {

    public IllegalStateTransitionException(String message) {
        super(message);
    }
}
