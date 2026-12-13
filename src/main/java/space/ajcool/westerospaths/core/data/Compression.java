package space.ajcool.westerospaths.core.data;

import space.ajcool.westerospaths.WesterosPaths;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class Compression
{
    /**
     * Compresses a string.
     *
     * @param str The string to compress
     */
    public static byte[] compress(String str)
    {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
             GZIPOutputStream gzipOutputStream = new GZIPOutputStream(byteArrayOutputStream))
        {
            gzipOutputStream.write(str.getBytes(StandardCharsets.UTF_8));
            gzipOutputStream.close();
            return byteArrayOutputStream.toByteArray();
        }
        catch (IOException e)
        {
            WesterosPaths.LOGGER.error("Failed to compress string", e);
            return new byte[0];
        }
    }

    /**
     * Decompresses a byte array.
     *
     * @param compressed The byte array to decompress
     */
    public static String decompress(byte[] compressed)
    {
        try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(compressed);
             GZIPInputStream gzipInputStream = new GZIPInputStream(byteArrayInputStream))
        {
            // Decoded in one pass so a multi byte character split across reads is not corrupted.
            return new String(gzipInputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
        catch (IOException e)
        {
            WesterosPaths.LOGGER.error("Failed to decompress byte array", e);
            return "";
        }
    }
}
