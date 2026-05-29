package top.asimov.sparrow.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Properties;

@Data
@Configuration
public class StorageConfig {

    @Value("${storage.apk-path:${user.home}/.sparrow/apks}")
    private String apkPath;

    @Value("${storage.download-url-prefix:/api/file/download}")
    private String downloadUrlPrefix;

    private static final String CONFIG_FILE = ".sparrow" + File.separator + "storage.properties";

    @PostConstruct
    public void init() {
        String userHome = System.getProperty("user.home");
        File sparrowHome = new File(userHome, ".sparrow");
        if (!sparrowHome.exists()) {
            sparrowHome.mkdirs();
        }

        File dataDir = new File(sparrowHome, "data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        // 尝试从持久化配置中读取 apkPath
        loadConfig();

        File apkDir = new File(apkPath);
        if (!apkDir.exists()) {
            apkDir.mkdirs();
        }

        String tempPath = userHome + "/.sparrow/temp";
        File tempDir = new File(tempPath);
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }
    }

    /**
     * 从配置文件加载存储路径
     */
    private void loadConfig() {
        try {
            String userHome = System.getProperty("user.home");
            File configFile = new File(userHome, CONFIG_FILE);
            if (configFile.exists()) {
                Properties props = new Properties();
                try (FileReader reader = new FileReader(configFile)) {
                    props.load(reader);
                }
                String savedApkPath = props.getProperty("apkPath");
                if (savedApkPath != null && !savedApkPath.isEmpty()) {
                    this.apkPath = savedApkPath;
                }
            }
        } catch (Exception e) {
            // 读取失败，使用默认值
            System.err.println("Failed to load storage config: " + e.getMessage());
        }
    }

    /**
     * 保存存储路径到配置文件
     */
    public void saveConfig() {
        try {
            String userHome = System.getProperty("user.home");
            File configFile = new File(userHome, CONFIG_FILE);
            Properties props = new Properties();
            props.setProperty("apkPath", this.apkPath);
            try (FileWriter writer = new FileWriter(configFile)) {
                props.store(writer, "Sparrow storage configuration");
            }
        } catch (Exception e) {
            System.err.println("Failed to save storage config: " + e.getMessage());
        }
    }
}
