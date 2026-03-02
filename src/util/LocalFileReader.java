package com.webbrowser.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class LocalFileReader {

    public String read(String input) throws IOException {
        Path path = Paths.get(normalize(input));

        if (!Files.exists(path))
            throw new IOException("Fichier introuvable : " + path.toAbsolutePath());
        if (!Files.isReadable(path))
            throw new IOException("Fichier non lisible : " + path.toAbsolutePath());

        byte[] bytes = Files.readAllBytes(path);

        // Détection de l'encodage via <meta charset="...">
        String utf8 = new String(bytes, StandardCharsets.UTF_8);
        String charset = detectCharset(utf8);
        if (charset != null && !charset.equalsIgnoreCase("utf-8")) {
            try { return new String(bytes, charset); } catch (Exception ignored) {}
        }
        return utf8;
    }

    public String resolve(String currentPath, String href) {
        if (href == null || href.isBlank()) return currentPath;
        if (href.startsWith("/")) return href;
        Path base = Paths.get(normalize(currentPath)).getParent();
        if (base == null) base = Paths.get(".");
        return base.resolve(href).normalize().toString();
    }

    private String normalize(String input) {
        if (input.startsWith("file:///")) return input.substring(7);
        if (input.startsWith("file://"))  return input.substring(6);
        if (input.startsWith("file:/"))   return input.substring(5);
        return input;
    }

    private String detectCharset(String html) {
        String lower = html.toLowerCase();
        int idx = lower.indexOf("charset=");
        if (idx == -1) return null;
        int start = idx + 8;
        if (start >= html.length()) return null;
        char q = html.charAt(start);
        if (q == '"' || q == '\'') start++;
        int end = start;
        while (end < html.length()
               && html.charAt(end) != '"' && html.charAt(end) != '\''
               && html.charAt(end) != ';' && html.charAt(end) != ' '
               && html.charAt(end) != '>') end++;
        return html.substring(start, end).trim();
    }
}
