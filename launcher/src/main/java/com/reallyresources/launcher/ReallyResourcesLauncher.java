package com.reallyresources.launcher;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.util.Locale;
import java.util.Comparator;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.util.concurrent.CompletableFuture;
import java.nio.charset.StandardCharsets;

public final class ReallyResourcesLauncher {
    private static final String MC_VERSION = "26.1.2";
    private static final String FABRIC_META = "https://meta.fabricmc.net";
    private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    private final JFrame frame = new JFrame("Really Resources");
    private final JTextField directory = new JTextField(defaultGameDir().toString());
    private final JLabel status = new JLabel("Клиент готов к запуску");
    private final JProgressBar progress = new JProgressBar();
    private final JButton play = new JButton("ИГРАТЬ");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReallyResourcesLauncher().show());
    }

    private void show() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(820, 680));
        frame.setSize(940, 760);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(buildUi());
        play.addActionListener(e -> playClient());
        frame.setVisible(true);
    }

    private JPanel buildUi() {
        JPanel root = new JPanel(new BorderLayout(22, 18));
        root.setBackground(new Color(10, 12, 19));
        root.setBorder(new EmptyBorder(25, 30, 24, 30));

        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(false);
        header.add(new Avatar(), BorderLayout.WEST);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("REALLY RESOURCES");
        brand.setForeground(new Color(255, 119, 43));
        brand.setFont(new Font("Segoe UI", Font.BOLD, 30));
        JLabel subtitle = new JLabel("CLIENT  •  MINECRAFT " + MC_VERSION + "  •  FABRIC");
        subtitle.setForeground(new Color(160, 174, 198));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titles.add(Box.createVerticalStrut(12));
        titles.add(brand);
        titles.add(Box.createVerticalStrut(7));
        titles.add(subtitle);
        header.add(titles, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(27, 0, 10, 0));

        JPanel card = new JPanel();
        card.setBackground(new Color(20, 25, 38));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(48, 57, 78), 1),
                new EmptyBorder(22, 22, 22, 22)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel profile = new JLabel("ИГРОВОЙ ПРОФИЛЬ");
        profile.setForeground(new Color(238, 242, 250));
        profile.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(profile);
        card.add(Box.createVerticalStrut(13));

        JPanel pathRow = new JPanel(new BorderLayout(10, 0));
        pathRow.setOpaque(false);
        directory.setBackground(new Color(31, 39, 55));
        directory.setForeground(Color.WHITE);
        directory.setCaretColor(Color.WHITE);
        directory.setBorder(new EmptyBorder(11, 12, 11, 12));
        JButton browse = new JButton("ОБЗОР");
        styleSmall(browse);
        browse.addActionListener(e -> chooseDirectory());
        pathRow.add(directory, BorderLayout.CENTER);
        pathRow.add(browse, BorderLayout.EAST);
        card.add(pathRow);
        card.add(Box.createVerticalStrut(18));

        JLabel note = new JLabel("<html><div style='width:650px'>Лаунчер подготовит отдельную копию Minecraft с Fabric и модом Really Resources. При первом запуске откроется официальный Minecraft Launcher для входа в аккаунт Microsoft. Выбери профиль Fabric " + MC_VERSION + " и нажми «Играть».</div></html>");
        note.setForeground(new Color(164, 178, 202));
        note.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(note);
        card.add(Box.createVerticalStrut(22));

        play.setAlignmentX(Component.LEFT_ALIGNMENT);
        play.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        play.setPreferredSize(new Dimension(300, 54));
        play.setFocusPainted(false);
        play.setBackground(new Color(255, 119, 43));
        play.setForeground(Color.WHITE);
        play.setFont(new Font("Segoe UI", Font.BOLD, 17));
        play.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        card.add(play);
        card.add(Box.createVerticalStrut(19));

        progress.setStringPainted(true);
        progress.setString("Ожидание");
        progress.setForeground(new Color(255, 119, 43));
        progress.setBackground(new Color(35, 43, 60));
        progress.setBorderPainted(false);
        card.add(progress);
        card.add(Box.createVerticalStrut(10));
        status.setForeground(new Color(205, 215, 232));
        status.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        card.add(status);

        center.add(card);
        center.add(Box.createVerticalStrut(18));
        JLabel hint = new JLabel("Отдельная игровая папка — обычный .minecraft не изменяется.");
        hint.setForeground(new Color(104, 119, 145));
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        center.add(hint);
        JTabbedPane managers = new JTabbedPane();
        managers.setFont(new Font("Segoe UI", Font.BOLD, 13));
        managers.addTab("МОДЫ", createManagerPanel(true));
        managers.addTab("РЕСУРСПАКИ", createManagerPanel(false));
        center.add(Box.createVerticalStrut(18));
        managers.setPreferredSize(new Dimension(850, 245));
        managers.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        center.add(managers);
        root.add(center, BorderLayout.CENTER);

        JLabel footer = new JLabel("REALLY RESOURCES  /  INDEPENDENT FABRIC CLIENT");
        footer.setForeground(new Color(85, 98, 121));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private static final class Avatar extends JComponent {
        Avatar() { setPreferredSize(new Dimension(112, 78)); setMinimumSize(getPreferredSize()); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 57));
            // Transparent logo treatment: no dark tile or badge behind the mark.
            g.setColor(new Color(112, 47, 21));
            g.drawString("RV", 8, 61);
            g.setColor(new Color(255, 119, 43));
            g.drawString("R", 5, 57);
            g.setColor(new Color(248, 242, 232));
            g.drawString("V", 43, 57);
            g.setStroke(new BasicStroke(1.7f));
            g.setColor(new Color(255, 119, 43));
            g.draw(new Line2D.Float(14, 65, 75, 65));
            g.dispose();
        }
    }


    private JPanel createManagerPanel(boolean mods) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 25, 38));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> files = new JList<>(model);
        files.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        files.setBackground(new Color(31, 39, 55));
        files.setForeground(new Color(235, 240, 248));
        files.setSelectionBackground(new Color(112, 63, 42));
        JScrollPane scroll = new JScrollPane(files);
        panel.add(scroll, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        JButton add = new JButton(mods ? "ДОБАВИТЬ .JAR" : "ДОБАВИТЬ .ZIP");
        JButton remove = new JButton("УДАЛИТЬ");
        JButton open = new JButton("ОТКРЫТЬ ПАПКУ");
        styleSmall(add); styleSmall(remove); styleSmall(open);
        actions.add(add); actions.add(remove); actions.add(open);
        panel.add(actions, BorderLayout.SOUTH);

        Runnable refresh = () -> {
            model.clear();
            try {
                Path folder = managerFolder(mods);
                Files.createDirectories(folder);
                try (var stream = Files.list(folder)) {
                    stream.filter(Files::isRegularFile)
                        .filter(p -> mods ? p.toString().toLowerCase(Locale.ROOT).endsWith(".jar") : p.toString().toLowerCase(Locale.ROOT).endsWith(".zip"))
                        .sorted(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)))
                        .forEach(p -> model.addElement(p.getFileName().toString()));
                }
            } catch (Exception ex) { status.setText("Ошибка списка файлов: " + ex.getMessage()); }
        };
        add.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setMultiSelectionEnabled(true);
            chooser.setFileFilter(new FileNameExtensionFilter(mods ? "Fabric mods (*.jar)" : "Resource packs (*.zip)", mods ? new String[]{"jar"} : new String[]{"zip"}));
            if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return;
            try {
                Path folder = managerFolder(mods);
                Files.createDirectories(folder);
                int copied = 0;
                for (File selected : chooser.getSelectedFiles()) {
                    String lower = selected.getName().toLowerCase(Locale.ROOT);
                    if (mods ? !lower.endsWith(".jar") : !lower.endsWith(".zip")) continue;
                    Files.copy(selected.toPath(), folder.resolve(selected.getName()), StandardCopyOption.REPLACE_EXISTING);
                    copied++;
                }
                refresh.run();
                status.setText("Добавлено файлов: " + copied + ". Для модов перезапусти игру; ресурспаки включи в настройках.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
        remove.addActionListener(e -> {
            String selected = files.getSelectedValue();
            if (selected == null) return;
            if (JOptionPane.showConfirmDialog(frame, "Удалить " + selected + "?", "Подтверждение", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try { Files.deleteIfExists(managerFolder(mods).resolve(selected)); refresh.run(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(frame, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE); }
        });
        open.addActionListener(e -> {
            try {
                Path folder = managerFolder(mods);
                Files.createDirectories(folder);
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(folder.toFile());
            } catch (Exception ex) { JOptionPane.showMessageDialog(frame, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE); }
        });
        refresh.run();
        return panel;
    }

    private Path managerFolder(boolean mods) {
        return normalizeGameDir(Path.of(directory.getText())).resolve(mods ? "mods" : "resourcepacks");
    }

    private Path normalizeGameDir(Path selected) {
        Path path = selected.toAbsolutePath().normalize();
        Path name = path.getFileName();
        if (name != null && name.toString().startsWith("fabric-loader-") && path.getParent() != null
                && path.getParent().getFileName().toString().equalsIgnoreCase("versions")) return path.getParent().getParent();
        if (name != null && name.toString().equalsIgnoreCase("versions") && path.getParent() != null) return path.getParent();
        return path;
    }

    private void styleSmall(JButton b) {
        b.setFocusPainted(false);
        b.setBackground(new Color(43, 53, 73));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
    }

    private void chooseDirectory() {
        JFileChooser chooser = new JFileChooser(directory.getText());
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            directory.setText(chooser.getSelectedFile().toPath().toString());
        }
    }

    private void playClient() {
        play.setEnabled(false);
        if (isClientInstalled()) {
            launchCopy();
            play.setEnabled(true);
            return;
        }
        installFabric();
    }

    private boolean isClientInstalled() {
        try {
            Path gameDir = normalizeGameDir(Path.of(directory.getText()));
            Path mod = gameDir.resolve("mods/really-resources-client.jar");
            Path versions = gameDir.resolve("versions");
            if (!Files.isRegularFile(mod) || !Files.isDirectory(versions)) return false;
            try (var entries = Files.list(versions)) {
                return entries.anyMatch(p -> p.getFileName().toString().startsWith("fabric-loader-")
                        && Files.isRegularFile(p.resolve(p.getFileName() + ".json"))
                        && Files.isRegularFile(p.resolve(p.getFileName() + ".jar")));
            }
        } catch (Exception ignored) {
            return false;
        }
    }

    private void installFabric() {
        progress.setValue(0);
        progress.setString("Подготовка");
        setStatus("Подготавливаю отдельную копию Minecraft…", 5);
        CompletableFuture.runAsync(() -> {
            boolean installed = false;
            try {
                Path gameDir = normalizeGameDir(Path.of(directory.getText()));
                directory.setText(gameDir.toString());
                Files.createDirectories(gameDir);
                setStatus("Получаю совместимую версию Fabric Loader…", 10);
                String loader = latestLoader();
                Path installer = Files.createTempFile("rr-fabric-installer-", ".jar");
                try {
                    download("https://maven.fabricmc.net/net/fabricmc/fabric-installer/1.1.2/fabric-installer-1.1.2.jar", installer);
                    setStatus("Устанавливаю Fabric для Minecraft " + MC_VERSION + "…", 45);
                    Process process = new ProcessBuilder(javaExecutable(), "-jar", installer.toString(), "client",
                            "-dir", gameDir.toString(), "-mcversion", MC_VERSION, "-loader", loader, "-downloadMinecraft")
                            .redirectErrorStream(true).start();
                    String output;
                    try (InputStream in = process.getInputStream()) { output = new String(in.readAllBytes(), StandardCharsets.UTF_8); }
                    int exit = process.waitFor();
                    if (exit != 0) {
                        String details = output.replaceAll("\\u001B\\[[;\\d]*m", "").trim();
                        if (details.length() > 1800) details = details.substring(details.length() - 1800);
                        throw new IOException("Fabric Installer 1.1.2 завершился с кодом " + exit + ". Подробности: " + details);
                    }
                    setStatus("Устанавливаю мод и Fabric API…", 80);
                    installClientFiles(gameDir);
                    setStatus("Копия готова. Открываю официальный Minecraft Launcher…", 100);
                    installed = true;
                } finally {
                    Files.deleteIfExists(installer);
                }
            } catch (Exception ex) {
                setStatus("Ошибка подготовки клиента: " + ex.getMessage(), 0);
            } finally {
                final boolean ready = installed;
                SwingUtilities.invokeLater(() -> {
                    play.setEnabled(true);
                    if (ready) launchCopy();
                });
            }
        });
    }

    private void installClientFiles(Path gameDir) throws Exception {
        Path mods = gameDir.resolve("mods");
        Files.createDirectories(mods);
        try (InputStream mod = ReallyResourcesLauncher.class.getResourceAsStream("/really-resources-client.jar")) {
            if (mod == null) throw new IOException("В лаунчере отсутствует JAR мода.");
            Files.copy(mod, mods.resolve("really-resources-client.jar"), StandardCopyOption.REPLACE_EXISTING);
        }
        String apiVersion = "0.155.5+26.1.2";
        String apiUrl = "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/" + apiVersion
                + "/fabric-api-" + apiVersion + ".jar";
        download(apiUrl, mods.resolve("fabric-api-" + apiVersion + ".jar"));
    }

    private String latestLoader() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(FABRIC_META + "/v2/versions/loader/" + MC_VERSION)).GET().build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("Fabric Meta API: HTTP " + response.statusCode());
        JsonArray versions = JsonParser.parseString(response.body()).getAsJsonArray();
        if (versions.isEmpty()) throw new IOException("Для Minecraft " + MC_VERSION + " не найден Fabric Loader");
        return versions.get(0).getAsJsonObject().getAsJsonObject("loader").get("version").getAsString();
    }

    private void download(String url, Path target) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<Path> response = HTTP.send(request, HttpResponse.BodyHandlers.ofFile(target));
        if (response.statusCode() != 200) throw new IOException("Не удалось скачать файл: HTTP " + response.statusCode());
    }

    private String javaExecutable() {
        String exe = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java";
        Path bundled = Path.of(System.getProperty("java.home"), "bin", exe);
        return Files.exists(bundled) ? bundled.toString() : exe;
    }

    private void launchCopy() {
        try {
            Path gameDir = normalizeGameDir(Path.of(directory.getText()));
            directory.setText(gameDir.toString());
            String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
            if (os.contains("win")) {
                Path[] candidates = {
                        Path.of(System.getenv().getOrDefault("ProgramFiles", "C:/Program Files"), "Minecraft Launcher", "MinecraftLauncher.exe"),
                        Path.of(System.getenv().getOrDefault("ProgramFiles(x86)", "C:/Program Files (x86)"), "Minecraft Launcher", "MinecraftLauncher.exe"),
                        Path.of(System.getenv().getOrDefault("LOCALAPPDATA", ""), "Programs", "Minecraft Launcher", "MinecraftLauncher.exe")
                };
                for (Path candidate : candidates) {
                    if (Files.exists(candidate)) {
                        new ProcessBuilder(candidate.toString(), "--workDir", gameDir.toString()).start();
                        setStatus("Minecraft Launcher открыт. Выбери профиль Fabric " + MC_VERSION + " и нажми «Играть».", 100);
                        return;
                    }
                }
                new ProcessBuilder("cmd", "/c", "start", "", "minecraft://").start();
                setStatus("Открыл Minecraft Launcher. Выбери профиль Fabric " + MC_VERSION + ".", 100);
            } else if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(gameDir.toFile());
                setStatus("Открыл папку копии. Запусти Minecraft Launcher и выбери профиль Fabric.", 100);
            }
        } catch (Exception ex) {
            setStatus("Не удалось открыть Minecraft Launcher: " + ex.getMessage(), 0);
        }
    }

    private void setStatus(String message, int value) {
        SwingUtilities.invokeLater(() -> {
            status.setText(message);
            progress.setValue(value);
            progress.setString(value == 100 ? "ГОТОВО" : value + "%");
        });
    }

    private static Path defaultGameDir() {
        String home = System.getProperty("user.home");
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            return Path.of(appData == null ? home : appData, ".reallyresources");
        }
        if (os.contains("mac")) return Path.of(home, "Library", "Application Support", "reallyresources");
        return Path.of(home, ".reallyresources");
    }
}
