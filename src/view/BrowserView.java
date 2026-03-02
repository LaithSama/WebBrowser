package com.webbrowser.view;

import com.webbrowser.model.BrowserModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.html.HTMLEditorKit;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Observer;

@SuppressWarnings("deprecation")
public class BrowserView extends JFrame implements Observer {

    private final JTextField urlField      = new JTextField(60);
    private final JButton    goButton      = new JButton("Ouvrir");
    private final JButton    browseButton  = new JButton("📁");
    private final JButton    backButton    = new JButton("◀");
    private final JButton    forwardButton = new JButton("▶");
    private final JButton    reloadButton  = new JButton("⟳");

    private final JEditorPane renderedPane = new JEditorPane();   // HTML rendu
    private final JTextArea   rawHtmlPane  = new JTextArea();     // HTML brut

    private final JLabel     statusLabel  = new JLabel("Prêt");
    private final JProgressBar progressBar = new JProgressBar();

    public BrowserView() {
        super("JavaWebBrowser Local — MVC");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(4, 4));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(6, 6, 6, 6));

        add(buildToolbar(),   BorderLayout.NORTH);
        add(buildContentArea(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        // État initial des boutons
        backButton.setEnabled(false);
        forwardButton.setEnabled(false);
    }


    private JPanel buildToolbar() {
        // Boutons de navigation
        backButton.setToolTipText("Page précédente");
        forwardButton.setToolTipText("Page suivante");
        reloadButton.setToolTipText("Recharger");
        browseButton.setToolTipText("Parcourir...");
        browseButton.setFont(browseButton.getFont().deriveFont(14f));

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        nav.add(backButton);
        nav.add(forwardButton);
        nav.add(reloadButton);
        nav.add(Box.createHorizontalStrut(4));
        nav.add(browseButton);

        // Bouton Ouvrir
        goButton.setBackground(new Color(40, 140, 80));
        goButton.setForeground(Color.WHITE);
        goButton.setFont(goButton.getFont().deriveFont(Font.BOLD, 13f));
        goButton.setPreferredSize(new Dimension(80, 30));

        urlField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel bar = new JPanel(new BorderLayout(4, 0));
        bar.add(nav,      BorderLayout.WEST);
        bar.add(urlField, BorderLayout.CENTER);
        bar.add(goButton, BorderLayout.EAST);
        bar.setBorder(new EmptyBorder(0, 0, 4, 0));
        return bar;
    }

    private JTabbedPane buildContentArea() {
        // ── Onglet Rendu HTML ──
        renderedPane.setEditorKit(new HTMLEditorKit());
        renderedPane.setEditable(false);
        renderedPane.setBackground(Color.WHITE);
        JScrollPane renderedScroll = new JScrollPane(renderedPane);

        // ── Onglet HTML Brut ──
        rawHtmlPane.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        rawHtmlPane.setEditable(false);
        rawHtmlPane.setLineWrap(true);
        rawHtmlPane.setBackground(new Color(30, 30, 30));
        rawHtmlPane.setForeground(new Color(220, 220, 180));
        rawHtmlPane.setCaretColor(Color.WHITE);
        JScrollPane rawScroll = new JScrollPane(rawHtmlPane);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("  Rendu HTML  ", renderedScroll);
        tabs.addTab("  HTML Brut   ", rawScroll);
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 13f));
        return tabs;
    }

    private JPanel buildStatusBar() {
        progressBar.setPreferredSize(new Dimension(140, 16));
        progressBar.setVisible(false);
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        JPanel bar = new JPanel(new BorderLayout());
        bar.add(statusLabel, BorderLayout.CENTER);
        bar.add(progressBar, BorderLayout.EAST);
        bar.setBorder(new EmptyBorder(3, 0, 0, 0));
        return bar;
    }


    @Override
    public void update(java.util.Observable o, Object arg) {
        if (!(arg instanceof BrowserModel m)) return;
        SwingUtilities.invokeLater(() -> {
            urlField.setText(m.getCurrentPath());
            statusLabel.setText(m.getStatusMessage());
            progressBar.setVisible(m.isLoading());
            progressBar.setIndeterminate(m.isLoading());
            backButton.setEnabled(m.canGoBack());
            forwardButton.setEnabled(m.canGoForward());

            if (!m.getRawHtml().isEmpty()) {
                // HTML brut
                rawHtmlPane.setText(m.getRawHtml());
                rawHtmlPane.setCaretPosition(0);
                // HTML rendu
                renderedPane.setText(m.getRawHtml());
                renderedPane.setCaretPosition(0);
            }
        });
    }


    public String getUrlInput() { return urlField.getText().trim(); }

    public String showFileChooser(String startDir) {
        JFileChooser chooser = new JFileChooser(
            startDir != null ? startDir : System.getProperty("user.home"));
        chooser.setFileFilter(new FileNameExtensionFilter(
            "Fichiers HTML (*.html, *.htm)", "html", "htm"));
        chooser.setDialogTitle("Ouvrir un fichier HTML");
        return chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION
            ? chooser.getSelectedFile().getAbsolutePath()
            : null;
    }

    public void showError(String title, String msg) {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(this, msg, title, JOptionPane.ERROR_MESSAGE));
    }


    public void addGoListener(ActionListener l)      { goButton.addActionListener(l); urlField.addActionListener(l); }
    public void addBrowseListener(ActionListener l)  { browseButton.addActionListener(l); }
    public void addBackListener(ActionListener l)    { backButton.addActionListener(l); }
    public void addForwardListener(ActionListener l) { forwardButton.addActionListener(l); }
    public void addReloadListener(ActionListener l)  { reloadButton.addActionListener(l); }
}
