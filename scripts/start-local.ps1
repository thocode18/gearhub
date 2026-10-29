param([switch]$SkipBuild,[switch]$WithSearch)
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
Set-Location $taskRoot
. (Join-Path $PSScriptRoot 'use-tools.ps1')
if(!(Test-Path .env)){& (Join-Path $PSScriptRoot 'setup.ps1')}
foreach($taskLine in Get-Content .env){if($taskLine -match '^([A-Z_]+)=(.*)$'){[Environment]::SetEnvironmentVariable($Matches[1],$Matches[2],'Process')}}
$env:DATABASE_URL='jdbc:postgresql://127.0.0.1:55432/gearhub';$env:DATABASE_USER='gearhub';$env:DATABASE_PASSWORD='';$env:SMTP_HOST='127.0.0.1';$env:PUBLIC_URL='http://127.0.0.1:5173';$env:ELASTIC_ENABLED='false';$env:SERVER_ADDRESS='127.0.0.1';$env:SECURE_COOKIE='false'
if($WithSearch){$env:ELASTIC_ENABLED='true';$env:ELASTIC_URL='http://127.0.0.1:59200'}
New-Item -ItemType Directory -Force -Path .runtime | Out-Null
& .tools/pgsql/bin/pg_ctl.exe -D .runtime/pgdata status *> $null
if($LASTEXITCODE -ne 0){& .tools/pgsql/bin/pg_ctl.exe -D .runtime/pgdata -l .runtime/postgres.log -o '-h 127.0.0.1 -p 55432' start; if($LASTEXITCODE -ne 0){throw 'PostgreSQL failed'}}
if(Test-Path .runtime/backend.pid){$taskPid=[int](Get-Content .runtime/backend.pid);$taskProcess=Get-Process -Id $taskPid -ErrorAction SilentlyContinue;if($taskProcess -and $taskProcess.Path -eq (Get-Command java.exe).Source){Stop-Process -Id $taskPid;Wait-Process -Id $taskPid -ErrorAction SilentlyContinue}}
if(!$SkipBuild){Push-Location backend;try{& .\mvnw.cmd -B -ntp '-DskipTests' package;if($LASTEXITCODE -ne 0){throw 'Backend build failed'}}finally{Pop-Location};Push-Location frontend;try{& npm.cmd ci;if($LASTEXITCODE -ne 0){throw 'npm ci failed'}}finally{Pop-Location}}
# Run a copy: Windows locks a running jar, so the build output must remain writable.
Copy-Item -LiteralPath backend/target/gearhub-api-1.0.0-SNAPSHOT.jar -Destination .runtime/app.jar -Force
$taskProcess=Start-Process -FilePath (Get-Command java.exe).Source -ArgumentList '-jar','.runtime/app.jar' -WorkingDirectory $taskRoot -WindowStyle Hidden -RedirectStandardOutput .runtime/backend.log -RedirectStandardError .runtime/backend-error.log -PassThru
$taskProcess.Id | Set-Content .runtime/backend.pid
if(!(Get-NetTCPConnection -LocalPort 1025 -State Listen -ErrorAction SilentlyContinue)){
 $taskProcess=Start-Process -FilePath (Join-Path $taskRoot '.tools/mailpit/mailpit.exe') -ArgumentList '--listen','127.0.0.1:8025','--smtp','127.0.0.1:1025' -WindowStyle Hidden -RedirectStandardOutput .runtime/mailpit.log -RedirectStandardError .runtime/mailpit-error.log -PassThru
 $taskProcess.Id | Set-Content .runtime/mailpit.pid
}
if(!(Get-NetTCPConnection -LocalPort 5173 -State Listen -ErrorAction SilentlyContinue)){
 $taskProcess=Start-Process -FilePath (Get-Command node.exe).Source -ArgumentList 'node_modules/vite/bin/vite.js','--host','127.0.0.1' -WorkingDirectory (Join-Path $taskRoot 'frontend') -WindowStyle Hidden -RedirectStandardOutput .runtime/frontend.log -RedirectStandardError .runtime/frontend-error.log -PassThru
 $taskProcess.Id | Set-Content .runtime/frontend.pid
}
# Recover PID records for this project's already-running portable services.
foreach($taskService in @(@{Name='mailpit';Port=1025},@{Name='frontend';Port=5173})){
 $taskConnection=Get-NetTCPConnection -LocalPort $taskService.Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
 if($taskConnection){
  $taskProcess=Get-Process -Id $taskConnection.OwningProcess -ErrorAction SilentlyContinue
  if($taskProcess -and $taskProcess.Path -and $taskProcess.Path.StartsWith((Join-Path $taskRoot '.tools/'),[StringComparison]::OrdinalIgnoreCase)){$taskProcess.Id | Set-Content (Join-Path $taskRoot ('.runtime/'+$taskService.Name+'.pid'))}
 }
}
Write-Output 'GearHub http://127.0.0.1:5173 | Mailpit http://127.0.0.1:8025 | Logs .runtime/'
