package com.mfrodriguez.catalogsync.vtex;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST, reason = "account may only contain letters, digits and hyphens")
public class InvalidAccountException extends RuntimeException {
}
