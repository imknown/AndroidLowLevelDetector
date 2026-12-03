// End-to-end self-check that the Kotlin LSP warmup actually worked, i.e. that the
// Gradle sync succeeded and the analyzer can really see the project model.
//
// Why this exists: a failed Gradle sync does not make the Kotlin LSP error out. It degrades
// to an incomplete model and still answers diagnostics, so a plain run on a clean
// file prints CLEAN and looks like success while the analyzer has no project
// model. Checking `"tool":"gradle","status":"SUCCESS"` in the log is one signal;
// this is the stronger, end-to-end one: feed the analyzer a file known to
// contain problems and require those problems to come back. If they do, the
// model is live.
//
// The sentinel is temporary on purpose (owner's call): it is written into a
// source root just for this check and removed when the check ends, so a normal
// run leaves nothing behind in the working tree or in the build. A run that is
// killed outright can leave it behind, and the next run removes that leftover
// before it starts. It carries one inspection finding (a non-lowercase
// function name) so it never breaks a build that might compile it; that same
// inspection finding vanishes when the sync fails, which is what makes it a
// valid probe. Its severity moved from WARNING to INFORMATION in ILS-271.3588.0,
// so the check accepts any severity.
//
// Like the diagnostics script, it has to stay one level under the repository
// root: the project root and the source root it writes the sentinel into are
// derived from the script's own location.
const { spawnSync } = require('child_process');
const fs = require('fs');
const path = require('path');

const repoRoot = path.join(__dirname, '..');
const diagnosticsScript = path.join(__dirname, 'kotlin-lsp-diagnostics.js');

// The sentinel has to live inside a source root Kotlin LSP actually models: a file
// outside one yields no model, so documentSymbol returns 0 and the run cannot
// tell an analyzer without a project model from a clean file. Rather than
// hardcode one project's
// package, find a real source root in this repo. Android puts Kotlin under
// src/main/java as often as src/main/kotlin, so accept both. Requiring a .kt
// already present means the directory holds Kotlin source (the check matches
// directories by their src/main/java|kotlin path shape, it does not consult
// the build), not an empty tree Kotlin LSP might skip.
function findSourceRoot(root) {
  const srcRoots = [];
  const skip = new Set(['.git', '.gradle', '.idea', '.kotlin', 'build', 'node_modules']);
  // Breadth-first so a shallow module's source root is picked before a deeply
  // nested one, keeping the choice stable and predictable.
  const queue = [root];
  while (queue.length > 0) {
    const dir = queue.shift();
    let entries;
    try { entries = fs.readdirSync(dir, { withFileTypes: true }); } catch { continue; }
    for (const e of entries) {
      if (!e.isDirectory() || skip.has(e.name)) continue;
      const full = path.join(dir, e.name);
      if (/[\\/]src[\\/]main[\\/](java|kotlin)$/.test(full)) {
        srcRoots.push(full);
      } else {
        queue.push(full);
      }
    }
  }
  // Keep only the roots that actually hold Kotlin source somewhere beneath them.
  for (const srcRoot of srcRoots) {
    if (hasKotlinFile(srcRoot)) return srcRoot;
  }
  return undefined;
}

function hasKotlinFile(dir) {
  const stack = [dir];
  while (stack.length > 0) {
    const d = stack.pop();
    let entries;
    try { entries = fs.readdirSync(d, { withFileTypes: true }); } catch { continue; }
    for (const e of entries) {
      const full = path.join(d, e.name);
      if (e.isDirectory()) stack.push(full);
      else if (/\.kt$/i.test(e.name)) return true;
    }
  }
  return false;
}

const sourceRoot = findSourceRoot(repoRoot);
if (!sourceRoot) {
  console.error('SELF-CHECK FAILED: no Kotlin source root (a src/main/java or'
    + ' src/main/kotlin directory containing a .kt file) found under ' + repoRoot
    + '; the sentinel can only be modelled inside one');
  process.exit(1);
}

// Written at the source root's top level with no package declaration, so it does
// not depend on any one project's package layout.
const sentinelName = 'ZzKotlinLspSelfCheckSentinel.kt';
const sentinelPath = path.join(sourceRoot, sentinelName);

// Deliberately triggers an inspection finding an analyzer with a project model
// reports and one without it does not: FunctionName, a function named in
// PascalCase rather than lowercase. It is not a compile error, so a build that
// happens to compile this file is not broken by it. Its severity moved from
// WARNING to INFORMATION in ILS-271.3588.0.
const sentinelSource = `fun KotlinLspSelfCheckProbe() {
    val unused = 1
}
`;

function cleanup() {
  try { fs.unlinkSync(sentinelPath); } catch { /* already gone */ }
}

function main() {
  if (fs.existsSync(sentinelPath)) {
    console.error('sentinel already exists at ' + sentinelPath + ' (a previous run left it behind); removing it');
    cleanup();
  }
  fs.writeFileSync(sentinelPath, sentinelSource, 'utf8');

  const res = spawnSync(process.execPath, [diagnosticsScript, sentinelPath], {
    cwd: repoRoot,
    encoding: 'utf8',
    stdio: ['ignore', 'pipe', 'pipe'],
    maxBuffer: 32 * 1024 * 1024,
  });
  const out = (res.stdout || '') + (res.stderr || '');
  process.stdout.write(res.stdout || '');
  process.stderr.write(res.stderr || '');

  if (res.status !== 0) {
    throw new Error('diagnostics run on the sentinel exited ' + res.status
      + ': the warmup/sync did not produce a usable model');
  }
  // The whole point: a live analyzer reports the sentinel's planted warnings.
  // A CLEAN result means the sync silently failed and the model is empty.
  if (/CLEAN \(0 items\)/.test(out)) {
    throw new Error('sentinel reported CLEAN: the Gradle sync silently failed, so diagnostics are NOT trustworthy.'
      + ' The build JVM running Gradle is likely older than the project Java toolchain (javaToolchain in'
      + ' gradle/toml/build.toml); re-warm with JAVA_HOME pointing at a JDK of at least that version,'
      + ' then retry. A build started from the command line is not affected: ./gradlew takes its daemon'
      + ' JVM from gradle/gradle-daemon-jvm.properties.');
  }
  // Matches the four-severity summary kotlin-lsp-diagnostics.js prints; an
  // UNKNOWN bucket only appears when the server returned an out-of-protocol
  // severity, so it stays optional here. Any severity counts: the sentinel's
  // FunctionName finding was WARNING before ILS-271.3588.0 and is INFORMATION
  // after it, while an empty model reports nothing.
  const warnMatch = /==\s*(\d+)\s*ERROR,\s*(\d+)\s*WARNING,\s*(\d+)\s*INFORMATION,\s*(\d+)\s*HINT(?:,\s*(\d+)\s*UNKNOWN)?\s*==/.exec(out);
  const totalCount = warnMatch
    ? [1, 2, 3, 4, 5].reduce((sum, index) => sum + (parseInt(warnMatch[index], 10) || 0), 0)
    : 0;
  if (totalCount < 1) {
    throw new Error('sentinel produced no diagnostics; the analyzer may not be seeing the project model');
  }
  console.log('== self-check PASSED: analyzer reported the sentinel finding, so the Gradle sync is live ==');
}

try {
  main();
  cleanup();
  process.exit(0);
} catch (e) {
  cleanup();
  console.error('SELF-CHECK FAILED: ' + e.message);
  process.exit(1);
}
