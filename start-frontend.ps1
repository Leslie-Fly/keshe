$root = $PSScriptRoot
$frontend = Join-Path $root 'frontend'
Set-Location $frontend
if (!(Test-Path (Join-Path $frontend 'node_modules'))) {
    npm install
}
npm run dev
