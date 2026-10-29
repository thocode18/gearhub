$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
foreach($taskName in @('backend','frontend','mailpit','elastic')){
 $taskPidFile=Join-Path $taskRoot ".runtime/$taskName.pid"
 if(Test-Path $taskPidFile){
  $taskProcess=Get-Process -Id ([int](Get-Content $taskPidFile)) -ErrorAction SilentlyContinue
  if($taskProcess -and $taskProcess.Path -and $taskProcess.Path.StartsWith((Join-Path $taskRoot '.tools'),[StringComparison]::OrdinalIgnoreCase)){Stop-Process -Id $taskProcess.Id}
 }
}
& (Join-Path $taskRoot '.tools/pgsql/bin/pg_ctl.exe') -D (Join-Path $taskRoot '.runtime/pgdata') stop -m fast
