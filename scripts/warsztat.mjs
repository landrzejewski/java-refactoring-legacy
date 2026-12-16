// Narzędzie prowadzącego do pokazów na żywo - warsztat CineLegacy (moduły 2-9).
// Działa na macOS, Linuksie i Windows; wymaga Node.js 22+ i gita, bez dodatkowych pakietów.
// macOS i Linux: scripts/warsztat.sh KOMENDA, Windows: scripts\warsztat KOMENDA.
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const HELP = `Narzędzie prowadzącego do pokazów na żywo - warsztat CineLegacy (moduły 2-9).

  list [m6]               lista scen i kroków
  test m6/s08             testy jednej sceny (albo całego modułu: m6)
  next [m6/s08]           następny krok do start (bez sceny: ostatnio używana)
  prev [m6/s08]           poprzedni krok do start
  status [m6/s08]         który krok jest teraz w start
  diff m6/s08 1 2         co zmienia krok 2 względem kroku 1 (0 = start z repozytorium)
  diff m6/s08 1 2 --word  ten sam diff, zmiany podświetlone w obrębie linii
  jump m6/s08 2           kopiuje step2 do start (przeskok w pokazie)
  reset m6/s08            przywraca pakiet start do wersji z repozytorium
  html                    generuje strony HTML wszystkich materiałów

Uruchamianie: macOS i Linux: scripts/warsztat.sh KOMENDA, Windows: scripts\\warsztat KOMENDA
Język: --lang java|cs|ts przed komendą (np. --lang cs test m6/s08) albo zmienna WARSZTAT_LANG.
Bez nich: ostatnio używany język, a na początku java.
Scenę można podać krótko (m6/s08) albo pełną nazwą pakietu (m6/s08_state).`;

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const STATE = path.join(ROOT, '.warsztat-state');
const WINDOWS = process.platform === 'win32';
const SELF = WINDOWS ? 'scripts\\warsztat' : 'scripts/warsztat.sh';

class Failure extends Error {}
const die = (message) => { throw new Failure(message); };

// ---------- procesy ----------

/** Na Windows mvn i npx to pliki .cmd, więc wymagają powłoki; argumenty ujmujemy wtedy w cudzysłów. */
function run(command, args, options = {}) {
    const shell = WINDOWS && ['mvn', 'npx', 'npm'].includes(command);
    const result = shell
        ? spawnSync([command, ...args.map((a) => `"${a}"`)].join(' '), { shell: true, stdio: 'inherit', ...options })
        : spawnSync(command, args, { stdio: 'inherit', ...options });
    if (result.error) {
        die(result.error.code === 'ENOENT' ? `brak programu ${command} w PATH` : result.error.message);
    }
    return result;
}

const capture = (command, args, options = {}) =>
    run(command, args, { stdio: ['ignore', 'pipe', 'pipe'], encoding: 'utf8', ...options });

function mustRun(command, args, options) {
    const { status } = run(command, args, options);
    if (status !== 0) die(`${command} zakończył się kodem ${status}`);
}

// ---------- stan i języki ----------

function readState() {
    if (!fs.existsSync(STATE)) return {};
    return Object.fromEntries(fs.readFileSync(STATE, 'utf8').split(/\r?\n/).filter(Boolean)
        .map((line) => [line.slice(0, line.indexOf('=')), line.slice(line.indexOf('=') + 1)]));
}

const LANGUAGES = {
    java: { main: 'src/main/java/pl/training/workshop', ext: '.java', start: 'start', step: 'step', root: 'pl.training.workshop' },
    cs: { main: 'csharp/src/Training.Workshop', ext: '.cs', start: 'Start', step: 'Step', root: 'Training.Workshop' },
    ts: { main: 'typescript/src/workshop', ext: '.ts', start: 'start', step: 'step', root: null },
};
const ALIASES = { csharp: 'cs', typescript: 'ts' };

const args = process.argv.slice(2);
let language = process.env.WARSZTAT_LANG || readState().lang || 'java';
let L;
let MAIN;

function selectLanguage() {
    if (args[0] === '--lang') {
        language = args[1] ?? die('podaj język: java, cs albo ts');
        args.splice(0, 2);
    }
    language = ALIASES[language] ?? language;
    L = LANGUAGES[language] ?? die(`nieznany język ${language} (java, cs, ts)`);
    MAIN = path.join(ROOT, ...L.main.split('/'));
}

const saveState = (scene, step) => fs.writeFileSync(STATE, `lang=${language}\nscene=${scene}\nstep=${step}\n`);

// ---------- sceny ----------

const moduleName = (module) => (language === 'cs' ? module.toUpperCase() : module.toLowerCase());
const directories = (dir) => (fs.existsSync(dir)
    ? fs.readdirSync(dir, { withFileTypes: true }).filter((e) => e.isDirectory()).map((e) => e.name).sort()
    : []);

function sceneDir(scene) {
    const [module, name] = scene.split('/');
    if (!module || !name) die('podaj scenę jako mN/sNN, np. m6/s08');
    const short = name.split('_')[0].toLowerCase();
    const moduleDir = path.join(MAIN, moduleName(module));
    const match = directories(moduleDir).find((d) => d.toLowerCase().startsWith(short));
    return match ? path.join(moduleDir, match) : die(`nie ma sceny ${scene} (${language})`);
}

function sceneArg(scene) {
    const state = readState();
    return scene || (state.lang === language && state.scene)
        || die(`podaj scenę (np. m6/s08) - nie ma jeszcze ostatnio używanej (${language})`);
}

function variantDir(scene, step) {
    const name = step === '0' || step.toLowerCase() === 'start' ? L.start : L.step + step;
    const dir = path.join(scene, name);
    return fs.existsSync(dir) ? dir : die(`nie ma kroku ${step} w ${path.basename(scene)}`);
}

const stepsOf = (scene) => directories(scene)
    .filter((d) => d.startsWith(L.step) && /^\d+$/.test(d.slice(L.step.length)))
    .map((d) => Number(d.slice(L.step.length)))
    .sort((a, b) => a - b);

const relative = (file) => path.relative(ROOT, file).split(path.sep).join('/');

/** Przestrzeń nazw wariantu: pakiet Javy albo namespace C#. TypeScript ma importy względne, więc jej nie potrzebuje. */
const namespaceOf = (dir) => (L.root
    ? [L.root, ...path.relative(MAIN, dir).split(path.sep)].join('.')
    : relative(dir));

const filesOf = (dir) => fs.readdirSync(dir, { recursive: true, withFileTypes: true })
    .filter((e) => e.isFile()).map((e) => path.join(e.parentPath, e.name)).sort();

/** Kopiuje wariant i zamienia jego przestrzeń nazw na podaną. */
function copyVariant(source, target, namespace) {
    fs.cpSync(source, target, { recursive: true });
    renameNamespace(source, target, namespace);
}

function renameNamespace(source, target, namespace) {
    if (!L.root) return;
    for (const file of filesOf(target).filter((f) => f.endsWith(L.ext))) {
        const text = fs.readFileSync(file, 'utf8');
        const pattern = new RegExp(`${namespaceOf(source).replaceAll('.', '\\.')}(?![A-Za-z0-9_])`, 'g');
        fs.writeFileSync(file, text.replace(pattern, () => namespace));
    }
}

/** Pliki pakietu start zapisane w ostatnim commicie (ścieżki względem start). */
function committedStart(start) {
    const tree = capture('git', ['ls-tree', '-r', '-z', '--name-only', 'HEAD', '--', '.'], { cwd: start });
    return tree.status === 0 ? tree.stdout.split('\0').filter(Boolean) : [];
}

function restoreCommitted(start, target) {
    for (const file of committedStart(start)) {
        const copy = path.join(target, file);
        fs.mkdirSync(path.dirname(copy), { recursive: true });
        fs.writeFileSync(copy, capture('git', ['show', `HEAD:./${file}`], { cwd: start }).stdout);
    }
    renameNamespace(start, target, 'SCENE');
}

function withTemp(action) {
    const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'warsztat-'));
    try {
        return action(tmp);
    } finally {
        fs.rmSync(tmp, { recursive: true, force: true });
    }
}

function fingerprint(dir) {
    return JSON.stringify(filesOf(dir).map((f) =>
        [path.relative(dir, f), fs.readFileSync(f, 'utf8').replaceAll('\r\n', '\n')]));
}

/** Który krok jest teraz w start: 0..N albo null, gdy start zmieniono ręcznie. */
function detectStep(scene) {
    return withTemp((tmp) => {
        const normalized = (variant) => {
            const target = path.join(tmp, path.basename(variant));
            copyVariant(variant, target, 'SCENE');
            return fingerprint(target);
        };
        const start = normalized(path.join(scene, L.start));
        for (const n of stepsOf(scene).reverse()) {
            if (normalized(path.join(scene, L.step + n)) === start) return n;
        }
        const changes = capture('git', ['status', '--porcelain', '--', path.join(scene, L.start)], { cwd: ROOT });
        return changes.status === 0 && changes.stdout.trim() === '' ? 0 : null;
    });
}

// ---------- komendy ----------

function list(filter) {
    for (const module of directories(MAIN).filter((d) => /^m\d+$/i.test(d))) {
        if (filter && moduleName(filter) !== module) continue;
        console.log(module);
        for (const name of directories(path.join(MAIN, module))) {
            const scene = path.join(MAIN, module, name);
            const variants = [...directories(scene).filter((d) => d === L.start), ...stepsOf(scene).map((n) => L.step + n)];
            if (variants.length) console.log(`  ${name.padEnd(40)} ${variants.join(' ')}`);
        }
    }
}

function printSurefireReports(pkg) {
    const reports = path.join(ROOT, 'target', 'surefire-reports');
    // mvn -q nie pokazuje raportu, więc nazwy zaliczonych testów czytamy z plików surefire
    for (const file of fs.readdirSync(reports).filter((f) => f.startsWith(`TEST-${pkg}.`) && f.endsWith('.xml')).sort()) {
        console.log(file.replace(/^TEST-.*\.([^.]+)\.xml$/, '$1'));
        const text = fs.readFileSync(path.join(reports, file), 'utf8');
        for (const [, name, closed] of text.matchAll(/<testcase name="([^"]*)"[^>]*?(\/?)>/g)) {
            console.log(closed ? `  ok ${name}` : `  pominięty albo z wyjściem: ${name}`);
        }
    }
}

function test(target) {
    let dir;
    if (target.includes('/')) {
        dir = sceneDir(target);
    } else {
        dir = path.join(MAIN, moduleName(target));
        if (!fs.existsSync(dir)) die(`nie ma modułu ${target} (${language})`);
    }
    const inner = path.relative(MAIN, dir).split(path.sep);
    if (language === 'java') {
        const pkg = namespaceOf(dir);
        fs.rmSync(path.join(ROOT, 'target', 'surefire-reports'), { recursive: true, force: true });
        mustRun('mvn', ['-q', 'test', `-Dtest=${pkg}.**`, '-Dsurefire.failIfNoSpecifiedTests=false'], { cwd: ROOT });
        printSurefireReports(pkg);
        console.log(`OK: ${pkg}`);
    } else if (language === 'cs') {
        const namespace = ['Training.Workshop.Tests', ...inner].join('.');
        mustRun('dotnet', ['test', 'tests/Training.Workshop.Tests', '--nologo', '-v', 'q',
            '--logger', 'console;verbosity=detailed', '--filter', `FullyQualifiedName~${namespace}.`],
        { cwd: path.join(ROOT, 'csharp') });
        console.log(`OK: ${namespace}`);
    } else {
        const tests = `test/workshop/${inner.join('/')}/`;
        const cwd = path.join(ROOT, 'typescript');
        if (!fs.existsSync(path.join(cwd, 'node_modules'))) mustRun('npm', ['ci', '--silent'], { cwd });
        mustRun('npx', ['vitest', 'run', '--reporter=verbose', tests], { cwd });
        console.log(`OK: ${tests}`);
    }
}

function reset(scene) {
    const start = path.join(sceneDir(scene), L.start);
    const checkout = capture('git', ['checkout', 'HEAD', '--', start], { cwd: ROOT });
    if (checkout.status !== 0) die(`git nie przywrócił start: ${checkout.stderr.trim()}`);
    mustRun('git', ['clean', '-fdq', '--', start], { cwd: ROOT });
    saveState(scene, 0);
    console.log(`start przywrócony: ${namespaceOf(path.dirname(start))}`);
}

function jump(scene, step) {
    const dir = sceneDir(scene);
    const source = variantDir(dir, step);
    const start = path.join(dir, L.start);
    if (source === start) return reset(scene);
    if (!committedStart(start).length) die('start nie jest jeszcze zapisany w gicie - najpierw zrób commit, żeby dało się go przywrócić');
    fs.rmSync(start, { recursive: true, force: true });
    copyVariant(source, start, namespaceOf(start));
    saveState(scene, step);
    console.log(`start = ${path.basename(source)} (powrót: ${SELF} --lang ${language} reset ${scene})`);
}

function diff(scene, from, to, mode) {
    const dir = sceneDir(scene);
    const variants = [variantDir(dir, from), variantDir(dir, to)];
    withTemp((tmp) => {
        const names = variants.map((variant) => path.basename(variant));
        variants.forEach((variant, i) => {
            const target = path.join(tmp, names[i]);
            // 0 to zawsze start z repozytorium (w katalogu może leżeć już późniejszy krok), "start" to stan bieżący
            if ([from, to][i] === '0' && committedStart(variant).length) restoreCommitted(variant, target);
            else copyVariant(variant, target, 'SCENE');
        });
        const color = `--color=${process.stdout.isTTY ? 'always' : 'never'}`;
        const base = ['--no-pager', '-c', 'core.autocrlf=false', 'diff', '--no-index', color, '--diff-algorithm=histogram', '--stat'];
        if (mode !== '--stat-only') base.push('--patch');
        if (mode === '--word') base.push('--word-diff=color');
        const git = capture('git', [...base, ...names], { cwd: tmp, maxBuffer: 1 << 26 });
        if (git.status > 1) die(git.stderr.trim());
        // delta (git-delta), jeśli jest zainstalowana: podświetlanie składni i numery linii
        const delta = !mode && process.stdout.isTTY
            && spawnSync('delta', ['--line-numbers', '--paging=never'], { input: git.stdout, stdio: ['pipe', 'inherit', 'inherit'] });
        if (!delta || delta.error) process.stdout.write(git.stdout);
    });
}

function move(direction, requested) {
    const scene = sceneArg(requested);
    const dir = sceneDir(scene);
    let current = detectStep(dir);
    if (current === null) {
        const state = readState();
        current = state.scene === scene && state.lang === language ? Number(state.step) : 0;
        console.error(`warsztat: start zmieniony ręcznie - przyjmuję krok ${current}`);
    }
    const last = stepsOf(dir).at(-1);
    const target = current + (direction === 'next' ? 1 : -1);
    if (target > last) {
        saveState(scene, current);
        console.log(`${path.basename(dir)}: start to już ostatni krok (${L.step}${last}). Powrót: ${SELF} --lang ${language} reset ${scene}`);
        return;
    }
    if (target < 0) {
        saveState(scene, 0);
        console.log(`${path.basename(dir)}: start jest już w stanie wyjściowym`);
        return;
    }
    if (target === 0) reset(scene);
    else jump(scene, String(target));
    console.log();
    diff(scene, String(current), String(target), '--stat-only');
    console.log(`Pełny diff: ${SELF} --lang ${language} diff ${scene} ${current} ${target}`);
}

function status(requested) {
    const scene = sceneArg(requested);
    const dir = sceneDir(scene);
    const step = detectStep(dir);
    const last = stepsOf(dir).at(-1);
    console.log(step === null
        ? `[${language}] ${path.basename(dir)}: start zmieniony ręcznie (ostatni zapisany krok: ${readState().step ?? 0}), kroki 0..${last}`
        : `[${language}] ${path.basename(dir)}: start = krok ${step} z ${last}`);
}

function html() {
    const cwd = path.join(ROOT, 'scripts', 'warsztat-html');
    if (!fs.existsSync(path.join(cwd, 'node_modules'))) mustRun('npm', ['ci', '--silent'], { cwd });
    mustRun(process.execPath, ['build.mjs'], { cwd });
}

const need = (value, what) => value ?? die(`podaj ${what}`);

try {
    selectLanguage();
    const [command, a, b, c, d] = args;
    switch (command) {
        case undefined: case 'help': case '--help': console.log(HELP); break;
        case 'list': list(a); break;
        case 'test': test(need(a, 'scenę albo moduł, np. m6/s08')); break;
        case 'reset': reset(need(a, 'scenę, np. m6/s08')); break;
        case 'jump': jump(need(a, 'scenę, np. m6/s08'), need(b, 'numer kroku')); break;
        case 'next': case 'prev': move(command, a); break;
        case 'status': status(a); break;
        case 'diff': diff(need(a, 'scenę'), need(b, 'krok A'), need(c, 'krok B'), d); break;
        case 'html': html(); break;
        default: console.error(HELP); die(`nieznana komenda '${command}'`);
    }
} catch (error) {
    if (!(error instanceof Failure)) throw error;
    console.error(`warsztat: ${error.message}`);
    process.exitCode = 1;
}
