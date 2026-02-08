package ui;

import crypto.Encryptor;
import crypto.Decryptor;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import javafx.geometry.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.image.*;
import javafx.scene.media.*;

import java.awt.Desktop;
import java.io.*;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.*;

public class QuantumSecureUI extends Application {

    private VBox senderChat = new VBox(10);
    private VBox receiverChat = new VBox(10);

    private ScrollPane senderScroll = new ScrollPane(senderChat);
    private ScrollPane receiverScroll = new ScrollPane(receiverChat);

    private TextField senderInput = new TextField();
    private TextField receiverInput = new TextField();

    private Set<String> processedSender = new HashSet<>();
    private Set<String> processedReceiver = new HashSet<>();

    private StackPane senderBadge;
    private StackPane receiverBadge;
    private Text senderBadgeText = new Text("0");
    private Text receiverBadgeText = new Text("0");

    private String getTime() {
        return new SimpleDateFormat("HH:mm").format(new Date());
    }

    @Override
    public void start(Stage stage) {

        senderBadge = createBadgeNode(senderBadgeText);
        receiverBadge = createBadgeNode(receiverBadgeText);

        VBox senderBox = buildSenderUI(stage);
        VBox receiverBox = buildReceiverUI(stage);

        TabPane tabs = new TabPane();

        Tab senderTab = new Tab();
        senderTab.setGraphic(new HBox(5, new Label("Sender"), senderBadge));
        senderTab.setContent(senderBox);
        senderTab.setClosable(false);

        Tab receiverTab = new Tab();
        receiverTab.setGraphic(new HBox(5, new Label("Receiver"), receiverBadge));
        receiverTab.setContent(receiverBox);
        receiverTab.setClosable(false);

        tabs.getTabs().addAll(senderTab, receiverTab);

        stage.setScene(new Scene(tabs, 800, 550));
        stage.setTitle("Quantum Secure Messenger");
        stage.show();

        updateBadges();
    }

    private VBox buildSenderUI(Stage stage) {

        senderInput.setPromptText("Type message...");
        senderInput.setOnAction(e -> sendText(senderInput, senderChat, "transmission_sender_to_receiver"));

        Button sendFile = new Button("📎 Send File");
        sendFile.setOnAction(e -> chooseAndSendFile(stage, senderChat, "transmission_sender_to_receiver"));

        Button checkReplies = new Button("Check Replies");
        checkReplies.setOnAction(e -> readMessages("transmission_receiver_to_sender", senderChat, processedSender));

        HBox messageBar = new HBox(5, senderInput, sendFile);
        messageBar.setAlignment(Pos.CENTER);
        messageBar.setPadding(new Insets(5));

        senderScroll.setFitToWidth(true);
        senderScroll.setPrefHeight(400);

        return new VBox(5, senderScroll, messageBar, checkReplies);
    }

    private VBox buildReceiverUI(Stage stage) {

        receiverInput.setPromptText("Reply...");
        receiverInput.setOnAction(e -> sendText(receiverInput, receiverChat, "transmission_receiver_to_sender"));

        Button sendFile = new Button("📎 Send File");
        sendFile.setOnAction(e -> chooseAndSendFile(stage, receiverChat, "transmission_receiver_to_sender"));

        Button receiveMsgs = new Button("Receive Messages");
        receiveMsgs.setOnAction(e -> readMessages("transmission_sender_to_receiver", receiverChat, processedReceiver));

        HBox messageBar = new HBox(5, receiverInput, sendFile);
        messageBar.setAlignment(Pos.CENTER);
        messageBar.setPadding(new Insets(5));

        receiverScroll.setFitToWidth(true);
        receiverScroll.setPrefHeight(400);

        return new VBox(5, receiverScroll, messageBar, receiveMsgs);
    }

    private StackPane createBadgeNode(Text badgeText) {
        Circle circle = new Circle(7, Color.WHITE);
        circle.setStroke(Color.BLACK);
        badgeText.setFill(Color.BLACK);
        badgeText.setStyle("-fx-font-size: 9px; -fx-font-weight: bold;");
        StackPane badge = new StackPane(circle, badgeText);
        badge.setVisible(false);
        return badge;
    }

    private void sendText(TextField input, VBox chatBox, String folder) {
        try {
            String message = input.getText().trim();
            if (message.isEmpty()) return;

            File temp = new File("msg_" + System.currentTimeMillis() + ".txt");
            Files.write(temp.toPath(), message.getBytes());

            Encryptor.encryptToFolder(temp.getPath(), folder);
            addTextBubble(chatBox, message, true);

            temp.delete();
            input.clear();
            updateBadges();

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void chooseAndSendFile(Stage stage, VBox chatBox, String folder) {
        try {
            File f = new FileChooser().showOpenDialog(stage);
            if (f == null) return;
            Encryptor.encryptToFolder(f.getPath(), folder);
            addFileBubble(chatBox, f, true);
            updateBadges();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void readMessages(String folder, VBox chatBox, Set<String> processed) {
        File[] files = new File(folder).listFiles((d, n) -> n.endsWith(".enc"));
        if (files == null) return;

        for (File f : files) {
            if (processed.contains(f.getName())) continue;
            try {
                Decryptor.decrypt(f.getPath());
                processed.add(f.getName());
                File decrypted = new File("output/" + f.getName().replace(".enc", ""));
                String name = decrypted.getName().toLowerCase();

                if (name.endsWith(".txt")) addTextBubble(chatBox, Files.readString(decrypted.toPath()), false);
                else if (name.matches(".*\\.(png|jpg|jpeg|gif)")) addImageBubble(chatBox, decrypted, false);
                else if (name.matches(".*\\.(mp3|wav)")) addAudioBubble(chatBox, decrypted, false);
                else if (name.matches(".*\\.(mp4|m4v)")) addVideoBubble(chatBox, decrypted, false);
                else addFileBubble(chatBox, decrypted, false);

                f.delete();
                new File(f.getPath().replace(".enc",".key")).delete();
            } catch (Exception e) { e.printStackTrace(); }
        }
        updateBadges();
    }

    private void autoScroll(ScrollPane scrollPane) {
        Platform.runLater(() -> scrollPane.setVvalue(1.0));
    }

    private void addTextBubble(VBox box, String text, boolean right) {
        Label msg = new Label(text + "\n" + getTime());
        msg.setWrapText(true);
        msg.setPadding(new Insets(10));
        msg.setMaxWidth(260);
        msg.setStyle("-fx-background-radius: 15;" +
                "-fx-background-color: " + (right ? "#DCF8C6;" : "white;") +
                "-fx-border-radius: 15;" +
                "-fx-border-color: #d0d0d0;" +
                "-fx-font-size: 12px;");

        HBox container = new HBox(msg);
        container.setPadding(new Insets(5, right ? 15 : 50, 5, right ? 50 : 15));
        container.setAlignment(right ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        box.getChildren().add(container);

        autoScroll(right ? senderScroll : receiverScroll);
    }

    private void addImageBubble(VBox box, File img, boolean right) {
        ImageView iv = new ImageView(new Image(img.toURI().toString()));
        iv.setFitWidth(200);
        iv.setPreserveRatio(true);

        VBox content = new VBox(iv, new Label(getTime()));
        HBox container = new HBox(content);
        container.setPadding(new Insets(5, right ? 15 : 50, 5, right ? 50 : 15));
        container.setAlignment(right ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        box.getChildren().add(container);

        autoScroll(right ? senderScroll : receiverScroll);
    }

    private void addAudioBubble(VBox box, File audio, boolean right) {

    MediaPlayer player = new MediaPlayer(new Media(audio.toURI().toString()));

    Button playBtn = new Button("▶ Play");
    playBtn.setOnAction(e -> {
        MediaPlayer.Status status = player.getStatus();

        if (status == MediaPlayer.Status.PLAYING) {
            player.pause();
            playBtn.setText("▶ Play");
        } else {
            player.play();
            playBtn.setText("⏸ Stop");
        }
    });

    // Reset button text when audio finishes
    player.setOnEndOfMedia(() -> playBtn.setText("▶ Play"));

    VBox content = new VBox(playBtn, new Label(getTime()));
    HBox container = new HBox(content);
    container.setPadding(new Insets(5, right ? 15 : 50, 5, right ? 50 : 15));
    container.setAlignment(right ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

    box.getChildren().add(container);

    autoScroll(right ? senderScroll : receiverScroll);
}


    private void addVideoBubble(VBox box, File video, boolean right) {
        MediaPlayer player = new MediaPlayer(new Media(video.toURI().toString()));
        MediaView view = new MediaView(player);
        view.setFitWidth(240);

        Button play = new Button("▶ Play");
        play.setOnAction(e -> player.play());

        VBox content = new VBox(view, play, new Label(getTime()));
        HBox container = new HBox(content);
        container.setPadding(new Insets(5, right ? 15 : 50, 5, right ? 50 : 15));
        container.setAlignment(right ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        box.getChildren().add(container);

        autoScroll(right ? senderScroll : receiverScroll);
    }

    private void addFileBubble(VBox box, File file, boolean right) {
        Label label = new Label("📄 " + file.getName());
        label.setOnMouseClicked(e -> openFile(file));

        VBox content = new VBox(label, new Label(getTime()));
        HBox container = new HBox(content);
        container.setPadding(new Insets(5, right ? 15 : 50, 5, right ? 50 : 15));
        container.setAlignment(right ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        box.getChildren().add(container);

        autoScroll(right ? senderScroll : receiverScroll);
    }

    private void openFile(File file) {
        try { Desktop.getDesktop().open(file); }
        catch (Exception e) { e.printStackTrace(); }
    }

    private void updateBadges() {
        updateBadge("transmission_receiver_to_sender", senderBadge, senderBadgeText);
        updateBadge("transmission_sender_to_receiver", receiverBadge, receiverBadgeText);
    }

    private void updateBadge(String folder, StackPane badge, Text text) {
        File[] files = new File(folder).listFiles((d, n) -> n.endsWith(".enc"));
        int count = (files == null) ? 0 : files.length;
        Platform.runLater(() -> {
            badge.setVisible(count > 0);
            text.setText(String.valueOf(count));
        });
    }

    public static void main(String[] args) {
        launch();
    }
}
