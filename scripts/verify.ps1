$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot/.."
try {
    docker run --rm -v /var/run/docker.sock:/var/run/docker.sock -e JAVA_TOOL_OPTIONS=-Dapi.version=1.44 -e TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal -v "${PWD}:/app" -w /app -v learnhub-m2:/root/.m2 maven:3.9.9-eclipse-temurin-21 mvn -B -ntp clean verify
    if ($LASTEXITCODE) { throw 'Maven verification failed' }
} finally { Pop-Location }
