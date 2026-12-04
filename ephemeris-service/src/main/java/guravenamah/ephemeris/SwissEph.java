package guravenamah.ephemeris;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JNI binding to the unmodified Astrodienst Swiss Ephemeris C library (see native/swisseph.version).
 * The C library is built with thread-local state (ephemeris path, sidereal mode, open files), so each Java
 * thread is configured on its first call; calls are also serialised to keep things simple.
 */
public final class SwissEph {
    public static final int SUN = 0, MOON = 1, MERCURY = 2, VENUS = 3, MARS = 4,
            JUPITER = 5, SATURN = 6, MEAN_NODE = 10, TRUE_NODE = 11;

    public static final int FLG_SWIEPH = 2;
    public static final int FLG_SPEED = 256;
    public static final int FLG_SIDEREAL = 64 * 1024;

    public static final int CALC_RISE = 1, CALC_SET = 2;

    private static final Object LOCK = new Object();
    private static volatile boolean loaded;
    private static volatile String ephePath;
    private static final ThreadLocal<String> THREAD_PATH = new ThreadLocal<>();

    private SwissEph() {
    }

    /**
     * Loads the native library and points Swiss Ephemeris at the .se1 data files.
     *
     * @param library   path to libswejni.so (or null to use java.library.path)
     * @param ephePath  directory holding sepl_18.se1 and semo_18.se1
     */
    public static void init(Path library, Path ephePath) {
        synchronized (LOCK) {
            if (!loaded) {
                if (library != null) {
                    System.load(library.toAbsolutePath().toString());
                } else {
                    System.loadLibrary("swejni");
                }
                loaded = true;
            }
            if (!Files.isRegularFile(ephePath.resolve("sepl_18.se1"))
                    || !Files.isRegularFile(ephePath.resolve("semo_18.se1"))) {
                throw new SwissEphException("Ephemeris files sepl_18.se1/semo_18.se1 not found in " + ephePath);
            }
            SwissEph.ephePath = ephePath.toAbsolutePath().toString();
            THREAD_PATH.remove();
            ready();
        }
    }

    /** Points this thread's Swiss Ephemeris state at the data files (state is thread-local in libswe). */
    private static void ready() {
        String p = ephePath;
        if (p == null) throw new SwissEphException("SwissEph.init was not called");
        if (!p.equals(THREAD_PATH.get())) {
            nativeSetEphePath(p);
            THREAD_PATH.set(p);
        }
    }

    public static String version() {
        synchronized (LOCK) {
            ready();
            return nativeVersion();
        }
    }

    public static double julianDay(int year, int month, int day, double hourUt) {
        synchronized (LOCK) {
            ready();
            return nativeJulday(year, month, day, hourUt);
        }
    }

    /** @return {lon, lat, dist, lonSpeed, latSpeed, distSpeed, returnFlags} */
    public static double[] calcUt(double jdUt, int planet, int flags, int sidMode) {
        synchronized (LOCK) {
            ready();
            nativeSetSidMode(sidMode);
            return nativeCalcUt(jdUt, planet, flags);
        }
    }

    public static double ayanamsaUt(double jdUt, int flags, int sidMode) {
        synchronized (LOCK) {
            ready();
            nativeSetSidMode(sidMode);
            return nativeAyanamsaUt(jdUt, flags);
        }
    }

    /** @return 13 cusps (index 0 unused) then ascmc[10]: asc, mc, armc, vertex, ... */
    public static double[] houses(double jdUt, int flags, int sidMode, double lat, double lon, char system) {
        synchronized (LOCK) {
            ready();
            nativeSetSidMode(sidMode);
            return nativeHouses(jdUt, flags, lat, lon, system);
        }
    }

    /** Next rise/set after jdUt, as Julian day UT; NaN if the body does not rise/set that day. */
    public static double riseTrans(double jdUt, int planet, int rsmi, double lon, double lat, double altMetres) {
        synchronized (LOCK) {
            ready();
            return nativeRiseTrans(jdUt, planet, FLG_SWIEPH, rsmi, lon, lat, altMetres);
        }
    }

    private static native String nativeVersion();

    private static native void nativeSetEphePath(String path);

    private static native void nativeSetSidMode(int mode);

    private static native double nativeJulday(int y, int m, int d, double hour);

    private static native double[] nativeCalcUt(double jdUt, int ipl, int flags);

    private static native double nativeAyanamsaUt(double jdUt, int flags);

    private static native double[] nativeHouses(double jdUt, int flags, double lat, double lon, char hsys);

    private static native double nativeRiseTrans(double jdUt, int ipl, int epheflag, int rsmi,
                                                 double lon, double lat, double alt);
}
