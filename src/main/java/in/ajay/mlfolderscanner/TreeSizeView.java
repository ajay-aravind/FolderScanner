package in.ajay.mlfolderscanner;


import in.ajay.folderScanningEngine.FolderScan;
import in.ajay.folderScanningEngine.FolderScanner;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.control.SelectionMode;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.File;


import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Locale;

public class TreeSizeView extends Application {


    private TreeView<FolderScan> treeView;

    @Override
    public void start(Stage stage) {

        treeView = new TreeView<>();
        treeView.setShowRoot(true);
        treeView.setCellFactory(tv -> new FolderTreeCell());

        // Directory input
        TextField directoryField = new TextField();
        directoryField.setPromptText("Enter directory path...");
        directoryField.setText("C:\\");
        directoryField.getStyleClass().add("directory-field");

        // Start button
        Button startButton = new Button("Start Scan");
        startButton.getStyleClass().add("start-button");

        // Pass the entered path to the scanning method.
        startButton.setOnAction(event -> {
            String directoryPath = directoryField.getText().trim();

            if (directoryPath.isEmpty()) {
                directoryField.requestFocus();
                return;
            }

            File directory = new File(directoryPath);

            if (!directory.exists() || !directory.isDirectory()) {
                directoryField.setStyle(
                        "-fx-border-color: #DC2626; -fx-border-width: 1.5;"
                );
                directoryField.requestFocus();
                return;
            }

            directoryField.setStyle("");

            // Your scanning logic receives the directory path here.
            startScanning(directoryPath);
        });

        // Allow Enter key to start scanning.
        directoryField.setOnAction(event -> startButton.fire());

        HBox inputBar = new HBox(10, directoryField, startButton);
        inputBar.setAlignment(Pos.CENTER_LEFT);
        inputBar.getStyleClass().add("input-bar");

        HBox.setHgrow(directoryField, Priority.ALWAYS);

        BorderPane mainLayout = new BorderPane();
        mainLayout.setTop(inputBar);
        mainLayout.setCenter(treeView);

        Scene scene = new Scene(mainLayout, 700, 500);

        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );

        stage.setTitle("Folder Size Explorer");
        stage.setScene(scene);
        stage.show();

        // Automatically focus and select the directory path.
        Platform.runLater(() -> {
            directoryField.requestFocus();
            directoryField.selectAll();
        });
    }

    private void startScanning(String directoryPath) {

        // Call your existing folder scanning implementation.
        FolderScan rootFolder = scanDirectory(directoryPath);

        TreeItem<FolderScan> rootItem = buildTree(rootFolder);
        rootItem.setExpanded(true);

        treeView.setRoot(rootItem);
    }

    private FolderScan scanDirectory(String directoryPath) {
        FolderScanner scanner = new FolderScanner();
        String targetFolderName = directoryPath;
        Path targetPath = Path.of(targetFolderName);
        FolderScan scan = new FolderScan("src", targetFolderName, false);
        scan.percentageOfTotalSize = 100;
        scanner.Scan(targetPath, scan);
        return scan;
    }


    // Recursively convert FolderScan into JavaFX TreeItems.
    private TreeItem<FolderScan> buildTree(FolderScan folder) {

        TreeItem<FolderScan> item = new TreeItem<>(folder);

        if (folder.isFile || folder.subFolderScanList == null) {
            return item;
        }

        // Assumes subFolderScanList is already sorted descending.
        for (FolderScan child : folder.subFolderScanList) {
            item.getChildren().add(buildTree(child));
        }

        return item;
    }

    // Custom rendering of each row.




    private static class FolderTreeCell extends TreeCell<FolderScan> {

        private static final Color BAR_COLOR =
                Color.web("#FFE69A");

        private static final Color SELECTED_COLOR =
                Color.web("#D6D6D6");

        private static final Color BORDER_COLOR =
                Color.web("#E5E5E5");

        FolderTreeCell() {
            selectedProperty().addListener(
                    (observable, oldValue, newValue) -> updateAppearance()
            );
        }

        @Override
        protected void updateItem(FolderScan folder, boolean empty) {
            super.updateItem(folder, empty);

            if (empty || folder == null) {
                setText(null);
                setGraphic(null);
                setBackground(Background.EMPTY);
                setBorder(null);
                return;
            }

            double percentage = Math.max(
                    0,
                    Math.min(100, folder.percentageOfTotalSize)
            );

            setText(String.format(
                    Locale.US,
                    "%s    %s    (%.0f%%)",
                    formatSize(folder.TotalSize),
                    folder.name,
                    percentage
            ));

            setTextFill(Color.BLACK);
            setPadding(new Insets(5, 6, 5, 4));

            updateAppearance();
        }

        private void updateAppearance() {

            if (getItem() == null || isEmpty()) {
                return;
            }

            if (isSelected()) {
                setBackground(new Background(
                        new BackgroundFill(
                                SELECTED_COLOR,
                                CornerRadii.EMPTY,
                                Insets.EMPTY
                        )
                ));
            } else {

                double percentage = Math.max(
                        0,
                        Math.min(100, getItem().percentageOfTotalSize)
                );

                double fraction = percentage / 100.0;

                LinearGradient gradient = new LinearGradient(
                        0, 0, 1, 0,
                        true,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, BAR_COLOR),
                        new Stop(fraction, BAR_COLOR),
                        new Stop(fraction, Color.WHITE),
                        new Stop(1, Color.WHITE)
                );

                setBackground(new Background(
                        new BackgroundFill(
                                gradient,
                                CornerRadii.EMPTY,
                                Insets.EMPTY
                        )
                ));
            }

            setBorder(new Border(new BorderStroke(
                    BORDER_COLOR,
                    BorderStrokeStyle.SOLID,
                    CornerRadii.EMPTY,
                    new BorderWidths(0, 0, 1, 0)
            )));
        }
    }





    // Convert bytes into a readable size.
    private static String formatSize(long bytes) {

        if (bytes < 1024) {
            return bytes + " B";
        }

        double size = bytes;
        String[] units = {"B", "KB", "MB", "GB", "TB"};

        int unitIndex = 0;

        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }

        return String.format(
                Locale.US,
                "%.1f %s",
                size,
                units[unitIndex]
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
