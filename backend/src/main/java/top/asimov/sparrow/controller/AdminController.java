package top.asimov.sparrow.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.util.SaResult;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import top.asimov.sparrow.config.StorageConfig;
import top.asimov.sparrow.constant.Role;

@RestController
@RequestMapping("/api/admin")
@SaCheckRole(Role.ADMIN)
public class AdminController {

  @Value("${spring.datasource.url}")
  private String dbUrl;

  @Autowired
  private StorageConfig storageConfig;

  /**
   * 获取当前存储路径
   */
  @GetMapping("/storage-path")
  public SaResult getStoragePath() {
    Map<String, String> result = new HashMap<>();
    result.put("apkPath", storageConfig.getApkPath());
    return SaResult.data(result);
  }

  /**
   * 设置存储路径
   */
  @PostMapping("/storage-path")
  public SaResult setStoragePath(@RequestBody Map<String, String> request) {
    String newPath = request.get("apkPath");
    if (newPath == null || newPath.trim().isEmpty()) {
      return SaResult.error("存储路径不能为空");
    }
    // Create directory if not exists
    File dir = new File(newPath);
    if (!dir.exists()) {
      dir.mkdirs();
    }
    // 设置并持久化
    storageConfig.setApkPath(newPath);
    storageConfig.saveConfig();
    return SaResult.ok("存储路径已更新");
  }

  /**
   * 打开目录或选中文件
   */
  @GetMapping("/open-directory")
  public SaResult openDirectory(@RequestParam("path") String path,
                                 @RequestParam(value = "selectFile", required = false, defaultValue = "false") boolean selectFile) {
    File file = new File(path);
    if (!file.exists()) {
      return SaResult.error("路径不存在: " + path);
    }
    try {
      if (System.getProperty("os.name").toLowerCase().contains("win")) {
        if (selectFile && file.isFile()) {
          // explorer /select,"path" - opens explorer and selects the file
          Runtime.getRuntime().exec(new String[]{"explorer.exe", "/select," + file.getAbsolutePath()});
        } else {
          Runtime.getRuntime().exec(new String[]{"explorer.exe", file.isDirectory() ? file.getAbsolutePath() : file.getParent()});
        }
      } else if (System.getProperty("os.name").toLowerCase().contains("mac")) {
        if (selectFile && file.isFile()) {
          Runtime.getRuntime().exec(new String[]{"open", "-R", file.getAbsolutePath()});
        } else {
          Runtime.getRuntime().exec(new String[]{"open", file.isDirectory() ? file.getAbsolutePath() : file.getParent()});
        }
      } else {
        Runtime.getRuntime().exec(new String[]{"xdg-open", file.isDirectory() ? file.getAbsolutePath() : file.getParent()});
      }
      return SaResult.ok();
    } catch (IOException e) {
      return SaResult.error("打开失败: " + e.getMessage());
    }
  }

  /**
   * 打开系统目录选择对话框
   * 使用 PowerShell 的 FolderBrowserDialog
   */
  @SaIgnore
  @GetMapping("/select-directory")
  public SaResult selectDirectory(@RequestParam(value = "defaultPath", required = false) String defaultPath) {
    try {
      String psScript;
      if (defaultPath != null && !defaultPath.isEmpty()) {
        psScript = String.format(
          "Add-Type -AssemblyName System.Windows.Forms; " +
          "$dialog = New-Object System.Windows.Forms.FolderBrowserDialog; " +
          "$dialog.Description = '请选择渠道包存储目录'; " +
          "$dialog.SelectedPath = '%s'; " +
          "$dialog.ShowNewFolderButton = $true; " +
          "if($dialog.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) { $dialog.SelectedPath } else { 'CANCELLED' }",
          defaultPath.replace("\\", "\\\\").replace("'", "''")
        );
      } else {
        psScript = "Add-Type -AssemblyName System.Windows.Forms; " +
                   "$dialog = New-Object System.Windows.Forms.FolderBrowserDialog; " +
                   "$dialog.Description = '请选择渠道包存储目录'; " +
                   "$dialog.ShowNewFolderButton = $true; " +
                   "if($dialog.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) { $dialog.SelectedPath } else { 'CANCELLED' }";
      }

      ProcessBuilder pb = new ProcessBuilder("powershell.exe", "-NoProfile", "-Command", psScript);
      pb.redirectErrorStream(true);
      Process process = pb.start();

      java.io.BufferedReader reader = new java.io.BufferedReader(
        new java.io.InputStreamReader(process.getInputStream(), java.nio.charset.StandardCharsets.UTF_8)
      );
      String result = reader.readLine();
      process.waitFor();
      reader.close();

      if (result == null || "CANCELLED".equals(result)) {
        return SaResult.error("用户取消了选择");
      }

      Map<String, String> data = new HashMap<>();
      data.put("path", result);
      return SaResult.data(data);
    } catch (Exception e) {
      return SaResult.error("选择目录失败: " + e.getMessage());
    }
  }

  @PostMapping("/import-mysql")
  public SaResult importMySQL(@RequestBody Map<String, String> request) {
    String sql = request.get("sql");
    if (sql == null || sql.isEmpty()) {
      return SaResult.error("SQL 内容不能为空");
    }

    try {
      // Parse MySQL SQL
      List<String> tables = new ArrayList<>();
      List<String> insertStatements = new ArrayList<>();

      // Extract CREATE TABLE statements
      Pattern createPattern = Pattern.compile("CREATE TABLE\\s+`?(\\w+)`?\\s*\\(", Pattern.CASE_INSENSITIVE);
      Matcher createMatcher = createPattern.matcher(sql);
      while (createMatcher.find()) {
        tables.add(createMatcher.group(1));
      }

      // Extract INSERT statements
      Pattern insertPattern = Pattern.compile("INSERT INTO\\s+`?(\\w+)`?\\s*VALUES\\s*\\(([^)]+)\\)", Pattern.CASE_INSENSITIVE);
      Matcher insertMatcher = insertPattern.matcher(sql);
      while (insertMatcher.find()) {
        insertStatements.add(insertMatcher.group(0));
      }

      // Connect to SQLite and execute
      try (Connection conn = DriverManager.getConnection(dbUrl)) {
        Statement stmt = conn.createStatement();

        // Disable foreign keys during import
        stmt.execute("PRAGMA foreign_keys = OFF");

        // Clear existing data from tables
        for (String table : tables) {
          try {
            stmt.execute("DELETE FROM " + table);
          } catch (Exception e) {
            // Table might not exist, ignore
          }
        }

        // Execute INSERT statements (simplified conversion)
        int successCount = 0;
        for (String insertSql : insertStatements) {
          try {
            // Convert MySQL syntax to SQLite
            String sqliteSql = convertMySQLToSQLite(insertSql);
            stmt.execute(sqliteSql);
            successCount++;
          } catch (Exception e) {
            // Log error but continue
            System.err.println("Failed to execute: " + insertSql + " - " + e.getMessage());
          }
        }

        stmt.execute("PRAGMA foreign_keys = ON");

        Map<String, Object> result = new HashMap<>();
        result.put("tables", tables);
        result.put("insertCount", successCount);

        return SaResult.ok().setData(result).setMsg("导入成功");
      }
    } catch (Exception e) {
      e.printStackTrace();
      return SaResult.error("导入失败: " + e.getMessage());
    }
  }

  private String convertMySQLToSQLite(String mysqlSql) {
    // Simple conversions
    String sqliteSql = mysqlSql;

    // Remove MySQL-specific comments
    sqliteSql = sqliteSql.replaceAll("/\\*.*?\\*/", "");

    // Convert NOW() to datetime('now')
    sqliteSql = sqliteSql.replaceAll("(?i)NOW\\(\\)", "datetime('now')");

    // Convert TRUE/FALSE to 1/0
    sqliteSql = sqliteSql.replaceAll("(?i)\\bTRUE\\b", "1");
    sqliteSql = sqliteSql.replaceAll("(?i)\\bFALSE\\b", "0");

    // Fix non-standard JSON like {appChannel: 2} to {"appChannel": "2"}
    // This handles cases where MySQL JSON was exported without proper quotes
    sqliteSql = fixNonStandardJsonInSql(sqliteSql);

    return sqliteSql;
  }

  /**
   * Fix non-standard JSON in SQL values
   * Converts {key: value} to {"key": "value"} format
   */
  private String fixNonStandardJsonInSql(String sql) {
    // Pattern to match JSON-like objects in SQL values: '{key: value}' or '{"key": "value"}'
    Pattern jsonPattern = Pattern.compile("'\\{([^}]+)\\}'");
    Matcher matcher = jsonPattern.matcher(sql);
    StringBuffer sb = new StringBuffer();

    while (matcher.find()) {
      String jsonContent = matcher.group(1);
      // Fix unquoted keys: key: -> "key":
      String fixed = jsonContent.replaceAll("(\\w+)\\s*:", "\"$1\":");
      // Fix single quotes to double quotes
      fixed = fixed.replace("'", "\"");
      matcher.appendReplacement(sb, "'{" + fixed + "}'");
    }
    matcher.appendTail(sb);

    return sb.toString();
  }

  /**
   * 获取保存的用户名密码
   * 从 ~/.sparrow/credentials.properties 读取
   */
  @SaIgnore
  @GetMapping("/credentials")
  public SaResult getCredentials() {
    try {
      String userHome = System.getProperty("user.home");
      File credFile = new File(userHome, ".sparrow" + File.separator + "credentials.properties");
      if (!credFile.exists()) {
        Map<String, Object> data = new HashMap<>();
        data.put("saved", false);
        return SaResult.data(data);
      }
      Properties props = new Properties();
      try (FileReader reader = new FileReader(credFile)) {
        props.load(reader);
      }
      String username = props.getProperty("username");
      String password = props.getProperty("password");
      if (username != null && !username.isEmpty() && password != null && !password.isEmpty()) {
        Map<String, Object> data = new HashMap<>();
        data.put("saved", true);
        data.put("username", username);
        data.put("password", password);
        return SaResult.data(data);
      }
      Map<String, Object> data = new HashMap<>();
      data.put("saved", false);
      return SaResult.data(data);
    } catch (Exception e) {
      Map<String, Object> data = new HashMap<>();
      data.put("saved", false);
      return SaResult.data(data);
    }
  }

  /**
   * 保存用户名密码
   * 写入 ~/.sparrow/credentials.properties
   */
  @SaIgnore
  @PostMapping("/credentials")
  public SaResult saveCredentials(@RequestBody Map<String, String> request) {
    String username = request.get("username");
    String password = request.get("password");
    String action = request.get("action"); // "save" or "clear"

    try {
      String userHome = System.getProperty("user.home");
      File dir = new File(userHome, ".sparrow");
      if (!dir.exists()) {
        dir.mkdirs();
      }
      File credFile = new File(dir, "credentials.properties");

      if ("clear".equals(action)) {
        credFile.delete();
        return SaResult.ok("已清除保存的密码");
      }

      if (username == null || username.isEmpty()) {
        return SaResult.error("用户名不能为空");
      }

      Properties props = new Properties();
      props.setProperty("username", username);
      if (password != null) {
        props.setProperty("password", password);
      }
      try (FileWriter writer = new FileWriter(credFile)) {
        props.store(writer, "Sparrow saved credentials");
      }
      return SaResult.ok("密码已保存");
    } catch (Exception e) {
      return SaResult.error("保存失败: " + e.getMessage());
    }
  }
}
