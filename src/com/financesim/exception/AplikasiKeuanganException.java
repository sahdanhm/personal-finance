package com.financesim.exception;

public class AplikasiKeuanganException extends Exception {
    public AplikasiKeuanganException(String message) {
        super(message);
    }

    public AplikasiKeuanganException(String message, Throwable cause) {
        super(message, cause);
    }
}
