package com.toolkit.app.controller.network;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.net.URI;

public class UrlParseController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextField schemeOutput;

    @FXML
    private TextField hostOutput;

    @FXML
    private TextField portOutput;

    @FXML
    private TextField pathOutput;

    @FXML
    private TextField queryOutput;

    @FXML
    private TextField fragmentOutput;

    @FXML
    private TextField fullUrlOutput;

    @FXML
    public void onParse() {
        try {
            String url = inputArea.getText();
            if (url == null || url.trim().isEmpty()) {
                return;
            }
            URI uri = new URI(url.trim());

            schemeOutput.setText(uri.getScheme() != null ? uri.getScheme() : "");
            hostOutput.setText(uri.getHost() != null ? uri.getHost() : "");
            portOutput.setText(uri.getPort() != -1 ? String.valueOf(uri.getPort()) : "默认");
            pathOutput.setText(uri.getPath() != null ? uri.getPath() : "");
            queryOutput.setText(uri.getQuery() != null ? uri.getQuery() : "");
            fragmentOutput.setText(uri.getFragment() != null ? uri.getFragment() : "");
            fullUrlOutput.setText(uri.toString());
        } catch (Exception e) {
            schemeOutput.setText("解析失败");
            hostOutput.setText(e.getMessage());
        }
    }

    @FXML
    public void onClear() {
        inputArea.clear();
        schemeOutput.clear();
        hostOutput.clear();
        portOutput.clear();
        pathOutput.clear();
        queryOutput.clear();
        fragmentOutput.clear();
        fullUrlOutput.clear();
    }
}