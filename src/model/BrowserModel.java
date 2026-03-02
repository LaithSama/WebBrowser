package com.webbrowser.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Observable;

@SuppressWarnings("deprecation")
public class BrowserModel extends Observable {

    private String  currentPath   = "";
    private String  rawHtml       = "";
    private String  statusMessage = "Prêt";
    private boolean loading       = false;

    private final List<String> history = new ArrayList<>();
    private int historyIndex = -1;


    public String  getCurrentPath()   { return currentPath; }
    public String  getRawHtml()       { return rawHtml; }
    public String  getStatusMessage() { return statusMessage; }
    public boolean isLoading()        { return loading; }
    public boolean canGoBack()        { return historyIndex > 0; }
    public boolean canGoForward()     { return historyIndex < history.size() - 1; }


    public void setCurrentPath(String path) {
        this.currentPath = path;
        notifyChange();
    }

    public void setRawHtml(String html) {
        this.rawHtml = html;
        notifyChange();
    }

    public void setStatusMessage(String msg) {
        this.statusMessage = msg;
        notifyChange();
    }

    public void setLoading(boolean loading) {
        this.loading = loading;
        notifyChange();
    }


    public void pushHistory(String path) {
        while (history.size() > historyIndex + 1) history.removeLast();
        history.add(path);
        historyIndex = history.size() - 1;
        notifyChange();
    }

    public String goBack() {
        if (!canGoBack()) return null;
        historyIndex--;
        currentPath = history.get(historyIndex);
        notifyChange();
        return currentPath;
    }

    public String goForward() {
        if (!canGoForward()) return null;
        historyIndex++;
        currentPath = history.get(historyIndex);
        notifyChange();
        return currentPath;
    }


    private void notifyChange() {
        setChanged();
        notifyObservers(this);
    }
}
