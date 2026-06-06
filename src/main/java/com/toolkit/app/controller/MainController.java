package com.toolkit.app.controller;

import com.toolkit.app.util.FontAwesome;
import com.toolkit.app.util.UserPreferences;
import javafx.animation.*;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class MainController {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    @FXML private TreeView<String> navTree;
    @FXML private StackPane contentArea;
    @FXML private Label statusLabel;
    @FXML private Button themeToggle;
    @FXML private Button settingsBtn;
    @FXML private TextField searchField;

    private final Map<String, String> toolFxmlMap = new HashMap<>();
    private boolean isDarkTheme = false;
    private TreeItem<String> originalRoot;

    @FXML
    public void initialize() {
        initNavTree();
        initToolMap();
        initSearchFilter();
        loadPreferences();

        themeToggle.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                applyTheme();
            }
        });

        navTree.setCellFactory(tv -> new TreeCell<String>() {
            private ChangeListener<Boolean> expandListener;

            {
                String fontSize = UserPreferences.get("lite-toolkit.fontsize", "14");
                setStyle("-fx-font-size: " + fontSize + "px;");

                treeItemProperty().addListener((obs, oldItem, newItem) -> {
                    if (expandListener != null && oldItem != null) {
                        oldItem.expandedProperty().removeListener(expandListener);
                        expandListener = null;
                    }
                    if (newItem != null && !newItem.isLeaf()) {
                        expandListener = (expObs, wasExpanded, isNowExpanded) -> {
                            if (isNowExpanded && getTreeItem() == newItem) {
                                setScaleX(0.85);
                                setScaleY(0.85);
                                setOpacity(0.5);

                                ScaleTransition scale = new ScaleTransition(Duration.millis(300), this);
                                scale.setToX(1.0);
                                scale.setToY(1.0);
                                scale.setInterpolator(Interpolator.EASE_OUT);

                                FadeTransition fade = new FadeTransition(Duration.millis(250), this);
                                fade.setToValue(1.0);
                                fade.setInterpolator(Interpolator.EASE_OUT);

                                new ParallelTransition(scale, fade).play();
                            }
                        };
                        newItem.expandedProperty().addListener(expandListener);
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    TreeItem<String> ti = getTreeItem();
                    if (ti != null && ti.getGraphic() != null && !ti.isLeaf()) {
                        setGraphic(ti.getGraphic());
                    } else {
                        setGraphic(null);
                    }
                    String fontSize = UserPreferences.get("lite-toolkit.fontsize", "14");
                    setStyle("-fx-font-size: " + fontSize + "px;");
                }
            }
        });

        navTree.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, val) -> { if (val != null && val.isLeaf()) loadTool(val.getValue()); }
        );
    }

    private void loadPreferences() {
        isDarkTheme = "dark".equals(UserPreferences.get("lite-toolkit.theme", "light"));
    }

    @FXML
    public void onToggleTheme() {
        isDarkTheme = !isDarkTheme;
        UserPreferences.put("lite-toolkit.theme", isDarkTheme ? "dark" : "light");
        applyTheme();
    }

    @FXML
    public void onOpenSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/settings.fxml"));
            javafx.scene.Parent root = loader.load();
            SettingsController ctrl = loader.getController();
            ctrl.setOnThemeChanged(this::refreshTheme);

            Stage dialog = new Stage();
            dialog.setTitle("设置");
            dialog.getIcons().add(new Image("/icon/setting.png"));
            dialog.initOwner(settingsBtn.getScene().getWindow());
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(new Scene(root, 460, 520));
            dialog.setResizable(false);
            dialog.showAndWait();
            refreshTheme();
        } catch (Exception e) {
            log.error("Settings failed", e);
        }
    }

    public void refreshTheme() {
        loadPreferences();
        applyTheme();
    }

    private void applyTheme() {
        Scene scene = themeToggle.getScene();
        if (scene == null) return;
        scene.getStylesheets().clear();
        scene.getStylesheets().add(getClass().getResource(isDarkTheme ? "/css/style-dark.css" : "/css/style-light.css").toExternalForm());
        FontAwesome.load();
        themeToggle.setText(isDarkTheme ? FontAwesome.MOON : FontAwesome.SUN);
        themeToggle.setFont(FontAwesome.font());
        String accent = UserPreferences.get("lite-toolkit.accent", "#1a73e8");
        scene.getRoot().setStyle("-fx-accent: " + accent + ";");
        String fontSize = UserPreferences.get("lite-toolkit.fontsize", "14");
        navTree.lookupAll(".tree-cell").forEach(c -> c.setStyle("-fx-font-size: " + fontSize + "px;"));
    }

    private void initNavTree() {
        TreeItem<String> root = new TreeItem<>("Tool-Lite");
        root.setExpanded(true);

        addItem(root, "\u2328", "#4CAF50", "编码/解码", "Base64 编解码", "URL 编解码", "Unicode 编解码", "HTML 转义");
        addItem(root, "\u26BF", "#F44336", "加密/解密", "RSA 加解密", "AES 加解密");
        addItem(root, "\u2611", "#FF9800", "哈希/摘要", "MD5 摘要", "SHA 摘要", "HMAC");
        addItem(root, "\u270F", "#2196F3", "格式化", "JSON 格式化", "XML 格式化", "SQL 格式化");
        addItem(root, "\u270D", "#9C27B0", "文本处理", "随机字符串", "UUID 生成", "文本差异对比", "字数统计", "正则测试");
        addItem(root, "\u25A3", "#00BCD4", "图片工具", "图片转Base64", "二维码生成");
        addItem(root, "\u231A", "#795548", "时间工具", "时间戳转换", "Cron 解析");
        addItem(root, "\u21C5", "#607D8B", "转换工具", "进制转换", "颜色转换");
        addItem(root, "\u260E", "#E91E63", "网络工具", "IP 工具", "URL 解析");
        addItem(root, "\u270E", "#00897B", "代码工具", "Java 代码运行");

        navTree.setRoot(root);
        originalRoot = root;
        navTree.setShowRoot(false);
    }

    private void addItem(TreeItem<String> parent, String icon, String color, String category, String... tools) {
        Text t = new Text(icon);
        t.setFill(Color.web(color));
        t.setStyle("-fx-font-size: 15px;");

        TreeItem<String> item = new TreeItem<>(category, t);
        for (String tool : tools) {
            item.getChildren().add(new TreeItem<>(tool));
        }
        parent.getChildren().add(item);
    }

    private void initToolMap() {
        toolFxmlMap.put("Base64 编解码", "/fxml/encode/base64.fxml");
        toolFxmlMap.put("URL 编解码", "/fxml/encode/url_encode.fxml");
        toolFxmlMap.put("Unicode 编解码", "/fxml/encode/unicode.fxml");
        toolFxmlMap.put("HTML 转义", "/fxml/encode/html_escape.fxml");
        toolFxmlMap.put("RSA 加解密", "/fxml/encryption/rsa.fxml");
        toolFxmlMap.put("AES 加解密", "/fxml/encryption/aes.fxml");
        toolFxmlMap.put("MD5 摘要", "/fxml/hash/md5.fxml");
        toolFxmlMap.put("SHA 摘要", "/fxml/hash/sha.fxml");
        toolFxmlMap.put("HMAC", "/fxml/hash/hmac.fxml");
        toolFxmlMap.put("JSON 格式化", "/fxml/format/json.fxml");
        toolFxmlMap.put("XML 格式化", "/fxml/format/xml.fxml");
        toolFxmlMap.put("SQL 格式化", "/fxml/format/sql.fxml");
        toolFxmlMap.put("随机字符串", "/fxml/text/random.fxml");
        toolFxmlMap.put("UUID 生成", "/fxml/text/uuid.fxml");
        toolFxmlMap.put("文本差异对比", "/fxml/text/diff.fxml");
        toolFxmlMap.put("字数统计", "/fxml/text/word_count.fxml");
        toolFxmlMap.put("正则测试", "/fxml/text/regex.fxml");
        toolFxmlMap.put("图片转Base64", "/fxml/image/image_base64.fxml");
        toolFxmlMap.put("二维码生成", "/fxml/image/qrcode.fxml");
        toolFxmlMap.put("时间戳转换", "/fxml/time/timestamp.fxml");
        toolFxmlMap.put("Cron 解析", "/fxml/time/cron.fxml");
        toolFxmlMap.put("进制转换", "/fxml/convert/number_base.fxml");
        toolFxmlMap.put("颜色转换", "/fxml/convert/color.fxml");
        toolFxmlMap.put("IP 工具", "/fxml/network/ip.fxml");
        toolFxmlMap.put("URL 解析", "/fxml/network/url_parse.fxml");
        toolFxmlMap.put("Java 代码运行", "/fxml/tool/java_runner.fxml");
    }

    private void initSearchFilter() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterNavTree(newVal));
    }

    private void filterNavTree(String query) {
        if (query == null || query.isBlank()) {
            navTree.setRoot(originalRoot);
            originalRoot.setExpanded(true);
            navTree.setShowRoot(false);
            return;
        }

        String lowerQuery = query.toLowerCase();
        TreeItem<String> filteredRoot = new TreeItem<>();
        filteredRoot.setExpanded(true);

        for (TreeItem<String> category : originalRoot.getChildren()) {
            TreeItem<String> filteredCategory = null;
            for (TreeItem<String> leaf : category.getChildren()) {
                if (leaf.getValue().toLowerCase().contains(lowerQuery)) {
                    if (filteredCategory == null) {
                        filteredCategory = new TreeItem<>(category.getValue());
                        filteredCategory.setGraphic(category.getGraphic());
                        filteredCategory.setExpanded(true);
                    }
                    filteredCategory.getChildren().add(new TreeItem<>(leaf.getValue()));
                }
            }
            if (filteredCategory != null) {
                filteredRoot.getChildren().add(filteredCategory);
            }
        }

        navTree.setRoot(filteredRoot);
        navTree.setShowRoot(false);

        // Auto-expand single category
        if (filteredRoot.getChildren().size() == 1) {
            filteredRoot.getChildren().get(0).setExpanded(true);
        }
    }
    private void loadTool(String key) {
        String fxml = toolFxmlMap.get(key);
        if (fxml == null) return;
        try {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(new FXMLLoader(getClass().getResource(fxml)).load());
            statusLabel.setText(key);
        } catch (Exception e) {
            log.error("load failed: {}", key, e);
            contentArea.getChildren().clear();
            contentArea.getChildren().add(new Label("load failed: " + e.getMessage()));
        }
    }
}
