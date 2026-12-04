package guravenamah.ephemeris;

import java.nio.file.Path;

/** Loads the natively built library once for all tests (see native/build.sh). */
final class Native {
    private static boolean done;

    static synchronized void init() {
        if (!done) {
            SwissEph.init(Path.of(System.getProperty("swe.lib", "build/native/libswejni.so")),
                    Path.of(System.getProperty("swe.ephe", "build/native/ephe")));
            done = true;
        }
    }

    private Native() {
    }
}
