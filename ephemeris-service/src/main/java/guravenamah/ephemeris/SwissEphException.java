package guravenamah.ephemeris;

/** Raised when the Swiss Ephemeris library reports an error, or a request is outside what it can answer. */
public class SwissEphException extends RuntimeException {
    public SwissEphException(String message) {
        super(message);
    }
}
