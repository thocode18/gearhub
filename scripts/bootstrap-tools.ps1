$ErrorActionPreference = 'Stop'
$taskRoot = Split-Path $PSScriptRoot -Parent
$taskTools = Join-Path $taskRoot '.tools'
New-Item -ItemType Directory -Path $taskTools -Force | Out-Null

function Get-VerifiedArchive($Url, $Destination, $ExpectedHash, $Algorithm) {
    if (!(Test-Path -LiteralPath $Destination) -or (Get-FileHash -LiteralPath $Destination -Algorithm $Algorithm).Hash.ToLowerInvariant() -ne $ExpectedHash.ToLowerInvariant()) {
        & curl.exe --fail --location --retry 4 --retry-all-errors --output $Destination $Url
        if ($LASTEXITCODE -ne 0) { throw "Download failed: $Url" }
    }
    if ((Get-FileHash -LiteralPath $Destination -Algorithm $Algorithm).Hash.ToLowerInvariant() -ne $ExpectedHash.ToLowerInvariant()) {
        throw "Checksum mismatch: $Destination. Archive was NOT executed."
    }
}

$taskJavaDir = Join-Path $taskTools 'jdk-21.0.12.1+1'
if (!(Test-Path -LiteralPath $taskJavaDir)) {
    $taskJavaZip = Join-Path $taskTools 'jdk.zip'
    Get-VerifiedArchive 'https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.12.1%2B1/OpenJDK21U-jdk_x64_windows_hotspot_21.0.12.1_1.zip' $taskJavaZip 'f9d6e191ab098c0d416e7d588a24420a8621cd2f4720dab2459b8b7b2d2d8b4e' 'SHA256'
    Expand-Archive -LiteralPath $taskJavaZip -DestinationPath $taskTools
}
$taskNodeDir = Join-Path $taskTools 'node-v24.22.1-win-x64'
if (!(Test-Path -LiteralPath $taskNodeDir)) {
    $taskNodeSums = (Invoke-WebRequest 'https://nodejs.org/dist/v24.22.1/SHASUMS256.txt').Content
    $taskNodeLine = ($taskNodeSums -split "`n" | Where-Object { $_ -match '\snode-v24.22.1-win-x64.zip\s*$' } | Select-Object -First 1)
    if (!$taskNodeLine) { throw 'Node checksum not found' }
    $taskNodeZip = Join-Path $taskTools 'node.zip'
    Get-VerifiedArchive 'https://nodejs.org/dist/v24.22.1/node-v24.22.1-win-x64.zip' $taskNodeZip (($taskNodeLine -split '\s+')[0]) 'SHA256'
    Expand-Archive -LiteralPath $taskNodeZip -DestinationPath $taskTools
}
$taskMavenDir = Join-Path $taskTools 'apache-maven-3.9.11'
if (!(Test-Path -LiteralPath $taskMavenDir)) {
    $taskMavenUrl = 'https://archive.apache.org/dist/maven/maven-3/3.9.11/binaries/apache-maven-3.9.11-bin.zip'
    $taskMavenHash = ((Invoke-WebRequest "$taskMavenUrl.sha512").Content.Trim() -split '\s+')[0]
    $taskMavenZip = Join-Path $taskTools 'maven.zip'
    Get-VerifiedArchive $taskMavenUrl $taskMavenZip $taskMavenHash 'SHA512'
    Expand-Archive -LiteralPath $taskMavenZip -DestinationPath $taskTools
}
. (Join-Path $PSScriptRoot 'use-tools.ps1')
java -version
node --version
mvn --version
