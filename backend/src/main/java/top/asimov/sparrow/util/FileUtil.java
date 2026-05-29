package top.asimov.sparrow.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FileUtil {

    /**
     * File 转 byte[]
     */
    public static byte[] fileToBytes(File file) throws IOException {
        // 核心代码：一行搞定
        return Files.readAllBytes(file.toPath());
    }

}
