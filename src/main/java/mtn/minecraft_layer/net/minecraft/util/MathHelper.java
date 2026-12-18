package mtn.minecraft_layer.net.minecraft.util;

import java.util.Random;

public class MathHelper {
    private static final float[] SIN_TABLE = new float[65536];
    private static final int[] multiplyDeBruijnBitPosition = new int[]{
        0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8,
        31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9
    };

    static {
        for (int i = 0; i < 65536; ++i) {
            SIN_TABLE[i] = (float)Math.sin((double)i * Math.PI * 2.0D / 65536.0D);
        }
    }

    public MathHelper() {
    }

    public static final float sin(float value) {
        return SIN_TABLE[(int)(value * 10430.378F) & 65535];
    }

    public static final float cos(float value) {
        return SIN_TABLE[(int)(value * 10430.378F + 16384.0F) & 65535];
    }

    public static final float sqrt_float(float value) {
        return (float)Math.sqrt(value);
    }

    public static final float sqrt_double(double value) {
        return (float)Math.sqrt(value);
    }

    public static final int floor_float(float value) {
        int i = (int)value;
        return value < (float)i ? i - 1 : i;
    }

    public static final int truncateDoubleToInt(double value) {
        return (int)(value + 1024.0D) - 1024;
    }

    public static final int floor_double(double value) {
        int i = (int)value;
        return value < (double)i ? i - 1 : i;
    }

    public static final long floor_double_long(double value) {
        long i = (long)value;
        return value < (double)i ? i - 1L : i;
    }

    public static final int func_154353_e(double value) {
        int i = (int)value;
        return value < (double)i ? i - 1 : i;
    }

    public static final float abs(float value) {
        return value >= 0.0F ? value : -value;
    }

    public static final int abs_int(int value) {
        return value >= 0 ? value : -value;
    }

    public static final int ceiling_float_int(float value) {
        int i = (int)value;
        return value > (float)i ? i + 1 : i;
    }

    public static final int ceiling_double_int(double value) {
        int i = (int)value;
        return value > (double)i ? i + 1 : i;
    }

    public static final int clamp_int(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static final float clamp_float(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static final double clamp_double(double value, double min, double max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static final double denormalizeClamp(double value, double min, double max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static final double abs_max(double a, double b) {
        if (a < 0.0D) a = -a;
        if (b < 0.0D) b = -b;
        return a > b ? a : b;
    }

    public static final int bucketInt(int value, int bucketSize) {
        if (value < 0) return -((-value - 1) / bucketSize + 1) * bucketSize;
        return value / bucketSize * bucketSize;
    }

    public static final boolean stringNullOrLengthZero(String s) {
        return s == null || s.length() == 0;
    }

    public static final int getRandomIntegerInRange(Random rand, int min, int max) {
        return min >= max ? min : rand.nextInt(max - min + 1) + min;
    }

    public static final float randomFloatClamp(Random rand, float min, float max) {
        return min >= max ? min : rand.nextFloat() * (max - min) + min;
    }

    public static final double getRandomDoubleInRange(Random rand, double min, double max) {
        return min >= max ? min : rand.nextDouble() * (max - min) + min;
    }

    public static final double average(long[] values) {
        long sum = 0L;
        for (long v : values) sum += v;
        return (double)sum / (double)values.length;
    }

    public static final float wrapAngleTo180_float(float value) {
        value %= 360.0F;
        if (value >= 180.0F) value -= 360.0F;
        if (value < -180.0F) value += 360.0F;
        return value;
    }

    public static final double wrapAngleTo180_double(double value) {
        value %= 360.0D;
        if (value >= 180.0D) value -= 360.0D;
        if (value < -180.0D) value += 360.0D;
        return value;
    }

    public static final int parseIntWithDefault(String s, int defaultValue) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static final int parseIntWithDefaultAndMax(String s, int defaultValue, int max) {
        int i = parseIntWithDefault(s, defaultValue);
        if (i > max) i = max;
        return i;
    }

    public static final double parseDoubleWithDefault(String s, double defaultValue) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static final double parseDoubleWithDefaultAndMax(String s, double defaultValue, double max) {
        double d = parseDoubleWithDefault(s, defaultValue);
        if (d > max) d = max;
        return d;
    }

    public static final int roundUpToPowerOfTwo(int value) {
        int i = value - 1;
        i |= i >> 1;
        i |= i >> 2;
        i |= i >> 4;
        i |= i >> 8;
        i |= i >> 16;
        return i + 1;
    }

    public static final int calculateLogBaseTwo(int value) {
        return multiplyDeBruijnBitPosition[(int)((long)value * 12582912L >> 32) & 31];
    }

    public static final int func_154354_b(int value, int multiple) {
        int r = value % multiple;
        return r == 0 ? value : value - r + multiple;
    }
}
