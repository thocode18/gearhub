$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
Set-Location $taskRoot
& (Join-Path $PSScriptRoot 'bootstrap-tools.ps1')
. (Join-Path $PSScriptRoot 'use-tools.ps1')
if(!(Test-Path .tools/pgsql/bin/postgres.exe)){
 $taskUrl='https://repo.maven.apache.org/maven2/io/zonky/test/postgres/embedded-postgres-binaries-windows-amd64/17.6.0/embedded-postgres-binaries-windows-amd64-17.6.0.jar'
 & curl.exe -fsSL --retry 3 -o .tools/postgres.jar $taskUrl;if($LASTEXITCODE -ne 0){throw 'PostgreSQL download failed'}
 $taskHash=(Invoke-WebRequest "$taskUrl.sha256").Content.Trim()
 if((Get-FileHash .tools/postgres.jar -Algorithm SHA256).Hash.ToLowerInvariant() -ne $taskHash.ToLowerInvariant()){throw 'Checksum mismatch'}
 New-Item -ItemType Directory -Force -Path .tools/pgsql | Out-Null
 tar -xf .tools/postgres.jar -C .tools/pgsql postgres-windows-x86_64.txz
 tar -xf .tools/pgsql/postgres-windows-x86_64.txz -C .tools/pgsql
}
if(!(Test-Path .tools/mailpit/mailpit.exe)){
 $taskRelease=Invoke-RestMethod 'https://api.github.com/repos/axllent/mailpit/releases/tags/v1.32.0'
 $taskAsset=$taskRelease.assets | Where-Object name -eq 'mailpit-windows-amd64.zip'
 & curl.exe -fsSL --retry 3 -o .tools/mailpit.zip $taskAsset.browser_download_url;if($LASTEXITCODE -ne 0){throw 'Mailpit download failed'}
 if($taskAsset.digest -notlike 'sha256:*' -or (Get-FileHash .tools/mailpit.zip -Algorithm SHA256).Hash.ToLowerInvariant() -ne $taskAsset.digest.Substring(7)){throw 'Checksum mismatch'}
 Expand-Archive .tools/mailpit.zip .tools/mailpit
}
New-Item -ItemType Directory -Force -Path .runtime | Out-Null
if(!(Test-Path .runtime/pgdata/PG_VERSION)){& .tools/pgsql/bin/initdb.exe -D .runtime/pgdata -U gearhub -A trust --encoding=UTF8 --locale=C;if($LASTEXITCODE -ne 0){throw 'initdb failed'}}
& .tools/pgsql/bin/pg_ctl.exe -D .runtime/pgdata status *> $null
if($LASTEXITCODE -ne 0){& .tools/pgsql/bin/pg_ctl.exe -D .runtime/pgdata -l .runtime/postgres.log -o '-h 127.0.0.1 -p 55432' start}
& mvn.cmd -f backend/pom.xml -B -ntp dependency:resolve;if($LASTEXITCODE -ne 0){throw 'Maven resolve failed'}
$taskDriver=Get-ChildItem (Join-Path $env:USERPROFILE '.m2/repository/org/postgresql/postgresql') -Filter 'postgresql-*.jar' -Recurse | Sort-Object LastWriteTime | Select-Object -Last 1 -ExpandProperty FullName
& java --class-path $taskDriver scripts/DatabaseTool.java;if($LASTEXITCODE -ne 0){throw 'Database setup failed'}
Write-Output 'Portable local environment ready. This database uses loopback trust authentication for learning only.'
