# Collect only the submission tree and the generated HTML coverage report.
$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    $files = git ls-files --cached --others --exclude-standard
    if ($LASTEXITCODE) {throw 'Cannot enumerate source files'}
    $files = @($files | Where-Object {
        $_ -match '^(src/|docs/|frontend/|monitoring/|postman/|kubernetes/|scripts/|\.github/workflows/|README\.md$|Dockerfile$|compose\.yaml$|pom\.xml$|\.gitignore$|\.dockerignore$|\.env\.example$)' -and
        $_ -notmatch '(^|/)(node_modules|target|dist|test-results|playwright-report)/|(^|/)\.env($|\.(?!example$))|secret\.yaml$|\.(sql|log|pem|key|p12|jks)$'
    })
    foreach($f in 'target/site/jacoco/index.html','docs/validation.md','pom.xml','.github/workflows/ci-cd.yml') {
        if (!(Test-Path -LiteralPath $f)) {throw "Missing $f"}
    }
    $output=Join-Path $PWD ("LearnHub-submission-"+(Get-Date -Format yyyyMMdd-HHmmss)+".zip")
    $zip=[IO.Compression.ZipFile]::Open($output,'Create')
    try {
        foreach ($file in $files) {
            [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,(Resolve-Path -LiteralPath $file).Path,"learnhub/$file")
        }
        $root=(Resolve-Path target/site/jacoco).Path
        foreach($file in Get-ChildItem -LiteralPath $root -Recurse -File) {
            $rel=$file.FullName.Substring($root.Length+1).Replace('\','/')
            [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,$file.FullName,"learnhub/docs/coverage/$rel")
        }
    } finally { $zip.Dispose() }
    Get-FileHash -LiteralPath $output
} finally { Pop-Location }
