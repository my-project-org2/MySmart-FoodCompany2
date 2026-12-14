package pk1.PersistenceLayer;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** Local account storage; never stores plaintext passwords. */
public final class AccountRepository {
    private final Path file = Path.of(System.getProperty("smartfood.accounts.file",
            Path.of(System.getProperty("user.home"), ".smartfood", "accounts.properties").toString())).toAbsolutePath();

    public Properties load() {
        Properties data = new Properties();
        if (Files.notExists(file)) return data;
        try (InputStream in = Files.newInputStream(file)) {
            data.load(in);
            return data;
        } catch (IOException e) { throw new UncheckedIOException("Cannot read accounts", e); }
    }

    public void save(Properties data) {
        Path temp = null;
        try {
            Files.createDirectories(file.getParent());
            temp = Files.createTempFile(file.getParent(), "accounts-", ".tmp");
            try (OutputStream out = Files.newOutputStream(temp)) { data.store(out, "Smart Food Delivery accounts"); }
            try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) { throw new UncheckedIOException("Cannot save accounts", e); }
        finally { if (temp != null) try { Files.deleteIfExists(temp); } catch (IOException ignored) {} }
    }
}
