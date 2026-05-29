package top.asimov.sparrow.walle;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;


public class Main {

	public static void main(String[] args) {
		// 使用新的注入处理方式,不修改原始APK
		injectApkToNewFile();
	}
	
	/**
	 * 新的APK注入处理方式:复制到新文件后注入,不修改原始APK
	 */
	private static void injectApkToNewFile() {
		String originalApkPath = "C:\\Users\\Dell\\AppData\\Local\\Temp\\apk_build_6018439789998876847\\xqj_score_v3.3.05_release.apk";
		File originalApkFile = new File(originalApkPath);
		
		// 验证原始APK文件是否存在
		if (!originalApkFile.exists()) {
			System.err.println("❌ 错误: 原始APK文件不存在: " + originalApkPath);
			return;
		}
		
		// 生成新的APK文件路径
		File newApkFile = generateNewApkPath(originalApkFile);
		
		System.out.println("========================================");
		System.out.println("APK注入处理 (非破坏性模式)");
		System.out.println("========================================");
		System.out.println("原始APK: " + originalApkFile.getAbsolutePath());
		System.out.println("目标APK: " + newApkFile.getAbsolutePath());
		System.out.println();
		
		// 步骤1: 复制APK到新位置
		System.out.println("========================================");
		System.out.println("步骤1: 复制APK到目标位置");
		System.out.println("========================================");
		try {
			copyApkFile(originalApkFile, newApkFile);
			System.out.println("✓ APK复制成功\n");
		} catch (IOException e) {
			System.err.println("❌ APK复制失败: " + e.getMessage());
			e.printStackTrace();
			return;
		}
		
		// 步骤2: 对新的APK文件执行注入操作
		System.out.println("========================================");
		System.out.println("步骤2: 对新APK执行注入操作");
		System.out.println("========================================");
		performInjection(newApkFile);
		
		System.out.println("\n========================================");
		System.out.println("注入流程完成");
		System.out.println("========================================");
		System.out.println("✓ 原始APK未被修改: " + originalApkFile.getAbsolutePath());
		System.out.println("✓ 新APK已生成: " + newApkFile.getAbsolutePath());
		System.out.println("========================================");
	}
	
	/**
	 * 生成新的APK文件路径
	 * 规则: 在原始APK上一层目录的newApk文件夹中,生成带时间戳的新文件名
	 * 
	 * @param originalApk 原始APK文件
	 * @return 新的APK文件对象
	 */
	private static File generateNewApkPath(File originalApk) {
		// 获取原始APK的父目录
		File parentDir = originalApk.getParentFile();
		
		// 创建newApk目录 (在原始APK上一层目录)
		File newApkDir = new File(parentDir, "newApk");
		if (!newApkDir.exists()) {
			newApkDir.mkdirs();
			System.out.println("创建输出目录: " + newApkDir.getAbsolutePath());
		}
		
		// 生成新文件名: 原文件名_时间戳.apk
		String originalName = originalApk.getName();
		String nameWithoutExt = originalName.substring(0, originalName.lastIndexOf("."));
		String extension = originalName.substring(originalName.lastIndexOf("."));
		
		// 生成时间戳: yyyyMMdd_HHmmss
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
		String timestamp = sdf.format(new Date());
		
		String newFileName = nameWithoutExt + "_injected_" + timestamp + extension;
		
		return new File(newApkDir, newFileName);
	}
	
	/**
	 * 复制APK文件
	 * 
	 * @param source 源文件
	 * @param target 目标文件
	 * @throws IOException IO异常
	 */
	private static void copyApkFile(File source, File target) throws IOException {
		// 确保目标父目录存在
		if (target.getParentFile() != null && !target.getParentFile().exists()) {
			target.getParentFile().mkdirs();
		}
		
		// 使用NIO进行高效文件复制
		Files.copy(source.toPath(), target.toPath());
	}
	
	/**
	 * 执行APK注入操作
	 * 
	 * @param apkFile 要注入的APK文件
	 */
	private static void performInjection(File apkFile) {
		// ========== 注入前:验证APK签名状态 ==========
		System.out.println("----------------------------------------");
		System.out.println("2.1 注入前APK签名状态检查");
		System.out.println("----------------------------------------");
		SignatureVerifier.SignatureStatus beforeStatus = SignatureVerifier.verifySignature(apkFile);
		System.out.println(beforeStatus);
		
		// 检查是否存在受保护的签名
		if (SignatureVerifier.hasProtectedSignature(beforeStatus)) {
			System.out.println("⚠️  警告: 检测到V2/V3签名,注入操作可能会破坏签名!");
			System.out.println("   建议: 使用未签名的APK进行注入,或在注入后重新签名\n");
		} else {
			System.out.println("✓ 未检测到V2/V3签名,可以安全注入\n");
		}
		
		// ========== 准备注入数据 ==========
		System.out.println("----------------------------------------");
		System.out.println("2.2 准备注入数据");
		System.out.println("----------------------------------------");
		
		// 构建要注入的JSON数据
		final JSONObject injectData = new JSONObject();
		injectData.put("appChannel", "3");
//		injectData.put("bd_vid", "测试test266666");
//		injectData.put("customId1", "customId11111111");
		String injectString = injectData.toString();
		
		System.out.println("注入ID: 0x7109873d");
		System.out.println("注入数据: " + injectString);
		System.out.println("数据长度: " + injectString.length() + " 字符");
		System.out.println();
		
		// ========== 执行注入操作 ==========
		System.out.println("----------------------------------------");
		System.out.println("2.3 执行注入");
		System.out.println("----------------------------------------");
		
		long beginTime = System.currentTimeMillis();
		try {
//			Integer index_id = 0x710987bd;  // 百度推广默认注入的id
			Integer index_id = 0x7109873d;

			// 注入JSON数据
			PayloadWriter.put(apkFile, index_id, injectString);
			
			System.out.println("✓ 注入完成");
			System.out.println("耗时: " + (System.currentTimeMillis() - beginTime) + "ms");
			
			// 验证注入内容
			System.out.println();
			System.out.println("----------------------------------------");
			System.out.println("2.4 验证注入内容");
			System.out.println("----------------------------------------");
			String result = PayloadReader.getString(apkFile, index_id);
			
			if (result != null) {
				System.out.println("✓ 注入内容验证: 成功");
				System.out.println("读取到的数据: " + result);
				
				// 验证数据完整性
				if (result.equals(injectString)) {
					System.out.println("✓ 数据完整性校验: 通过");
				} else {
					System.err.println("⚠️  数据完整性校验: 失败 (数据不一致)");
				}
			} else {
				System.err.println("❌ 注入内容验证: 失败 (无法读取数据)");
			}
			
		} catch (Exception e) {
			System.err.println("❌ 注入失败: " + e.getMessage());
			e.printStackTrace();
			return;
		}
		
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
	}
	
	/**
	 * 旧的注入方法 (保留作为参考)
	 * 直接修改原始APK文件,不建议使用
	 */
	@Deprecated
	private static void injectInfo() {
		String pathString = "D:\\temp\\inject\\xqj_score_v3.3.05_release.apk";
       
		File apkFile = new File(pathString);
		
		// ========== 注入前:验证APK签名状态 ==========
		System.out.println("========================================");
		System.out.println("步骤1: 注入前APK签名状态检查");
		System.out.println("========================================");
		SignatureVerifier.SignatureStatus beforeStatus = SignatureVerifier.verifySignature(apkFile);
		System.out.println(beforeStatus);
		
		// 检查是否存在受保护的签名
		if (SignatureVerifier.hasProtectedSignature(beforeStatus)) {
			System.out.println("⚠️  警告: 检测到V2/V3签名,注入操作可能会破坏签名!");
			System.out.println("   建议: 使用未签名的APK进行注入,或在注入后重新签名\n");
		} else {
			System.out.println("✓ 未检测到V2/V3签名,可以安全注入\n");
		}
		
		// ========== 执行注入操作 ==========
		System.out.println("========================================");
		System.out.println("步骤2: 执行APK信息注入");
		System.out.println("========================================");
		
		StringBuilder stringBuilder = new StringBuilder();
		for (int i = 0; i < 1000; i++) {
			stringBuilder.append("#");
		}
	
		long beginTime = System.currentTimeMillis();
		try {
			// 注意: 两次写入同一个ID会导致第一次被覆盖
			// 如需存储多个数据,请使用不同的ID
//			PayloadWriter.put(apkFile, 0x710987bd, stringBuilder.toString());
//			System.out.println("第1次注入完成 (1000个'#'字符)");

//			Map<String, String> map = new HashMap<>();
			final JSONObject map = new JSONObject();
//			map.put("bd_vid","BBBBBtest266666AAAAA");
//			map.put("customId1","customId11111111");


			map.put("appChannel","3");
			String injectString = map.toString();
//			Integer index_id = 0x710987bd;
			Integer index_id = 0x7109873d;
			PayloadWriter.put(new File(pathString), index_id, stringBuilder.toString());
//			PayloadWriter.put(apkFile, index_id, Base64.getEncoder().encodeToString(injectString.getBytes(StandardCharsets.UTF_8)));
			PayloadWriter.put(apkFile, index_id, injectString);
			System.out.println("注入完成 (JSON数据)");
			
			System.out.println("V2 注入完成, 耗时=" + (System.currentTimeMillis() - beginTime) + "ms");
			
			// 验证注入内容
			String result = PayloadReader.getString(apkFile, index_id);
			System.out.println("注入内容验证: " + (result != null ? "成功" : "失败"));
			System.out.println("读取到的数据: " + result);
//			System.out.println("读取到的数据: " + (result != null ? new String(Base64.getDecoder().decode(result), StandardCharsets.UTF_8) : ""));

		} catch (Exception e) {
			System.err.println("❌ 注入失败: " + e.getMessage());
			e.printStackTrace();
			return;
		}
		
		// ========== 注入后:验证APK签名状态 ==========
		System.out.println("\n========================================");
		System.out.println("步骤3: 注入后APK签名状态检查");
		System.out.println("========================================");
		SignatureVerifier.SignatureStatus afterStatus = SignatureVerifier.verifySignature(apkFile);
		System.out.println(afterStatus);
		
		// ========== 对比签名状态变化 ==========
		System.out.println("\n========================================");
		System.out.println("步骤4: 签名状态对比分析");
		System.out.println("========================================");
		String warningMessage = SignatureVerifier.generateWarningMessage(beforeStatus, afterStatus);
		System.out.println(warningMessage);
		
		System.out.println("========================================");
		System.out.println("注入流程完成");
		System.out.println("========================================");
	}

}
