import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

interface Task {
    void displayTaskDetails();
    String toDisplayString();
    String getName();
    String getSubject();
    String getDeadline();
    LocalDate getDeadlineDate();
    boolean isCompleted();
    void setCompleted(boolean completed);
}

class AssignmentTask implements Task {
    private String title, subject, dueDate;
    private boolean completed = false;
    AssignmentTask(String title, String subject, String dueDate) { this.title = title; this.subject = subject; this.dueDate = dueDate; }
    public void displayTaskDetails() { System.out.println("Assignment: " + title + " | Due: " + dueDate); }
    public String toDisplayString() { return (completed ? "✓ " : "") + "Assignment: " + title + " [" + subject + "] - Due: " + dueDate; }
    public String getName() { return title; }
    public String getSubject() { return subject; }
    public String getDeadline() { return dueDate; }
    public LocalDate getDeadlineDate() { return LocalDate.parse(dueDate); }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean c) { completed = c; }
    public String toString() { return toDisplayString(); }
}

class ExamTask implements Task {
    private String subject, examDate;
    private boolean completed = false;
    ExamTask(String subject, String examDate) { this.subject = subject; this.examDate = examDate; }
    public void displayTaskDetails() { System.out.println("Exam: " + subject + " | Date: " + examDate); }
    public String toDisplayString() { return (completed ? "✓ " : "") + "Exam: " + subject + " - Date: " + examDate; }
    public String getName() { return subject; }
    public String getSubject() { return subject; }
    public String getDeadline() { return examDate; }
    public LocalDate getDeadlineDate() { return LocalDate.parse(examDate); }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean c) { completed = c; }
    public String toString() { return toDisplayString(); }
}

public class TaskManagerApp extends Application {
    private ObservableList<Task> tasks = FXCollections.observableArrayList();
    private ObservableList<Task> filteredTasks = FXCollections.observableArrayList();
    private ListView<Task> taskList = new ListView<>(filteredTasks);
    private Label statusLabel = new Label("Ready");
    private Label warningLabel = new Label("");
    private ComboBox<String> filterBox = new ComboBox<>();
    private boolean darkMode = false;
    private BorderPane root;
    private Button addButton, completeButton, sortButton, darkModeButton;

    private void saveTasksToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("tasks.csv"))) {
            writer.write("Task Name,Subject,Deadline,Status"); writer.newLine();
            for (Task t : tasks) {
                writer.write(t.getName() + "," + t.getSubject() + "," + t.getDeadline() + "," + (t.isCompleted() ? "Complete" : "Pending"));
                writer.newLine();
            }
        } catch (IOException e) { System.out.println("Error: " + e.getMessage()); }
    }

    private void refreshFilter() {
        String filter = filterBox.getValue();
        filteredTasks.clear();
        for (Task t : tasks) {
            if (filter == null || filter.equals("All Subjects") || t.getSubject().equals(filter)) filteredTasks.add(t);
        }
        checkWarnings();
    }

    // NEW: Red warning if deadline in 2 days
    private void checkWarnings() {
        StringBuilder warn = new StringBuilder();
        for (Task t : tasks) {
            if (!t.isCompleted()) {
                long days = ChronoUnit.DAYS.between(LocalDate.now(), t.getDeadlineDate());
                if (days >= 0 && days <= 2) warn.append("⚠ ").append(t.getName()).append(" due in ").append(days).append(" day(s)!  ");
            }
        }
        warningLabel.setText(warn.toString());
        warningLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-font-size: 13px;");
    }

   private void applyTheme() {
    if (darkMode) {
        root.setStyle("-fx-font-size: 14px; -fx-background-color: #1E1E1E;");
        // Fix all labels to white in dark mode
        for (javafx.scene.Node n : root.lookupAll("Label")) {
            ((Label) n).setTextFill(javafx.scene.paint.Color.WHITE);
        }
        // Keep warning label red
        warningLabel.setTextFill(javafx.scene.paint.Color.web("#FF6B6B"));
        warningLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
    } else {
        root.setStyle("-fx-font-size: 14px; -fx-background-color: #FFFFFF;");
        for (javafx.scene.Node n : root.lookupAll("Label")) {
            ((Label) n).setTextFill(javafx.scene.paint.Color.BLACK);
        }
        warningLabel.setTextFill(javafx.scene.paint.Color.RED);
    }
}

    @Override
    public void start(Stage primaryStage) {
        TextField taskField = new TextField();
        TextField subjectField = new TextField();
        subjectField.setPromptText("e.g. CS 1102");
        DatePicker deadlinePicker = new DatePicker();
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Assignment", "Exam");
        typeBox.setValue("Assignment");

        addButton = new Button("Add Task");
        completeButton = new Button("Mark Complete");
        sortButton = new Button("Sort by Deadline");
        darkModeButton = new Button("🌙 Dark Mode");

        taskField.setTooltip(new Tooltip("Type the assignment or exam name"));
        subjectField.setTooltip(new Tooltip("Type the subject / module code"));
        addButton.setTooltip(new Tooltip("Add this task to your list"));

        filterBox.getItems().add("All Subjects");
        filterBox.setValue("All Subjects");
        filterBox.setTooltip(new Tooltip("Filter by subject / module"));
        filterBox.setOnAction(e -> refreshFilter());

        addButton.setOnAction(e -> {
            String name = taskField.getText().trim();
            String subject = subjectField.getText().trim();
            if (name.isEmpty()) { new Alert(Alert.AlertType.WARNING, "Task name cannot be empty!").show(); return; }
            if (subject.isEmpty()) subject = "General";
            if (deadlinePicker.getValue() == null) { new Alert(Alert.AlertType.WARNING, "Please select a deadline!").show(); return; }
            String deadline = deadlinePicker.getValue().toString();
            Task newTask = typeBox.getValue().equals("Exam") ? new ExamTask(subject, deadline) : new AssignmentTask(name, subject, deadline);
            // For Exam, use subject as name too
            if (typeBox.getValue().equals("Exam") && name.length() > 0) newTask = new ExamTask(name + " (" + subject + ")", deadline);
            newTask.displayTaskDetails();
            tasks.add(newTask);
            if (!filterBox.getItems().contains(newTask.getSubject())) filterBox.getItems().add(newTask.getSubject());
            saveTasksToFile();
            refreshFilter();
            taskField.clear(); subjectField.clear(); deadlinePicker.setValue(null);
        });

        completeButton.setOnAction(e -> {
            Task selected = taskList.getSelectionModel().getSelectedItem();
            if (selected == null) { new Alert(Alert.AlertType.WARNING, "Please select a task first!").show(); return; }
            selected.setCompleted(true);
            taskList.refresh(); saveTasksToFile(); refreshFilter();
        });

        // NEW: Sort by deadline - nearest first
        sortButton.setOnAction(e -> {
            tasks.sort(Comparator.comparing(Task::getDeadlineDate));
            refreshFilter();
            statusLabel.setText("Sorted by deadline - nearest first");
        });

        // NEW: Dark mode toggle
        darkModeButton.setOnAction(e -> {
            darkMode = !darkMode;
            darkModeButton.setText(darkMode ? "☀️ Light Mode" : "🌙 Dark Mode");
            applyTheme();
        });

        Thread bg = new Thread(() -> {
            while (true) {
                try { Thread.sleep(5000); } catch (InterruptedException ex) { break; }
                Platform.runLater(() -> {
                    statusLabel.setText("Checking upcoming deadlines...");
                    checkWarnings();
                });
            }
        });
        bg.setDaemon(true); bg.start();

        VBox inputBox = new VBox(10,
            new Label("Task Name:"), taskField,
            new Label("Subject / Module:"), subjectField,
            new Label("Task Type:"), typeBox,
            new Label("Deadline:"), deadlinePicker,
            new Label("Filter by Subject:"), filterBox,
            warningLabel,
            new Label("Tasks:"), taskList
        );
        HBox buttonBox = new HBox(10, addButton, completeButton, sortButton, darkModeButton);
        VBox bottomBox = new VBox(5, buttonBox, statusLabel);
        root = new BorderPane();
        root.setTop(new Label("Student Task Manager"));
        root.setCenter(inputBox);
        root.setBottom(bottomBox);

        addButton.setStyle("-fx-background-color: #00008B; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        applyTheme();

        Scene scene = new Scene(root, 460, 620);
        primaryStage.setTitle("Student Task Manager");
        primaryStage.setScene(scene);
        primaryStage.show();
        refreshFilter();
    }
    public static void main(String[] args) { launch(args); }
}