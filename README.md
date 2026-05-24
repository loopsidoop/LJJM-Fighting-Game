# 🎮 Fighting Game - JavaFX Modular Application

A desktop modular fighting game built with **JavaFX**. Two users can face off by selecting fighters, each equipped with specific basic and heavy attacks, controls for moving (left, right, dash), and battle across 3 rounds under a 2-minute timer.

This guide provides a comprehensive, step-by-step walkthrough to compile and run this JavaFX project from scratch using the **Command Line (CLI)** or **Eclipse IDE**.

---

## 🛠️ Prerequisites

Before you begin, ensure you have the following installed on your machine:

1. **Java Development Kit (JDK) 17 or higher**
   * Download from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [Eclipse Temurin (Adoptium)](https://adoptium.net/).
   * Verify your installation by running in your terminal:
     ```bash
     java -version
     javac -version
     ```
2. **JavaFX SDK (matching your JDK version)**
   * Download the **JavaFX SDK** for your operating system from the [Gluon JavaFX Downloads Page](https://gluonhq.com/products/javafx/).
   * Extract the downloaded `.zip` or `.tar.gz` file to a permanent directory (e.g., `C:\JavaFX\javafx-sdk-21` on Windows or `/usr/local/javafx-sdk-21` on macOS/Linux).
   * **Note:** Note down the path to the `lib` directory inside the extracted folder; we will refer to this as `<path-to-javafx-lib>`.

---

## 💻 Method 1: Running & Compiling via CLI (Command Line)

This project uses a modular Java structure (`module-info.java`). Follow these platform-specific instructions to compile and run the application:

### 🪟 Windows (PowerShell)

1. Open **PowerShell** and navigate to the project root directory:
   ```powershell
   cd "C:\...\Fighting_Game\FightingGame"
   ```

2. **Gather all Java files** for compilation:
   ```powershell
   Get-ChildItem -Path src -Filter *.java -Recurse | Resolve-Path -Relative | Out-File -Encoding utf8 sources.txt
   ```

3. **Compile the project** (replace `<path-to-javafx-lib>` with your actual JavaFX `lib` folder path, e.g., `C:\JavaFX\javafx-sdk-21\lib`):
   ```powershell
   javac --module-path "C:\path\to\javafx-sdk\lib" -d bin @sources.txt
   ```

4. **Run the application**:
   ```powershell
   java --module-path "C:\path\to\javafx-sdk\lib;bin" --module FightingGame/main.Main
   ```

5. Clean up the temporary compiler helper file:
   ```powershell
   Remove-Item sources.txt
   ```

---

### 🖥️ macOS / Linux

1. Open your terminal and navigate to the project root directory:
   ```bash
   cd /path/to/FightingGame
   ```

2. **Gather all Java source files** into a list:
   ```bash
   find src -name "*.java" > sources.txt
   ```

3. **Compile the project** (replace `/path/to/javafx-sdk/lib` with your actual path):
   ```bash
   javac --module-path /path/to/javafx-sdk/lib -d bin @sources.txt
   ```

4. **Run the application** (note that macOS/Linux uses `:` instead of `;` to separate module paths):
   ```bash
   java --module-path "/path/to/javafx-sdk/lib:bin" --module FightingGame/main.Main
   ```

5. Clean up the temporary compiler helper file:
   ```bash
   rm sources.txt
   ```

---

## 🪐 Method 2: Eclipse IDE (Recommended)

Since this project already contains Eclipse `.project` and `.classpath` files, it is configured natively for Eclipse.

### Step 1: Import the Project
1. Open **Eclipse IDE**.
2. Click **File** > **Import...** > **General** > **Existing Projects into Workspace**.
3. Click **Next**, choose **Select root directory**, and browse to the project folder (`FightingGame`).
4. Select the `FightingGame` project and click **Finish**.

### Step 2: Configure JavaFX User Library
1. Click **Window** > **Preferences** (on macOS: **Eclipse** > **Settings...**).
2. Go to **Java** > **Build Path** > **User Libraries** and click **New...**.
3. Name it `JavaFX` and click **OK**.
4. Select the newly created library and click **Add External JARs...**.
5. Navigate to your JavaFX SDK directory, go into the `lib` folder, select **all `.jar` files**, and click **Open/Apply**.

### Step 3: Add to Classpath/Modulepath
1. Right-click on the `FightingGame` project in the Package Explorer and select **Properties**.
2. Navigate to **Java Build Path** on the left menu.
3. Select the **Libraries** tab.
4. Select **Modulepath** and click **Add Library...** on the right.
5. Select **User Library**, click **Next**, check the `JavaFX` box, and click **Finish**.
6. Click **Apply and Close**.

### Step 4: Run the Application
1. Right-click `Main.java` inside `src/main/Main.java`.
2. Select **Run As** > **Java Application**.
3. If errors arise regarding missing runtime components, right-click the project > **Run As** > **Run Configurations...**.
4. In the **Arguments** tab under **VM Arguments**, uncheck "Use the -XstartOnFirstThread argument when launching with SWT" (if on macOS) and add the following:
   ```text
   --module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls,javafx.media,javafx.graphics
   ```
5. Click **Apply** and then **Run**.

---

## 🎮 Gameplay & Features

* **Modular System**: The game compiles using modern modular rules configured in [module-info.java](file:///c:/Users/LAWRENCE/git/Fighting_Game/FightingGame/src/module-info.java).
* **Network Capabilities**: The game features modular multiplayer connections handled asynchronously by `NetworkManager` in `game`.
* **Dynamic Timer**: A full game timer clock with customizable modes (2 minutes absolute cap or round-based system).
* **Sound Effects & Media**: Utilizing JavaFX Media framework (`javafx.media`) to play audio effects, soundtracks, and UI interactions seamlessly.