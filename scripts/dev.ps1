param([ValidateSet('backend','frontend')][string]$Service='backend')
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
. (Join-Path $PSScriptRoot 'use-tools.ps1')
foreach($taskLine in Get-Content (Join-Path $taskRoot '.env')) {
 if($taskLine -match '^([A-Z_]+)=(.*)$'){[Environment]::SetEnvironmentVariable($Matches[1],$Matches[2],'Process')}
}
$env:PUBLIC_URL='http://localhost:5173';$env:SECURE_COOKIE='false';$env:DATABASE_USER=$env:POSTGRES_USER;$env:DATABASE_PASSWORD=$env:POSTGRES_PASSWORD
if(!$env:DATABASE_URL){$env:DATABASE_URL='jdbc:postgresql://localhost:5432/gearhub'}
$env:SMTP_HOST='localhost';$env:ELASTIC_URL='http://localhost:9200'
if($Service -eq 'backend'){Set-Location (Join-Path $taskRoot 'backend'); & .\mvnw.cmd spring-boot:run}
else {Set-Location (Join-Path $taskRoot 'frontend'); & npm.cmd run dev}
exit $LASTEXITCODE
