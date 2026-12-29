$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    if (!(Test-Path .env.demo)) {
        "POSTGRES_PASSWORD=$([guid]::NewGuid().ToString('N'))`nAPI_PORT=18080`nDB_PORT=15432" | Set-Content .env.demo -Encoding ascii
    }
    docker compose --env-file .env.demo -p learnhub-demo up --build --wait --wait-timeout 240
    if ($LASTEXITCODE) { throw 'Compose startup failed' }
    npx.cmd --yes newman@6 run postman/LearnHub.postman_collection.json --env-var baseUrl=http://127.0.0.1:18080 --bail
    if ($LASTEXITCODE) { throw 'Newman failed' }
} finally { Pop-Location }
