package top.asimov.sparrow.config;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
public class DirectoryInitializer {

    public static BeanFactoryPostProcessor directoryInitializer() {
        return beanFactory -> {
            String userHome = System.getProperty("user.home");
            File sparrowHome = new File(userHome, ".sparrow");

            // Create .sparrow home directory
            if (!sparrowHome.exists()) {
                sparrowHome.mkdirs();
            }

            // Create data subdirectory (for SQLite database)
            File dataDir = new File(sparrowHome, "data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }

            // Create apk storage directory
            File apkDir = new File(sparrowHome, "apks");
            if (!apkDir.exists()) {
                apkDir.mkdirs();
            }

            // Create temp directory
            File tempDir = new File(sparrowHome, "temp");
            if (!tempDir.exists()) {
                tempDir.mkdirs();
            }

            System.out.println("[Sparrow] Storage directories initialized at: " + sparrowHome.getAbsolutePath());
        };
    }
}
