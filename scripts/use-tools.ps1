$taskRoot = Split-Path $PSScriptRoot -Parent
$taskJava = Join-Path $taskRoot '.tools/jdk-21.0.12.1+1'
if (Test-Path -LiteralPath $taskJava) { $env:JAVA_HOME = $taskJava; $env:PATH = "$taskJava\bin;$env:PATH" }
$taskNode = Join-Path $taskRoot '.tools/node-v24.22.1-win-x64'
if (Test-Path -LiteralPath $taskNode) { $env:PATH = "$taskNode;$env:PATH" }
$taskMaven = Join-Path $taskRoot '.tools/apache-maven-3.9.11/bin'
if (Test-Path -LiteralPath $taskMaven) { $env:PATH = "$taskMaven;$env:PATH" }
