$env:JAVA_HOME = 'D:\Java_develop'
$root = $PSScriptRoot
$backend = Join-Path $root 'backend'
$frontend = Join-Path $root 'frontend'
$mvn = 'D:\Maven\apache-maven-3.9.16\bin\mvn.cmd'

Start-Process powershell -ArgumentList '-NoExit','-Command',"`$env:JAVA_HOME='D:\Java_develop'; Set-Location '$backend'; & '$mvn' spring-boot:run"
Start-Process powershell -ArgumentList '-NoExit','-Command',"Set-Location '$frontend'; if (!(Test-Path 'node_modules')) { npm install }; npm run dev"
