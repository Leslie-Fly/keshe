$root = $PSScriptRoot
$backend = Join-Path $root 'backend'
Set-Location $backend
mvn spring-boot:run
