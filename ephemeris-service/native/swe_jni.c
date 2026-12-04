/*
 * Thin JNI bridge to the unmodified Astrodienst Swiss Ephemeris C library.
 * Only marshals arguments; all astronomy is done by libswe.
 * Swiss Ephemeris keeps global state, so the Java side serialises every call.
 */
#include <jni.h>
#include <string.h>
#include "swephexp.h"

#define CLS(name) Java_guravenamah_ephemeris_SwissEph_##name

static void throw_swe(JNIEnv *env, const char *msg) {
  jclass c = (*env)->FindClass(env, "guravenamah/ephemeris/SwissEphException");
  if (c != NULL) (*env)->ThrowNew(env, c, msg);
}

JNIEXPORT jstring JNICALL CLS(nativeVersion)(JNIEnv *env, jclass cls) {
  char v[256];
  swe_version(v);
  return (*env)->NewStringUTF(env, v);
}

JNIEXPORT void JNICALL CLS(nativeSetEphePath)(JNIEnv *env, jclass cls, jstring path) {
  const char *p = (*env)->GetStringUTFChars(env, path, NULL);
  swe_set_ephe_path(p);
  (*env)->ReleaseStringUTFChars(env, path, p);
}

JNIEXPORT void JNICALL CLS(nativeSetSidMode)(JNIEnv *env, jclass cls, jint mode) {
  swe_set_sid_mode(mode, 0, 0);
}

JNIEXPORT jdouble JNICALL CLS(nativeJulday)(JNIEnv *env, jclass cls,
    jint y, jint m, jint d, jdouble hour) {
  return swe_julday(y, m, d, hour, SE_GREG_CAL);
}

/* returns {lon, lat, dist, lonSpeed, latSpeed, distSpeed, retflag} */
JNIEXPORT jdoubleArray JNICALL CLS(nativeCalcUt)(JNIEnv *env, jclass cls,
    jdouble jdUt, jint ipl, jint flags) {
  double xx[6];
  char serr[AS_MAXCH];
  serr[0] = '\0';
  int32 ret = swe_calc_ut(jdUt, ipl, flags, xx, serr);
  if (ret < 0) { throw_swe(env, serr); return NULL; }
  double out[7];
  memcpy(out, xx, sizeof(xx));
  out[6] = (double) ret;
  jdoubleArray arr = (*env)->NewDoubleArray(env, 7);
  (*env)->SetDoubleArrayRegion(env, arr, 0, 7, out);
  return arr;
}

JNIEXPORT jdouble JNICALL CLS(nativeAyanamsaUt)(JNIEnv *env, jclass cls,
    jdouble jdUt, jint flags) {
  double aya = 0;
  char serr[AS_MAXCH];
  serr[0] = '\0';
  if (swe_get_ayanamsa_ex_ut(jdUt, flags, &aya, serr) < 0) { throw_swe(env, serr); return 0; }
  return aya;
}

/* returns 13 cusps (index 0 unused) followed by 10 ascmc values */
JNIEXPORT jdoubleArray JNICALL CLS(nativeHouses)(JNIEnv *env, jclass cls,
    jdouble jdUt, jint flags, jdouble lat, jdouble lon, jchar hsys) {
  double cusps[37], ascmc[10], cs[37], as[10];
  char serr[AS_MAXCH];
  serr[0] = '\0';
  memset(cusps, 0, sizeof(cusps));
  if (swe_houses_ex2(jdUt, flags, lat, lon, (int) hsys, cusps, ascmc, cs, as, serr) < 0) {
    throw_swe(env, serr[0] ? serr : "house calculation failed");
    return NULL;
  }
  double out[23];
  memcpy(out, cusps, 13 * sizeof(double));
  memcpy(out + 13, ascmc, 10 * sizeof(double));
  jdoubleArray arr = (*env)->NewDoubleArray(env, 23);
  (*env)->SetDoubleArrayRegion(env, arr, 0, 23, out);
  return arr;
}

/* next rise/set/transit after jdUt; returns JD (UT) or NaN when the event does not occur */
JNIEXPORT jdouble JNICALL CLS(nativeRiseTrans)(JNIEnv *env, jclass cls,
    jdouble jdUt, jint ipl, jint epheflag, jint rsmi, jdouble lon, jdouble lat,
    jdouble alt) {
  double geopos[3] = {lon, lat, alt};
  double tret = 0;
  char serr[AS_MAXCH];
  serr[0] = '\0';
  int32 r = swe_rise_trans(jdUt, ipl, NULL, epheflag, rsmi, geopos, 0, 0, &tret, serr);
  if (r == ERR) { throw_swe(env, serr); return 0; }
  if (r == -2) return 0.0 / 0.0;
  return tret;
}
