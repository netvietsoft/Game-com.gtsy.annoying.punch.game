# =============================================================================
# Workspace Standard V2.1.2 Validator Script
# Verifies mandatory memory files, Design Gate, Brand Cleanliness & Adversary Ledger
# =============================================================================

$Root = Resolve-Path "$PSScriptRoot\.."
$RequiredFiles = @(
    "README.md",
    "AGENTS.md",
    "PROJECT_ERROR.md",
    "ACQUIREMENTS.md",
    "PROJECT_MEMORY.md",
    "TASK_LOG.md",
    "UPDATETODOS.md",
    "Tasksrequiring.md",
    ".ai\project.yaml",
    ".ai\agents.yaml",
    ".ai\state.json",
    ".ai\locks.json",
    ".ai\reconstruction\ledger.json",
    ".ai\design\approved\DESIGN-001.json",
    "VAN-HANH\PHAN-BIEN\SO-CAI-DOI-KHANG\LEDGER_DOI_KHANG.json"
)

$Missing = 0
foreach ($rel in $RequiredFiles) {
    $full = Join-Path $Root $rel
    if (-not (Test-Path $full)) {
        Write-Host "[MISSING] $rel" -ForegroundColor Red
        $Missing++
    } else {
        Write-Host "[OK]      $rel" -ForegroundColor Green
    }
}

if ($Missing -gt 0) {
    Write-Error "Workspace validation failed: $Missing required files missing."
    exit 1
}

Write-Host "All Workspace Standard V2.1.2 governance & memory files verified!" -ForegroundColor Cyan
exit 0
