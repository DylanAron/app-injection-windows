package top.asimov.sparrow.walle;

import java.nio.ByteBuffer;
import java.util.Map;

public interface ApkSigningBlockHandler {

    ApkSigningBlock handle(Map<Integer, ByteBuffer> originIdValues);
}
