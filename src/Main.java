package com.webbrowser;

import com.webbrowser.controller.BrowserController;
import com.webbrowser.model.BrowserModel;
import com.webbrowser.view.BrowserView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BrowserModel model = new BrowserModel();
            BrowserView  view  = new BrowserView();
            new BrowserController(model, view).init();
        });
    }
}
