$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$taskEnv=Join-Path $taskRoot '.env'
if (Test-Path -LiteralPath $taskEnv) { Write-Output '.env already exists; it was not changed.'; exit 0 }
function New-Secret { $taskBytes=New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Fill($taskBytes); [Convert]::ToBase64String($taskBytes) }
$taskText=[IO.File]::ReadAllText((Join-Path $taskRoot '.env.example'))
$taskText=$taskText.Replace('POSTGRES_PASSWORD=GENERATE_ME','POSTGRES_PASSWORD='+(New-Secret)).Replace('JWT_SECRET=GENERATE_BASE64_32_BYTES','JWT_SECRET='+(New-Secret)).Replace('ENCRYPTION_KEY=GENERATE_BASE64_32_BYTES','ENCRYPTION_KEY='+(New-Secret)).Replace('BOOTSTRAP_PASSWORD=GENERATE_ME','BOOTSTRAP_PASSWORD='+(New-Secret))
[IO.File]::WriteAllText($taskEnv,$taskText)
Write-Output 'Created .env with unique secrets. Read BOOTSTRAP_EMAIL/PASSWORD locally for the first admin login; then enable MFA.'
