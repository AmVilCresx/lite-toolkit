param(
    [switch]$BuildOnly,           # Only build app-image folder, no portable exe
    [switch]$Clean,               # Wipe target/ before building
    [switch]$OpenOutput           # Open the output folder at the end
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$TargetDir = Join-Path $ProjectRoot "target"

# ===== Project config =====
$ArtifactId    = "lite-toolkit"
$Version       = "1.0.0"
$MainClass     = "com.toolkit.app.LiteToolkitApp"
$AppName       = "LiteToolkit"
$JavaFXVersion = "17.0.2"

# ===== Auto-detect tools =====
function Find-Maven {
    # 1. Environment variables
    foreach ($mvnHome in @($env:MAVEN_HOME, $env:M2_HOME)) {
        if ($mvnHome) {
            foreach ($name in @("mvn.cmd", "mvn")) {
                $p = Join-Path $mvnHome "bin\$name"
                if (Test-Path $p) { return $p }
            }
        }
    }
    # 2. PATH lookup
    foreach ($name in @("mvn.cmd", "mvn")) {
        $cmd = Get-Command $name -ErrorAction SilentlyContinue
        if ($cmd) { return $cmd.Source }
    }
    return $null
}

function Find-MavenSettings {
    # 1. Environment variable override
    if ($env:MAVEN_SETTINGS -and (Test-Path $env:MAVEN_SETTINGS)) {
        return $env:MAVEN_SETTINGS
    }
    # 2. User-level (~/.m2/settings.xml)
    $userSettings = Join-Path $env:USERPROFILE ".m2\settings.xml"
    if (Test-Path $userSettings) { return $userSettings }
    # 3. Maven installation (MAVEN_HOME/conf/settings.xml)
    foreach ($mvnHome in @($env:MAVEN_HOME, $env:M2_HOME)) {
        if ($mvnHome) {
            $p = Join-Path $mvnHome "conf\settings.xml"
            if (Test-Path $p) { return $p }
        }
    }
    # 4. Project-level
    $projectSettings = Join-Path $ProjectRoot "settings.xml"
    if (Test-Path $projectSettings) { return $projectSettings }
    return $null
}

function Prompt-MavenSettings([string]$detected) {
    $isInteractive = ($Host.Name -eq 'ConsoleHost') -and -not [Console]::IsInputRedirected
    if (-not $isInteractive) { return $detected }
    Write-Host ""
    $defaultText = if ($detected) { $detected } else { "(none - Maven will use ~/.m2/settings.xml)" }
    $prompt = "  Maven settings.xml [$defaultText]`: "
    Write-Host $prompt -NoNewline -ForegroundColor Yellow
    $input = Read-Host
    if ([string]::IsNullOrWhiteSpace($input)) { return $detected }
    $resolved = $input.Trim('"').Trim("'")
    if (-not (Test-Path $resolved)) {
        Write-Warning "  Path does not exist: $resolved (using default)"
        return $detected
    }
    return $resolved
}

function Prompt-ForPath([string]$name, [string]$hint) {
    $isInteractive = ($Host.Name -eq 'ConsoleHost') -and -not [Console]::IsInputRedirected
    if (-not $isInteractive) { return $null }
    Write-Host ""
    Write-Host "  $name not auto-detected." -ForegroundColor Yellow
    if ($hint) { Write-Host "  $hint" -ForegroundColor DarkGray }
    $prompt = "  Enter path to $name (or press Enter to abort)`: "
    Write-Host $prompt -NoNewline -ForegroundColor Yellow
    $input = Read-Host
    if ([string]::IsNullOrWhiteSpace($input)) { return $null }
    $resolved = $input.Trim('"').Trim("'")
    if (-not (Test-Path $resolved)) {
        Write-Warning "  Path does not exist: $resolved"
        return $null
    }
    return $resolved
}

function Get-MavenLocalRepo([string]$settingsPath) {
    if (-not $settingsPath -or -not (Test-Path $settingsPath)) { return $null }
    try {
        [xml]$xml = Get-Content $settingsPath -Raw -Encoding UTF8
        $localRepo = $xml.settings.localRepository
        if ([string]::IsNullOrWhiteSpace($localRepo)) { return $null }
        # Resolve ${user.home} placeholder
        $localRepo = $localRepo.Replace('${user.home}', $env:USERPROFILE)
        # Normalize forward slashes (Maven uses /, Windows uses \)
        $localRepo = $localRepo -replace '/', [System.IO.Path]::DirectorySeparatorChar
        # Make absolute if relative
        if (-not [System.IO.Path]::IsPathRooted($localRepo)) {
            $localRepo = Join-Path $env:USERPROFILE $localRepo
        }
        return $localRepo
    }
    catch {
        return $null
    }
}

function Find-JavaFXRepo([string]$settingsPath = $null) {
    # 1. Environment variable override
    if ($env:OPENJFX_REPO -and (Test-Path $env:OPENJFX_REPO)) {
        return $env:OPENJFX_REPO
    }
    if ($env:JAVAFX_REPO -and (Test-Path $env:JAVAFX_REPO)) {
        return $env:JAVAFX_REPO
    }
    # 2. Derived from Maven settings.xml <localRepository>
    if (-not $settingsPath) { $settingsPath = $env:MAVEN_SETTINGS }
    if (-not $settingsPath) { $settingsPath = Find-MavenSettings }
    $localRepo = Get-MavenLocalRepo $settingsPath
    if ($localRepo) {
        $fxPath = Join-Path $localRepo "org\openjfx"
        if (Test-Path $fxPath) { return $fxPath }
    }
    # 3. Default Maven local repo (~/.m2/repository)
    $userRepo = Join-Path $env:USERPROFILE ".m2\repository\org\openjfx"
    if (Test-Path $userRepo) { return $userRepo }
    return $null
}

function Find-Jpackage {
    # 1. PATH lookup
    $cmd = Get-Command jpackage -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    # 2. JAVA_HOME
    if ($env:JAVA_HOME) {
        $p = Join-Path $env:JAVA_HOME "bin\jpackage.exe"
        if (Test-Path $p) { return $p }
    }
    return $null
}

function Find-Csc {
    # 1. Standard .NET Framework location
    $p = "C:\Windows\Microsoft.NET\Framework\v4.0.30319\csc.exe"
    if (Test-Path $p) { return $p }
    # 2. 64-bit .NET Framework
    $p64 = "C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
    if (Test-Path $p64) { return $p64 }
    # 3. PATH lookup
    $cmd = Get-Command csc.exe -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    return $null
}

function Require-Tool([string]$name, [string]$path) {
    if (-not $path) {
        throw "[$name] not found. Please install or set the corresponding environment variable (e.g. MAVEN_HOME, JAVA_HOME, OPENJFX_REPO)."
    }
    Write-Host "  - $name : $path" -ForegroundColor DarkGray
}

# ===== Pre-flight checks =====
Write-Host ""
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  Lite Toolkit - One-Click Packager" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  Override with env vars: MAVEN_HOME, JAVA_HOME," -ForegroundColor DarkGray
Write-Host "  MAVEN_SETTINGS (or will be prompted)" -ForegroundColor DarkGray
Write-Host "  OPENJFX_REPO (auto-detected from settings.xml)" -ForegroundColor DarkGray
Write-Host ""

Write-Host "[1/5] Detecting tools..." -ForegroundColor Yellow
$MvnCmd          = Find-Maven
$MvnSettingsHint = Find-MavenSettings
$JpackageCmd     = Find-Jpackage
$CscCmd          = Find-Csc
$IconFile        = Join-Path $ProjectRoot "src\main\resources\icon\icon.ico"
$FatJar          = Join-Path $TargetDir "$ArtifactId-$Version.jar"

# Interactive prompts for missing tools (empty input = abort)
if (-not $MvnCmd) {
    $MvnCmd = Prompt-ForPath "Maven" "Set MAVEN_HOME or add mvn to PATH. e.g. C:\apache-maven-3.9.0"
}
if (-not $JpackageCmd) {
    $JpackageCmd = Prompt-ForPath "jpackage" "Set JAVA_HOME (jpackage is in JDK). e.g. C:\Program Files\Java\jdk-17"
}
if (-not $CscCmd) {
    $CscCmd = Prompt-ForPath "C# compiler" "Need .NET Framework 4.x. Usually at C:\Windows\Microsoft.NET\Framework\v4.0.30319\csc.exe"
}

Require-Tool "Maven" $MvnCmd
Require-Tool "jpackage" $JpackageCmd
Require-Tool "C# compiler" $CscCmd

# Interactive prompt for Maven settings.xml FIRST (empty input = use detected default)
# This is needed before deriving JavaFX repo path
$MvnSettings = Prompt-MavenSettings $MvnSettingsHint
if ($MvnSettings) {
    Write-Host "  - Maven settings : $MvnSettings" -ForegroundColor DarkGray
} else {
    Write-Host "  - Maven settings : (none)" -ForegroundColor DarkGray
}

# Now derive JavaFX repo from settings.xml's localRepository
$FXRepo = Find-JavaFXRepo $MvnSettings
if (-not $FXRepo) {
    $FXRepo = Prompt-ForPath "JavaFX repo" "Set OPENJFX_REPO. e.g. C:\mavenRepo\org\openjfx"
}
Require-Tool "JavaFX repo" $FXRepo

if (-not (Test-Path $IconFile)) {
    Write-Host "  - Icon: not found (will skip)" -ForegroundColor DarkGray
    $IconFile = $null
} else {
    Write-Host "  - Icon: $IconFile" -ForegroundColor DarkGray
}

# Validate JavaFX jars exist
$FXJars = @(
    "javafx-base-$JavaFXVersion-win.jar"
    "javafx-controls-$JavaFXVersion-win.jar"
    "javafx-fxml-$JavaFXVersion-win.jar"
    "javafx-graphics-$JavaFXVersion-win.jar"
    "javafx-media-$JavaFXVersion-win.jar"
)
foreach ($jar in $FXJars) {
    $fxModule = $jar -replace "-$JavaFXVersion-win\.jar", ""
    $src = Join-Path (Join-Path $FXRepo $fxModule) (Join-Path $JavaFXVersion $jar)
    if (-not (Test-Path $src)) {
        throw "Missing JavaFX JAR: $src"
    }
}

$StagingDir   = Join-Path $TargetDir "jpackage-staging"
$JpackageDir  = Join-Path $TargetDir "jpackage"
$AppImageDir  = Join-Path $JpackageDir $AppName
$PortableDir  = Join-Path $TargetDir "portable"
$OutputExe    = Join-Path $TargetDir "$AppName-Portable.exe"

# ===== Optional: clean =====
Write-Host ""
Write-Host "[2/5] Cleaning..." -ForegroundColor Yellow
if ($Clean -and (Test-Path $TargetDir)) {
    Remove-Item -Path $TargetDir -Recurse -Force
    Write-Host "  target/ removed" -ForegroundColor DarkGray
} else {
    if (Test-Path $StagingDir)  { Remove-Item -Path $StagingDir  -Recurse -Force }
    if (Test-Path $PortableDir) { Remove-Item -Path $PortableDir -Recurse -Force }
    Write-Host "  staging dirs cleaned" -ForegroundColor DarkGray
}

# ===== Step 3: Build (always run mvn, skip unit tests) =====
Write-Host ""
Write-Host "[3/5] Building project (mvn -DskipTests)..." -ForegroundColor Yellow
$mvnArgs = @("clean", "package", "-DskipTests", "-q")
if ($MvnSettings) { $mvnArgs = @("clean", "package", "-DskipTests", "-q", "-s", $MvnSettings) }
& $MvnCmd @mvnArgs
if ($LASTEXITCODE -ne 0) { throw "Maven build failed" }
if (-not (Test-Path $FatJar)) {
    throw "Fat JAR not found: $FatJar"
}
Write-Host "  OK: $((Get-Item $FatJar).Length / 1KB) KB" -ForegroundColor Green

# Clean up Maven shade plugin's intermediate file
$reducedPom = Join-Path $ProjectRoot "dependency-reduced-pom.xml"
if (Test-Path $reducedPom) {
    Remove-Item -Path $reducedPom -Force
    Write-Host "  Cleaned: dependency-reduced-pom.xml" -ForegroundColor DarkGray
}

# Compute marker AFTER the build (so the JAR exists)
$MarkerHash    = (Get-FileHash $FatJar -Algorithm SHA256).Hash.Substring(0, 16)
$MarkerContent = "$AppName-$Version-$((Get-Item $FatJar).Length)-$MarkerHash"

# ===== Step 4: jpackage app-image =====
Write-Host ""
Write-Host "[4/5] Creating app-image with jpackage..." -ForegroundColor Yellow
New-Item -ItemType Directory -Path $StagingDir -Force | Out-Null
Copy-Item -Path $FatJar -Destination $StagingDir
foreach ($jar in $FXJars) {
    $fxModule = $jar -replace "-$JavaFXVersion-win\.jar", ""
    $src = Join-Path (Join-Path $FXRepo $fxModule) (Join-Path $JavaFXVersion $jar)
    Copy-Item -Path $src -Destination $StagingDir
}
# jpackage overwrites the app-image folder itself, no need to pre-delete

$fxModulePath = ($FXJars | ForEach-Object { "`$APPDIR\$_" }) -join ";"
$jpackageArgs = @(
    "--type", "app-image"
    "--name", $AppName
    "--dest", $JpackageDir
    "--input", $StagingDir
    "--main-jar", "$ArtifactId-$Version.jar"
    "--main-class", $MainClass
    "--java-options", "-Dfile.encoding=UTF-8"
    "--java-options", "--module-path=$fxModulePath"
    "--java-options", "--add-modules=javafx.controls,javafx.fxml,javafx.graphics,javafx.media"
)
if ($IconFile) {
    $jpackageArgs += @("--icon", $IconFile)
}

$process = Start-Process -FilePath $JpackageCmd -ArgumentList $jpackageArgs -NoNewWindow -Wait -PassThru
if ($process.ExitCode -ne 0) { throw "jpackage failed (exit code $($process.ExitCode))" }
if (-not (Test-Path (Join-Path $AppImageDir "$AppName.exe"))) {
    throw "jpackage did not produce $AppName.exe"
}
Write-Host "  OK: $AppImageDir" -ForegroundColor Green

if ($BuildOnly) {
    Write-Host ""
    Write-Host "Done. App-image only (no portable exe)." -ForegroundColor Cyan
    if ($OpenOutput) { Start-Process explorer.exe $AppImageDir }
    return
}

# ===== Step 5: Portable single .exe =====
Write-Host ""
Write-Host "[5/5] Building portable single .exe..." -ForegroundColor Yellow
New-Item -ItemType Directory -Path $PortableDir -Force | Out-Null

# 5a: ZIP the app-image
$zipPath = Join-Path $PortableDir "$AppName.zip"
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::CreateFromDirectory($AppImageDir, $zipPath, [System.IO.Compression.CompressionLevel]::Optimal, $false)

# 5b: C# self-extractor source
$csSource = Join-Path $PortableDir "Extractor.cs"
$csOutput = Join-Path $PortableDir "$AppName.exe"

@"
using System;
using System.IO;
using System.IO.Compression;
using System.Diagnostics;
using System.Text;

class Program
{
    static void Main()
    {
        string tempDir = Path.Combine(Path.GetTempPath(), "$AppName");
        string exePath = Path.Combine(tempDir, "$AppName.exe");
        string markerPath = Path.Combine(tempDir, ".lite-toolkit-portable-marker");
        string expectedMarker = "$MarkerContent";

        bool needExtract = true;
        string cfgPath = Path.Combine(tempDir, "app", "$AppName.cfg");
        if (File.Exists(markerPath) && File.Exists(exePath) && File.Exists(cfgPath))
        {
            try
            {
                string existingMarker = File.ReadAllText(markerPath).Trim();
                if (existingMarker == expectedMarker)
                {
                    needExtract = false;
                }
            }
            catch { }
        }

        if (needExtract)
        {
            if (Directory.Exists(tempDir))
            {
                try { Directory.Delete(tempDir, true); }
                catch { }
            }
            Directory.CreateDirectory(tempDir);

            string thisExe = System.Reflection.Assembly.GetExecutingAssembly().Location;
            byte[] allBytes = File.ReadAllBytes(thisExe);

            // Last 8 bytes = Int64 offset where ZIP data starts
            long zipStart = BitConverter.ToInt64(allBytes, allBytes.Length - 8);
            int zipSize = (int)(allBytes.Length - zipStart - 8);

            if (zipStart <= 0 || zipSize <= 0)
            {
                Environment.Exit(1);
                return;
            }

            try
            {
                using (var ms = new MemoryStream(allBytes, (int)zipStart, zipSize))
                using (var archive = new ZipArchive(ms, ZipArchiveMode.Read))
                {
                    foreach (var entry in archive.Entries)
                    {
                        string destPath = Path.Combine(tempDir, entry.FullName);
                        string destDir = Path.GetDirectoryName(destPath);
                        if (!string.IsNullOrEmpty(destDir) && !Directory.Exists(destDir))
                        {
                            Directory.CreateDirectory(destDir);
                        }
                        if (!string.IsNullOrEmpty(entry.Name))
                        {
                            entry.ExtractToFile(destPath, overwrite: true);
                        }
                    }
                }
                File.WriteAllText(markerPath, expectedMarker);
            }
            catch
            {
                Environment.Exit(1);
                return;
            }
        }

        try
        {
            Process.Start(new ProcessStartInfo
            {
                FileName = exePath,
                WorkingDirectory = Path.GetDirectoryName(exePath),
                UseShellExecute = true
            });
        }
        catch
        {
            Environment.Exit(1);
        }
    }
}
"@ | Out-File -FilePath $csSource -Encoding UTF8

# 5c: Compile C# extractor (winexe = no console window, win32icon = app icon)
$csArgs = @(
    "/target:winexe"
    "/out:$csOutput"
    "/reference:System.IO.Compression.dll"
    "/reference:System.IO.Compression.FileSystem.dll"
)
if ($IconFile -and (Test-Path $IconFile)) {
    $csArgs += @("/win32icon:$IconFile")
}
$csArgs += @("$csSource")
$cscProcess = Start-Process -FilePath $CscCmd -ArgumentList $csArgs -NoNewWindow -Wait -PassThru
if ($cscProcess.ExitCode -ne 0) { throw "C# compiler failed" }

# 5d: Append ZIP + offset to extractor
$exeBytes     = [System.IO.File]::ReadAllBytes($csOutput)
$zipBytes     = [System.IO.File]::ReadAllBytes($zipPath)
$offsetBytes  = [System.BitConverter]::GetBytes([long]$exeBytes.Length)
$combined     = New-Object byte[] ($exeBytes.Length + $zipBytes.Length + 8)
[System.Buffer]::BlockCopy($exeBytes,    0, $combined, 0, $exeBytes.Length)
[System.Buffer]::BlockCopy($zipBytes,    0, $combined, $exeBytes.Length, $zipBytes.Length)
[System.Buffer]::BlockCopy($offsetBytes, 0, $combined, ($exeBytes.Length + $zipBytes.Length), 8)
[System.IO.File]::WriteAllBytes($OutputExe, $combined)

# ===== Done =====
$sizeMB = [math]::Round((Get-Item $OutputExe).Length / 1MB, 2)
Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "  BUILD SUCCESS" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host "  Output : $OutputExe" -ForegroundColor White
Write-Host "  Size   : $sizeMB MB" -ForegroundColor White
Write-Host "  Type   : Single portable .exe (no install needed)" -ForegroundColor White
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

if ($OpenOutput) {
    Start-Process explorer.exe "/select,`"$OutputExe`""
}
