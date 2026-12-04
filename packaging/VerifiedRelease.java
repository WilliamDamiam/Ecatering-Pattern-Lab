import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.module.ModuleFinder;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.CodeSigner;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/** Launch this trusted source file outside the application JAR. */
public final class VerifiedRelease {
    private static final String APPLICATION = "vn.edu.patterrnsdemo/vn.edu.patterrnsdemo.App";
    private static final String APP_CLASS = "vn/edu/patterrnsdemo/App.class";
    private static final long MAX_JAR_SIZE = 64L * 1024 * 1024;
    private static final long MAX_EXPANDED_SIZE = 128L * 1024 * 1024;
    private static final int MAX_METADATA_SIZE = 1024 * 1024;
    private static final int MAX_ENTRIES = 4096;
    private static final Pattern SIGNATURE_FILE = Pattern.compile("META-INF/([A-Z0-9_-]{1,8})\\.SF");
    private static final Pattern SIGNATURE_BLOCK = Pattern.compile("META-INF/([A-Z0-9_-]{1,8})\\.(RSA|EC|DSA)");

    public static void main(String[] args) {
        if (args.length != 3 || (!args[0].equals("verify") && !args[0].equals("launch"))) {
            System.err.println("Usage: java packaging/VerifiedRelease.java <verify|launch> <app.jar> <certificate SHA-256>");
            System.exit(2);
        }
        try {
            boolean launch = args[0].equals("launch");
            byte[] pin = parsePin(args[2]);
            int status = run(Path.of(args[1]), pin, launch);
            if (status != 0) {
                System.exit(status);
            }
        } catch (IOException | GeneralSecurityException | IllegalArgumentException | SecurityException failure) {
            System.err.println("Release rejected: " + failure.getMessage());
            System.exit(1);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            System.exit(130);
        }
    }

    private static byte[] parsePin(String value) {
        String hex = value.replace(":", "");
        if (hex.length() != 64) {
            throw new IllegalArgumentException("Expected a SHA-256 certificate fingerprint (64 hex digits).");
        }
        return HexFormat.of().parseHex(hex);
    }

    private static int run(Path source, byte[] pin, boolean launch)
            throws IOException, GeneralSecurityException, InterruptedException {
        if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("The source must be a regular JAR file.");
        }
        Path temp = Files.createTempDirectory("ecatering-release-");
        Path snapshot = temp.resolve("release.jar");
        try {
            try (InputStream in = Files.newInputStream(source, LinkOption.NOFOLLOW_LINKS);
                 OutputStream out = Files.newOutputStream(snapshot, StandardOpenOption.CREATE_NEW)) {
                copyBounded(in, out, MAX_JAR_SIZE);
            }
            verify(snapshot, pin);
            System.out.println("Release verified with the trusted certificate.");
            return launch ? launch(snapshot) : 0;
        } finally {
            Files.deleteIfExists(snapshot);
            Files.deleteIfExists(temp);
        }
    }

    private static void verify(Path snapshot, byte[] pin) throws IOException, GeneralSecurityException {
        try (var jar = new JarFile(snapshot.toFile(), true, ZipFile.OPEN_READ, JarFile.baseVersion())) {
            if (jar.size() > MAX_ENTRIES) {
                throw new SecurityException("Too many JAR entries.");
            }
            var names = new HashSet<String>();
            var payload = new HashSet<String>();
            JarEntry signature = null;
            String signatureName = null;
            String blockName = null;
            var entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                checkName(name, entry.isDirectory(), names);
                if (entry.isDirectory()) {
                    continue;
                }
                if (name.equals(JarFile.MANIFEST_NAME)) {
                    checkMetadataSize(entry);
                    continue;
                }
                var sf = SIGNATURE_FILE.matcher(name);
                var block = SIGNATURE_BLOCK.matcher(name);
                if (sf.matches()) {
                    if (signature != null) {
                        throw new SecurityException("Expected exactly one signature file.");
                    }
                    checkMetadataSize(entry);
                    signature = entry;
                    signatureName = sf.group(1);
                } else if (block.matches()) {
                    if (blockName != null) {
                        throw new SecurityException("Expected exactly one signature block.");
                    }
                    checkMetadataSize(entry);
                    blockName = block.group(1);
                } else {
                    rejectUnsupportedSigningMetadata(name);
                    payload.add(name);
                }
            }
            if (signatureName == null || !signatureName.equals(blockName)) {
                throw new SecurityException("Missing or mismatched JDK signature files.");
            }
            verifyManifest(jar, signature, payload);

            long remaining = MAX_EXPANDED_SIZE;
            for (String name : payload) {
                JarEntry entry = jar.getJarEntry(name);
                try (InputStream in = jar.getInputStream(entry)) {
                    // JDK signature verification completes after the whole entry has been read.
                    remaining -= copyBounded(in, OutputStream.nullOutputStream(), remaining);
                }
                verifySigner(entry.getCodeSigners(), pin, name);
            }
        }
    }

    private static void checkName(String name, boolean directory, Set<String> names) {
        String path = directory ? name.substring(0, name.length() - 1) : name;
        if (path.contains("\\") || path.contains(":") || path.codePoints().anyMatch(Character::isISOControl)) {
            throw new SecurityException("Unsupported JAR entry name.");
        }
        for (String segment : path.split("/", -1)) {
            if (segment.isEmpty() || segment.equals(".") || segment.equals("..")) {
                throw new SecurityException("Unsupported JAR entry path.");
            }
        }
        String normalized = path.toUpperCase(Locale.ROOT);
        if (!names.add(normalized) || normalized.startsWith("META-INF/VERSIONS/")) {
            throw new SecurityException("Duplicate or versioned JAR entry: " + name);
        }
    }

    private static void rejectUnsupportedSigningMetadata(String name) {
        String upper = name.toUpperCase(Locale.ROOT);
        if (!upper.startsWith("META-INF/") || upper.indexOf('/', "META-INF/".length()) >= 0) {
            return;
        }
        if (upper.equals(JarFile.MANIFEST_NAME) || upper.startsWith("META-INF/SIG-")
                || upper.endsWith(".SF") || upper.endsWith(".RSA") || upper.endsWith(".EC")
                || upper.endsWith(".DSA")) {
            throw new SecurityException("Unsupported JAR signature metadata.");
        }
    }

    private static void verifyManifest(JarFile jar, JarEntry signature, Set<String> payload)
            throws IOException, GeneralSecurityException {
        JarEntry entry = jar.getJarEntry(JarFile.MANIFEST_NAME);
        if (entry == null || !payload.contains("module-info.class") || !payload.contains(APP_CLASS)) {
            throw new SecurityException("Not an E-Catering modular release JAR.");
        }
        var attributes = new Manifest(new ByteArrayInputStream(readMetadata(jar, signature)))
                .getMainAttributes();
        String digest = attributes.getValue("SHA-256-Digest-Manifest");
        byte[] manifest = readMetadata(jar, entry);
        if (digest == null || !MessageDigest.isEqual(Base64.getDecoder().decode(digest),
                MessageDigest.getInstance("SHA-256").digest(manifest))) {
            throw new SecurityException("The signature must cover the complete SHA-256 manifest.");
        }
        Manifest contents = jar.getManifest();
        if (!contents.getEntries().keySet().equals(payload)) {
            throw new SecurityException("The signed manifest and archive payload differ.");
        }
        var main = contents.getMainAttributes();
        if (main.getValue("Class-Path") != null || main.getValue("Launcher-Agent-Class") != null
                || jar.isMultiRelease()) {
            throw new SecurityException("Unsupported alternate launcher or class path in release JAR.");
        }
    }

    private static byte[] readMetadata(JarFile jar, JarEntry entry) throws IOException {
        try (InputStream in = jar.getInputStream(entry);
             var out = new ByteArrayOutputStream()) {
            copyBounded(in, out, MAX_METADATA_SIZE);
            return out.toByteArray();
        }
    }

    private static void checkMetadataSize(JarEntry entry) {
        if (entry.getSize() < 0 || entry.getSize() > MAX_METADATA_SIZE) {
            throw new SecurityException("JAR signature metadata exceeds the size limit.");
        }
    }

    private static void verifySigner(CodeSigner[] signers, byte[] pin, String name)
            throws GeneralSecurityException {
        if (signers == null || signers.length != 1
                || !(signers[0].getSignerCertPath().getCertificates().getFirst() instanceof X509Certificate cert)
                || !MessageDigest.isEqual(pin, MessageDigest.getInstance("SHA-256").digest(cert.getEncoded()))) {
            throw new SecurityException("Entry is unsigned or signed by a different certificate: " + name);
        }
        cert.checkValidity();
        boolean[] usage = cert.getKeyUsage();
        var extended = cert.getExtendedKeyUsage();
        if ((usage != null && (usage.length == 0 || !usage[0]))
                || (extended != null && !extended.contains("1.3.6.1.5.5.7.3.3") && !extended.contains("2.5.29.37.0"))) {
            throw new SecurityException("The pinned certificate does not allow code signing.");
        }
    }

    private static long copyBounded(InputStream in, OutputStream out, long limit) throws IOException {
        byte[] buffer = new byte[8192];
        long total = 0;
        for (int count; (count = in.read(buffer)) != -1; ) {
            total += count;
            if (total > limit) {
                throw new IOException("Release exceeds the size limit.");
            }
            out.write(buffer, 0, count);
        }
        return total;
    }

    private static int launch(Path snapshot) throws IOException, InterruptedException {
        ModuleFinder modules = ModuleFinder.ofSystem();
        if (modules.find("javafx.controls").isEmpty() || modules.find("javafx.fxml").isEmpty()) {
            throw new IOException("Launch requires JDK 26 with JavaFX installed in the runtime.");
        }
        String binary = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        Path executable = Path.of(System.getProperty("java.home"), "bin", binary);
        String modulePath = snapshot.toAbsolutePath().toString();
        if (modulePath.indexOf(File.pathSeparatorChar) >= 0) {
            throw new IOException("The temporary directory path contains the module path delimiter.");
        }
        var process = new ProcessBuilder(executable.toString(), "--enable-native-access=javafx.graphics",
                "--module-path", modulePath, "-m", APPLICATION).inheritIO();
        process.directory(snapshot.toAbsolutePath().getParent().toFile());
        process.environment().keySet().removeIf(key -> switch (key.toUpperCase(Locale.ROOT)) {
            case "JDK_JAVA_OPTIONS", "JAVA_TOOL_OPTIONS", "_JAVA_OPTIONS", "CLASSPATH" -> true;
            default -> false;
        });
        Process child = process.start();
        try {
            return child.waitFor();
        } catch (InterruptedException interrupted) {
            child.destroy();
            throw interrupted;
        }
    }
}
