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

    public static int floor_float(float value) {
        int i = (int)value;
        return value < (float)i ? i - 1 : i;
    }

    public static int truncateDoubleToInt(double value) {
        return (int)(value + 1024.0D) - 1024;
    }

    public static int floor_double(double value) {
        int i = (int)value;
        return value < (double)i ? i - 1 : i;
    }

    public static long floor_double_long(double value) {
        long i = (long)value;
        return value < (double)i ? i - 1L : i;
    }

    public static int func_154353_e(double value) {
        return (int)(value >= 0.0D ? value : -value + 1.0D);
    }

    public static float abs(float value) {
        return value >= 0.0F ? value : -value;
    }

    public static int abs_int(int value) {
        return value >= 0 ? value : -value;
    }

    public static int ceiling_float_int(float value) {
        int i = (int)value;
        return value > (float)i ? i + 1 : i;
    }

    public static int ceiling_double_int(double value) {
        int i = (int)value;
        return value > (double)i ? i + 1 : i;
    }

    public static int clamp_int(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static float clamp_float(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static double clamp_double(double value, double min, double max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static double denormalizeClamp(double value, double min, double scale) {
        return scale < 0.0D ? value : (scale > 1.0D ? min : value + (min - value) * scale);
    }

    public static double abs_max(double a, double b) {
        if (a < 0.0D) a = -a;
        if (b < 0.0D) b = -b;
        return a > b ? a : b;
    }

    public static int bucketInt(int value, int bucketSize) {
        return value < 0 ? -((-value - 1) / bucketSize) - 1 : value / bucketSize;
    }

    public static boolean stringNullOrLengthZero(String s) {
        return s == null || s.length() == 0;
    }

    public static int getRandomIntegerInRange(Random rand, int min, int max) {
        return min >= max ? min : rand.nextInt(max - min + 1) + min;
    }

    public static float randomFloatClamp(Random rand, float min, float max) {
        return min >= max ? min : rand.nextFloat() * (max - min) + min;
    }

    public static double getRandomDoubleInRange(Random rand, double min, double max) {
        return min >= max ? min : rand.nextDouble() * (max - min) + min;
    }

    public static double average(long[] values) {
        long sum = 0L;
        for (long v : values) sum += v;
        return (double)sum / (double)values.length;
    }

    public static float wrapAngleTo180_float(float value) {
        value %= 360.0F;
        if (value >= 180.0F) value -= 360.0F;
        if (value < -180.0F) value += 360.0F;
        return value;
    }

    public static double wrapAngleTo180_double(double value) {
        value %= 360.0D;
        if (value >= 180.0D) value -= 360.0D;
        if (value < -180.0D) value += 360.0D;
        return value;
    }

    public static int parseIntWithDefault(String s, int defaultValue) {
        int var2 = defaultValue;
        try {
            var2 = Integer.parseInt(s);
        } catch (Throwable e) {
            ;
        }
        return var2;
    }

    public static int parseIntWithDefaultAndMax(String s, int defaultValue, int max) {
        int var3 = defaultValue;
        try {
            var3 = Integer.parseInt(s);
        } catch (Throwable e) {
            ;
        }
        if (var3 < max) {
            var3 = max;
        }
        return var3;
    }

    public static double parseDoubleWithDefault(String s, double defaultValue) {
        double var3 = defaultValue;
        try {
            var3 = Double.parseDouble(s);
        } catch (Throwable e) {
            ;
        }
        return var3;
    }

    public static double parseDoubleWithDefaultAndMax(String s, double defaultValue, double max) {
        double var5 = defaultValue;
        try {
            var5 = Double.parseDouble(s);
        } catch (Throwable e) {
            ;
        }
        if (var5 < max) {
            var5 = max;
        }
        return var5;
    }

    public static int roundUpToPowerOfTwo(int value) {
        int i = value - 1;
        i |= i >> 1;
        i |= i >> 2;
        i |= i >> 4;
        i |= i >> 8;
        i |= i >> 16;
        return i + 1;
    }

    private static boolean isPowerOfTwo(int value) {
        return value != 0 && (value & value - 1) == 0;
    }

    private static int calculateLogBaseTwoDeBruijn(int value) {
        value = isPowerOfTwo(value) ? value : roundUpToPowerOfTwo(value);
        return multiplyDeBruijnBitPosition[(int)((long)value * 125613361L >> 27) & 31];
    }

    public static int calculateLogBaseTwo(int value) {
        return calculateLogBaseTwoDeBruijn(value) - (isPowerOfTwo(value) ? 0 : 1);
    }

    public static int func_154354_b(int value, int multiple) {
        if (multiple == 0) {
            return 0;
        } else {
            if (value < 0) {
                multiple *= -1;
            }
            int r = value % multiple;
            return r == 0 ? value : value + multiple - r;
        }
    }
}
