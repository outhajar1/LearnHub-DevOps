$ErrorActionPreference='Stop'
$report = Join-Path $PSScriptRoot '../target/site/jacoco/jacoco.xml'
$line = ([xml](Get-Content -LiteralPath $report -Raw)).report.counter | Where-Object type -eq 'LINE'
if (!$line) { throw 'Missing JaCoCo bundle line counter' }
$covered = [int]$line.covered
$total = $covered + [int]$line.missed
[pscustomobject]@{Scope='BUNDLE'; Covered=$covered; Missed=[int]$line.missed; Total=$total; LineCoverage=('{0:N2} %' -f (100*$covered/$total))}
