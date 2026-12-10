param([string]$JdkHome = $env:JAVA_HOME)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($JdkHome) -or
    !(Test-Path -LiteralPath (Join-Path $JdkHome 'bin\javac.exe'))) {
    # Repli disponible sur le poste de développement, sans modifier Windows.
    $localJdks = Join-Path $env:LOCALAPPDATA 'AchatProjetDev1\jdk'
    $candidate = Get-ChildItem -LiteralPath $localJdks -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName 'bin\javac.exe') } |
        Select-Object -First 1
    if (!$candidate) { throw 'Indiquez un JDK 17+ complet avec -JdkHome.' }
    $JdkHome = $candidate.FullName
}
$env:JAVA_HOME = (Resolve-Path -LiteralPath $JdkHome).Path
$env:Path = "$env:JAVA_HOME\bin;$env:SystemRoot\System32\WindowsPowerShell\v1.0;$env:Path"
& "$env:JAVA_HOME\bin\java.exe" -version
