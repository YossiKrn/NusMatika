param(
    [string]$Repository = 'YossiKrn/NusMatika',
    [string]$SigningRecord,
    [switch]$SkipRun,
    [switch]$PrepareGitOnly
)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version 2.0

if ($Repository -notmatch '^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$') {
    throw 'Repository harus berbentuk NAMA_AKUN/NAMA_REPO.'
}
if (-not $SigningRecord) {
    $profileDirectory = [Environment]::GetFolderPath('UserProfile')
    $SigningRecord = Join-Path $profileDirectory '.nusmatika/signing/signing.json'
}
if (-not (Test-Path -LiteralPath $SigningRecord -PathType Leaf)) {
    throw "Catatan kunci tidak ditemukan: $SigningRecord. Pulihkan folder kunci NusMatika yang sudah dipakai untuk APK sebelumnya."
}
$key = Get-Content -LiteralPath $SigningRecord -Raw | ConvertFrom-Json
foreach ($name in @('storeFile', 'storePassword', 'keyAlias', 'keyPassword')) {
    if (-not $key.PSObject.Properties[$name] -or [string]::IsNullOrEmpty([string]$key.$name)) {
        throw "Catatan kunci belum lengkap: $name. Pulihkan catatan asli."
    }
}
if (-not (Test-Path -LiteralPath $key.storeFile -PathType Leaf)) {
    throw 'Keystore asli tidak ditemukan. Pulihkan cadangan sebelum mengaktifkan build otomatis.'
}
$base64 = [Convert]::ToBase64String([IO.File]::ReadAllBytes($key.storeFile))
if ($base64.Length -eq 0 -or $base64.Length -gt 48000) {
    throw 'Ukuran keystore kosong atau melebihi kapasitas satu GitHub Actions secret.'
}

function Find-NusMatikaGh {
    $command = Get-Command gh -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($command) { return $command.Source }
    foreach ($root in @($env:ProgramFiles, ${env:ProgramFiles(x86)}, $env:LOCALAPPDATA)) {
        if (-not $root) { continue }
        $candidate = Join-Path $root 'GitHub CLI/gh.exe'
        if (Test-Path -LiteralPath $candidate -PathType Leaf) { return $candidate }
    }
    return $null
}

$ghPath = Find-NusMatikaGh
if (-not $ghPath) {
    if (-not (Get-Command winget -ErrorAction SilentlyContinue)) {
        throw 'GitHub CLI belum tersedia. Instal dari https://cli.github.com lalu jalankan script ini kembali.'
    }
    Write-Host 'Memasang GitHub CLI untuk pengaturan satu kali...'
    & winget install --id GitHub.cli --exact --source winget
    if ($LASTEXITCODE -ne 0) { throw 'Pemasangan GitHub CLI belum berhasil.' }
    $ghPath = Find-NusMatikaGh
    if (-not $ghPath) { throw 'GitHub CLI sudah dipasang. Buka ulang terminal lalu jalankan script ini kembali.' }
}

$env:PATH = (Split-Path -Parent $ghPath) + [IO.Path]::PathSeparator + $env:PATH

# Jalankan gh melalui .NET supaya stderr tidak berubah menjadi NativeCommandError
# pada Windows PowerShell 5.1. Hanya exit code yang menentukan hasil perintah.
function ConvertTo-NusMatikaArguments {
    param([string[]]$Arguments)
    $quoted = foreach ($argument in $Arguments) {
        $escaped = [regex]::Replace([string]$argument, '(\\*)"', '$1$1\"')
        $escaped = [regex]::Replace($escaped, '(\\+)$', '$1$1')
        '"' + $escaped + '"'
    }
    return ($quoted -join ' ')
}

function Invoke-NusMatikaGhProcess {
    param([string[]]$Arguments, [switch]$Quiet)
    $start = New-Object Diagnostics.ProcessStartInfo
    $start.FileName = $ghPath
    $start.Arguments = ConvertTo-NusMatikaArguments -Arguments $Arguments
    $start.UseShellExecute = $false
    $start.RedirectStandardOutput = [bool]$Quiet
    $start.RedirectStandardError = [bool]$Quiet
    $process = New-Object Diagnostics.Process
    $process.StartInfo = $start
    try {
        [void]$process.Start()
        if ($Quiet) {
            $stdoutTask = $process.StandardOutput.ReadToEndAsync()
            $stderrTask = $process.StandardError.ReadToEndAsync()
        }
        $process.WaitForExit()
        if ($Quiet) {
            $null = $stdoutTask.GetAwaiter().GetResult()
            $null = $stderrTask.GetAwaiter().GetResult()
        }
        return $process.ExitCode
    } finally {
        $process.Dispose()
    }
}

function Invoke-NusMatikaGh {
    param([string[]]$Arguments)
    $exitCode = Invoke-NusMatikaGhProcess -Arguments $Arguments
    if ($exitCode -ne 0) { throw 'Perintah GitHub belum berhasil. Periksa pesan di atas.' }
}

$authExitCode = Invoke-NusMatikaGhProcess -Arguments @('auth', 'status', '--hostname', 'github.com') -Quiet
if ($authExitCode -ne 0) {
    Write-Host 'Selesaikan login GitHub melalui browser yang dibuka GitHub CLI.'
    Invoke-NusMatikaGh -Arguments @('auth', 'login', '--hostname', 'github.com', '--git-protocol', 'https', '--web', '--scopes', 'workflow')
}
if ($PrepareGitOnly) {
    Invoke-NusMatikaGh -Arguments @('auth', 'refresh', '--hostname', 'github.com', '--scopes', 'workflow')
    return
}
$workflowReady = $false
for ($attempt = 0; $attempt -lt 5; $attempt++) {
    $viewExitCode = Invoke-NusMatikaGhProcess -Arguments @('workflow', 'view', 'apk-release.yml', '--repo', $Repository, '--yaml') -Quiet
    if ($viewExitCode -eq 0) { $workflowReady = $true; break }
    if ($attempt -lt 4) { Start-Sleep -Seconds 2 }
}
if (-not $workflowReady) { throw 'Workflow belum terbaca di GitHub. Pastikan file apk-release.yml sudah dipush ke main, lalu coba lagi.' }

function Set-NusMatikaSecret {
    param([string]$Name, [string]$Value)
    # Nilai dikirim melalui stdin UTF-8 agar tidak masuk argumen atau riwayat terminal.
    $start = New-Object Diagnostics.ProcessStartInfo
    $start.FileName = $ghPath
    $start.Arguments = 'secret set ' + $Name + ' --app actions --repo ' + $Repository
    $start.UseShellExecute = $false
    $start.RedirectStandardInput = $true
    $process = New-Object Diagnostics.Process
    $process.StartInfo = $start
    $savedInputEncoding = [Console]::InputEncoding
    try {
        # Console.InputEncoding juga tersedia pada .NET Framework / PowerShell 5.1.
        [Console]::InputEncoding = New-Object Text.UTF8Encoding($false)
        [void]$process.Start()
        $process.StandardInput.Write($Value)
        $process.StandardInput.Close()
        $process.WaitForExit()
        if ($process.ExitCode -ne 0) { throw "GitHub secret $Name belum berhasil disimpan." }
    } finally {
        [Console]::InputEncoding = $savedInputEncoding
        $process.Dispose()
    }
}

# Pengaktifan dilakukan setelah seluruh secret selesai agar runner tidak memakai kunci sebagian.
Invoke-NusMatikaGh -Arguments @('variable', 'set', 'APK_RELEASE_ENABLED', '--body', 'false', '--repo', $Repository)
Set-NusMatikaSecret -Name ANDROID_KEYSTORE_BASE64 -Value $base64
Set-NusMatikaSecret -Name ANDROID_KEYSTORE_PASSWORD -Value ([string]$key.storePassword)
Set-NusMatikaSecret -Name ANDROID_KEY_ALIAS -Value ([string]$key.keyAlias)
Set-NusMatikaSecret -Name ANDROID_KEY_PASSWORD -Value ([string]$key.keyPassword)
Invoke-NusMatikaGh -Arguments @('variable', 'set', 'APK_RELEASE_ENABLED', '--body', 'true', '--repo', $Repository)
if (-not $SkipRun) {
    Invoke-NusMatikaGh -Arguments @('workflow', 'run', 'apk-release.yml', '--ref', 'main', '--repo', $Repository)
}
Write-Host 'Pengaturan selesai. Push berikutnya ke main akan membangun dan menerbitkan APK otomatis.'
Write-Host "Lihat proses: https://github.com/$Repository/actions"
Write-Host "Sesudah build pertama berhasil: https://github.com/$Repository/releases/latest/download/NusMatika.apk"
