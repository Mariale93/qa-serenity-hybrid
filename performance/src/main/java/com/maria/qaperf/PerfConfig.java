package com.maria.qaperf;

/**
 * Performance configuration. The thresholds (SLOs) are INITIAL HYPOTHESES: they are confirmed by
 * measuring the baseline (docs/performance/SLO_Y_LINEA_BASE.md). Every value can be overridden with -D.
 */
public final class PerfConfig {

    private PerfConfig() {
    }

    public static String baseUrl() {
        String url = read("baseUrl", "BASE_URL", "http://localhost:3003");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    // --- SLO: thresholds that fail the build ---
    public static int p95Ms()          { return intValue("slo.p95.ms", 100); }
    public static int p99Ms()          { return intValue("slo.p99.ms", 150); }
    public static double maxErrorPct() { return doubleValue("slo.error.percent", 1.0); }

    // --- Profiles ---
    public static double smokeRate()   { return doubleValue("smoke.rate", 2); }
    public static long smokeSeconds()  { return longValue("smoke.seconds", 30); }

    public static double loadRate()    { return doubleValue("load.rate", 20); }
    public static long loadRampSeconds()   { return longValue("load.ramp.seconds", 30); }
    public static long loadSteadySeconds() { return longValue("load.steady.seconds", 120); }

    public static double stressStartRate() { return doubleValue("stress.start.rate", 5); }
    public static double stressIncrement() { return doubleValue("stress.increment", 5); }
    public static int stressLevels()       { return intValue("stress.levels", 6); }
    public static long stressLevelSeconds(){ return longValue("stress.level.seconds", 30); }

    public static int spikeUsers()         { return intValue("spike.users", 200); }
    public static long spikeSeconds()      { return longValue("spike.seconds", 10); }

    /** Stress and spike profiles are DISABLED: they must be requested explicitly with -Dperf.stress.enabled=true. */
    public static void requireStressEnabled(String profile) {
        if (!Boolean.parseBoolean(read("perf.stress.enabled", "PERF_STRESS_ENABLED", "false"))) {
            throw new IllegalStateException("The '" + profile + "' profile is disabled by default (it can saturate your machine). "
                    + "Enable it on purpose with -Dperf.stress.enabled=true");
        }
    }

    static String read(String property, String env, String defaultValue) {
        String p = System.getProperty(property);
        if (p != null && !p.isBlank()) {
            return p;
        }
        String e = System.getenv(env);
        return (e != null && !e.isBlank()) ? e : defaultValue;
    }

    private static int intValue(String name, int d)       { return Integer.parseInt(read(name, envName(name), String.valueOf(d))); }
    private static long longValue(String name, long d)    { return Long.parseLong(read(name, envName(name), String.valueOf(d))); }
    private static double doubleValue(String name, double d) { return Double.parseDouble(read(name, envName(name), String.valueOf(d))); }

    private static String envName(String property) {
        return property.toUpperCase().replace('.', '_');
    }
}
