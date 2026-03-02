package com.webbrowser.controller;

import com.webbrowser.model.BrowserModel;
import com.webbrowser.util.LocalFileReader;
import com.webbrowser.view.BrowserView;

import javax.swing.*;
import java.io.File;
import java.nio.file.Paths;

public class BrowserController {

    private final BrowserModel    model;
    private final BrowserView     view;
    private final LocalFileReader reader = new LocalFileReader();

    public BrowserController(BrowserModel model, BrowserView view) {
        this.model = model;
        this.view  = view;
    }

    public void init() {
        model.addObserver(view);

        // Listeners navigation
        view.addGoListener(e      -> openPath(view.getUrlInput(), true));
        view.addBrowseListener(e  -> browseFile());
        view.addBackListener(e    -> { String p = model.goBack();    if (p != null) openPath(p, false); });
        view.addForwardListener(e -> { String p = model.goForward(); if (p != null) openPath(p, false); });
        view.addReloadListener(e  -> { if (!model.getCurrentPath().isEmpty()) openPath(model.getCurrentPath(), false); });

        // Page d'accueil
        loadWelcomePage();
        view.setVisible(true);
    }


    private void openPath(String input, boolean pushHistory) {
        if (input == null || input.isBlank()) return;

        model.setLoading(true);
        model.setStatusMessage("Chargement : " + input);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return reader.read(input);
            }

            @Override
            protected void done() {
                try {
                    String html = get();
                    model.setCurrentPath(input);
                    model.setRawHtml(html);
                    model.setLoading(false);
                    model.setStatusMessage(Paths.get(input).getFileName().toString());
                    if (pushHistory) model.pushHistory(input);
                } catch (Exception ex) {
                    model.setLoading(false);
                    model.setStatusMessage("Erreur : " + ex.getMessage());
                    view.showError("Erreur de chargement", ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void browseFile() {
        String dir = null;
        if (!model.getCurrentPath().isEmpty()) {
            try { dir = new File(model.getCurrentPath()).getParent(); } catch (Exception ignored) {}
        }
        String chosen = view.showFileChooser(dir);
        if (chosen != null) openPath(chosen, true);
    }

    // ── Page d'accueil intégrée ───────────────────────────────────────────────

    private void loadWelcomePage() {
        model.setRawHtml("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
              <meta charset="UTF-8">
              <title>Accueil — JavaWebBrowser</title>
              <style>
                body  { font-family: Arial, sans-serif; max-width: 620px; margin: 50px auto;
                        background: #f9f9f9; color: #222; line-height: 1.7; }
                h1    { color: #2a7a4a; border-bottom: 2px solid #2a7a4a; padding-bottom: 6px; }
                h2    { color: #444; margin-top: 28px; }
                code  { background: #eee; padding: 2px 7px; border-radius: 3px;
                        font-family: monospace; font-size: 0.92em; }
                .tip  { background: #eaf7ee; border-left: 4px solid #2a7a4a;
                        padding: 10px 14px; border-radius: 0 4px 4px 0; }
              </style>
            </head>
            <body>
              <h1>🌐 JavaWebBrowser Local</h1>
              <div class="tip">
                Navigateur HTML hors-ligne — JDK 25 — Architecture MVC
              </div>

              <h2>📂 Ouvrir un fichier HTML</h2>
              <p>
                Cliquez sur <strong>📁</strong> pour parcourir vos fichiers,
                ou entrez directement le chemin dans la barre :
              </p>
              <p><code>/chemin/vers/ma-page.html</code></p>

              <h2>🗂 Onglets disponibles</h2>
              <ul>
                <li><strong>Rendu HTML</strong> — affiche la page mise en forme</li>
                <li><strong>HTML Brut</strong> — affiche le code source HTML</li>
              </ul>

              <h2>⚙ Architecture MVC</h2>
              <ul>
                <li><strong>Model</strong> — BrowserModel (état, historique)</li>
                <li><strong>View</strong> — BrowserView (Swing, Observer)</li>
                <li><strong>Controller</strong> — BrowserController (logique)</li>
                <li><strong>Util</strong> — LocalFileReader (java.nio.file)</li>
              </ul>
            </body>
            </html>
            """);
        model.setCurrentPath("(accueil)");
        model.setStatusMessage("Prêt — cliquez sur 📁 pour ouvrir un fichier HTML");
    }
}
