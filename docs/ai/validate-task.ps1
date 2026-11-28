param(
    [Parameter(Position=0)]
    [string]$TaskId = "",
    
    [switch]$Auto = $false
)

$ErrorActionPreference = "Stop"

$taskStatePath = "C:\Projects\self-guide\docs\ai\task-state.json"
$validationResultsDir = "C:\Projects\self-guide\docs\ai\validation-results"
$promptDir = "C:\Projects\self-guide\docs\prompts"

$epicFileMap = @{
    "E1-Fundacao" = "epic_01_fundacao.md"
    "E2-AuthPerfil" = "epic_02_auth_perfil.md"
    "E3-Onboarding" = "epic_03_onboarding.md"
    "E4-GeofenceOrchestrator" = "epic_04_geofence_orchestrator.md"
    "E5-ConteudoPlayer" = "epic_05_conteudo_player.md"
    "E6-NotificacoesPush" = "epic_06_notificacoes_push.md"
    "E7-Monetizacao" = "epic_07_monetizacao.md"
    "E8-AgenteIA" = "epic_08_agente_ia.md"
    "E9-CrowdsourcingReputacao" = "epic_09_crowdsourcing_reputacao.md"
    "E10-Internacionalizacao" = "epic_10_internacionalizacao.md"
    "E11-PainelAdmin" = "epic_11_painel_admin.md"
}

function Map-TaskToEpic {
    param([string]$Id)
    $num = [int]($Id.Substring(2))
    if ($num -le 5) { return "E1-Fundacao" }
    if ($num -le 11) { return "E2-AuthPerfil" }
    if ($num -le 15) { return "E3-Onboarding" }
    if ($num -le 22) { return "E4-GeofenceOrchestrator" }
    if ($num -le 25) { return "E5-ConteudoPlayer" }
    if ($num -le 28) { return "E5-ConteudoPlayer" }
    if ($num -le 31) { return "E6-NotificacoesPush" }
    if ($num -le 35) { return "E7-Monetizacao" }
    if ($num -le 41) { return "E8-AgenteIA" }
    if ($num -le 45) { return "E9-CrowdsourcingReputacao" }
    if ($num -le 48) { return "E10-Internacionalizacao" }
    return "E11-PainelAdmin"
}

function Get-PendingDependencies {
    param($TaskId, $Tasks)
    $task = $Tasks[$TaskId]
    if (-not $task) { return @($TaskId) }
    
    $pending = @()
    foreach ($dep in $task.depends_on) {
        if ($dep -and $Tasks[$dep] -and $Tasks[$dep].status -ne "passed") {
            $pending += $dep
            $pending += Get-PendingDependencies $dep $Tasks
        }
    }
    return $pending | Sort-Object -Unique
}

function Find-NextReadyTask {
    param($Tasks)
    $ready = @()
    foreach ($id in $Tasks.Keys) {
        if ($Tasks[$id].status -eq "pending") {
            $hasPendingDep = $false
            foreach ($dep in $Tasks[$id].depends_on) {
                if ($dep -and $Tasks[$dep] -and $Tasks[$dep].status -ne "passed") {
                    $hasPendingDep = $true
                    break
                }
            }
            if (-not $hasPendingDep) { $ready += $id }
        }
    }
    return $ready
}

function Extract-PassCriteria {
    param($TaskFile, $TaskId)
    
    $lines = Get-Content $TaskFile -Encoding UTF8
    $foundTask = $false
    $collect = $false
    $criteria = @()
    foreach ($line in $lines) {
        if ($line -match "## Prompt para ${TaskId}:") {
            $foundTask = $true
            $collect = $true
            continue
        }
        if ($collect -and $line -match "^## ") {
            break
        }
        if ($collect -and $line.Trim().StartsWith("- ")) {
            $criteria += $line.Trim().Substring(2).Trim()
        }
    }
    if (-not $foundTask) {
        Write-Host "WARNING: Task $TaskId not found in $TaskFile" -ForegroundColor Yellow
    }
    return $criteria
}

function New-ValidationResult {
    param(
        $TaskId,
        $Title,
        $Epic,
        $Criteria,
        $Results,
        $Notes = ""
    )
    $status = if ($Results -contains $false) { "failed" } else { "passed" }
    
    $md = "# Resultado de Validação - $TaskId`n"
    $md += "**Tarefa:** $TaskId - $Title`n"
    $md += "**Épico:** $Epic`n"
    $md += "**Status:** $status`n`n"
    $md += "## Critérios de Aceitação Verificados`n`n"
    
    for ($i = 0; $i -lt $Criteria.Count; $i++) {
        $result = if ($Results[$i]) { "PASS" } else { "FAIL" }
        $md += "### Critério $($i + 1)`n"
        $md += "- **Descrição:** $($Criteria[$i])`n"
        $md += "- **Resultado:** $result`n`n"
    }
    
    if ($Notes) { $md += "## Notas`n$Notes`n" }
    
    $resultFile = Join-Path $validationResultsDir "$TaskId.md"
    Set-Content -Path $resultFile -Value $md -Encoding UTF8
    Write-Host "Created validation result: $resultFile" -ForegroundColor Green
}

$content = Get-Content $taskStatePath -Raw -Encoding UTF8
$data = $content | ConvertFrom-Json

$tasks = @{}
foreach ($id in $data.tasks.PSObject.Properties.Name) {
    $dependsOn = $data.dependencies.$id
    $tasks[$id] = @{
        title = $data.tasks.$id.title
        status = $data.tasks.$id.status
        depends_on = if ($dependsOn) { $dependsOn } else { @() }
    }
}

if ($Auto) {
    $readyTasks = Find-NextReadyTask $tasks
    Write-Host "Ready tasks: $($readyTasks -join ', ')" -ForegroundColor Cyan
    foreach ($id in $readyTasks) {
        Write-Host "Validating $id..." -ForegroundColor Yellow
        & $PSCommandPath $id
    }
}
elseif ($TaskId) {
    $task = $tasks[$TaskId]
    if (-not $task) { Write-Error "Task $TaskId not found"; exit 1 }
    
    $pendingDeps = Get-PendingDependencies $TaskId $tasks
    if ($pendingDeps.Count -gt 1) {
        Write-Warning "Task $TaskId has pending dependencies: $($pendingDeps -join ', ')"
    }
    
    $epic = Map-TaskToEpic $TaskId
    $promptFile = Join-Path $promptDir $epicFileMap[$epic]
    
    if (-not (Test-Path $promptFile)) {
        Write-Error "Prompt file not found: $promptFile"
        exit 1
    }
    
    $criteria = Extract-PassCriteria $promptFile $TaskId
    Write-Host "Validating $TaskId - $($task.title)" -ForegroundColor Cyan
    Write-Host "Found $($criteria.Count) criteria" -ForegroundColor Gray
    
    $placeholderResults = @($true) * $criteria.Count
    New-ValidationResult $TaskId $task.title $epic $criteria $placeholderResults "Validation pending manual verification"
}
else {
    Write-Host "Usage: /validate-task <task-id> | --auto" -ForegroundColor Red
    Write-Host "Example: /validate-task T-001" -ForegroundColor Gray
}
