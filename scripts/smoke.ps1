$ErrorActionPreference = 'Stop'
$gateway = 'http://localhost:8080'
function Wait-For([scriptblock]$Probe) {
    for ($attempt = 0; $attempt -lt 90; $attempt++) {
        try {
            $result = & $Probe
            if ($result) { return $result }
        } catch { }
        Start-Sleep -Seconds 2
    }
    throw 'Délai de vérification dépassé'
}
function Find-Entry($Path, $Id, $Status) {
    foreach ($entry in (Invoke-RestMethod "$gateway$Path")) {
        if ($entry.id -eq $Id -and (!$Status -or $entry.status -eq $Status)) {
            return $entry
        }
    }
}
function Send-Json($Method, $Path, $Data) {
    Invoke-RestMethod -Uri "$gateway$Path" -Method $Method -ContentType 'application/json' -Body ($Data | ConvertTo-Json)
}
Wait-For { (Invoke-WebRequest "$gateway/api/beneficiaries").StatusCode -eq 200 } | Out-Null
Wait-For { (Invoke-WebRequest "$gateway/api/transfers").StatusCode -eq 200 } | Out-Null
function Expect-Status($Expected, $Method, $Path, $Data) {
    $response = Invoke-WebRequest -Uri "$gateway$Path" -Method $Method -ContentType 'application/json' -Body ($Data | ConvertTo-Json) -SkipHttpErrorCheck
    if ($response.StatusCode -ne $Expected) {
        throw "HTTP $($response.StatusCode), attendu $Expected pour $Method $Path : $($response.Content)"
    }
}
Expect-Status 422 Post '/api/beneficiaries' @{name='Test'; firstName='Demo'; rib='123'; type='PHYSICAL'}
$beneficiary = Send-Json Post '/api/beneficiaries' @{name='Test'; firstName='Demo'; rib='123456789012345678901234'; type='PHYSICAL'}
Wait-For { Find-Entry "/api/beneficiaries" $beneficiary.id } | Out-Null
$transfer = Send-Json Post '/api/transfers' @{beneficiaryId=$beneficiary.id; sourceRib='234567890123456789012345'; amount=150; description='Test E2E'; date='2026-12-07'; type='NORMAL'}
Wait-For { Find-Entry "/api/transfers" $transfer.id } | Out-Null
Send-Json Patch "/api/transfers/$($transfer.id)/status" @{status='EXECUTED'} | Out-Null
Wait-For { Find-Entry "/api/transfers" $transfer.id "EXECUTED" } | Out-Null
Expect-Status 422 Post '/api/transfers' @{beneficiaryId=$beneficiary.id; sourceRib='234567890123456789012345'; amount=100; description='Seuil'; date='2026-12-07'; type='NORMAL'}
Expect-Status 422 Patch "/api/transfers/$($transfer.id)/status" @{status='CANCELED'}
$reply = Send-Json Post '/api/chat' @{message='Liste des bénéficiaires et des virements'}
if ($reply.mode -ne 'local' -or $reply.answer -notmatch $transfer.id -or $reply.answer -notmatch $beneficiary.id) {
    throw 'Réponse MCP incomplète'
}
Write-Output "OK : bénéficiaire $($beneficiary.id), virement $($transfer.id) exécuté, lecture MCP via les deux services."
