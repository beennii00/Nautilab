# POI_UPV / Nautilab - JavaFX Desktop Application

A desktop application developed in Java for managing points of interest, working with a map-based interface, and interacting with quiz-style challenges. The project combines Object-Oriented Programming, JavaFX GUI development, and local data handling in a modular desktop environment.

## 🏗️ System Architecture & Tech Stack

The application is structured to keep the user interface, domain logic, and data management clearly separated.

* **Language:** Java
* **UI Framework:** JavaFX
* **Architecture:** MVC-inspired design
* **Build System:** Ant (`build.xml`)
* **Data Handling:** Local model management and session persistence

## 👨‍💻 My Technical Contributions

This software was developed collaboratively. Within the project, my specific engineering tasks included:

* **Designed and implemented the JavaFX user interface**, including the login, registration, main menu, questions, and results screens.
* **Developed the map interaction features**, enabling point marking, drawing, measuring, and visual editing tools over the main document view.
* **Implemented the quiz and session flow**, including question selection, answer validation, score tracking, and session history display.

## 🚀 How to Run

1. Clone this repository.
2. Ensure you have the Java Development Kit (JDK) installed.
3. Open the project in a Java IDE that supports Ant projects and JavaFX.
4. Build and run the project using the provided `build.xml` file.
5. Start the application from the main class `poiupv.PoiUPVApp`.

## 📌 Main Features

* User authentication and registration
* Profile editing with avatar support
* Main map/document view with point management tools
* Quiz selection, answer checking, and score recording
* Session history with date filtering

## 📁 Project Structure

* `src/poiupv/` - JavaFX application classes, controllers, and POI model
* `src/model/` - Domain classes such as users, sessions, problems, answers, and navigation data
* `src/resources/` - Stylesheets and visual assets
* `build.xml` - Ant build script

## Notes

The application title shown at runtime is **"¡Bienvenido a Nautilab!"**.
