# Run from the repository root using PowerShell 7. Does not require Office.
$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot/.."
try {
    $dir = 'docs/presentation'
    $evidence = "$dir/evidence"
    $captions = Get-Content "$evidence/README.md" -Raw
    $images = Get-ChildItem $evidence -Filter '*.png'
    $deck = [IO.Compression.ZipFile]::OpenRead((Resolve-Path "$dir/LearnHub_DevOps_Presentation.pptx").Path)
    $scriptFile = [IO.Compression.ZipFile]::OpenRead((Resolve-Path "$dir/Script_Oral_LearnHub.docx").Path)
    function Read-OfficeXml($container, $name) {
        $stream = $container.GetEntry($name).Open()
        try {
            $xml = [xml]::new()
            $xml.Load($stream)
            return $xml
        } finally { $stream.Dispose() }
    }
    try {
        $slides = @($deck.Entries | Where-Object FullName -Match '^ppt/slides/slide\d+\.xml$')
        $word = (Read-OfficeXml $scriptFile 'word/document.xml').DocumentElement.InnerText
        if ($slides.Count -ne 20 -or $images.Count -ne 14) {throw 'Unexpected defense structure'}
        foreach ($i in 1..$slides.Count) {
            $number = '{0:D2}' -f $i
            if (!$word.Contains("DIAPOSITIVE $number")) {throw "Section $number missing"}
            $notes = Read-OfficeXml $deck "ppt/notesSlides/notesSlide$i.xml"
            if (!$notes.DocumentElement.InnerText.Contains('Sources')) {throw "Slide $i has no source"}
        }
        $hashes = foreach ($entry in $deck.Entries | Where-Object FullName -Match '^ppt/media/.*\.png$') {
            $stream = $entry.Open()
            try { (Get-FileHash -InputStream $stream).Hash } finally { $stream.Dispose() }
        }
        foreach ($image in $images) {
            if (!$captions.Contains("($($image.Name))")) {throw "Caption missing for $image"}
            if ((Get-FileHash -LiteralPath $image.FullName).Hash -notin $hashes) {throw "Image missing in deck: $image"}
        }
    } finally { $deck.Dispose(); $scriptFile.Dispose() }
    $links = 0
    foreach ($md in @(Get-Item README.md; Get-ChildItem docs -Filter '*.md' -Recurse -File)) {
        $body = Get-Content -LiteralPath $md.FullName -Raw
        foreach ($m in [regex]::Matches($body,'\]\(([^)#]+)\)')) {
            $ref = $m.Groups[1].Value
            if ($ref -match '^https?://') { continue }
            $links++
            if (!(Test-Path -LiteralPath (Join-Path $md.DirectoryName $ref))) {throw "Broken link: $ref in $md"}
        }
    }
    "Validated $($slides.Count) slides, matching notes and script sections, $($images.Count) original PNGs and $links local links."
} finally { Pop-Location }
