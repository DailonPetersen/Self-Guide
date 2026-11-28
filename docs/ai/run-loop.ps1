param(
    [switch]$Summary = $false,
    [switch]$AutoValidate = $false
)

$ErrorActionPreference = "Stop"

$taskStatePath = "C:\Projects\self-guide\docs\ai\task-state.json"
$validationDir = "C:\Projects\self-guide\docs\ai\validation-results"
$promptDir = "C:\Projects\self-guide\docs\prompts"
$validateTaskScript = "C:\Projects\self-guide\docs\ai\validate-task.ps1"

function Get-TaskState {
    $content = Get-Content $taskStatePath -Raw
    return $content | ConvertFrom-Json
}

function Get-NextReadyTask {
    param($State)
    
    $passed = @()
    foreach ($t in $State.tasks.PSObject.Properties.Name) {
        if ($State.tasks.$t.status -eq "passed") {
            $passed += $t
        }
    }
    
    $ready = @()
    foreach ($taskId in $State.tasks.PSObject.Properties.Name) {
        if ($State.tasks.$taskId.status -eq "pending") {
            $deps = $State.dependencies.$taskId
            $allSatisfied = $true
            foreach ($dep in $deps) {
                if ($dep -and $passed -notcontains $dep) {
                    $allSatisfied = $false
                    break
                }
            }
            if ($allSatisfied) {
                $ready += $taskId
            }
        }
    }
    return $ready | Sort-Object { [int]($_ -replace 'T-', '') }
}

function Get-EpicForTask {
    param($TaskId)
    
    $num = [int]($TaskId -replace 'T-', '')
    if ($num -ge 1 -and $num -le 6) { return "E1-Fundacao" }
    if ($num -ge 7 -and $num -le 11) { return "E2-AuthPerfil" }
    if ($num -ge 12 -and $num -le 15) { return "E3-Onboarding" }
    if ($num -ge 16 -and $num -le 22) { return "E4-GeofenceOrchestrator" }
    if ($num -ge 23 -and $num -le 28) { return "E5-ConteudoPlayer" }
    if ($num -ge 29 -and $num -le 31) { return "E6-NotificacoesPush" }
    if ($num -ge 32 -and $num -le 35) { return "E7-Monetizacao" }
    if ($num -ge 36 -and $num -le 41) { return "E8-AgenteIA" }
    if ($num -ge 42 -and $num -le 45) { return "E9-CrowdsourcingReputacao" }
    if ($num -ge 46 -and $num -le 48) { return "E10-Internacionalizacao" }
    if ($num -ge 49 -and $num -le 50) { return "E11-PainelAdmin" }
    return $null
}

function Get-TaskPrompt {
    param($TaskId, $State)
    
    $epic = Get-EpicForTask -TaskId $TaskId
    if (-not $epic) { return $null }
    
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
    
    $promptFile = Join-Path $promptDir $epicFileMap[$epic]
    if (-not (Test-Path $promptFile)) {
        return $null
    }
    
    $content = Get-Content $promptFile -Raw
    $escapedTaskId = [regex]::Escape($TaskId)
    $pattern = "## Prompt para ${escapedTaskId}: ([^\n]+)[\s\S]*?## Critérios de Aceitação e Verificação:"
    $match = [regex]::Match($content, $pattern)
    
    if ($match.Success) {
        $sectionStart = $match.Index
        $nextPrompt = $content.IndexOf("## Prompt para", $sectionStart + 1)
        if ($nextPrompt -eq -1) { $nextPrompt = $content.Length }
        $section = $content.Substring($sectionStart, $nextPrompt - $sectionStart)
        $criteriaStart = $section.IndexOf("## Critérios")
        if ($criteriaStart -gt 0) {
            return $section.Substring(0, $criteriaStart).Trim()
        }
        return $section.Trim()
    }
    return $null
}

function Get-ValidationSuggestion {
    param($TaskId)
    
    $valFile = Join-Path $validationDir "$TaskId.md"
    if (-not (Test-Path $valFile)) {
        return $null
    }
    
    $content = Get-Content $valFile -Raw
    $pattern = "## Sugestão de Correção/Ajuste\s*([\s\S]*?)(?=\n##|\Z)"
    $match = [regex]::Match($content, $pattern)
    
    if ($match.Success) {
        return $match.Groups[1].Value.Trim()
    }
    return $null
}

function Show-TaskSummary {
    param($TaskId, $State)
    
    $task = $State.tasks.$TaskId
    $prompt = Get-TaskPrompt -TaskId $TaskId -State $State
    $suggestion = Get-ValidationSuggestion -TaskId $TaskId
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  PROXIMA TAREFA: $TaskId" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "Titulo: $($task.title)" -ForegroundColor Yellow
    Write-Host "Epico: $($task.epic)" -ForegroundColor Yellow
    Write-Host "Status atual: $($task.status)" -ForegroundColor Yellow
    Write-Host ""
    
    if ($prompt) {
        Write-Host "--- PROMPT DE IMPLEMENTACAO ---" -ForegroundColor Magenta
        $preview = $prompt.Substring(0, [Math]::Min(600, $prompt.Length))
        Write-Host $preview
        if ($prompt.Length -gt 600) {
            Write-Host "... (truncado)" -ForegroundColor DarkGray
        }
        Write-Host ""
    }
    
    if ($suggestion) {
        Write-Host "--- SUGESTAO DE CORRECAO (validacao anterior) ---" -ForegroundColor Red
        Write-Host $suggestion
        Write-Host ""
    }
    
    Write-Host "--- DEPENDENCIAS ---" -ForegroundColor DarkCyan
    $deps = $State.dependencies.$TaskId
    if ($deps.Count -eq 0) {
        Write-Host "  (nenhuma dependencia)"
    } else {
        foreach ($dep in $deps) {
            $depStatus = $State.tasks.$dep.status
            $color = if ($depStatus -eq "passed") { "Green" } else { "Red" }
            Write-Host "  $dep : $depStatus" -ForegroundColor $color
        }
    }
    Write-Host ""
    
    Write-Host "--- ACAO NECESSARIA ---" -ForegroundColor Green
    if ($suggestion) {
        Write-Host "Executar a correcao sugerida acima e entao validar."
    } else {
        Write-Host "Implementar a task do zero conforme prompt."
    }
}

# Main execution
Write-Host "=== SelfGuide Task Loop ===" -ForegroundColor Cyan
Write-Host ""

$state = Get-TaskState
$readyTasks = Get-NextReadyTask -State $state

if ($readyTasks.Count -eq 0) {
    Write-Host "Nenhuma task pronta para execucao." -ForegroundColor Yellow
    Write-Host "Verifique task-state.json para tasks bloqueadas ou failed." -ForegroundColor Yellow
    exit 0
}

$nextTask = $readyTasks[0]
Write-Host "Tasks prontas: $($readyTasks -join ', ')" -ForegroundColor Cyan
Write-Host "Proxima task: $nextTask" -ForegroundColor Green

if ($Summary) {
    Show-TaskSummary -TaskId $nextTask -State $state
}

if ($AutoValidate) {
    Write-Host ""
    Write-Host "Executando validacao automatica..." -ForegroundColor Yellow
    if (Test-Path $validateTaskScript) {
        & $validateTaskScript $nextTask
    } else {
        Write-Host "Script de validacao não encontrado: $validateTaskScript" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Proxima task para executar: $nextTask" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
