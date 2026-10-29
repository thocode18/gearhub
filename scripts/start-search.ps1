$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
Set-Location $taskRoot
$taskElastic=Join-Path $taskRoot '.tools/elasticsearch-9.1.0'
if(!(Test-Path $taskElastic)){
 $taskUrl='https://artifacts.elastic.co/downloads/elasticsearch/elasticsearch-9.1.0-windows-x86_64.zip'
 & curl.exe -fsSL --retry 3 -o .tools/elasticsearch.zip $taskUrl;if($LASTEXITCODE -ne 0){throw 'Download failed'}
 $taskHash=((Invoke-WebRequest "$taskUrl.sha512").Content.Trim() -split '\s+')[0]
 if((Get-FileHash .tools/elasticsearch.zip -Algorithm SHA512).Hash.ToLowerInvariant() -ne $taskHash.ToLowerInvariant()){throw 'Elasticsearch checksum mismatch'}
 Expand-Archive .tools/elasticsearch.zip .tools
}
if(!(Get-NetTCPConnection -LocalPort 59200 -State Listen -ErrorAction SilentlyContinue)){
 $env:ES_JAVA_OPTS='-Xms512m -Xmx512m'
 $taskBatch=Join-Path $taskElastic 'bin/elasticsearch.bat'
 $taskArguments='/d /c ""'+$taskBatch+'" -Ediscovery.type=single-node -Expack.security.enabled=false -Enetwork.host=127.0.0.1 -Ehttp.port=59200 -Epath.data="'+$taskRoot+'\.runtime\elastic-data" -Epath.logs="'+$taskRoot+'\.runtime\elastic-logs""'
 Start-Process -FilePath $env:COMSPEC -ArgumentList $taskArguments -WorkingDirectory $taskRoot -WindowStyle Hidden -RedirectStandardOutput .runtime/elastic.log -RedirectStandardError .runtime/elastic-error.log
}
for($taskAttempt=0;$taskAttempt -lt 60;$taskAttempt++){
 try {
  $taskInfo=Invoke-RestMethod http://127.0.0.1:59200 -TimeoutSec 2
  if($taskInfo.version.number -eq '9.1.0'){
   (Get-NetTCPConnection -LocalPort 59200 -State Listen | Select-Object -First 1 -ExpandProperty OwningProcess) | Set-Content .runtime/elastic.pid
   Write-Output 'Elasticsearch ready: http://127.0.0.1:59200. Run start-local.ps1 -WithSearch.'
   exit 0
  }
 }catch{Start-Sleep -Seconds 1}
}
throw 'Elasticsearch did not become ready; inspect .runtime/elastic-error.log and elastic-logs/'
