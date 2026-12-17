
package com.campusx;

import com.campusx.auth.AuthService;
import com.campusx.auth.UserSession;
import com.campusx.database.DatabaseConnection;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.time.LocalTime;
import java.util.*;

public class MainApp extends Application {

    private BorderPane root;
    private VBox content;
    private ScrollPane mainScroll;
    private Stage primaryStage;

    private String currentPage = "Dashboard";

    private Button dashboardButton, lostButton, foundButton,
            reportsButton, settingsButton, adminButton;

    private static final String BG = "#0A0D0B";
    private static final String PANEL = "#121713";
    private static final String PANEL2 = "#171E19";
    private static final String LIME = "#D7FF62";
    private static final String TEXT = "#F4F7F0";
    private static final String MUTED = "#929D94";
    private static final String BORDER = "#263129";

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("CampusX | Smart Campus");
        showLoginScreen();
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(680);
        primaryStage.show();
    }

    // =====================================================
    // DESIGN HELPERS
    // =====================================================

    private Label label(String text, int size, String color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Font.font(bold ? "Arial" : "Arial", size));
        l.setTextFill(Color.web(color));
        return l;
    }

    private void stylePanel(Region node) {
        node.setStyle(
                "-fx-background-color:" + PANEL + ";" +
                "-fx-background-radius:18;" +
                "-fx-border-color:" + BORDER + ";" +
                "-fx-border-radius:18;"
        );
    }

    private Button actionButton(String text) {
        Button b = new Button(text);
        b.setStyle(
                "-fx-background-color:" + LIME + ";" +
                "-fx-text-fill:#11170E;" +
                "-fx-font-weight:bold;" +
                "-fx-font-size:13px;" +
                "-fx-background-radius:10;" +
                "-fx-padding:12 19 12 19;" +
                "-fx-cursor:hand;"
        );
        return b;
    }

    private Button subtleButton(String text) {
        Button b = new Button(text);
        b.setStyle(
                "-fx-background-color:" + PANEL2 + ";" +
                "-fx-text-fill:" + TEXT + ";" +
                "-fx-border-color:" + BORDER + ";" +
                "-fx-border-radius:9;" +
                "-fx-background-radius:9;" +
                "-fx-padding:10 15 10 15;" +
                "-fx-cursor:hand;"
        );
        return b;
    }

    private Label eyebrow(String text) {
        Label l = label(text.toUpperCase(), 10, LIME, true);
        l.setStyle("-fx-letter-spacing:1.5px;");
        return l;
    }

    private Label sectionTitle(String text) {
        return label(text, 19, TEXT, true);
    }

    private void addCss(Scene scene) {
        var css = getClass().getResource("/campusx.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
    }

    private void styleDialog(Dialog<?> dialog) {
        dialog.getDialogPane().getStyleClass().add("dark-dialog");
        var css = getClass().getResource("/campusx.css");
        if (css != null) {
            dialog.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
    }

    // =====================================================
    // AUTHENTICATION
    // =====================================================

    private void showLoginScreen() {
        root = new BorderPane();
        root.setStyle("-fx-background-color:" + BG + ";");

        HBox layout = new HBox();
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(35));

        VBox visual = new VBox(22);
        visual.setAlignment(Pos.CENTER_LEFT);
        visual.setPadding(new Insets(45));
        visual.setPrefWidth(470);
        visual.setStyle(
                "-fx-background-color:linear-gradient(to bottom right,#202D20,#111713);" +
                "-fx-background-radius:25;"
        );

        Label brand = label("CampusX", 38, LIME, true);
        Label visualTitle = label("A smarter campus.\nA connected community.", 31, TEXT, true);
        Label visualText = label(
                "One place to report, discover and recover belongings across your campus.",
                14, MUTED, false
        );
        visualText.setWrapText(true);
        visualText.setMaxWidth(340);

        Label visualTag = eyebrow("SMART CAMPUS MANAGEMENT");
        visual.getChildren().addAll(brand, visualTag, visualTitle, visualText);

        VBox card = new VBox(17);
        card.setMaxWidth(390);
        card.setPadding(new Insets(35));
        card.setAlignment(Pos.CENTER_LEFT);
        stylePanel(card);

        Label title = label("Welcome back.", 29, TEXT, true);
        Label subtitle = label("Sign in to your CampusX workspace.", 13, MUTED, false);

        TextField email = new TextField();
        email.setPromptText("Email address");
        email.getStyleClass().add("auth-field");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.getStyleClass().add("auth-field");

        Button login = actionButton("Sign in  →");
        login.setMaxWidth(Double.MAX_VALUE);

        Label message = label("", 12, "#FF8585", false);
        message.setWrapText(true);

        Hyperlink register = new Hyperlink("Create a student account");
        register.setStyle("-fx-text-fill:" + LIME + ";");

        login.setOnAction(e -> {
            if (email.getText().isBlank() || password.getText().isBlank()) {
                message.setText("Enter your email and password.");
                return;
            }

            UserSession.User user = AuthService.login(
                    email.getText().trim(), password.getText()
            );

            if (user == null) {
                message.setText("Incorrect email or password.");
                return;
            }

            UserSession.login(user);
            showApplication();
        });

        password.setOnAction(e -> login.fire());
        register.setOnAction(e -> showRegistrationScreen());

        card.getChildren().addAll(
                eyebrow("YOUR CAMPUS WORKSPACE"),
                title, subtitle, email, password, login, message, register
        );

        layout.getChildren().addAll(visual, card);
        HBox.setMargin(card, new Insets(0, 0, 0, 35));
        root.setCenter(layout);

        Scene scene = new Scene(root, 1280, 800);
        addCss(scene);
        primaryStage.setScene(scene);
    }

    private void showRegistrationScreen() {
        root = new BorderPane();
        root.setStyle("-fx-background-color:" + BG + ";");

        VBox card = new VBox(15);
        card.setMaxWidth(440);
        card.setPadding(new Insets(35));
        card.setAlignment(Pos.CENTER_LEFT);
        stylePanel(card);

        Label brand = label("CampusX", 32, LIME, true);
        Label title = label("Create your account.", 26, TEXT, true);
        Label subtitle = label("Join your campus community.", 13, MUTED, false);

        TextField name = new TextField();
        name.setPromptText("Full name");

        TextField email = new TextField();
        email.setPromptText("Email address");

        PasswordField password = new PasswordField();
        password.setPromptText("Create password");

        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Confirm password");

        Label message = label("", 12, "#FF8585", false);
        message.setWrapText(true);

        Button register = actionButton("Create account  →");
        register.setMaxWidth(Double.MAX_VALUE);

        Hyperlink back = new Hyperlink("Already have an account? Sign in");
        back.setStyle("-fx-text-fill:" + LIME + ";");

        register.setOnAction(e -> {
            String n = name.getText().trim();
            String mail = email.getText().trim().toLowerCase();
            String pass = password.getText();

            if (n.isBlank() || mail.isBlank() || pass.isBlank()) {
                message.setText("Complete all required fields.");
                return;
            }

            if (!mail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                message.setText("Enter a valid email address.");
                return;
            }

            if (pass.length() < 8) {
                message.setText("Password must contain at least 8 characters.");
                return;
            }

            if (!pass.equals(confirm.getText())) {
                message.setText("Passwords do not match.");
                return;
            }

            if (AuthService.register(n, mail, pass)) {
                showAlert(Alert.AlertType.INFORMATION, "Account created",
                        "Your account has been created. You can now sign in.");
                showLoginScreen();
            } else {
                message.setText("Registration failed. Email may already exist.");
            }
        });

        back.setOnAction(e -> showLoginScreen());

        card.getChildren().addAll(
                brand, title, subtitle, name, email, password, confirm,
                register, message, back
        );

        VBox wrapper = new VBox(card);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(30));
        root.setCenter(wrapper);

        Scene scene = new Scene(root, 1280, 800);
        addCss(scene);
        primaryStage.setScene(scene);
    }

    // =====================================================
    // APPLICATION SHELL
    // =====================================================

    private void showApplication() {
        root = new BorderPane();
        root.setStyle("-fx-background-color:" + BG + ";");

        content = new VBox(25);
        content.setPadding(new Insets(32, 38, 40, 38));
        content.setFillWidth(true);

        mainScroll = new ScrollPane(content);
        mainScroll.setFitToWidth(true);
        mainScroll.setPannable(true);
        mainScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScroll.setStyle("-fx-background:" + BG + ";-fx-background-color:" + BG + ";");

        root.setLeft(createSidebar());
        root.setCenter(mainScroll);

        Scene scene = new Scene(root, 1440, 900);
        addCss(scene);
        primaryStage.setScene(scene);
        showDashboard();
    }

    private VBox createSidebar() {
        VBox side = new VBox(12);
        side.setPrefWidth(245);
        side.setMinWidth(245);
        side.setPadding(new Insets(28, 17, 22, 17));
        side.setStyle(
                "-fx-background-color:#101510;" +
                "-fx-border-color:#263129;" +
                "-fx-border-width:0 1 0 0;"
        );

        Label logo = label("CampusX", 27, LIME, true);
        Label tagline = eyebrow("CAMPUS INTELLIGENCE");
        VBox brand = new VBox(6, logo, tagline);
        brand.setPadding(new Insets(5, 10, 32, 10));

        Label workspace = label("WORKSPACE", 10, MUTED, true);
        workspace.setPadding(new Insets(0, 10, 7, 10));

        dashboardButton = navButton("Dashboard", FontAwesomeSolid.TH_LARGE);
        lostButton = navButton("Lost Items", FontAwesomeSolid.SEARCH);
        foundButton = navButton("Found Items", FontAwesomeSolid.BOX_OPEN);
        reportsButton = navButton("My Reports", FontAwesomeSolid.CLIPBOARD_LIST);
        settingsButton = navButton("Settings", FontAwesomeSolid.SLIDERS_H);

        dashboardButton.setOnAction(e -> showDashboard());
        lostButton.setOnAction(e -> showItems("Lost"));
        foundButton.setOnAction(e -> showItems("Found"));
        reportsButton.setOnAction(e -> showItems("All"));
        settingsButton.setOnAction(e -> showSettings());

        adminButton = navButton("Admin Overview", FontAwesomeSolid.USERS);
        adminButton.setOnAction(e -> showAdminOverview());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        UserSession.User user = UserSession.getCurrentUser();
        Label avatar = label(
                user.getFullName().substring(0, 1).toUpperCase(),
                17, BG, true
        );
        StackPane avatarCircle = new StackPane(avatar);
        avatarCircle.setMinSize(39, 39);
        avatarCircle.setMaxSize(39, 39);
        avatarCircle.setStyle(
                "-fx-background-color:" + LIME + ";" +
                "-fx-background-radius:50;"
        );

        VBox identity = new VBox(4,
                label(user.getFullName(), 12, TEXT, true),
                label(user.getRole(), 10, MUTED, false)
        );

        HBox profile = new HBox(11, avatarCircle, identity);
        profile.setAlignment(Pos.CENTER_LEFT);
        profile.setPadding(new Insets(14, 8, 14, 8));

        Button logout = subtleButton("↗   Sign out");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> {
            UserSession.logout();
            showLoginScreen();
        });

        side.getChildren().addAll(
                brand, workspace,
                dashboardButton, lostButton, foundButton, reportsButton
        );

        if (user.isAdmin()) side.getChildren().add(adminButton);

        side.getChildren().addAll(settingsButton, spacer, new Separator(), profile, logout);
        return side;
    }

    private Button navButton(String text, FontAwesomeSolid glyph) {
        Button b = new Button(text);
        FontIcon icon = new FontIcon(glyph);
        icon.setIconColor(Color.web(MUTED));
        icon.setIconSize(15);
        b.setGraphic(icon);
        b.setGraphicTextGap(14);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setPadding(new Insets(13, 12, 13, 12));
        b.setStyle(
                "-fx-background-color:transparent;" +
                "-fx-text-fill:#AAB4AA;" +
                "-fx-font-size:13px;" +
                "-fx-background-radius:10;" +
                "-fx-cursor:hand;"
        );
        b.setOnMouseEntered(e -> {
            if (!b.getStyleClass().contains("nav-current")) {
                b.setStyle("-fx-background-color:#1A231B;-fx-text-fill:white;-fx-background-radius:10;-fx-padding:13 12 13 12;");
            }
        });
        b.setOnMouseExited(e -> {
            if (!b.getStyleClass().contains("nav-current")) {
                b.setStyle("-fx-background-color:transparent;-fx-text-fill:#AAB4AA;-fx-background-radius:10;-fx-padding:13 12 13 12;");
            }
        });
        return b;
    }

    private void updateNavigation() {
        Button[] all = {
                dashboardButton, lostButton, foundButton,
                reportsButton, settingsButton, adminButton
        };

        for (Button b : all) {
            if (b == null) continue;
            b.getStyleClass().remove("nav-current");
            b.setStyle(
                    "-fx-background-color:transparent;" +
                    "-fx-text-fill:#AAB4AA;" +
                    "-fx-font-size:13px;" +
                    "-fx-background-radius:10;" +
                    "-fx-padding:13 12 13 12;"
            );
        }

        Button active = switch (currentPage) {
            case "Dashboard" -> dashboardButton;
            case "Lost Items" -> lostButton;
            case "Found Items" -> foundButton;
            case "My Reports" -> reportsButton;
            case "Settings" -> settingsButton;
            case "Admin Overview" -> adminButton;
            default -> dashboardButton;
        };

        if (active != null) {
            active.getStyleClass().add("nav-current");
            active.setStyle(
                    "-fx-background-color:#263323;" +
                    "-fx-text-fill:" + LIME + ";" +
                    "-fx-font-size:13px;" +
                    "-fx-font-weight:bold;" +
                    "-fx-background-radius:10;" +
                    "-fx-border-color:#465A36;" +
                    "-fx-border-radius:10;" +
                    "-fx-padding:13 12 13 12;"
            );
        }
    }

    private void preparePage(String title, String subtitle) {
        currentPage = title;
        content.getChildren().clear();
        updateNavigation();

        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titles = new VBox(6);
        titles.getChildren().addAll(
                eyebrow("CAMPUSX  /  " + title),
                label(title, 30, TEXT, true),
                label(subtitle, 12, MUTED, false)
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button report = actionButton("+  Report an item");
        report.setOnAction(e -> showReportDialog());

        header.getChildren().addAll(titles, spacer, report);
        content.getChildren().add(header);
    }

    private void animatePage() {
        content.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(250), content);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
        if (mainScroll != null) mainScroll.setVvalue(0);
    }

    // =====================================================
    // DASHBOARD
    // =====================================================

    private void showDashboard() {
        UserSession.User user = UserSession.getCurrentUser();

        preparePage(
                "Dashboard",
                getGreeting() + ", " + user.getFullName() +
                " — here's your campus activity at a glance."
        );

        // Hero banner
        HBox hero = new HBox(25);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(30));
        hero.setStyle(
                "-fx-background-color:linear-gradient(to right,#1C2A1D,#172019);" +
                "-fx-background-radius:20;" +
                "-fx-border-color:#34452E;" +
                "-fx-border-radius:20;"
        );

        VBox heroLeft = new VBox(13);
        HBox.setHgrow(heroLeft, Priority.ALWAYS);

        heroLeft.getChildren().addAll(
                eyebrow("THE CAMPUSX COMMUNITY"),
                label("Lost something?\nLet's bring it back.", 31, TEXT, true),
                label("Report missing belongings or help someone recover what they've lost.", 13, MUTED, false)
        );

        Button create = actionButton("+  Create a report");
        create.setOnAction(e -> showReportDialog());

        VBox heroRight = new VBox(8);
        heroRight.setAlignment(Pos.CENTER);
        heroRight.setMinWidth(185);
        heroRight.setPadding(new Insets(20));
        heroRight.setStyle(
                "-fx-background-color:#273827;" +
                "-fx-background-radius:17;"
        );

        heroRight.getChildren().addAll(
                label("✦", 38, LIME, true),
                label("ONE CAMPUS", 11, TEXT, true),
                label("ONE COMMUNITY", 10, MUTED, false)
        );

        hero.getChildren().addAll(heroLeft, create, heroRight);

        // KPI cards
        HBox stats = new HBox(14);
        stats.getChildren().addAll(
                metricCard("01", "TOTAL REPORTS", countCampus("All"), "All reported belongings", LIME),
                metricCard("02", "LOST ITEMS", countCampus("Lost"), "Waiting to be found", "#FF9B78"),
                metricCard("03", "FOUND ITEMS", countCampus("Found"), "Ready for collection", "#76C9FF"),
                metricCard("04", "RETURNED", countCampus("Returned"), "Successfully reunited", "#A9E6A0")
        );

        for (Node n : stats.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Analytics
        HBox analytics = new HBox(15);
        VBox status = analyticsCard("REPORT STATUS", "Distribution across campus", createPieChart());
        VBox weekly = analyticsCard("REPORT ACTIVITY", "Reports from the last seven days", createWeeklyChart());
        HBox.setHgrow(status, Priority.ALWAYS);
        HBox.setHgrow(weekly, Priority.ALWAYS);
        analytics.getChildren().addAll(status, weekly);

        VBox locations = analyticsCard(
                "CAMPUS HOTSPOTS",
                "Locations with the most reports",
                createLocationChart()
        );

        // Recent feed
        HBox recentHeader = new HBox(10);
        recentHeader.setAlignment(Pos.CENTER_LEFT);
        Label recentTitle = sectionTitle("Latest activity");
        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);
        Button viewAll = subtleButton("View my reports  →");
        viewAll.setOnAction(e -> showItems("All"));
        recentHeader.getChildren().addAll(recentTitle, push, viewAll);

        VBox recent = new VBox(12);
        loadRecentItems(recent);

        content.getChildren().addAll(
                hero,
                eyebrow("LIVE CAMPUS OVERVIEW"),
                stats,
                analytics,
                locations,
                recentHeader,
                recent
        );

        animatePage();
    }

    private String getGreeting() {
        int h = LocalTime.now().getHour();
        if (h >= 5 && h < 12) return "Good morning";
        if (h >= 12 && h < 17) return "Good afternoon";
        if (h >= 17 && h < 21) return "Good evening";
        return "Good night";
    }

    private VBox metricCard(
            String number, String title, int value,
            String description, String accent
    ) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(19));
        card.setMinHeight(145);
        card.setStyle(
                "-fx-background-color:" + PANEL + ";" +
                "-fx-background-radius:16;" +
                "-fx-border-color:" + BORDER + ";" +
                "-fx-border-radius:16;"
        );

        HBox top = new HBox();
        top.setAlignment(Pos.CENTER_LEFT);
        Label index = label(number, 10, accent, true);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label dot = label("●", 10, accent, true);
        top.getChildren().addAll(index, spacer, dot);

        Label heading = label(title, 10, MUTED, true);
        Label count = label(String.valueOf(value), 31, TEXT, true);
        Label note = label(description, 10, MUTED, false);

        card.getChildren().addAll(top, heading, count, note);
        return card;
    }

    private VBox analyticsCard(String title, String subtitle, Node chart) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(19));
        card.setMinHeight(300);
        stylePanel(card);

        card.getChildren().addAll(
                eyebrow(title),
                label(subtitle, 11, MUTED, false),
                chart
        );

        VBox.setVgrow(chart, Priority.ALWAYS);
        return card;
    }

    private PieChart createPieChart() {
        PieChart chart = new PieChart();
        chart.setLegendVisible(true);
        chart.setLabelsVisible(true);
        chart.setAnimated(true);
        chart.setMinHeight(220);

        String sql = "SELECT status, COUNT(*) total FROM items GROUP BY status";

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                chart.getData().add(new PieChart.Data(
                        rs.getString("status"), rs.getInt("total")
                ));
            }
        } catch (Exception e) {
            System.out.println("Pie chart: " + e.getMessage());
        }

        if (chart.getData().isEmpty()) chart.setTitle("No reports yet");
        return chart;
    }

    private LineChart<String, Number> createWeeklyChart() {
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        x.setLabel("Date");
        y.setLabel("Reports");

        LineChart<String, Number> chart = new LineChart<>(x, y);
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setCreateSymbols(true);
        chart.setMinHeight(220);

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        String sql = """
                SELECT DATE(date_reported) report_day, COUNT(*) total
                FROM items
                WHERE date_reported >= CURDATE() - INTERVAL 6 DAY
                GROUP BY DATE(date_reported)
                ORDER BY report_day
                """;

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                String date = rs.getDate("report_day").toString();
                series.getData().add(new XYChart.Data<>(
                        date.substring(5), rs.getInt("total")
                ));
            }
        } catch (Exception e) {
            System.out.println("Weekly chart: " + e.getMessage());
        }

        chart.getData().add(series);
        return chart;
    }

    private BarChart<String, Number> createLocationChart() {
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        x.setLabel("Location");
        y.setLabel("Reports");

        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setMinHeight(230);

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        String sql = """
                SELECT location, COUNT(*) total
                FROM items
                GROUP BY location
                ORDER BY total DESC
                LIMIT 5
                """;

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(
                        rs.getString("location"), rs.getInt("total")
                ));
            }
        } catch (Exception e) {
            System.out.println("Location chart: " + e.getMessage());
        }

        chart.getData().add(series);
        return chart;
    }

    private int countCampus(String status) {
        String sql = "SELECT COUNT(*) FROM items";
        if (!status.equals("All")) sql += " WHERE status=?";

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)
        ) {
            if (!status.equals("All")) ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (Exception e) {
            System.out.println("Campus count: " + e.getMessage());
        }
        return 0;
    }

    private void loadRecentItems(VBox container) {
        String sql = itemSelectSql() + " ORDER BY date_reported DESC LIMIT 5";

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                container.getChildren().add(itemRow(rs));
            }
            if (!any) container.getChildren().add(emptyMessage("No reports yet. Be the first to report an item."));
        } catch (Exception e) {
            e.printStackTrace();
            showError("Could not load recent items: " + e.getMessage());
        }
    }

    // =====================================================
    // ITEM LISTS
    // =====================================================

    private String itemSelectSql() {
        return "SELECT * FROM items WHERE 1=1";
    }

    private void showItems(String filter) {
        String title = filter.equals("All") ? "My Reports" : filter + " Items";
        preparePage(title, filter.equals("All")
                ? "Manage the items you have reported."
                : "Explore items reported by students across campus.");

        HBox searchBar = new HBox(12);
        searchBar.setAlignment(Pos.CENTER_LEFT);

        TextField search = new TextField();
        search.setPromptText("Search items by name...");
        search.setMaxWidth(500);
        search.getStyleClass().add("search-field");

        Label count = label("", 11, MUTED, false);
        searchBar.getChildren().addAll(search, count);

        VBox items = new VBox(12);
        content.getChildren().addAll(searchBar, items);

        Runnable load = () -> {
            items.getChildren().clear();

            String sql = itemSelectSql() + " AND item_name LIKE ?";
            if (!filter.equals("All")) sql += " AND status=?";
            if (filter.equals("All") && !UserSession.getCurrentUser().isAdmin()) {
                sql += " AND user_id=?";
            }
            sql += " ORDER BY date_reported DESC";

            try (
                    Connection c = DatabaseConnection.getConnection();
                    PreparedStatement ps = c.prepareStatement(sql)
            ) {
                int i = 1;
                ps.setString(i++, "%" + search.getText().trim() + "%");

                if (!filter.equals("All")) ps.setString(i++, filter);

                if (filter.equals("All") && !UserSession.getCurrentUser().isAdmin()) {
                    ps.setInt(i, UserSession.getCurrentUser().getId());
                }

                try (ResultSet rs = ps.executeQuery()) {
                    int total = 0;
                    while (rs.next()) {
                        total++;
                        items.getChildren().add(itemRow(rs));
                    }
                    count.setText(total + " ITEMS");
                    if (total == 0) {
                        items.getChildren().add(emptyMessage("No matching items found."));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                showError("Could not load items: " + e.getMessage());
            }
        };

        search.textProperty().addListener((obs, oldValue, newValue) -> load.run());
        load.run();
        animatePage();
    }

    private HBox itemRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int ownerId = rs.getInt("user_id");
        String name = rs.getString("item_name");
        String category = rs.getString("category");
        String description = rs.getString("description");
        String location = rs.getString("location");
        String status = rs.getString("status");
        String imagePath = rs.getString("image_path");
        String date = rs.getString("date_reported");

        boolean canManage = UserSession.getCurrentUser().isAdmin()
                || ownerId == UserSession.getCurrentUser().getId();

        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14));
        row.setStyle(
                "-fx-background-color:" + PANEL + ";" +
                "-fx-background-radius:16;" +
                "-fx-border-color:" + BORDER + ";" +
                "-fx-border-radius:16;"
        );

        StackPane photo = new StackPane();
        photo.setMinSize(94, 94);
        photo.setMaxSize(94, 94);
        photo.setStyle(
                "-fx-background-color:#202920;" +
                "-fx-background-radius:13;"
        );

        boolean loaded = false;
        if (imagePath != null && !imagePath.isBlank()) {
            File file = new File(imagePath);
            if (file.exists()) {
                try {
                    ImageView image = new ImageView(new Image(file.toURI().toString()));
                    image.setFitWidth(94);
                    image.setFitHeight(94);
                    image.setPreserveRatio(false);
                    photo.getChildren().add(image);
                    loaded = true;
                } catch (Exception ignored) {}
            }
        }

        if (!loaded) {
            Label icon = label(getDefaultIcon(name, category), 34, TEXT, true);
            photo.getChildren().add(icon);
        }

        VBox details = new VBox(7);
        HBox.setHgrow(details, Priority.ALWAYS);

        Label itemName = label(name, 17, TEXT, true);
        Label meta = label(
                (category == null ? "Uncategorised" : category)
                        + "   ·   " + (location == null ? "Unknown location" : location),
                11, MUTED, false
        );

        Label desc = label(
                description == null || description.isBlank()
                        ? "No description provided."
                        : description,
                11, MUTED, false
        );
        desc.setWrapText(true);

        Label dateLabel = label("REPORTED  " + (date == null ? "" : date), 9, MUTED, true);

        details.getChildren().addAll(itemName, meta, desc, dateLabel);

        Label badge = label(status.toUpperCase(), 10, statusColor(status), true);
        badge.setPadding(new Insets(7, 10, 7, 10));
        badge.setStyle(
                "-fx-background-color:" + statusBackground(status) + ";" +
                "-fx-background-radius:20;"
        );

        Button manage = subtleButton(canManage ? "Manage  →" : "View  →");
        manage.setOnAction(e -> showItemDetails(
                id, name, category, description, location, status, imagePath, date
        ));

        row.getChildren().addAll(photo, details, badge, manage);

        row.setOnMouseEntered(e -> row.setStyle(
                "-fx-background-color:#19221A;" +
                "-fx-background-radius:16;" +
                "-fx-border-color:#465A36;" +
                "-fx-border-radius:16;"
        ));

        row.setOnMouseExited(e -> row.setStyle(
                "-fx-background-color:" + PANEL + ";" +
                "-fx-background-radius:16;" +
                "-fx-border-color:" + BORDER + ";" +
                "-fx-border-radius:16;"
        ));

        row.setOnMouseClicked(e -> {
            if (e.getTarget() instanceof Button) return;
            showItemDetails(id, name, category, description, location, status, imagePath, date);
        });

        return row;
    }

    private String statusColor(String status) {
        return switch (status) {
            case "Lost" -> "#FFAE91";
            case "Found" -> "#8DD5FF";
            default -> "#B8ECA7";
        };
    }

    private String statusBackground(String status) {
        return switch (status) {
            case "Lost" -> "#38251F";
            case "Found" -> "#1D303B";
            default -> "#243524";
        };
    }

    private String getDefaultIcon(String name, String category) {
        String text = ((name == null ? "" : name) + " " +
                (category == null ? "" : category)).toLowerCase();

        if (text.contains("laptop") || text.contains("computer")) return "💻";
        if (text.contains("earbud") || text.contains("headphone")) return "🎧";
        if (text.contains("wallet")) return "👛";
        if (text.contains("bag") || text.contains("backpack")) return "🎒";
        if (text.contains("phone")) return "📱";
        if (text.contains("watch")) return "⌚";
        if (text.contains("book")) return "📚";
        if (text.contains("key")) return "🔑";
        return "📦";
    }

    // =====================================================
    // ITEM DETAILS
    // =====================================================

    private void showItemDetails(
            int id, String name, String category, String description,
            String location, String status, String imagePath, String date
    ) {
        Stage popup = new Stage();
        popup.initOwner(primaryStage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("CampusX | Item details");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(24));
        layout.setStyle("-fx-background-color:" + BG + ";");

        StackPane imageHolder = new StackPane();
        imageHolder.setMinHeight(210);
        imageHolder.setStyle(
                "-fx-background-color:#1A241B;" +
                "-fx-background-radius:16;"
        );

        if (imagePath != null && !imagePath.isBlank() && new File(imagePath).exists()) {
            try {
                ImageView image = new ImageView(new Image(new File(imagePath).toURI().toString()));
                image.setFitWidth(390);
                image.setFitHeight(200);
                image.setPreserveRatio(true);
                imageHolder.getChildren().add(image);
            } catch (Exception e) {
                imageHolder.getChildren().add(label(getDefaultIcon(name, category), 45, TEXT, true));
            }
        } else {
            imageHolder.getChildren().add(label(getDefaultIcon(name, category), 45, TEXT, true));
        }

        Label heading = label(name, 24, TEXT, true);
        heading.setWrapText(true);

        Label badge = label(status.toUpperCase(), 10, statusColor(status), true);
        badge.setPadding(new Insets(7, 12, 7, 12));
        badge.setStyle("-fx-background-color:" + statusBackground(status) + ";-fx-background-radius:20;");

        Label info = label(
                "CATEGORY     " + category + "\n\n" +
                "LOCATION       " + location + "\n\n" +
                "REPORTED        " + date,
                12, MUTED, false
        );
        info.setWrapText(true);

        Label descHeading = sectionTitle("Description");
        Label desc = label(
                description == null || description.isBlank()
                        ? "No description provided."
                        : description,
                13, MUTED, false
        );
        desc.setWrapText(true);

        layout.getChildren().addAll(imageHolder, heading, badge, info, descHeading, desc);

        boolean canManage = canManageItem(id);

        if (canManage) {
            HBox actions = new HBox(9);
            actions.setAlignment(Pos.CENTER);

            Button edit = actionButton("Edit item");
            Button returned = subtleButton("Mark returned");
            Button delete = subtleButton("Delete");

            returned.setDisable("Returned".equals(status));

            edit.setOnAction(e -> {
                popup.close();
                showEditDialog(id, name, category, description, location, status, imagePath);
            });

            returned.setOnAction(e -> {
                if (confirm("Mark this item as returned?")) {
                    updateStatus(id, "Returned");
                    popup.close();
                    refreshCurrentPage();
                }
            });

            delete.setOnAction(e -> {
                if (confirm("Delete this item permanently?")) {
                    deleteItem(id);
                    popup.close();
                    refreshCurrentPage();
                }
            });

            actions.getChildren().addAll(edit, returned, delete);
            layout.getChildren().add(actions);
        }

        Button close = subtleButton("Close");
        close.setMaxWidth(Double.MAX_VALUE);
        close.setOnAction(e -> popup.close());
        layout.getChildren().add(close);

        ScrollPane scroll = new ScrollPane(layout);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background:" + BG + ";-fx-background-color:" + BG + ";");

        Scene scene = new Scene(scroll, 500, 650);
        addCss(scene);
        popup.setScene(scene);
        popup.showAndWait();
    }

    private boolean canManageItem(int id) {
        if (UserSession.getCurrentUser().isAdmin()) return true;

        String sql = "SELECT user_id FROM items WHERE id=?";
        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() &&
                        rs.getInt("user_id") == UserSession.getCurrentUser().getId();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =====================================================
    // REPORT ITEM
    // =====================================================

    private void showReportDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Report an item");
        dialog.setHeaderText("Add a lost or found item");

        ButtonType submitButton = new ButtonType(
                "Submit report", ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(submitButton, ButtonType.CANCEL);

        TextField name = new TextField();
        name.setPromptText("Item name");

        ComboBox<String> category = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Electronics", "Accessories", "Bags",
                        "Books", "Clothing", "Other"
                )
        );
        category.setPromptText("Select category");

        TextField location = new TextField();
        location.setPromptText("Where was it lost or found?");

        TextArea description = new TextArea();
        description.setPromptText("Describe the item...");
        description.setPrefRowCount(3);
        description.setWrapText(true);

        ComboBox<String> status = new ComboBox<>(
                FXCollections.observableArrayList("Lost", "Found")
        );
        status.setValue("Lost");

        File[] selectedFile = new File[1];
        Label imageName = new Label("No image selected");
        ImageView preview = new ImageView();
        preview.setFitWidth(120);
        preview.setFitHeight(90);
        preview.setPreserveRatio(true);

        Button choose = subtleButton("Choose image");
        choose.setOnAction(e -> {
            File file = chooseImageFile(dialog.getDialogPane().getScene().getWindow());
            if (file != null) {
                selectedFile[0] = file;
                imageName.setText(file.getName());
                preview.setImage(new Image(file.toURI().toString()));
            }
        });

        GridPane form = createFormGrid();
        addFormRow(form, "Item name", name, 0);
        addFormRow(form, "Category", category, 1);
        addFormRow(form, "Location", location, 2);
        addFormRow(form, "Description", description, 3);
        addFormRow(form, "Status", status, 4);
        addFormRow(form, "Image", new VBox(7, choose, imageName, preview), 5);

        dialog.getDialogPane().setContent(form);
        styleDialog(dialog);

        Button submit = (Button) dialog.getDialogPane().lookupButton(submitButton);
        submit.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (name.getText().isBlank() || location.getText().isBlank() || category.getValue() == null) {
                event.consume();
                showError("Enter an item name, category and location.");
                return;
            }

            try {
                String savedImage = selectedFile[0] == null ? null : saveUploadedImage(selectedFile[0]);

                String sql = """
                        INSERT INTO items
                        (item_name, category, description, location, status, image_path, user_id)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """;

                try (
                        Connection c = DatabaseConnection.getConnection();
                        PreparedStatement ps = c.prepareStatement(sql)
                ) {
                    ps.setString(1, name.getText().trim());
                    ps.setString(2, category.getValue());
                    ps.setString(3, description.getText().trim());
                    ps.setString(4, location.getText().trim());
                    ps.setString(5, status.getValue());
                    ps.setString(6, savedImage);
                    ps.setInt(7, UserSession.getCurrentUser().getId());
                    ps.executeUpdate();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                event.consume();
                showError("Could not save report: " + ex.getMessage());
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == submitButton) {
            showSuccess("Your item has been reported successfully!");
            refreshCurrentPage();
        }
    }

    // =====================================================
    // EDIT ITEM
    // =====================================================

    private void showEditDialog(
            int id, String oldName, String oldCategory, String oldDescription,
            String oldLocation, String oldStatus, String oldImage
    ) {
        if (!canManageItem(id)) {
            showError("You are not allowed to edit this item.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit item");
        dialog.setHeaderText("Update item information");

        ButtonType saveButton = new ButtonType("Save changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        TextField name = new TextField(oldName);

        ComboBox<String> category = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Electronics", "Accessories", "Bags",
                        "Books", "Clothing", "Other"
                )
        );
        category.setValue(category.getItems().contains(oldCategory) ? oldCategory : "Other");

        TextField location = new TextField(oldLocation);

        TextArea description = new TextArea(oldDescription == null ? "" : oldDescription);
        description.setWrapText(true);
        description.setPrefRowCount(3);

        ComboBox<String> status = new ComboBox<>(
                FXCollections.observableArrayList("Lost", "Found", "Returned")
        );
        status.setValue(oldStatus);

        File[] newImage = new File[1];
        Label imageName = new Label(oldImage == null ? "No image selected" : new File(oldImage).getName());

        Button choose = subtleButton("Choose new image");
        choose.setOnAction(e -> {
            File file = chooseImageFile(dialog.getDialogPane().getScene().getWindow());
            if (file != null) {
                newImage[0] = file;
                imageName.setText(file.getName());
            }
        });

        GridPane form = createFormGrid();
        addFormRow(form, "Item name", name, 0);
        addFormRow(form, "Category", category, 1);
        addFormRow(form, "Location", location, 2);
        addFormRow(form, "Description", description, 3);
        addFormRow(form, "Status", status, 4);
        addFormRow(form, "Image", new VBox(7, choose, imageName), 5);

        dialog.getDialogPane().setContent(form);
        styleDialog(dialog);

        Button save = (Button) dialog.getDialogPane().lookupButton(saveButton);
        save.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (name.getText().isBlank() || location.getText().isBlank()
                    || category.getValue() == null || status.getValue() == null) {
                event.consume();
                showError("Complete all required fields.");
                return;
            }

            try {
                String imagePath = oldImage;
                if (newImage[0] != null) imagePath = saveUploadedImage(newImage[0]);

                String sql = """
                        UPDATE items
                        SET item_name=?, category=?, description=?,
                            location=?, status=?, image_path=?
                        WHERE id=?
                        """;

                if (!UserSession.getCurrentUser().isAdmin()) sql += " AND user_id=?";

                try (
                        Connection c = DatabaseConnection.getConnection();
                        PreparedStatement ps = c.prepareStatement(sql)
                ) {
                    ps.setString(1, name.getText().trim());
                    ps.setString(2, category.getValue());
                    ps.setString(3, description.getText().trim());
                    ps.setString(4, location.getText().trim());
                    ps.setString(5, status.getValue());
                    ps.setString(6, imagePath);
                    ps.setInt(7, id);

                    if (!UserSession.getCurrentUser().isAdmin()) {
                        ps.setInt(8, UserSession.getCurrentUser().getId());
                    }

                    if (ps.executeUpdate() != 1) {
                        event.consume();
                        showError("The item could not be updated.");
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                event.consume();
                showError("Update failed: " + ex.getMessage());
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == saveButton) {
            showSuccess("Item updated successfully!");
            refreshCurrentPage();
        }
    }

    // =====================================================
    // ADMIN
    // =====================================================

    private void showAdminOverview() {
        if (!UserSession.getCurrentUser().isAdmin()) {
            showError("Admin access required.");
            return;
        }

        preparePage("Admin Overview", "Monitor campus reports and registered accounts.");

        HBox stats = new HBox(14);
        stats.getChildren().addAll(
                metricCard("01", "TOTAL ITEMS", countAll("items"), "All campus reports", LIME),
                metricCard("02", "REGISTERED USERS", countAll("users"), "CampusX accounts", "#76C9FF")
        );

        for (Node n : stats.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        VBox usersCard = new VBox(14);
        usersCard.setPadding(new Insets(22));
        stylePanel(usersCard);

        usersCard.getChildren().addAll(
                eyebrow("COMMUNITY"),
                sectionTitle("Registered users")
        );

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT full_name,email,role,created_at FROM users ORDER BY created_at DESC"
                );
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                HBox row = new HBox(12);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(12));
                row.setStyle("-fx-background-color:#192019;-fx-background-radius:12;");

                VBox details = new VBox(4);
                HBox.setHgrow(details, Priority.ALWAYS);
                details.getChildren().addAll(
                        label(rs.getString("full_name"), 13, TEXT, true),
                        label(rs.getString("email"), 11, MUTED, false)
                );

                Label role = label(rs.getString("role"), 10, LIME, true);
                row.getChildren().addAll(details, role);
                usersCard.getChildren().add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Could not load users: " + e.getMessage());
        }

        content.getChildren().addAll(stats, usersCard);
        animatePage();
    }

    private int countAll(String table) {
        if (!table.equals("items") && !table.equals("users")) return 0;

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM " + table);
                ResultSet rs = ps.executeQuery()
        ) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // =====================================================
    // SETTINGS
    // =====================================================

    private void showSettings() {
        preparePage("Settings", "Your CampusX account and application information.");

        VBox card = new VBox(16);
        card.setPadding(new Insets(26));
        stylePanel(card);

        UserSession.User user = UserSession.getCurrentUser();

        card.getChildren().addAll(
                eyebrow("ACCOUNT"),
                sectionTitle("Account information"),
                label("Name     " + user.getFullName(), 13, TEXT, false),
                label("Email     " + user.getEmail(), 13, TEXT, false),
                label("Role       " + user.getRole(), 13, TEXT, false),
                new Separator(),
                sectionTitle("About CampusX"),
                label(
                        "CampusX is a Smart Campus Lost & Found Management System.\n\n" +
                        "Application: JavaFX\nDatabase: MySQL\nVersion: 3.0",
                        12, MUTED, false
                )
        );

        content.getChildren().add(card);
        animatePage();
    }

    // =====================================================
    // DATABASE, FILES AND GENERAL HELPERS
    // =====================================================

    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(13);
        grid.setPadding(new Insets(14));

        ColumnConstraints first = new ColumnConstraints();
        first.setMinWidth(95);

        ColumnConstraints second = new ColumnConstraints();
        second.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(first, second);
        return grid;
    }

    private void addFormRow(GridPane grid, String text, Node field, int row) {
        Label heading = new Label(text);
        heading.getStyleClass().add("form-label");

        if (field instanceof Region region) region.setMaxWidth(Double.MAX_VALUE);

        grid.add(heading, 0, row);
        grid.add(field, 1, row);
    }

    private File chooseImageFile(javafx.stage.Window window) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose item image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        return chooser.showOpenDialog(window);
    }

    private String saveUploadedImage(File file) throws Exception {
        Path folder = Path.of("uploads");
        Files.createDirectories(folder);

        String filename = UUID.randomUUID() + getExtension(file.getName());
        Path destination = folder.resolve(filename);

        Files.copy(file.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toString();
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : ".jpg";
    }

    private void updateStatus(int id, String status) {
        if (!canManageItem(id)) {
            showError("You cannot update this item.");
            return;
        }

        String sql = "UPDATE items SET status=? WHERE id=?";
        if (!UserSession.getCurrentUser().isAdmin()) sql += " AND user_id=?";

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setString(1, status);
            ps.setInt(2, id);

            if (!UserSession.getCurrentUser().isAdmin()) {
                ps.setInt(3, UserSession.getCurrentUser().getId());
            }

            ps.executeUpdate();
            showSuccess("Item marked as " + status + "!");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Could not update status: " + e.getMessage());
        }
    }

    private void deleteItem(int id) {
        if (!canManageItem(id)) {
            showError("You cannot delete this item.");
            return;
        }

        String sql = "DELETE FROM items WHERE id=?";
        if (!UserSession.getCurrentUser().isAdmin()) sql += " AND user_id=?";

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setInt(1, id);

            if (!UserSession.getCurrentUser().isAdmin()) {
                ps.setInt(2, UserSession.getCurrentUser().getId());
            }

            ps.executeUpdate();
            showSuccess("Item deleted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Could not delete item: " + e.getMessage());
        }
    }

    private void refreshCurrentPage() {
        switch (currentPage) {
            case "Dashboard" -> showDashboard();
            case "Lost Items" -> showItems("Lost");
            case "Found Items" -> showItems("Found");
            case "My Reports" -> showItems("All");
            case "Admin Overview" -> showAdminOverview();
            default -> showSettings();
        }
    }

    private Label emptyMessage(String text) {
        Label l = label(text, 13, MUTED, false);
        l.setWrapText(true);
        l.setPadding(new Insets(25));
        l.setMaxWidth(Double.MAX_VALUE);
        l.setStyle(
                "-fx-background-color:" + PANEL + ";" +
                "-fx-background-radius:14;" +
                "-fx-border-color:" + BORDER + ";" +
                "-fx-border-radius:14;"
        );
        return l;
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("CampusX");
        alert.setHeaderText(message);
        alert.setContentText("Please confirm this action.");
        styleDialog(alert);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("CampusX");
        alert.setHeaderText(title);
        alert.setContentText(message);
        styleDialog(alert);
        alert.showAndWait();
    }

    private void showError(String message) {
        showAlert(Alert.AlertType.ERROR, "Something went wrong", message);
    }

    private void showSuccess(String message) {
        showAlert(Alert.AlertType.INFORMATION, "Success", message);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
