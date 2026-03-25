package com.core2web;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class Testing extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    // ── Data Model ────────────────────────────────────────────────────────────

    public static class AttendanceRecord {
        private final SimpleStringProperty date;
        private final SimpleStringProperty status;
        private final SimpleStringProperty remarks;

        public AttendanceRecord(String date, String status, String remarks) {
            this.date    = new SimpleStringProperty(date);
            this.status  = new SimpleStringProperty(status);
            this.remarks = new SimpleStringProperty(remarks);
        }

        public String getDate()    { return date.get(); }
        public void   setDate(String v)    { date.set(v); }
        public String getStatus()  { return status.get(); }
        public void   setStatus(String v)  { status.set(v); }
        public String getRemarks() { return remarks.get(); }
        public void   setRemarks(String v) { remarks.set(v); }
    }

    public static class Student {
        private final SimpleStringProperty name;
        private final SimpleStringProperty rollNumber;
        private final ObservableList<AttendanceRecord> records;

        public Student(String name, String rollNumber) {
            this.name       = new SimpleStringProperty(name);
            this.rollNumber = new SimpleStringProperty(rollNumber);
            this.records    = FXCollections.observableArrayList();
        }

        public String getName()       { return name.get(); }
        public String getRollNumber() { return rollNumber.get(); }
        public ObservableList<AttendanceRecord> getRecords() { return records; }

        public long getPresentCount() {
            return records.stream().filter(r -> "Present".equals(r.getStatus())).count();
        }
        public long getAbsentCount() {
            return records.stream().filter(r -> "Absent".equals(r.getStatus())).count();
        }
        public double getPercentage() {
            if (records.isEmpty()) return 0;
            return getPresentCount() * 100.0 / records.size();
        }
    }

    // ── State ─────────────────────────────────────────────────────────────────

    private final ObservableList<Student> studentList = FXCollections.observableArrayList();
    private LocalDate selectedDate = LocalDate.now();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private Label dateDisplayLabel;
    private TableView<Student> mainTable;
    private HBox statsStrip;

    // ── Styles ────────────────────────────────────────────────────────────────

    private static final String PRESENT_ACTIVE =
        "-fx-background-color: #22c55e; -fx-text-fill: white; -fx-font-weight: bold; " +
        "-fx-font-size: 13px; -fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 5 14 5 14;";
    private static final String ABSENT_ACTIVE =
        "-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold; " +
        "-fx-font-size: 13px; -fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 5 14 5 14;";
    private static final String PRESENT_DIM =
        "-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-font-weight: bold; " +
        "-fx-font-size: 13px; -fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 5 14 5 14;";
    private static final String ABSENT_DIM =
        "-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-font-weight: bold; " +
        "-fx-font-size: 13px; -fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 5 14 5 14;";

    // ── Seed Data ─────────────────────────────────────────────────────────────

    private void seedData() {
        Student alice = new Student("Alice", "R001");
        alice.getRecords().add(new AttendanceRecord("23-07-2025", "Present", "On time"));
        alice.getRecords().add(new AttendanceRecord("24-07-2025", "Absent",  "Sick"));
        alice.getRecords().add(new AttendanceRecord("25-07-2025", "Present", ""));

        Student bob = new Student("Bob", "R002");
        bob.getRecords().add(new AttendanceRecord("23-07-2025", "Present", ""));
        bob.getRecords().add(new AttendanceRecord("24-07-2025", "Present", ""));

        Student carol = new Student("Carol", "R003");
        carol.getRecords().add(new AttendanceRecord("23-07-2025", "Absent", "Late"));
        carol.getRecords().add(new AttendanceRecord("25-07-2025", "Present", ""));

        studentList.addAll(alice, bob, carol);
    }

    // ── Start ─────────────────────────────────────────────────────────────────

    @Override
    public void start(Stage stage) {
        seedData();
        stage.setTitle("Student Attendance Tracker");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f0f4ff;");
        root.setTop(buildTopBar());

        VBox center = new VBox(16);
        center.setPadding(new Insets(16, 20, 20, 20));

        center.getChildren().add(buildDateRow());
        statsStrip = buildStatsStrip();
        center.getChildren().add(statsStrip);

        VBox tableCard = new VBox();
        tableCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 16; " +
            "-fx-effect: dropshadow(gaussian, rgba(99,102,241,0.12), 20, 0, 0, 4);"
        );
        mainTable = buildMainTable();
        tableCard.getChildren().add(mainTable);
        VBox.setVgrow(mainTable, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        center.getChildren().add(tableCard);

        root.setCenter(center);
        stage.setScene(new Scene(root, 1150, 760));
        stage.show();
    }

    // ── Top Bar ───────────────────────────────────────────────────────────────

    private HBox buildTopBar() {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(16, 28, 16, 28));
        bar.setStyle("-fx-background-color: linear-gradient(to right, #4f46e5, #7c3aed, #db2777);");

        Circle ic = new Circle(22);
        ic.setFill(Color.web("#ffffff22"));
        Label icLbl = new Label("📚");
        icLbl.setStyle("-fx-font-size: 22px;");
        StackPane icPane = new StackPane(ic, icLbl);

        Label title = new Label("Student Attendance Tracker");
        title.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label sub = new Label("Daily presence · Percentage · Full history");
        sub.setStyle("-fx-font-size: 12px; -fx-text-fill: rgba(255,255,255,0.7);");
        VBox tb = new VBox(2, title, sub);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button addBtn = new Button("＋  Add Student");
        addBtn.setStyle(
            "-fx-background-color: white; -fx-text-fill: #4f46e5; -fx-font-weight: bold; " +
            "-fx-font-size: 13px; -fx-background-radius: 10; -fx-cursor: hand; -fx-padding: 9 22 9 22;"
        );
        addBtn.setOnAction(e -> showAddStudentDialog());

        bar.getChildren().addAll(icPane, tb, sp, addBtn);
        return bar;
    }

    // ── Date Row ──────────────────────────────────────────────────────────────

    private HBox buildDateRow() {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label calLbl = new Label("📅  Session Date:");
        calLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #374151;");

        Button prev = navBtn("◀");
        prev.setOnAction(e -> { selectedDate = selectedDate.minusDays(1); onDateChange(); });

        dateDisplayLabel = new Label(selectedDate.format(fmt));
        dateDisplayLabel.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4f46e5; " +
            "-fx-background-color: #ede9fe; -fx-background-radius: 8; -fx-padding: 5 16 5 16;"
        );

        Button next = navBtn("▶");
        next.setOnAction(e -> { selectedDate = selectedDate.plusDays(1); onDateChange(); });

        DatePicker dp = new DatePicker(selectedDate);
        dp.setStyle("-fx-font-size: 12px;");
        dp.setOnAction(e -> { if (dp.getValue() != null) { selectedDate = dp.getValue(); onDateChange(); }});

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        TextField ns = searchField("🔍  Name");
        TextField rs = searchField("🔍  Roll No");

        FilteredList<Student> filtered = new FilteredList<>(studentList, p -> true);
        ns.textProperty().addListener((o, ov, nv) -> applyFilter(filtered, ns, rs));
        rs.textProperty().addListener((o, ov, nv) -> applyFilter(filtered, ns, rs));

        row.getChildren().addAll(calLbl, prev, dateDisplayLabel, next, dp, sp, ns, rs);
        return row;
    }

    private void applyFilter(FilteredList<Student> f, TextField ns, TextField rs) {
        f.setPredicate(s ->
            s.getName().toLowerCase().contains(ns.getText().toLowerCase()) &&
            s.getRollNumber().toLowerCase().contains(rs.getText().toLowerCase())
        );
    }

    private void onDateChange() {
        dateDisplayLabel.setText(selectedDate.format(fmt));
        mainTable.refresh();
        refreshStats();
    }

    private Button navBtn(String txt) {
        Button b = new Button(txt);
        b.setStyle(
            "-fx-background-color: white; -fx-text-fill: #4f46e5; -fx-font-weight: bold; " +
            "-fx-background-radius: 8; -fx-cursor: hand; " +
            "-fx-border-color: #c4b5fd; -fx-border-radius: 8; -fx-padding: 5 13 5 13;"
        );
        return b;
    }

    private TextField searchField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefWidth(170);
        tf.setStyle(
            "-fx-background-color: white; -fx-border-color: #e0e7ff; -fx-border-radius: 8; " +
            "-fx-background-radius: 8; -fx-font-size: 13px; -fx-padding: 6 12 6 12;"
        );
        return tf;
    }

    // ── Stats Strip ───────────────────────────────────────────────────────────

    private HBox buildStatsStrip() {
        HBox strip = new HBox(14);
        refreshStatsInto(strip);
        return strip;
    }

    private void refreshStats() {
        if (statsStrip != null) refreshStatsInto(statsStrip);
    }

    private void refreshStatsInto(HBox strip) {
        strip.getChildren().clear();
        String ds = selectedDate.format(fmt);
        long total    = studentList.size();
        long present  = studentList.stream().filter(s -> s.getRecords().stream().anyMatch(r -> r.getDate().equals(ds) && "Present".equals(r.getStatus()))).count();
        long absent   = studentList.stream().filter(s -> s.getRecords().stream().anyMatch(r -> r.getDate().equals(ds) && "Absent".equals(r.getStatus()))).count();
        long unmarked = total - present - absent;

        strip.getChildren().addAll(
            statCard("👥  Students",      String.valueOf(total),    "#4f46e5", "#ede9fe"),
            statCard("✅  Present",        String.valueOf(present),  "#16a34a", "#dcfce7"),
            statCard("❌  Absent",         String.valueOf(absent),   "#dc2626", "#fee2e2"),
            statCard("⏳  Not Marked",     String.valueOf(unmarked), "#d97706", "#fef3c7")
        );
    }

    private VBox statCard(String label, String val, String accent, String bg) {
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7280;");
        Label v = new Label(val);
        v.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");
        VBox card = new VBox(3, l, v);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14, 24, 14, 24));
        card.setStyle(
            "-fx-background-color: " + bg + "; -fx-background-radius: 14; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 10, 0, 0, 2);"
        );
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // ── Main Table ────────────────────────────────────────────────────────────

    private TableView<Student> buildMainTable() {
        TableView<Student> table = new TableView<>(studentList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-table-cell-border-color: #f1f5f9;");
        table.setFixedCellSize(54);

        // NAME
        TableColumn<Student, String> nameCol = new TableColumn<>("NAME");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label l = new Label("👤  " + item);
                l.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
                setGraphic(l);
            }
        });

        // ROLL NO
        TableColumn<Student, String> rollCol = new TableColumn<>("ROLL NO");
        rollCol.setCellValueFactory(new PropertyValueFactory<>("rollNumber"));
        rollCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label l = new Label(item);
                l.setStyle(
                    "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #4f46e5; " +
                    "-fx-background-color: #ede9fe; -fx-background-radius: 6; -fx-padding: 2 10 2 10;"
                );
                setGraphic(l);
            }
        });

        // DATE (live)
        TableColumn<Student, Void> dateCol = new TableColumn<>("DATE");
        dateCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Label l = new Label(selectedDate.format(fmt));
                l.setStyle(
                    "-fx-font-size: 12px; -fx-text-fill: #64748b; " +
                    "-fx-background-color: #f8fafc; -fx-background-radius: 6; -fx-padding: 2 8 2 8;"
                );
                setGraphic(l);
            }
        });

        // ATTENDANCE BUTTONS
        TableColumn<Student, Void> attCol = new TableColumn<>("ATTENDANCE");
        attCol.setPrefWidth(220);
        attCol.setCellFactory(c -> new TableCell<>() {
            private final Button pBtn = new Button("✓  Present");
            private final Button aBtn = new Button("✗  Absent");
            private final HBox box = new HBox(8, pBtn, aBtn);
            { box.setAlignment(Pos.CENTER_LEFT); }

            private void mark(String status) {
                Student s = getTableView().getItems().get(getIndex());
                String ds = selectedDate.format(fmt);
                Optional<AttendanceRecord> ex = s.getRecords().stream().filter(r -> r.getDate().equals(ds)).findFirst();
                if (ex.isPresent()) ex.get().setStatus(status);
                else s.getRecords().add(new AttendanceRecord(ds, status, ""));
                getTableView().refresh();
                refreshStats();
            }

            { pBtn.setOnAction(e -> mark("Present")); aBtn.setOnAction(e -> mark("Absent")); }

            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Student s = getTableView().getItems().get(getIndex());
                String ds = selectedDate.format(fmt);
                String status = s.getRecords().stream().filter(r -> r.getDate().equals(ds))
                    .map(AttendanceRecord::getStatus).findFirst().orElse("");
                if ("Present".equals(status))     { pBtn.setStyle(PRESENT_ACTIVE); aBtn.setStyle(ABSENT_DIM); }
                else if ("Absent".equals(status)) { pBtn.setStyle(PRESENT_DIM);    aBtn.setStyle(ABSENT_ACTIVE); }
                else                              { pBtn.setStyle(PRESENT_DIM);    aBtn.setStyle(ABSENT_DIM); }
                setGraphic(box);
            }
        });

        // ATTENDANCE %
        TableColumn<Student, Void> pctCol = new TableColumn<>("ATTENDANCE %");
        pctCol.setPrefWidth(170);
        pctCol.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Student s = getTableView().getItems().get(getIndex());
                double pct = s.getPercentage();
                String color = pct >= 75 ? "#16a34a" : pct >= 50 ? "#d97706" : "#dc2626";
                String bg    = pct >= 75 ? "#dcfce7" : pct >= 50 ? "#fef3c7" : "#fee2e2";

                Label badge = new Label(String.format("%.1f%%", pct));
                badge.setStyle(
                    "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + color + "; " +
                    "-fx-background-color: " + bg + "; -fx-background-radius: 20; -fx-padding: 2 10 2 10;"
                );

                // mini progress bar
                StackPane bar = new StackPane();
                bar.setPrefHeight(6); bar.setMaxWidth(110);
                Region bgR = new Region();
                bgR.setStyle("-fx-background-color: #e5e7eb; -fx-background-radius: 3;");
                bgR.setPrefSize(110, 6);
                Region fill = new Region();
                fill.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;");
                fill.setPrefSize(110 * pct / 100.0, 6);
                fill.setMaxWidth(110 * pct / 100.0);
                StackPane.setAlignment(fill, Pos.CENTER_LEFT);
                StackPane.setAlignment(bgR, Pos.CENTER_LEFT);
                bar.getChildren().addAll(bgR, fill);

                VBox box = new VBox(4, badge, bar);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        // ACTIONS
        TableColumn<Student, Void> actCol = new TableColumn<>("ACTIONS");
        actCol.setCellFactory(c -> new TableCell<>() {
            private final Button hist = new Button("📋 History");
            private final Button del  = new Button("🗑");
            private final HBox box = new HBox(8, hist, del);
            {
                hist.setStyle("-fx-background-color: #e0e7ff; -fx-text-fill: #4338ca; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                del.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 5 10 5 10;");
                hist.setOnAction(e -> { Student s = getTableView().getItems().get(getIndex()); showHistoryDialog(s); });
                del.setOnAction(e  -> { Student s = getTableView().getItems().get(getIndex()); studentList.remove(s); refreshStats(); });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(nameCol, rollCol, dateCol, attCol, pctCol, actCol);
        return table;
    }

    // ── Add Student ───────────────────────────────────────────────────────────

    private void showAddStudentDialog() {
        Stage d = new Stage();
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Add Student");
        VBox root = new VBox(14);
        root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color: #f8faff;");
        Label t = new Label("Add New Student");
        t.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        TextField nf = dialogField("Student Name");
        TextField rf = dialogField("Roll Number");
        Button save = new Button("Save");
        save.setStyle("-fx-background-color: linear-gradient(to right, #4f46e5, #7c3aed); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand; -fx-padding: 9 28 9 28; -fx-font-size: 13px;");
        save.setOnAction(e -> {
            if (!nf.getText().trim().isEmpty() && !rf.getText().trim().isEmpty()) {
                studentList.add(new Student(nf.getText().trim(), rf.getText().trim()));
                refreshStats();
                d.close();
            }
        });
        root.getChildren().addAll(t, labeledRow("Name", nf), labeledRow("Roll No", rf), save);
        d.setScene(new Scene(root, 380, 260));
        d.showAndWait();
    }

    // ── History Dialog ────────────────────────────────────────────────────────

    private void showHistoryDialog(Student student) {
        Stage d = new Stage();
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("History — " + student.getName());

        VBox root = new VBox(14);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8faff;");

        Label title = new Label("📋  " + student.getName() + "  (" + student.getRollNumber() + ")");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label summary = buildSummaryLabel(student);

        TableView<AttendanceRecord> table = new TableView<>(student.getRecords());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(44);
        table.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        TableColumn<AttendanceRecord, String> dc = new TableColumn<>("DATE");
        dc.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<AttendanceRecord, Void> sc = new TableColumn<>("STATUS");
        sc.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                String st = getTableView().getItems().get(getIndex()).getStatus();
                Label l = new Label("Present".equals(st) ? "✅  Present" : "❌  Absent");
                l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill:" + ("Present".equals(st) ? "#166534" : "#991b1b") + "; -fx-background-color:" + ("Present".equals(st) ? "#dcfce7" : "#fee2e2") + "; -fx-background-radius:6; -fx-padding:3 10 3 10;");
                setGraphic(l);
            }
        });

        TableColumn<AttendanceRecord, String> rc = new TableColumn<>("REMARKS");
        rc.setCellValueFactory(new PropertyValueFactory<>("remarks"));

        TableColumn<AttendanceRecord, Void> ec = new TableColumn<>("EDIT");
        ec.setCellFactory(col -> new TableCell<>() {
            private final Button eb = new Button("✏");
            { eb.setStyle("-fx-background-color:#e0e7ff;-fx-text-fill:#4338ca;-fx-background-radius:6;-fx-cursor:hand;");
              eb.setOnAction(e -> { AttendanceRecord r = getTableView().getItems().get(getIndex()); showEditRecordDialog(r, table, student, summary); mainTable.refresh(); }); }
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); setGraphic(empty ? null : eb); }
        });

        table.getColumns().addAll(dc, sc, rc, ec);

        Button addRec = new Button("＋  Add Record");
        addRec.setStyle("-fx-background-color:linear-gradient(to right,#4f46e5,#7c3aed);-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:8;-fx-cursor:hand;-fx-padding:8 20 8 20;");
        addRec.setOnAction(e -> { showAddRecordDialog(student, table, summary); refreshStats(); mainTable.refresh(); });

        root.getChildren().addAll(title, summary, table, addRec);
        VBox.setVgrow(table, Priority.ALWAYS);
        d.setScene(new Scene(root, 620, 500));
        d.showAndWait();
    }

    private Label buildSummaryLabel(Student student) {
        double pct = student.getPercentage();
        String color = pct >= 75 ? "#16a34a" : pct >= 50 ? "#d97706" : "#dc2626";
        String bg    = pct >= 75 ? "#dcfce7" : pct >= 50 ? "#fef3c7" : "#fee2e2";
        Label l = new Label(summaryText(student));
        l.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" + color + ";-fx-background-color:" + bg + ";-fx-background-radius:10;-fx-padding:8 16 8 16;");
        return l;
    }

    private String summaryText(Student s) {
        return String.format("✅ Present: %d   ❌ Absent: %d   📊 Total: %d   📈 %.1f%%",
            s.getPresentCount(), s.getAbsentCount(), s.getRecords().size(), s.getPercentage());
    }

    private void refreshSummaryLabel(Label l, Student s) {
        double pct = s.getPercentage();
        String color = pct >= 75 ? "#16a34a" : pct >= 50 ? "#d97706" : "#dc2626";
        String bg    = pct >= 75 ? "#dcfce7" : pct >= 50 ? "#fef3c7" : "#fee2e2";
        l.setText(summaryText(s));
        l.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" + color + ";-fx-background-color:" + bg + ";-fx-background-radius:10;-fx-padding:8 16 8 16;");
    }

    // ── Edit Record ───────────────────────────────────────────────────────────

    private void showEditRecordDialog(AttendanceRecord rec, TableView<AttendanceRecord> table, Student student, Label summary) {
        Stage d = new Stage();
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Edit Record");
        VBox root = new VBox(14);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color:#f8faff;");
        Label t = new Label("Edit Attendance Record");
        t.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#1e293b;");
        ComboBox<String> sb = new ComboBox<>();
        sb.getItems().addAll("Present", "Absent");
        sb.setValue(rec.getStatus());
        sb.setStyle("-fx-font-size:13px;-fx-pref-width:200;");
        TextField rf = dialogField("Remarks");
        rf.setText(rec.getRemarks());
        Button save = new Button("Save");
        save.setStyle("-fx-background-color:#4f46e5;-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:8;-fx-cursor:hand;-fx-padding:8 24 8 24;");
        save.setOnAction(e -> { rec.setStatus(sb.getValue()); rec.setRemarks(rf.getText().trim()); table.refresh(); refreshSummaryLabel(summary, student); d.close(); });
        root.getChildren().addAll(t, labeledRow("Status", sb), labeledRow("Remarks", rf), save);
        d.setScene(new Scene(root, 360, 260));
        d.showAndWait();
    }

    // ── Add Record ────────────────────────────────────────────────────────────

    private void showAddRecordDialog(Student student, TableView<AttendanceRecord> table, Label summary) {
        Stage d = new Stage();
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Add Record");
        VBox root = new VBox(14);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color:#f8faff;");
        Label t = new Label("Add Attendance Record");
        t.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#1e293b;");
        DatePicker dp = new DatePicker(selectedDate);
        ComboBox<String> sb = new ComboBox<>();
        sb.getItems().addAll("Present", "Absent");
        sb.setPromptText("Select status");
        sb.setStyle("-fx-font-size:13px;-fx-pref-width:200;");
        TextField rf = dialogField("Remarks (optional)");
        Button save = new Button("Save");
        save.setStyle("-fx-background-color:#22c55e;-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:8;-fx-cursor:hand;-fx-padding:8 24 8 24;");
        save.setOnAction(e -> {
            if (dp.getValue() != null && sb.getValue() != null) {
                String ds = dp.getValue().format(fmt);
                student.getRecords().removeIf(r -> r.getDate().equals(ds));
                student.getRecords().add(new AttendanceRecord(ds, sb.getValue(), rf.getText().trim()));
                table.refresh();
                refreshSummaryLabel(summary, student);
                d.close();
            }
        });
        root.getChildren().addAll(t, labeledRow("Date", dp), labeledRow("Status", sb), labeledRow("Remarks", rf), save);
        d.setScene(new Scene(root, 370, 310));
        d.showAndWait();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private TextField dialogField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color:white;-fx-border-color:#c7d2fe;-fx-border-radius:8;-fx-background-radius:8;-fx-font-size:13px;-fx-padding:7 12 7 12;");
        return tf;
    }

    private HBox labeledRow(String label, javafx.scene.Node field) {
        Label l = new Label(label);
        l.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#374151;-fx-min-width:75;");
        l.setAlignment(Pos.CENTER_RIGHT);
        HBox row = new HBox(12, l, field);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(field, Priority.ALWAYS);
        return row;
    }
}