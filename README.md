# 📚 TaskManagerApp
A JavaFX Student Task Manager to help students track assignments, quizzes, and projects — with deadline warnings so nothing is missed.

Built by **Groupies Tech**

## Live Demo
Try the app here: [Student Task Manager](https://student-task-manager-by-groupies.netlify.app)

### ✨ Features
- Add tasks with name, subject/module, type, and deadline
- Filter tasks by type (Assignment, Quiz, Project, etc.)
- Sort tasks by deadline
- ⚠ Deadline warning — shows a red alert when a task is due within 2 days
- 🌙 Dark Mode / Light Mode toggle
- Delete tasks
- Mark tasks as done

### 🛠 Built With
- Java
- JavaFX

### ▶️ How to Run
1. Make sure Java and JavaFX SDK are installed
2. Compile:
javac --module-path lib --add-modules javafx.controls,javafx.fxml -d bin src\TaskManagerApp.java
3. Run:
java --module-path lib --add-modules javafx.controls,javafx.fxml,javafx.base,javafx.graphics "-Djava.library.path=lib" "-Dprism.order=d3d" -cp bin TaskManagerApp

### 📸 Screenshots
![Dark Mode](dark-mode.png.png)
![Light Mode](light-mode.png.png)
