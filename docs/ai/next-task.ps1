param(
    [switch]$ShowAll
)

$ErrorActionPreference = "Stop"

$taskStatePath = "C:\Projects\self-guide\docs\ai\task-state.json"
$taskStateYamlPath = "C:\Projects\self-guide\docs\ai\task-state.yaml"
$validationResultsDir = "C:\Projects\self-guide\docs\ai\validation-results"
$promptDir = "C:\Projects\self-guide\docs\prompts"

# Load task state from JSON
$state = Get-Content $taskStatePath -Raw | ConvertFrom-Json

# Build dependency lookup
$deps = @{}
foreach ($prop in $state.dependencies.PSObject.Properties) {
    $deps[$prop.Name] = @()
    if ($prop.Value) {
        foreach ($dep in $prop.Value) {
            $deps[$prop.Name] += $dep
        }
    }
}

# Build task lookup
$tasks = @{}
foreach ($prop in $state.tasks.PSObject.Properties) {
    $tasks[$prop.Name] = @{
        title = $prop.Value.title
        status = $prop.Value.status
    }
}

# Load epic mapping from YAML (JSON lacks epic info)
$epicMap = @{}
if (Test-Path $taskStateYamlPath) {
    $yamlContent = Get-Content $taskStateYamlPath -Raw
    $yamlPattern = '^\s+(\d{3}):\s+epic:\s+([^\n]+)\s+title:\s+"([^"]+)"\s+status:\s+([^\n]+)\s+depends_on:'
    $yamlMatches = [regex]::Matches($yamlContent, $yamlPattern)
    foreach ($match in $yamlMatches) {
        $id = $match.Groups[1].Value
        $epicMap[$id] = $match.Groups[2].Value.Trim()
    }
}

# Derive epic from task ID if not in YAML
function Get-TaskEpic {
    param($TaskId)
    if ($epicMap.ContainsKey($TaskId)) {
        return $epicMap[$TaskId]
    }
    $num = [int]$TaskId.Substring(2)
    if ($num -le 6) { return "E1-Fundacao" }
    if ($num -le 12) { return "E2-AuthPerfil" }
    if ($num -le 15) { return "E3-Onboarding" }
    if ($num -le 22) { return "E4-GeofenceOrchestrator" }
    if ($num -le 28) { return "E5-ConteudoPlayer" }
    if ($num -le 31) { return "E6-NotificacoesPush" }
    if ($num -le 35) { return "E7-Monetizacao" }
    if ($num -le 41) { return "E8-AgenteIA" }
    if ($num -le 45) { return "E9-CrowdsourcingReputacao" }
    if ($num -le 48) { return "E10-Internacionalizacao" }
    return "E11-PainelAdmin"
}

# Map epic names to prompt files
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

# Get passed tasks
$passedTasks = @()
foreach ($t in $tasks.Keys) {
    if ($tasks[$t].status -eq "passed") {
        $passedTasks += $t
    }
}

# Find ready pending tasks (sorted by ID)
$ready = @()
foreach ($taskId in $tasks.Keys | Sort-Object) {
    if ($tasks[$taskId].status -eq "pending") {
        $allSatisfied = $true
        foreach ($dep in $deps[$taskId]) {
            if ($passedTasks -notcontains $dep) {
                $allSatisfied = $false
                break
            }
        }
        if ($allSatisfied) {
            $ready += $taskId
        }
    }
}

# Output basic status if no ready tasks
if ($ready.Count -eq 0) {
    Write-Output "=== SelfGuide Task Loop ==="
    Write-Output "Nenhuma task pronta para execucao."
    Write-Output "Tasks pendentes com dependencias nao satisfeitas podem existir."
    exit 0
}

# If ShowAll, list all ready tasks
if ($ShowAll) {
    Write-Output "=== SelfGuide Task Loop ==="
    Write-Output "Tasks prontas: $($ready -join ', ')"
    Write-Output ""
    Write-Output "Proxima task: $($ready[0])"
    Write-Output ""
}

# Show details for the next task (or all if ShowAll)
$tasksToShow = if ($ShowAll) { $ready } else { $ready[0..0] }

foreach ($taskId in $tasksToShow) {
    $epic = Get-TaskEpic $taskId
    $title = $tasks[$taskId].title
    $status = $tasks[$taskId].status
    $promptFile = Join-Path $promptDir $epicFileMap[$epic]
    $validationFile = Join-Path $validationResultsDir "$taskId.md"
    
    Write-Output ""
    Write-Output "========================================"
    Write-Output "  PROXIMA TAREFA: $taskId"
    Write-Output "========================================"
    Write-Output "Titulo: $title"
    Write-Output "Epico: $epic"
    Write-Output "Status atual: $status"
    
    # Read and display prompt preview
    if (Test-Path $promptFile) {
        $promptContent = Get-Content $promptFile -Raw
        $sectionPattern = "## Prompt para ${taskId}: ([^\n]+)[\s\S]*?(?=## Prompt para T-|\Z)"
        $sectionMatch = [regex]::Match($promptContent, $sectionPattern)
        if ($sectionMatch.Success) {
            $promptSection = $sectionMatch.Value
            # Extract first ~500 chars after the header
            $headerEnd = $promptSection.IndexOf("`n", $promptSection.IndexOf("`n") + 1)
            if ($headerEnd -gt 0) {
                $preview = $promptSection.Substring($headerEnd + 1).Trim()
                $preview = $preview.Substring(0, [Math]::Min(500, $preview.Length))
                if ($preview.Length -lt $promptSection.Length - $headerEnd - 1) {
                    $preview += "..."
                }
                Write-Output ""
                Write-Output "--- PREVIEW DO PROMPT ---"
                Write-Output $preview
            }
        }
    }
    
    # Read validation suggestions
    $suggestion = ""
    if (Test-Path $validationFile) {
        $validationContent = Get-Content $validationFile -Raw
        $suggestionPattern = "## Sugest[^`n]+`n([\s\S]*?)(?:##|$)"
        $suggestionMatch = [regex]::Match($validationContent, $suggestionPattern)
        if ($suggestionMatch.Success) {
            $suggestion = $suggestionMatch.Groups[1].Value.Trim()
            Write-Output ""
            Write-Output "--- SUGESTAO DE CORRECAO (validacao anterior) ---"
            Write-Output $suggestion
        } else {
            # Try to extract notes as fallback
            $notesPattern = "## Notas`n([\s\S]*?)$"
            $notesMatch = [regex]::Match($validationContent, $notesPattern)
            if ($notesMatch.Success) {
                $suggestion = $notesMatch.Groups[1].Value.Trim()
                Write-Output ""
                Write-Output "--- NOTAS DA VALIDACAO ---"
                Write-Output $suggestion
            }
        }
    }
    
    # Dependencies status
    Write-Output ""
    Write-Output "--- DEPENDENCIAS ---"
    $allDeps = @()
    if ($deps.ContainsKey($taskId)) {
        foreach ($dep in $deps[$taskId]) {
            $depStatus = if ($passedTasks -contains $dep) { "PASS" } else { "PENDING" }
            Write-Output "  $dep : $depStatus"
            $allDeps += $dep
        }
    }
    if ($allDeps.Count -eq 0) {
        Write-Output "  (sem dependencias)"
    }
    
    # Required action
    Write-Output ""
    Write-Output "--- ACAO NECESSARIA ---"
    if ($suggestion) {
        Write-Output "Executar a correcao sugerida acima e entao validar."
    } else {
        Write-Output "Implementar a tarefa conforme prompt e entao validar."
    }
}

if (-not $ShowAll) {
    Write-Output ""
    Write-Output "Use /next-task --show-all para ver todas as $($ready.Count) tasks prontas."
}
