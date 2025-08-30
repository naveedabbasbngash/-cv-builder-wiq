#!/usr/bin/env bash
set -euo pipefail
ROOT="app/src/main/java/voice/ai/advance/cv"

tick_ok="✔"
tick_mid="◐"
tick_no="✖"

has() { grep -R -n --include="*.kt" -e "$2" "$1" >/dev/null 2>&1; }
file_exists() { test -f "$1"; }
any_exists() { for p in "$@"; do test -e "$p" && return 0; done; return 1; }
has_todos() { grep -R -n --include="*.kt" -E "TODO|NotImplemented|error\\(\"Not yet implemented\"\\)|throw\\s+NotImplementedError" "$1" >/dev/null 2>&1; }

status_file() {
  local path="$1"
  if file_exists "$path"; then
    if has_todos "$path"; then echo "$tick_mid"; else echo "$tick_ok"; fi
  else
    echo "$tick_no"
  fi
}

status_pkg_clean() {
  local pkg="$1"
  if has "$pkg" "."; then
    if has_todos "$pkg"; then echo "$tick_mid"; else echo "$tick_ok"; fi
  else
    echo "$tick_no"
  fi
}

# checkpoints
hilt_app=$(status_file "$ROOT/VoiceAiApplication.kt")
hilt_activity=$(status_file "$ROOT/MainActivity.kt")
di_modules=$(status_pkg_clean "$ROOT/core/di")
vm=$(status_file "$ROOT/feature/editor/vm/EditorViewModel.kt")
ui_editor=$(status_file "$ROOT/feature/editor/ui/EditorScreen.kt")

usecases=$(status_pkg_clean "$ROOT/domain/usecase")
repos_contract=$(status_pkg_clean "$ROOT/domain/repo")
repos_impl=$(status_pkg_clean "$ROOT/data/repo")
data_local=$(status_pkg_clean "$ROOT/data/local")
data_remote=$(status_pkg_clean "$ROOT/data/remote")

exporters=$(status_pkg_clean "$ROOT/platform/export")
importers=$(status_pkg_clean "$ROOT/platform/import")

templates=$(status_pkg_clean "$ROOT/feature/editor/ui/template/templates")

# quick feature heuristics
ui_has_no_cv=$(grep -R -n -E --include="*.kt" -e "No[[:space:]]*CV[[:space:]]*loaded" "$ROOT/feature/editor/ui" >/dev/null 2>&1 && echo "$tick_ok" || echo "$tick_mid")
ui_has_create_btn=$(grep -R -n -E --include="*.kt" -e "Create[[:space:]]*CV" -e "CreateCv" "$ROOT/feature/editor/ui" >/dev/null 2>&1 && echo "$tick_ok" || echo "$tick_mid")
ui_has_template_actions=$(grep -R -n --include="*.kt" -E "Choose Template|Selected Template|TemplatesCatalog" "$ROOT/feature/editor/ui" >/dev/null 2>\ui_has_template_actions=$(grep -R -n --include="*.kt" -e "Choose Template\|Selected Template\|TemplatesCatalog" "$ROOT/feature/editor/ui" >/dev/null 2>\ui_has_template_actions=$(grep -R -n --include="*.kt" -e "Choose Template|Selected Template|TemplatesCatalog" "$ROOT/feature/editor/ui" >/dev/null 2>&1 && echo "$tick_mid")1 && echo "$tick_mid" || echo "$tick_no")1 && echo "$tick_ok" || echo "$tick_no")

export_stub=$((grep -R -n -E --include="*.kt" -e "PdfExporter|DocxExporter" "$ROOT/platform/export" >/dev/null 2>\export_stub=$((grep -R -n -E --include="*.kt" -e "PdfExporter|DocxExporter" "$ROOT/platform/export" >/dev/null 2>&1 || grep -R -n -E --include="*.kt" -e "StubExportRepository" "$ROOT/data/repo" >/dev/null 2>&1) && echo "$tick_mid" || echo "$tick_no")1 || grep -R -n -E --include="*.kt" -e "ExportRepositoryImpl" "$ROOT/data/repo" >/dev/null 2>\export_stub=$((grep -R -n -E --include="*.kt" -e "PdfExporter|DocxExporter" "$ROOT/platform/export" >/dev/null 2>&1 || grep -R -n -E --include="*.kt" -e "StubExportRepository" "$ROOT/data/repo" >/dev/null 2>&1) && echo "$tick_mid" || echo "$tick_no")1) && echo "$tick_ok" || echo "$tick_mid")

# print checklist
echo "== MVP Checklist =="
printf "Hilt Application @HiltAndroidApp: %s\n" "$hilt_app"
printf "Hilt Activity @AndroidEntryPoint: %s\n" "$hilt_activity"
printf "DI Modules wired: %s\n" "$di_modules"
printf "Editor ViewModel present: %s\n" "$vm"
printf "EditorScreen present: %s\n" "$ui_editor"
printf "UseCases (domain): %s\n" "$usecases"
printf "Repo Contracts (domain): %s\n" "$repos_contract"
printf "Repo Implementations (data): %s\n" "$repos_impl"
printf "Room Local (data/local): %s\n" "$data_local"
printf "Remote API (data/remote): %s\n" "$data_remote"
printf "Exporters (PDF/DOCX): %s\n" "$exporters"
printf "Importers (File picker/parse): %s\n" "$importers"
printf "Templates (>=3): %s\n" "$templates"
printf "UI: empty-state text: %s\n" "$ui_has_no_cv"
printf "UI: +Create CV: %s\n" "$ui_has_create_btn"
printf "UI: Template actions: %s\n" "$ui_has_template_actions"
printf "Export stubs detected: %s\n" "$export_stub"
echo

# simple tree with ticks
echo "== Simple Tree (✓ done · ◐ in progress · ✖ missing) =="
echo "VoiceAiAdvanceCv"
echo "├── App Root"
echo "│   ├── MainActivity $hilt_activity"
echo "│   └── VoiceAiApplication $hilt_app"
echo "├── DI Modules $di_modules"
echo "├── ViewModel"
echo "│   └── EditorViewModel $vm"
echo "├── View (Compose)"
echo "│   └── EditorScreen $ui_editor"
echo "├── Domain"
echo "│   ├── UseCases $usecases"
echo "│   └── Repo Contracts $repos_contract"
echo "├── Data"
echo "│   ├── Repo Implementations $repos_impl"
echo "│   ├── Local (Room) $data_local"
echo "│   └── Remote (API) $data_remote"
echo "├── Platform"
echo "│   ├── Export (PDF/DOCX) $exporters"
echo "│   └── Import (Picker/Parse) $importers"
echo "└── Templates (ATS-safe set) $templates"
echo
echo "UI quick checks:"
echo " - Empty state shown: $ui_has_no_cv"
echo " - Create CV button: $ui_has_create_btn"
echo " - Template actions visible: $ui_has_template_actions"
echo " - Exporter stubs present: $export_stub"
