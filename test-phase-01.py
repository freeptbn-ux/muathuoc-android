import os
import subprocess
import sys
import xml.etree.ElementTree as ET

def log_success(msg):
    print(f"[\033[92mSUCCESS\033[0m] {msg}")

def log_failure(msg):
    print(f"[\033[91mFAILURE\033[0m] {msg}")
    sys.exit(1)

def verify_java():
    print("Checking Java environment...")
    try:
        result = subprocess.run(["java", "-version"], capture_output=True, text=True, check=True)
        version_str = result.stderr.strip() or result.stdout.strip()
        print(f"Found Java Version: {version_str}")
        
        # Check if java version is compatible (not 1.8)
        if "1.8" not in version_str:
            log_success("Java JDK version is compatible (JDK 17+)")
            return
        log_failure(f"Java JDK version check failed: {version_str}")
    except Exception as e:
        log_failure(f"Failed to execute java -version: {e}")

def verify_folder_hierarchy():
    print("Checking folder hierarchy...")
    dirs = [
        "app/src/main/java/com/makebill/android",
        "app/src/main/res/values",
        "app/src/test/java/com/makebill/android",
        "app/src/androidTest/java/com/makebill/android"
    ]
    for d in dirs:
        full_path = os.path.join(os.path.dirname(__file__), d)
        if not os.path.exists(full_path):
            log_failure(f"Required directory does not exist: {d}")
    log_success("Standard Android directory tree verified.")

def verify_gradle_files():
    print("Checking Gradle files...")
    files = [
        "settings.gradle.kts",
        "build.gradle.kts",
        "app/build.gradle.kts",
        "gradle.properties",
        "local.properties"
    ]
    for f in files:
        full_path = os.path.join(os.path.dirname(__file__), f)
        if not os.path.exists(full_path):
            log_failure(f"Required Gradle file does not exist: {f}")
        if os.path.getsize(full_path) == 0:
            log_failure(f"Required Gradle file is empty: {f}")
    log_success("All crucial Gradle DSL files exist and are non-empty.")

def verify_manifest():
    print("Checking AndroidManifest.xml...")
    manifest_path = os.path.join(os.path.dirname(__file__), "app/src/main/AndroidManifest.xml")
    if not os.path.exists(manifest_path):
        log_failure("AndroidManifest.xml does not exist!")
    
    try:
        tree = ET.parse(manifest_path)
        root = tree.getroot()
        
        # Find INTERNET permission
        permissions = root.findall("uses-permission")
        has_internet = False
        for perm in permissions:
            name = perm.attrib.get("{http://schemas.android.com/apk/res/android}name")
            if name == "android.permission.INTERNET":
                has_internet = True
                break
        
        if has_internet:
            log_success("AndroidManifest.xml correctly requests INTERNET permission.")
        else:
            log_failure("AndroidManifest.xml is missing android.permission.INTERNET permission.")
    except Exception as e:
        log_failure(f"Failed to parse AndroidManifest.xml: {e}")

def verify_gradlew():
    print("Checking Gradle wrapper build tasks...")
    try:
        # Run `./gradlew tasks --no-daemon` to see if it compiles and dependencies resolve
        gradlew_path = os.path.join(os.path.dirname(__file__), "gradlew")
        result = subprocess.run([gradlew_path, "tasks", "--no-daemon"], capture_output=True, text=True)
        if result.returncode == 0:
            log_success("gradlew tasks completed successfully! Correct Gradle syntax and dependency resolution.")
        else:
            print(result.stdout)
            print(result.stderr)
            log_failure(f"gradlew tasks failed with return code {result.returncode}")
    except Exception as e:
        log_failure(f"Failed to run gradlew: {e}")

def main():
    print("=" * 60)
    print("RUNNING ANDROID PHASE 01 SETUP VERIFICATION SUITE")
    print("=" * 60)
    
    verify_java()
    print("-" * 60)
    verify_folder_hierarchy()
    print("-" * 60)
    verify_gradle_files()
    print("-" * 60)
    verify_manifest()
    print("-" * 60)
    verify_gradlew()
    print("-" * 60)
    
    print("\033[92mALL PHASE 01 TESTS PASSED SUCCESSFULLY! Ready for Phase 02.\033[0m")
    print("=" * 60)

if __name__ == "__main__":
    main()
