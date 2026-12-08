param([string]$ToolchainRoot = (Join-Path $PSScriptRoot '..\work\android-toolchain'))
$ErrorActionPreference = 'Stop'
$toolRoot = (Resolve-Path -LiteralPath $ToolchainRoot).Path
$projectRoot = $PSScriptRoot
$buildRoot = Join-Path $projectRoot 'build'
$sourceRoot = Join-Path $projectRoot 'app\src\main'
$outputRoot = [IO.Path]::GetFullPath((Join-Path $projectRoot '..\outputs'))
$jdkHome = Join-Path $toolRoot 'jdk\jdk-17.0.21.0.2+1'
$sdkRoot = Join-Path $toolRoot 'sdk'
$androidJar = Join-Path $sdkRoot 'platforms\android-35\android.jar'
$tools = Join-Path $sdkRoot 'build-tools\35.0.0'
$env:JAVA_HOME = $jdkHome
function Invoke-Checked([string]$Executable, [string[]]$Arguments) {
    & $Executable @Arguments
    if ($LASTEXITCODE -ne 0) { throw "Command failed ($LASTEXITCODE): $Executable" }
}
# Recompile into empty generated folders so a saved 3D variant cannot leave
# obsolete classes in the new 2D APK. Keep the signing key in build/ untouched.
foreach ($generatedName in @('classes','generated','dex','tests')) {
    $generatedTarget=[IO.Path]::GetFullPath((Join-Path $buildRoot $generatedName))
    $resolvedBuildRoot=[IO.Path]::GetFullPath($buildRoot)
    if (-not $generatedTarget.StartsWith($resolvedBuildRoot+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) { throw 'Generated folder outside build root.' }
    if (Test-Path -LiteralPath $generatedTarget) { Remove-Item -LiteralPath $generatedTarget -Recurse -Force }
}
foreach ($folder in @($buildRoot,$outputRoot,(Join-Path $buildRoot 'classes'),(Join-Path $buildRoot 'generated'),(Join-Path $buildRoot 'dex'),(Join-Path $buildRoot 'tests'))) {
    New-Item -ItemType Directory -Force -Path $folder | Out-Null
}
$resources = Join-Path $buildRoot 'resources.zip'
$unsigned = Join-Path $buildRoot 'unsigned.apk'
$aligned = Join-Path $buildRoot 'aligned.apk'
$classes = Join-Path $buildRoot 'classes'
$classesJar = Join-Path $buildRoot 'classes.jar'
$dex = Join-Path $buildRoot 'dex'
$generated = Join-Path $buildRoot 'generated'
$nativeManifest = Join-Path $buildRoot 'native-AndroidManifest.xml'
[xml]$manifestXml = Get-Content -LiteralPath (Join-Path $sourceRoot 'AndroidManifest.xml') -Raw
$manifestXml.DocumentElement.SetAttribute('package', 'id.nusmatika.dakon')
$manifestXml.Save($nativeManifest)
Invoke-Checked (Join-Path $tools 'aapt2.exe') @('compile','--dir',(Join-Path $sourceRoot 'res'),'-o',$resources)
Invoke-Checked (Join-Path $tools 'aapt2.exe') @('link','-o',$unsigned,'-I',$androidJar,'--manifest',$nativeManifest,'--java',$generated,'--auto-add-overlay',$resources)
$javaSources = @(Get-ChildItem -LiteralPath (Join-Path $sourceRoot 'java'),$generated -Filter '*.java' -Recurse | ForEach-Object { $_.FullName })
Invoke-Checked (Join-Path $jdkHome 'bin\javac.exe') (@('--release','8','-encoding','UTF-8','-classpath',$androidJar,'-d',$classes)+$javaSources)
Invoke-Checked (Join-Path $jdkHome 'bin\jar.exe') @('--create','--file',$classesJar,'-C',$classes,'.')
Invoke-Checked (Join-Path $tools 'd8.bat') @('--lib',$androidJar,'--min-api','26','--output',$dex,$classesJar)
## Windows AAPT2 35 writes backslashes in nested asset names. JAR normalizes them
## to ZIP's forward-slash paths, which Android AssetManager requires.
Invoke-Checked (Join-Path $jdkHome 'bin\jar.exe') @('--update','--file',$unsigned,'-C',$dex,'classes.dex','-C',$sourceRoot,'assets')
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [IO.Compression.ZipFile]::OpenRead($unsigned)
try {
    $entries = @($archive.Entries | ForEach-Object { $_.FullName })
    if ($entries -notcontains 'assets/fonts/Nunito.ttf') { throw 'Required Android font missing from APK.' }
    if ($entries | Where-Object { $_.Contains('\') }) { throw 'Invalid backslash in APK entry path.' }
} finally { $archive.Dispose() }
Invoke-Checked (Join-Path $tools 'zipalign.exe') @('-P','16','-f','4',$unsigned,$aligned)
$keyStore = Join-Path $buildRoot 'debug.keystore'
if (!(Test-Path -LiteralPath $keyStore)) {
    Invoke-Checked (Join-Path $jdkHome 'bin\keytool.exe') @('-genkeypair','-keystore',$keyStore,'-storepass','android','-keypass','android','-alias','androiddebugkey','-keyalg','RSA','-keysize','2048','-validity','10000','-dname','CN=Android Debug,O=NusMatika,C=ID')
}
$apk = Join-Path $outputRoot 'nusmatika-dakon-debug.apk'
Invoke-Checked (Join-Path $tools 'apksigner.bat') @('sign','--ks',$keyStore,'--ks-pass','pass:android','--key-pass','pass:android','--out',$apk,$aligned)
Invoke-Checked (Join-Path $tools 'apksigner.bat') @('verify','--verbose',$apk)
$testOutput = Join-Path $buildRoot 'tests'
$testSources = @(Get-ChildItem -LiteralPath (Join-Path $projectRoot 'tests') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
$lessonSources = @('PetakUmpetCatalog','PetakUmpetSession','PetakUmpetProgress','MarbleShot','KelerengLesson') | ForEach-Object { Join-Path $sourceRoot ('java\id\nusmatika\dakon\' + $_ + '.java') }
Invoke-Checked (Join-Path $jdkHome 'bin\javac.exe') (@('--release','8','-encoding','UTF-8','-Xlint:all','-Werror','-d',$testOutput,(Join-Path $sourceRoot 'java\id\nusmatika\dakon\DakonSession.java'),(Join-Path $sourceRoot 'java\id\nusmatika\dakon\BoardGeometry.java'),(Join-Path $sourceRoot 'java\id\nusmatika\dakon\WorksheetState.java'),(Join-Path $sourceRoot 'java\id\nusmatika\dakon\WorksheetLayout.java'),(Join-Path $sourceRoot 'java\id\nusmatika\dakon\BalapKarungSession.java'),(Join-Path $sourceRoot 'java\id\nusmatika\dakon\BalapLearningProgress.java'),(Join-Path $sourceRoot 'java\id\nusmatika\dakon\JkwTutorialMotion.java'),(Join-Path $sourceRoot 'java\id\nusmatika\dakon\WelcomeMotion.java'),(Join-Path $sourceRoot 'java\id\nusmatika\dakon\DakonLearningSession.java'))+$lessonSources+$testSources)
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.DakonSessionTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.BoardGeometryTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.WorksheetStateTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.BalapKarungSessionTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.JkwTutorialTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.JkwGuidedLessonTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.JkwTutorialMotionTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.WelcomeMotionTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.DakonLearningSessionTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.PetakUmpetSessionTest')
Invoke-Checked (Join-Path $jdkHome 'bin\java.exe') @('-ea','-cp',$testOutput,'id.nusmatika.dakon.KelerengTest')
Write-Output "APK built and verified: $apk"
