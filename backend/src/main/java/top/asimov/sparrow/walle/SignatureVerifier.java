package top.asimov.sparrow.walle;


import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Map;

/**
 * APK签名验证工具类
 * 用于检测APK的V2/V3签名状态
 */
public final class SignatureVerifier {
    
    private SignatureVerifier() {
        super();
    }

    /**
     * APK签名方案ID常量
     */
    private static final int APK_SIGNATURE_SCHEME_V2_BLOCK_ID = 0x7109871a;
    private static final int APK_SIGNATURE_SCHEME_V3_BLOCK_ID = 0xf05368c0;
    
    /**
     * 签名状态信息
     */
    public static class SignatureStatus {
        private final boolean hasV2Signature;
        private final boolean hasV3Signature;
        private final boolean hasApkSigningBlock;
        private final Map<Integer, ByteBuffer> signatureBlocks;
        private final String message;
        
        public SignatureStatus(boolean hasV2Signature, boolean hasV3Signature, 
                              boolean hasApkSigningBlock, 
                              Map<Integer, ByteBuffer> signatureBlocks,
                              String message) {
            this.hasV2Signature = hasV2Signature;
            this.hasV3Signature = hasV3Signature;
            this.hasApkSigningBlock = hasApkSigningBlock;
            this.signatureBlocks = signatureBlocks;
            this.message = message;
        }
        
        public boolean hasV2Signature() {
            return hasV2Signature;
        }
        
        public boolean hasV3Signature() {
            return hasV3Signature;
        }
        
        public boolean hasApkSigningBlock() {
            return hasApkSigningBlock;
        }
        
        public Map<Integer, ByteBuffer> getSignatureBlocks() {
            return signatureBlocks;
        }
        
        public String getMessage() {
            return message;
        }
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("APK签名状态:\n");
            sb.append("  - APK Signing Block: ").append(hasApkSigningBlock ? "存在" : "不存在").append("\n");
            sb.append("  - V2签名: ").append(hasV2Signature ? "存在" : "不存在").append("\n");
            sb.append("  - V3签名: ").append(hasV3Signature ? "存在" : "不存在").append("\n");
            if (message != null && !message.isEmpty()) {
                sb.append("  - 详细信息: ").append(message).append("\n");
            }
            if (signatureBlocks != null && !signatureBlocks.isEmpty()) {
                sb.append("  - 签名块数量: ").append(signatureBlocks.size()).append("\n");
                sb.append("  - 签名块ID列表: ");
                for (Integer id : signatureBlocks.keySet()) {
                    sb.append(String.format("0x%08x", id)).append(" ");
                }
                sb.append("\n");
            }
            return sb.toString();
        }
    }

    /**
     * 验证APK签名状态
     * 
     * @param apkFile APK文件
     * @return 签名状态信息
     */
    public static SignatureStatus verifySignature(File apkFile) {
        if (apkFile == null || !apkFile.exists()) {
            return new SignatureStatus(false, false, false, null, "APK文件不存在");
        }
        
        RandomAccessFile raf = null;
        FileChannel fileChannel = null;
        
        try {
            raf = new RandomAccessFile(apkFile, "r");
            fileChannel = raf.getChannel();
            
            // 1. 检查是否存在APK Signing Block
            long commentLength = ApkUtil.getCommentLength(fileChannel);
            long centralDirStartOffset = ApkUtil.findCentralDirStartOffset(fileChannel, commentLength);
            
            Pair<ByteBuffer, Long> apkSigningBlockAndOffset;
            try {
                apkSigningBlockAndOffset = ApkUtil.findApkSigningBlock(fileChannel, centralDirStartOffset);
            } catch (SignatureNotFoundException e) {
                return new SignatureStatus(false, false, false, null, 
                    "未找到APK Signing Block: " + e.getMessage());
            }
            
            ByteBuffer apkSigningBlock = apkSigningBlockAndOffset.getFirst();
            
            // 2. 解析所有ID-Value对
            Map<Integer, ByteBuffer> idValues;
            try {
                idValues = ApkUtil.findIdValues(apkSigningBlock);
            } catch (SignatureNotFoundException e) {
                return new SignatureStatus(false, false, true, null, 
                    "解析签名块失败: " + e.getMessage());
            }
            
            // 3. 检查V2和V3签名
            boolean hasV2 = idValues.containsKey(APK_SIGNATURE_SCHEME_V2_BLOCK_ID);
            boolean hasV3 = idValues.containsKey(APK_SIGNATURE_SCHEME_V3_BLOCK_ID);
            
            String message = String.format("检测到 %d 个签名块", idValues.size());
            
            return new SignatureStatus(hasV2, hasV3, true, idValues, message);
            
        } catch (IOException e) {
            return new SignatureStatus(false, false, false, null, 
                "验证签名时发生错误: " + e.getMessage());
        } finally {
            try {
                if (fileChannel != null) {
                    fileChannel.close();
                }
                if (raf != null) {
                    raf.close();
                }
            } catch (IOException e) {
                // 忽略关闭异常
            }
        }
    }
    
    /**
     * 检查APK是否有V2或V3签名（会被注入操作影响）
     * 
     * @param status 签名状态
     * @return true如果存在V2或V3签名
     */
    public static boolean hasProtectedSignature(SignatureStatus status) {
        return status != null && (status.hasV2Signature() || status.hasV3Signature());
    }
    
    /**
     * 生成签名警告信息
     * 
     * @param beforeStatus 注入前签名状态
     * @param afterStatus 注入后签名状态
     * @return 警告信息
     */
    public static String generateWarningMessage(SignatureStatus beforeStatus, SignatureStatus afterStatus) {
        StringBuilder warning = new StringBuilder();
        
        if (beforeStatus == null || afterStatus == null) {
            return "警告: 无法获取完整的签名状态信息";
        }
        
        // 检查签名是否被破坏
        if (beforeStatus.hasV2Signature() && !afterStatus.hasV2Signature()) {
            warning.append("⚠️  严重警告: V2签名在注入后被破坏！\n");
        }
        
        if (beforeStatus.hasV3Signature() && !afterStatus.hasV3Signature()) {
            warning.append("⚠️  严重警告: V3签名在注入后被破坏！\n");
        }
        
        // 检查签名块数量变化
        int beforeCount = beforeStatus.getSignatureBlocks() != null ? 
            beforeStatus.getSignatureBlocks().size() : 0;
        int afterCount = afterStatus.getSignatureBlocks() != null ? 
            afterStatus.getSignatureBlocks().size() : 0;
            
        if (beforeCount != afterCount) {
            warning.append(String.format("⚠️  注意: 签名块数量从 %d 变为 %d\n", beforeCount, afterCount));
        }
        
        if (warning.length() > 0) {
            warning.append("\n这可能导致APK安装失败或签名验证失败！\n");
            warning.append("建议: \n");
            warning.append("  1. 使用未签名的APK进行注入，注入后再签名\n");
            warning.append("  2. 或者使用支持保留签名的注入工具\n");
        } else {
            warning.append("✓ 签名状态保持一致，未发现明显问题\n");
        }
        
        return warning.toString();
    }
}
