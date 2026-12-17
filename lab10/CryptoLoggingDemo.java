import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class CryptoLoggingDemo {

    private static final String BUNDLE_BASE_NAME = "location.messages";

    private static class Utf8Control extends ResourceBundle.Control {
        @Override
        public ResourceBundle newBundle(String baseName, Locale locale, String format,
                                        ClassLoader loader, boolean reload)
                throws IllegalAccessException, InstantiationException, IOException {
            String bundleName = toBundleName(baseName, locale);
            String resourceName = toResourceName(bundleName, "properties");
            InputStream stream = null;
            if (reload) {
                URL url = loader.getResource(resourceName);
                if (url != null) {
                    URLConnection connection = url.openConnection();
                    if (connection != null) {
                        connection.setUseCaches(false);
                        stream = connection.getInputStream();
                    }
                }
            } else {
                stream = loader.getResourceAsStream(resourceName);
            }
            if (stream == null) {
                return null;
            }
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return new PropertyResourceBundle(reader);
            }
        }
    }

    private static Logger configureLogger(String logFilePath) throws IOException {
        Logger logger = Logger.getLogger("CryptoLogger");
        logger.setUseParentHandlers(false);
        // Реєстратор пропускає FINE і вище; FINER та FINEST відсікаються одразу
        logger.setLevel(Level.FINE);

        SimpleFormatter formatter = new SimpleFormatter();

        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setEncoding(StandardCharsets.UTF_8.name());
        consoleHandler.setFormatter(formatter);
        // У консоль потрапляють лише WARNING та SEVERE
        consoleHandler.setLevel(Level.WARNING);

        FileHandler fileHandler = new FileHandler(logFilePath, false);
        fileHandler.setEncoding(StandardCharsets.UTF_8.name());
        fileHandler.setFormatter(formatter);
        // У файл потрапляють INFO, WARNING та SEVERE (FINE відсікається обробником файлу)
        fileHandler.setLevel(Level.INFO);

        logger.addHandler(consoleHandler);
        logger.addHandler(fileHandler);
        return logger;
    }

    private static ResourceBundle loadBundle(Locale locale) {
        return ResourceBundle.getBundle(BUNDLE_BASE_NAME, locale, new Utf8Control());
    }

    public static void main(String[] args) throws IOException {
        configureLogger("crypto.log");
        CryptoService service = new CryptoService();

        Locale currentLocale = new Locale("uk");
        ResourceBundle bundle = loadBundle(currentLocale);

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            boolean running = true;
            while (running) {
                System.out.println(bundle.getString("menu.title"));
                System.out.println(bundle.getString("menu.encrypt"));
                System.out.println(bundle.getString("menu.demoLogs"));
                System.out.println(bundle.getString("menu.language"));
                System.out.println(bundle.getString("menu.exit"));
                System.out.print(bundle.getString("menu.choice"));

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1":
                        System.out.print(bundle.getString("prompt.text"));
                        String source = scanner.nextLine();
                        System.out.print(bundle.getString("prompt.key"));
                        String keyInput = scanner.nextLine();
                        char key = keyInput.isEmpty() ? 'K' : keyInput.charAt(0);
                        try {
                            String encrypted = service.encrypt(source, key);
                            String decrypted = service.decrypt(encrypted, key);
                            System.out.println(bundle.getString("result.source") + source);
                            System.out.println(bundle.getString("result.encrypted") + encrypted);
                            System.out.println(bundle.getString("result.decrypted") + decrypted);
                        } catch (IOException e) {
                            System.err.println(bundle.getString("error.io") + e.getMessage());
                        }
                        break;

                    case "2":
                        String sample = "Hello Java Streams";
                        String encrypted = service.encrypt(sample, 'K');
                        String decrypted = service.decrypt(encrypted, 'K');
                        System.out.println(bundle.getString("result.source") + sample);
                        System.out.println(bundle.getString("result.encrypted") + encrypted);
                        System.out.println(bundle.getString("result.decrypted") + decrypted);

                        service.encrypt("", 'K');
                        try {
                            service.decrypt(null, 'K');
                        } catch (IllegalArgumentException ignored) {
                            // Помилку вже зафіксовано системою логування
                        }
                        System.out.println(bundle.getString("demo.done"));
                        break;

                    case "3":
                        System.out.println(bundle.getString("lang.title"));
                        System.out.println(bundle.getString("lang.uk"));
                        System.out.println(bundle.getString("lang.en"));
                        System.out.print(bundle.getString("menu.choice"));
                        String langChoice = scanner.nextLine().trim();
                        if ("2".equals(langChoice)) {
                            currentLocale = Locale.ENGLISH;
                        } else if ("1".equals(langChoice)) {
                            currentLocale = new Locale("uk");
                        } else {
                            System.out.println(bundle.getString("menu.invalid"));
                            break;
                        }
                        bundle = loadBundle(currentLocale);
                        System.out.println(bundle.getString("lang.changed"));
                        break;

                    case "0":
                        running = false;
                        System.out.println(bundle.getString("bye"));
                        break;

                    default:
                        System.out.println(bundle.getString("menu.invalid"));
                }
            }
        }
    }
}
