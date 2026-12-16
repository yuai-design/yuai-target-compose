package android.util;

/**
 * Minimal JVM shim for android.util.Base64 used only by JVM unit tests of YuaiBridgeClient.
 */
public final class Base64 {
    public static final int DEFAULT = 0;

    private Base64() {}

    public static byte[] decode(String str, int flags) {
        return java.util.Base64.getMimeDecoder().decode(str);
    }
}
