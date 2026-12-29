param([string]$Project = 'learnhub-demo')
$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot/.."
try {
    $dir = 'docs/evidence'
    docker compose --env-file .env.demo -p $Project ps --format '{{.Service}} {{.Image}} {{.State}} {{.Health}}' | Set-Content "$dir/compose.txt"
    if ($LASTEXITCODE) { throw 'Compose check failed' }
    kubectl --context minikube -n learnhub-ns get deploy,sts,svc,pvc,pods -o wide | Set-Content "$dir/minikube.txt"
    if ($LASTEXITCODE) { throw 'Minikube check failed' }
    $metrics = (Invoke-RestMethod 'http://127.0.0.1:9090/api/v1/targets').data.activeTargets | Where-Object { $_.labels.job -eq 'learnhub' }
    $dash = Invoke-RestMethod 'http://127.0.0.1:3001/api/dashboards/uid/learnhub'
    $docs = Invoke-RestMethod 'http://127.0.0.1:18080/v3/api-docs'
    $health = Invoke-RestMethod 'http://127.0.0.1:18080/actuator/health'
    if ($metrics.health -ne 'up' -or $health.status -ne 'UP' -or !$dash.dashboard.title -or !$docs.paths) {throw 'Unhealthy demo'}
    [ordered]@{
        captured=(Get-Date -Format o)
        api=$health.status
        openapi=$docs.openapi
        endpoints=$docs.paths.PSObject.Properties.Name
        prometheus=$metrics.health
        lastScrape=$metrics.lastScrape
        dashboard=$dash.dashboard.title
        panels=$dash.dashboard.panels.title
    } | ConvertTo-Json | Set-Content "$dir/observability.json"
} finally { Pop-Location }
