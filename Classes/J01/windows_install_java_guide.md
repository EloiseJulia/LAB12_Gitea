# Lab 1: Java Setup and Tools - WINDOWS
## Maven, IDE, and Development Environment
**Duration:** 2 hours

---

## Learning Objectives

By the end of this lab, you will be able to:
- Install and configure Java Development Kit (JDK) on Windows
- Set up VSCode for Java development
- Understand the role of Maven build tool
- Create and run your first Java project

---

## Part 1: Java Development Kit (JDK) Installation

### What is the JDK?

The JDK (Java Development Kit) contains:
- **Java Compiler** (`javac`) - converts `.java` files to `.class` bytecode
- **Java Runtime Environment (JRE)** - runs compiled Java programs
- **Development tools** - debugger, documentation generator, etc.

**Key Difference from Python/C++:**
- Python: Interpreted language, no compilation step
- C++: Compiled directly to machine code
- Java: Compiled to bytecode, then run on JVM (platform-independent)

### Understanding JDK vs OpenJDK

**JDK = Java Development Kit** (the generic term for Java development tools)

**OpenJDK vs Oracle JDK:**
- **OpenJDK:** Open-source reference implementation (FREE)
- **Oracle JDK:** Oracle's commercial version (requires license for production)

**Both are functionally identical for development and learning!**

**OpenJDK Distributions (all FREE):**
- **Adoptium/Eclipse Temurin** ⭐ (Recommended - most popular)
- **Amazon Corretto**
- **Azul Zulu**
- **Microsoft Build of OpenJDK**

**For students: Use Adoptium Temurin - it's free, reliable, and widely used.**

### Installing JDK 21 on Windows

**Recommended Version:** JDK 21 (Long-Term Support until 2031)

#### STEP 1: Download JDK 21

1. Go to: **https://adoptium.net/**
2. Select:
   - Version: **21 - LTS**
   - Operating System: **Windows**
   - Architecture: **x64**
3. Click **Download** (.msi installer)
4. Save the installer file to your Downloads folder

#### STEP 2: Install the JDK

1. Locate the downloaded `.msi` file in your Downloads folder
2. Double-click the file to run the installer
3. In the installer wizard:
   - Click **Next**
   - Keep default installation path: `C:\Program Files\Eclipse Adoptium\`
   - **IMPORTANT:** Check the box **"Add to PATH"** or **"Set JAVA_HOME variable"**
   - Click **Next** → **Install**
4. Wait for installation to complete (1-2 minutes)
5. Click **Finish**

#### STEP 3: Verify Installation

1. Open **Command Prompt**:
   - Press `Windows Key + R`
   - Type `cmd`
   - Press Enter

2. Type these commands:
```bash
java --version
javac --version
```

**Expected output:**
```
openjdk 21.0.5 2024-10-15 LTS
OpenJDK Runtime Environment Temurin-21.0.5+11 (build 21.0.5+11-LTS)
OpenJDK 64-Bit Server VM Temurin-21.0.5+11 (build 21.0.5+11-LTS, mixed mode, sharing)
```

**✅ If you see this, JDK is correctly installed!**

**❌ If you get "command not found" or error, see troubleshooting section below.**

---

## Part 2: VSCode Setup for Java

### STEP 4: Install Java Extensions

1. Open VSCode
2. Click on **Extensions** icon (left sidebar) or press `Ctrl+Shift+X`
3. Search for: **"Extension Pack for Java"**
4. Click **Install** on the **Microsoft** extension
5. Wait for all extensions to install (includes 6+ extensions automatically)

**What gets installed:**
- Language Support for Java
- Debugger for Java
- Test Runner for Java
- Maven for Java
- Project Manager for Java
- IntelliCode

### STEP 5: Configure VSCode for Java

#### A. Open VSCode Settings

**Method 1: Keyboard Shortcut**
- Press `Ctrl+,`

**Method 2: Menu**
- Click **File** → **Preferences** → **Settings**
- Or click the gear icon ⚙️ (bottom left) → **Settings**

**Method 3: Command Palette**
- Press `Ctrl+Shift+P`
- Type: **"Preferences: Open Settings"**

#### B. Open Settings JSON File

1. Once in Settings, look for the **{}** icon in the top-right corner
2. Click on **"Open Settings (JSON)"**
3. This opens the `settings.json` file

#### C. Add Java Configuration

**If your `settings.json` is empty:**
```json
{
    "java.configuration.runtimes": [
        {
            "name": "JavaSE-21",
            "path": "C:\\Program Files\\Eclipse Adoptium\\jdk-21.0.5.11-hotspot",
            "default": true
        }
    ],
    "editor.formatOnSave": true
}
```

**If your `settings.json` already has settings:**
```json
{
    "workbench.colorTheme": "Default Dark+",
    "editor.fontSize": 14,
    "java.configuration.runtimes": [
        {
            "name": "JavaSE-21",
            "path": "C:\\Program Files\\Eclipse Adoptium\\jdk-21.0.5.11-hotspot",
            "default": true
        }
    ],
    "editor.formatOnSave": true
}
```

**Important:** 
- Add comma `,` after the previous setting
- Use **double backslashes** `\\` in Windows paths
- Don't forget to replace the version number with your actual installed version

#### D. Find Your Exact JDK Path

1. Open **File Explorer**
2. Navigate to: `C:\Program Files\Eclipse Adoptium\`
3. Look for a folder starting with `jdk-21`
4. Example: `jdk-21.0.5.11-hotspot`
5. Use the full path in settings with double backslashes:
   ```
   C:\\Program Files\\Eclipse Adoptium\\jdk-21.0.5.11-hotspot
   ```

#### E. Verify Configuration

1. Press `Ctrl+Shift+P` to open Command Palette
2. Type: **"Java: Configure Java Runtime"**
3. Check if JDK 21 is detected and set as default

---

## Part 3: Installing Maven

### What is a Build Tool? (Simple Explanation)

When you code in Python, you use `pip install` to add libraries, right?

When you code in Java, you need:
- A way to **download libraries** (like numpy, pandas in Python)
- A way to **compile** your code (Java needs compilation, Python doesn't)
- A way to **organize** your project files
- A way to **run tests**

**Maven does ALL of this automatically!**

### STEP 3.1: Install Maven on Windows

**Option 1: Using Chocolatey (Easiest)**

1. Open **PowerShell as Administrator**:
   - Press `Windows Key`
   - Type "PowerShell"
   - Right-click → **"Run as Administrator"**

2. If you don't have Chocolatey, install it first:
```powershell
Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
```

3. Install Maven:
```powershell
choco install maven
```

4. Close and reopen Command Prompt, then verify:
```bash
mvn --version
```

**Option 2: Manual Installation**

1. Go to: **https://maven.apache.org/download.cgi**
2. Download **Binary zip archive** (apache-maven-3.9.x-bin.zip)
3. Extract to: `C:\Program Files\Apache\maven`
4. Add to PATH:
   - Press `Windows Key`, search **"Environment Variables"**
   - Click **"Environment Variables"**
   - Under **System Variables**, find **Path**, click **Edit**
   - Click **New**, add: `C:\Program Files\Apache\maven\bin`
   - Click **OK** on all windows
5. Open a **new** Command Prompt and verify:
```bash
mvn --version
```

**Expected output:**
```
Apache Maven 3.9.x
Maven home: C:\Program Files\Apache\maven
Java version: 21.0.5, vendor: Eclipse Adoptium
```

### Understanding Maven Project Structure

```
my-project/
├── pom.xml                 ← Configuration file (like requirements.txt in Python)
├── src/
│   ├── main/
│   │   └── java/          ← Your code goes here!
│   └── test/
│       └── java/          ← Your tests go here
└── target/                ← Compiled files (created automatically)
```

**Important files:**
- **`pom.xml`** = Project configuration file
- **`src/main/java/`** = Where you write your code
- **`target/`** = Generated files (never edit this!)

### What is pom.xml?

Think of `pom.xml` like Python's `requirements.txt` - it lists your dependencies and project settings.

Example:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project>
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.example</groupId>        <!-- Like your username -->
    <artifactId>my-project</artifactId>   <!-- Project name -->
    <version>1.0</version>                <!-- Version number -->
    
    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
    </properties>
    
    <dependencies>
        <!-- Libraries go here -->
    </dependencies>
</project>
```

**You DON'T need to write this yourself!** VSCode creates it automatically.

### Maven Commands

Now that Maven is installed, you can use these commands in Command Prompt:

```bash
mvn clean           # Clean old compiled files
mvn compile         # Compile your code
mvn test            # Run tests
mvn package         # Create a JAR file
mvn clean install   # Full build
```

**You can also click "Run" in VSCode instead of typing commands!**

---

## Part 4: Creating Your First Java Project

### STEP 6: Create Your First Project

1. Open VSCode
2. Press `Ctrl+Shift+P` to open Command Palette
3. Type: **"Java: Create Java Project"**
4. Select: **"Maven"**
5. Select: **"maven-archetype-quickstart"**
6. Enter information:
   - Group ID: **`com.example`**
   - Artifact ID: **`hello-java`**
   - Version: **`1.0-SNAPSHOT`** (press Enter)
   - Confirm properties: **`Y`**
7. Choose project location (e.g., Desktop or Documents)
8. Click **"Open"** when prompted

### STEP 7: Write Your First Java Program

1. In VSCode Explorer (left sidebar), navigate to:
   ```
   hello-java → src → main → java → com → example
   ```
2. Open or create `App.java`
3. Replace content with:

```java
package com.example;

public class App {
    public static void main(String[] args) {
        System.out.println("Hello from Java!");
        
        // Python equivalent: print("Hello from Java!")
        // C++ equivalent: std::cout << "Hello from Java!" << std::endl;
    }
}
```

**Key differences to note:**
- **Package declaration:** Organizes code (similar to Python modules)
- **Class wrapper:** Everything must be in a class (unlike C++)
- **main method:** Entry point must be `public static void main(String[] args)`
- **Semicolons:** Required at end of statements (like C++)
- **Curly braces:** For code blocks (like C++)

### STEP 8: Run Your Program

**Easiest way:**
1. Look for the **"Run"** button above the `main` method
2. Click it
3. Output appears in the **Terminal** panel at bottom

**Alternative - Press F5** to run with debugging

**Expected output:**
```
Hello from Java!
```

---

## Part 5: Understanding Java Project Structure

### Package Naming Convention

```
com.company.project.module
│   │       │       │
│   │       │       └─ Feature/Module
│   │       └─ Project name
│   └─ Company/Organization
└─ Reverse domain name
```

**Examples:**
- `com.google.maps.navigation`
- `org.apache.commons.lang`
- `edu.university.project.utils`

### File Organization

```
src/main/java/com/example/project/
├── model/              # Data classes
│   ├── User.java
│   └── Product.java
├── service/            # Business logic
│   └── UserService.java
└── Main.java          # Entry point
```

**Key rule:** File name must match public class name!

```java
// File: HelloWorld.java
public class HelloWorld {  // Must match filename
    // code
}
```

---

## Part 6: Hands-On Exercises

### Exercise 1: Setup Verification (15 minutes)

1. Verify JDK 21 is installed (`java --version`)
2. Verify VSCode Java extensions are installed
3. Create a Maven project named `calculator-app`
4. Create an `App.java` file with a main method
5. Print "Calculator ready!" to console
6. Run the program successfully

### Exercise 2: Maven Practice (25 minutes)

1. Open your project's `pom.xml`
2. Verify it uses Java 21 (check `maven.compiler.source` and `maven.compiler.target`)
3. Create a new file `Calculator.java` in the same package
4. Add these methods:
   ```java
   public static int add(int a, int b) {
       return a + b;
   }
   
   public static int multiply(int a, int b) {
       return a * b;
   }
   ```
5. Call these methods from `main()` and print results
6. Run the program

### Exercise 3: Comparison with Python (20 minutes)

Convert this Python code to Java:

```python
def greet(name, age):
    return f"Hello {name}, you are {age} years old"

def main():
    message = greet("Alice", 25)
    print(message)

if __name__ == "__main__":
    main()
```

**Hints:**
- Create a class with static methods
- Use `String.format()` or `+` for string concatenation
- Remember semicolons and return types!
- The method signature should be: `public static String greet(String name, int age)`

---

## Part 7: Common Issues and Solutions

### Issue 1: "java: command not found" after installation

**Solution A:** Restart Command Prompt
- Close all Command Prompt windows
- Open a new one
- Try `java --version` again

**Solution B:** Set JAVA_HOME manually
1. Press `Windows Key`, search for **"Environment Variables"**
2. Click **"Edit the system environment variables"**
3. Click **"Environment Variables"** button
4. Under **"System Variables"**, click **"New"**
5. Variable name: `JAVA_HOME`
6. Variable value: `C:\Program Files\Eclipse Adoptium\jdk-21.0.5.11-hotspot`
7. Click **OK**
8. Find **"Path"** variable in System Variables, click **"Edit"**
9. Click **"New"** and add: `%JAVA_HOME%\bin`
10. Click **OK** on all windows
11. Restart Command Prompt and try again

### Issue 2: "Compiling for Java version '1.7' is no longer supported"

**Problem:** Your `pom.xml` is configured for an old Java version.

**Solution:**
1. Open `pom.xml`
2. Find the `<properties>` section
3. Change version from `1.7` to `21`:

```xml
<properties>
    <maven.compiler.source>21</maven.compiler.source>
    <maven.compiler.target>21</maven.compiler.target>
</properties>
```

4. Save the file (`Ctrl+S`)
5. VSCode will automatically reload the project

### Issue 3: "Could not find or load main class"

**Causes:**
- Wrong package declaration
- Incorrect file location
- Code not compiled

**Solution:**
1. Press `Ctrl+Shift+P`
2. Type: **"Java: Clean Java Language Server Workspace"**
3. Select **"Restart and delete"**
4. Wait for VSCode to reload
5. Try running again

**Also check:**
- File location matches package structure
- Package name matches folder path
- Example: `package com.example;` requires file in `src/main/java/com/example/`

### Issue 4: VSCode doesn't recognize Java code

**Solution:**
1. Press `Ctrl+Shift+P`
2. Run **"Java: Clean Java Language Server Workspace"**
3. Click **"Reload and delete"**
4. Wait for VSCode to restart
5. Check if JDK is detected: `Ctrl+Shift+P` → **"Java: Configure Java Runtime"**

---

## Part 8: Key Takeaways

### Java vs Python vs C++

| Aspect | Python | C++ | Java |
|--------|--------|-----|------|
| Compilation | Interpreted | Compiled to machine code | Compiled to bytecode |
| Type system | Dynamic | Static | Static |
| Memory management | Automatic (GC) | Manual | Automatic (GC) |
| Platform | Cross-platform | Platform-specific | Cross-platform (JVM) |
| Syntax | Indentation | Braces + semicolons | Braces + semicolons |

### What You've Learned

✅ Installed JDK 21 on Windows
✅ Configured VSCode for Java development
✅ Understood Maven build tool basics
✅ Created and ran your first Java project
✅ Understood Java project structure and naming conventions

### Next Steps

In the next labs, you will learn:
- Java syntax and basic programming concepts
- Object-oriented programming in Java
- Working with collections and data structures
- Exception handling and file I/O

---

## Quick Reference

**Check Java version:**
```bash
java --version
```

**VSCode Shortcuts:**
- Command Palette: `Ctrl+Shift+P`
- Run program: Click "Run" above main method or press `F5`
- Format code: `Shift+Alt+F`
- Open terminal: ``Ctrl+` ``

**Important Paths:**
- JDK Location: `C:\Program Files\Eclipse Adoptium\jdk-21.x.x-hotspot`
- Source code: `src/main/java/`
- Compiled code: `target/classes/`
- Configuration: `pom.xml`

**Help Resources:**
- Official Documentation: https://docs.oracle.com/en/java/javase/21/
- VSCode Java: https://code.visualstudio.com/docs/java/java-tutorial
- Maven Guide: https://maven.apache.org/guides/

---

**End of Lab 1 - Windows Version**

Good luck with your Java journey! 🚀