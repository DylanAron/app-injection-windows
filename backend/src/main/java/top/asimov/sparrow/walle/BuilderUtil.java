package top.asimov.sparrow.walle;

import lombok.extern.slf4j.Slf4j;


import java.io.File;

@Slf4j
public class BuilderUtil {
    /**
     * @Author dylan
     * @Description: 注入APK参数 返回新的文件地址
     * @Create: 2026/5/21 16:41
     */
    public static File injectionApKParams(String apkPath, String params) throws Exception {

        File originalApkFile = new File(apkPath);

        // 验证原始APK文件是否存在
        if (!originalApkFile.exists()) {
            System.err.println("❌ 错误: 原始APK文件不存在: " + apkPath);
            throw new RuntimeException("❌ 错误: 原始APK文件不存在:");
        }

        performInjection(originalApkFile, params);

        //如果注入成功,就把文件返回
        return originalApkFile;
    }

    /**
     * @Author dylan
     * @Description: 注入APK参数 返回新的文件地址
     * @Create: 2026/5/21 16:41
     */
    public static File injectionApKParams(File originalApkFile, String params) throws Exception {
        if (null == originalApkFile) {
            throw new RuntimeException("❌ 错误: 原始APK文件不能为空:");
        }

        performInjection(originalApkFile, params);

        //如果注入成功,就把文件返回
        return originalApkFile;
    }


    /**
     * 执行APK注入操作
     *
     * @param apkFile 要注入的APK文件
     */
    private static void performInjection(File apkFile, String params) throws Exception {
        // ========== 注入前:验证APK签名状态 ==========
        log.info("----------------------------------------");
        log.info("2.1 注入前APK签名状态检查");
        log.info("----------------------------------------");
        SignatureVerifier.SignatureStatus beforeStatus = SignatureVerifier.verifySignature(apkFile);
        log.info("APK签名状态: {}", beforeStatus);


        // ========== 执行注入操作 ==========
        log.info("----------------------------------------");
        log.info("2.3 执行注入:params:{}", params);
        log.info("----------------------------------------");

        long beginTime = System.currentTimeMillis();
        try {
//			Integer index_id = 0x710987bd;  // 百度推广默认注入的id
            Integer index_id = 0x7109873d;

            // 注入JSON数据
            PayloadWriter.put(apkFile, index_id, params);

            log.info("✓ 注入完成");
            log.info("耗时: " + (System.currentTimeMillis() - beginTime) + "ms");

            // 验证注入内容

            log.info("2.4 验证注入内容");
            String result = PayloadReader.getString(apkFile, index_id);
            if (result == null) {
                throw new RuntimeException("⚠️  数据完整性校验: 失败 (数据不一致)");
            }

            // 验证数据完整性
            if (result.equals(params)) {
                log.info("✓ 注入内容验证: 成功");
                log.info("读取到的数据: {}", result);
                log.info("✓ 数据完整性校验: 通过");

                // ========== 注入后:验证APK签名状态 ==========
                System.out.println();
                System.out.println("----------------------------------------");
                System.out.println("2.5 注入后APK签名状态检查");
                System.out.println("----------------------------------------");
                SignatureVerifier.SignatureStatus afterStatus = SignatureVerifier.verifySignature(apkFile);
                System.out.println(afterStatus);

                // ========== 对比签名状态变化 ==========
                System.out.println("----------------------------------------");
                System.out.println("2.6 签名状态对比分析");
                System.out.println("----------------------------------------");
                String warningMessage = SignatureVerifier.generateWarningMessage(beforeStatus, afterStatus);
                System.out.println(warningMessage);

                return;
            }

            throw new RuntimeException("❌ 注入内容验证: 失败 (无法读取数据)");
        } catch (Exception e) {
            log.error("❌ 注入失败: {}", e.getMessage());
            throw e;
        }
    }
}
