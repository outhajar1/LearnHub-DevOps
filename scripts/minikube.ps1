$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    ./scripts/database.ps1
    foreach ($image in 'learnhub-api:1.0.5','learnhub-web:1.0.3') {
        minikube image load $image --overwrite=true
        if ($LASTEXITCODE) { throw "Unable to import $image" }
    }
    kubectl --context minikube apply -f kubernetes/service.yaml -f kubernetes/deployment.yaml
    if ($LASTEXITCODE) { throw 'Deployment failed' }
    foreach ($app in 'learnhub-api','learnhub-web') {
        kubectl --context minikube -n learnhub-ns rollout restart deployment/$app
        if ($LASTEXITCODE) { throw "Could not restart $app" }
        kubectl --context minikube -n learnhub-ns rollout status deployment/$app --timeout=360s
        if ($LASTEXITCODE) { throw "Rollout failed for $app" }
    }
} finally { Pop-Location }
