$ErrorActionPreference='Stop'
function Invoke-Cluster {
    kubectl --context minikube -n learnhub-ns @args
    if ($LASTEXITCODE) { throw 'kubectl failed' }
}
kubectl --context minikube apply -f kubernetes/namespace.yaml
if ($LASTEXITCODE) { throw 'Namespace unavailable' }
if (!(Invoke-Cluster get secret learnhub-secret --ignore-not-found -o name)) {
    $password=[guid]::NewGuid().ToString('N')
    @{apiVersion="v1";kind="Secret";metadata=@{name="learnhub-secret"};stringData=@{POSTGRES_USER="learnhub";POSTGRES_PASSWORD=$password;SPRING_DATASOURCE_PASSWORD=$password}} | ConvertTo-Json | kubectl --context minikube -n learnhub-ns create -f -
    if ($LASTEXITCODE) { throw 'Secret creation failed' }
}
Invoke-Cluster apply -f kubernetes/configmap.yaml -f kubernetes/postgres-statefulset.yaml
Invoke-Cluster rollout status statefulset/postgres --timeout=180s
